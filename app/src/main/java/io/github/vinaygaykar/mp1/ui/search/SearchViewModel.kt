package io.github.vinaygaykar.mp1.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.domain.models.Artist
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.domain.repository.LyricsRepository
import io.github.vinaygaykar.mp1.domain.repository.MusicRepository
import io.github.vinaygaykar.mp1.domain.repository.PlaylistRepository
import io.github.vinaygaykar.mp1.playback.client.PlaybackClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SearchFilterType(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists")
}

data class SearchResults(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList()
) {
    val isEmpty: Boolean
        get() = songs.isEmpty() && albums.isEmpty() && artists.isEmpty()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
    private val lyricsRepository: LyricsRepository,
    private val playback: PlaybackClient,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val filterArg: String? = savedStateHandle.get<String>("filter")

    private val initialFilters: Set<SearchFilterType> = when (filterArg?.uppercase()) {
        "SONGS" -> setOf(SearchFilterType.SONGS)
        "ALBUMS" -> setOf(SearchFilterType.ALBUMS)
        "ARTISTS" -> setOf(SearchFilterType.ARTISTS)
        else -> SearchFilterType.entries.toSet()
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilters = MutableStateFlow<Set<SearchFilterType>>(initialFilters)
    val selectedFilters = _selectedFilters.asStateFlow()

    val playlists: StateFlow<List<Playlist>> = playlistRepository.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<SearchResults> = combine(
        _searchQuery.debounce(150),
        _selectedFilters
    ) { query, selectedFilters ->
        query to selectedFilters
    }.flatMapLatest { (query, selectedFilters) ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            flowOf(SearchResults())
        } else {
            combine(
                musicRepository.searchSongs(trimmed),
                musicRepository.searchAlbums(trimmed),
                musicRepository.searchArtists(trimmed)
            ) { songs, albums, artists ->
                val showSongs = selectedFilters.isEmpty() || selectedFilters.contains(SearchFilterType.SONGS)
                val showAlbums = selectedFilters.isEmpty() || selectedFilters.contains(SearchFilterType.ALBUMS)
                val showArtists = selectedFilters.isEmpty() || selectedFilters.contains(SearchFilterType.ARTISTS)

                SearchResults(
                    songs = if (showSongs) songs else emptyList(),
                    albums = if (showAlbums) albums else emptyList(),
                    artists = if (showArtists) artists else emptyList()
                )
            }
        }
    }
    .catch { emit(SearchResults()) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchResults())

    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilter(filter: SearchFilterType) {
        _selectedFilters.update { current ->
            if (current.contains(filter)) {
                current - filter
            } else {
                current + filter
            }
        }
    }

    fun onSongClick(song: Song) {
        viewModelScope.launch { playback.playSingle(song) }
    }

    fun playSong(song: Song, songs: List<Song>) {
        viewModelScope.launch { playback.play(songs, startAt = song) }
    }

    fun playNext(songs: List<Song>) {
        viewModelScope.launch { playback.playNext(songs) }
    }

    fun addToQueue(song: Song) {
        viewModelScope.launch { playback.addToQueue(song) }
    }

    fun addToQueue(songs: List<Song>) {
        viewModelScope.launch { playback.addToQueue(songs) }
    }

    fun addSongsToPlaylist(playlistId: Long, songs: List<Song>) {
        viewModelScope.launch {
            playlistRepository.addSongsToPlaylist(playlistId, songs)
        }
    }

    fun createPlaylistAndAddSongs(name: String, songs: List<Song>) {
        viewModelScope.launch {
            val playlistId = playlistRepository.createPlaylist(name)
            playlistRepository.addSongsToPlaylist(playlistId, songs)
        }
    }

    suspend fun checkHasOfflineLyrics(song: Song): Boolean {
        return lyricsRepository.isLocalOrEmbeddedLyrics(song)
    }
}

