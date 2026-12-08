package io.github.vinaygaykar.mp1

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.album.AlbumDetailScreen
import io.github.vinaygaykar.mp1.ui.artist.ArtistDetailScreen
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.LocalSharedTransitionScope
import io.github.vinaygaykar.mp1.ui.library.v2.LibraryScreenV2
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingScreen
import io.github.vinaygaykar.mp1.ui.nowplaying.rememberNowPlayingVisibilityController
import io.github.vinaygaykar.mp1.ui.playlist.PlaylistDetailScreen
import io.github.vinaygaykar.mp1.ui.search.SearchScreen
import io.github.vinaygaykar.mp1.ui.settings.ScanLocationScreen
import io.github.vinaygaykar.mp1.ui.settings.SettingsScreen
import io.github.vinaygaykar.mp1.ui.settings.SettingsViewModel
import io.github.vinaygaykar.mp1.ui.splash.SplashComposeScreen
import io.github.vinaygaykar.mp1.ui.splash.SplashViewModel
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null || splashViewModel.hasSplashBeenCompleted) {
            splashViewModel.markSplashCompleted()
            splashScreen.setKeepOnScreenCondition { false }
        } else {
            splashScreen.setKeepOnScreenCondition { !splashViewModel.isReadyToShow }
        }

        enableEdgeToEdge()
        setContent {
            MusicPlayerTheme {
                MainScreen(splashViewModel = splashViewModel)
            }
        }
    }
}

object Routes {
    const val ARTIST_DETAIL = "artist_detail/{artistId}?imageUrl={imageUrl}"
    const val ALBUM_DETAIL = "album_detail/{albumId}?artworkUri={artworkUri}"
    const val PLAYLIST_DETAIL = "playlist_detail/{playlistId}?playlistName={playlistName}"

    fun artistDetail(id: String, imageUrl: String? = null) =
        if (!imageUrl.isNullOrEmpty()) {
            "artist_detail/${Uri.encode(id)}?imageUrl=${Uri.encode(imageUrl)}"
        } else {
            "artist_detail/${Uri.encode(id)}"
        }
    fun albumDetail(id: String, artworkUri: String? = null) =
        if (!artworkUri.isNullOrEmpty()) {
            "album_detail/${Uri.encode(id)}?artworkUri=${Uri.encode(artworkUri)}"
        } else {
            "album_detail/${Uri.encode(id)}"
        }
    fun playlistDetail(id: Long, name: String) =
        "playlist_detail/$id?playlistName=${Uri.encode(name)}"
}

private val slideEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(350)) + fadeIn(tween(350))
}
private val slideExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(350)) + fadeOut(tween(350))
}
private val slidePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(350)) + fadeIn(tween(350))
}
private val slidePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350)) + fadeOut(tween(350))
}

