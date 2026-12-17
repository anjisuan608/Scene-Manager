package org.anjisuan608.scene.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.anjisuan608.scene.R
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.PackageHelper
import org.anjisuan608.scene.data.PackageStatus
import org.anjisuan608.scene.shizuku.ShizukuHelper
import org.anjisuan608.scene.shizuku.ShizukuStatus

private const val SCENE_WEBSITE = "https://omarea.com/"
private const val SCENE_DOWNLOAD = "https://omarea.com/#/platform"
private const val SHIZUKU_WEBSITE = "https://shizuku.rikka.app/"
private const val SHIZUKU_GITHUB = "https://github.com/RikkaApps/Shizuku/releases"
private const val SHIZUKU_PLAY = "https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api"

@Composable
fun ManageScreen(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
    val scenePackage by AppPreferences.scenePackage.collectAsState()
    val shizukuStatus by ShizukuHelper.status.collectAsState()
    val shizukuPkgStatus by ShizukuHelper.shizukuPkgStatus.collectAsState()

    var sceneStatus by remember { mutableStateOf(PackageStatus(installed = false)) }
    var refreshTrigger by remember { mutableStateOf(0) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var confirmAction by remember { mutableStateOf<ManageConfirmAction?>(null) }

    val customPkgNeedShizuku = stringResource(R.string.manage_custom_pkg_need_shizuku)
    val shizukuCannotOpenMsg = stringResource(R.string.shizuku_cannot_open)
    val actionFailedMsg = stringResource(R.string.manage_action_failed)

    LaunchedEffect(scenePackage, shizukuStatus, refreshTrigger) {
        ShizukuHelper.refreshState(context)
        sceneStatus = if (scenePackage == AppPreferences.DEFAULT_SCENE_PACKAGE) {
            PackageHelper.queryViaPackageManager(context, scenePackage)
        } else {
            if (shizukuStatus == ShizukuStatus.AUTHORIZED) {
                ShizukuHelper.queryPackageViaShizuku(scenePackage)
            } else {
                PackageStatus(installed = false, errorMessage = customPkgNeedShizuku)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                ShizukuWarningBanner(
                    status = shizukuStatus,
                    onRequestPermission = { ShizukuHelper.requestPermission() },
                    onOpenShizuku = {
                        if (!PackageHelper.openApp(context, AppPreferences.SHIZUKU_PACKAGE)) {
                            onShowMessage(shizukuCannotOpenMsg)
                        }
                    }
                )
            }

            if (isTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SceneCard(
                        scenePackage = scenePackage,
                        sceneStatus = sceneStatus,
                        shizukuStatus = shizukuStatus,
                        moreMenuExpanded = moreMenuExpanded,
                        onMoreMenuExpandedChange = { moreMenuExpanded = it },
                        onRefresh = { refreshTrigger++ },
                        onConfirmAction = { confirmAction = it },
                        onShowMessage = onShowMessage,
                        onLaunchUpScript = {
                            scope.launch {
                                val res = ShizukuHelper.launchUpScript(scenePackage)
                                onShowMessage(
                                    res.getOrElse { it.message ?: actionFailedMsg }
                                )
                            }
                        },
                        onForceStop = {
                            scope.launch {
                                val res = ShizukuHelper.forceStopPackage(scenePackage)
                                onShowMessage(
                                    res.getOrElse { it.message ?: actionFailedMsg }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ShizukuCard(
                        shizukuStatus = shizukuStatus,
                        shizukuPkgStatus = shizukuPkgStatus,
                        onShowMessage = onShowMessage,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                SceneCard(
                    scenePackage = scenePackage,
                    sceneStatus = sceneStatus,
                    shizukuStatus = shizukuStatus,
                    moreMenuExpanded = moreMenuExpanded,
                    onMoreMenuExpandedChange = { moreMenuExpanded = it },
                    onRefresh = { refreshTrigger++ },
                    onConfirmAction = { confirmAction = it },
                    onShowMessage = onShowMessage,
                    onLaunchUpScript = {
                        scope.launch {
                            val res = ShizukuHelper.launchUpScript(scenePackage)
                            onShowMessage(
                                res.getOrElse { it.message ?: actionFailedMsg }
                            )
                        }
                    },
                    onForceStop = {
                        scope.launch {
                            val res = ShizukuHelper.forceStopPackage(scenePackage)
                            onShowMessage(
                                res.getOrElse { it.message ?: actionFailedMsg }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                ShizukuCard(
                    shizukuStatus = shizukuStatus,
                    shizukuPkgStatus = shizukuPkgStatus,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    confirmAction?.let { action ->
        val (title, message) = when (action) {
            ManageConfirmAction.UNINSTALL ->
                stringResource(R.string.manage_confirm_uninstall_title) to
                    stringResource(R.string.manage_confirm_uninstall_msg, scenePackage)
            ManageConfirmAction.CLEAR_DATA ->
                stringResource(R.string.manage_confirm_clear_title) to
                    stringResource(R.string.manage_confirm_clear_msg, scenePackage)
        }
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmAction = null
                        scope.launch {
                            val result = when (action) {
                                ManageConfirmAction.UNINSTALL -> ShizukuHelper.uninstallPackage(scenePackage)
                                ManageConfirmAction.CLEAR_DATA -> ShizukuHelper.clearPackageData(scenePackage)
                            }
                            onShowMessage(
                                result.getOrElse { it.message ?: actionFailedMsg }
                            )
                            refreshTrigger++
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SceneCard(
    scenePackage: String,
    sceneStatus: PackageStatus,
    shizukuStatus: ShizukuStatus,
    moreMenuExpanded: Boolean,
    onMoreMenuExpandedChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onConfirmAction: (ManageConfirmAction) -> Unit,
    onShowMessage: (String) -> Unit,
    onLaunchUpScript: () -> Unit,
    onForceStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val openFailedMsg = stringResource(R.string.manage_open_failed)
    val needAuthMsg = stringResource(R.string.shizuku_need_auth)
    val appInfoFailedMsg = stringResource(R.string.manage_app_info_failed)
    val uninstallDialogFailedMsg = stringResource(R.string.manage_uninstall_dialog_failed)
    val clearDataNeedShizukuMsg = stringResource(R.string.manage_clear_data_need_shizuku)
    val forceStopNeedShizukuMsg = stringResource(R.string.manage_force_stop_need_shizuku)
    val browserFailedMsg = stringResource(R.string.manage_browser_failed)
    val linkCopiedMsg = stringResource(R.string.manage_link_copied)
    val downloadLinkCopiedMsg = stringResource(R.string.manage_download_link_copied)

    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Scene", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = stringResource(R.string.manage_package_label, scenePackage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                }
            }

            val unknownStr = stringResource(R.string.unknown)
            val versionText = when {
                sceneStatus.errorMessage != null ->
                    stringResource(R.string.manage_status_error, sceneStatus.errorMessage)
                sceneStatus.installed -> {
                    val verStr = (sceneStatus.versionName ?: unknownStr) +
                        (sceneStatus.versionCode?.let { " ($it)" } ?: "")
                    stringResource(R.string.manage_status_installed, verStr)
                }
                else -> stringResource(R.string.manage_status_not_installed)
            }
            Text(
                text = versionText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (sceneStatus.installed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!PackageHelper.openApp(context, scenePackage)) {
                            onShowMessage(openFailedMsg)
                        }
                    },
                    enabled = sceneStatus.installed && sceneStatus.hasLaunchIntent
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_open))
                }

                FilledTonalButton(
                    onClick = {
                        if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                            onShowMessage(needAuthMsg)
                            return@FilledTonalButton
                        }
                        onLaunchUpScript()
                    }
                ) {
                    Icon(Icons.Rounded.Terminal, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.manage_launch))
                }

                OutlinedButton(
                    onClick = {
                        if (!PackageHelper.openAppInfo(context, scenePackage)) {
                            onShowMessage(appInfoFailedMsg)
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Info, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.manage_app_info))
                }

                Box {
                    OutlinedButton(onClick = { onMoreMenuExpandedChange(true) }) {
                        Icon(Icons.Rounded.MoreVert, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.action_more))
                    }
                    DropdownMenu(
                        expanded = moreMenuExpanded,
                        onDismissRequest = { onMoreMenuExpandedChange(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.manage_force_stop)) },
                            leadingIcon = { Icon(Icons.Rounded.StopCircle, contentDescription = null) },
                            onClick = {
                                onMoreMenuExpandedChange(false)
                                if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                                    onShowMessage(forceStopNeedShizukuMsg)
                                } else {
                                    onForceStop()
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.manage_uninstall)) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                            onClick = {
                                onMoreMenuExpandedChange(false)
                                if (shizukuStatus == ShizukuStatus.AUTHORIZED) {
                                    onConfirmAction(ManageConfirmAction.UNINSTALL)
                                } else {
                                    if (!PackageHelper.openUninstallDialog(context, scenePackage)) {
                                        onShowMessage(uninstallDialogFailedMsg)
                                    }
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.manage_clear_data)) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteSweep, contentDescription = null) },
                            onClick = {
                                onMoreMenuExpandedChange(false)
                                if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                                    onShowMessage(clearDataNeedShizukuMsg)
                                } else {
                                    onConfirmAction(ManageConfirmAction.CLEAR_DATA)
                                }
                            }
                        )
                    }
                }
            }

            OutlinedGroupBox(
                title = stringResource(R.string.manage_website),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = {
                        if (!PackageHelper.openUrl(context, SCENE_WEBSITE)) {
                            onShowMessage(browserFailedMsg)
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.action_open))
                    }
                    TextButton(onClick = {
                        PackageHelper.copyToClipboard(context, "Scene", SCENE_WEBSITE)
                        onShowMessage(linkCopiedMsg)
                    }) {
                        Icon(Icons.Rounded.ContentCopy, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.manage_copy_link))
                    }
                }
            }

            OutlinedGroupBox(
                title = stringResource(R.string.manage_download),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = {
                        if (!PackageHelper.openUrl(context, SCENE_DOWNLOAD)) {
                            onShowMessage(browserFailedMsg)
                        }
                    }) {
                        Icon(Icons.Rounded.Download, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.action_open))
                    }
                    TextButton(onClick = {
                        PackageHelper.copyToClipboard(context, "Scene Download", SCENE_DOWNLOAD)
                        onShowMessage(downloadLinkCopiedMsg)
                    }) {
                        Icon(Icons.Rounded.ContentCopy, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.manage_copy_link))
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlinedGroupBox(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            content()
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 14.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 6.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShizukuCard(
    shizukuStatus: ShizukuStatus,
    shizukuPkgStatus: PackageStatus,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shizukuCannotOpenMsg = stringResource(R.string.shizuku_cannot_open)
    val installShizukuFirstMsg = stringResource(R.string.manage_install_shizuku_first)
    val startShizukuFirstMsg = stringResource(R.string.manage_start_shizuku_first)
    val devOptionsFailedMsg = stringResource(R.string.manage_dev_options_failed)

    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Shizuku", style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.manage_package_label, AppPreferences.SHIZUKU_PACKAGE),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val unknownStr = stringResource(R.string.unknown)
            val shizukuVerText = if (shizukuPkgStatus.installed) {
                val verStr = (shizukuPkgStatus.versionName ?: unknownStr) +
                    (shizukuPkgStatus.versionCode?.let { " ($it)" } ?: "")
                stringResource(R.string.manage_shizuku_version_installed, verStr)
            } else {
                stringResource(R.string.manage_shizuku_version_not_installed)
            }
            val statusLabel = stringResource(shizukuStatus.labelRes())
            Text(
                text = stringResource(R.string.manage_shizuku_state_line, statusLabel, shizukuVerText),
                style = MaterialTheme.typography.bodyMedium,
                color = if (shizukuStatus == ShizukuStatus.AUTHORIZED) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!PackageHelper.openApp(context, AppPreferences.SHIZUKU_PACKAGE)) {
                            onShowMessage(shizukuCannotOpenMsg)
                        }
                    },
                    enabled = shizukuPkgStatus.installed && shizukuPkgStatus.hasLaunchIntent
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.action_open))
                }

                if (shizukuStatus != ShizukuStatus.AUTHORIZED) {
                    FilledTonalButton(
                        onClick = {
                            when (shizukuStatus) {
                                ShizukuStatus.NOT_INSTALLED ->
                                    onShowMessage(installShizukuFirstMsg)
                                ShizukuStatus.NOT_RUNNING ->
                                    onShowMessage(startShizukuFirstMsg)
                                ShizukuStatus.UNAUTHORIZED -> ShizukuHelper.requestPermission()
                                ShizukuStatus.AUTHORIZED -> Unit
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Security, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.manage_request_auth))
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (!PackageHelper.openDeveloperOptions(context)) {
                            onShowMessage(devOptionsFailedMsg)
                        }
                    }
                ) {
                    Icon(Icons.Rounded.DeveloperMode, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.manage_dev_options))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = { PackageHelper.openUrl(context, SHIZUKU_WEBSITE) }) {
                    Text(stringResource(R.string.manage_website))
                }
                TextButton(onClick = { PackageHelper.openUrl(context, SHIZUKU_GITHUB) }) {
                    Text("GitHub Release")
                }
                TextButton(onClick = { PackageHelper.openUrl(context, SHIZUKU_PLAY) }) {
                    Text("Google Play")
                }
            }
        }
    }
}

