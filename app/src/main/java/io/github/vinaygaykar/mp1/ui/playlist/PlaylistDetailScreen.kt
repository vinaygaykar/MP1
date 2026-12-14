package io.github.vinaygaykar.mp1.ui.playlist

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.components.AutoResizedText
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.components.rememberMultiSelectState
import io.github.vinaygaykar.mp1.ui.components.rememberSongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectionOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.rememberPlaylistSelectionState
import io.github.vinaygaykar.mp1.ui.theme.DynamicThemeHelper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlin.math.ceil

private fun getDeterministicVibrantSeedColor(title: String): Color {
    if (title.isBlank()) return Color(0xFF6200EE)
    val hash = title.hashCode()
    val positiveHash = hash.toLong() and 0x7FFFFFFF
    val hue = (positiveHash % 360).toFloat()
    val argb = androidx.core.graphics.ColorUtils.HSLToColor(floatArrayOf(hue, 0.85f, 0.50f))
    return Color(argb)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    onBack: () -> Unit,
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val playlist by viewModel.playlist.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playbackState by playerViewModel.playbackState.collectAsState()

    val playlistTitle = playlist?.name ?: viewModel.initialPlaylistName
    val displayPlaylistTitle = if (playlistTitle.isBlank()) "Playlist" else playlistTitle

    PlaylistDetailContent(
        playlistName = displayPlaylistTitle,
        songs = songs,
        playlists = playlists,
        playbackState = playbackState,
        onBack = onBack,
        onShufflePlay = { viewModel.playPlaylist(shuffle = true) },
        onSongClick = { song -> viewModel.playSong(song) },
        onPlayNext = { songList -> viewModel.playNext(songList) },
        onAddToQueue = { song -> viewModel.addToQueue(song) },
        onAddSongsToQueue = { songList -> viewModel.addToQueue(songList) },
        onAddSongsToPlaylist = { playlistId, songList -> viewModel.addSongsToPlaylist(playlistId, songList) },
        onCreatePlaylistAndAddSongs = { name, songList -> viewModel.createPlaylistAndAddSongs(name, songList) },
        onRenamePlaylist = { newName -> viewModel.renamePlaylist(newName) },
        onDeletePlaylist = {
            viewModel.deletePlaylist(onDeleted = onBack)
        },
        onHideNowPlayingView = onHideNowPlayingView,
        onShowNowPlayingView = onShowNowPlayingView,
        onMiniPlayerCollapseChange = onMiniPlayerCollapseChange
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailContent(
    playlistName: String,
    songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onShufflePlay: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayNext: (List<Song>) -> Unit = {},
    onAddToQueue: (Song) -> Unit = {},
    onAddSongsToQueue: (List<Song>) -> Unit = {},
    onAddSongsToPlaylist: (Long, List<Song>) -> Unit = { _, _ -> },
    onCreatePlaylistAndAddSongs: (String, List<Song>) -> Unit = { _, _ -> },
    onRenamePlaylist: (String) -> Unit = {},
    onDeletePlaylist: () -> Unit = {},
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    initialSelectedSongIds: Set<String> = emptySet(),
    initialShowMultiSelectionSheet: Boolean = false
) {
    val isDark = isSystemInDarkTheme()

    val displayPlaylistTitle = if (playlistName.isBlank()) "Playlist" else playlistName

    val seedColor = remember(displayPlaylistTitle) {
        getDeterministicVibrantSeedColor(displayPlaylistTitle)
    }

    val themeColorScheme: ColorScheme = remember(seedColor, isDark) {
        DynamicThemeHelper.createDynamicColorScheme(seedColor, isDark = isDark)
    }

    val hazeState = remember { HazeState() }
    val multiSelectState = rememberMultiSelectState(initialSelectedSongIds, initialShowMultiSelectionSheet)
    val heroOverlayState = rememberSongHeroOverlayState()
    val playlistSelectionState = rememberPlaylistSelectionState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(heroOverlayState.isOpen, multiSelectState.isActionPopupOpen) {
        if (heroOverlayState.isOpen || multiSelectState.isActionPopupOpen) {
            onHideNowPlayingView()
        } else {
            onShowNowPlayingView()
        }
    }

    MaterialTheme(colorScheme = themeColorScheme) {
        val isPlayerActive = playbackState.trackTitle.isNotEmpty()
        val lazyListState = rememberLazyListState()

        LaunchedEffect(playbackState.trackTitle) {
            onMiniPlayerCollapseChange(false)
        }

        LaunchedEffect(playbackState.isPlaying) {
            onMiniPlayerCollapseChange(false)
        }

        val nestedScrollConnection = remember(onMiniPlayerCollapseChange) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y
                    if (deltaY < -8f) {
                        onMiniPlayerCollapseChange(true)
                    } else if (deltaY > 8f) {
                        onMiniPlayerCollapseChange(false)
                    }
                    return Offset.Zero
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
            val navBarsPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val bottomPadding = if (isPlayerActive) 72.dp + navBarsPadding else navBarsPadding + 16.dp

            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(
                    start = 0.dp,
                    end = 0.dp,
                    top = statusBarTop + 52.dp,
                    bottom = bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. Playlist Name
                item {
                    AutoResizedText(
                        text = displayPlaylistTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        maxLines = 3,
                        minFontSize = 20.sp,
                        maxFontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // 2. Track Count, Total Duration, and Shuffle Control
                item {
                    val trackCount = songs.size
                    val totalDurationMs = remember(songs) { songs.sumOf { it.durationMs } }
                    val totalMinutes = remember(totalDurationMs) { ceil(totalDurationMs / 60000.0).toInt() }

                    val songsText = if (trackCount == 1) "1 song" else "$trackCount songs"
                    val durationText = if (totalMinutes == 1) "1 min" else "$totalMinutes mins"
                    val infoText = if (trackCount > 0) "$songsText • $durationText" else "$songsText • 0 mins"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = infoText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FilledTonalIconButton(
                            onClick = onShufflePlay,
                            enabled = songs.isNotEmpty(),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Shuffle"
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // 3. Songs List or Empty State Description
                if (songs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No songs in this playlist yet.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "You can add songs to your playlist from the Songs tab in your library.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(songs, key = { it.id }) { song ->
                        val isSelected = multiSelectState.selectedSongIds.contains(song.id)
                        SongListItem(
                            song = song,
                            onClick = {
                                if (multiSelectState.isSelectionMode) {
                                    multiSelectState.toggle(song)
                                } else {
                                    onSongClick(song)
                                }
                            },
                            isSelected = isSelected,
                            isSelectionMode = multiSelectState.isSelectionMode,
                            showTrackNumber = false,
                            onLongClick = {
                                multiSelectState.toggle(song)
                            },
                            onMoreClick = { offset, size ->
                                heroOverlayState.show(song, offset, size)
                            }
                        )
                    }
                }
            }

            // Floating Buttons (Top Bar area)
            if (!multiSelectState.isActionPopupOpen) {
                // Floating Back Button (Top Left)
                FilledTonalIconButton(
                    onClick = onBack,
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

                // Floating Kebab Menu Button (Top Right)
                var showMenu by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(end = 16.dp, top = 8.dp)
                        .zIndex(3f)
                ) {
                    FilledTonalIconButton(
                        onClick = { showMenu = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options"
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMenu = false
                                showEditDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }

            if (showEditDialog) {
                EditPlaylistDialog(
                    initialName = displayPlaylistTitle,
                    onDismiss = { showEditDialog = false },
                    onSave = { newName ->
                        onRenamePlaylist(newName)
                    }
                )
            }

            if (showDeleteDialog) {
                DeletePlaylistConfirmDialog(
                    playlistName = displayPlaylistTitle,
                    onDismiss = { showDeleteDialog = false },
                    onConfirmDelete = {
                        onDeletePlaylist()
                    }
                )
            }

            SongsMultiSelectOverlay(
                state = multiSelectState,
                allSongs = songs,
                hazeState = hazeState,
                bottomPadding = bottomPadding,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddSongsToQueue,
                onAddToPlaylist = { selectedSongs ->
                    playlistSelectionState.openForSongs(selectedSongs)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .zIndex(5f)
            )

            SongHeroOverlay(
                state = heroOverlayState,
                hazeState = hazeState,
                onPlayNext = { song -> onPlayNext(listOf(song)) },
                onAddToQueue = { song -> onAddToQueue(song) },
                onAddToPlaylist = { song ->
                    playlistSelectionState.openForSongs(listOf(song))
                }
            )

            PlaylistSelectionOverlay(
                state = playlistSelectionState,
                playlists = playlists,
                onAddSongsToPlaylist = onAddSongsToPlaylist,
                onCreatePlaylistAndAddSongs = onCreatePlaylistAndAddSongs,
                onCompleted = {
                    multiSelectState.clear()
                }
            )
        }
    }
}

@Composable
private fun EditPlaylistDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var playlistName by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Playlist Name",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = playlistName,
                onValueChange = { playlistName = it },
                label = { Text("Playlist Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (playlistName.isNotBlank()) {
                        onSave(playlistName.trim())
                        onDismiss()
                    }
                },
                enabled = playlistName.isNotBlank() && playlistName.trim() != initialName
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DeletePlaylistConfirmDialog(
    playlistName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete Playlist",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Are you sure you want to delete \"$playlistName\"? This action cannot be undone.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmDelete()
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private val samplePreviewSongs = listOf(
    Song(
        id = "1",
        uri = Uri.EMPTY,
        title = "Midnight City",
        artist = "M83",
        album = "Hurry Up, We're Dreaming",
        durationMs = 243000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2011,
        artworkUri = null,
        fileName = "midnight_city.mp3",
        lastModified = 0L,
        artistsDisplayString = "M83"
    ),
    Song(
        id = "2",
        uri = Uri.EMPTY,
        title = "Starboy",
        artist = "The Weeknd",
        album = "Starboy",
        durationMs = 230000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2016,
        artworkUri = null,
        fileName = "starboy.mp3",
        lastModified = 0L,
        artistsDisplayString = "The Weeknd"
    ),
    Song(
        id = "3",
        uri = Uri.EMPTY,
        title = "Get Lucky",
        artist = "Daft Punk",
        album = "Random Access Memories",
        durationMs = 248000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2013,
        artworkUri = null,
        fileName = "get_lucky.mp3",
        lastModified = 0L,
        artistsDisplayString = "Daft Punk"
    )
)

private val samplePreviewPlaybackState = PlaybackUiState(
    trackTitle = "Midnight City",
    artist = "M83",
    album = "Hurry Up, We're Dreaming",
    isPlaying = true
)

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Playlist Detail Screen - Content
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Playlist Detail Screen - Content",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistDetailScreenContentPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistDetailContent(
                playlistName = "Favorites",
                songs = samplePreviewSongs,
                playbackState = samplePreviewPlaybackState,
                onBack = {},
                onShufflePlay = {},
                onSongClick = {},
                onAddToQueue = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Playlist Detail Screen - Empty State
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Playlist Detail Screen - Empty State",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistDetailScreenEmptyPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistDetailContent(
                playlistName = "Empty Playlist",
                songs = emptyList(),
                playbackState = PlaybackUiState(),
                onBack = {},
                onShufflePlay = {},
                onSongClick = {},
                onAddToQueue = {}
            )
        }
    }
}