private val fadeEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(350))
}
private val fadeExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(350))
}
private val fadePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(350))
}
private val fadePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(350))
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Library : Screen("library", "Library", Icons.Default.Home)
    object Search : Screen("search?filter={filter}", "Search", Icons.Default.Search) {
        fun createRoute(filter: String? = null): String {
            return if (!filter.isNullOrBlank()) "search?filter=$filter" else "search"
        }
    }
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    playerViewModel: PlayerViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    splashViewModel: SplashViewModel = hiltViewModel(),
) {
    val splashLoading by splashViewModel.isLoading.collectAsState()
    val splashAlbumArtUris by splashViewModel.albumArtUris.collectAsState()
    val showSplash by splashViewModel.showSplash.collectAsState()
    var splashFinished by remember { mutableStateOf(splashViewModel.hasSplashBeenCompleted) }

    val navController = rememberNavController()
    val playbackState by playerViewModel.playbackState.collectAsState()
    val progressState by playerViewModel.progressState.collectAsState()
    val queueState by playerViewModel.queueState.collectAsState()
    val lyricsState by playerViewModel.lyricsState.collectAsState()
    val visualizerState by playerViewModel.visualizerState.collectAsState()
    val hasScanFoldersState by settingsViewModel.hasScanFolders.collectAsState()

    // Lets the native splash go away once the first required data is available
    LaunchedEffect(hasScanFoldersState) {
        if (hasScanFoldersState != null) splashViewModel.setHostReady()
    }

    if (hasScanFoldersState == null) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    val context = LocalContext.current
    val initialHasFolders = remember { hasScanFoldersState == true }
    val startDestination =
        if (initialHasFolders) Screen.Library.route else "onboarding_scan_locations"

    val isPlayerActive by remember(playerViewModel) {
        playerViewModel.playbackState.map { it.trackTitle.isNotEmpty() }.distinctUntilChanged()
    }.collectAsState(initial = false)

    val expansionProgress = remember { mutableFloatStateOf(0f) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = (if (isPlayerActive) 72.dp + 16.dp + navBarBottom else 0.dp) + 16.dp

    var miniPlayerBulgeTrigger by remember { mutableLongStateOf(0L) }
    var miniPlayerTargetOffset by remember { mutableStateOf<Offset?>(null) }
    var isMiniPlayerCollapsedOnScroll by remember { mutableStateOf(false) }
    var nowPlayingOffsetY by remember { mutableFloatStateOf(0f) }

    val nowPlayingController = rememberNowPlayingVisibilityController(
        bottomPadding = bottomPadding,
        onNowPlayingOffsetYChange = { nowPlayingOffsetY = it }
    )

    LaunchedEffect(playbackState.trackTitle) {
        isMiniPlayerCollapsedOnScroll = false
    }

    LaunchedEffect(expansionProgress.floatValue) {
        if (expansionProgress.floatValue > 0.1f && isMiniPlayerCollapsedOnScroll) {
            isMiniPlayerCollapsedOnScroll = false
        }
    }

    LaunchedEffect(playbackState.isPlaying) {
        if (isMiniPlayerCollapsedOnScroll) {
            isMiniPlayerCollapsedOnScroll = false
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    LaunchedEffect(hasScanFoldersState, currentRoute) {
        if (hasScanFoldersState == true && currentRoute == "onboarding_scan_locations") {
            navController.navigate(Screen.Library.route) {
                popUpTo("onboarding_scan_locations") { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)) {
                SharedTransitionLayout {
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides this@SharedTransitionLayout
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(
                                route = Screen.Library.route,
                                exitTransition = {
                                    if (targetState.destination.route == Routes.ARTIST_DETAIL || targetState.destination.route == Routes.ALBUM_DETAIL) {
                                        ExitTransition.KeepUntilTransitionsFinished
                                    } else {
                                        slideOutHorizontally(
                                            targetOffsetX = { -it / 3 },
                                            animationSpec = tween(350)
                                        ) + fadeOut(tween(350))
                                    }
                                },
                                popEnterTransition = {
                                    if (initialState.destination.route == Routes.ARTIST_DETAIL || initialState.destination.route == Routes.ALBUM_DETAIL) {
                                        EnterTransition.None
                                    } else {
                                        slideInHorizontally(
                                            initialOffsetX = { -it / 3 },
                                            animationSpec = tween(350)
                                        ) + fadeIn(tween(350))
                                    }
                                }
                            ) {
                                CompositionLocalProvider(
                                    LocalAnimatedVisibilityScope provides this@composable
                                ) {
                                    val isSplashActive = (showSplash != false && !splashFinished)
                                    LibraryScreenV2(
                                        bottomPadding = bottomPadding,
                                        isSplashActive = isSplashActive,
                                        isNowPlayingExpanded = expansionProgress.floatValue > 0.1f,
                                        onSearchClick = { filter -> navController.navigate(Screen.Search.createRoute(filter)) },
                                        onSettingsClick = { navController.navigate(Screen.Settings.route) },
                                        onOpenScanLocations = { navController.navigate("scan_locations") },
                                        onAlbumClick = { id, artworkUri -> navController.navigate(Routes.albumDetail(id, artworkUri)) },
                                        onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                                        onPlaylistClick = { id, name -> navController.navigate(Routes.playlistDetail(id, name)) },
                                        onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it },
                                        onHideNowPlayingView = { nowPlayingController.hide() },
                                        onShowNowPlayingView = { nowPlayingController.show() }
                                    )
                                }
                            }
                            composable(
                                route = Screen.Search.route,
                                arguments = listOf(
                                    navArgument("filter") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                ),
                                enterTransition = {
                                    slideInHorizontally(
                                        initialOffsetX = { it },
                                        animationSpec = tween(350)
                                    ) + fadeIn(tween(350))
                                },
                                exitTransition = {
                                    if (targetState.destination.route == Routes.ARTIST_DETAIL || targetState.destination.route == Routes.ALBUM_DETAIL) {
                                        fadeOut(tween(350))
                                    } else {
                                        slideOutHorizontally(
                                            targetOffsetX = { -it / 3 },
                                            animationSpec = tween(350)
                                        ) + fadeOut(tween(350))
                                    }
                                },
                                popEnterTransition = {
                                    if (initialState.destination.route == Routes.ARTIST_DETAIL || initialState.destination.route == Routes.ALBUM_DETAIL) {
                                        fadeIn(tween(350))
                                    } else {
                                        slideInHorizontally(
                                            initialOffsetX = { -it / 3 },
                                            animationSpec = tween(350)
                                        ) + fadeIn(tween(350))
                                    }
                                },
                                popExitTransition = {
                                    slideOutHorizontally(
                                        targetOffsetX = { it },
                                        animationSpec = tween(350)
                                    ) + fadeOut(tween(350))
                                }
                            ) {
                                CompositionLocalProvider(
                                    LocalAnimatedVisibilityScope provides this@composable
                                ) {
                                    SearchScreen(
                                        bottomPadding = bottomPadding,
                                        onBack = { navController.popBackStack() },
                                        onAlbumClick = { navController.navigate(Routes.albumDetail(it)) },
                                        onArtistClick = { navController.navigate(Routes.artistDetail(it)) },
                                        onHideNowPlayingView = { nowPlayingController.hide() },
                                        onShowNowPlayingView = { nowPlayingController.show() }
                                    )
                                }
                            }
                            composable(
                                route = Routes.ALBUM_DETAIL,
                                arguments = listOf(
                                    navArgument("albumId") { type = NavType.StringType },
                                    navArgument("artworkUri") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                ),
                                enterTransition = fadeEnter,
                                exitTransition = fadeExit,
                                popEnterTransition = fadePopEnter,
                                popExitTransition = fadePopExit
                            ) {
                                CompositionLocalProvider(
                                    LocalAnimatedVisibilityScope provides this@composable
                                ) {
                                    AlbumDetailScreen(
                                        onBack = { navController.popBackStack() },
                                        onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                                        onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it },
                                        onHideNowPlayingView = { nowPlayingController.hide() },
                                        onShowNowPlayingView = { nowPlayingController.show() }
                                    )
                                }
                            }
                            composable(
                                route = Routes.ARTIST_DETAIL,
                                arguments = listOf(
                                    navArgument("artistId") { type = NavType.StringType },
                                    navArgument("imageUrl") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                ),
                                enterTransition = fadeEnter,
                                exitTransition = fadeExit,
                                popEnterTransition = fadePopEnter,
                                popExitTransition = fadePopExit
                            ) {
                                CompositionLocalProvider(
                                    LocalAnimatedVisibilityScope provides this@composable
                                ) {
                                    ArtistDetailScreen(
                                        onBack = { navController.popBackStack() },
                                        onAlbumClick = { id, artworkUri -> navController.navigate(Routes.albumDetail(id, artworkUri)) },
                                        onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                                        onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it },
                                        onHideNowPlayingView = { nowPlayingController.hide() },
                                        onShowNowPlayingView = { nowPlayingController.show() }
                                    )
                                }
                            }
                        composable(
                            route = Routes.PLAYLIST_DETAIL,
                            arguments = listOf(
                                navArgument("playlistId") { type = NavType.LongType },
                                navArgument("playlistName") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            ),
                            enterTransition = slideEnter,
                            exitTransition = slideExit,
                            popEnterTransition = slidePopEnter,
                            popExitTransition = slidePopExit
                        ) {
                            PlaylistDetailScreen(
                                onBack = { navController.popBackStack() },
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it },
                                onHideNowPlayingView = { nowPlayingController.hide() },
                                onShowNowPlayingView = { nowPlayingController.show() }
                            )
                        }
                        composable(
                            route = Screen.Settings.route,
                            enterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { it },
                                    animationSpec = tween(350)
                                ) + fadeIn(tween(350))
                            },
                            exitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { -it / 3 },
                                    animationSpec = tween(350)
                                ) + fadeOut(tween(350))
                            },
                            popEnterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { -it / 3 },
                                    animationSpec = tween(350)
                                ) + fadeIn(tween(350))
                            },
                            popExitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { it },
                                    animationSpec = tween(350)
                                ) + fadeOut(tween(350))
                            }
                        ) {
                            SettingsScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToScanLocations = { navController.navigate("scan_locations") }
                            )
                        }
                        composable("scan_locations") {
                            ScanLocationScreen(
                                onBack = { navController.popBackStack() },
                                isOnboarding = false
                            )
                        }
                        composable("onboarding_scan_locations") {
                            ScanLocationScreen(
                                onBack = { (context as? Activity)?.finish() },
                                onContinueInBackground = {
                                    navController.navigate(Screen.Library.route) {
                                        popUpTo("onboarding_scan_locations") { inclusive = true }
                                    }
                                },
                                isOnboarding = true
                            )
                        }
                    }
                }
            }
        }
        }

        // Now Playing Screen - Sits on top
        NowPlayingScreen(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = nowPlayingOffsetY },
            playbackState = playbackState,
            progressState = progressState,
            queueState = queueState,
            lyricsState = lyricsState,
            playbackControls = playerViewModel,
            queueControls = playerViewModel,
            lyricsControls = playerViewModel,
            onProgressUpdate = { expansionProgress.floatValue = it },
            visualizerState = visualizerState,
            bulgeTrigger = miniPlayerBulgeTrigger,
            isCollapsedOnScroll = isMiniPlayerCollapsedOnScroll,
            onAlbumClick = { navController.navigate(Routes.albumDetail(it)) },
            onArtistClick = { navController.navigate(Routes.artistDetail(it)) }
        ) { offset -> miniPlayerTargetOffset = offset }

        // Custom Compose Splash Overlay (removed immediately once the logo has left the screen)
        if (showSplash == true && !splashFinished) {
            SplashComposeScreen(
                albumArtUris = splashAlbumArtUris,
                startAnimation = !splashLoading,
                onAnimationEnd = {
                    splashViewModel.markSplashCompleted()
                    splashFinished = true
                }
            )
        }
    }
}
