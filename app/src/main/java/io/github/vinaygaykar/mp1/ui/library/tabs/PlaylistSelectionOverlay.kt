package io.github.vinaygaykar.mp1.ui.library.tabs

import android.content.res.Configuration
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.components.LocalSharedTransitionScope
import io.github.vinaygaykar.mp1.ui.components.PlaylistAddAnimation
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

/**
 * State holder for adding songs to a playlist (picking an existing playlist or creating a new one).
 */
class PlaylistSelectionState {
    var pendingSongs by mutableStateOf<List<Song>>(emptyList())
        private set

    var showPickerSheet by mutableStateOf(false)
        private set

    var showCreateDialog by mutableStateOf(false)
        private set

    var selectedPlaylistForOverlay by mutableStateOf<Playlist?>(null)
        private set

    val isFlowActive get() = showPickerSheet || showCreateDialog || selectedPlaylistForOverlay != null

    fun openForSongs(songs: List<Song>) {
        if (songs.isNotEmpty()) {
            pendingSongs = songs
            showPickerSheet = true
            showCreateDialog = false
            selectedPlaylistForOverlay = null
        }
    }

    fun openCreateDialog() {
        showPickerSheet = false
        showCreateDialog = true
        selectedPlaylistForOverlay = null
    }

    fun selectPlaylist(playlist: Playlist) {
        showPickerSheet = false
        showCreateDialog = false
        selectedPlaylistForOverlay = playlist
    }

    fun dismissAll() {
        showPickerSheet = false
        showCreateDialog = false
        selectedPlaylistForOverlay = null
        pendingSongs = emptyList()
    }
}

@Composable
fun rememberPlaylistSelectionState(): PlaylistSelectionState {
    return remember { PlaylistSelectionState() }
}

/**
 * Self-contained overlay managing PlaylistPickerDialog, CreatePlaylistDialog,
 * and the full-screen playlist selected overlay.
 */
@Composable
fun PlaylistSelectionOverlay(
    state: PlaylistSelectionState,
    playlists: List<Playlist>,
    onAddSongsToPlaylist: (Long, List<Song>) -> Unit,
    onCreatePlaylistAndAddSongs: (String, List<Song>) -> Unit,
    onCompleted: () -> Unit = {}
) {
    if (state.showPickerSheet) {
        PlaylistPickerDialog(
            playlists = playlists,
            onDismiss = { state.dismissAll() },
            onSelectPlaylist = { playlist ->
                state.selectPlaylist(playlist)
            },
            onCreateNewPlaylist = {
                state.openCreateDialog()
            }
        )
    }

    if (state.showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { state.dismissAll() },
            onCreate = { playlistName ->
                val newPlaylist = Playlist(id = -1, name = playlistName)
                state.selectPlaylist(newPlaylist)
            }
        )
    }

    state.selectedPlaylistForOverlay?.let { playlist ->
        PlaylistSelectedOverlayDialog(
            playlist = playlist,
            songs = state.pendingSongs,
            onDismiss = {
                val songs = state.pendingSongs
                val isCreateNew = (playlist.id == -1L)
                val createName = playlist.name
                val playlistId = playlist.id
                state.dismissAll()
                if (isCreateNew) {
                    onCreatePlaylistAndAddSongs(createName, songs)
                } else {
                    onAddSongsToPlaylist(playlistId, songs)
                }
                onCompleted()
            }
        )
    }
}

/**
 * Full-screen overlay displaying the selected playlist icon and title on top of a dark scrim,
 * blocking all background interactions until dismissed automatically or via tap.
 */
@Composable
fun PlaylistSelectedOverlayDialog(
    playlist: Playlist,
    onDismiss: () -> Unit,
    songs: List<Song>
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                PlaylistAddAnimation(
                    playlist = playlist,
                    songs = songs,
                    iconSize = 160.dp,
                    onFinished = onDismiss
                )

                // The animation area includes all the discs, so the title can't overlap them
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var playlistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Playlist",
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
                        onCreate(playlistName.trim())
                        // onDismiss()
                    }
                },
                enabled = playlistName.isNotBlank()
            ) {
                Text("Create")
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
fun CreatePlaylistItemCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Playlist",
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "New",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Playlist selection dialog for adding selected songs to a playlist with Expressive M3 styling,
 * displaying playlists in a grid layout with a "New" playlist option at the 1st position.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PlaylistPickerDialog(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Playlist) -> Unit,
    onCreateNewPlaylist: () -> Unit
) {
    val gridState = rememberLazyGridState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add to Playlist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            CompositionLocalProvider(LocalSharedTransitionScope provides null) {
                val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()
                val columns = when {
                    isWideWindow -> 4
                    isCompactHeight -> 2
                    else -> 2
                }

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "create_new_playlist") {
                            CreatePlaylistItemCard(
                                onClick = onCreateNewPlaylist
                            )
                        }

                        items(playlists, key = { it.id }) { playlist ->
                            PlaylistItemCard(
                                playlist = playlist,
                                onClick = {
                                    onSelectPlaylist(playlist)
                                    // onDismiss()
                                },
                                enableSharedElement = false
                            )
                        }
                    }

                    Box(modifier = Modifier.matchParentSize()) {
                        SimpleScrollBar(
                            gridState = gridState,
                            modifier = Modifier.align(Alignment.CenterEnd),
                            paddingEnd = 0.dp
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Deprecated(
    message = "Use PlaylistPickerDialog instead",
    replaceWith = ReplaceWith("PlaylistPickerDialog(playlists, onDismiss, onSelectPlaylist, onCreateNewPlaylist)")
)
@Composable
fun PlaylistPickerBottomSheet(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Playlist) -> Unit,
    onCreateNewPlaylist: () -> Unit
) {
    PlaylistPickerDialog(
        playlists = playlists,
        onDismiss = onDismiss,
        onSelectPlaylist = onSelectPlaylist,
        onCreateNewPlaylist = onCreateNewPlaylist
    )
}

@Preview(name = "Selected Playlist Overlay", showBackground = true)
@Composable
private fun PlaylistSelectedOverlayDialogPreview() {
    MusicPlayerTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            PlaylistSelectedOverlayDialog(
                playlist = Playlist(id = 1, name = "Favorites", songCount = 42),
                onDismiss = {},
                songs = emptyList()
            )
        }
    }
}

@Preview(
    name = "Portrait Light",
    group = "Create Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "Create Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CreatePlaylistDialogPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CreatePlaylistDialog(
                onDismiss = {},
                onCreate = {}
            )
        }
    }
}


@Preview(
    name = "Portrait Light",
    group = "Picker Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "Picker Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun PlaylistPickerDialogPreview() {
    val samplePlaylists = remember {
        listOf(
            Playlist(id = 1, name = "Favorites", songCount = 42),
            Playlist(id = 2, name = "Workout Beats", songCount = 18),
            Playlist(id = 3, name = "Chill Lofi", songCount = 35),
            Playlist(id = 4, name = "Road Trip Hits", songCount = 20)
        )
    }
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistPickerDialog(
                playlists = samplePlaylists,
                onDismiss = {},
                onSelectPlaylist = {},
                onCreateNewPlaylist = {}
            )
        }
    }
}
