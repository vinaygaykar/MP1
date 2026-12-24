package io.github.vinaygaykar.mp1.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.domain.models.Artist
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongOverlayData
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.CreatePlaylistDialog
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistPickerDialog
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectedOverlayDialog
import io.github.vinaygaykar.mp1.ui.theme.rememberArtistShape
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    bottomPadding: Dp = 0.dp,
    onBack: () -> Unit = {},
    onAlbumClick: (String) -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.searchQuery.collectAsState()
    val selectedFilters by viewModel.selectedFilters.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val playlists by viewModel.playlists.collectAsState()

    val focusRequester = remember { FocusRequester() }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val hazeState = remember { HazeState() }
    var isSearchBoxVisible by remember { mutableStateOf(true) }

    var selectedSongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showMultiSelectionSheet by remember { mutableStateOf(false) }
    var activeOverlayData by remember { mutableStateOf<SongOverlayData?>(null) }
    var showPlaylistSelectionSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistForSelectionDialog by remember { mutableStateOf(false) }
    var pendingSongsForPlaylist by remember { mutableStateOf<List<Song>>(emptyList()) }

    val isSelectionMode = selectedSongIds.isNotEmpty()
    val isActionPopupOpen = isSelectionMode && showMultiSelectionSheet
    val shouldHideNowPlaying = activeOverlayData != null || isActionPopupOpen

    LaunchedEffect(shouldHideNowPlaying) {
        if (shouldHideNowPlaying) {
            onHideNowPlayingView()
        } else {
            onShowNowPlayingView()
        }
    }

    val selectedSongsInSelectionOrder = remember(selectedSongIds, results.songs) {
        val songMap = results.songs.associateBy { it.id }
        selectedSongIds.mapNotNull { songMap[it] }
    }

    fun toggleSongSelection(song: Song) {
        selectedSongIds = if (selectedSongIds.contains(song.id)) {
            selectedSongIds - song.id
        } else {
            selectedSongIds + song.id
        }
        if (selectedSongIds.isEmpty()) {
            showMultiSelectionSheet = false
        }
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < -10f) {
                    isSearchBoxVisible = false
                } else if (delta > 10f) {
                    isSearchBoxVisible = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0 }
            .collect { isAtTop ->
                if (isAtTop) {
                    isSearchBoxVisible = true
                }
            }
    }

    LaunchedEffect(query, selectedFilters) {
        isSearchBoxVisible = true
        selectedSongIds = emptySet()
        showMultiSelectionSheet = false
    }

    LaunchedEffect(isSelectionMode) {
        if (!isSelectionMode) {
            showMultiSelectionSheet = false
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    BackHandler(enabled = isSelectionMode && !showMultiSelectionSheet) {
        selectedSongIds = emptySet()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .nestedScroll(nestedScrollConnection)
                ) {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = if (!isSearchBoxVisible && query.isNotBlank()) query else "Search",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                AnimatedVisibility(
                                    visible = !isSearchBoxVisible,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Text(
                                        text = "Search",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )

                    AnimatedVisibility(
                        visible = isSearchBoxVisible,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        TextField(
                            value = query,
                            onValueChange = { viewModel.onQueryChange(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .focusRequester(focusRequester),
                            placeholder = { Text("Search for") },
                            singleLine = true,
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(28.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SearchFilterType.entries.forEach { filter ->
                            val isSelected = selectedFilters.contains(filter)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.toggleFilter(filter) },
                                label = { Text(filter.label) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else null,
                                shape = CircleShape
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (query.trim().isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = bottomPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Search for songs, albums, and artists",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (results.isEmpty) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = bottomPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No results found for \"$query\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = bottomPadding)
                        ) {
                            if (results.songs.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Songs (${results.songs.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                items(results.songs, key = { "song_${it.id}" }) { song ->
                                    val isSelected = selectedSongIds.contains(song.id)
                                    SongListItem(
                                        song = song,
                                        onClick = {
                                            if (isSelectionMode) {
                                                toggleSongSelection(song)
                                            } else {
                                                viewModel.playSong(song, results.songs)
                                            }
                                        },
                                        isSelected = isSelected,
                                        isSelectionMode = isSelectionMode,
                                        onLongClick = {
                                            toggleSongSelection(song)
                                        },
                                        onMoreClick = { offset, size ->
                                            coroutineScope.launch {
                                                val hasLyrics = viewModel.checkHasOfflineLyrics(song)
                                                activeOverlayData = SongOverlayData(song, offset, size, hasOfflineLyrics = hasLyrics)
                                            }
                                        }
                                    )
                                }
                            }

                            if (results.albums.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Albums (${results.albums.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                items(results.albums, key = { "album_${it.id}" }) { album ->
                                    AlbumListItem(
                                        album = album,
                                        onClick = {
                                            onAlbumClick(album.id)
                                        }
                                    )
                                }
                            }

                            if (results.artists.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Artists (${results.artists.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                items(results.artists, key = { "artist_${it.id}" }) { artist ->
                                    ArtistListItem(
                                        artist = artist,
                                        onClick = { onArtistClick(artist.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

        SongsMultiSelectOverlay(
            songs = selectedSongsInSelectionOrder,
            visible = isSelectionMode,
            isExpanded = showMultiSelectionSheet,
            onClick = {
                showMultiSelectionSheet = !showMultiSelectionSheet
            },
            onDismiss = {
                showMultiSelectionSheet = false
            },
            onPlayNext = { activeSongs ->
                if (activeSongs.isNotEmpty()) {
                    viewModel.playNext(activeSongs)
                    selectedSongIds = emptySet()
                }
            },
            onAddToPlaylist = { activeSongs ->
                pendingSongsForPlaylist = activeSongs
                showMultiSelectionSheet = false
                showPlaylistSelectionSheet = true
                selectedSongIds = emptySet()
            },
            onAddToQueue = { activeSongs ->
                if (activeSongs.isNotEmpty()) {
                    viewModel.addToQueue(activeSongs)
                    selectedSongIds = emptySet()
                }
            },
            hazeState = hazeState,
            bottomPadding = bottomPadding,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .zIndex(5f)
        )

        SongHeroOverlay(
            overlayData = activeOverlayData,
            hazeState = hazeState,
            onDismiss = { activeOverlayData = null },
            onPlayNext = { song -> viewModel.playNext(listOf(song)) },
            onAddToQueue = { song -> viewModel.addToQueue(listOf(song)) },
            onAddToPlaylist = { song ->
                pendingSongsForPlaylist = listOf(song)
                showPlaylistSelectionSheet = true
            },
            onAlbumClick = { albumId -> onAlbumClick(albumId) }
        )

        val songsToAddToPlaylist = remember(pendingSongsForPlaylist, selectedSongsInSelectionOrder) {
            if (pendingSongsForPlaylist.isNotEmpty()) pendingSongsForPlaylist else selectedSongsInSelectionOrder
        }
        var selectedPlaylistForOverlay by remember { mutableStateOf<Playlist?>(null) }

        if (showPlaylistSelectionSheet) {
            PlaylistPickerDialog(
                playlists = playlists,
                onDismiss = {
                    showPlaylistSelectionSheet = false
                    pendingSongsForPlaylist = emptyList()
                    selectedSongIds = emptySet()
                },
                onSelectPlaylist = { playlist ->
                    showPlaylistSelectionSheet = false
                    selectedPlaylistForOverlay = playlist
                },
                onCreateNewPlaylist = {
                    showPlaylistSelectionSheet = false
                    showCreatePlaylistForSelectionDialog = true
                }
            )
        }

        if (showCreatePlaylistForSelectionDialog) {
            CreatePlaylistDialog(
                onDismiss = {
                    showCreatePlaylistForSelectionDialog = false
                    pendingSongsForPlaylist = emptyList()
                    selectedSongIds = emptySet()
                },
                onCreate = { name ->
                    showCreatePlaylistForSelectionDialog = false
                    selectedPlaylistForOverlay = Playlist(id = -1, name = name)
                }
            )
        }

        selectedPlaylistForOverlay?.let { playlist ->
            PlaylistSelectedOverlayDialog(
                playlist = playlist,
                songs = songsToAddToPlaylist,
                onDismiss = {
                    val isCreateNew = (playlist.id == -1L)
                    if (isCreateNew) {
                        viewModel.createPlaylistAndAddSongs(playlist.name, songsToAddToPlaylist)
                    } else {
                        viewModel.addSongsToPlaylist(playlist.id, songsToAddToPlaylist)
                    }
                    selectedPlaylistForOverlay = null
                    pendingSongsForPlaylist = emptyList()
                    selectedSongIds = emptySet()
                }
            )
        }
    }
}

@Composable
fun AlbumListItem(
    album: Album,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(album.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            val trackText = if (album.trackCount > 0) "${album.trackCount} ${if (album.trackCount == 1) "track" else "tracks"}" else ""
            val subtitle = listOfNotNull(album.artist.ifBlank { null }, trackText.ifBlank { null })
                .joinToString(" • ")
            Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        leadingContent = {
            if (album.artworkUri != null) {
                AsyncImage(
                    model = album.artworkUri,
                    contentDescription = album.name,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RectangleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Album,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    )
}

@Composable
fun ArtistListItem(
    artist: Artist,
    onClick: () -> Unit
) {
    val artistShape = rememberArtistShape(artist.id, artist.name)

    ListItem(
        headlineContent = { Text(artist.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            if (artist.trackCount > 0) {
                Text("${artist.trackCount} ${if (artist.trackCount == 1) "track" else "tracks"}", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        leadingContent = {
            if (!artist.imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = artist.imageUrl,
                    contentDescription = artist.name,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(artistShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(artistShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    )
}

