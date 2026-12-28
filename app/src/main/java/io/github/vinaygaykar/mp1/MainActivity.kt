package io.github.vinaygaykar.mp1

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import io.github.vinaygaykar.mp1.navigation.albumDetailDestination
import io.github.vinaygaykar.mp1.navigation.artistDetailDestination
import io.github.vinaygaykar.mp1.navigation.genreDetailDestination
import io.github.vinaygaykar.mp1.navigation.libraryDestination
import io.github.vinaygaykar.mp1.navigation.playlistDetailDestination
import io.github.vinaygaykar.mp1.navigation.scanLocationsDestinations
import io.github.vinaygaykar.mp1.navigation.searchDestination
import io.github.vinaygaykar.mp1.navigation.settingsDestination
import io.github.vinaygaykar.mp1.navigation.tutorialDestination
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.components.LocalSharedTransitionScope
import io.github.vinaygaykar.mp1.ui.components.UpdateAvailableDialog
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingScreen
import io.github.vinaygaykar.mp1.ui.nowplaying.rememberNowPlayingVisibilityController
import io.github.vinaygaykar.mp1.ui.settings.SettingsViewModel
import io.github.vinaygaykar.mp1.ui.splash.SplashComposeScreen
import io.github.vinaygaykar.mp1.ui.splash.SplashViewModel
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import io.github.vinaygaykar.mp1.ui.update.UpdateUiState
import io.github.vinaygaykar.mp1.ui.update.UpdateViewModel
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
    const val GENRE_DETAIL = "genre_detail/{extra_genre_id}?extra_genre_name={extra_genre_name}"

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
    fun genreDetail(id: String, name: String? = null) =
        if (!name.isNullOrEmpty()) {
            "genre_detail/${Uri.encode(id)}?extra_genre_name=${Uri.encode(name)}"
        } else {
            "genre_detail/${Uri.encode(id)}"
        }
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
    updateViewModel: UpdateViewModel = hiltViewModel(),
) {
    val splashLoading by splashViewModel.isLoading.collectAsState()
    val splashAlbumArtUris by splashViewModel.albumArtUris.collectAsState()
    val showSplash by splashViewModel.showSplash.collectAsState()
    var splashFinished by remember { mutableStateOf(splashViewModel.hasSplashBeenCompleted) }
    val updateState by updateViewModel.updateState.collectAsState()
    val isUpdateDialogVisible by updateViewModel.isDialogVisible.collectAsState()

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
            navController.navigate("onboarding_tutorial") {
                popUpTo("onboarding_scan_locations") { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SharedTransitionLayout {
                    CompositionLocalProvider(
                        LocalSharedTransitionScope provides this@SharedTransitionLayout
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            libraryDestination(
                                bottomPadding = { bottomPadding },
                                isSplashActive = { showSplash != false && !splashFinished },
                                isNowPlayingExpanded = { expansionProgress.floatValue > 0.1f },
                                navController = navController,
                                nowPlayingController = nowPlayingController,
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it }
                            )
                            searchDestination(
                                bottomPadding = { bottomPadding },
                                navController = navController,
                                nowPlayingController = nowPlayingController
                            )
                            albumDetailDestination(
                                navController = navController,
                                nowPlayingController = nowPlayingController,
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it }
                            )
                            artistDetailDestination(
                                navController = navController,
                                nowPlayingController = nowPlayingController,
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it }
                            )
                            playlistDetailDestination(
                                navController = navController,
                                nowPlayingController = nowPlayingController,
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it }
                            )
                            genreDetailDestination(
                                navController = navController,
                                nowPlayingController = nowPlayingController,
                                onMiniPlayerCollapseChange = { isMiniPlayerCollapsedOnScroll = it }
                            )
                            settingsDestination(
                                navController = navController
                            )
                            tutorialDestination(
                                navController = navController
                            )
                            scanLocationsDestinations(
                                navController = navController,
                                onFinishActivity = { (context as? Activity)?.finish() }
                            )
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
        } else if (isUpdateDialogVisible) {
            (updateState as? UpdateUiState.UpdateAvailable)?.let { updateInfo ->
                UpdateAvailableDialog(
                    tagName = updateInfo.tagName,
                    downloadUrl = updateInfo.downloadUrl,
                    onDismiss = { updateViewModel.dismissUpdate() }
                )
            }
        }
    }
}
