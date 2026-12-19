package org.anjisuan608.scene

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.anjisuan608.scene.data.AppPreferences
import org.anjisuan608.scene.shizuku.ShizukuHelper
import org.anjisuan608.scene.ui.screens.HomeScreen
import org.anjisuan608.scene.ui.screens.ManageScreen
import org.anjisuan608.scene.ui.screens.SettingsScreen
import org.anjisuan608.scene.ui.screens.ToolsScreen
import org.anjisuan608.scene.ui.theme.SceneManagerTheme

enum class MainTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    HOME("home", R.string.tab_home, Icons.Rounded.Home),
    MANAGE("manage", R.string.tab_manage, Icons.Rounded.Apps),
    TOOLS("tools", R.string.tab_tools, Icons.Rounded.Build),
    SETTINGS("settings", R.string.tab_settings, Icons.Rounded.Settings);

    companion object {
        fun fromRoute(route: String?): MainTab =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}

class MainActivity : AppCompatActivity() {

    private var currentTabState by mutableStateOf(MainTab.HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPreferences.init(this)
        ShizukuHelper.init(this)
        handleShortcutIntent(intent)

        enableEdgeToEdge()
        setContent {
            SceneManagerTheme {
                MainScreen(
                    selectedTab = currentTabState,
                    onSelectTab = { currentTabState = it },
                    onOpenAbout = { startActivity(Intent(this, AboutActivity::class.java)) },
                    onOpenAdvanced = { startActivity(Intent(this, AdvancedActivity::class.java)) }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        ShizukuHelper.refreshState(this)
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val target = intent?.getStringExtra("target_tab")
        if (!target.isNullOrBlank()) {
            currentTabState = MainTab.fromRoute(target)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAdvanced: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = selectedTab != MainTab.HOME) {
        onSelectTab(MainTab.HOME)
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (isTablet) {
            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                Spacer(modifier = Modifier.weight(1f))
                MainTab.entries.forEach { tab ->
                    val label = stringResource(tab.labelRes)
                    NavigationRailItem(
                        selected = selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (selectedTab == MainTab.HOME) {
                                stringResource(R.string.app_name)
                            } else {
                                stringResource(selectedTab.labelRes)
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isTablet) {
                    CompactBottomNavigationBar(
                        selectedTab = selectedTab,
                        onSelectTab = onSelectTab
                    )
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier.padding(innerPadding),
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val enterOffset = if (forward) { full: Int -> full / 5 } else { full: Int -> -full / 5 }
                    val exitOffset = if (forward) { full: Int -> -full / 5 } else { full: Int -> full / 5 }
                    (slideInHorizontally(initialOffsetX = enterOffset) + fadeIn())
                        .togetherWith(slideOutHorizontally(targetOffsetX = exitOffset) + fadeOut())
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.HOME -> HomeScreen(
                        onNavigateToManage = { onSelectTab(MainTab.MANAGE) },
                        onNavigateToTools = { onSelectTab(MainTab.TOOLS) },
                        onNavigateToSettings = { onSelectTab(MainTab.SETTINGS) },
                        onOpenAbout = onOpenAbout
                    )
                    MainTab.MANAGE -> ManageScreen(onShowMessage = showMessage)
                    MainTab.TOOLS -> ToolsScreen(onShowMessage = showMessage)
                    MainTab.SETTINGS -> SettingsScreen(
                        onOpenAdvanced = onOpenAdvanced,
                        onOpenAbout = onOpenAbout
                    )
                }
            }
        }
    }
}

/**
 * Compact 60.dp bottom navigation bar (75% of standard 80.dp MD3 NavigationBar height).
 */
@Composable
private fun CompactBottomNavigationBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    Surface(
        color = NavigationBarDefaults.containerColor,
        tonalElevation = NavigationBarDefaults.Elevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .height(60.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val label = stringResource(tab.labelRes)
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    icon = { Icon(tab.icon, contentDescription = label) },
                    label = { Text(label) }
                )
            }
        }
    }
}
