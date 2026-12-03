package io.github.vinaygaykar.mp1.ui.library.v2

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.components.FlyingArtworkItem
import io.github.vinaygaykar.mp1.ui.components.FlyingArtworkOverlay
import io.github.vinaygaykar.mp1.ui.components.NoticeBanner
import io.github.vinaygaykar.mp1.ui.library.DragValue
import io.github.vinaygaykar.mp1.ui.library.LibraryViewModel
import io.github.vinaygaykar.mp1.ui.settings.SettingsViewModel
import io.github.vinaygaykar.mp1.ui.theme.DynamicThemeHelper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun LibraryScreenV2(
    bottomPadding: Dp = 0.dp,
    isSplashActive: Boolean = false,
    isNowPlayingExpanded: Boolean = false,
    miniPlayerTargetOffset: Offset? = null,
    onBulgeMiniPlayer: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onOpenScanLocations: () -> Unit = {},
    onAlbumClick: (String, String?) -> Unit = { _, _ -> },
    onArtistClick: (String, String?) -> Unit = { _, _ -> },
    onPlaylistClick: (Long, String) -> Unit = { _, _ -> },
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    viewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val playlists by viewModel.playlists.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val artists by viewModel.artists.collectAsState()

    val isScanning by remember(playerViewModel) {
        playerViewModel.playbackState.map { it.isScanInProgress }.distinctUntilChanged()
    }.collectAsState(initial = false)
    val currentFolder by settingsViewModel.currentScanningFolder.collectAsState()
    val importError by viewModel.importError.collectAsState()

    val uiState = remember(
        playlists, songs, albums, artists,
        isScanning, currentFolder, importError
    ) {
        LibraryUiState(
            playlists = playlists,
            songs = songs,
            albums = albums,
            artists = artists,
            isScanning = isScanning,
            currentFolder = currentFolder,
            importError = importError
        )
    }

    val playbackState by playerViewModel.playbackState.collectAsState()
    val isDark = isSystemInDarkTheme()
    val playerColorScheme: ColorScheme? = remember(playbackState.seedColor, isDark) {
        playbackState.seedColor?.let { color ->
            DynamicThemeHelper.createDynamicColorScheme(color, isDark = isDark)
        }
    }
    val currentColorScheme = playerColorScheme ?: MaterialTheme.colorScheme

    MaterialTheme(colorScheme = currentColorScheme) {
        LibraryContentV2(
            uiState = uiState,
            bottomPadding = bottomPadding,
            isSplashActive = isSplashActive,
            isNowPlayingExpanded = isNowPlayingExpanded,
            miniPlayerTargetOffset = miniPlayerTargetOffset,
            onDismissImportError = { viewModel.clearImportError() },
            onBulgeMiniPlayer = onBulgeMiniPlayer,
            onSearchClick = onSearchClick,
            onSettingsClick = onSettingsClick,
            onOpenScanLocations = onOpenScanLocations,
            onAlbumClick = onAlbumClick,
            onArtistClick = onArtistClick,
            onPlaylistClick = onPlaylistClick,
            onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
            onHideNowPlayingView = onHideNowPlayingView,
            onShowNowPlayingView = onShowNowPlayingView,
            onPlaySong = { song, songList -> viewModel.playSong(song, songList) },
            onPlayNext = { viewModel.playNext(it) },
            onAddToQueue = { viewModel.addToQueue(it) },
            onCreatePlaylist = { viewModel.createPlaylist(it) },
            onDeletePlaylists = { viewModel.deletePlaylists(it) },
            onImportPlaylist = { viewModel.importPlaylist(it) },
            onAddSongsToPlaylist = { playlistId, songsToAdd ->
                viewModel.addSongsToPlaylist(playlistId, songsToAdd)
            },
            onCreatePlaylistWithSongs = { name, songsToAdd ->
                viewModel.createPlaylistAndAddSongs(name, songsToAdd)
            },
            onCheckHasOfflineLyrics = { song ->
                viewModel.checkHasOfflineLyrics(song)
            }
        )
    }
}

