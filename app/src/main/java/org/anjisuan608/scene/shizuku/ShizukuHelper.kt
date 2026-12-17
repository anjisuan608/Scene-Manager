package org.anjisuan608.scene.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.anjisuan608.scene.BuildConfig
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.PackageHelper
import org.anjisuan608.scene.data.PackageStatus
import rikka.shizuku.Shizuku

enum class ShizukuStatus(val label: String) {
    NOT_INSTALLED("未安装"),
    NOT_RUNNING("未运行"),
    UNAUTHORIZED("已运行，未授权"),
    AUTHORIZED("已授权")
}

data class DaemonFileState(
    val loading: Boolean = false,
    val exists: Boolean = false,
    val owner: String = "",
    val group: String = "",
    val ownerPerm: String = "---",
    val groupPerm: String = "---",
    val otherPerm: String = "---",
    val error: String? = null
)

object ShizukuHelper {
    private const val REQUEST_CODE = 1001

    private val _status = MutableStateFlow(ShizukuStatus.NOT_INSTALLED)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private val _shizukuPkgStatus = MutableStateFlow(PackageStatus(installed = false))
    val shizukuPkgStatus: StateFlow<PackageStatus> = _shizukuPkgStatus.asStateFlow()

    private var userService: IShizukuService? = null
    private var serviceDeferred: CompletableDeferred<IShizukuService?>? = null
    private val serviceMutex = Mutex()
    private var initialized = false

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStateInternal()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        userService = null
        refreshStateInternal()
    }

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == REQUEST_CODE) {
            refreshStateInternal()
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                // Service will bind on next call
            }
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val stub = IShizukuService.Stub.asInterface(service)
            userService = stub
            serviceDeferred?.complete(stub)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            userService = null
        }
    }

    private var appContext: Context? = null

    @Synchronized
    fun init(context: Context) {
        appContext = context.applicationContext
        if (!initialized) {
            initialized = true
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionResultListener)
        }
        refreshState(context)
    }

    fun refreshState(context: Context) {
        appContext = context.applicationContext
        refreshStateInternal()
    }

    private fun refreshStateInternal() {
        val ctx = appContext ?: return
        val pkgStatus = PackageHelper.queryViaPackageManager(ctx, AppPreferences.SHIZUKU_PACKAGE)
        _shizukuPkgStatus.value = pkgStatus

        if (!pkgStatus.installed) {
            _status.value = ShizukuStatus.NOT_INSTALLED
            return
        }
        val alive = try {
            Shizuku.pingBinder()
        } catch (_: Exception) {
            false
        }
        if (!alive) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        val granted = try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }
        _status.value = if (granted) ShizukuStatus.AUTHORIZED else ShizukuStatus.UNAUTHORIZED
    }

    fun requestPermission() {
        try {
            if (Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
            ) {
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (_: Exception) {
            refreshStateInternal()
        }
    }

    private suspend fun getService(): IShizukuService? = serviceMutex.withLock {
        val current = userService
        if (current != null && current.asBinder().isBinderAlive) {
            return@withLock current
        }
        if (_status.value != ShizukuStatus.AUTHORIZED) {
            return@withLock null
        }
        val deferred = CompletableDeferred<IShizukuService?>()
        serviceDeferred = deferred
        val args = Shizuku.UserServiceArgs(
            ComponentName(BuildConfig.APPLICATION_ID, ShizukuUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("shizuku_service")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        try {
            Shizuku.bindUserService(args, serviceConnection)
        } catch (_: Exception) {
            serviceDeferred = null
            return@withLock null
        }

        withTimeoutOrNull(5000L) { deferred.await() }.also {
            serviceDeferred = null
        }
    }

    suspend fun queryPackageViaShizuku(packageName: String): PackageStatus =
        withContext(Dispatchers.IO) {
            val svc = getService()
                ?: return@withContext PackageStatus(
                    installed = false,
                    errorMessage = "需要 Shizuku 授权以检测自定义包名"
                )
            val result = try {
                svc.getPackageVersion(packageName)
            } catch (e: Exception) {
                "ERR:${e.message}"
            }
            when {
                result.startsWith("INSTALLED|") -> {
                    val parts = result.split("|")
                    val verName = parts.getOrNull(1) ?: "未知"
                    val verCode = parts.getOrNull(2)?.toLongOrNull()
                    PackageStatus(
                        installed = true,
                        versionName = verName,
                        versionCode = verCode,
                        hasLaunchIntent = true
                    )
                }
                result == "NOT_INSTALLED" -> PackageStatus(installed = false)
                result.startsWith("ERR:") -> PackageStatus(
                    installed = false,
                    errorMessage = result.removePrefix("ERR:")
                )
                else -> PackageStatus(installed = false, errorMessage = result)
            }
        }

    suspend fun launchUpScript(packageName: String): Result<String> = withContext(Dispatchers.IO) {
        if (!AppPreferences.isValidPackageName(packageName)) {
            return@withContext Result.failure(IllegalArgumentException("非法包名"))
        }
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val path = AppPreferences.buildUpScriptPath(packageName)
        val res = try {
            svc.execDetachedScript(path)
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        when {
            res == "NOT_FOUND" -> Result.failure(IllegalStateException("未找到 $path，请先手动启动一次 Scene"))
            res.startsWith("OK|") -> Result.success("已通过 Shizuku 启动脚本")
            else -> Result.failure(IllegalStateException(res.removePrefix("ERR:")))
        }
    }

    suspend fun forceStopPackage(packageName: String): Result<String> = withContext(Dispatchers.IO) {
        if (!AppPreferences.isValidPackageName(packageName)) {
            return@withContext Result.failure(IllegalArgumentException("非法包名"))
        }
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val res = try {
            svc.execShell("am force-stop $packageName")
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        if (res.startsWith("OK|")) {
            Result.success("已强行停止")
        } else {
            Result.failure(IllegalStateException(res.removePrefix("ERR:")))
        }
    }

    suspend fun uninstallPackage(packageName: String): Result<String> = withContext(Dispatchers.IO) {
        if (!AppPreferences.isValidPackageName(packageName)) {
            return@withContext Result.failure(IllegalArgumentException("非法包名"))
        }
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val res = try {
            svc.execShell("pm uninstall $packageName")
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        if (res.startsWith("OK|")) {
            Result.success("卸载成功")
        } else {
            Result.failure(IllegalStateException(res.removePrefix("ERR:")))
        }
    }

    suspend fun clearPackageData(packageName: String): Result<String> = withContext(Dispatchers.IO) {
        if (!AppPreferences.isValidPackageName(packageName)) {
            return@withContext Result.failure(IllegalArgumentException("非法包名"))
        }
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val res = try {
            svc.execShell("pm clear $packageName")
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        if (res.startsWith("OK|")) {
            Result.success("已清除应用数据")
        } else {
            Result.failure(IllegalStateException(res.removePrefix("ERR:")))
        }
    }

    suspend fun inspectDaemonFile(): DaemonFileState = withContext(Dispatchers.IO) {
        val svc = getService()
            ?: return@withContext DaemonFileState(error = "Shizuku 未激活或未授权")
        val res = try {
            svc.inspectFile(AppPreferences.SCENE_DAEMON_PATH)
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        when {
            res == "MISSING" -> DaemonFileState(exists = false)
            res.startsWith("EXISTS|") -> {
                val parts = res.split("|")
                DaemonFileState(
                    exists = true,
                    owner = parts.getOrNull(1) ?: "",
                    group = parts.getOrNull(2) ?: "",
                    ownerPerm = parts.getOrNull(3) ?: "---",
                    groupPerm = parts.getOrNull(4) ?: "---",
                    otherPerm = parts.getOrNull(5) ?: "---"
                )
            }
            else -> DaemonFileState(error = res.removePrefix("ERR:"))
        }
    }

    suspend fun deleteDaemonFile(): Result<Unit> = withContext(Dispatchers.IO) {
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val res = try {
            svc.deleteFile(AppPreferences.SCENE_DAEMON_PATH)
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        if (res == "OK") Result.success(Unit)
        else Result.failure(IllegalStateException(res.removePrefix("ERR:")))
    }

    suspend fun writeEmptyDaemonFile(): Result<Unit> = withContext(Dispatchers.IO) {
        val svc = getService()
            ?: return@withContext Result.failure(IllegalStateException("Shizuku 未激活或未授权"))
        val res = try {
            svc.writeEmptyFile(AppPreferences.SCENE_DAEMON_PATH)
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
        if (res == "OK") Result.success(Unit)
        else Result.failure(IllegalStateException(res.removePrefix("ERR:")))
    }
}
