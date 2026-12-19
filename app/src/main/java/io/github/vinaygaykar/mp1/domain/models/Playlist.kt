package io.github.vinaygaykar.mp1.domain.models

import android.net.Uri

data class Playlist(
    val id: Long = 0,
    val name: String,
    val songCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    /** Distinct albums in this playlist, dominant first. Drives the bubble cover. */
    val coverAlbums: List<PlaylistCoverAlbum> = emptyList()
)

data class PlaylistCoverAlbum(
    val albumId: String,
    val artworkUri: Uri?,
    val songCount: Int,
    /** Highest position of a song of this album in the playlist (tie-break: most recently added). */
    val lastPosition: Int = 0
)
