package io.github.vinaygaykar.mp1.ui.nowplaying

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import io.github.vinaygaykar.mp1.R
import io.github.vinaygaykar.mp1.playback.PlaybackControls
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.QueueControls
import io.github.vinaygaykar.mp1.playback.QueueUiState
import io.github.vinaygaykar.mp1.ui.components.CancelSleepTimerDialog
import io.github.vinaygaykar.mp1.ui.components.MediaItemListItem
import io.github.vinaygaykar.mp1.ui.components.RollingNumberText
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.components.SleepTimerDialog
import io.github.vinaygaykar.mp1.ui.components.SleepTimerOption
import io.github.vinaygaykar.mp1.ui.components.SongListItemTrailingContent
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheet(
    queueState: QueueUiState,
    actions: QueueControls,
    playbackState: PlaybackUiState = PlaybackUiState(),
    playbackControls: PlaybackControls? = null,
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = modifier.fillMaxSize()
        ) {
            QueueBottomSheetContent(
                queueState = queueState,
                actions = actions,
                playbackState = playbackState,
                playbackControls = playbackControls,
                isShuffleOn = isShuffleOn,
                onShuffleToggle = onShuffleToggle,
                onDismiss = onDismissRequest
            )
        }
    } else {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            scrimColor = Color.Black.copy(alpha = 0.5f),
            sheetMaxWidth = Dp.Unspecified,
            modifier = modifier.fillMaxHeight()
        ) {
            QueueBottomSheetContent(
                queueState = queueState,
                actions = actions,
                playbackState = playbackState,
                playbackControls = playbackControls,
                isShuffleOn = isShuffleOn,
                onShuffleToggle = onShuffleToggle,
                onDismiss = onDismissRequest
            )
        }
    }
}

@Composable
fun QueueBottomSheetContent(
    queueState: QueueUiState,
    actions: QueueControls,
    playbackState: PlaybackUiState = PlaybackUiState(),
    playbackControls: PlaybackControls? = null,
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    initialSelectedIndices: Set<Int> = emptySet()
) {
    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showCancelSleepTimerDialog by remember { mutableStateOf(false) }

    val isTimerActive = playbackState.sleepTimerState.isActive
    val activeTimerDescription = remember(playbackState.sleepTimerState) {
        val state = playbackState.sleepTimerState
        when {
            state.isEndOfTrack -> if (state.remainingTracks > 1) "${state.remainingTracks} tracks remaining" else "End of current track"
            state.remainingTimeMs > 0 -> "${(state.remainingTimeMs / 60000) + 1} mins remaining"
            else -> "Active Timer"
        }
    }

    val onTimerClick: () -> Unit = {
        if (isTimerActive) {
            showCancelSleepTimerDialog = true
        } else {
            showSleepTimerDialog = true
        }
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            onStartTimer = { option ->
                when (option) {
                    is SleepTimerOption.TimeBased -> {
                        playbackControls?.onStartSleepTimer(
                            durationMs = option.minutes * 60_000L,
                            isEndOfTrack = false
                        )
                    }
                    is SleepTimerOption.TrackBased -> {
                        playbackControls?.onStartSleepTimer(
                            durationMs = 0L,
                            isEndOfTrack = true,
                            trackCount = option.count
                        )
                    }
                }
            }
        )
    }

    if (showCancelSleepTimerDialog) {
        CancelSleepTimerDialog(
            activeTimerDescription = activeTimerDescription,
            onDismissRequest = { showCancelSleepTimerDialog = false },
            onCancelTimer = {
                playbackControls?.onCancelSleepTimer()
            }
        )
    }

    when {
        isWideWindow -> {
            QueueLandscapeContent(
                queueState = queueState,
                actions = actions,
                isShuffleOn = isShuffleOn,
                onShuffleToggle = onShuffleToggle,
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                modifier = modifier,
                onDismiss = onDismiss,
                initialSelectedIndices = initialSelectedIndices
            )
        }

        isCompactHeight -> {
            QueueCompactContent(
                queueState = queueState,
                actions = actions,
                isShuffleOn = isShuffleOn,
                onShuffleToggle = onShuffleToggle,
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                modifier = modifier,
                onDismiss = onDismiss,
                initialSelectedIndices = initialSelectedIndices
            )
        }

        else -> {
            QueuePortraitContent(
                queueState = queueState,
                actions = actions,
                isShuffleOn = isShuffleOn,
                onShuffleToggle = onShuffleToggle,
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                modifier = modifier,
                onDismiss = onDismiss,
                initialSelectedIndices = initialSelectedIndices
            )
        }
    }
}

