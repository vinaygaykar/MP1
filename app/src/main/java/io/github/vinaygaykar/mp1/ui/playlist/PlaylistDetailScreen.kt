package io.github.vinaygaykar.mp1.ui.playlist

import android.content.res.Configuration
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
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
import io.github.vinaygaykar.mp1.ui.components.MultiSelectState
import io.github.vinaygaykar.mp1.ui.components.PlaylistBubbleCover
import io.github.vinaygaykar.mp1.ui.components.PlaylistCoverCache
import io.github.vinaygaykar.mp1.ui.components.PlaylistCoverLayout
import io.github.vinaygaykar.mp1.ui.components.RollingNumberText
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlay
import io.github.vinaygaykar.mp1.ui.components.SongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.SongListItemTrailingContent
import io.github.vinaygaykar.mp1.ui.components.SongsMultiSelectOverlay
import io.github.vinaygaykar.mp1.ui.components.computePlaylistCoverLayout
import io.github.vinaygaykar.mp1.ui.components.rememberMultiSelectState
import io.github.vinaygaykar.mp1.ui.components.rememberSongHeroOverlayState
import io.github.vinaygaykar.mp1.ui.components.toCoverAlbums
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.library.tabs.PlaylistSelectionOverlay
import io.github.vinaygaykar.mp1.ui.library.tabs.rememberPlaylistSelectionState
import io.github.vinaygaykar.mp1.ui.nowplaying.CollapsibleBottomBar
import io.github.vinaygaykar.mp1.ui.nowplaying.CollapsibleRightPaneBar
import io.github.vinaygaykar.mp1.ui.theme.DynamicThemeHelper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.ReorderableLazyListState
import sh.calvin.reorderable.rememberReorderableLazyListState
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
        onReorderSongs = { reorderedSongs ->
            viewModel.reorderSongs(reorderedSongs)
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
    onReorderSongs: (List<Song>) -> Unit = {},
    onHideNowPlayingView: () -> Unit = {},
    onShowNowPlayingView: () -> Unit = {},
    onMiniPlayerCollapseChange: (Boolean) -> Unit = {},
    initialSelectedSongIds: Set<String> = emptySet(),
    initialShowMultiSelectionSheet: Boolean = false,
    initialIsEditMode: Boolean = false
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

    var isEditMode by remember(initialIsEditMode) { mutableStateOf(initialIsEditMode) }
    var displaySongs by remember { mutableStateOf(songs) }

    LaunchedEffect(songs) {
        displaySongs = songs
    }

    val selectedSongs = remember(multiSelectState.selectedSongIds, displaySongs) {
        displaySongs.filter { multiSelectState.selectedSongIds.contains(it.id) }
    }

    val handleRemoveFromPlaylist = {
        val remaining = displaySongs.filterNot { multiSelectState.selectedSongIds.contains(it.id) }
        displaySongs = remaining
        onReorderSongs(remaining)
        multiSelectState.clear()
    }

    val handleRemoveOthersFromPlaylist = {
        val remaining = displaySongs.filter { multiSelectState.selectedSongIds.contains(it.id) }
        displaySongs = remaining
        onReorderSongs(remaining)
        multiSelectState.clear()
    }

    val handlePlayNextSelected = {
        onPlayNext(selectedSongs)
        multiSelectState.clear()
    }

    val handleSelectAllToggle = {
        if (multiSelectState.selectedSongIds.size == displaySongs.size) {
            multiSelectState.clear()
        } else {
            displaySongs.forEach { song ->
                if (!multiSelectState.selectedSongIds.contains(song.id)) {
                    multiSelectState.toggle(song)
                }
            }
        }
    }



    var isEditingTitle by remember { mutableStateOf(false) }
    var editedTitle by remember(displayPlaylistTitle) { mutableStateOf(displayPlaylistTitle) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    // --- Bubble cover -------------------------------------------------------
    // While songs are still loading, start from the layout the list already showed so the
    // shared bitmap matches on the very first frame.
    val coverLayout = remember(playlistId, displaySongs, isWideWindow) {
        if (displaySongs.isEmpty() && !isWideWindow) {
            PlaylistCoverCache.getLayout(playlistId)
                ?: computePlaylistCoverLayout(playlistId, emptyList(), isLandscape = false)
        } else {
            computePlaylistCoverLayout(
                playlistId,
                displaySongs.toCoverAlbums(),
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
            onShowNowPlayingView()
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
    BackHandler(enabled = !isClosing) {
        if (isEditingTitle) {
            isEditingTitle = false
        } else if (isEditMode) {
            isEditMode = false
        } else {
            requestBack()
        }
    }

    val handleStartEditTitle: () -> Unit = {
        editedTitle = displayPlaylistTitle
        isEditingTitle = true
    }

    LaunchedEffect(heroOverlayState.isOpen, multiSelectState.isActionPopupOpen, isEditMode) {
        if (heroOverlayState.isOpen || multiSelectState.isActionPopupOpen || isEditMode) {
            onHideNowPlayingView()
        } else {
            onShowNowPlayingView()
        }
    }

    MaterialTheme(colorScheme = themeColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (isEditMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background
        ) {
            val isPlayerActive = playbackState.trackTitle.isNotEmpty()
            val lazyListState = rememberLazyListState()

            val handleSaveTitle = {
                if (editedTitle.isNotBlank() && editedTitle.trim() != displayPlaylistTitle) {
                    onRenamePlaylist(editedTitle.trim())
                }
                isEditingTitle = false
            }

            val handleCancelTitle = {
                editedTitle = displayPlaylistTitle
                isEditingTitle = false
            }
            val reorderableState = rememberReorderableLazyListState(
                lazyListState = lazyListState,
                onMove = { from, to ->
                    val fromIdx = displaySongs.indexOfFirst { it.id == from.key }
                    val toIdx = displaySongs.indexOfFirst { it.id == to.key }
                    if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
                        val mutable = displaySongs.toMutableList()
                        val item = mutable.removeAt(fromIdx)
                        mutable.add(toIdx, item)
                        displaySongs = mutable
                    }
                }
            )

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

            val navBarsPadding =
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val bottomPadding =
                if (isPlayerActive) 72.dp + navBarsPadding else navBarsPadding + 16.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection)
            ) {
                if (isWideWindow) {
                    Row(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (isEditMode) {
                                        Modifier
                                            .clip(RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp))
                                            .background(MaterialTheme.colorScheme.background)
                                    } else Modifier
                                )
                        ) {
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
                                    verticalArrangement = Arrangement.spacedBy(0.dp)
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
                                            if (isEditingTitle) {
                                                InlineTitleEditField(
                                                    value = editedTitle,
                                                    onValueChange = { editedTitle = it },
                                                    onSave = handleSaveTitle,
                                                    onCancel = handleCancelTitle,
                                                    textAlign = TextAlign.Start,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                                )
                                            } else {
                                                Column(
                                                    horizontalAlignment = Alignment.Start,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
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
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    if (isEditMode) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        FilledTonalButton(
                                                            onClick = handleStartEditTitle,
                                                            shape = RoundedCornerShape(20.dp),
                                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                            modifier = Modifier.height(36.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = "Edit",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (displaySongs.isNotEmpty()) {
                                            PlaylistTrackSummary(songs = displaySongs)
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                    }

                                    if (displaySongs.isEmpty()) {
                                        item {
                                            EmptyState(
                                                message = "Quite empty\nadd some songs from library",
                                                modifier = Modifier
                                                    .fillParentMaxHeight(0.7f)
                                                    .padding(horizontal = 16.dp)
                                            )
                                        }
                                    } else {
                                        playlistSongItems(
                                            songs = displaySongs,
                                            reorderableState = reorderableState,
                                            multiSelectState = multiSelectState,
                                            heroOverlayState = heroOverlayState,
                                            isEditMode = isEditMode,
                                            onSongClick = onSongClick,
                                            onReorderSongs = onReorderSongs,
                                        )
                                    }
                                }
                            }
                        }

                        // Edit Mode Collapsible Sheet Bar
                        PlaylistEditModeBar(
                            isEditMode = isEditMode,
                            isWideWindow = isWideWindow,
                            isMultiSelecting = multiSelectState.isSelectionMode,
                            selectedSongsCount = selectedSongs.size,
                            onDismissEditMode = { isEditMode = false },
                            onShowDeleteDialog = { showDeleteDialog = true },
                            onSelectAllToggle = handleSelectAllToggle,
                            onRemoveFromPlaylist = handleRemoveFromPlaylist,
                            onRemoveOthersFromPlaylist = handleRemoveOthersFromPlaylist,
                            onPlayNextSelected = handlePlayNextSelected,
                            modifier = Modifier.zIndex(4f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .then(
                                    if (isEditMode) {
                                        Modifier
                                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                                            .background(MaterialTheme.colorScheme.background)
                                    } else Modifier
                                )
                        ) {
                            when {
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
                                        verticalArrangement = Arrangement.spacedBy(0.dp)
                                    ) {
                                        // Pane 1: Background Bubble Cover, Semi-transparent Overlay, Center Aligned Title
                                        item {
                                            PlaylistCompactHeaderPane(
                                                playlistId = playlistId,
                                                displayPlaylistTitle = displayPlaylistTitle,
                                                coverLayout = coverLayout,
                                                hasSongs = displaySongs.isNotEmpty(),
                                                waveValue = wave.value,
                                                isTextVisible = isTextVisible,
                                                isEditMode = isEditMode,
                                                isEditingTitle = isEditingTitle,
                                                editedTitle = editedTitle,
                                                onEditedTitleChange = { editedTitle = it },
                                                onStartEditTitle = handleStartEditTitle,
                                                onSaveTitle = handleSaveTitle,
                                                onCancelTitle = handleCancelTitle,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Pane 2: Count, Time and Songs List
                                        if (showContent) {
                                            if (displaySongs.isNotEmpty()) {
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
                                                            )
                                                    ) {
                                                        Spacer(modifier = Modifier.height(12.dp))
                                                        PlaylistTrackSummary(songs = displaySongs)
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                    }
                                                }
                                            }

                                            if (displaySongs.isEmpty()) {
                                                item {
                                                    EmptyState(
                                                        message = "Quite empty\nadd some songs from library",
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 16.dp, vertical = 32.dp)
                                                    )
                                                }
                                            } else {
                                                playlistSongItems(
                                                    songs = displaySongs,
                                                    reorderableState = reorderableState,
                                                    multiSelectState = multiSelectState,
                                                    heroOverlayState = heroOverlayState,
                                                    isEditMode = isEditMode,
                                                    onSongClick = onSongClick,
                                                    onReorderSongs = onReorderSongs,
                                                )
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
                                        verticalArrangement = Arrangement.spacedBy(0.dp)
                                    ) {
                                        // Pane 1: Cover and Title
                                        item {
                                            PlaylistHeaderPane(
                                                playlistId = playlistId,
                                                displayPlaylistTitle = displayPlaylistTitle,
                                                coverLayout = coverLayout,
                                                hasSongs = displaySongs.isNotEmpty(),
                                                waveValue = wave.value,
                                                isTextVisible = isTextVisible,
                                                isEditMode = isEditMode,
                                                isEditingTitle = isEditingTitle,
                                                editedTitle = editedTitle,
                                                onEditedTitleChange = { editedTitle = it },
                                                onStartEditTitle = handleStartEditTitle,
                                                onSaveTitle = handleSaveTitle,
                                                onCancelTitle = handleCancelTitle,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Pane 2: Count, Time and Songs List
                                        if (showContent) {
                                            if (displaySongs.isNotEmpty()) {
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
                                                            )
                                                    ) {
                                                        Spacer(modifier = Modifier.height(24.dp))
                                                        PlaylistTrackSummary(songs = displaySongs)
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                    }
                                                }
                                            }

                                            if (displaySongs.isEmpty()) {
                                                item {
                                                    EmptyState(
                                                        message = "Quite empty\nadd some songs from library",
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 16.dp, vertical = 32.dp)
                                                    )
                                                }
                                            } else {
                                                playlistSongItems(
                                                    songs = displaySongs,
                                                    reorderableState = reorderableState,
                                                    multiSelectState = multiSelectState,
                                                    heroOverlayState = heroOverlayState,
                                                    isEditMode = isEditMode,
                                                    onSongClick = onSongClick,
                                                    onReorderSongs = onReorderSongs,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Edit Mode Collapsible Sheet Bar
                        PlaylistEditModeBar(
                            isEditMode = isEditMode,
                            isWideWindow = isWideWindow,
                            isMultiSelecting = multiSelectState.isSelectionMode,
                            selectedSongsCount = selectedSongs.size,
                            onDismissEditMode = { isEditMode = false },
                            onShowDeleteDialog = { showDeleteDialog = true },
                            onSelectAllToggle = handleSelectAllToggle,
                            onRemoveFromPlaylist = handleRemoveFromPlaylist,
                            onRemoveOthersFromPlaylist = handleRemoveOthersFromPlaylist,
                            onPlayNextSelected = handlePlayNextSelected,
                            modifier = Modifier.zIndex(4f)
                        )
                    }
                }

                // Floating Buttons (Top Bar area)
                PlaylistTopButtons(
                    isEditMode = isEditMode,
                    isActionPopupOpen = multiSelectState.isActionPopupOpen,
                    onRequestBack = requestBack,
                    onDismissEditMode = {
                        isEditMode = false
                        isEditingTitle = false
                    },
                    onDeleteClick = { showDeleteDialog = true },
                    onStartEdit = { isEditMode = true }
                )

                PlaylistDialogs(
                    showDeleteDialog = showDeleteDialog,
                    playlistTitle = displayPlaylistTitle,
                    onDismissDelete = { showDeleteDialog = false },
                    onConfirmDelete = { onDeletePlaylist() }
                )

                if (!isEditMode) {
                    SongsMultiSelectOverlay(
                        state = multiSelectState,
                        allSongs = displaySongs,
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
                }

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
private fun SelectedCountLabel(
    count: Int,
    showSubtext: Boolean = false,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = horizontalAlignment,
        modifier = modifier
    ) {
        RollingNumberText(
            count = count,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        if (showSubtext) {
            Text(
                text = if (count == 1) "Song Selected" else "Songs Selected",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SelectAllButton(
    onSelectAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onSelectAll,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = Icons.Default.SelectAll,
            contentDescription = "Select All",
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun MultiSelectActionButtons(
    onRemoveFromPlaylist: () -> Unit,
    onRemoveOthersFromPlaylist: () -> Unit,
    onPlayNext: () -> Unit,
    isRowLayout: Boolean,
    modifier: Modifier = Modifier
) {
    if (isRowLayout) {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onRemoveFromPlaylist,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                FilledTonalButton(
                    onClick = onRemoveOthersFromPlaylist,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ClearAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Remove others",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onPlayNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Play next",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier.wrapContentWidth()
        ) {
            FilledTonalButton(
                onClick = onRemoveFromPlaylist,
                modifier = Modifier
                    .wrapContentWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Remove",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }

            FilledTonalButton(
                onClick = onRemoveOthersFromPlaylist,
                modifier = Modifier
                    .wrapContentWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.ClearAll,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Remove others",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = onPlayNext,
                modifier = Modifier
                    .wrapContentWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Play next",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}



@Composable
private fun DeletePlaylistIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete playlist",
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun DeletePlaylistButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .wrapContentWidth()
            .height(48.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Delete playlist",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PlaylistTopButtons(
    isEditMode: Boolean,
    isActionPopupOpen: Boolean,
    onRequestBack: () -> Unit,
    onDismissEditMode: () -> Unit,
    onDeleteClick: () -> Unit,
    onStartEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isActionPopupOpen) return

    Box(modifier = modifier.fillMaxSize()) {
        // Floating Back / Cross Button (Top Left)
        AnimatedContent(
            targetState = isEditMode,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically(animationSpec = tween(300)) { -it } + fadeIn(animationSpec = tween(300)))
                        .togetherWith(scaleOut(targetScale = 0.6f, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)))
                } else {
                    (scaleIn(initialScale = 0.6f, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)))
                        .togetherWith(slideOutVertically(animationSpec = tween(300)) { -it } + fadeOut(animationSpec = tween(300)))
                }
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(start = 16.dp, top = 8.dp)
                .zIndex(3f),
            label = "TopStartButtonAnimation"
        ) { inEditMode ->
            if (inEditMode) {
                FilledTonalIconButton(
                    onClick = onDismissEditMode
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close edit"
                    )
                }
            } else {
                FilledTonalIconButton(
                    onClick = onRequestBack
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        }

        // Floating Edit / Delete Button (Top Right)
        AnimatedContent(
            targetState = isEditMode,
            transitionSpec = {
                if (targetState) {
                    (slideInVertically(animationSpec = tween(300)) { -it } + fadeIn(animationSpec = tween(300)))
                        .togetherWith(scaleOut(targetScale = 0.6f, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)))
                } else {
                    (scaleIn(initialScale = 0.6f, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)))
                        .togetherWith(slideOutVertically(animationSpec = tween(300)) { -it } + fadeOut(animationSpec = tween(300)))
                }
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(end = 16.dp, top = 8.dp)
                .zIndex(3f),
            label = "TopEndButtonAnimation"
        ) { inEditMode ->
            if (inEditMode) {
                FilledTonalIconButton(
                    onClick = onDeleteClick,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete playlist"
                    )
                }
            } else {
                FilledTonalIconButton(
                    onClick = onStartEdit
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistEditModeBar(
    isEditMode: Boolean,
    isWideWindow: Boolean,
    isMultiSelecting: Boolean,
    selectedSongsCount: Int,
    onDismissEditMode: () -> Unit,
    onShowDeleteDialog: () -> Unit,
    onSelectAllToggle: () -> Unit,
    onRemoveFromPlaylist: () -> Unit,
    onRemoveOthersFromPlaylist: () -> Unit,
    onPlayNextSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isEditMode,
        enter = if (isWideWindow) slideInHorizontally { it } + fadeIn() else slideInVertically { it } + fadeIn(),
        exit = if (isWideWindow) slideOutHorizontally { it } + fadeOut() else slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        var isExpanded by remember { mutableStateOf(false) }

        if (isWideWindow) {
            CollapsibleRightPaneBar(
                isExpanded = isExpanded,
                onKebabClick = { isExpanded = !isExpanded },
                onDismiss = onDismissEditMode,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                collapsedContent = {
                    if (isMultiSelecting) {
                        SelectAllButton(onSelectAll = onSelectAllToggle)
                    } else {
                        DeletePlaylistIconButton(onClick = onShowDeleteDialog)
                    }
                },
                expandedContent = {
                    if (isMultiSelecting) {
                        MultiSelectActionButtons(
                            onRemoveFromPlaylist = onRemoveFromPlaylist,
                            onRemoveOthersFromPlaylist = onRemoveOthersFromPlaylist,
                            onPlayNext = onPlayNextSelected,
                            isRowLayout = false
                        )
                    } else {
                        DeletePlaylistButton(onClick = onShowDeleteDialog)
                    }
                }
            )
        } else {
            CollapsibleBottomBar(
                isExpanded = isExpanded,
                onKebabClick = { isExpanded = !isExpanded },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                collapsedContent = {
                    if (isMultiSelecting) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 56.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SelectedCountLabel(count = selectedSongsCount)
                            SelectAllButton(onSelectAll = onSelectAllToggle)
                        }
                    } else {
                        DeletePlaylistIconButton(onClick = onShowDeleteDialog)
                    }
                },
                expandedContent = {
                    if (isMultiSelecting) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 56.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SelectedCountLabel(count = selectedSongsCount, showSubtext = true)
                            SelectAllButton(onSelectAll = onSelectAllToggle)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        MultiSelectActionButtons(
                            onRemoveFromPlaylist = onRemoveFromPlaylist,
                            onRemoveOthersFromPlaylist = onRemoveOthersFromPlaylist,
                            onPlayNext = onPlayNextSelected,
                            isRowLayout = true
                        )
                    } else {
                        DeletePlaylistButton(onClick = onShowDeleteDialog)
                    }
                }
            )
        }
    }
}

@Composable
private fun PlaylistDialogs(
    showDeleteDialog: Boolean,
    playlistTitle: String,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    if (showDeleteDialog) {
        DeletePlaylistConfirmDialog(
            playlistName = playlistTitle,
            onDismiss = onDismissDelete,
            onConfirmDelete = onConfirmDelete
        )
    }
}

private fun LazyListScope.playlistSongItems(
    songs: List<Song>,
    reorderableState: ReorderableLazyListState,
    multiSelectState: MultiSelectState,
    heroOverlayState: SongHeroOverlayState,
    isEditMode: Boolean,
    onSongClick: (Song) -> Unit,
    onReorderSongs: (List<Song>) -> Unit,
) {
    items(songs, key = { it.id }) { song ->
        ReorderableItem(state = reorderableState, key = song.id) { isDragging ->
            val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp, label = "drag_elevation")
            val view = LocalView.current
            val isSelected = multiSelectState.selectedSongIds.contains(song.id)
            val currentSongs by rememberUpdatedState(songs)
            val currentOnReorderSongs by rememberUpdatedState(onReorderSongs)

            SongListItem(
                song = song,
                onClick = {
                    if (multiSelectState.isSelectionMode) {
                        multiSelectState.toggle(song)
                    } else if (!isEditMode) {
                        onSongClick(song)
                    }
                },
                isSelected = isSelected,
                isSelectionMode = multiSelectState.isSelectionMode,
                showTrackNumber = false,
                trailingContent = if (isEditMode) SongListItemTrailingContent.DRAG_HANDLE else SongListItemTrailingContent.KEBAB_MENU,
                dragModifier = Modifier.draggableHandle(
                    onDragStarted = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    },
                    onDragStopped = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        currentOnReorderSongs(currentSongs)
                    }
                ),
                onLongClick = {
                    multiSelectState.toggle(song)
                },
                onMoreClick = { offset, size ->
                    if (!isEditMode) {
                        heroOverlayState.show(song, offset, size)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation)
                    .animateItem(
                        fadeInSpec = tween(durationMillis = 200),
                        fadeOutSpec = tween(durationMillis = 280),
                        placementSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            )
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
    isEditMode: Boolean = false,
    isEditingTitle: Boolean = false,
    editedTitle: String = "",
    onEditedTitleChange: (String) -> Unit = {},
    onStartEditTitle: () -> Unit = {},
    onSaveTitle: () -> Unit = {},
    onCancelTitle: () -> Unit = {},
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
            if (isEditingTitle) {
                InlineTitleEditField(
                    value = editedTitle,
                    onValueChange = onEditedTitleChange,
                    onSave = onSaveTitle,
                    onCancel = onCancelTitle,
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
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
                    if (isEditMode) {
                        Spacer(modifier = Modifier.height(4.dp))
                        FilledTonalButton(
                            onClick = onStartEditTitle,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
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
    isEditMode: Boolean = false,
    isEditingTitle: Boolean = false,
    editedTitle: String = "",
    onEditedTitleChange: (String) -> Unit = {},
    onStartEditTitle: () -> Unit = {},
    onSaveTitle: () -> Unit = {},
    onCancelTitle: () -> Unit = {},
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
            if (isEditingTitle) {
                InlineTitleEditField(
                    value = editedTitle,
                    onValueChange = onEditedTitleChange,
                    onSave = onSaveTitle,
                    onCancel = onCancelTitle,
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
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
                    if (isEditMode) {
                        Spacer(modifier = Modifier.height(4.dp))
                        FilledTonalButton(
                            onClick = onStartEditTitle,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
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
private fun InlineTitleEditField(
    value: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center
) {
    val focusRequester = remember { FocusRequester() }
    var textFieldValue by remember(value) {
        mutableStateOf(
            TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        )
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                textFieldValue = newValue
                onValueChange(newValue.text)
            },
            singleLine = false,
            maxLines = 3,
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = textAlign
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .focusRequester(focusRequester)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onCancel,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = onSave,
                enabled = textFieldValue.text.isNotBlank(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Save")
            }
        }
    }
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
// MULTIPREVIEW ANNOTATION
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
private annotation class PlaylistDetailPreviews

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Playlist Detail Screen - Content
// -----------------------------------------------------------------------------

@PlaylistDetailPreviews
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

@PlaylistDetailPreviews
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

@PlaylistDetailPreviews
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

@PlaylistDetailPreviews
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

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 5: Playlist Detail Screen - Edit Mode
// -----------------------------------------------------------------------------

@PlaylistDetailPreviews
@Composable
private fun PlaylistDetailScreenEditModePreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistDetailContent(
                playlistName = "Edit Mode",
                songs = samplePreviewSongs,
                playbackState = samplePreviewPlaybackState,
                onBack = {},
                onSongClick = {},
                onAddToQueue = {},
                initialIsEditMode = true
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 6: Playlist Detail Screen - Inline Title Edit Field
// -----------------------------------------------------------------------------

@Preview(name = "Inline Title Edit Field", showBackground = true)
@Composable
private fun PlaylistDetailScreenInlineTitleEditPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            InlineTitleEditField(
                value = "Favorites",
                onValueChange = {},
                onSave = {},
                onCancel = {}
            )
        }
    }
}


