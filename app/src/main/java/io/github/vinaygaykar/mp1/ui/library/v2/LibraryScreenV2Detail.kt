package io.github.vinaygaykar.mp1.ui.library.v2

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.components.NoticeBanner
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlayContainer
import io.github.vinaygaykar.mp1.ui.components.SongOverlayData
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.library.DragValue
import io.github.vinaygaykar.mp1.ui.library.tabs.AlbumsTab
import io.github.vinaygaykar.mp1.ui.library.tabs.ArtistGrid
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistGrid
import io.github.vinaygaykar.mp1.ui.library.tabs.SongList
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Level 2 Screen: Category Detail List.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryDetailScreen(
    uiState: LibraryUiState,
    libraryState: LibraryState,
    displayFolder: String?,
    bottomPadding: Dp,
    detailProgress: Float,
    onSearchClick: () -> Unit,
    onOpenScanLocations: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayNext: (List<Song>) -> Unit,
    onAddToQueue: (List<Song>) -> Unit,
    onImportPlaylistLauncher: () -> Unit,
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onAlbumClick: (String, String?) -> Unit = { _, _ -> },
    onArtistClick: (String, String?) -> Unit = { _, _ -> },
    onPlaylistClick: (Long, String) -> Unit = { _, _ -> },
    onCheckHasOfflineLyrics: suspend (Song) -> Boolean = { false },
    isSplashActive: Boolean = false,
    isNowPlayingExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    var noticeBannerHeightPx by remember { mutableFloatStateOf(0f) }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(libraryState.lastOpenedCategory) {
        scrollBehavior.state.heightOffset = 0f
    }

    LaunchedEffect(uiState.isScanning) {
        if (!uiState.isScanning) {
            noticeBannerHeightPx = 0f
        }
    }

    val isFloatingVisible by remember(libraryState) {
        derivedStateOf {
            !libraryState.isSelectionMode &&
                    !libraryState.isPlaylistSelectionMode
        }
    }

    val songsMap = remember(uiState.songs) { uiState.songs.associateBy { it.id } }
    val selectedSongsInSelectionOrder = remember(songsMap, libraryState.selectedSongIds) {
        libraryState.selectedSongIds.mapNotNull { songsMap[it] }
    }

    var activeOverlayData by remember { mutableStateOf<SongOverlayData?>(null) }
    var isCategoryEntranceComplete by remember(libraryState.lastOpenedCategory) { mutableStateOf(false) }

    LaunchedEffect(libraryState.lastOpenedCategory, isSplashActive, detailProgress > 0.85f) {
        if (!isSplashActive && (detailProgress > 0.85f)) {
            delay(650.milliseconds)
            isCategoryEntranceComplete = true
        } else if (detailProgress < 0.05f) {
            isCategoryEntranceComplete = false
        }
    }

    val isSongsSelectionActive = libraryState.lastOpenedCategory == LibraryCategory.SONGS && libraryState.isSelectionMode
    val isActionPopupOpen = isSongsSelectionActive && libraryState.showMultiSelectionSheet

    // Back Handler Level 1: When expanded, back press collapses the overlay back to compact mode
    BackHandler(enabled = !isSplashActive && !isNowPlayingExpanded && isActionPopupOpen) {
        libraryState.showMultiSelectionSheet = false
    }

    // Back Handler Level 2: When collapsed in selection mode, back press exits selection mode and deselects all
    BackHandler(enabled = !isSplashActive && !isNowPlayingExpanded && isSongsSelectionActive && !libraryState.showMultiSelectionSheet) {
        libraryState.clearSongSelection()
    }

    LaunchedEffect(libraryState.isSelectionMode) {
        if (!libraryState.isSelectionMode) {
            libraryState.showMultiSelectionSheet = false
        }
    }

    // Single owner of Now Playing visibility for the Library screen.
    // Hidden when the Menu page is showing OR when an overlay/popup is open on the Detail page.
    // Keyed on all inputs so it also re-evaluates correctly after a configuration change.
    val isMenuVisible = detailProgress < 0.5f
    val shouldHideNowPlaying = isMenuVisible || activeOverlayData != null || isActionPopupOpen
    LaunchedEffect(shouldHideNowPlaying) {
        if (shouldHideNowPlaying) {
            onHideNowPlayingView()
        } else {
            onShowNowPlayingView()
        }
    }

    val hazeState = remember { HazeState() }

    val statusBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val noticeBannerHeightDp = with(density) {
        if (uiState.isScanning) noticeBannerHeightPx.toDp() else 0.dp
    }
    val listTopPadding = statusBarTopPadding + 64.dp + noticeBannerHeightDp

    SongHeroOverlayContainer(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isSplashActive) {
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                } else Modifier
            )
            .graphicsLayer {
                translationX = (1f - detailProgress) * size.width
                clip = false
            },
        overlayData = activeOverlayData,
        onDismiss = { activeOverlayData = null },
        onPlayNext = { song -> onPlayNext(listOf(song)) },
        onAddToQueue = { song -> onAddToQueue(listOf(song)) },
        onAlbumClick = { id -> onAlbumClick(id, null) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .hazeSource(hazeState)
            ) {
                // Scan Notice Banner
                AnimatedVisibility(
                    visible = uiState.isScanning,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coordinates ->
                            noticeBannerHeightPx =
                                if (uiState.isScanning) coordinates.size.height.toFloat() else 0f
                        }
                ) {
                    NoticeBanner(
                        title = "Library scan in progress...",
                        subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                        onClick = onOpenScanLocations,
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

                // Detail List Content Rendering
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    when (libraryState.lastOpenedCategory) {
                        LibraryCategory.PLAYLISTS -> {
                            PlaylistGrid(
                                playlists = uiState.playlists,
                                onCreateClick = { libraryState.showCreateDialog = true },
                                onImportClick = onImportPlaylistLauncher,
                                selectedPlaylistIds = libraryState.selectedPlaylistIds,
                                isSelectionMode = libraryState.isPlaylistSelectionMode,
                                detailProgress = detailProgress,
                                categoryKey = libraryState.lastOpenedCategory,
                                isSplashActive = isSplashActive,
                                isCategoryEntranceComplete = isCategoryEntranceComplete,
                                onPlaylistClick = { playlist ->
                                    if (libraryState.isPlaylistSelectionMode) {
                                        libraryState.togglePlaylistSelection(playlist)
                                    } else {
                                        onPlaylistClick(playlist.id, playlist.name)
                                    }
                                },
                                onPlaylistLongClick = { playlist ->
                                    libraryState.togglePlaylistSelection(playlist)
                                },
                                contentPadding = PaddingValues(top = listTopPadding, bottom = bottomPadding)
                            )
                        }

                        LibraryCategory.SONGS -> {
                            SongList(
                                songs = uiState.songs,
                                detailProgress = detailProgress,
                                categoryKey = libraryState.lastOpenedCategory,
                                isSplashActive = isSplashActive,
                                isCategoryEntranceComplete = isCategoryEntranceComplete,
                                onSongClick = { song ->
                                    if (libraryState.isSelectionMode) {
                                        libraryState.toggleSongSelection(song)
                                    } else {
                                        onPlaySong(song, uiState.songs)
                                    }
                                },
                                onSongLongClick = { song ->
                                    libraryState.toggleSongSelection(song)
                                },
                                onSongMoreClick = { song, offset, size ->
                                    coroutineScope.launch {
                                        val hasLyrics = onCheckHasOfflineLyrics(song)
                                        activeOverlayData = SongOverlayData(song, offset, size, hasOfflineLyrics = hasLyrics)
                                    }
                                },
                                selectedSongIds = libraryState.selectedSongIds,
                                isSelectionMode = libraryState.isSelectionMode,
                                contentPadding = PaddingValues(top = listTopPadding, bottom = bottomPadding),
                                headerHeight = 104.dp
                            )
                        }

                        LibraryCategory.ALBUMS -> {
                            AlbumsTab(
                                albums = uiState.albums,
                                onAlbumClick = { album -> onAlbumClick(album.id, album.artworkUri?.toString()) },
                                detailProgress = detailProgress,
                                categoryKey = libraryState.lastOpenedCategory,
                                isSplashActive = isSplashActive,
                                isCategoryEntranceComplete = isCategoryEntranceComplete,
                                contentPadding = PaddingValues(top = listTopPadding, bottom = bottomPadding)
                            )
                        }

                        LibraryCategory.ARTISTS -> {
                            ArtistGrid(
                                artists = uiState.artists,
                                detailProgress = detailProgress,
                                categoryKey = libraryState.lastOpenedCategory,
                                isSplashActive = isSplashActive,
                                isCategoryEntranceComplete = isCategoryEntranceComplete,
                                onArtistClick = { artist, imageUrl -> onArtistClick(artist.id, imageUrl ?: artist.imageUrl) },
                                contentPadding = PaddingValues(top = listTopPadding, bottom = bottomPadding)
                            )
                        }

                        else -> {}
                    }
                }
            }

            // TopAppBar with transparent background that collapses completely above status bar
            AnimatedVisibility(
                visible = isFloatingVisible && activeOverlayData == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = noticeBannerHeightDp)
                    .align(Alignment.TopCenter)
                    .zIndex(3f)
            ) {
                val statusBarTopPaddingPx = with(density) { statusBarTopPadding.toPx() }

                TopAppBar(
                    title = {
                        Box {
                            Text(
                                text = libraryState.lastOpenedCategory.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        FilledTonalIconButton(
                            onClick = onSearchClick,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    scrollBehavior = scrollBehavior,
                    modifier = Modifier
                        .displayCutoutPadding()
                        .statusBarsPadding()
                        .graphicsLayer {
                            val limit = scrollBehavior.state.heightOffsetLimit
                            val collapseFraction = if (limit < 0f) {
                                (scrollBehavior.state.heightOffset / limit).coerceIn(0f, 1f)
                            } else 0f
                            translationY = -collapseFraction * statusBarTopPaddingPx
                        }
                )
            }

            val isActionPopupVisible = libraryState.showMultiSelectionSheet &&
                    libraryState.lastOpenedCategory == LibraryCategory.SONGS &&
                    libraryState.isSelectionMode

            SongsMultiSelectOverlay(
                songs = selectedSongsInSelectionOrder,
                visible = libraryState.lastOpenedCategory == LibraryCategory.SONGS && libraryState.isSelectionMode,
                isExpanded = isActionPopupVisible,
                onClick = {
                    libraryState.showMultiSelectionSheet = !libraryState.showMultiSelectionSheet
                },
                onDismiss = {
                    libraryState.showMultiSelectionSheet = false
                },
                onPlayNext = { activeSongs ->
                    if (activeSongs.isNotEmpty()) {
                        onPlayNext(activeSongs)
                        libraryState.clearSongSelection()
                    }
                },
                onAddToPlaylist = { activeSongs ->
                    libraryState.showMultiSelectionSheet = false
                    libraryState.showPlaylistSelectionSheet = true
                },
                onAddToQueue = { activeSongs ->
                    if (activeSongs.isNotEmpty()) {
                        onAddToQueue(activeSongs)
                        libraryState.clearSongSelection()
                    }
                },
                hazeState = hazeState,
                bottomPadding = bottomPadding,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = noticeBannerHeightDp)
                    .align(Alignment.TopCenter)
                    .zIndex(5f)
            )

            // Left Side Shadow during Transition
            if (detailProgress > 0f && detailProgress < 1f) {
                val shadowAlpha = minOf(detailProgress / 0.05f, (1f - detailProgress) / 0.05f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(12.dp)
                        .offset(x = (-12).dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.03f * shadowAlpha),
                                    Color.Black.copy(alpha = 0.10f * shadowAlpha)
                                )
                            )
                        )
                )
            }
        }
    }
}

