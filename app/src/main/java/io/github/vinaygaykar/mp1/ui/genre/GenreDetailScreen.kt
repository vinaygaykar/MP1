package io.github.vinaygaykar.mp1.ui.genre

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.vinaygaykar.mp1.domain.models.Genre
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.components.AutoResizedText
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.components.rememberMultiSelectState
import io.github.vinaygaykar.mp1.ui.components.rememberSongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectionOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.rememberPlaylistSelectionState
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

data class GenreDetailUiState(
    val genre: Genre? = null,
    val genreId: String = "",
    val genreName: String = "",
    val songs: List<Song> = emptyList(),
    val playbackState: PlaybackUiState = PlaybackUiState(),
    val playlists: List<Playlist> = emptyList()
)

data class GenreDetailActions(
    val onBack: () -> Unit = {},
    val onAlbumClick: (String, String?) -> Unit = { _, _ -> },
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

data class GenreLayoutState(
    val genreTitle: String = "",
    val selectedSongIds: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val bottomPadding: Dp = 0.dp,
    val statusBarTop: Dp = 0.dp
)

data class GenreLayoutActions(
    val onBack: () -> Unit = {},
    val onPlaySong: (Song) -> Unit = {},
    val onToggleSongSelection: (Song) -> Unit = {},
    val onMoreClick: (Offset, IntSize, Song) -> Unit = { _, _, _ -> }
)

@Composable
fun GenreDetailScreen(
    onBack: () -> Unit,
    onAlbumClick: (String, String?) -> Unit = { _, _ -> },
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    viewModel: GenreDetailViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val genre by viewModel.genre.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playbackState by playerViewModel.playbackState.collectAsState()

    val genreName = genre?.name ?: viewModel.initialGenreName

    val uiState = remember(genre, songs, playlists, playbackState, viewModel.genreId, genreName) {
        GenreDetailUiState(
            genre = genre,
            genreId = viewModel.genreId,
            genreName = genreName,
            songs = songs,
            playbackState = playbackState,
            playlists = playlists
        )
    }

    val actions = remember(
        onBack, onAlbumClick, onHideNowPlayingView, onShowNowPlayingView, onMiniPlayerCollapseChange, viewModel
    ) {
        GenreDetailActions(
            onBack = onBack,
            onAlbumClick = onAlbumClick,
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

    GenreDetailContent(
        uiState = uiState,
        actions = actions
    )
}

@Composable
fun GenreDetailContent(
    uiState: GenreDetailUiState,
    actions: GenreDetailActions,
    modifier: Modifier = Modifier
) {
    val hazeState = remember { HazeState() }
    val multiSelectState = rememberMultiSelectState()
    val heroOverlayState = rememberSongHeroOverlayState()
    val playlistSelectionState = rememberPlaylistSelectionState()

    LaunchedEffect(heroOverlayState.isOpen, multiSelectState.isActionPopupOpen) {
        if (heroOverlayState.isOpen || multiSelectState.isActionPopupOpen) {
            actions.onHideNowPlayingView()
        } else {
            actions.onShowNowPlayingView()
        }
    }

    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()
    val isPlayerActive = uiState.playbackState.trackTitle.isNotEmpty()
    val lazyListState = rememberLazyListState()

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

    BackHandler(enabled = multiSelectState.isActionPopupOpen) {
        multiSelectState.isSheetExpanded = false
    }

    BackHandler(enabled = multiSelectState.isSelectionMode && !multiSelectState.isActionPopupOpen) {
        multiSelectState.clear()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottomPadding = if (isPlayerActive) 72.dp + 16.dp + navBarBottom else 16.dp + navBarBottom

        val genreTitle = uiState.genreName.ifBlank { uiState.genre?.name ?: "Genre" }

        val layoutState = remember(genreTitle, multiSelectState.selectedSongIds, multiSelectState.isSelectionMode, bottomPadding, statusBarTop) {
            GenreLayoutState(
                genreTitle = genreTitle,
                selectedSongIds = multiSelectState.selectedSongIds,
                isSelectionMode = multiSelectState.isSelectionMode,
                bottomPadding = bottomPadding,
                statusBarTop = statusBarTop
            )
        }

        val layoutActions = remember(actions, multiSelectState, heroOverlayState) {
            GenreLayoutActions(
                onBack = actions.onBack,
                onPlaySong = actions.onPlaySong,
                onToggleSongSelection = { multiSelectState.toggle(it) },
                onMoreClick = { offset, size, song ->
                    heroOverlayState.show(song, offset, size)
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isWideWindow -> {
                    GenreDetailLandscapeContent(
                        uiState = uiState,
                        layoutState = layoutState,
                        actions = layoutActions,
                        lazyListState = lazyListState,
                        hazeState = hazeState
                    )
                }
                isCompactHeight -> {
                    GenreDetailCompactContent(
                        uiState = uiState,
                        layoutState = layoutState,
                        actions = layoutActions,
                        lazyListState = lazyListState,
                        hazeState = hazeState
                    )
                }
                else -> {
                    GenreDetailPortraitContent(
                        uiState = uiState,
                        layoutState = layoutState,
                        actions = layoutActions,
                        lazyListState = lazyListState,
                        hazeState = hazeState
                    )
                }
            }

            // Floating Back Arrow
            if (!multiSelectState.isActionPopupOpen) {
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
                },
                onAlbumClick = { albumId -> actions.onAlbumClick(albumId, null) }
            )
        }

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

@Composable
private fun GenreDetailPortraitContent(
    uiState: GenreDetailUiState,
    layoutState: GenreLayoutState,
    actions: GenreLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
            contentPadding = PaddingValues(bottom = layoutState.bottomPadding)
        ) {
            // Pane 1: Genre Title (128.dp height in portrait mode)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 40.dp)
                        .height(128.dp)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AutoResizedText(
                        text = layoutState.genreTitle.uppercase(),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            // Pane 2: List of Songs
            if (uiState.songs.isEmpty()) {
                item {
                    EmptyState(
                        message = "No songs found in this genre.",
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                items(
                    items = uiState.songs,
                    key = { it.id }
                ) { song ->
                    SongListItem(
                        song = song,
                        isSelected = layoutState.selectedSongIds.contains(song.id),
                        isSelectionMode = layoutState.isSelectionMode,
                        onClick = {
                            if (layoutState.isSelectionMode) {
                                actions.onToggleSongSelection(song)
                            } else {
                                actions.onPlaySong(song)
                            }
                        },
                        onLongClick = {
                            actions.onToggleSongSelection(song)
                        },
                        onMoreClick = { offset, size ->
                            actions.onMoreClick(offset, size, song)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreDetailCompactContent(
    uiState: GenreDetailUiState,
    layoutState: GenreLayoutState,
    actions: GenreLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState),
            contentPadding = PaddingValues(bottom = layoutState.bottomPadding)
        ) {
            // Pane 1: Genre Title (required height in compact mode)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 40.dp)
                        .wrapContentHeight()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AutoResizedText(
                        text = layoutState.genreTitle.uppercase(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            // Pane 2: List of Songs
            if (uiState.songs.isEmpty()) {
                item {
                    EmptyState(
                        message = "No songs found in this genre.",
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                items(
                    items = uiState.songs,
                    key = { it.id }
                ) { song ->
                    SongListItem(
                        song = song,
                        isSelected = layoutState.selectedSongIds.contains(song.id),
                        isSelectionMode = layoutState.isSelectionMode,
                        onClick = {
                            if (layoutState.isSelectionMode) {
                                actions.onToggleSongSelection(song)
                            } else {
                                actions.onPlaySong(song)
                            }
                        },
                        onLongClick = {
                            actions.onToggleSongSelection(song)
                        },
                        onMoreClick = { offset, size ->
                            actions.onMoreClick(offset, size, song)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreDetailLandscapeContent(
    uiState: GenreDetailUiState,
    layoutState: GenreLayoutState,
    actions: GenreLayoutActions,
    lazyListState: LazyListState,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
    ) {
        // Left Pane (40% of screen: show genre title in center)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.4f)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AutoResizedText(
                text = layoutState.genreTitle.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 3
            )
        }

        // Right Pane (Remaining width: show list of songs)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.6f)
        ) {
            if (uiState.songs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        message = "No songs found in this genre.",
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState),
                    contentPadding = PaddingValues(
                        top = layoutState.statusBarTop + 16.dp,
                        bottom = layoutState.bottomPadding
                    )
                ) {
                    items(
                        items = uiState.songs,
                        key = { it.id }
                    ) { song ->
                        SongListItem(
                            song = song,
                            isSelected = layoutState.selectedSongIds.contains(song.id),
                            isSelectionMode = layoutState.isSelectionMode,
                            onClick = {
                                if (layoutState.isSelectionMode) {
                                    actions.onToggleSongSelection(song)
                                } else {
                                    actions.onPlaySong(song)
                                }
                            },
                            onLongClick = {
                                actions.onToggleSongSelection(song)
                            },
                            onMoreClick = { offset, size ->
                                actions.onMoreClick(offset, size, song)
                            }
                        )
                    }
                }
            }
        }
    }
}

private val sampleSongs = listOf(
    Song(
        id = "1",
        uri = Uri.EMPTY,
        title = "Rock Anthem",
        artist = "The Rockers",
        album = "Rock Forever",
        durationMs = 210000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2021,
        artworkUri = null,
        fileName = "rock_anthem.mp3",
        lastModified = 0L,
        artistsDisplayString = "The Rockers"
    ),
    Song(
        id = "2",
        uri = Uri.EMPTY,
        title = "Electric Storm",
        artist = "Thunderbolt",
        album = "High Voltage",
        durationMs = 195000L,
        trackNumber = 2,
        discNumber = 1,
        year = 2022,
        artworkUri = null,
        fileName = "electric_storm.mp3",
        lastModified = 0L,
        artistsDisplayString = "Thunderbolt"
    )
)

@Preview(
    name = "Genre Detail - Portrait Light",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Genre Detail - Portrait Dark",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Genre Detail - Landscape Light",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Genre Detail - Compact Light",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun GenreDetailScreenPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            GenreDetailContent(
                uiState = GenreDetailUiState(
                    genre = Genre(id = "1", name = "Rock", trackCount = 2),
                    genreName = "Rock",
                    songs = sampleSongs
                ),
                actions = GenreDetailActions()
            )
        }
    }
}
