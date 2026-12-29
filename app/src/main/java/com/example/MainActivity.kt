package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.PrayerTimeCalculator
import com.example.data.QuranMetadata
import com.example.ui.components.MainNavTab
import com.example.ui.components.NoorBottomNavigationBar
import com.example.ui.components.NoorNavigationRail
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.BrowseQuranScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.GoToPageBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JourneyMapScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.ReadingModeScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorAlQuranTheme
import com.example.ui.theme.NoorEmerald
import com.example.viewmodel.NoorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorAlQuranApp()
        }
    }
}

@Composable
private fun NoorAlQuranApp(
    viewModel: NoorViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MainNavTab.HOME.route

    var showNameDialog by remember { mutableStateOf(false) }
    var showDailyGoalDialog by remember { mutableStateOf(false) }
    var showPrayerCityDialog by remember { mutableStateOf(false) }
    var isAppInForeground by remember { mutableStateOf(true) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppInForeground = true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> isAppInForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setReadingContext(inForeground = false, onReadingScreen = false)
        }
    }

    val isOnReadingScreen = currentRoute == "reader" || currentRoute == "reading_mode"
    LaunchedEffect(isAppInForeground, isOnReadingScreen) {
        viewModel.setReadingContext(
            inForeground = isAppInForeground,
            onReadingScreen = isOnReadingScreen
        )
    }

    val darkTheme = state.prefs.appearanceMode == "DARK"
    val showBottomBar = currentRoute in setOf(
        MainNavTab.HOME.route,
        MainNavTab.QURAN.route,
        MainNavTab.AUDIO.route,
        MainNavTab.JOURNEY.route,
        MainNavTab.PROGRESS.route,
        MainNavTab.SETTINGS.route
    )

    val bottomBarDark = when (currentRoute) {
        MainNavTab.QURAN.route,
        MainNavTab.JOURNEY.route -> true
        MainNavTab.HOME.route -> state.prefs.homeStyle == "CLASSIC" || darkTheme
        MainNavTab.AUDIO.route -> true
        else -> false
    }

    fun navigateTopTab(tab: MainNavTab) {
        navController.navigate(tab.route) {
            popUpTo(MainNavTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NoorAlQuranTheme(darkTheme = darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded && showBottomBar) {
                    NoorNavigationRail(
                        currentRoute = currentRoute,
                        onSelect = ::navigateTopTab,
                        darkMode = bottomBarDark
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    bottomBar = {
                        if (!isExpanded && showBottomBar) {
                            NoorBottomNavigationBar(
                                currentRoute = currentRoute,
                                onSelect = ::navigateTopTab,
                                darkMode = bottomBarDark,
                                nightAudioStyle = currentRoute == MainNavTab.AUDIO.route
                            )
                        }
                    }
                ) { innerPadding ->
                    // Screens handle their own status/nav edge-to-edge padding; apply only bottom padding for the nav bar
                    val bottomPad = innerPadding.calculateBottomPadding()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (showBottomBar) bottomPad else 0.dp)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = MainNavTab.HOME.route
                        ) {
                            composable(MainNavTab.HOME.route) {
                                HomeScreen(
                                    state = state,
                                    onOpenBrowse = { navigateTopTab(MainNavTab.QURAN) },
                                    onOpenSurah = { surahNum, ayahNum ->
                                        viewModel.openSurah(surahNum, ayahNum)
                                        navController.navigate("reader")
                                    },
                                    onOpenAudio = { navigateTopTab(MainNavTab.AUDIO) },
                                    onPlayVerse = { s, a ->
                                        viewModel.playVerse(s, a)
                                    },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onOpenTasbih = { navController.navigate("tasbih") },
                                    onOpenDua = { navController.navigate("dua") },
                                    onOpenProgress = { navigateTopTab(MainNavTab.PROGRESS) },
                                    onOpenSettings = { navigateTopTab(MainNavTab.SETTINGS) },
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onSwitchHomeStyle = {
                                        val next = if (state.prefs.homeStyle == "CLASSIC") "DAILY" else "CLASSIC"
                                        viewModel.setHomeStyle(next)
                                    },
                                    onShareVerse = { title, text ->
                                        viewModel.shareText(context, title, text)
                                    },
                                    onRetryQuranDownload = viewModel::retryQuranDownload,
                                    onOpenPrayerPicker = { showPrayerCityDialog = true }
                                )
                            }

                            composable(MainNavTab.QURAN.route) {
                                BrowseQuranScreen(
                                    state = state,
                                    onOpenSurah = { surahNum, ayahNum ->
                                        viewModel.openSurah(surahNum, ayahNum)
                                        navController.navigate("reader")
                                    },
                                    onOpenPage = { page ->
                                        viewModel.openPage(page)
                                        navController.navigate("reading_mode")
                                    },
                                    onOpenGoToPage = { viewModel.setGoToPageSheetVisible(true) },
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }

                            composable("reader") {
                                val surahNum = state.selectedSurahNumber
                                val ayahs = state.surahAyahs[surahNum]
                                    ?: viewModel.getAyahsForSurah(surahNum)
                                QuranReaderScreen(
                                    state = state,
                                    surahNumber = surahNum,
                                    ayahs = ayahs,
                                    onBack = { navController.popBackStack() },
                                    onOpenReadingMode = { navController.navigate("reading_mode") },
                                    onOpenGoToPage = { viewModel.setGoToPageSheetVisible(true) },
                                    onOpenAudioPlayer = { navigateTopTab(MainNavTab.AUDIO) },
                                    onPlayAyah = { s, a -> viewModel.playVerse(s, a) },
                                    onToggleMemorized = viewModel::toggleAyahMemorized,
                                    onMarkSurahMemorized = viewModel::markSurahMemorized,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onFontSizeChange = viewModel::setArabicFontSize,
                                    onToggleNightMode = viewModel::toggleDarkMode,
                                    onShare = { title, text -> viewModel.shareText(context, title, text) }
                                )
                            }

                            composable("reading_mode") {
                                val page = state.selectedPageNumber
                                val pageAyahs = remember(page, state.surahAyahs) {
                                    viewModel.getAyahsForPage(page)
                                }
                                ReadingModeScreen(
                                    state = state,
                                    page = page,
                                    ayahs = pageAyahs,
                                    onBack = { navController.popBackStack() },
                                    onPageChange = viewModel::openPage,
                                    onOpenGoToPage = { viewModel.setGoToPageSheetVisible(true) },
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onShare = { title, text -> viewModel.shareText(context, title, text) }
                                )
                            }

                            composable(MainNavTab.AUDIO.route) {
                                AudioPlayerScreen(
                                    state = state,
                                    onBack = { navigateTopTab(MainNavTab.HOME) },
                                    onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                                    onNext = viewModel.audioManager::nextAyah,
                                    onPrevious = viewModel.audioManager::previousAyah,
                                    onSeek = viewModel.audioManager::seekTo,
                                    onToggleLoop = viewModel.audioManager::toggleLoopAyah,
                                    onCycleRepeat = viewModel.audioManager::cycleRepeatTarget,
                                    onCycleSpeed = {
                                        val next = when (state.audio.playbackSpeed) {
                                            0.75f -> 1.0f
                                            1.0f -> 1.25f
                                            1.25f -> 1.5f
                                            else -> 0.75f
                                        }
                                        viewModel.audioManager.setSpeed(next)
                                    },
                                    onCycleSleepTimer = {
                                        val next = when (state.audio.sleepTimerMinutes) {
                                            null -> 15
                                            15 -> 30
                                            30 -> 60
                                            else -> null
                                        }
                                        viewModel.audioManager.setSleepTimer(next)
                                    },
                                    onSelectReciter = viewModel::setDefaultReciter,
                                    onOpenAllReciters = { navController.navigate("reciters") },
                                    onDownloadSurah = viewModel::downloadSurah,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onShare = { title, text -> viewModel.shareText(context, title, text) },
                                    onDismissError = viewModel.audioManager::clearError
                                )
                            }

                            composable("reciters") {
                                RecitersScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSetDefaultReciter = viewModel::setDefaultReciter,
                                    onPreviewReciter = { reciterId ->
                                        viewModel.audioManager.playAyah(
                                            surahNumber = state.audio.surahNumber,
                                            ayahNumber = state.audio.ayahNumber,
                                            reciterId = reciterId,
                                            bitrateKbps = state.prefs.audioQualityKbps
                                        )
                                    },
                                    onDownloadCurrentSurah = viewModel::downloadSurah,
                                    onDeleteDownloadedSurah = viewModel.audioManager::deleteDownloadedSurah
                                )
                            }

                            composable(MainNavTab.JOURNEY.route) {
                                JourneyMapScreen(
                                    state = state,
                                    onOpenSurah = { s, a ->
                                        viewModel.openSurah(s, a)
                                        navController.navigate("reader")
                                    },
                                    onOpenAchievements = { navController.navigate("achievements") }
                                )
                            }

                            composable("achievements") {
                                AchievementsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MainNavTab.PROGRESS.route) {
                                ProgressScreen(
                                    state = state,
                                    onOpenSurah = { s, a ->
                                        viewModel.openSurah(s, a)
                                        navController.navigate("reader")
                                    },
                                    onOpenSettings = { navigateTopTab(MainNavTab.SETTINGS) },
                                    onEditDailyGoal = { showDailyGoalDialog = true }
                                )
                            }

                            composable(MainNavTab.SETTINGS.route) {
                                SettingsScreen(
                                    state = state,
                                    onBack = { navigateTopTab(MainNavTab.HOME) },
                                    onOpenReciters = { navController.navigate("reciters") },
                                    onEditName = { showNameDialog = true },
                                    onSetAppearance = viewModel::setAppearanceMode,
                                    onSetArabicFont = viewModel::setArabicFont,
                                    onSetFontSize = viewModel::setArabicFontSize,
                                    onSetAudioQuality = viewModel::setAudioQuality,
                                    onSetWifiOnly = viewModel::setWifiOnly,
                                    onSetBiometric = viewModel::setBiometricLock,
                                    onSetNotifications = viewModel::setNotificationsEnabled,
                                    onClearCaches = viewModel::clearAllCaches,
                                    onResetProgress = viewModel::resetProgress,
                                    onShareApp = {
                                        viewModel.shareText(
                                            context,
                                            "طريق النور - Tariq AlNoor",
                                            "Explore طريق النور - Tariq AlNoor: offline Uthmani Quran reading, real memorization tracking, and 18 world-renowned reciters."
                                        )
                                    }
                                )
                            }

                            composable("tasbih") {
                                TasbihScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onUpdateTasbih = viewModel::updateTasbih
                                )
                            }

                            composable("dua") {
                                DuaScreen(
                                    onBack = { navController.popBackStack() },
                                    onShare = { title, text -> viewModel.shareText(context, title, text) }
                                )
                            }
                        }
                    }
                }
            }

            if (state.showGoToPageSheet) {
                GoToPageBottomSheet(
                    state = state,
                    onDismiss = { viewModel.setGoToPageSheetVisible(false) },
                    onSelectPage = { page ->
                        viewModel.openPage(page)
                        if (currentRoute != "reading_mode") {
                            navController.navigate("reading_mode")
                        }
                    },
                    onSelectSurah = { surahNum ->
                        viewModel.openSurah(surahNum, 1)
                        if (currentRoute != "reader") {
                            navController.navigate("reader")
                        }
                    },
                    onToggleNightMode = viewModel::toggleDarkMode,
                    onFontSizeChange = viewModel::setArabicFontSize,
                    onBookmarkPage = { p ->
                        val meta = QuranMetadata.getSurahForPage(p)
                        viewModel.toggleBookmark(meta.number, 1, p, "Page $p • ${meta.englishName}")
                    }
                )
            }

            if (showNameDialog) {
                var inputName by remember(state.prefs.userName) { mutableStateOf(state.prefs.userName) }
                AlertDialog(
                    onDismissRequest = { showNameDialog = false },
                    title = { Text("Your Name", fontFamily = DisplaySerifFontFamily, fontWeight = FontWeight.Bold) },
                    text = {
                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            singleLine = true,
                            label = { Text("Display Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.setUserName(inputName)
                            showNameDialog = false
                        }) { Text("Save") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showDailyGoalDialog) {
                var goalFloat by remember(state.prefs.dailyGoal) {
                    mutableFloatStateOf(state.prefs.dailyGoal.toFloat())
                }
                AlertDialog(
                    onDismissRequest = { showDailyGoalDialog = false },
                    title = { Text("Daily Memorization Goal", fontFamily = DisplaySerifFontFamily, fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text("${goalFloat.toInt()} ayahs per day", fontWeight = FontWeight.Bold, color = NoorEmerald)
                            Spacer(modifier = Modifier.height(8.dp))
                            Slider(
                                value = goalFloat,
                                onValueChange = { goalFloat = it },
                                valueRange = 1f..50f
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.setDailyGoal(goalFloat.toInt())
                            showDailyGoalDialog = false
                        }) { Text("Save Goal") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDailyGoalDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showPrayerCityDialog) {
                AlertDialog(
                    onDismissRequest = { showPrayerCityDialog = false },
                    title = { Text("Select City for Prayer Times", fontFamily = DisplaySerifFontFamily, fontWeight = FontWeight.Bold) },
                    text = {
                        LazyColumn(modifier = Modifier.height(260.dp)) {
                            items(PrayerTimeCalculator.cities) { city ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.setPrayerCity(city)
                                            showPrayerCityDialog = false
                                        }
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = city.displayLabel,
                                        fontWeight = if (city.name == state.prefs.prayerCity) FontWeight.Bold else FontWeight.Normal,
                                        color = if (city.name == state.prefs.prayerCity) NoorEmerald else androidx.compose.ui.graphics.Color.Unspecified
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showPrayerCityDialog = false }) { Text("Close") }
                    }
                )
            }
        }
    }
}