private val sampleSongs = listOf(
    Song(
        id = "1",
        uri = Uri.EMPTY,
        title = "Lorem Ipsum Dolor",
        artist = "Sit Amet",
        album = "Consectetur Adipiscing",
        durationMs = 215000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2021,
        artworkUri = null,
        fileName = "lorem_ipsum.mp3",
        lastModified = 0L,
        artistsDisplayString = "Sit Amet"
    ),
    Song(
        id = "2",
        uri = Uri.EMPTY,
        title = "Elit Sed Do",
        artist = "Eiusmod Tempor",
        album = "Incididunt Ut Labore",
        durationMs = 180000L,
        trackNumber = 2,
        discNumber = 1,
        year = 2022,
        artworkUri = null,
        fileName = "elit_sed.mp3",
        lastModified = 0L,
        artistsDisplayString = "Eiusmod Tempor, Magna Aliqua"
    ),
    Song(
        id = "3",
        uri = Uri.EMPTY,
        title = "Magna Aliqua",
        artist = "Ut Enim",
        album = "Ad Minim Veniam",
        durationMs = 240000L,
        trackNumber = 3,
        discNumber = 1,
        year = 2020,
        artworkUri = null,
        fileName = "magna_aliqua.mp3",
        lastModified = 0L,
        artistsDisplayString = "Ut Enim"
    ),
    Song(
        id = "4",
        uri = Uri.EMPTY,
        title = "Quis Nostrud",
        artist = "Exercitation Ullamco",
        album = "Laboris Nisi",
        durationMs = 198000L,
        trackNumber = 4,
        discNumber = 1,
        year = 2023,
        artworkUri = null,
        fileName = "quis_nostrud.mp3",
        lastModified = 0L,
        artistsDisplayString = "Exercitation Ullamco"
    ),
    Song(
        id = "5",
        uri = Uri.EMPTY,
        title = "Aliquip Ex Ea",
        artist = "Commodo Consequat",
        album = "Duis Aute",
        durationMs = 232000L,
        trackNumber = 5,
        discNumber = 1,
        year = 2019,
        artworkUri = null,
        fileName = "aliquip_ex.mp3",
        lastModified = 0L,
        artistsDisplayString = "Commodo Consequat"
    ),
    Song(
        id = "6",
        uri = Uri.EMPTY,
        title = "Irure Dolor In",
        artist = "Reprehenderit In",
        album = "Voluptate Velit",
        durationMs = 210000L,
        trackNumber = 6,
        discNumber = 1,
        year = 2021,
        artworkUri = null,
        fileName = "irure_dolor.mp3",
        lastModified = 0L,
        artistsDisplayString = "Reprehenderit In"
    ),
    Song(
        id = "7",
        uri = Uri.EMPTY,
        title = "Esse Cillum Dolore",
        artist = "Eu Fugiat",
        album = "Nulla Pariatur",
        durationMs = 255000L,
        trackNumber = 7,
        discNumber = 1,
        year = 2020,
        artworkUri = null,
        fileName = "esse_cillum.mp3",
        lastModified = 0L,
        artistsDisplayString = "Eu Fugiat"
    ),
    Song(
        id = "8",
        uri = Uri.EMPTY,
        title = "Excepteur Sint",
        artist = "Occaecat Cupidatat",
        album = "Non Proident",
        durationMs = 175000L,
        trackNumber = 8,
        discNumber = 1,
        year = 2022,
        artworkUri = null,
        fileName = "excepteur_sint.mp3",
        lastModified = 0L,
        artistsDisplayString = "Occaecat Cupidatat"
    ),
    Song(
        id = "9",
        uri = Uri.EMPTY,
        title = "Sunt In Culpa",
        artist = "Qui Officia",
        album = "Deserunt Mollit",
        durationMs = 205000L,
        trackNumber = 9,
        discNumber = 1,
        year = 2023,
        artworkUri = null,
        fileName = "sunt_in_culpa.mp3",
        lastModified = 0L,
        artistsDisplayString = "Qui Officia"
    ),
    Song(
        id = "10",
        uri = Uri.EMPTY,
        title = "Anim Id Est",
        artist = "Laborum",
        album = "Lorem Ipsum Studio",
        durationMs = 228000L,
        trackNumber = 10,
        discNumber = 1,
        year = 2024,
        artworkUri = null,
        fileName = "anim_id_est.mp3",
        lastModified = 0L,
        artistsDisplayString = "Laborum"
    )
)

