package org.anjisuan608.scene.shizuku

import android.system.Os
import android.system.OsConstants
import androidx.annotation.Keep
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

@Keep
class ShizukuUserService : IShizukuService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun execShell(command: String): String {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(15, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return "ERR:命令执行超时"
            }
            val output = process.inputStream.bufferedReader().readText().trim()
            val code = process.exitValue()
            if (code == 0) {
                "OK|$output"
            } else {
                "ERR(${code}):${output.ifEmpty { "执行失败" }}"
            }
        } catch (e: Exception) {
            "ERR:${e.message ?: "未知错误"}"
        }
    }

    override fun execDetachedScript(scriptPath: String): String {
        val file = File(scriptPath)
        if (!file.exists()) {
            return "NOT_FOUND"
        }
        return try {
            val escapedPath = scriptPath.replace("'", "'\\''")
            // Redirect stdin/stdout/stderr to avoid blocking on background daemon pipes
            val process = ProcessBuilder(
                "sh",
                "-c",
                "sh '$escapedPath' </dev/null >/dev/null 2>&1 & echo STARTED"
            ).start()
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return "ERR:脚本启动超时"
            }
            val output = process.inputStream.bufferedReader().readText().trim()
            val code = process.exitValue()
            if (code == 0) {
                "OK|$output"
            } else {
                val err = process.errorStream.bufferedReader().readText().trim()
                "ERR(${code}):${err.ifEmpty { "启动失败" }}"
            }
        } catch (e: Exception) {
            "ERR:${e.message ?: "未知错误"}"
        }
    }

    override fun inspectFile(path: String): String {
        return try {
            val file = File(path)
            if (!file.exists()) {
                return "MISSING"
            }
            val stat = Os.lstat(path)
            val mode = stat.st_mode
            val ownerPerm = buildPermString(
                (mode and OsConstants.S_IRUSR) != 0,
                (mode and OsConstants.S_IWUSR) != 0,
                (mode and OsConstants.S_IXUSR) != 0
            )
            val groupPerm = buildPermString(
                (mode and OsConstants.S_IRGRP) != 0,
                (mode and OsConstants.S_IWGRP) != 0,
                (mode and OsConstants.S_IXGRP) != 0
            )
            val otherPerm = buildPermString(
                (mode and OsConstants.S_IROTH) != 0,
                (mode and OsConstants.S_IWOTH) != 0,
                (mode and OsConstants.S_IXOTH) != 0
            )
            val ownerName = resolveUidName(stat.st_uid)
            val groupName = resolveGidName(stat.st_gid)
            "EXISTS|$ownerName|$groupName|$ownerPerm|$groupPerm|$otherPerm"
        } catch (e: Exception) {
            "ERR:${e.message ?: "读取文件状态失败"}"
        }
    }

    override fun deleteFile(path: String): String {
        return try {
            val file = File(path)
            if (!file.exists()) {
                return "OK"
            }
            if (file.delete()) {
                "OK"
            } else {
                val escaped = path.replace("'", "'\\''")
                execShell("rm -f '$escaped'")
            }
        } catch (e: Exception) {
            "ERR:${e.message ?: "删除失败"}"
        }
    }

    override fun writeEmptyFile(path: String): String {
        return try {
            val file = File(path)
            file.parentFile?.mkdirs()
            if (!file.exists()) {
                if (!file.createNewFile()) {
                    return "ERR:无法创建文件"
                }
            }
            FileOutputStream(file, false).use { }
            "OK"
        } catch (e: Exception) {
            val msg = e.message ?: "写入失败"
            if (msg.contains("Permission denied", ignoreCase = true) ||
                msg.contains("EACCES", ignoreCase = true)
            ) {
                "ERR:Permission denied（无权限覆写，文件可能归属 root）"
            } else {
                "ERR:$msg"
            }
        }
    }

    override fun getPackageVersion(packageName: String): String {
        if (!PACKAGE_REGEX.matches(packageName)) {
            return "ERR:非法包名"
        }
        return try {
            val process = ProcessBuilder("dumpsys", "package", packageName)
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(10, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return "ERR:查询超时"
            }
            val output = process.inputStream.bufferedReader().readText()
            if (output.contains("Unable to find package", ignoreCase = true)) {
                return "NOT_INSTALLED"
            }
            val versionName = Regex("""versionName=([^\s\r\n]+)""")
                .find(output)?.groupValues?.get(1)
            val versionCode = Regex("""versionCode=(\d+)""")
                .find(output)?.groupValues?.get(1)
            if (versionName == null && versionCode == null) {
                // Fallback to pm list packages
                val pmProcess = ProcessBuilder("pm", "list", "packages", packageName)
                    .redirectErrorStream(true)
                    .start()
                pmProcess.waitFor(5, TimeUnit.SECONDS)
                val pmOut = pmProcess.inputStream.bufferedReader().readText()
                if (pmOut.lines().any { it.trim() == "package:$packageName" }) {
                    "INSTALLED|未知版本|"
                } else {
                    "NOT_INSTALLED"
                }
            } else {
                "INSTALLED|${versionName ?: "未知"}|${versionCode ?: ""}"
            }
        } catch (e: Exception) {
            "ERR:${e.message ?: "查询失败"}"
        }
    }

    private fun buildPermString(r: Boolean, w: Boolean, x: Boolean): String {
        return buildString(3) {
            append(if (r) 'r' else '-')
            append(if (w) 'w' else '-')
            append(if (x) 'x' else '-')
        }
    }

    private fun resolveUidName(uid: Int): String = when (uid) {
        0 -> "root (0)"
        2000 -> "shell (2000)"
        1000 -> "system (1000)"
        else -> uid.toString()
    }

    private fun resolveGidName(gid: Int): String = when (gid) {
        0 -> "root (0)"
        2000 -> "shell (2000)"
        1000 -> "system (1000)"
        else -> gid.toString()
    }

    companion object {
        private val PACKAGE_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
    }
}
