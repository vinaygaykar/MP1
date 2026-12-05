package io.github.vinaygaykar.mp1.ui.library.tabs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song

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

    val isFlowActive get() = showPickerSheet || showCreateDialog

    fun openForSongs(songs: List<Song>) {
        if (songs.isNotEmpty()) {
            pendingSongs = songs
            showPickerSheet = true
            showCreateDialog = false
        }
    }

    fun openCreateDialog() {
        showPickerSheet = false
        showCreateDialog = true
    }

    fun dismissAll() {
        showPickerSheet = false
        showCreateDialog = false
        pendingSongs = emptyList()
    }
}

@Composable
fun rememberPlaylistSelectionState(): PlaylistSelectionState {
    return remember { PlaylistSelectionState() }
}

/**
 * Self-contained overlay managing PlaylistPickerBottomSheet and CreatePlaylistDialog.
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
        PlaylistPickerBottomSheet(
            playlists = playlists,
            onDismiss = { state.dismissAll() },
            onSelectPlaylist = { playlist ->
                val songs = state.pendingSongs
                state.dismissAll()
                onAddSongsToPlaylist(playlist.id, songs)
                onCompleted()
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
                val songs = state.pendingSongs
                state.dismissAll()
                onCreatePlaylistAndAddSongs(playlistName, songs)
                onCompleted()
            }
        )
    }
}