/**
 * Primary content composable taking a structured [LibraryUiState].
 */
@Composable
fun LibraryContentV2(
    uiState: LibraryUiState,
    initialDragValue: DragValue = DragValue.EXPANDED,
    bottomPadding: Dp = 0.dp,
    isSplashActive: Boolean = false,
    isNowPlayingExpanded: Boolean = false,
    miniPlayerTargetOffset: Offset? = null,
    onDismissImportError: () -> Unit = {},
    onBulgeMiniPlayer: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onOpenScanLocations: () -> Unit = {},
    onAlbumClick: (String, String?) -> Unit = { _, _ -> },
    onArtistClick: (String, String?) -> Unit = { _, _ -> },
    onPlaylistClick: (Long, String) -> Unit = { _, _ -> },
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onPlaySong: (io.github.vinaygaykar.mp1.domain.models.Song, List<io.github.vinaygaykar.mp1.domain.models.Song>) -> Unit = { _, _ -> },
    onPlayNext: (List<io.github.vinaygaykar.mp1.domain.models.Song>) -> Unit = {},
    onAddToQueue: (List<io.github.vinaygaykar.mp1.domain.models.Song>) -> Unit = {},
    onCreatePlaylist: (String) -> Unit = {},
    onDeletePlaylists: (Set<Long>) -> Unit = {},
    onImportPlaylist: (Uri) -> Unit = {},
    onAddSongsToPlaylist: (Long, List<io.github.vinaygaykar.mp1.domain.models.Song>) -> Unit = { _, _ -> },
    onCreatePlaylistWithSongs: (String, List<io.github.vinaygaykar.mp1.domain.models.Song>) -> Unit = { _, _ -> },
    onCheckHasOfflineLyrics: suspend (io.github.vinaygaykar.mp1.domain.models.Song) -> Boolean = { false }
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val flyingArtworks = remember { mutableStateListOf<FlyingArtworkItem>() }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var rootOffsetInWindow by remember { mutableStateOf(Offset.Zero) }

    val importPlaylistLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { onImportPlaylist(it) }
    }

    val screenWidthPx = if (rootSize.width > 0) {
        rootSize.width.toFloat()
    } else {
        context.resources.displayMetrics.widthPixels.toFloat()
    }

    val splineBasedDecay = rememberSplineBasedDecay<Float>()

    val anchors = remember(screenWidthPx) {
        DraggableAnchors {
            DragValue.COLLAPSED at screenWidthPx
            DragValue.EXPANDED at 0f
        }
    }

    val anchoredDraggableState = rememberSaveable(
        saver = AnchoredDraggableState.Saver(
            snapAnimationSpec = tween(
                durationMillis = 350,
                easing = EaseOutCubic
            ),
            decayAnimationSpec = splineBasedDecay,
            positionalThreshold = { distance: Float -> distance * 0.4f },
            velocityThreshold = { with(density) { 100.dp.toPx() } },
            confirmValueChange = { true }
        )
    ) {
        AnchoredDraggableState(
            initialValue = initialDragValue,
            positionalThreshold = { distance: Float -> distance * 0.4f },
            velocityThreshold = { with(density) { 100.dp.toPx() } },
            snapAnimationSpec = tween(
                durationMillis = 350,
                easing = EaseOutCubic
            ),
            decayAnimationSpec = splineBasedDecay,
            confirmValueChange = { true }
        )
    }

    var savedCategory by rememberSaveable { mutableStateOf(LibraryCategory.SONGS) }

    val libraryState = remember(anchoredDraggableState) {
        LibraryState(anchoredDraggableState, initialCategory = savedCategory)
    }

    LaunchedEffect(libraryState.lastOpenedCategory) {
        savedCategory = libraryState.lastOpenedCategory
    }

    SideEffect {
        anchoredDraggableState.updateAnchors(anchors)
    }

    var previousOpenedCategory by remember { mutableStateOf<LibraryCategory?>(null) }

    val nestedScrollConnection = remember(onMiniPlayerCollapseChange, anchoredDraggableState, screenWidthPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val deltaY = available.y
                val dragOffsetPx = try {
                    anchoredDraggableState.requireOffset()
                } catch (_: Exception) { 0f }
                val currentDetailProgress = if (screenWidthPx > 0f) {
                    ((screenWidthPx - dragOffsetPx) / screenWidthPx).coerceIn(0f, 1f)
                } else 1f

                if (currentDetailProgress > 0.5f) {
                    if (deltaY < -8f) {
                        onMiniPlayerCollapseChange(true)
                    } else if (deltaY > 8f) {
                        onMiniPlayerCollapseChange(false)
                    }
                } else {
                    onMiniPlayerCollapseChange(true)
                }
                return Offset.Zero
            }
        }
    }

    fun openCategory(category: LibraryCategory) {
        if (category.isListCategory) {
            onMiniPlayerCollapseChange(false)
            previousOpenedCategory = category
            libraryState.lastOpenedCategory = category
            coroutineScope.launch {
                libraryState.animateToExpanded()
            }
        } else if (category == LibraryCategory.SEARCH) {
            coroutineScope.launch {
                libraryState.animateToCollapsed()
            }
            onSearchClick()
        }
    }

    fun openCategoryMenu() {
        onMiniPlayerCollapseChange(true)
        coroutineScope.launch {
            libraryState.animateToCollapsed()
        }
    }

    BackHandler(
        enabled = !isNowPlayingExpanded && (
            libraryState.isSelectionMode ||
            libraryState.isPlaylistSelectionMode ||
            anchoredDraggableState.currentValue == DragValue.EXPANDED
        )
    ) {
        if (libraryState.isSelectionMode) {
            libraryState.clearSongSelection()
        } else if (libraryState.isPlaylistSelectionMode) {
            libraryState.clearPlaylistSelection()
        } else {
            openCategoryMenu()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .onGloballyPositioned { coords ->
                rootOffsetInWindow = coords.positionInRoot()
                rootSize = coords.size
            }
    ) {
        val targetX = if (miniPlayerTargetOffset != null) {
            miniPlayerTargetOffset.x - rootOffsetInWindow.x
        } else {
            rootSize.width.toFloat() - with(density) { (8.dp + 20.dp + 56.dp).toPx() }
        }

        val targetY = if (miniPlayerTargetOffset != null) {
            miniPlayerTargetOffset.y - rootOffsetInWindow.y
        } else if (rootSize.height > 0) {
            rootSize.height.toFloat() - with(density) { (bottomPadding + 64.dp).toPx() }
        } else {
            val displayMetrics = context.resources.displayMetrics
            displayMetrics.heightPixels.toFloat() - with(density) { (bottomPadding + 64.dp).toPx() }
        }

        val targetLocalOffset = Offset(targetX, targetY)

        flyingArtworks.forEach { item ->
            key(item.id) {
                FlyingArtworkOverlay(
                    item = item,
                    rootOffset = rootOffsetInWindow,
                    targetOffsetInLocal = targetLocalOffset,
                    onAnimationComplete = {
                        onBulgeMiniPlayer()
                        flyingArtworks.remove(item)
                    }
                )
            }
        }

        val dragOffset = try {
            anchoredDraggableState.requireOffset()
        } catch (_: Exception) {
            if (anchoredDraggableState.currentValue == DragValue.EXPANDED) 0f else screenWidthPx
        }

        val detailProgress = if (screenWidthPx > 0f) {
            ((screenWidthPx - dragOffset) / screenWidthPx).coerceIn(0f, 1f)
        } else {
            if (anchoredDraggableState.currentValue == DragValue.EXPANDED) 1f else 0f
        }

        val displayFolder = remember(uiState.currentFolder) {
            uiState.currentFolder
                ?.removePrefix("primary:")
                ?.removePrefix("primary")
                ?.trim()
        }

        LaunchedEffect(detailProgress) {
            if (detailProgress < 0.1f) {
                onMiniPlayerCollapseChange(true)
            } else if (detailProgress > 0.9f) {
                onMiniPlayerCollapseChange(false)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Scan Notice Banner
            AnimatedVisibility(
                visible = uiState.isScanning,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
                modifier = Modifier.fillMaxWidth()
            ) {
                NoticeBanner(
                    title = "Library scan in progress...",
                    subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                    onClick = onOpenScanLocations,
                    isTopBanner = true,
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Scan Directories",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .nestedScroll(nestedScrollConnection)
                    .anchoredDraggable(
                        state = anchoredDraggableState,
                        orientation = Orientation.Horizontal,
                        enabled = !libraryState.isSelectionMode && !libraryState.isPlaylistSelectionMode
                    )
            ) {
                // LEVEL 1: Category Menu Screen
                CategoryMenuScreen(
                    uiState = uiState,
                    displayFolder = displayFolder,
                    detailProgress = detailProgress,
                    screenWidthPx = screenWidthPx,
                    onOpenCategory = { openCategory(it) },
                    onSettingsClick = onSettingsClick,
                    onOpenScanLocations = onOpenScanLocations
                )

                // LEVEL 2: Detail List Screen
                CategoryDetailScreen(
                    uiState = uiState,
                    libraryState = libraryState,
                    displayFolder = displayFolder,
                    bottomPadding = bottomPadding,
                    detailProgress = detailProgress,
                    isSplashActive = isSplashActive,
                    isNowPlayingExpanded = isNowPlayingExpanded,
                    onSearchClick = onSearchClick,
                    onOpenScanLocations = onOpenScanLocations,
                    onHideNowPlayingView = onHideNowPlayingView,
                    onShowNowPlayingView = onShowNowPlayingView,
                    onAlbumClick = onAlbumClick,
                    onArtistClick = onArtistClick,
                    onPlaylistClick = onPlaylistClick,
                    onPlaySong = onPlaySong,
                    onPlayNext = onPlayNext,
                    onAddToQueue = onAddToQueue,
                    onCheckHasOfflineLyrics = onCheckHasOfflineLyrics,
                    onImportPlaylistLauncher = {
                        importPlaylistLauncher.launch(
                            arrayOf(
                                "audio/x-mpegurl",
                                "audio/mpegurl",
                                "application/x-mpegurl",
                                "application/vnd.apple.mpegurl",
                                "audio/x-scpls",
                                "text/plain",
                                "text/x-m3u"
                            )
                        )
                    }
                )
            }
        }

        // Dialogs & Bottom Sheets
        LibraryDialogsAndSheets(
            uiState = uiState,
            libraryState = libraryState,
            onDismissImportError = onDismissImportError,
            onCreatePlaylist = onCreatePlaylist,
            onDeletePlaylists = onDeletePlaylists,
            onAddSongsToPlaylist = onAddSongsToPlaylist,
            onCreatePlaylistWithSongs = onCreatePlaylistWithSongs
        )
    }
}

@Preview(
    name = "Library Screen V2 - Notice Bar Menu Portrait",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Library Screen V2 - Notice Bar Menu Landscape",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Library Screen V2 - Notice Bar Menu Compact",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun LibraryScreenV2ScanningMenuPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LibraryContentV2(
                uiState = LibraryUiState(
                    playlists = listOf(Playlist(id = 1L, name = "Favorites", songCount = 12)),
                    isScanning = true,
                    currentFolder = "primary:Music/Downloads"
                ),
                initialDragValue = DragValue.COLLAPSED
            )
        }
    }
}

