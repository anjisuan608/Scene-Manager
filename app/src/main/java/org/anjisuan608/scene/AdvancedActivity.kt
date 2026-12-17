package org.anjisuan608.scene

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.ui.theme.SceneManagerTheme

class AdvancedActivity : AppCompatActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPreferences.init(this)
        enableEdgeToEdge()
        setContent {
            SceneManagerTheme {
                val savedPackage by AppPreferences.scenePackage.collectAsState()
                var packageInput by remember(savedPackage) { mutableStateOf(savedPackage) }
                var validationError by remember { mutableStateOf<String?>(null) }
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(R.string.title_advanced)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back)
                                    )
                                }
                            }
                        )
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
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
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.advanced_custom_pkg_title),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = stringResource(R.string.advanced_custom_pkg_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    OutlinedTextField(
                                        value = packageInput,
                                        onValueChange = {
                                            packageInput = it
                                            validationError = null
                                        },
                                        label = { Text(stringResource(R.string.advanced_pkg_label)) },
                                        placeholder = { Text(AppPreferences.DEFAULT_SCENE_PACKAGE) },
                                        singleLine = true,
                                        isError = validationError != null,
                                        supportingText = validationError?.let { err -> { Text(err) } },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(
                                            onClick = {
                                                val trimmed = packageInput.trim()
                                                if (!AppPreferences.isValidPackageName(trimmed)) {
                                                    validationError = getString(R.string.advanced_pkg_invalid)
                                                    return@Button
                                                }
                                                AppPreferences.setScenePackage(this@AdvancedActivity, trimmed)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        getString(R.string.advanced_pkg_saved, trimmed)
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Save, null, Modifier.size(18.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text(stringResource(R.string.action_save))
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                AppPreferences.resetScenePackage(this@AdvancedActivity)
                                                packageInput = AppPreferences.DEFAULT_SCENE_PACKAGE
                                                validationError = null
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        getString(R.string.advanced_pkg_reset)
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Rounded.RestartAlt, null, Modifier.size(18.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text(stringResource(R.string.action_reset))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
