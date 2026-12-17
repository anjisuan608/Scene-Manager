package org.anjisuan608.scene.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色模式"),
    DARK("dark", "深色模式");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class ColorMode(val key: String) {
    DEFAULT("default"),
    SYSTEM("system"),
    CUSTOM("custom");

    companion object {
        fun fromKey(key: String?): ColorMode =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

object AppPreferences {
    private const val PREFS_NAME = "scene_manager_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_COLOR_MODE = "color_mode"
    private const val KEY_CUSTOM_COLOR_HEX = "custom_color_hex"
    private const val KEY_OLED_BLACK = "oled_black"
    private const val KEY_SCENE_PACKAGE = "scene_package_name"

    const val DEFAULT_SCENE_PACKAGE = "com.omarea.vtools"
    const val DEFAULT_CUSTOM_COLOR_HEX = "#006C4C"
    const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    const val SCENE_DAEMON_PATH = "/data/local/tmp/scene-daemon"

    private val PACKAGE_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
    private val HEX_COLOR_REGEX = Regex("""^#?[0-9A-Fa-f]{6}$""")

    private var prefs: SharedPreferences? = null
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _colorMode = MutableStateFlow(ColorMode.DEFAULT)
    val colorMode: StateFlow<ColorMode> = _colorMode.asStateFlow()

    private val _customColorHex = MutableStateFlow(DEFAULT_CUSTOM_COLOR_HEX)
    val customColorHex: StateFlow<String> = _customColorHex.asStateFlow()

    private val _oledBlack = MutableStateFlow(false)
    val oledBlack: StateFlow<Boolean> = _oledBlack.asStateFlow()

    private val _scenePackage = MutableStateFlow(DEFAULT_SCENE_PACKAGE)
    val scenePackage: StateFlow<String> = _scenePackage.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        _themeMode.value = ThemeMode.fromKey(sp.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
        _colorMode.value = ColorMode.fromKey(sp.getString(KEY_COLOR_MODE, ColorMode.DEFAULT.key))
        val savedHex = sp.getString(KEY_CUSTOM_COLOR_HEX, DEFAULT_CUSTOM_COLOR_HEX)
        _customColorHex.value = normalizeHexColor(savedHex) ?: DEFAULT_CUSTOM_COLOR_HEX
        _oledBlack.value = sp.getBoolean(KEY_OLED_BLACK, false)
        val savedPkg = sp.getString(KEY_SCENE_PACKAGE, DEFAULT_SCENE_PACKAGE)
        _scenePackage.value = if (savedPkg != null && isValidPackageName(savedPkg)) {
            savedPkg
        } else {
            DEFAULT_SCENE_PACKAGE
        }
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        init(context)
        prefs?.edit()?.putString(KEY_THEME_MODE, mode.key)?.apply()
        _themeMode.value = mode
    }

    fun setColorMode(context: Context, mode: ColorMode) {
        init(context)
        prefs?.edit()?.putString(KEY_COLOR_MODE, mode.key)?.apply()
        _colorMode.value = mode
    }

    fun setCustomColorHex(context: Context, rawHex: String): Boolean {
        init(context)
        val normalized = normalizeHexColor(rawHex) ?: return false
        prefs?.edit()?.putString(KEY_CUSTOM_COLOR_HEX, normalized)?.apply()
        _customColorHex.value = normalized
        return true
    }

    fun setOledBlack(context: Context, enabled: Boolean) {
        init(context)
        prefs?.edit()?.putBoolean(KEY_OLED_BLACK, enabled)?.apply()
        _oledBlack.value = enabled
    }

    fun normalizeHexColor(raw: String?): String? {
        val trimmed = raw?.trim() ?: return null
        if (!HEX_COLOR_REGEX.matches(trimmed)) return null
        val hex = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        return hex.uppercase()
    }

    fun setScenePackage(context: Context, packageName: String): Boolean {
        init(context)
        val trimmed = packageName.trim()
        if (!isValidPackageName(trimmed)) return false
        prefs?.edit()?.putString(KEY_SCENE_PACKAGE, trimmed)?.apply()
        _scenePackage.value = trimmed
        return true
    }

    fun resetScenePackage(context: Context) {
        init(context)
        prefs?.edit()?.putString(KEY_SCENE_PACKAGE, DEFAULT_SCENE_PACKAGE)?.apply()
        _scenePackage.value = DEFAULT_SCENE_PACKAGE
    }

    fun isValidPackageName(packageName: String): Boolean =
        packageName.isNotBlank() && PACKAGE_REGEX.matches(packageName.trim())

    fun buildUpScriptPath(packageName: String): String =
        "/storage/emulated/0/Android/data/$packageName/up.sh"
}