private enum class ManageConfirmAction {
    UNINSTALL,
    CLEAR_DATA
}

private fun ShizukuStatus.labelRes(): Int = when (this) {
    ShizukuStatus.NOT_INSTALLED -> R.string.shizuku_status_not_installed
    ShizukuStatus.NOT_RUNNING -> R.string.shizuku_status_not_running
    ShizukuStatus.UNAUTHORIZED -> R.string.shizuku_status_unauthorized
    ShizukuStatus.AUTHORIZED -> R.string.shizuku_status_authorized
}

@Composable
fun ShizukuWarningBanner(
    status: ShizukuStatus,
    onRequestPermission: () -> Unit,
    onOpenShizuku: () -> Unit
) {
    val textRes = when (status) {
        ShizukuStatus.NOT_INSTALLED -> R.string.shizuku_banner_not_installed
        ShizukuStatus.NOT_RUNNING -> R.string.shizuku_banner_not_running
        ShizukuStatus.UNAUTHORIZED -> R.string.shizuku_banner_unauthorized
        ShizukuStatus.AUTHORIZED -> return
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(textRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (status == ShizukuStatus.UNAUTHORIZED) {
                    FilledTonalButton(onClick = onRequestPermission) {
                        Text(stringResource(R.string.shizuku_grant_now))
                    }
                } else if (status == ShizukuStatus.NOT_RUNNING) {
                    FilledTonalButton(onClick = onOpenShizuku) {
                        Text(stringResource(R.string.shizuku_open_app))
                    }
                }
            }
        }
    }
}