@Composable
private fun QueueHeaderTitle(
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Text(
            text = "Playing Queue",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}



@Composable
private fun QueueBottomBar(
    isExpanded: Boolean,
    isShuffleOn: Boolean,
    isShuffleEnabled: Boolean,
    isClearEnabled: Boolean,
    onShuffleToggle: () -> Unit,
    onClearQueue: () -> Unit,
    onKebabClick: () -> Unit,
    onTimerClick: () -> Unit = {},
    isTimerActive: Boolean = false,
    modifier: Modifier = Modifier,
    isSelectionMode: Boolean = false,
    selectedItems: List<MediaItem> = emptyList(),
    onSelectAll: () -> Unit = {},
    onRemoveFromQueue: () -> Unit = {},
    onRemoveOthersFromQueue: () -> Unit = {},
    onPlayNext: () -> Unit = {}
) {
    CollapsibleBottomBar(
        isExpanded = isExpanded,
        onKebabClick = onKebabClick,
        modifier = modifier,
        collapsedContent = {
            if (isSelectionMode) {
                QueueMultiSelectBottomBarContent(
                    isExpanded = false,
                    selectedItems = selectedItems,
                    onKebabClick = onKebabClick,
                    onSelectAll = onSelectAll,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                    onPlayNext = onPlayNext
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onShuffleToggle,
                        enabled = isShuffleEnabled,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isShuffleOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (isShuffleOn) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            painter = painterResource(if (isShuffleOn) R.drawable.ic_shuffle_on else R.drawable.ic_shuffle_off),
                            contentDescription = if (isShuffleOn) "Shuffle On" else "Shuffle Off",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onTimerClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isTimerActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (isTimerActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Sleep Timer",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        expandedContent = {
            if (isSelectionMode) {
                QueueMultiSelectBottomBarContent(
                    isExpanded = true,
                    selectedItems = selectedItems,
                    onKebabClick = onKebabClick,
                    onSelectAll = onSelectAll,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                    onPlayNext = onPlayNext
                )
            } else {
                FilledTonalButton(
                    onClick = onShuffleToggle,
                    enabled = isShuffleEnabled,
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isShuffleOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isShuffleOn) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(if (isShuffleOn) R.drawable.ic_shuffle_on else R.drawable.ic_shuffle_off),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isShuffleOn) "Shuffle On" else "Shuffle Off",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        onTimerClick()
                        onKebabClick()
                    },
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isTimerActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (isTimerActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTimerActive) "Sleep Timer On" else "Sleep Timer",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        onClearQueue()
                        onKebabClick()
                    },
                    enabled = isClearEnabled,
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
                        imageVector = Icons.Rounded.ClearAll,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Clear all",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    )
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
private fun SelectAllAndKebabButtons(
    onSelectAll: () -> Unit,
    onKebabClick: () -> Unit,
    isExpanded: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SelectAllButton(onSelectAll = onSelectAll)

        if (!isExpanded) {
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
    }
}

@Composable
private fun MultiSelectActionButtons(
    onRemoveFromQueue: () -> Unit,
    onRemoveOthersFromQueue: () -> Unit,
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
                    onClick = onRemoveFromQueue,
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
                    onClick = onRemoveOthersFromQueue,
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
                onClick = onRemoveFromQueue,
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
                onClick = onRemoveOthersFromQueue,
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
private fun QueueMultiSelectBottomBarContent(
    isExpanded: Boolean,
    selectedItems: List<MediaItem>,
    onKebabClick: () -> Unit,
    onSelectAll: () -> Unit,
    onRemoveFromQueue: () -> Unit,
    onRemoveOthersFromQueue: () -> Unit,
    onPlayNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isExpanded) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SelectedCountLabel(count = selectedItems.size)
            SelectAllAndKebabButtons(onSelectAll = onSelectAll, onKebabClick = onKebabClick)
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SelectedCountLabel(count = selectedItems.size, showSubtext = true)
                Box(modifier = Modifier.padding(end = 56.dp)) {
                    SelectAllAndKebabButtons(
                        onSelectAll = onSelectAll,
                        onKebabClick = onKebabClick,
                        isExpanded = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            MultiSelectActionButtons(
                onRemoveFromQueue = onRemoveFromQueue,
                onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                onPlayNext = onPlayNext,
                isRowLayout = true
            )
        }
    }
}

@Composable
private fun QueueCompactContent(
    queueState: QueueUiState,
    actions: QueueControls,
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    onTimerClick: () -> Unit = {},
    isTimerActive: Boolean = false,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    initialSelectedIndices: Set<Int> = emptySet()
) {
    var selectedIndices by remember { mutableStateOf(initialSelectedIndices) }
    var animatingRemovedIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val coroutineScope = rememberCoroutineScope()
    val isSelectionMode = selectedIndices.isNotEmpty()
    var isKebabExpanded by remember { mutableStateOf(false) }
    var isBottomBarVisible by remember { mutableStateOf(true) }

    val selectedItems = remember(selectedIndices, queueState.items) {
        selectedIndices.mapNotNull { queueState.items.getOrNull(it) }
    }

    fun toggleSelection(index: Int) {
        selectedIndices = if (selectedIndices.contains(index)) {
            selectedIndices - index
        } else {
            selectedIndices + index
        }
    }

    BackHandler(enabled = isKebabExpanded) {
        isKebabExpanded = false
    }

    BackHandler(enabled = isSelectionMode && !isKebabExpanded) {
        selectedIndices = emptySet()
    }

    LaunchedEffect(queueState.items.size) {
        selectedIndices = selectedIndices.filter { it in queueState.items.indices }.toSet()
    }

    LaunchedEffect(isSelectionMode) {
        if (isSelectionMode) {
            isKebabExpanded = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            QueueItemList(
                queueState = queueState,
                actions = actions,
                selectedIndices = selectedIndices,
                animatingRemovedIndices = animatingRemovedIndices,
                onToggleSelection = ::toggleSelection,
                onTitleVisibilityChange = { visible ->
                    isBottomBarVisible = visible
                },
                headerContent = {
                    QueueCompactHeader(
                        count = queueState.items.size,
                        onDismiss = onDismiss
                    )
                }
            )
        }

        AnimatedVisibility(
            visible = isBottomBarVisible || isKebabExpanded || isSelectionMode,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            QueueBottomBar(
                isExpanded = isKebabExpanded,
                isShuffleOn = isShuffleOn,
                isShuffleEnabled = queueState.items.size > 1,
                isClearEnabled = queueState.items.isNotEmpty(),
                onShuffleToggle = onShuffleToggle,
                onClearQueue = { actions.clearQueue() },
                onKebabClick = { isKebabExpanded = !isKebabExpanded },
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                isSelectionMode = isSelectionMode,
                selectedItems = selectedItems,
                onSelectAll = { selectedIndices = queueState.items.indices.toSet() },
                onRemoveFromQueue = {
                    val toRemove = selectedIndices
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeIndicesFromQueue(toRemove)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onRemoveOthersFromQueue = {
                    val allIndices = queueState.items.indices.toSet()
                    val toRemove = allIndices.filter { it !in selectedIndices }.toSet()
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeOthersFromQueue(selectedIndices)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onPlayNext = {
                    actions.playNextInQueue(selectedIndices)
                    selectedIndices = emptySet()
                    isKebabExpanded = false
                }
            )
        }
    }
}

@Composable
private fun QueueCompactHeader(
    count: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QueueHeaderTitle(count = count)
                DismissIconButton(onDismiss = onDismiss)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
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
private fun QueueItemList(
    queueState: QueueUiState,
    actions: QueueControls,
    selectedIndices: Set<Int>,
    onToggleSelection: (Int) -> Unit,
    modifier: Modifier = Modifier,
    animatingRemovedIndices: Set<Int> = emptySet(),
    onTitleVisibilityChange: ((Boolean) -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 88.dp
) {
    val headerOffset = if (headerContent != null) 1 else 0
    val actualTopPadding = if (headerContent != null) 0.dp else topPadding

    if (queueState.items.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (headerContent != null) {
                    headerContent()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No items in queue",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        val lazyListState = rememberLazyListState()
        var draggedKey by remember { mutableStateOf<String?>(null) }
        var dragOffsetY by remember { mutableFloatStateOf(0f) }
        val coroutineScope = rememberCoroutineScope()

        var hasScrolledToInitialPosition by remember { mutableStateOf(false) }

        val nestedScrollConnection = remember(onTitleVisibilityChange) {
            if (onTitleVisibilityChange != null) {
                object : NestedScrollConnection {
                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset {
                        val delta = available.y
                        if (draggedKey == null) {
                            if (delta < -8f) {
                                onTitleVisibilityChange(false)
                            } else if (delta > 8f) {
                                onTitleVisibilityChange(true)
                            }
                        }
                        return Offset.Zero
                    }
                }
            } else null
        }

        LaunchedEffect(lazyListState, onTitleVisibilityChange) {
            if (onTitleVisibilityChange != null) {
                snapshotFlow {
                    lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0
                }.collect { isAtTop ->
                    if (isAtTop) {
                        onTitleVisibilityChange(true)
                    }
                }
            }
        }

        LaunchedEffect(queueState.currentIndex, queueState.items.size) {
            if (!hasScrolledToInitialPosition && queueState.currentIndex in queueState.items.indices) {
                val targetIndex =
                    if (queueState.currentIndex == 0) 0 else queueState.currentIndex + headerOffset
                lazyListState.scrollToItem(index = targetIndex)
                hasScrolledToInitialPosition = true
            }
        }

        val itemKeys = remember(queueState.items) {
            val counts = mutableMapOf<Int, Int>()
            queueState.items.map { item ->
                val identity = System.identityHashCode(item)
                val count = counts.getOrDefault(identity, 0)
                counts[identity] = count + 1
                val baseId = item.mediaId.ifEmpty { item.mediaMetadata.title?.toString() ?: "item" }
                if (count == 0) "${baseId}_$identity" else "${baseId}_${identity}_$count"
            }
        }

        val isSelectionMode = selectedIndices.isNotEmpty()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .then(modifier)
                .then(
                    if (nestedScrollConnection != null) {
                        Modifier.nestedScroll(nestedScrollConnection)
                    } else Modifier
                )
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = actualTopPadding,
                    bottom = bottomPadding
                )
            ) {
                if (headerContent != null) {
                    item(key = "queue_header_content") {
                        headerContent()
                    }
                }

                itemsIndexed(
                    items = queueState.items,
                    key = { index, _ -> itemKeys.getOrElse(index) { "item_$index" } }
                ) { index, item ->
                    val itemKey = itemKeys.getOrElse(index) { "item_$index" }
                    val isCurrent = index == queueState.currentIndex
                    val isSelected = selectedIndices.contains(index)
                    val isBeingDragged = draggedKey == itemKey
                    val isRemoving = animatingRemovedIndices.contains(index)

                    val animatedOffsetX by animateFloatAsState(
                        targetValue = if (isRemoving) -1200f else 0f,
                        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                        label = "swipe_out_offset"
                    )

                    val animatedAlpha by animateFloatAsState(
                        targetValue = if (isRemoving) 0f else 1f,
                        animationSpec = tween(durationMillis = 220),
                        label = "swipe_out_alpha"
                    )

                    val containerColor by animateColorAsState(
                        targetValue = when {
                            isBeingDragged -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                            isSelected -> MaterialTheme.colorScheme.secondaryContainer
                            isCurrent -> MaterialTheme.colorScheme.primaryContainer
                            else -> Color.Transparent
                        },
                        label = "queue_item_bg"
                    )

                    MediaItemListItem(
                        mediaItem = item,
                        onClick = {
                            if (isSelectionMode) {
                                onToggleSelection(index)
                            } else {
                                actions.onSkipToQueueItem(index)
                            }
                        },
                        isSelected = isSelected,
                        isSelectionMode = isSelectionMode,
                        containerColor = containerColor,
                        trailingContent = SongListItemTrailingContent.DRAG_HANDLE,
                        onDragStart = {
                            draggedKey = itemKey
                            dragOffsetY = 0f
                        },
                        onDrag = { deltaY ->
                            dragOffsetY += deltaY
                            val layoutInfo = lazyListState.layoutInfo
                            val visibleItems = layoutInfo.visibleItemsInfo
                            val currentItemInfo = visibleItems.find { it.key == draggedKey }

                            if (currentItemInfo != null) {
                                val threshold = currentItemInfo.size / 2f
                                val currentIndex = visibleItems.indexOf(currentItemInfo)

                                if (dragOffsetY > threshold && currentIndex < visibleItems.size - 1) {
                                    val targetItem = visibleItems[currentIndex + 1]
                                    val fromIdx = currentItemInfo.index - headerOffset
                                    val toIdx = targetItem.index - headerOffset
                                    if (fromIdx in queueState.items.indices && toIdx in queueState.items.indices) {
                                        actions.moveQueueItem(fromIdx, toIdx)
                                        dragOffsetY -= currentItemInfo.size
                                    }
                                } else if (dragOffsetY < -threshold && currentIndex > 0) {
                                    val targetItem = visibleItems[currentIndex - 1]
                                    val fromIdx = currentItemInfo.index - headerOffset
                                    val toIdx = targetItem.index - headerOffset
                                    if (fromIdx in queueState.items.indices && toIdx in queueState.items.indices) {
                                        actions.moveQueueItem(fromIdx, toIdx)
                                        dragOffsetY += currentItemInfo.size
                                    }
                                }

                                val viewportHeight =
                                    layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
                                val topBounds = currentItemInfo.offset + dragOffsetY
                                val bottomBounds = topBounds + currentItemInfo.size

                                if (bottomBounds > viewportHeight - 50) {
                                    coroutineScope.launch { lazyListState.scrollBy(15f) }
                                } else if (topBounds < 50) {
                                    coroutineScope.launch { lazyListState.scrollBy(-15f) }
                                }
                            }
                        },
                        onDragEnd = {
                            draggedKey = null
                            dragOffsetY = 0f
                        },
                        onLongClick = { onToggleSelection(index) },
                        onSlideLeft = { actions.removeFromQueue(index) },
                        slideLeftIcon = Icons.Rounded.DeleteOutline,
                        slideLeftTargetColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = tween(durationMillis = 200),
                                fadeOutSpec = tween(durationMillis = 280),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                            .zIndex(if (isBeingDragged) 10f else 0f)
                            .graphicsLayer {
                                translationX = if (isBeingDragged) 0f else animatedOffsetX
                                translationY = if (isBeingDragged) dragOffsetY else 0f
                                alpha = animatedAlpha
                                scaleX = if (isBeingDragged) 1.03f else 1f
                                scaleY = if (isBeingDragged) 1.03f else 1f
                            }
                    )
                }
            }

            SimpleScrollBar(
                listState = lazyListState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(
                        top = actualTopPadding,
                        bottom = bottomPadding
                    ),
                paddingEnd = 8.dp
            )
        }
    }
}

@Composable
private fun QueuePortraitContent(
    queueState: QueueUiState,
    actions: QueueControls,
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    onTimerClick: () -> Unit = {},
    isTimerActive: Boolean = false,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    initialSelectedIndices: Set<Int> = emptySet()
) {
    var selectedIndices by remember { mutableStateOf(initialSelectedIndices) }
    var animatingRemovedIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val coroutineScope = rememberCoroutineScope()
    val isSelectionMode = selectedIndices.isNotEmpty()
    var isKebabExpanded by remember { mutableStateOf(false) }
    var isTitleVisible by remember { mutableStateOf(true) }
    var isBottomBarVisible by remember { mutableStateOf(true) }

    val selectedItems = remember(selectedIndices, queueState.items) {
        selectedIndices.mapNotNull { queueState.items.getOrNull(it) }
    }

    fun toggleSelection(index: Int) {
        selectedIndices = if (selectedIndices.contains(index)) {
            selectedIndices - index
        } else {
            selectedIndices + index
        }
    }

    BackHandler(enabled = isKebabExpanded) {
        isKebabExpanded = false
    }

    BackHandler(enabled = isSelectionMode && !isKebabExpanded) {
        selectedIndices = emptySet()
    }

    LaunchedEffect(queueState.items.size) {
        selectedIndices = selectedIndices.filter { it in queueState.items.indices }.toSet()
    }

    LaunchedEffect(isSelectionMode) {
        if (isSelectionMode) {
            isKebabExpanded = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val topBarPadding = topInset + 72.dp

            QueueItemList(
                queueState = queueState,
                actions = actions,
                selectedIndices = selectedIndices,
                animatingRemovedIndices = animatingRemovedIndices,
                onToggleSelection = ::toggleSelection,
                onTitleVisibilityChange = { visible ->
                    isTitleVisible = visible
                    isBottomBarVisible = visible
                },
                modifier = Modifier.fillMaxSize(),
                topPadding = topBarPadding
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = isTitleVisible || isSelectionMode,
                enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(vertical = 6.dp)
                    ) {
                        if (isTitleVisible) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                QueueHeaderTitle(count = queueState.items.size)
                                DismissIconButton(onDismiss = onDismiss)
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isBottomBarVisible || isKebabExpanded || isSelectionMode,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            QueueBottomBar(
                isExpanded = isKebabExpanded,
                isShuffleOn = isShuffleOn,
                isShuffleEnabled = queueState.items.size > 1,
                isClearEnabled = queueState.items.isNotEmpty(),
                onShuffleToggle = onShuffleToggle,
                onClearQueue = { actions.clearQueue() },
                onKebabClick = { isKebabExpanded = !isKebabExpanded },
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                isSelectionMode = isSelectionMode,
                selectedItems = selectedItems,
                onSelectAll = { selectedIndices = queueState.items.indices.toSet() },
                onRemoveFromQueue = {
                    val toRemove = selectedIndices
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeIndicesFromQueue(toRemove)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onRemoveOthersFromQueue = {
                    val allIndices = queueState.items.indices.toSet()
                    val toRemove = allIndices.filter { it !in selectedIndices }.toSet()
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeOthersFromQueue(selectedIndices)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onPlayNext = {
                    actions.playNextInQueue(selectedIndices)
                    selectedIndices = emptySet()
                    isKebabExpanded = false
                }
            )
        }
    }
}

@Composable
private fun QueueLandscapeContent(
    queueState: QueueUiState,
    actions: QueueControls,
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    onTimerClick: () -> Unit = {},
    isTimerActive: Boolean = false,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    initialSelectedIndices: Set<Int> = emptySet()
) {
    var selectedIndices by remember { mutableStateOf(initialSelectedIndices) }
    var animatingRemovedIndices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val coroutineScope = rememberCoroutineScope()
    val isSelectionMode = selectedIndices.isNotEmpty()
    var isKebabExpanded by remember { mutableStateOf(false) }
    var isTitleVisible by remember { mutableStateOf(true) }
    var isBottomBarVisible by remember { mutableStateOf(true) }

    val selectedItems = remember(selectedIndices, queueState.items) {
        selectedIndices.mapNotNull { queueState.items.getOrNull(it) }
    }

    fun toggleSelection(index: Int) {
        selectedIndices = if (selectedIndices.contains(index)) {
            selectedIndices - index
        } else {
            selectedIndices + index
        }
    }

    BackHandler(enabled = isKebabExpanded) {
        isKebabExpanded = false
    }

    BackHandler(enabled = isSelectionMode && !isKebabExpanded) {
        selectedIndices = emptySet()
    }

    LaunchedEffect(queueState.items.size) {
        selectedIndices = selectedIndices.filter { it in queueState.items.indices }.toSet()
    }

    LaunchedEffect(isSelectionMode) {
        if (isSelectionMode) {
            isKebabExpanded = false
        }
    }

    Row(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header Surface (Playing Queue Title Row)
                AnimatedVisibility(
                    visible = isTitleVisible || isSelectionMode,
                    enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .windowInsetsPadding(
                                    WindowInsets.displayCutout.only(
                                        WindowInsetsSides.Start
                                    )
                                )
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                QueueHeaderTitle(count = queueState.items.size)
                            }
                        }
                    }
                }

                QueueItemList(
                    queueState = queueState,
                    actions = actions,
                    selectedIndices = selectedIndices,
                    animatingRemovedIndices = animatingRemovedIndices,
                    onToggleSelection = ::toggleSelection,
                    onTitleVisibilityChange = { visible ->
                        isTitleVisible = visible
                        isBottomBarVisible = visible
                    },
                    modifier = Modifier.windowInsetsPadding(
                        WindowInsets.displayCutout.only(
                            WindowInsetsSides.Horizontal
                        )
                    )
                )
            }
        }

        AnimatedVisibility(
            visible = isBottomBarVisible || isKebabExpanded || isSelectionMode,
            enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
            exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut()
        ) {
            QueueRightPaneBar(
                isExpanded = isKebabExpanded,
                isShuffleOn = isShuffleOn,
                isShuffleEnabled = queueState.items.size > 1,
                isClearEnabled = queueState.items.isNotEmpty(),
                onShuffleToggle = onShuffleToggle,
                onClearQueue = { actions.clearQueue() },
                onKebabClick = { isKebabExpanded = !isKebabExpanded },
                onTimerClick = onTimerClick,
                isTimerActive = isTimerActive,
                onDismiss = onDismiss,
                isSelectionMode = isSelectionMode,
                selectedItems = selectedItems,
                onSelectAll = { selectedIndices = queueState.items.indices.toSet() },
                onRemoveFromQueue = {
                    val toRemove = selectedIndices
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeIndicesFromQueue(toRemove)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onRemoveOthersFromQueue = {
                    val allIndices = queueState.items.indices.toSet()
                    val toRemove = allIndices.filter { it !in selectedIndices }.toSet()
                    animatingRemovedIndices = toRemove
                    coroutineScope.launch {
                        delay(280)
                        actions.removeOthersFromQueue(selectedIndices)
                        animatingRemovedIndices = emptySet()
                        selectedIndices = emptySet()
                        isKebabExpanded = false
                    }
                },
                onPlayNext = {
                    actions.playNextInQueue(selectedIndices)
                    selectedIndices = emptySet()
                    isKebabExpanded = false
                }
            )
        }
    }
}

@Composable
private fun QueueRightPaneBar(
    isExpanded: Boolean,
    isShuffleOn: Boolean,
    isShuffleEnabled: Boolean,
    isClearEnabled: Boolean,
    onShuffleToggle: () -> Unit,
    onClearQueue: () -> Unit,
    onKebabClick: () -> Unit,
    onDismiss: () -> Unit,
    onTimerClick: () -> Unit = {},
    isTimerActive: Boolean = false,
    modifier: Modifier = Modifier,
    isSelectionMode: Boolean = false,
    selectedItems: List<MediaItem> = emptyList(),
    onSelectAll: () -> Unit = {},
    onRemoveFromQueue: () -> Unit = {},
    onRemoveOthersFromQueue: () -> Unit = {},
    onPlayNext: () -> Unit = {}
) {
    CollapsibleRightPaneBar(
        isExpanded = isExpanded,
        onKebabClick = onKebabClick,
        onDismiss = onDismiss,
        modifier = modifier,
        collapsedContent = {
            if (isSelectionMode) {
                QueueMultiSelectRightPaneContent(
                    isExpanded = false,
                    selectedItems = selectedItems,
                    onKebabClick = onKebabClick,
                    onSelectAll = onSelectAll,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                    onPlayNext = onPlayNext
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilledTonalIconButton(
                        onClick = onShuffleToggle,
                        enabled = isShuffleEnabled,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isShuffleOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (isShuffleOn) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            painter = painterResource(if (isShuffleOn) R.drawable.ic_shuffle_on else R.drawable.ic_shuffle_off),
                            contentDescription = if (isShuffleOn) "Shuffle On" else "Shuffle Off",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onTimerClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isTimerActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (isTimerActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Sleep Timer",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        expandedContent = {
            if (isSelectionMode) {
                QueueMultiSelectRightPaneContent(
                    isExpanded = true,
                    selectedItems = selectedItems,
                    onKebabClick = onKebabClick,
                    onSelectAll = onSelectAll,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                    onPlayNext = onPlayNext
                )
            } else {
                FilledTonalButton(
                    onClick = onShuffleToggle,
                    enabled = isShuffleEnabled,
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isShuffleOn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isShuffleOn) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(if (isShuffleOn) R.drawable.ic_shuffle_on else R.drawable.ic_shuffle_off),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isShuffleOn) "Shuffle On" else "Shuffle Off",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        onTimerClick()
                        onKebabClick()
                    },
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isTimerActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (isTimerActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTimerActive) "Sleep Timer On" else "Sleep Timer",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = {
                        onClearQueue()
                        onKebabClick()
                    },
                    enabled = isClearEnabled,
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
                        imageVector = Icons.Rounded.ClearAll,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Clear all",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    )
}

@Composable
private fun QueueMultiSelectRightPaneContent(
    isExpanded: Boolean,
    selectedItems: List<MediaItem>,
    onKebabClick: () -> Unit,
    onSelectAll: () -> Unit,
    onRemoveFromQueue: () -> Unit,
    onRemoveOthersFromQueue: () -> Unit,
    onPlayNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isExpanded) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.wrapContentWidth()
        ) {
            SelectedCountLabel(count = selectedItems.size)

            SelectAllAndKebabButtons(
                onSelectAll = onSelectAll,
                onKebabClick = onKebabClick,
                isExpanded = false
            )
        }
    } else {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
            modifier = modifier.wrapContentWidth()
        ) {
            SelectedCountLabel(
                count = selectedItems.size,
                showSubtext = true,
                horizontalAlignment = Alignment.End
            )

            MultiSelectActionButtons(
                onRemoveFromQueue = onRemoveFromQueue,
                onRemoveOthersFromQueue = onRemoveOthersFromQueue,
                onPlayNext = onPlayNext,
                isRowLayout = false
            )

            Box(modifier = Modifier.padding(bottom = 44.dp)) {
                SelectAllAndKebabButtons(
                    onSelectAll = onSelectAll,
                    onKebabClick = onKebabClick,
                    isExpanded = true
                )
            }
        }
    }
}









private val samplePreviewQueueItems = persistentListOf(
    MediaItem.Builder()
        .setMediaId("1")
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle("Midnight City")
                .setArtist("M83")
                .build()
        )
        .build(),
    MediaItem.Builder()
        .setMediaId("2")
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle("Get Lucky")
                .setArtist("Daft Punk ft. Pharrell Williams")
                .build()
        )
        .build(),
    MediaItem.Builder()
        .setMediaId("3")
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle("Starboy")
                .setArtist("The Weeknd")
                .build()
        )
        .build()
)

private val samplePreviewQueueState = QueueUiState(
    items = samplePreviewQueueItems,
    currentIndex = 0
)

private val samplePreviewQueueActions = object : QueueControls {
    override fun addToQueue(mediaItem: MediaItem) {}
    override fun onSkipToQueueItem(index: Int) {}
    override fun removeFromQueue(index: Int) {}
    override fun moveQueueItem(fromIndex: Int, toIndex: Int) {}
    override fun clearQueue() {}
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Standard Playing Queue Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Queue Screen - Standard",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
internal fun QueueScreenStandardPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            QueueBottomSheetContent(
                queueState = samplePreviewQueueState,
                actions = samplePreviewQueueActions,
                isShuffleOn = false
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Multi-Select Mode Queue Screen
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Queue Screen - Multi Select Mode",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun QueueScreenMultiSelectPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            QueueBottomSheetContent(
                queueState = samplePreviewQueueState,
                actions = samplePreviewQueueActions,
                isShuffleOn = false,
                initialSelectedIndices = setOf(0, 1)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 3: Multi-Select Bottom Sheet
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "3. Multi Select Bottom Sheet",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun QueueMultiSelectBottomSheetPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(contentAlignment = Alignment.BottomCenter) {
                QueueMultiSelectBottomBarContent(
                    isExpanded = true,
                    selectedItems = samplePreviewQueueItems.take(2),
                    onKebabClick = {},
                    onSelectAll = {},
                    onRemoveFromQueue = {},
                    onRemoveOthersFromQueue = {},
                    onPlayNext = {}
                )
            }
        }
    }
}
