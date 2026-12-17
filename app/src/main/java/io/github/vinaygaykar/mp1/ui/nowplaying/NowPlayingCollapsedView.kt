package io.github.vinaygaykar.mp1.ui.nowplaying

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.vinaygaykar.mp1.playback.PlaybackControls
import io.github.vinaygaykar.mp1.playback.PlaybackProgressState
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.QueueUiState
import io.github.vinaygaykar.mp1.ui.components.RollingNumberText
import io.github.vinaygaykar.mp1.ui.library.DragValue
import io.github.vinaygaykar.mp1.utils.collectArtistNames
import io.github.vinaygaykar.mp1.utils.joinArtistsForDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class QueueAddType {
    ADD_TO_END,
    PLAY_NEXT
}

data class QueueChangeEvent(
    val type: QueueAddType,
    val count: Int,
    val addedItems: List<MediaItem>,
    val oldPreviewItems: List<MediaItem>,
    val newPreviewItems: List<MediaItem>,
    val oldQueueSize: Int,
    val newQueueSize: Int
)

private fun buildQueuePreviewItems(
    oldState: QueueUiState,
    addedItems: List<MediaItem>,
    type: QueueAddType
): Pair<List<MediaItem>, List<MediaItem>> {
    val oldQueue = oldState.items
    if (oldQueue.isEmpty()) return emptyList<MediaItem>() to emptyList()

    val currentIndex = oldState.currentIndex.coerceIn(0, oldQueue.size - 1)
    val newPreview = addedItems.take(3)

    return when (type) {
        QueueAddType.ADD_TO_END -> {
            val oldPreview = oldQueue.takeLast(4)
            oldPreview to newPreview
        }
        QueueAddType.PLAY_NEXT -> {
            // Show first 4 songs from old queue starting at currentIndex (includes current playing song at index 0)
            val oldPreview = oldQueue.drop(currentIndex).take(4)
            oldPreview to newPreview
        }
    }
}

