package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.Reciter
import com.example.ui.LoveQuranViewModel
import com.example.ui.components.BrandSplashScreen
import com.example.ui.components.LoveQuranWordmark
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.ScenicBackground
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LoveQuranTheme
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object RecitersRoute
@Serializable object ReaderRoute
@Serializable object PlaylistsRoute
@Serializable object InsightsRoute
@Serializable object SearchRoute
@Serializable object SettingsRoute

private data class TopLevelTab<T : Any>(
    val route: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as LoveQuranApplication
        setContent {
            LoveQuranTheme {
                val viewModel: LoveQuranViewModel = viewModel(
                    factory = LoveQuranViewModel.Factory(app.repository, app.playerController)
                )
                LoveQuranRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LoveQuranRoot(viewModel: LoveQuranViewModel) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(650L)
        showSplash = false
    }

    val reciters by viewModel.reciters.collectAsStateWithLifecycle()
    val recitersLoading by viewModel.recitersLoading.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val readingPosition by viewModel.readingPosition.collectAsStateWithLifecycle()
    val lastPlayback by viewModel.lastPlayback.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val favouriteReciterIds by viewModel.favouriteReciterIds.collectAsStateWithLifecycle()
    val favouriteSurahNumbers by viewModel.favouriteSurahNumbers.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val listeningStats by viewModel.listeningStats.collectAsStateWithLifecycle()
    val playCounts by viewModel.playCounts.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val selectedReciterId by viewModel.selectedReciterId.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()

    val currentReciter = remember(reciters, selectedReciterId) {
        reciters.firstOrNull { it.id == selectedReciterId } ?: reciters.first()
    }
    val popularReciters = remember(reciters) {
        reciters.filter { it.isPopular }.ifEmpty { reciters.take(12) }
    }
    val favouriteReciters = remember(reciters, favouriteReciterIds) {
        reciters.filter { it.id in favouriteReciterIds }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var showFullPlayer by remember { mutableStateOf(false) }
    var pendingReciterDetail by remember { mutableStateOf<Reciter?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(playerState.errorMessage) {
        val err = playerState.errorMessage
        if (err != null && !showFullPlayer) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearPlayerError()
        }
    }

    val tabs = remember {
        listOf(
            TopLevelTab(HomeRoute, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            TopLevelTab(RecitersRoute, "Reciters", Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver, "nav_reciters"),
            TopLevelTab(ReaderRoute, "Reader", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_reader"),
            TopLevelTab(PlaylistsRoute, "Playlists", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_playlists"),
            TopLevelTab(InsightsRoute, "Insights", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "nav_insights")
        )
    }

    fun navigateTopTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isSearchOrSettings = currentDestination?.hasRoute<SearchRoute>() == true ||
        currentDestination?.hasRoute<SettingsRoute>() == true
    val hasMiniPlayer = playerState.currentTrack != null && !showFullPlayer
    val bottomListPadding = if (hasMiniPlayer) 104.dp else 20.dp

    Box(modifier = Modifier.fillMaxSize()) {
        // Persistent Moving Scenic Background
        ScenicBackground(
            theme = settings.backgroundTheme,
            animationsEnabled = settings.animationsEnabled
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = GlassSurface,
                        contentColor = SoftWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SoftWhite,
                                    selectedTextColor = SoftLavender,
                                    indicatorColor = RoyalPurple,
                                    unselectedIconColor = MutedGrey,
                                    unselectedTextColor = MutedGrey
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        if (!isSearchOrSettings && !readerState.isInReadingView) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                LoveQuranWordmark(showTagline = false)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { navController.navigate(SearchRoute) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("top_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Global Search",
                                            tint = SoftWhite
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { navController.navigate(SettingsRoute) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("top_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Settings",
                                            tint = SoftWhite
                                        )
                                    }
                                }
                            }
                        } else if (readerState.isInReadingView || isSearchOrSettings) {
                            Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail && !isSearchOrSettings) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepMidnightNavy.copy(alpha = 0.88f))
                            ) {
                                NavigationBar(
                                    containerColor = Color.Transparent,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    tabs.forEach { tab ->
                                        val selected = currentDestination?.hasRoute(tab.route::class) == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = SoftWhite,
                                                selectedTextColor = SoftLavender,
                                                indicatorColor = RoyalPurple,
                                                unselectedIconColor = MutedGrey,
                                                unselectedTextColor = MutedGrey
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        } else if (useNavigationRail) {
                            Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    currentReciter = currentReciter,
                                    isCurrentReciterFav = currentReciter.id in favouriteReciterIds,
                                    lastPlayback = lastPlayback,
                                    readingPosition = readingPosition,
                                    recentlyPlayed = recentlyPlayed,
                                    popularReciters = popularReciters,
                                    favouriteReciterIds = favouriteReciterIds,
                                    onContinueListening = { viewModel.continueLastListening() },
                                    onPlayReciterDefaultSurah = { reciter ->
                                        viewModel.playSurah(reciter.availableSurahs.firstOrNull() ?: 1, reciter)
                                    },
                                    onToggleFavouriteReciter = { viewModel.toggleFavouriteReciter(it) },
                                    onSelectReciter = { viewModel.selectReciter(it) },
                                    onOpenReciterDetails = { reciter ->
                                        pendingReciterDetail = reciter
                                        navigateTopTab(RecitersRoute)
                                    },
                                    onSeeAllReciters = { navigateTopTab(RecitersRoute) },
                                    onPlaySurahWithReciter = { surahNum, recId ->
                                        val rec = reciters.firstOrNull { it.id == recId } ?: currentReciter
                                        viewModel.playSurah(surahNum, rec)
                                    },
                                    onPlayCollection = { collection -> viewModel.playCollection(collection) },
                                    onResumeReading = { surahNum ->
                                        viewModel.openSurahInReader(surahNum)
                                        navigateTopTab(ReaderRoute)
                                    },
                                    bottomContentPadding = bottomListPadding
                                )
                            }

                            composable<RecitersRoute> {
                                RecitersScreen(
                                    reciters = reciters,
                                    isLoadingLive = recitersLoading,
                                    selectedReciterId = selectedReciterId,
                                    favouriteReciterIds = favouriteReciterIds,
                                    onSelectReciter = { viewModel.selectReciter(it) },
                                    onToggleFavouriteReciter = { viewModel.toggleFavouriteReciter(it) },
                                    onPlaySurahForReciter = { surahNum, reciter ->
                                        viewModel.playSurah(surahNum, reciter)
                                    },
                                    bottomContentPadding = bottomListPadding,
                                    initialDetailReciter = pendingReciterDetail,
                                    onClearInitialDetail = { pendingReciterDetail = null }
                                )
                            }

                            composable<ReaderRoute> {
                                ReaderScreen(
                                    readerState = readerState,
                                    surahs = surahs,
                                    settings = settings,
                                    readingPosition = readingPosition,
                                    bookmarks = bookmarks,
                                    activePlayingAyahGlobal = playerState.activeReaderAyahGlobal,
                                    onOpenSurah = { viewModel.openSurahInReader(it) },
                                    onOpenJuz = { viewModel.openJuzInReader(it) },
                                    onOpenPage = { viewModel.openPageInReader(it) },
                                    onCloseReader = { viewModel.closeReaderView() },
                                    onPlayFullSurah = { surahNum -> viewModel.playSurah(surahNum) },
                                    onPlayAyah = { ayah, list -> viewModel.playSingleAyahAndFollow(ayah, list) },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onSaveReadingMarker = { viewModel.saveAyahReadingMarker(it) },
                                    onToggleReaderLightMode = { viewModel.setReaderLightMode(it) },
                                    onChangeArabicFontSize = { viewModel.setArabicFontSize(it) },
                                    onChangeTranslation = { viewModel.reloadCurrentReaderWithTranslation(it) },
                                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    bottomContentPadding = bottomListPadding
                                )
                            }

                            composable<PlaylistsRoute> {
                                PlaylistsScreen(
                                    playlists = playlists,
                                    onPlayPlaylist = { pl, idx -> viewModel.playPlaylist(pl, idx) },
                                    onCreatePlaylist = { title, desc -> viewModel.createPlaylist(title, desc) },
                                    onRenamePlaylist = { id, title -> viewModel.renamePlaylist(id, title) },
                                    onDeletePlaylist = { id -> viewModel.deletePlaylist(id) },
                                    onAddSurahToPlaylist = { id, surah -> viewModel.addSurahToPlaylist(id, surah) },
                                    onRemoveSurahFromPlaylist = { id, surah -> viewModel.removeSurahFromPlaylist(id, surah) },
                                    onMoveTrack = { id, from, to -> viewModel.moveTrackInPlaylist(id, from, to) },
                                    bottomContentPadding = bottomListPadding
                                )
                            }

                            composable<InsightsRoute> {
                                InsightsScreen(
                                    listeningStats = listeningStats,
                                    playCounts = playCounts,
                                    recentlyPlayed = recentlyPlayed,
                                    favouriteReciters = favouriteReciters,
                                    favouriteSurahNumbers = favouriteSurahNumbers,
                                    readingPosition = readingPosition,
                                    onPlaySurah = { surahNum -> viewModel.playSurah(surahNum) },
                                    onOpenReciter = { reciter ->
                                        pendingReciterDetail = reciter
                                        navigateTopTab(RecitersRoute)
                                    },
                                    onOpenReader = { surahNum ->
                                        viewModel.openSurahInReader(surahNum)
                                        navigateTopTab(ReaderRoute)
                                    },
                                    bottomContentPadding = bottomListPadding
                                )
                            }

                            composable<SearchRoute> {
                                SearchScreen(
                                    searchState = searchState,
                                    reciters = reciters,
                                    surahs = surahs,
                                    playlists = playlists,
                                    recentSearches = recentSearches,
                                    onBack = { navController.popBackStack() },
                                    onQueryChange = { viewModel.updateSearchQuery(it) },
                                    onCommitRecentSearch = { viewModel.commitRecentSearch(it) },
                                    onClearRecentSearches = { viewModel.clearRecentSearches() },
                                    onPlaySurah = { surahNum -> viewModel.playSurah(surahNum) },
                                    onOpenSurahInReader = { surahNum ->
                                        viewModel.openSurahInReader(surahNum)
                                        navigateTopTab(ReaderRoute)
                                    },
                                    onSelectAndOpenReciter = { reciter ->
                                        viewModel.selectReciter(reciter)
                                        pendingReciterDetail = reciter
                                        navigateTopTab(RecitersRoute)
                                    },
                                    onPlayPlaylist = { pl -> viewModel.playPlaylist(pl, 0) },
                                    bottomContentPadding = bottomListPadding
                                )
                            }

                            composable<SettingsRoute> {
                                SettingsScreen(
                                    settings = settings,
                                    reciters = reciters,
                                    onBack = { navController.popBackStack() },
                                    onSelectBackground = { viewModel.setBackgroundTheme(it) },
                                    onToggleAnimations = { viewModel.setAnimationsEnabled(it) },
                                    onToggleReaderLightMode = { viewModel.setReaderLightMode(it) },
                                    onChangeArabicFontSize = { viewModel.setArabicFontSize(it) },
                                    onSelectTranslation = { viewModel.reloadCurrentReaderWithTranslation(it) },
                                    onSelectDefaultReciter = { viewModel.selectReciter(it) },
                                    onSelectPlaybackSpeed = { viewModel.setDefaultPlaybackSpeed(it) },
                                    onSelectAudioQuality = { viewModel.setAudioQuality(it) },
                                    onSelectLanguage = { viewModel.setAppLanguage(it) },
                                    onResetLocalData = {
                                        viewModel.resetAllLocalData()
                                        scope.launch { snackbarHostState.showSnackbar("Local data reset complete") }
                                    },
                                    bottomContentPadding = bottomListPadding
                                )
                            }
                        }

                        // Floating Mini Player docked above bottom bar
                        androidx.compose.animation.AnimatedVisibility(
                            visible = hasMiniPlayer,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            MiniPlayerBar(
                                playerState = playerState,
                                onOpenFullPlayer = { showFullPlayer = true },
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.skipNext() }
                            )
                        }
                    }
                }
            }
        }

        // Immersive Full-Screen Scenic Player
        AnimatedVisibility(
            visible = showFullPlayer && playerState.currentTrack != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            val currentSurahNum = playerState.currentTrack?.surahNumber ?: 1
            FullPlayerScreen(
                playerState = playerState,
                backgroundTheme = settings.backgroundTheme,
                animationsEnabled = settings.animationsEnabled,
                isFavouriteSurah = currentSurahNum in favouriteSurahNumbers,
                onDismiss = { showFullPlayer = false },
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onSeekTo = { viewModel.seekTo(it) },
                onNext = { viewModel.skipNext() },
                onPrevious = { viewModel.skipPrevious() },
                onToggleFavouriteSurah = { viewModel.toggleFavouriteSurah(it) },
                onSelectSpeed = { viewModel.setPlaybackSpeed(it) },
                onCycleRepeat = { viewModel.cycleRepeatMode() },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onJumpToQueueIndex = { viewModel.jumpToQueueIndex(it) },
                onRemoveFromQueue = { viewModel.removeFromQueue(it) },
                onClearError = { viewModel.clearPlayerError() }
            )
        }

        // Branded Loading Overlay on launch
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            BrandSplashScreen()
        }
    }
}
