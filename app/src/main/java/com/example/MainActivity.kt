package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.GeminiTacticalRepository
import com.example.data.CloudSyncRepository
import com.example.data.LocalPreferencesRepository
import com.example.data.PlayUpdateManager
import com.example.data.PlayUpdateUiState
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BattleScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.GuideSubTab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.LeatherBackdrop
import com.example.ui.theme.MahoganyVoid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarChessTheme
import com.example.ui.viewmodel.WarChessViewModel

private enum class WarChessTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BATTLE(R.string.tab_battle, Icons.Filled.MilitaryTech, Icons.Outlined.MilitaryTech, "nav_battle"),
    GUIDE(R.string.tab_guide, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_guide"),
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
    ABOUT(R.string.tab_about, Icons.Filled.Info, Icons.Outlined.Info, "nav_about")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WarChessTheme {
                    LeatherBackdrop {
                        WarChessApp()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarChessApp() {
    val vm: WarChessViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                WarChessViewModel(
                    localPrefs = LocalPreferencesRepository(app),
                    cloudSync = CloudSyncRepository(app),
                    geminiRepo = GeminiTacticalRepository(),
                    playUpdateManager = PlayUpdateManager(app)
                )
            }
        }
    )

    var currentTab by rememberSaveable { mutableStateOf(WarChessTab.HOME) }
    var requestedGuideSubTab by rememberSaveable { mutableStateOf(GuideSubTab.UNITS) }
    val localStats by vm.localStats.collectAsStateWithLifecycle()
    val playUpdateState by vm.playUpdateState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val playUpdateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { /* Flexible update handles completion via InstallStateUpdatedListener */ }

    LaunchedEffect(playUpdateState) {
        if (playUpdateState is PlayUpdateUiState.ReadyToInstall) {
            val result = snackbarHostState.showSnackbar(
                message = "آپدیت کم‌حجم گوگل پلی آماده نصب است.",
                actionLabel = "نصب"
            )
            if (result == SnackbarResult.ActionPerformed) {
                vm.completePlayUpdate()
            }
        }
    }

    if (currentTab != WarChessTab.HOME) {
        BackHandler { currentTab = WarChessTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(snackbarData = data)
                }
            },
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(start = 10.dp)
                        ) {
                            Text(
                                text = "امتیاز ${localStats.rating}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = null,
                                tint = ChessGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MahoganyVoid.copy(alpha = 0.92f),
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MahoganyVoid.copy(alpha = 0.96f)
                    ) {
                        WarChessTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChessGreen,
                                    selectedTextColor = ChessGreen,
                                    indicatorColor = ChessGreen.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.titleRes),
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MahoganyVoid.copy(alpha = 0.95f)
                    ) {
                        WarChessTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        WarChessTab.HOME -> HomeScreen(
                            viewModel = vm,
                            onNavigateToBattle = { currentTab = WarChessTab.BATTLE },
                            onNavigateToPuzzles = {
                                requestedGuideSubTab = GuideSubTab.PUZZLES
                                currentTab = WarChessTab.GUIDE
                            },
                            onNavigateToEndgames = {
                                requestedGuideSubTab = GuideSubTab.ENDGAMES
                                currentTab = WarChessTab.GUIDE
                            }
                        )
                        WarChessTab.BATTLE -> BattleScreen(viewModel = vm)
                        WarChessTab.GUIDE -> GuideScreen(
                            viewModel = vm,
                            initialSubTab = requestedGuideSubTab,
                            onLaunchEndgame = { scenario ->
                                vm.startEndgameDrill(scenario)
                                currentTab = WarChessTab.BATTLE
                            }
                        )
                        WarChessTab.SETTINGS -> SettingsScreen(
                            viewModel = vm,
                            playUpdateLauncher = playUpdateLauncher
                        )
                        WarChessTab.ABOUT -> AboutScreen(
                            viewModel = vm,
                            onNavigateToGuide = {
                                requestedGuideSubTab = GuideSubTab.UNITS
                                currentTab = WarChessTab.GUIDE
                            },
                            onNavigateToSettings = { currentTab = WarChessTab.SETTINGS }
                        )
                    }
                }
            }
        }
    }
}
