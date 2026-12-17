package org.anjisuan608.scene

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.data.PackageHelper
import org.anjisuan608.scene.ui.theme.SceneManagerTheme

private const val GITHUB_REPO_URL = "https://github.com/anjisuan608/Scene-Manager"

class AboutActivity : AppCompatActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPreferences.init(this)
        enableEdgeToEdge()
        setContent {
            SceneManagerTheme {
                val context = LocalContext.current
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(R.string.title_about)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back)
                                    )
                                }
                            }
                        )
                    }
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
                                Column {
                                    ListItem(
                                        headlineContent = { Text(stringResource(R.string.app_name)) },
                                        supportingContent = {
                                            Text(
                                                stringResource(
                                                    R.string.about_version,
                                                    BuildConfig.VERSION_NAME,
                                                    BuildConfig.VERSION_CODE
                                                )
                                            )
                                        },
                                        leadingContent = {
                                            Icon(
                                                Icons.Rounded.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    )
                                    HorizontalDivider()
                                    ListItem(
                                        headlineContent = { Text(stringResource(R.string.about_compliance_title)) },
                                        supportingContent = {
                                            Text(stringResource(R.string.about_compliance_desc))
                                        },
                                        leadingContent = {
                                            Icon(
                                                Icons.Rounded.Gavel,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    )
                                }
                            }

                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    ListItem(
                                        headlineContent = { Text(stringResource(R.string.about_github)) },
                                        supportingContent = { Text(GITHUB_REPO_URL) },
                                        leadingContent = {
                                            Icon(
                                                Icons.Rounded.Code,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        trailingContent = {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null
                                            )
                                        },
                                        modifier = Modifier.clickable {
                                            PackageHelper.openUrl(context, GITHUB_REPO_URL)
                                        }
                                    )
                                    HorizontalDivider()
                                    ListItem(
                                        headlineContent = { Text(stringResource(R.string.about_license)) },
                                        supportingContent = {
                                            Text("MIT License\nCopyright (c) 2026 anjisuan608 <anjisuan608@petalmail.com>")
                                        },
                                        leadingContent = {
                                            Icon(
                                                Icons.Rounded.Description,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
