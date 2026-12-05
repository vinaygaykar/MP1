package io.github.vinaygaykar.mp1.ui.nowplaying

import android.app.Activity
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.vinaygaykar.mp1.data.repo.LyricsParser
import io.github.vinaygaykar.mp1.data.repo.isInstrumental
import io.github.vinaygaykar.mp1.domain.models.Lyrics
import io.github.vinaygaykar.mp1.playback.LyricsControls
import io.github.vinaygaykar.mp1.playback.LyricsUiState
import io.github.vinaygaykar.mp1.playback.PlaybackProgressState
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import io.github.vinaygaykar.mp1.utils.collectArtistNames
import io.github.vinaygaykar.mp1.utils.joinArtistsForDisplay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun LyricsScreen(
    lyricsState: LyricsUiState,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    actions: LyricsControls,
    onSeek: (Long) -> Unit,
    initialShowSearchDialog: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    var isImmersiveMode by rememberSaveable { mutableStateOf(false) }

    val lyrics = remember(lyricsState) {
        if (lyricsState is LyricsUiState.Success) {
            LyricsParser.parse(lyricsState.lyrics, lyricsState.isSynced)
        } else null
    }

    var showSearchDialog by remember { mutableStateOf(initialShowSearchDialog) }

    if (showSearchDialog) {
        LyricsSearchDialog(
            initialQuery = "${playbackState.trackTitle} - ${playbackState.artist}",
            onSearch = { query ->
                actions.onLyricsSearch(query)
                showSearchDialog = false
            },
            onDismiss = { showSearchDialog = false }
        )
    }

    val context = LocalContext.current
    val activity = context as? Activity
    val windowSizeClass = activity?.let { calculateWindowSizeClass(it) }

    val widthClass = windowSizeClass?.widthSizeClass
    val heightClass = windowSizeClass?.heightSizeClass

    val isWideWindow = if (widthClass != null) {
        widthClass != WindowWidthSizeClass.Compact
    } else {
        val configuration = LocalConfiguration.current
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    val isCompactHeight = if (heightClass != null) {
        heightClass == WindowHeightSizeClass.Compact
    } else {
        val configuration = LocalConfiguration.current
        configuration.screenHeightDp < 500
    }

    when {
        isWideWindow -> {
            LyricsLandscapeContent(
                lyricsState = lyricsState,
                lyrics = lyrics,
                playbackState = playbackState,
                progressState = progressState,
                actions = actions,
                onSeek = onSeek,
                onSearchClick = { showSearchDialog = true },
                isImmersiveMode = isImmersiveMode,
                onImmersiveModeChange = { isImmersiveMode = it },
                onDismiss = onDismiss
            )
        }
        isCompactHeight -> {
            LyricsCompactContent(
                lyricsState = lyricsState,
                lyrics = lyrics,
                playbackState = playbackState,
                progressState = progressState,
                actions = actions,
                onSeek = onSeek,
                onSearchClick = { showSearchDialog = true },
                isImmersiveMode = isImmersiveMode,
                onImmersiveModeChange = { isImmersiveMode = it },
                onDismiss = onDismiss
            )
        }
        else -> {
            LyricsPortraitContent(
                lyricsState = lyricsState,
                lyrics = lyrics,
                playbackState = playbackState,
                progressState = progressState,
                actions = actions,
                onSeek = onSeek,
                onSearchClick = { showSearchDialog = true },
                isImmersiveMode = isImmersiveMode,
                onImmersiveModeChange = { isImmersiveMode = it },
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun LyricsHeader(
    playbackState: PlaybackUiState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    iconOnly: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = playbackState.artworkUri,
                contentDescription = null,
                modifier = Modifier
                    .size(if (iconOnly) 48.dp else 56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                val displayArtist = remember(playbackState.artist, playbackState.trackTitle) {
                    collectArtistNames(playbackState.artist, playbackState.trackTitle).joinArtistsForDisplay()
                }

                Text(
                    text = playbackState.trackTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.basicMarquee()
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = displayArtist,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            DismissIconButton(onDismiss = onDismiss)
        }
    }
}

@Composable
private fun LyricsPortraitContent(
    lyricsState: LyricsUiState,
    lyrics: Lyrics?,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    actions: LyricsControls,
    onSeek: (Long) -> Unit,
    onSearchClick: () -> Unit,
    isImmersiveMode: Boolean,
    onImmersiveModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isKebabExpanded by remember { mutableStateOf(false) }
    var isTitleVisible by remember { mutableStateOf(true) }
    var isBottomBarVisible by remember { mutableStateOf(true) }

    BackHandler(enabled = isImmersiveMode || isKebabExpanded) {
        if (isKebabExpanded) {
            isKebabExpanded = false
        } else if (isImmersiveMode) {
            onImmersiveModeChange(false)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val topBarPadding = if (isImmersiveMode) 24.dp else topInset + 72.dp
                val bottomPadding = if (isImmersiveMode) 24.dp else 88.dp

                LyricsBodyContent(
                    lyricsState = lyricsState,
                    lyrics = lyrics,
                    progressState = progressState,
                    onSeek = onSeek,
                    onTitleVisibilityChange = { visible ->
                        if (!isImmersiveMode) {
                            isTitleVisible = visible
                            isBottomBarVisible = visible
                        }
                    },
                    contentPadding = PaddingValues(
                        top = topBarPadding,
                        bottom = bottomPadding,
                        start = 36.dp,
                        end = 36.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = !isImmersiveMode && isTitleVisible,
                    enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LyricsHeader(
                            playbackState = playbackState,
                            onDismiss = onDismiss
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = !isImmersiveMode && (isBottomBarVisible || isKebabExpanded),
                enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
            ) {
                LyricsBottomBar(
                    lyricsState = lyricsState,
                    onSaveLyrics = { actions.onSaveLyrics() },
                    isExpanded = isKebabExpanded,
                    onSearchClick = onSearchClick,
                    onImmersiveClick = { onImmersiveModeChange(true) },
                    onKebabClick = { isKebabExpanded = !isKebabExpanded }
                )
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = isImmersiveMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            ExitImmersiveButton(
                onClick = { onImmersiveModeChange(false) }
            )
        }
    }
}

@Composable
private fun LyricsCompactContent(
    lyricsState: LyricsUiState,
    lyrics: Lyrics?,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    actions: LyricsControls,
    onSeek: (Long) -> Unit,
    onSearchClick: () -> Unit,
    isImmersiveMode: Boolean,
    onImmersiveModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isKebabExpanded by remember { mutableStateOf(false) }
    var isBottomBarVisible by remember { mutableStateOf(true) }

    BackHandler(enabled = isImmersiveMode || isKebabExpanded) {
        if (isKebabExpanded) {
            isKebabExpanded = false
        } else if (isImmersiveMode) {
            onImmersiveModeChange(false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LyricsBodyContent(
                    lyricsState = lyricsState,
                    lyrics = lyrics,
                    progressState = progressState,
                    onSeek = onSeek,
                    onTitleVisibilityChange = { visible ->
                        if (!isImmersiveMode) {
                            isBottomBarVisible = visible
                        }
                    },
                    headerContent = if (!isImmersiveMode) {
                        {
                            LyricsHeader(
                                playbackState = playbackState,
                                onDismiss = onDismiss,
                                iconOnly = true
                            )
                        }
                    } else null,
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = if (isImmersiveMode) 24.dp else 88.dp,
                        start = 24.dp,
                        end = 24.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = !isImmersiveMode && (isBottomBarVisible || isKebabExpanded),
                enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
            ) {
                LyricsBottomBar(
                    lyricsState = lyricsState,
                    onSaveLyrics = { actions.onSaveLyrics() },
                    isExpanded = isKebabExpanded,
                    onSearchClick = onSearchClick,
                    onImmersiveClick = { onImmersiveModeChange(true) },
                    onKebabClick = { isKebabExpanded = !isKebabExpanded }
                )
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = isImmersiveMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            ExitImmersiveButton(
                onClick = { onImmersiveModeChange(false) }
            )
        }
    }
}

@Composable
private fun LyricsLandscapeContent(
    lyricsState: LyricsUiState,
    lyrics: Lyrics?,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    actions: LyricsControls,
    onSeek: (Long) -> Unit,
    onSearchClick: () -> Unit,
    isImmersiveMode: Boolean,
    onImmersiveModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isKebabExpanded by remember { mutableStateOf(false) }

    BackHandler(enabled = isImmersiveMode || isKebabExpanded) {
        if (isKebabExpanded) {
            isKebabExpanded = false
        } else if (isImmersiveMode) {
            onImmersiveModeChange(false)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, _ -> }
                    }
                    .displayCutoutPadding()
            ) {
                // Pane 1: Left Pane (Track Info)
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isImmersiveMode,
                    enter = expandHorizontally() + fadeIn(),
                    exit = shrinkHorizontally() + fadeOut(),
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.25f)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {
                            AsyncImage(
                                model = playbackState.artworkUri,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = playbackState.trackTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = playbackState.album,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Pane 2: Center Pane (Lyrics Text)
                LyricsBodyContent(
                    lyricsState = lyricsState,
                    lyrics = lyrics,
                    progressState = progressState,
                    onSeek = onSeek,
                    contentPadding = PaddingValues(horizontal = 48.dp, vertical = 24.dp),
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(if (isImmersiveMode) 1f else 0.75f)
                )

                // Pane 3: Right Bar (collapsible/expandable right pane)
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isImmersiveMode,
                    enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                    exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
                ) {
                    LyricsRightPaneBar(
                        lyricsState = lyricsState,
                        onSaveLyrics = { actions.onSaveLyrics() },
                        isExpanded = isKebabExpanded,
                        onSearchClick = onSearchClick,
                        onImmersiveClick = { onImmersiveModeChange(true) },
                        onKebabClick = { isKebabExpanded = !isKebabExpanded },
                        onDismiss = onDismiss
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = isImmersiveMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .padding(24.dp)
            ) {
                ExitImmersiveButton(
                    onClick = { onImmersiveModeChange(false) }
                )
            }
        }
    }
}

@Composable
private fun LyricsBodyContent(
    lyricsState: LyricsUiState,
    lyrics: Lyrics?,
    progressState: PlaybackProgressState,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onTitleVisibilityChange: ((Boolean) -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 100.dp, start = 36.dp, end = 36.dp)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        when {
            lyricsState is LyricsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            lyricsState is LyricsUiState.Error -> {
                LyricsEmptyState(
                    message = lyricsState.message,
                    headerContent = headerContent,
                    modifier = Modifier.fillMaxSize()
                )
            }
            lyrics == null || (lyrics.content.isEmpty() && lyrics.lines.isEmpty()) -> {
                LyricsEmptyState(
                    message = "No lyrics found",
                    headerContent = headerContent,
                    modifier = Modifier.fillMaxSize()
                )
            }
            lyrics.isSynced -> {
                SyncedLyrics(
                    lyrics = lyrics,
                    currentPositionMs = progressState.positionMs,
                    onSeek = onSeek,
                    onTitleVisibilityChange = onTitleVisibilityChange,
                    headerContent = headerContent,
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                StaticLyrics(
                    content = lyrics.content,
                    onTitleVisibilityChange = onTitleVisibilityChange,
                    headerContent = headerContent,
                    contentPadding = contentPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun LyricsSaveOfflineButton(
    lyricsState: LyricsUiState,
    onSaveLyrics: () -> Unit,
    modifier: Modifier = Modifier,
    iconOnly: Boolean = false
) {
    if (lyricsState is LyricsUiState.Success && lyricsState.lyrics.isNotBlank()) {
        if (lyricsState.isLocal) {
            if (iconOnly) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Offline",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = modifier
                        .wrapContentWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            if (iconOnly) {
                FilledTonalIconButton(
                    onClick = onSaveLyrics,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Save lyrics",
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                FilledTonalButton(
                    onClick = onSaveLyrics,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = modifier
                        .wrapContentWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save lyrics",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricsBottomBar(
    lyricsState: LyricsUiState,
    onSaveLyrics: () -> Unit,
    isExpanded: Boolean,
    onSearchClick: () -> Unit,
    onImmersiveClick: () -> Unit,
    onKebabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val maxBottomBarHeight = configuration.screenHeightDp.dp * 0.30f

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = maxBottomBarHeight)
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (!isExpanded) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LyricsSaveOfflineButton(
                            lyricsState = lyricsState,
                            onSaveLyrics = onSaveLyrics,
                            iconOnly = true
                        )

                        FilledTonalIconButton(
                            onClick = onSearchClick,
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search lyrics",
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = onImmersiveClick,
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInFull,
                                contentDescription = "Immersive",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Kebab / Chevron Toggle (Right Aligned)
                FilledTonalIconButton(
                    onClick = onKebabClick,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.CenterEnd),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Default.MoreHoriz,
                        contentDescription = if (isExpanded) "Collapse Options" else "More Options",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (isExpanded) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    LyricsSaveOfflineButton(
                        lyricsState = lyricsState,
                        onSaveLyrics = {
                            onSaveLyrics()
                            onKebabClick()
                        },
                        iconOnly = false
                    )

                    FilledTonalButton(
                        onClick = {
                            onSearchClick()
                            onKebabClick()
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search lyrics",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            onImmersiveClick()
                            onKebabClick()
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Immersive",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsRightPaneBar(
    lyricsState: LyricsUiState,
    onSaveLyrics: () -> Unit,
    isExpanded: Boolean,
    onSearchClick: () -> Unit,
    onImmersiveClick: () -> Unit,
    onKebabClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxHeight()
            .wrapContentWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .wrapContentWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .windowInsetsPadding(
                    WindowInsets.displayCutout.only(WindowInsetsSides.End)
                )
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            DismissIconButton(onDismiss = onDismiss)

            if (!isExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.wrapContentWidth()
                ) {
                    LyricsSaveOfflineButton(
                        lyricsState = lyricsState,
                        onSaveLyrics = onSaveLyrics,
                        iconOnly = true
                    )

                    FilledTonalIconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search lyrics",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onImmersiveClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = "Immersive",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onKebabClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More Options",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
                    modifier = Modifier.wrapContentWidth()
                ) {
                    LyricsSaveOfflineButton(
                        lyricsState = lyricsState,
                        onSaveLyrics = {
                            onSaveLyrics()
                            onKebabClick()
                        },
                        iconOnly = false
                    )

                    FilledTonalButton(
                        onClick = {
                            onSearchClick()
                            onKebabClick()
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search lyrics",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            onImmersiveClick()
                            onKebabClick()
                        },
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInFull,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Immersive",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onKebabClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Collapse Options",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExitImmersiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = Icons.Default.CloseFullscreen,
            contentDescription = "Exit Immersive",
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun DismissIconButton(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onDismiss,
        modifier = modifier.size(32.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f),
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Dismiss",
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LyricsSearchDialog(
    initialQuery: String,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf(initialQuery) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Search Lyrics") },
        text = {
            Column {
                Text(
                    text = "Search LRCLIB for lyrics",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search query") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            if (searchQuery.isNotBlank()) {
                                onSearch(searchQuery)
                            }
                        }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (searchQuery.isNotBlank()) {
                        onSearch(searchQuery)
                    }
                }
            ) {
                Text("Search")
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
fun SyncedLyrics(
    lyrics: Lyrics,
    currentPositionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onTitleVisibilityChange: ((Boolean) -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 100.dp, start = 36.dp, end = 36.dp)
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val activeIndex = remember(currentPositionMs, lyrics.lines) {
        val index = lyrics.lines.indexOfLast { it.timestampMs <= currentPositionMs }
        if (index == -1) 0 else index
    }

    val headerOffset = if (headerContent != null) 1 else 0

    val nestedScrollConnection = remember(onTitleVisibilityChange) {
        if (onTitleVisibilityChange != null) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    val delta = available.y
                    if (delta < -8f) {
                        onTitleVisibilityChange(false)
                    } else if (delta > 8f) {
                        onTitleVisibilityChange(true)
                    }
                    return Offset.Zero
                }
            }
        } else null
    }

    LaunchedEffect(listState, onTitleVisibilityChange) {
        if (onTitleVisibilityChange != null) {
            snapshotFlow {
                listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            }.collect { isAtTop ->
                if (isAtTop) {
                    onTitleVisibilityChange(true)
                }
            }
        }
    }

    LaunchedEffect(activeIndex) {
        coroutineScope.launch {
            if (activeIndex >= 0) {
                listState.animateScrollToItem(
                    index = (activeIndex + headerOffset - 2).coerceAtLeast(0),
                    scrollOffset = 0
                )
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .then(
                if (nestedScrollConnection != null) {
                    Modifier.nestedScroll(nestedScrollConnection)
                } else Modifier
            ),
        contentPadding = contentPadding,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (headerContent != null) {
            item(key = "compact_header") {
                headerContent()
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        itemsIndexed(lyrics.lines) { index, line ->
            val isActive = index == activeIndex

            if (line.isInstrumental()) {
                BouncingMusicalNotes(
                    isActive = isActive,
                    onClick = { onSeek(line.timestampMs) }
                )
            } else {
                val alpha by animateFloatAsState(
                    targetValue = if (isActive) 1f else 0.4f,
                    label = "lyric_alpha"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isActive) 1.08f else 1f,
                    label = "lyric_scale"
                )

                Text(
                    text = line.text,
                    style = if (isActive) {
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp,
                            lineHeight = 36.sp
                        )
                    } else {
                        MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp,
                            lineHeight = 34.sp
                        )
                    },
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSeek(line.timestampMs) }
                        .padding(vertical = 12.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                )
            }
        }
    }
}

@Composable
fun BouncingMusicalNotes(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bouncing_notes_transition")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val noteCount = 3
        for (i in 0 until noteCount) {
            val offsetY by if (isActive) {
                infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -12f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 500,
                            easing = FastOutSlowInEasing,
                            delayMillis = i * 150
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "note_bounce_$i"
                )
            } else {
                remember { mutableFloatStateOf(0f) }
            }

            val alpha by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.4f,
                label = "note_alpha_$i"
            )

            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.15f else 1f,
                label = "note_scale_$i"
            )

            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Instrumental break",
                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(if (isActive) 28.dp else 22.dp)
                    .graphicsLayer {
                        translationY = offsetY
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }
    }
}

@Composable
fun StaticLyrics(
    content: String,
    modifier: Modifier = Modifier,
    onTitleVisibilityChange: ((Boolean) -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(top = 180.dp, bottom = 100.dp, start = 36.dp, end = 36.dp)
) {
    val scrollState = rememberScrollState()

    val nestedScrollConnection = remember(onTitleVisibilityChange) {
        if (onTitleVisibilityChange != null) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    val delta = available.y
                    if (delta < -8f) {
                        onTitleVisibilityChange(false)
                    } else if (delta > 8f) {
                        onTitleVisibilityChange(true)
                    }
                    return Offset.Zero
                }
            }
        } else null
    }

    LaunchedEffect(scrollState, onTitleVisibilityChange) {
        if (onTitleVisibilityChange != null) {
            snapshotFlow { scrollState.value == 0 }.collect { isAtTop ->
                if (isAtTop) {
                    onTitleVisibilityChange(true)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (nestedScrollConnection != null) {
                    Modifier.nestedScroll(nestedScrollConnection)
                } else Modifier
            )
            .padding(contentPadding)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (headerContent != null) {
            headerContent()
            Spacer(modifier = Modifier.height(16.dp))
        }
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 36.sp,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LyricsEmptyState(
    message: String = "No lyrics found",
    modifier: Modifier = Modifier,
    headerContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (headerContent != null) {
            headerContent()
        }
        EmptyState(
            message = message,
            modifier = Modifier.weight(1f)
        )
    }
}

private val samplePreviewPlaybackState = PlaybackUiState(
    trackTitle = "Lorem ipsum dolor sit amet",
    artist = "Consectetur adipiscing elit",
    album = "Sed do eiusmod tempor"
)

private val samplePreviewProgressState = PlaybackProgressState(
    positionMs = 30000L,
    durationMs = 240000L
)

private val samplePreviewLyricsControls = object : LyricsControls {
    override fun onLyricsSearch(query: String) {}
    override fun onSaveLyrics() {}
}

private val sampleSyncedLyrics = """
    [00:10.00] Lorem ipsum dolor sit amet
    [00:20.00] Consectetur adipiscing elit
    [00:30.00] Sed do eiusmod tempor incididunt
    [00:40.00] ♪
    [00:50.00] Ut labore et dolore magna aliqua
""".trimIndent()

private val sampleStaticLyrics = """
    Lorem ipsum dolor sit amet
    Consectetur adipiscing elit
    Sed do eiusmod tempor incididunt
    
    Ut labore et dolore magna aliqua
    Ut enim ad minim veniam
    Quis nostrud exercitation ullamco
""".trimIndent()

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Synced Lyrics Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Lyrics Screen - Synced",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun LyricsScreenSyncedPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LyricsScreen(
                lyricsState = LyricsUiState.Success(
                    lyrics = sampleSyncedLyrics,
                    isSynced = true,
                    isLocal = true
                ),
                playbackState = samplePreviewPlaybackState,
                progressState = samplePreviewProgressState,
                actions = samplePreviewLyricsControls,
                onSeek = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Static Lyrics Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Lyrics Screen - Static",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun LyricsScreenStaticPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LyricsScreen(
                lyricsState = LyricsUiState.Success(
                    lyrics = sampleStaticLyrics,
                    isSynced = false,
                    isLocal = false
                ),
                playbackState = samplePreviewPlaybackState,
                progressState = samplePreviewProgressState,
                actions = samplePreviewLyricsControls,
                onSeek = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 3: Empty Lyrics Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "3. Lyrics Screen - Empty",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun LyricsScreenEmptyPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LyricsScreen(
                lyricsState = LyricsUiState.None,
                playbackState = samplePreviewPlaybackState,
                progressState = samplePreviewProgressState,
                actions = samplePreviewLyricsControls,
                onSeek = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 4: Search Lyrics Dialog Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "4. Lyrics Screen - Search Dialog",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun LyricsScreenSearchDialogPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LyricsScreen(
                lyricsState = LyricsUiState.Success(
                    lyrics = sampleSyncedLyrics,
                    isSynced = true,
                    isLocal = true
                ),
                playbackState = samplePreviewPlaybackState,
                progressState = samplePreviewProgressState,
                actions = samplePreviewLyricsControls,
                onSeek = {},
                initialShowSearchDialog = true
            )
        }
    }
}
