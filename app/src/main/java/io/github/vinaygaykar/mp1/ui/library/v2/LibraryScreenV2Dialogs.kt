package io.github.vinaygaykar.mp1.ui.library.v2

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.library.LibraryViewModel
import io.github.vinaygaykar.mp1.ui.library.tabs.CreatePlaylistDialog
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistPickerDialog
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectedOverlayDialog

/**
 * Encapsulates dialogs and bottom sheets triggered within the Library screen.
 */
@Composable
internal fun LibraryDialogsAndSheets(
    uiState: LibraryUiState,
    viewModel: LibraryViewModel? = null,
    libraryState: LibraryState,
    onDismissImportError: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylists: (Set<Long>) -> Unit,
    onAddSongsToPlaylist: (Long, List<Song>) -> Unit,
    onCreatePlaylistWithSongs: (String, List<Song>) -> Unit
) {
    val songsMap = remember(uiState.songs) { uiState.songs.associateBy { it.id } }
    val selectedSongs = remember(songsMap, libraryState.selectedSongIds) {
        libraryState.selectedSongIds.mapNotNull { songsMap[it] }
    }
    var selectedPlaylistForOverlay by remember { mutableStateOf<Playlist?>(null) }

    if (libraryState.showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { libraryState.showCreateDialog = false },
            onCreate = { name -> onCreatePlaylist(name) }
        )
    }

    if (uiState.importError != null) {
        AlertDialog(
            onDismissRequest = onDismissImportError,
            title = {
                Text(
                    text = "Import Failed",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = uiState.importError,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissImportError) {
                    Text("OK")
                }
            }
        )
    }

    val targetSongs = remember(libraryState.pendingSongsForPlaylist, selectedSongs) {
        if (libraryState.pendingSongsForPlaylist.isNotEmpty()) libraryState.pendingSongsForPlaylist else selectedSongs
    }

    if (libraryState.showCreatePlaylistForSelectionDialog) {
        CreatePlaylistDialog(
            onDismiss = {
                libraryState.showCreatePlaylistForSelectionDialog = false
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            },
            onCreate = { name ->
                libraryState.showCreatePlaylistForSelectionDialog = false
                selectedPlaylistForOverlay = Playlist(id = -1, name = name)
            }
        )
    }

    if (libraryState.showPlaylistSelectionSheet) {
        val playlistsState = viewModel?.playlists?.collectAsState()
        val playlists = playlistsState?.value ?: uiState.playlists
        PlaylistPickerDialog(
            playlists = playlists,
            onDismiss = {
                libraryState.showPlaylistSelectionSheet = false
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            },
            onSelectPlaylist = { playlist ->
                libraryState.showPlaylistSelectionSheet = false
                selectedPlaylistForOverlay = playlist
            },
            onCreateNewPlaylist = {
                libraryState.showPlaylistSelectionSheet = false
                libraryState.showCreatePlaylistForSelectionDialog = true
            }
        )
    }

    selectedPlaylistForOverlay?.let { playlist ->
        PlaylistSelectedOverlayDialog(
            playlist = playlist,
            songs = targetSongs,
            onDismiss = {
                val isCreateNew = (playlist.id == -1L)
                if (isCreateNew) {
                    onCreatePlaylistWithSongs(playlist.name, targetSongs)
                } else {
                    onAddSongsToPlaylist(playlist.id, targetSongs)
                }
                selectedPlaylistForOverlay = null
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            }
        )
    }
}
