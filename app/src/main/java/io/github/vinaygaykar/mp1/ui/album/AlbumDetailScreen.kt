@file:OptIn(ExperimentalSharedTransitionApi::class)

package io.github.vinaygaykar.mp1.ui.album

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.domain.models.Artist
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.artist.CollaboratorArtistCard
import io.github.vinaygaykar.mp1.ui.components.AutoResizedText
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.components.albumSharedElement
import io.github.vinaygaykar.mp1.ui.components.rememberMultiSelectState
import io.github.vinaygaykar.mp1.ui.components.rememberSongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectionOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.rememberPlaylistSelectionState
import io.github.vinaygaykar.mp1.ui.theme.DynamicThemeHelper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import io.github.vinaygaykar.mp1.utils.joinArtistsForDisplay
import io.github.vinaygaykar.mp1.utils.splitArtistsByDelimiters
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.math.ceil

data class AlbumDetailUiState(
    val album: Album? = null,
    val primaryArtist: Artist? = null,
    val songs: List<Song> = emptyList(),
    val featuredArtists: List<Artist> = emptyList(),
    val playbackState: PlaybackUiState = PlaybackUiState(),
    val playlists: List<Playlist> = emptyList(),
    val albumId: String = "",
    val artworkUri: String? = album?.artworkUri?.toString()
)

data class AlbumDetailActions(
    val onBack: () -> Unit = {},
    val onArtistClick: (String, String?) -> Unit = { _, _ -> },
    val onHideNowPlayingView: () -> Unit = {},
    val onShowNowPlayingView: () -> Unit = {},
    val onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    val onPlaySong: (Song) -> Unit = {},
    val onPlayNext: (List<Song>) -> Unit = {},
    val onAddSongToQueue: (Song) -> Unit = {},
    val onAddSongsToQueue: (List<Song>) -> Unit = {},
    val onAddSongsToPlaylist: (Long, List<Song>) -> Unit = { _, _ -> },
    val onCreatePlaylistAndAddSongs: (String, List<Song>) -> Unit = { _, _ -> }
)

data class AlbumLayoutState(
    val artistName: String? = null,
    val hasArtist: Boolean = false,
    val songsByDisc: Map<Int, List<Song>> = emptyMap(),
    val hasMultipleDiscs: Boolean = false,
    val selectedSongIds: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val bottomPadding: Dp = 0.dp,
    val statusBarTop: Dp = 0.dp,
    val isTransitionCompleted: Boolean = true,
    val hasPlayedEntryAnimation: Boolean = false
)

data class AlbumLayoutActions(
    val onBack: () -> Unit = {},
    val onArtistClick: (String, String?) -> Unit = { _, _ -> },
    val onPlaySong: (Song) -> Unit = {},
    val onToggleSongSelection: (Song) -> Unit = {},
    val onMoreClick: (Offset, IntSize, Song) -> Unit = { _, _, _ -> },
    val onEntryAnimationComplete: () -> Unit = {}
)

@Composable
fun AlbumDetailScreen(
    onBack: () -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    viewModel: AlbumDetailViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val album by viewModel.album.collectAsState()
    val artworkUri by viewModel.albumArtworkUri.collectAsState()
    val primaryArtist by viewModel.primaryArtist.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val featuredArtists by viewModel.featuredArtists.collectAsState()
    val playbackState by playerViewModel.playbackState.collectAsState()
    val playlists by viewModel.playlists.collectAsState()

    val uiState = remember(
        album, primaryArtist, songs, featuredArtists, playbackState, playlists, viewModel.albumId, artworkUri
    ) {
        AlbumDetailUiState(
            album = album,
            primaryArtist = primaryArtist,
            songs = songs,
            featuredArtists = featuredArtists,
            playbackState = playbackState,
            playlists = playlists,
            albumId = viewModel.albumId,
            artworkUri = artworkUri
        )
    }

    val actions = remember(
        onBack, onArtistClick, onHideNowPlayingView, onShowNowPlayingView, onMiniPlayerCollapseChange, viewModel
    ) {
        AlbumDetailActions(
            onBack = onBack,
            onArtistClick = onArtistClick,
            onHideNowPlayingView = onHideNowPlayingView,
            onShowNowPlayingView = onShowNowPlayingView,
            onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
            onPlaySong = { viewModel.playSong(it) },
            onPlayNext = { viewModel.playNext(it) },
            onAddSongToQueue = { viewModel.addToQueue(it) },
            onAddSongsToQueue = { viewModel.addToQueue(it) },
            onAddSongsToPlaylist = { playlistId, songList -> viewModel.addSongsToPlaylist(playlistId, songList) },
            onCreatePlaylistAndAddSongs = { name, songList -> viewModel.createPlaylistAndAddSongs(name, songList) }
        )
    }

    AlbumDetailContent(
        uiState = uiState,
        actions = actions
    )
}

