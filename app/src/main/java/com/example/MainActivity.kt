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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.screens.SettingsSection
import com.example.ui.theme.ChessGreen
import com.example.ui.theme.LeatherBackdrop
import com.example.ui.theme.MahoganyVoid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarChessTheme
import com.example.ui.viewmodel.WarChessViewModel

private enum class AppDestination {
    HOME,
    BATTLE,
    GUIDE,
    SETTINGS,
    ABOUT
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

    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var activeGuideSection by rememberSaveable { mutableStateOf(GuideSubTab.UNITS) }
    var activeSettingsSection by rememberSaveable { mutableStateOf(SettingsSection.OVERVIEW) }
    var settingsOpenedDirectly by rememberSaveable { mutableStateOf(false) }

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

    val handleBackNavigation: () -> Unit = {
        when (destination) {
            AppDestination.HOME -> Unit
            AppDestination.SETTINGS -> {
                if (activeSettingsSection != SettingsSection.OVERVIEW && !settingsOpenedDirectly) {
                    activeSettingsSection = SettingsSection.OVERVIEW
                } else {
                    destination = AppDestination.HOME
                    settingsOpenedDirectly = false
                }
            }
            AppDestination.BATTLE,
            AppDestination.GUIDE,
            AppDestination.ABOUT -> {
                destination = AppDestination.HOME
            }
        }
    }

    if (destination != AppDestination.HOME) {
        BackHandler(onBack = handleBackNavigation)
    }

    val topBarTitle = when (destination) {
        AppDestination.HOME -> stringResource(R.string.app_name)
        AppDestination.BATTLE -> "میدان نبرد"
        AppDestination.GUIDE -> activeGuideSection.label
        AppDestination.SETTINGS -> activeSettingsSection.title
        AppDestination.ABOUT -> "درباره و دستاوردها"
    }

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
                    if (destination == AppDestination.HOME) {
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
                    } else {
                        IconButton(
                            onClick = handleBackNavigation,
                            modifier = Modifier.testTag("topbar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = Color.White
                            )
                        }
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (destination == AppDestination.HOME) {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = null,
                                tint = ChessGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    if (destination == AppDestination.BATTLE) {
                        IconButton(
                            onClick = {
                                activeSettingsSection = SettingsSection.OVERVIEW
                                settingsOpenedDirectly = false
                                destination = AppDestination.SETTINGS
                            },
                            modifier = Modifier.testTag("battle_quick_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "تنظیمات نبرد",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MahoganyVoid.copy(alpha = 0.92f),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (destination) {
                AppDestination.HOME -> HomeScreen(
                    viewModel = vm,
                    onNavigateToBattle = { destination = AppDestination.BATTLE },
                    onNavigateToGuide = { section ->
                        activeGuideSection = section
                        destination = AppDestination.GUIDE
                    },
                    onNavigateToSettings = { section ->
                        activeSettingsSection = section
                        settingsOpenedDirectly = section != SettingsSection.OVERVIEW
                        destination = AppDestination.SETTINGS
                    },
                    onNavigateToAbout = { destination = AppDestination.ABOUT }
                )
                AppDestination.BATTLE -> BattleScreen(viewModel = vm)
                AppDestination.GUIDE -> GuideScreen(
                    viewModel = vm,
                    activeSection = activeGuideSection,
                    onSelectSection = { activeGuideSection = it },
                    onLaunchEndgame = { scenario ->
                        vm.startEndgameDrill(scenario)
                        destination = AppDestination.BATTLE
                    }
                )
                AppDestination.SETTINGS -> SettingsScreen(
                    viewModel = vm,
                    playUpdateLauncher = playUpdateLauncher,
                    activeSection = activeSettingsSection,
                    onSelectSection = { section ->
                        activeSettingsSection = section
                        settingsOpenedDirectly = false
                    }
                )
                AppDestination.ABOUT -> AboutScreen(
                    viewModel = vm,
                    onNavigateToGuide = {
                        activeGuideSection = GuideSubTab.UNITS
                        destination = AppDestination.GUIDE
                    },
                    onNavigateToSettings = {
                        activeSettingsSection = SettingsSection.OVERVIEW
                        settingsOpenedDirectly = false
                        destination = AppDestination.SETTINGS
                    }
                )
            }
        }
    }
}
