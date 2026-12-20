package io.github.vinaygaykar.mp1.ui.playlist

import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.PlaylistBubbleCover
import io.github.vinaygaykar.mp1.ui.components.PlaylistCoverCache
import io.github.vinaygaykar.mp1.ui.components.PlaylistCoverLayout
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.components.computePlaylistCoverLayout
import io.github.vinaygaykar.mp1.ui.components.rememberMultiSelectState
import io.github.vinaygaykar.mp1.ui.components.rememberSongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.components.toCoverAlbums
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectionOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.rememberPlaylistSelectionState
import io.github.vinaygaykar.mp1.ui.theme.DynamicThemeHelper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
        playlistId = viewModel.playlistId,
        playlistName = displayPlaylistTitle,
        songs = songs,
        playlists = playlists,
        playbackState = playbackState,
        onBack = onBack,
        onSongClick = { song -> viewModel.playSong(song) },
        onPlayNext = { songList -> viewModel.playNext(songList) },
        onAddToQueue = { song -> viewModel.addToQueue(song) },
        onAddSongsToQueue = { songList -> viewModel.addToQueue(songList) },
        onAddSongsToPlaylist = { playlistId, songList ->
            viewModel.addSongsToPlaylist(
                playlistId,
                songList
            )
        },
        onCreatePlaylistAndAddSongs = { name, songList ->
            viewModel.createPlaylistAndAddSongs(
                name,
                songList
            )
        },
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
    playlistId: Long = 0L,
    playlistName: String,
    songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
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
    val multiSelectState =
        rememberMultiSelectState(initialSelectedSongIds, initialShowMultiSelectionSheet)
    val heroOverlayState = rememberSongHeroOverlayState()
    val playlistSelectionState = rememberPlaylistSelectionState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    // --- Bubble cover -------------------------------------------------------
    // While songs are still loading, start from the layout the list already showed so the
    // shared bitmap matches on the very first frame.
    val coverLayout = remember(playlistId, songs, isWideWindow) {
        if (songs.isEmpty() && !isWideWindow) {
            PlaylistCoverCache.getLayout(playlistId)
                ?: computePlaylistCoverLayout(playlistId, emptyList(), isLandscape = false)
        } else {
            computePlaylistCoverLayout(
                playlistId,
                songs.toCoverAlbums(),
                isLandscape = isWideWindow
            )
        }
    }

    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val isContentVisible by remember(animatedVisibilityScope) {
        derivedStateOf {
            animatedVisibilityScope == null || animatedVisibilityScope.transition.targetState == EnterExitState.Visible
        }
    }

    var isTransitionCompleted by remember(animatedVisibilityScope) {
        mutableStateOf(animatedVisibilityScope == null)
    }

    var hasPlayedEntryAnimation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(animatedVisibilityScope) {
        if (animatedVisibilityScope != null) {
            snapshotFlow {
                val transition = animatedVisibilityScope.transition
                transition.currentState == EnterExitState.Visible &&
                        transition.targetState == EnterExitState.Visible
            }.first { it }
        }
        isTransitionCompleted = true
    }

    DisposableEffect(Unit) {
        onDispose {
            hasPlayedEntryAnimation = true
        }
    }

    val isScopeTransitionCompleted by remember(animatedVisibilityScope) {
        derivedStateOf {
            if (animatedVisibilityScope == null) {
                true
            } else {
                val transition = animatedVisibilityScope.transition
                transition.currentState == transition.targetState && transition.targetState == EnterExitState.Visible
            }
        }
    }

    val showContent = hasPlayedEntryAnimation || isTransitionCompleted
    val isVisible = hasPlayedEntryAnimation || isTransitionCompleted
    val isTextVisible =
        hasPlayedEntryAnimation || (isTransitionCompleted && isScopeTransitionCompleted)

    // 0 = only the icon's bubbles, 1 = all extra bubbles revealed (ripple from the centre).
    val wave = remember { Animatable(0f) }
    var isClosing by remember { mutableStateOf(false) }
    val hasExtras = coverLayout.extras.isNotEmpty()

    LaunchedEffect(isTransitionCompleted, hasExtras) {
        if (isTransitionCompleted && hasExtras && !isClosing) {
            wave.animateTo(1f, tween(durationMillis = 750, easing = LinearOutSlowInEasing))
        }
    }

    // Extras scale out first, then the shared element flies back to the list.
    val coroutineScope = rememberCoroutineScope()
    val requestBack: () -> Unit = {
        if (!isClosing) {
            isClosing = true
            coroutineScope.launch {
                if (wave.value > 0f) wave.animateTo(0f, tween(durationMillis = 250))
                onBack()
            }
        }
    }
    BackHandler(enabled = !isClosing) { requestBack() }

    LaunchedEffect(heroOverlayState.isOpen, multiSelectState.isActionPopupOpen) {
        if (heroOverlayState.isOpen || multiSelectState.isActionPopupOpen) {
            onHideNowPlayingView()
        } else {
            onShowNowPlayingView()
        }
    }

    MaterialTheme(colorScheme = themeColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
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
                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset {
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
                val navBarsPadding =
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val bottomPadding =
                    if (isPlayerActive) 72.dp + navBarsPadding else navBarsPadding + 16.dp

                when {
                    isWideWindow -> {
                        // --- 2-Pane Side-by-Side Layout for Landscape ---
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .hazeSource(hazeState),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Pane 1: Bubble Cover only (40%) - No status, navigation or cutout padding
                            Box(
                                modifier = Modifier
                                    .weight(0.40f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                PlaylistBubbleCover(
                                    playlistId = playlistId,
                                    playlistName = displayPlaylistTitle,
                                    layout = coverLayout,
                                    iconSize = 150.dp,
                                    wave = { wave.value },
                                    isLandscape = true
                                )
                            }

                            // Pane 2: Title (Start Aligned), Count, Time and Songs List (60%)
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .weight(0.60f)
                                    .fillMaxHeight()
                                    .staggeredSlideIn(
                                        visible = isVisible,
                                        delayMs = 0,
                                        initialOffsetYPx = 90f,
                                        skipAnimation = hasPlayedEntryAnimation,
                                        onComplete = { hasPlayedEntryAnimation = true }
                                    ),
                                contentPadding = PaddingValues(
                                    start = 8.dp,
                                    end = 16.dp,
                                    top = statusBarTop + 52.dp,
                                    bottom = bottomPadding
                                ),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                item {
                                    AnimatedVisibility(
                                        visible = isTextVisible,
                                        enter = slideInVertically(
                                            initialOffsetY = { fullHeight -> -fullHeight },
                                            animationSpec = tween(
                                                durationMillis = 350,
                                                easing = EaseOutCubic
                                            )
                                        ) + fadeIn(animationSpec = tween(durationMillis = 350)),
                                        exit = fadeOut(animationSpec = tween(durationMillis = 150))
                                    ) {
                                        AutoResizedText(
                                            text = displayPlaylistTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            maxLines = 3,
                                            minFontSize = 20.sp,
                                            maxFontSize = 40.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Start,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 16.dp,
                                                    end = 16.dp,
                                                    top = 8.dp,
                                                    bottom = 4.dp
                                                )
                                        )
                                    }

                                    if (songs.isNotEmpty()) {
                                        PlaylistTrackSummary(songs = songs)
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }

                                if (songs.isEmpty()) {
                                    item {
                                        EmptyState(
                                            message = "Quite empty\nadd some songs from library",
                                            modifier = Modifier
                                                .fillParentMaxHeight(0.7f)
                                                .padding(horizontal = 16.dp)
                                        )
                                    }
                                } else {
                                    items(songs, key = { it.id }) { song ->
                                        val isSelected =
                                            multiSelectState.selectedSongIds.contains(song.id)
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
                        }
                    }

                    isCompactHeight -> {
                        // --- Stacked Layout for Compact ---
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
                            // Pane 1: Background Bubble Cover, Semi-transparent Overlay, Center Aligned Title
                            item {
                                PlaylistCompactHeaderPane(
                                    playlistId = playlistId,
                                    displayPlaylistTitle = displayPlaylistTitle,
                                    coverLayout = coverLayout,
                                    hasSongs = songs.isNotEmpty(),
                                    waveValue = wave.value,
                                    isTextVisible = isTextVisible,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Pane 2: Count, Time and Songs List
                            if (showContent) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .staggeredSlideIn(
                                                visible = isVisible,
                                                delayMs = 0,
                                                initialOffsetYPx = 90f,
                                                skipAnimation = hasPlayedEntryAnimation,
                                                onComplete = { hasPlayedEntryAnimation = true }
                                            ),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (songs.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            PlaylistTrackSummary(songs = songs)
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }

                                        if (songs.isEmpty()) {
                                            EmptyState(
                                                message = "Quite empty\nadd some songs from library",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 32.dp)
                                            )
                                        } else {
                                            songs.forEach { song ->
                                                val isSelected =
                                                    multiSelectState.selectedSongIds.contains(song.id)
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
                                }
                            }
                        }
                    }

                    else -> {
                        // --- Stacked Layout for Portrait ---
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
                            // Pane 1: Cover and Title
                            item {
                                PlaylistHeaderPane(
                                    playlistId = playlistId,
                                    displayPlaylistTitle = displayPlaylistTitle,
                                    coverLayout = coverLayout,
                                    hasSongs = songs.isNotEmpty(),
                                    waveValue = wave.value,
                                    isTextVisible = isTextVisible,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Pane 2: Count, Time and Songs List
                            if (showContent) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .staggeredSlideIn(
                                                visible = isVisible,
                                                delayMs = 0,
                                                initialOffsetYPx = 90f,
                                                skipAnimation = hasPlayedEntryAnimation,
                                                onComplete = { hasPlayedEntryAnimation = true }
                                            ),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (songs.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(24.dp))
                                            PlaylistTrackSummary(songs = songs)
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }

                                        if (songs.isEmpty()) {
                                            EmptyState(
                                                message = "Quite empty\nadd some songs from library",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 32.dp)
                                            )
                                        } else {
                                            songs.forEach { song ->
                                                val isSelected =
                                                    multiSelectState.selectedSongIds.contains(song.id)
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
                                }
                            }
                        }
                    }
                }

                // Floating Buttons (Top Bar area)
                if (!multiSelectState.isActionPopupOpen) {
                    // Floating Back Button (Top Left)
                    FilledTonalIconButton(
                        onClick = requestBack,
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
}

@Composable
private fun PlaylistTrackSummary(
    songs: List<Song>,
    modifier: Modifier = Modifier
) {
    if (songs.isEmpty()) return

    val trackCount = songs.size
    val totalDurationMs = remember(songs) { songs.sumOf { it.durationMs } }
    val totalMinutes = remember(totalDurationMs) { ceil(totalDurationMs / 60000.0).toInt() }

    val songsText = if (trackCount == 1) "1 song" else "$trackCount songs"
    val durationText = if (totalMinutes == 1) "1 min" else "$totalMinutes mins"
    val infoText = "$songsText • $durationText"

    Text(
        text = infoText,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 8.dp
            )
    )
}

@Composable
private fun PlaylistHeaderPane(
    playlistId: Long,
    displayPlaylistTitle: String,
    coverLayout: PlaylistCoverLayout,
    hasSongs: Boolean,
    waveValue: Float,
    isTextVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PlaylistBubbleCover(
            playlistId = playlistId,
            playlistName = displayPlaylistTitle,
            layout = coverLayout,
            iconSize = 150.dp,
            wave = { waveValue }
        )
        AnimatedVisibility(
            visible = isTextVisible,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> -fullHeight },
                animationSpec = tween(durationMillis = 350, easing = EaseOutCubic)
            ) + fadeIn(animationSpec = tween(durationMillis = 350)),
            exit = fadeOut(animationSpec = tween(durationMillis = 150))
        ) {
            AutoResizedText(
                text = displayPlaylistTitle,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 3,
                minFontSize = 20.sp,
                maxFontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun PlaylistCompactHeaderPane(
    playlistId: Long,
    displayPlaylistTitle: String,
    coverLayout: PlaylistCoverLayout,
    hasSongs: Boolean,
    waveValue: Float,
    isTextVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        PlaylistBubbleCover(
            playlistId = playlistId,
            playlistName = displayPlaylistTitle,
            layout = coverLayout,
            iconSize = 130.dp,
            wave = { waveValue },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
        )
        AnimatedVisibility(
            visible = isTextVisible,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> -fullHeight },
                animationSpec = tween(durationMillis = 350, easing = EaseOutCubic)
            ) + fadeIn(animationSpec = tween(durationMillis = 350)),
            exit = fadeOut(animationSpec = tween(durationMillis = 150))
        ) {
            AutoResizedText(
                text = displayPlaylistTitle,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 3,
                minFontSize = 20.sp,
                maxFontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun Modifier.staggeredSlideIn(
    visible: Boolean,
    delayMs: Int = 0,
    durationMs: Int = 350,
    initialOffsetXPx: Float = 0f,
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
        this.translationX = (1f - progress.value) * initialOffsetXPx
        this.translationY = (1f - progress.value) * initialOffsetYPx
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
        title = "Lorem Ipsum",
        artist = "Lorem Artist 1",
        album = "Lorem Album 1",
        durationMs = 243000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2011,
        artworkUri = null,
        fileName = "lorem_ipsum.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Artist 1"
    ),
    Song(
        id = "2",
        uri = Uri.EMPTY,
        title = "Dolor Sit Amet",
        artist = "Lorem Artist 2",
        album = "Lorem Album 2",
        durationMs = 230000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2016,
        artworkUri = null,
        fileName = "dolor_sit_amet.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Artist 2"
    ),
    Song(
        id = "3",
        uri = Uri.EMPTY,
        title = "Consectetur Adipiscing",
        artist = "Lorem Artist 3",
        album = "Lorem Album 3",
        durationMs = 248000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2013,
        artworkUri = null,
        fileName = "consectetur_adipiscing.mp3",
        lastModified = 0L,
        artistsDisplayString = "Lorem Artist 3"
    )
)

private val samplePreviewPlaybackState = PlaybackUiState(
    trackTitle = "Lorem Ipsum",
    artist = "Lorem Artist 1",
    album = "Lorem Album 1",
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
                onSongClick = {},
                onAddToQueue = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 3: Playlist Detail Screen - 1 Song
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "3. Playlist Detail Screen - 1 Song",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistDetailScreenOneSongPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistDetailContent(
                playlistName = "Single Track",
                songs = samplePreviewSongs.take(1),
                playbackState = samplePreviewPlaybackState,
                onBack = {},
                onSongClick = {},
                onAddToQueue = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 4: Playlist Detail Screen - 3 Songs
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "4. Playlist Detail Screen - 3 Songs",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistDetailScreenThreeSongsPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistDetailContent(
                playlistName = "3 Songs only",
                songs = samplePreviewSongs.take(3),
                playbackState = samplePreviewPlaybackState,
                onBack = {},
                onSongClick = {},
                onAddToQueue = {}
            )
        }
    }
}