private fun detectQueueAddition(
    oldState: QueueUiState,
    newState: QueueUiState
): QueueChangeEvent? {
    val oldSize = oldState.items.size
    val newSize = newState.items.size
    if (newSize <= oldSize || oldSize == 0) return null

    val count = newSize - oldSize

    val targetPlayNextIndex = (oldState.currentIndex + 1).coerceIn(0, oldSize)
    val isPlayNext = targetPlayNextIndex < oldSize &&
            newState.items.take(targetPlayNextIndex) == oldState.items.take(targetPlayNextIndex) &&
            newState.items.drop(targetPlayNextIndex + count) == oldState.items.drop(targetPlayNextIndex)

    if (isPlayNext) {
        val addedItems = newState.items.subList(targetPlayNextIndex, targetPlayNextIndex + count)
        val (oldPreview, newPreview) = buildQueuePreviewItems(oldState, addedItems, QueueAddType.PLAY_NEXT)
        return QueueChangeEvent(QueueAddType.PLAY_NEXT, count, addedItems, oldPreview, newPreview, oldSize, newSize)
    }

    val isAddToEnd = newState.items.take(oldSize) == oldState.items
    if (isAddToEnd) {
        val addedItems = newState.items.subList(oldSize, newSize)
        val (oldPreview, newPreview) = buildQueuePreviewItems(oldState, addedItems, QueueAddType.ADD_TO_END)
        return QueueChangeEvent(QueueAddType.ADD_TO_END, count, addedItems, oldPreview, newPreview, oldSize, newSize)
    }

    return null
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingCollapsedView(
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    queueState: QueueUiState,
    actions: PlaybackControls,
    modifier: Modifier = Modifier,
    showRecord: Boolean = true,
    rotation: (() -> Float)? = null,
    textAlpha: () -> Float = { 1f },
    onClick: (() -> Unit)? = null,
    onPositioned: ((Offset) -> Unit)? = null,
    state: NowPlayingScreenState? = null,
) {
    if (playbackState.trackTitle.isEmpty()) return

    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()

    val isExpandedState = state?.let {
        it.anchoredDraggableState.currentValue == DragValue.EXPANDED ||
                it.anchoredDraggableState.targetValue == DragValue.EXPANDED ||
                it.progress > 0.8f
    } ?: false

    val isOverlayActiveState = state?.let {
        it.anchoredDraggableState.targetValue != DragValue.EXPANDED &&
                !isExpandedState
    } ?: true

    var previousQueueState by remember { mutableStateOf(queueState) }
    var queueOverlayEvent by remember { mutableStateOf<QueueChangeEvent?>(null) }
    val queueOverlayAlpha = remember { Animatable(0f) }
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(state) {
        if (state != null) {
            snapshotFlow { queueOverlayAlpha.value }.collect { alpha ->
                state.queueOverlayAlpha = alpha
            }
        }
    }

    LaunchedEffect(isOverlayActiveState, state?.anchoredDraggableState?.targetValue) {
        val target = state?.anchoredDraggableState?.targetValue
        if (!isOverlayActiveState || target == DragValue.EXPANDED) {
            queueOverlayAlpha.snapTo(0f)
            animProgress.snapTo(0f)
            queueOverlayEvent = null
        }
    }

    LaunchedEffect(queueState, isExpandedState) {
        val event = detectQueueAddition(previousQueueState, queueState)
        if (event != null && !isExpandedState) {
            // Force MINI state to COLLAPSED state before playing the animation
            state?.moveToState(DragValue.COLLAPSED)

            queueOverlayEvent = event
            queueOverlayAlpha.snapTo(1f) // Instant popup without fade in
            animProgress.snapTo(0f)

            // Hold for 0.5s before multi-stage motion starts
            delay(500L)

            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )

            // Hold for 0.5s after multi-stage motion finishes
            delay(500L)

            queueOverlayAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = LinearEasing)
            )
            queueOverlayEvent = null
        }
        previousQueueState = queueState
    }

    val internalRotation: () -> Float = rotation ?: run {
        val targetRotation = progressState.positionMs * 0.12f
        val animRotation = animateFloatAsState(
            targetValue = targetRotation,
            animationSpec = tween(durationMillis = 200, easing = LinearEasing),
            label = "mini_vinyl_rotation",
        )
        return@run { animRotation.value }
    }

    val hasPrevPage = remember(queueState.items.size, queueState.currentIndex, playbackState.repeatMode) {
        if (queueState.items.size <= 1) {
            playbackState.repeatMode == Player.REPEAT_MODE_ALL
        } else {
            if (playbackState.repeatMode == Player.REPEAT_MODE_ALL) {
                true
            } else {
                queueState.currentIndex > 0
            }
        }
    }

    val hasNextPage = remember(queueState.items.size, queueState.currentIndex, playbackState.repeatMode) {
        if (queueState.items.size <= 1) {
            playbackState.repeatMode == Player.REPEAT_MODE_ALL
        } else {
            if (playbackState.repeatMode == Player.REPEAT_MODE_ALL) {
                true
            } else {
                queueState.currentIndex in 0 until queueState.items.size - 1
            }
        }
    }

    val prevItem = remember(queueState.items, queueState.currentIndex, hasPrevPage) {
        if (!hasPrevPage || queueState.items.isEmpty()) null
        else {
            val prevIndex = if (queueState.currentIndex > 0) {
                queueState.currentIndex - 1
            } else {
                queueState.items.size - 1
            }
            queueState.items.getOrNull(prevIndex)
        }
    }

    val nextItem = remember(queueState.items, queueState.currentIndex, hasNextPage) {
        if (!hasNextPage || queueState.items.isEmpty()) null
        else {
            val nextIndex = if (queueState.currentIndex in 0 until queueState.items.size - 1) {
                queueState.currentIndex + 1
            } else {
                0
            }
            queueState.items.getOrNull(nextIndex)
        }
    }

    val nextTitle = remember(nextItem) { nextItem?.mediaMetadata?.title?.toString() ?: "" }
    val nextArtist = remember(nextItem) { nextItem?.mediaMetadata?.artist?.toString() ?: "" }
    val nextArtworkUri = remember(nextItem) { nextItem?.mediaMetadata?.artworkUri }

    val prevTitle = remember(prevItem) { prevItem?.mediaMetadata?.title?.toString() ?: "" }
    val prevArtist = remember(prevItem) { prevItem?.mediaMetadata?.artist?.toString() ?: "" }
    val prevArtworkUri = remember(prevItem) { prevItem?.mediaMetadata?.artworkUri }

    var containerWidthPx by remember { mutableFloatStateOf(0f) }

    val currentTrackPageIndex = if (hasPrevPage) 1 else 0
    val totalPageCount = 1 + (if (hasPrevPage) 1 else 0) + (if (hasNextPage) 1 else 0)

    val localPagerState = rememberPagerState(
        initialPage = currentTrackPageIndex,
        pageCount = { totalPageCount }
    )

    val pagerState = state?.pagerState ?: localPagerState

    val localBoundaryOffsetAnimatable = remember { Animatable(0f) }
    val boundaryOffsetAnimatable = state?.boundaryOffsetAnimatable ?: localBoundaryOffsetAnimatable

    if (state == null) {
        LaunchedEffect(queueState.currentIndex, playbackState.trackTitle, hasPrevPage, hasNextPage) {
            if (pagerState.currentPage != currentTrackPageIndex) {
                pagerState.scrollToPage(currentTrackPageIndex)
            }
        }

        var wasUserScrolling by remember { mutableStateOf(false) }

        LaunchedEffect(pagerState.isScrollInProgress) {
            if (pagerState.isScrollInProgress) {
                wasUserScrolling = true
            } else if (boundaryOffsetAnimatable.value != 0f) {
                boundaryOffsetAnimatable.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        stiffness = Spring.StiffnessMediumLow,
                        dampingRatio = Spring.DampingRatioMediumBouncy
                    )
                )
            }
        }

        LaunchedEffect(pagerState.settledPage, currentTrackPageIndex) {
            if (wasUserScrolling) {
                wasUserScrolling = false
                if (pagerState.settledPage < currentTrackPageIndex) {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    actions.onPrevious()
                    if (pagerState.currentPage != currentTrackPageIndex) {
                        pagerState.scrollToPage(currentTrackPageIndex)
                    }
                } else if (pagerState.settledPage > currentTrackPageIndex) {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    actions.onNext()
                    if (pagerState.currentPage != currentTrackPageIndex) {
                        pagerState.scrollToPage(currentTrackPageIndex)
                    }
                }
            }
        }
    }

    val boundaryNestedScrollConnection = remember(hasPrevPage, hasNextPage, totalPageCount, currentTrackPageIndex) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val currentOffset = boundaryOffsetAnimatable.value
                if (currentOffset == 0f) return Offset.Zero

                val deltaX = available.x
                if ((currentOffset > 0f && deltaX < 0f) || (currentOffset < 0f && deltaX > 0f)) {
                    val newOffset = if (currentOffset > 0f) {
                        (currentOffset + deltaX).coerceAtLeast(0f)
                    } else {
                        (currentOffset + deltaX).coerceAtMost(0f)
                    }
                    val consumedX = newOffset - currentOffset
                    coroutineScope.launch {
                        boundaryOffsetAnimatable.snapTo(newOffset)
                    }
                    return Offset(consumedX, 0f)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val deltaX = available.x
                if (deltaX == 0f) return Offset.Zero

                val isAtPrevBoundary = !hasPrevPage && deltaX > 0f && pagerState.currentPage == 0
                val isAtNextBoundary = !hasNextPage && deltaX < 0f && pagerState.currentPage == totalPageCount - 1

                if (isAtPrevBoundary || isAtNextBoundary) {
                    val currentOffset = boundaryOffsetAnimatable.value
                    val newOffset = currentOffset + deltaX
                    coroutineScope.launch {
                        boundaryOffsetAnimatable.snapTo(newOffset)
                    }
                    if (abs(currentOffset) < 15f && abs(newOffset) >= 15f) {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    }
                    return Offset(deltaX, 0f)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (boundaryOffsetAnimatable.value != 0f) {
                    boundaryOffsetAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            stiffness = Spring.StiffnessMediumLow,
                            dampingRatio = Spring.DampingRatioMediumBouncy
                        )
                    )
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (boundaryOffsetAnimatable.value != 0f) {
                    boundaryOffsetAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            stiffness = Spring.StiffnessMediumLow,
                            dampingRatio = Spring.DampingRatioMediumBouncy
                        )
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val rawBoundaryOffset = boundaryOffsetAnimatable.value
    val width = if (containerWidthPx > 0f) containerWidthPx else 400f
    val effectiveBoundaryOffset = calculateEffectiveOffset(
        rawOffset = rawBoundaryOffset,
        width = width,
        hasPrevious = playbackState.hasPrevious,
        hasNext = playbackState.hasNext
    )

    val isStretchingNext = effectiveBoundaryOffset < 0f && !playbackState.hasNext
    val isStretchingPrev = effectiveBoundaryOffset > 0f && !playbackState.hasPrevious

    val stretchFactor = if (isStretchingNext || isStretchingPrev) {
        (abs(effectiveBoundaryOffset) / width).coerceIn(0f, 0.4f)
    } else 0f

    val currentScaleX = 1f + stretchFactor * 0.6f
    val currentTransformOrigin = when {
        isStretchingNext -> TransformOrigin(1f, 0.5f)
        isStretchingPrev -> TransformOrigin(0f, 0.5f)
        else -> TransformOrigin.Center
    }

    val currentOverlayAlpha = queueOverlayAlpha.value
    val currentOverlayEvent = queueOverlayEvent

    Surface(
        modifier = modifier
            .zIndex(if (currentOverlayAlpha > 0f) 100f else 0f)
            .fillMaxWidth()
            .height(72.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        color = Color.Transparent,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .clipToBounds()
        ) {
            @Suppress("DEPRECATION")
            CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(boundaryNestedScrollConnection)
                        .graphicsLayer {
                            translationX = effectiveBoundaryOffset
                            scaleX = currentScaleX
                            transformOrigin = currentTransformOrigin
                        }
                ) { page ->
                    val (title, artist, artworkUri) = when {
                        page == currentTrackPageIndex -> Triple(playbackState.trackTitle, playbackState.artist, playbackState.artworkUri)
                        page < currentTrackPageIndex -> Triple(prevTitle, prevArtist, prevArtworkUri)
                        else -> Triple(nextTitle, nextArtist, nextArtworkUri)
                    }

                    NowPlayingCollapsedItemContent(
                        title = title,
                        artist = artist,
                        artworkUri = artworkUri,
                        showRecord = showRecord,
                        rotation = internalRotation,
                        textAlpha = textAlpha,
                        onPositioned = if (page == currentTrackPageIndex) onPositioned else null
                    )
                }
            }

            // Bottom Progress Bar (Stationary)
            val progress = if (progressState.durationMs > 0) progressState.positionMs.toFloat() / progressState.durationMs else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .align(Alignment.BottomCenter)
                    .height(2.dp)
                    .graphicsLayer { alpha = textAlpha() },
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round
            )

            // Queue Event Notification Overlay
            if (currentOverlayAlpha > 0f && currentOverlayEvent != null) {
                val overlayBgColor = state?.displayedColorState
                    ?: state?.targetBgColor
                    ?: MaterialTheme.colorScheme.surface

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(100f)
                        .graphicsLayer { alpha = currentOverlayAlpha }
                        .background(overlayBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    QueueJoiningArtworkPreview(
                        event = currentOverlayEvent,
                        animProgress = animProgress.value,
                        overlayBgColor = overlayBgColor
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueJoiningArtworkPreview(
    event: QueueChangeEvent,
    animProgress: Float,
    overlayBgColor: Color,
    avatarSize: Dp = 48.dp,
    overlapOffset: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val oldItems = event.oldPreviewItems
    val newItems = event.newPreviewItems
    val isAddToEnd = event.type == QueueAddType.ADD_TO_END

    if (oldItems.isEmpty() && newItems.isEmpty()) return

    // Multi-phase progress drivers:
    // Phase 1 (0.00..0.35): Slide current stack to open gap
    // Phase 2 (0.25..0.65): Spawn new stack (scale 0.4 -> 1.0, alpha 0 -> 1)
    // Phase 3 (0.60..1.00): Slide current stack to join position
    val phase1Split = (animProgress / 0.35f).coerceIn(0f, 1f)
    val phase2Spawn = ((animProgress - 0.25f) / 0.40f).coerceIn(0f, 1f)
    val phase3Join = ((animProgress - 0.60f) / 0.40f).coerceIn(0f, 1f)

    val density = LocalDensity.current
    val avatarSizePx = with(density) { avatarSize.toPx() }
    val overlapOffsetPx = with(density) { overlapOffset.toPx() }

    val dynamicDisplacementDp = when (newItems.size.coerceIn(1, 3)) {
        3 -> 120.dp
        2 -> 72.dp
        else -> 48.dp
    }
    val splitDisplacementPx = with(density) { dynamicDisplacementDp.toPx() }

    data class AvatarRenderData(
        val mediaItem: MediaItem,
        val currentOffsetX: Float,
        val currentScale: Float,
        val currentAlpha: Float,
        val zIndexVal: Float
    )

    val renderList = mutableListOf<AvatarRenderData>()

    val alignment = if (isAddToEnd) Alignment.CenterEnd else Alignment.CenterStart
    val paddingModifier = if (isAddToEnd) Modifier.padding(end = 8.dp) else Modifier.padding(start = 8.dp)

    if (isAddToEnd) {
        // === ADD TO QUEUE (Aligned to Right) ===
        val totalCount = oldItems.size + newItems.size
        val totalJoinedWidthPx = avatarSizePx + (totalCount - 1).coerceAtLeast(0) * overlapOffsetPx
        val oldWidthPx = avatarSizePx + (oldItems.size - 1).coerceAtLeast(0) * overlapOffsetPx

        // 1. Old Items
        oldItems.forEachIndexed { index, mediaItem ->
            val globalIndex = index
            val startX = -oldWidthPx + avatarSizePx + index * overlapOffsetPx
            val splitX = startX - splitDisplacementPx
            val joinedX = -totalJoinedWidthPx + avatarSizePx + globalIndex * overlapOffsetPx

            val posX = lerp(lerp(startX, splitX, phase1Split), joinedX, phase3Join)

            // Gradient applies across preceding old items; LAST SONG of old queue is 100% OPAQUE
            val itemAlpha = if (index == oldItems.size - 1) {
                1.0f // Last song is strictly opaque
            } else if (oldItems.size > 1) {
                val progress = index.toFloat() / (oldItems.size - 1).toFloat()
                0.3f + progress * 0.5f
            } else {
                1.0f
            }

            renderList.add(
                AvatarRenderData(
                    mediaItem = mediaItem,
                    currentOffsetX = posX,
                    currentScale = 1f,
                    currentAlpha = itemAlpha,
                    zIndexVal = (globalIndex + 1).toFloat()
                )
            )
        }

        // 2. New Items (All 100% Opaque when spawned!)
        newItems.forEachIndexed { index, mediaItem ->
            val globalIndex = oldItems.size + index
            val joinedX = -totalJoinedWidthPx + avatarSizePx + globalIndex * overlapOffsetPx

            val currentScale = 0.4f + phase2Spawn * 0.6f
            val currentAlpha = phase2Spawn * 1.0f // Fully opaque on spawn

            renderList.add(
                AvatarRenderData(
                    mediaItem = mediaItem,
                    currentOffsetX = joinedX,
                    currentScale = currentScale,
                    currentAlpha = currentAlpha,
                    zIndexVal = (globalIndex + 1).toFloat()
                )
            )
        }
    } else {
        // === PLAY NEXT (Aligned to Left) ===
        val currentSong = oldItems.firstOrNull()
        val restOldItems = if (oldItems.size > 1) oldItems.drop(1) else emptyList()

        // 1. Current Song (index 0 - FIRST SONG IS STRICTLY OPAQUE & ANCHORED AT 0.dp ON LEFT!)
        if (currentSong != null) {
            renderList.add(
                AvatarRenderData(
                    mediaItem = currentSong,
                    currentOffsetX = 0f, // Fixed position on left
                    currentScale = 1f,
                    currentAlpha = 1.0f, // First song is strictly opaque
                    zIndexVal = 100f     // Slides ABOVE new stack
                )
            )
        }

        // 2. New Items (All 100% Opaque when spawned!)
        newItems.forEachIndexed { index, mediaItem ->
            val globalIndex = 1 + index
            val joinedX = globalIndex * overlapOffsetPx

            val currentScale = 0.4f + phase2Spawn * 0.6f
            val currentAlpha = phase2Spawn * 1.0f // Fully opaque on spawn

            renderList.add(
                AvatarRenderData(
                    mediaItem = mediaItem,
                    currentOffsetX = joinedX,
                    currentScale = currentScale,
                    currentAlpha = currentAlpha,
                    zIndexVal = (50 - index).toFloat()
                )
            )
        }

        // 3. Rest of Old Queue (indices 1 + N_new .. end - Gradient applied here)
        restOldItems.forEachIndexed { index, mediaItem ->
            val globalIndex = 1 + newItems.size + index
            val oldLocalIndex = 1 + index
            val startX = oldLocalIndex * overlapOffsetPx
            val splitX = startX + splitDisplacementPx
            val joinedX = globalIndex * overlapOffsetPx

            val posX = lerp(lerp(startX, splitX, phase1Split), joinedX, phase3Join)

            val itemAlpha = if (restOldItems.size > 1) {
                val progress = index.toFloat() / (restOldItems.size - 1).toFloat()
                0.8f - progress * 0.5f
            } else {
                0.5f
            }

            renderList.add(
                AvatarRenderData(
                    mediaItem = mediaItem,
                    currentOffsetX = posX,
                    currentScale = 1f,
                    currentAlpha = itemAlpha,
                    zIndexVal = (10 - index).toFloat() // Slides BELOW new stack
                )
            )
        }
    }

    val currentQueueCount = if (animProgress >= 0.60f) event.newQueueSize else event.oldQueueSize

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Preview Stack
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(paddingModifier),
            contentAlignment = alignment
        ) {
            renderList.forEach { avatar ->
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = avatar.currentOffsetX
                            scaleX = avatar.currentScale
                            scaleY = avatar.currentScale
                            alpha = avatar.currentAlpha
                        }
                        .size(avatarSize)
                        .zIndex(avatar.zIndexVal)
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = avatar.currentAlpha),
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    val artworkUri = avatar.mediaItem.mediaMetadata.artworkUri
                    if (artworkUri != null) {
                        val musicPlaceholder = rememberVectorPainter(Icons.Default.MusicNote)
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(artworkUri)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            error = musicPlaceholder,
                            placeholder = musicPlaceholder,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Rolling Queue Size Counter
        val numberAlignment = if (isAddToEnd) Alignment.CenterStart else Alignment.CenterEnd
        val numberPadding = if (isAddToEnd) Modifier.padding(start = 8.dp) else Modifier.padding(end = 8.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(numberPadding),
            contentAlignment = numberAlignment
        ) {
            Box(
                modifier = Modifier
                    .zIndex(200f)
                    .drawBehind {
                        val radius = maxOf(size.width, size.height) / 1.2f
                        drawRect(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to overlayBgColor,
                                    0.4f to overlayBgColor,
                                    1.0f to overlayBgColor.copy(alpha = 0f)
                                ),
                                center = center,
                                radius = radius
                            )
                        )
                    }
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                RollingNumberText(
                    count = currentQueueCount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

@Composable
private fun NowPlayingCollapsedItemContent(
    title: String,
    artist: String,
    artworkUri: Uri?,
    showRecord: Boolean,
    rotation: () -> Float,
    textAlpha: () -> Float,
    modifier: Modifier = Modifier,
    onPositioned: ((Offset) -> Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 28.dp, end = 72.dp)
                .graphicsLayer { alpha = textAlpha() },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            val displayArtist = remember(artist, title) {
                collectArtistNames(artist, title).joinArtistsForDisplay()
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.basicMarquee()
            )
            Text(
                text = displayArtist,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Vinyl Record on the right side (constant 56.dp x 56.dp size)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(56.dp)
                .alpha(if (showRecord) 1f else 0f)
                .graphicsLayer { rotationZ = rotation() % 360f }
                .clip(CircleShape)
                .then(
                    if (onPositioned != null) {
                        Modifier.onGloballyPositioned { coords ->
                            onPositioned.invoke(coords.positionInRoot())
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (artworkUri != null) {
                val musicPlaceholder = rememberVectorPainter(Icons.Default.MusicNote)
                AsyncImage(
                    model = artworkUri,
                    contentDescription = null,
                    error = musicPlaceholder,
                    placeholder = musicPlaceholder,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Album Artwork Fallback",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

private fun calculateEffectiveOffset(
    rawOffset: Float,
    width: Float,
    hasPrevious: Boolean,
    hasNext: Boolean
): Float {
    if (width <= 0f) return rawOffset
    return when {
        rawOffset < 0f && !hasNext -> {
            -rubberBandDistance(-rawOffset, width)
        }
        rawOffset > 0f && !hasPrevious -> {
            rubberBandDistance(rawOffset, width)
        }
        else -> rawOffset
    }
}

private fun rubberBandDistance(distance: Float, maxDistance: Float): Float {
    if (distance <= 0f || maxDistance <= 0f) return 0f
    val limit = maxDistance * 0.4f
    return limit * (1f - (1f / (1f + distance * 0.55f / limit)))
}
