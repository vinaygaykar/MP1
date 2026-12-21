package io.github.vinaygaykar.mp1.ui.library.v2

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.library.tabs.CreatePlaylistDialog
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistPickerBottomSheet

/**
 * Encapsulates dialogs and bottom sheets triggered within the Library screen.
 */
@Composable
internal fun LibraryDialogsAndSheets(
    uiState: LibraryUiState,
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
                onCreatePlaylistWithSongs(name, targetSongs)
                libraryState.showCreatePlaylistForSelectionDialog = false
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            }
        )
    }

    if (libraryState.showPlaylistSelectionSheet) {
        PlaylistPickerBottomSheet(
            playlists = uiState.playlists,
            onDismiss = {
                libraryState.showPlaylistSelectionSheet = false
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            },
            onSelectPlaylist = { playlist ->
                onAddSongsToPlaylist(playlist.id, targetSongs)
                libraryState.showPlaylistSelectionSheet = false
                libraryState.pendingSongsForPlaylist = emptyList()
                libraryState.clearSongSelection()
            },
            onCreateNewPlaylist = {
                libraryState.showPlaylistSelectionSheet = false
                libraryState.showCreatePlaylistForSelectionDialog = true
            }
        )
    }
}
