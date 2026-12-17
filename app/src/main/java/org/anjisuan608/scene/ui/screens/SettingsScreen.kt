package org.anjisuan608.scene.ui.screens

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import org.anjisuan608.scene.R
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.ColorMode
import org.anjisuan608.scene.data.ThemeMode

private enum class AppLanguage(val tag: String, @StringRes val labelRes: Int) {
    SYSTEM("", R.string.settings_language_system),
    ZH_CN("zh-CN", R.string.settings_language_zh_cn),
    ZH_TW("zh-TW", R.string.settings_language_zh_tw),
    ZH_HK("zh-HK", R.string.settings_language_zh_hk),
    EN_US("en-US", R.string.settings_language_en_us);

    companion object {
        fun fromTag(tag: String): AppLanguage {
            val normalized = tag.lowercase()
            return when {
                normalized.isEmpty() -> SYSTEM
                normalized.startsWith("zh-hant-tw") || normalized == "zh-tw" -> ZH_TW
                normalized.startsWith("zh-hant-hk") || normalized == "zh-hk" -> ZH_HK
                normalized.startsWith("zh") -> ZH_CN
                normalized.startsWith("en") -> EN_US
                else -> SYSTEM
            }
        }
    }
}

@Composable
fun SettingsScreen(
    onOpenAdvanced: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTheme by AppPreferences.themeMode.collectAsState()
    val currentColorMode by AppPreferences.colorMode.collectAsState()
    val savedCustomHex by AppPreferences.customColorHex.collectAsState()
    val oledBlack by AppPreferences.oledBlack.collectAsState()
    val customPackage by AppPreferences.scenePackage.collectAsState()

    var themeExpanded by remember { mutableStateOf(false) }
    var colorExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }

    var hexInput by remember(savedCustomHex) { mutableStateOf(savedCustomHex) }
    var hexError by remember { mutableStateOf(false) }

    var currentLanguage by remember {
        val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        mutableStateOf(AppLanguage.fromTag(currentTags))
    }

    val selectLanguage: (AppLanguage) -> Unit = { lang ->
        currentLanguage = lang
        val locales = if (lang.tag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(lang.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    val currentThemeLabel = stringResource(
        when (currentTheme) {
            ThemeMode.SYSTEM -> R.string.settings_theme_system
            ThemeMode.LIGHT -> R.string.settings_theme_light
            ThemeMode.DARK -> R.string.settings_theme_dark
        }
    )

    val currentColorLabel = stringResource(
        when (currentColorMode) {
            ColorMode.DEFAULT -> R.string.settings_color_default
            ColorMode.SYSTEM -> R.string.settings_color_system
            ColorMode.CUSTOM -> R.string.settings_color_custom
        }
    )

    val currentLanguageLabel = stringResource(currentLanguage.labelRes)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Theme Card (Collapsed by default)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_theme)) },
                        supportingContent = {
                            Text(
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    currentThemeLabel
                                } else {
                                    "$currentThemeLabel · ${stringResource(R.string.settings_theme_desc_legacy)}"
                                }
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Icon(
                                imageVector = if (themeExpanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.clickable { themeExpanded = !themeExpanded }
                    )
                    AnimatedVisibility(visible = themeExpanded) {
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                val label = stringResource(
                                    when (mode) {
                                        ThemeMode.SYSTEM -> R.string.settings_theme_system
                                        ThemeMode.LIGHT -> R.string.settings_theme_light
                                        ThemeMode.DARK -> R.string.settings_theme_dark
                                    }
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { AppPreferences.setThemeMode(context, mode) }
                                        .padding(horizontal = 20.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = currentTheme == mode,
                                        onClick = { AppPreferences.setThemeMode(context, mode) }
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. OLED Pure Black Card (Below Theme, Above Color)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.settings_oled_black)) },
                    supportingContent = { Text(stringResource(R.string.settings_oled_black_desc)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = oledBlack,
                            onCheckedChange = { AppPreferences.setOledBlack(context, it) }
                        )
                    },
                    modifier = Modifier.clickable {
                        AppPreferences.setOledBlack(context, !oledBlack)
                    }
                )
            }

            // 3. Color Card (Collapsed by default)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_color)) },
                        supportingContent = {
                            Text(
                                if (currentColorMode == ColorMode.CUSTOM) {
                                    "$currentColorLabel ($savedCustomHex)"
                                } else {
                                    currentColorLabel
                                }
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.ColorLens,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Icon(
                                imageVector = if (colorExpanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.clickable { colorExpanded = !colorExpanded }
                    )

                    AnimatedVisibility(visible = colorExpanded) {
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            ColorMode.entries.forEach { mode ->
                                val label = stringResource(
                                    when (mode) {
                                        ColorMode.DEFAULT -> R.string.settings_color_default
                                        ColorMode.SYSTEM -> R.string.settings_color_system
                                        ColorMode.CUSTOM -> R.string.settings_color_custom
                                    }
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { AppPreferences.setColorMode(context, mode) }
                                        .padding(horizontal = 20.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = currentColorMode == mode,
                                        onClick = { AppPreferences.setColorMode(context, mode) }
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = currentColorMode == ColorMode.CUSTOM) {
                                val previewColor = remember(hexInput) {
                                    val normalized = AppPreferences.normalizeHexColor(hexInput)
                                    if (normalized != null) {
                                        Color(AndroidColor.parseColor(normalized))
                                    } else {
                                        Color(AndroidColor.parseColor(AppPreferences.DEFAULT_CUSTOM_COLOR_HEX))
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(previewColor)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    )
                                    OutlinedTextField(
                                        value = hexInput,
                                        onValueChange = {
                                            hexInput = it
                                            hexError = false
                                        },
                                        label = { Text(stringResource(R.string.settings_color_hex_label)) },
                                        singleLine = true,
                                        isError = hexError,
                                        supportingText = if (hexError) {
                                            { Text(stringResource(R.string.settings_color_hex_invalid)) }
                                        } else {
                                            null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            if (!AppPreferences.setCustomColorHex(context, hexInput)) {
                                                hexError = true
                                            }
                                        }
                                    ) {
                                        Text(stringResource(R.string.settings_color_apply))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Language Card (Collapsed by default)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_language)) },
                        supportingContent = { Text(currentLanguageLabel) },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Icon(
                                imageVector = if (languageExpanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = null
                            )
                        },
                        modifier = Modifier.clickable { languageExpanded = !languageExpanded }
                    )

                    AnimatedVisibility(visible = languageExpanded) {
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectLanguage(lang) }
                                        .padding(horizontal = 20.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = currentLanguage == lang,
                                        onClick = { selectLanguage(lang) }
                                    )
                                    Text(
                                        text = stringResource(lang.labelRes),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(stringResource(R.string.settings_language_android_picker))
                                }
                            }
                        }
                    }
                }
            }

            // 5. Advanced & About Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_advanced)) },
                        supportingContent = {
                            Text(stringResource(R.string.settings_advanced_desc, customPackage))
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                        },
                        modifier = Modifier.clickable(onClick = onOpenAdvanced)
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_about)) },
                        supportingContent = { Text(stringResource(R.string.settings_about_desc)) },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                        },
                        modifier = Modifier.clickable(onClick = onOpenAbout)
                    )
                }
            }
        }
    }
}
