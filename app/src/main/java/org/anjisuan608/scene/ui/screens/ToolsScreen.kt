package org.anjisuan608.scene.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.anjisuan608.scene.R
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.PackageHelper
import org.anjisuan608.scene.shizuku.DaemonFileState
import org.anjisuan608.scene.shizuku.ShizukuHelper
import org.anjisuan608.scene.shizuku.ShizukuStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolsScreen(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val shizukuStatus by ShizukuHelper.status.collectAsState()

    var fileState by remember { mutableStateOf(DaemonFileState(loading = true)) }
    var refreshTrigger by remember { mutableStateOf(0) }
    var confirmAction by remember { mutableStateOf<DaemonConfirmAction?>(null) }

    val needAuthStr = stringResource(R.string.shizuku_need_auth)
    val shizukuCannotOpenMsg = stringResource(R.string.shizuku_cannot_open)
    val deletedOkMsg = stringResource(R.string.tools_deleted_ok)
    val writtenOkMsg = stringResource(R.string.tools_written_ok)
    val actionFailedMsg = stringResource(R.string.manage_action_failed)

    LaunchedEffect(shizukuStatus, refreshTrigger) {
        ShizukuHelper.refreshState(context)
        fileState = if (shizukuStatus == ShizukuStatus.AUTHORIZED) {
            ShizukuHelper.inspectDaemonFile()
        } else {
            DaemonFileState(error = needAuthStr)
        }
    }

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

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
                            Text("scene-daemon", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = AppPreferences.SCENE_DAEMON_PATH,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { refreshTrigger++ }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                        }
                    }

                    when {
                        fileState.loading -> {
                            Text(stringResource(R.string.tools_loading), style = MaterialTheme.typography.bodyMedium)
                        }
                        fileState.error != null -> {
                            Text(
                                text = stringResource(R.string.manage_status_error, fileState.error!!),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        !fileState.exists -> {
                            Text(
                                text = stringResource(R.string.tools_file_missing),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.tools_file_exists),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.tools_owner, fileState.owner),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(R.string.tools_group, fileState.group),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(
                                    R.string.tools_rwx,
                                    fileState.ownerPerm,
                                    fileState.groupPerm,
                                    fileState.otherPerm
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { confirmAction = DaemonConfirmAction.DELETE },
                            enabled = shizukuStatus == ShizukuStatus.AUTHORIZED && fileState.exists,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Icon(Icons.Rounded.DeleteForever, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.tools_delete_file),
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        FilledTonalButton(
                            onClick = { confirmAction = DaemonConfirmAction.WRITE_EMPTY },
                            enabled = shizukuStatus == ShizukuStatus.AUTHORIZED
                        ) {
                            Icon(Icons.Rounded.Create, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.tools_write_empty),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    confirmAction?.let { action ->
        val (title, text) = when (action) {
            DaemonConfirmAction.DELETE ->
                stringResource(R.string.tools_confirm_delete_title) to
                    stringResource(R.string.tools_confirm_delete_msg, AppPreferences.SCENE_DAEMON_PATH)
            DaemonConfirmAction.WRITE_EMPTY ->
                stringResource(R.string.tools_confirm_write_title) to
                    stringResource(R.string.tools_confirm_write_msg, AppPreferences.SCENE_DAEMON_PATH)
        }
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmAction = null
                        scope.launch {
                            val result = when (action) {
                                DaemonConfirmAction.DELETE -> ShizukuHelper.deleteDaemonFile()
                                DaemonConfirmAction.WRITE_EMPTY -> ShizukuHelper.writeEmptyDaemonFile()
                            }
                            result.onSuccess {
                                onShowMessage(
                                    if (action == DaemonConfirmAction.DELETE) deletedOkMsg else writtenOkMsg
                                )
                            }.onFailure { err ->
                                onShowMessage(err.message ?: actionFailedMsg)
                            }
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

private enum class DaemonConfirmAction {
    DELETE,
    WRITE_EMPTY
}