@Composable
fun AlbumDetailContent(
    uiState: AlbumDetailUiState,
    actions: AlbumDetailActions,
    modifier: Modifier = Modifier,
    initialSelectedSongIds: Set<String> = emptySet(),
    initialShowMultiSelectionSheet: Boolean = false
) {
    val hazeState = remember { HazeState() }
    val multiSelectState = rememberMultiSelectState(initialSelectedSongIds, initialShowMultiSelectionSheet)
    val heroOverlayState = rememberSongHeroOverlayState()
    val playlistSelectionState = rememberPlaylistSelectionState()

    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    var isTransitionCompleted by remember(animatedVisibilityScope) {
        mutableStateOf(animatedVisibilityScope == null)
    }

    var hasPlayedEntryAnimation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(animatedVisibilityScope) {
        if (animatedVisibilityScope != null) {
            snapshotFlow {
                val transition = animatedVisibilityScope.transition
                transition.currentState == EnterExitState.Visible && transition.targetState == EnterExitState.Visible
            }.first { it }
        }
        isTransitionCompleted = true
    }

    DisposableEffect(Unit) {
        onDispose {
            hasPlayedEntryAnimation = true
        }
    }

    LaunchedEffect(heroOverlayState.isOpen, multiSelectState.isActionPopupOpen) {
        if (heroOverlayState.isOpen || multiSelectState.isActionPopupOpen) {
            actions.onHideNowPlayingView()
        } else {
            actions.onShowNowPlayingView()
        }
    }

    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    var seedColor by remember { mutableStateOf<Color?>(null) }

    LaunchedEffect(uiState.album?.artworkUri) {
        seedColor = DynamicThemeHelper.extractSeedColor(context, uiState.album?.artworkUri)
    }

    val themeColorScheme: ColorScheme? = remember(seedColor, isDark) {
        seedColor?.let { color ->
            DynamicThemeHelper.createDynamicColorScheme(color, isDark = isDark)
        }
    }

    val currentColorScheme = themeColorScheme ?: MaterialTheme.colorScheme

    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    MaterialTheme(colorScheme = currentColorScheme) {
        val isPlayerActive = uiState.playbackState.trackTitle.isNotEmpty()

        val lazyListState = rememberLazyListState()

        val artistName = remember(uiState.album?.artist) {
            uiState.album?.artist?.splitArtistsByDelimiters()?.joinArtistsForDisplay() ?: uiState.album?.artist
        }
        val hasArtist = !artistName.isNullOrBlank() && artistName != "Unknown Artist"

        val songsByDisc = remember(uiState.songs) {
            uiState.songs.groupBy { it.discNumber ?: 1 }
        }
        val hasMultipleDiscs = songsByDisc.size > 1

        LaunchedEffect(uiState.playbackState.trackTitle) {
            actions.onMiniPlayerCollapseChange(false)
        }

        LaunchedEffect(uiState.playbackState.isPlaying) {
            actions.onMiniPlayerCollapseChange(false)
        }

        val nestedScrollConnection = remember(actions.onMiniPlayerCollapseChange) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y
                    if (deltaY < -8f) {
                        actions.onMiniPlayerCollapseChange(true)
                    } else if (deltaY > 8f) {
                        actions.onMiniPlayerCollapseChange(false)
                    }
                    return Offset.Zero
                }
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val bottomPadding = if (isPlayerActive) 72.dp + 16.dp + navBarBottom else 16.dp + navBarBottom

            val layoutState = remember(
                artistName, hasArtist, songsByDisc, hasMultipleDiscs, multiSelectState.selectedSongIds, multiSelectState.isSelectionMode, bottomPadding, statusBarTop, isTransitionCompleted, hasPlayedEntryAnimation
            ) {
                AlbumLayoutState(
                    artistName = artistName,
                    hasArtist = hasArtist,
                    songsByDisc = songsByDisc,
                    hasMultipleDiscs = hasMultipleDiscs,
                    selectedSongIds = multiSelectState.selectedSongIds,
                    isSelectionMode = multiSelectState.isSelectionMode,
                    bottomPadding = bottomPadding,
                    statusBarTop = statusBarTop,
                    isTransitionCompleted = isTransitionCompleted,
                    hasPlayedEntryAnimation = hasPlayedEntryAnimation
                )
            }

            val layoutActions = remember(actions, multiSelectState, heroOverlayState) {
                AlbumLayoutActions(
                    onBack = actions.onBack,
                    onArtistClick = actions.onArtistClick,
                    onPlaySong = actions.onPlaySong,
                    onToggleSongSelection = { multiSelectState.toggle(it) },
                    onMoreClick = { offset, size, song ->
                        heroOverlayState.show(song, offset, size)
                    },
                    onEntryAnimationComplete = { hasPlayedEntryAnimation = true }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when {
                    isWideWindow -> {
                        AlbumDetailLandscapeContent(
                            uiState = uiState,
                            layoutState = layoutState,
                            actions = layoutActions,
                            lazyListState = lazyListState,
                            hazeState = hazeState
                        )
                    }
                    isCompactHeight -> {
                        AlbumDetailCompactContent(
                            uiState = uiState,
                            layoutState = layoutState,
                            actions = layoutActions,
                            lazyListState = lazyListState,
                            hazeState = hazeState
                        )
                    }
                    else -> {
                        AlbumDetailPortraitContent(
                            uiState = uiState,
                            layoutState = layoutState,
                            actions = layoutActions,
                            lazyListState = lazyListState,
                            hazeState = hazeState
                        )
                    }
                }

                // Floating Back Arrow
                if (!multiSelectState.isActionPopupOpen && !isWideWindow) {
                    FilledTonalIconButton(
                        onClick = actions.onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(start = 16.dp, top = 8.dp)
                            .zIndex(3f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }

                SongsMultiSelectOverlay(
                    state = multiSelectState,
                    allSongs = uiState.songs,
                    hazeState = hazeState,
                    bottomPadding = bottomPadding,
                    onPlayNext = actions.onPlayNext,
                    onAddToQueue = actions.onAddSongsToQueue,
                    onAddToPlaylist = { songs ->
                        playlistSelectionState.openForSongs(songs)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .zIndex(5f)
                )

                SongHeroOverlay(
                    state = heroOverlayState,
                    hazeState = hazeState,
                    onPlayNext = { song -> actions.onPlayNext(listOf(song)) },
                    onAddToQueue = { song -> actions.onAddSongToQueue(song) },
                    onAddToPlaylist = { song ->
                        playlistSelectionState.openForSongs(listOf(song))
                    }
                )
            }

            // Playlist Selection Overlay (Picker Sheet + Create Dialog)
            PlaylistSelectionOverlay(
                state = playlistSelectionState,
                playlists = uiState.playlists,
                onAddSongsToPlaylist = actions.onAddSongsToPlaylist,
                onCreatePlaylistAndAddSongs = actions.onCreatePlaylistAndAddSongs,
                onCompleted = {
                    multiSelectState.clear()
                }
            )
        }
    }
}

@Composable
private fun AlbumDetailPortraitContent(
    uiState: AlbumDetailUiState,
    layoutState: AlbumLayoutState,
    actions: AlbumLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState
) {
    val showContent = layoutState.hasPlayedEntryAnimation || layoutState.isTransitionCompleted

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(hazeState),
        contentPadding = PaddingValues(
            top = layoutState.statusBarTop + 52.dp,
            bottom = layoutState.bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Album Artwork (Static / Shared Element)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                AlbumArtworkView(
                    album = uiState.album,
                    albumId = uiState.albumId,
                    artworkUri = uiState.artworkUri,
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .widthIn(max = 260.dp)
                        .aspectRatio(1f)
                )
            }
        }

        // 2. Album Name and Artist (Slides in as before)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .staggeredSlideIn(
                        visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                        initialOffsetYPx = -80f,
                        skipAnimation = layoutState.hasPlayedEntryAnimation
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AutoResizedText(
                    text = uiState.album?.name ?: "Loading Album...",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 3,
                    minFontSize = 18.sp,
                    maxFontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (layoutState.artistName != null && layoutState.hasArtist) {
                    Text(
                        text = layoutState.artistName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { uiState.primaryArtist?.let { actions.onArtistClick(it.id, it.imageUrl) } }
                            .basicMarquee()
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Details summary (Year • Tracks • Duration) - Slides up together with list
        item {
            AlbumDetailsSummary(
                album = uiState.album,
                songs = uiState.songs,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .staggeredSlideIn(
                        visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                        delayMs = 0,
                        initialOffsetYPx = 90f,
                        skipAnimation = layoutState.hasPlayedEntryAnimation,
                        onComplete = actions.onEntryAnimationComplete
                    ),
                textAlign = TextAlign.Start
            )
        }

        // 3. List of Songs - Slides up together
        if (showContent) {
            albumSongsListItems(
                songsByDisc = layoutState.songsByDisc,
                hasMultipleDiscs = layoutState.hasMultipleDiscs,
                songs = uiState.songs,
                selectedSongIds = layoutState.selectedSongIds,
                isSelectionMode = layoutState.isSelectionMode,
                isTransitionCompleted = layoutState.isTransitionCompleted,
                hasPlayedEntryAnimation = layoutState.hasPlayedEntryAnimation,
                onPlaySong = actions.onPlaySong,
                toggleSongSelection = actions.onToggleSongSelection,
                onMoreClick = actions.onMoreClick
            )
        }

        // Featured Artists Section - Slides up together
        if (showContent && uiState.featuredArtists.isNotEmpty()) {
            item {
                FeaturedArtistsSection(
                    featuredArtists = uiState.featuredArtists,
                    playbackState = uiState.playbackState,
                    onArtistClick = actions.onArtistClick,
                    modifier = Modifier.staggeredSlideIn(
                        visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                        delayMs = 0,
                        initialOffsetYPx = 90f,
                        skipAnimation = layoutState.hasPlayedEntryAnimation
                    )
                )
            }
        }
    }
}

@Composable
private fun AlbumDetailLandscapeContent(
    uiState: AlbumDetailUiState,
    layoutState: AlbumLayoutState,
    actions: AlbumLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .hazeSource(hazeState)
    ) {
        // Pane 1 (Very Left): Dedicated non-scrollable pane with Back Button
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .wrapContentWidth()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                FilledTonalIconButton(
                    onClick = actions.onBack,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        }

        // Pane 2 (Middle): Artwork & Details Summary
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.35f)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = layoutState.statusBarTop + 12.dp,
                    bottom = layoutState.bottomPadding,
                    start = 8.dp,
                    end = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Album Artwork
            AlbumArtworkView(
                album = uiState.album,
                albumId = uiState.albumId,
                artworkUri = uiState.artworkUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 240.dp)
                    .aspectRatio(1f)
            )

            // Year & Track / Duration Summary (Single Row separated by dots)
            AlbumDetailsSummary(
                album = uiState.album,
                songs = uiState.songs,
                textAlign = TextAlign.Start,
                modifier = Modifier.staggeredSlideIn(
                    visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                    delayMs = 0,
                    initialOffsetYPx = 90f,
                    skipAnimation = layoutState.hasPlayedEntryAnimation,
                    onComplete = actions.onEntryAnimationComplete
                )
            )
        }

        // Pane 3 (Right): Album Name, Artist Name, Songs List & Featured Artists
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.65f)
        ) {
            val showContent = layoutState.hasPlayedEntryAnimation || layoutState.isTransitionCompleted

            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = layoutState.statusBarTop + 12.dp,
                    bottom = layoutState.bottomPadding,
                    start = 8.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header item: Album Name & Artist Name
                item(key = "album_header_text") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .staggeredSlideIn(
                                visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                                initialOffsetYPx = -80f,
                                skipAnimation = layoutState.hasPlayedEntryAnimation
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        AutoResizedText(
                            text = uiState.album?.name ?: "Loading Album...",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            minFontSize = 18.sp,
                            maxFontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (layoutState.artistName != null && layoutState.hasArtist) {
                            Text(
                                text = layoutState.artistName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { uiState.primaryArtist?.let { actions.onArtistClick(it.id, it.imageUrl) } }
                                    .basicMarquee()
                            )
                        }
                    }
                }

                // Songs List
                if (showContent) {
                    albumSongsListItems(
                        songsByDisc = layoutState.songsByDisc,
                        hasMultipleDiscs = layoutState.hasMultipleDiscs,
                        songs = uiState.songs,
                        selectedSongIds = layoutState.selectedSongIds,
                        isSelectionMode = layoutState.isSelectionMode,
                        isTransitionCompleted = layoutState.isTransitionCompleted,
                        hasPlayedEntryAnimation = layoutState.hasPlayedEntryAnimation,
                        onPlaySong = actions.onPlaySong,
                        toggleSongSelection = actions.onToggleSongSelection,
                        onMoreClick = actions.onMoreClick
                    )
                }

                // Featured Artists Section all the way at the end
                if (showContent && uiState.featuredArtists.isNotEmpty()) {
                    item(key = "featured_artists_section_last") {
                        FeaturedArtistsSection(
                            featuredArtists = uiState.featuredArtists,
                            playbackState = uiState.playbackState,
                            onArtistClick = actions.onArtistClick,
                            modifier = Modifier.staggeredSlideIn(
                                visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                                delayMs = 0,
                                initialOffsetYPx = 90f,
                                skipAnimation = layoutState.hasPlayedEntryAnimation
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumDetailCompactContent(
    uiState: AlbumDetailUiState,
    layoutState: AlbumLayoutState,
    actions: AlbumLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState
) {
    val showContent = layoutState.hasPlayedEntryAnimation || layoutState.isTransitionCompleted

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(hazeState),
        contentPadding = PaddingValues(bottom = layoutState.bottomPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Header with Album Artwork Background + slight transparent black overlay (Square Shaped)
        item {
            val keyId = uiState.album?.id ?: uiState.albumId
            val effectiveArtworkUri = uiState.album?.artworkUri?.toString() ?: uiState.artworkUri
            val context = LocalContext.current
            val albumPlaceholder = rememberVectorPainter(Icons.Default.Album)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                val request = remember(effectiveArtworkUri, keyId) {
                    ImageRequest.Builder(context)
                        .data(effectiveArtworkUri)
                        .apply {
                            if (keyId.isNotEmpty()) {
                                memoryCacheKey("album_art_$keyId")
                                placeholderMemoryCacheKey("album_art_$keyId")
                            }
                        }
                        .size(600, 600)
                        .crossfade(false)
                        .build()
                }

                AsyncImage(
                    model = request,
                    contentDescription = uiState.album?.name ?: "Album Artwork",
                    error = albumPlaceholder,
                    modifier = Modifier
                        .matchParentSize()
                        .albumSharedElement(key = "album_art_$keyId"),
                    contentScale = ContentScale.Crop
                )

                // Transparent black overlay for text readability
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(
                            top = layoutState.statusBarTop + 16.dp,
                            bottom = 20.dp,
                            start = 16.dp,
                            end = 16.dp
                        )
                        .staggeredSlideIn(
                            visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                            initialOffsetYPx = -80f,
                            skipAnimation = layoutState.hasPlayedEntryAnimation
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AutoResizedText(
                        text = uiState.album?.name ?: "Loading Album...",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        minFontSize = 18.sp,
                        maxFontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (layoutState.artistName != null && layoutState.hasArtist) {
                        Text(
                            text = layoutState.artistName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { uiState.primaryArtist?.let { actions.onArtistClick(it.id, it.imageUrl) } }
                                .basicMarquee()
                        )
                    }
                }
            }
        }

        // Album detail summary outside of image, above list, left aligned
        item {
            AlbumDetailsSummary(
                album = uiState.album,
                songs = uiState.songs,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .staggeredSlideIn(
                        visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                        delayMs = 0,
                        initialOffsetYPx = 90f,
                        skipAnimation = layoutState.hasPlayedEntryAnimation,
                        onComplete = actions.onEntryAnimationComplete
                    ),
                textAlign = TextAlign.Start
            )
        }

        // Songs List starting on actual normal background
        if (showContent) {
            albumSongsListItems(
                songsByDisc = layoutState.songsByDisc,
                hasMultipleDiscs = layoutState.hasMultipleDiscs,
                songs = uiState.songs,
                selectedSongIds = layoutState.selectedSongIds,
                isSelectionMode = layoutState.isSelectionMode,
                isTransitionCompleted = layoutState.isTransitionCompleted,
                hasPlayedEntryAnimation = layoutState.hasPlayedEntryAnimation,
                onPlaySong = actions.onPlaySong,
                toggleSongSelection = actions.onToggleSongSelection,
                onMoreClick = actions.onMoreClick
            )
        }

        // Featured Artists
        if (showContent && uiState.featuredArtists.isNotEmpty()) {
            item {
                FeaturedArtistsSection(
                    featuredArtists = uiState.featuredArtists,
                    playbackState = uiState.playbackState,
                    onArtistClick = actions.onArtistClick,
                    modifier = Modifier.staggeredSlideIn(
                        visible = if (layoutState.hasPlayedEntryAnimation) true else layoutState.isTransitionCompleted,
                        delayMs = 0,
                        initialOffsetYPx = 90f,
                        skipAnimation = layoutState.hasPlayedEntryAnimation
                    )
                )
            }
        }
    }
}

@Composable
private fun AlbumArtworkView(
    album: Album?,
    modifier: Modifier = Modifier,
    albumId: String = "",
    artworkUri: String? = album?.artworkUri?.toString()
) {
    val context = LocalContext.current
    val effectiveArtworkUri = album?.artworkUri?.toString() ?: artworkUri
    val keyId = album?.id ?: albumId
    val albumPlaceholder = rememberVectorPainter(Icons.Default.Album)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val request = remember(effectiveArtworkUri, keyId) {
            ImageRequest.Builder(context)
                .data(effectiveArtworkUri)
                .apply {
                    if (keyId.isNotEmpty()) {
                        memoryCacheKey("album_art_$keyId")
                        placeholderMemoryCacheKey("album_art_$keyId")
                    }
                }
                .size(600, 600)
                .crossfade(false)
                .build()
        }

        AsyncImage(
            model = request,
            contentDescription = album?.name ?: "Album Artwork",
            error = albumPlaceholder,
            modifier = Modifier
                .fillMaxSize()
                .albumSharedElement(key = "album_art_$keyId"),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun AlbumDetailsSummary(
    album: Album?,
    songs: List<Song>,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
    textAlign: TextAlign = TextAlign.Start
) {
    val yearText = remember(album?.year) { album?.year?.takeIf { it > 0 }?.toString() }
    val trackCount = songs.size
    val tracksText = remember(trackCount) { if (trackCount == 1) "1 track" else "$trackCount tracks" }
    val totalDurationMs = remember(songs) { songs.sumOf { it.durationMs } }
    val durationText = remember(totalDurationMs) { formatAlbumTotalTime(totalDurationMs) }

    val fullSummary = remember(yearText, tracksText, durationText) {
        listOfNotNull(yearText, tracksText, durationText.takeIf { it.isNotEmpty() })
            .joinToString(separator = " \u2022\u00A0")
    }

    Text(
        text = fullSummary,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = textColor,
        textAlign = textAlign,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun FeaturedArtistsSection(
    featuredArtists: List<Artist>,
    playbackState: PlaybackUiState,
    onArtistClick: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (featuredArtists.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val title = if (featuredArtists.size == 1) "Featured Artist" else "Featured Artists"
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(featuredArtists, key = { it.id }) { artist ->
                CollaboratorArtistCard(
                    artist = artist,
                    playingArtist = playbackState.artist,
                    playingAlbum = playbackState.album,
                    isPlaying = playbackState.isPlaying,
                    onClick = { onArtistClick(artist.id, artist.imageUrl) }
                )
            }
        }
    }
}

private fun LazyListScope.albumSongsListItems(
    songsByDisc: Map<Int, List<Song>>,
    hasMultipleDiscs: Boolean,
    songs: List<Song>,
    selectedSongIds: Set<String>,
    isSelectionMode: Boolean,
    isTransitionCompleted: Boolean,
    hasPlayedEntryAnimation: Boolean,
    onPlaySong: (Song) -> Unit,
    toggleSongSelection: (Song) -> Unit,
    onMoreClick: (Offset, IntSize, Song) -> Unit
) {
    val isVisible = if (hasPlayedEntryAnimation) true else isTransitionCompleted

    if (hasMultipleDiscs) {
        songsByDisc.forEach { (discNumber, discSongs) ->
            item(key = "disc_header_$discNumber") {
                Text(
                    text = "Disc $discNumber",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 8.dp,
                            bottom = 4.dp,
                            start = 16.dp,
                            end = 16.dp
                        )
                        .staggeredSlideIn(
                            visible = isVisible,
                            delayMs = 0,
                            initialOffsetYPx = 90f,
                            skipAnimation = hasPlayedEntryAnimation
                        )
                )
            }
            itemsIndexed(discSongs, key = { _, song -> song.id }) { _, song ->
                val isSelected = selectedSongIds.contains(song.id)
                SongListItem(
                    song = song,
                    onClick = {
                        if (isSelectionMode) {
                            toggleSongSelection(song)
                        } else {
                            onPlaySong(song)
                        }
                    },
                    isSelected = isSelected,
                    isSelectionMode = isSelectionMode,
                    showTrackNumber = true,
                    onLongClick = { toggleSongSelection(song) },
                    onMoreClick = { offset, size ->
                        onMoreClick(offset, size, song)
                    },
                    modifier = Modifier.staggeredSlideIn(
                        visible = isVisible,
                        delayMs = 0,
                        initialOffsetYPx = 90f,
                        skipAnimation = hasPlayedEntryAnimation
                    )
                )
            }
        }
    } else {
        itemsIndexed(songs, key = { _, song -> song.id }) { _, song ->
            val isSelected = selectedSongIds.contains(song.id)
            SongListItem(
                song = song,
                onClick = {
                    if (isSelectionMode) {
                        toggleSongSelection(song)
                    } else {
                        onPlaySong(song)
                    }
                },
                isSelected = isSelected,
                isSelectionMode = isSelectionMode,
                showTrackNumber = true,
                onLongClick = { toggleSongSelection(song) },
                onMoreClick = { offset, size ->
                    onMoreClick(offset, size, song)
                },
                modifier = Modifier.staggeredSlideIn(
                    visible = isVisible,
                    delayMs = 0,
                    initialOffsetYPx = 90f,
                    skipAnimation = hasPlayedEntryAnimation
                )
            )
        }
    }
}

@Composable
private fun Modifier.staggeredSlideIn(
    visible: Boolean,
    delayMs: Int = 0,
    durationMs: Int = 350,
    initialOffsetYPx: Float = 90f,
    skipAnimation: Boolean = false,
    onComplete: (() -> Unit)? = null
): Modifier {
    if (skipAnimation) {
        return this
    }

    val progress = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            if (delayMs > 0) {
                delay(delayMs.toLong())
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = EaseOutCubic)
            )
            onComplete?.invoke()
        } else {
            progress.snapTo(0f)
        }
    }

    return this.graphicsLayer {
        this.alpha = progress.value
        this.translationY = (1f - progress.value) * initialOffsetYPx
    }
}

private fun formatAlbumTotalTime(totalDurationMs: Long): String {
    if (totalDurationMs <= 0) return ""
    val totalMinutes = ceil(totalDurationMs / 60000.0).toLong()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return when {
        hours > 0 && minutes > 0 -> "$hours hr $minutes min"
        hours > 0 -> "$hours hr"
        minutes == 1L -> "1 min"
        else -> "$minutes mins"
    }
}

// -----------------------------------------------------------------------------
// PREVIEWS
// -----------------------------------------------------------------------------

private val samplePreviewAlbum = Album(
    id = "album_1",
    name = "Lorem Ipsum Dolor Sit Amet",
    artist = "Lorem Ipsum",
    year = 2024,
    artworkUri = null,
    trackCount = 12
)

private val samplePreviewPrimaryArtist = Artist(
    id = "lorem_ipsum",
    name = "Lorem Ipsum",
    trackCount = 12
)

private val samplePreviewFeaturedArtists = listOf(
    Artist(id = "dolor_sit", name = "Dolor Sit", trackCount = 2),
    Artist(id = "amet_consectetur", name = "Amet Consectetur", trackCount = 1),
    Artist(id = "adipiscing_elit", name = "Adipiscing Elit", trackCount = 1),
    Artist(id = "sed_do", name = "Sed Do", trackCount = 1)
)

private val samplePreviewSongsMultiDisc = listOf(
    Song(
        id = "d1_1",
        uri = Uri.EMPTY,
        title = "Lorem Ipsum Dolor",
        artist = "Lorem Ipsum",
        album = "Lorem Ipsum Dolor Sit Amet",
        durationMs = 274000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2024,
        artworkUri = null,
        fileName = "d1_track1.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Ipsum"
    ),
    Song(
        id = "d1_2",
        uri = Uri.EMPTY,
        title = "Sit Amet Consectetur",
        artist = "Lorem Ipsum feat. Dolor Sit",
        album = "Lorem Ipsum Dolor Sit Amet",
        durationMs = 248000L,
        trackNumber = 2,
        discNumber = 1,
        year = 2024,
        artworkUri = null,
        fileName = "d1_track2.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Ipsum, Dolor Sit"
    ),
    Song(
        id = "d2_1",
        uri = Uri.EMPTY,
        title = "Adipiscing Elit Sed",
        artist = "Lorem Ipsum",
        album = "Lorem Ipsum Dolor Sit Amet",
        durationMs = 264000L,
        trackNumber = 1,
        discNumber = 2,
        year = 2024,
        artworkUri = null,
        fileName = "d2_track1.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Ipsum"
    ),
    Song(
        id = "d2_2",
        uri = Uri.EMPTY,
        title = "Eiusmod Tempor Incididunt",
        artist = "Lorem Ipsum",
        album = "Lorem Ipsum Dolor Sit Amet",
        durationMs = 382000L,
        trackNumber = 2,
        discNumber = 2,
        year = 2024,
        artworkUri = null,
        fileName = "d2_track2.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Ipsum"
    )
)

private val samplePreviewPlaybackState = PlaybackUiState(
    trackTitle = "Sit Amet Consectetur",
    artist = "Lorem Ipsum feat. Dolor Sit",
    album = "Lorem Ipsum Dolor Sit Amet",
    isPlaying = true
)

private val samplePreviewPlaylists = listOf(
    Playlist(id = 1, name = "Lorem Playlist", songCount = 12),
    Playlist(id = 2, name = "Ipsum Playlist", songCount = 45)
)

@Preview(
    name = "Portrait Light",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "Album Detail Screen",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun AlbumDetailScreenPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumDetailContent(
                uiState = AlbumDetailUiState(
                    album = samplePreviewAlbum,
                    primaryArtist = samplePreviewPrimaryArtist,
                    songs = samplePreviewSongsMultiDisc,
                    featuredArtists = samplePreviewFeaturedArtists,
                    playbackState = samplePreviewPlaybackState,
                    playlists = samplePreviewPlaylists
                ),
                actions = AlbumDetailActions(
                    onBack = {},
                    onArtistClick = { _, _ -> }
                )
            )
        }
    }
}