@Preview(
    name = "Portrait Light",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Category Detail",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun CategoryDetailScreenPreview() {
    val splineBasedDecay = rememberSplineBasedDecay<Float>()
    val anchoredDraggableState = remember {
        AnchoredDraggableState(
            initialValue = DragValue.EXPANDED,
            positionalThreshold = { distance -> distance * 0.4f },
            velocityThreshold = { 100f },
            snapAnimationSpec = tween(),
            decayAnimationSpec = splineBasedDecay
        )
    }
    val libraryState = remember(anchoredDraggableState) {
        LibraryState(anchoredDraggableState, initialCategory = LibraryCategory.SONGS)
    }

    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CategoryDetailScreen(
                uiState = LibraryUiState(songs = sampleSongs),
                libraryState = libraryState,
                displayFolder = null,
                bottomPadding = 0.dp,
                detailProgress = 1f,
                onSearchClick = {},
                onOpenScanLocations = {},
                onPlaySong = { _, _ -> },
                onPlayNext = {},
                onAddToQueue = {},
                onImportPlaylistLauncher = {}
            )
        }
    }
}

@Preview(
    name = "Portrait Light",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Category Detail - Notice Bar",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun CategoryDetailScreenScanningPreview() {
    val splineBasedDecay = rememberSplineBasedDecay<Float>()
    val anchoredDraggableState = remember {
        AnchoredDraggableState(
            initialValue = DragValue.EXPANDED,
            positionalThreshold = { distance -> distance * 0.4f },
            velocityThreshold = { 100f },
            snapAnimationSpec = tween(),
            decayAnimationSpec = splineBasedDecay
        )
    }
    val libraryState = remember(anchoredDraggableState) {
        LibraryState(anchoredDraggableState, initialCategory = LibraryCategory.SONGS)
    }

    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CategoryDetailScreen(
                uiState = LibraryUiState(
                    songs = sampleSongs,
                    isScanning = true
                ),
                libraryState = libraryState,
                displayFolder = "Music/Downloads",
                bottomPadding = 0.dp,
                detailProgress = 1f,
                onSearchClick = {},
                onOpenScanLocations = {},
                onPlaySong = { _, _ -> },
                onPlayNext = {},
                onAddToQueue = {},
                onImportPlaylistLauncher = {}
            )
        }
    }
}
