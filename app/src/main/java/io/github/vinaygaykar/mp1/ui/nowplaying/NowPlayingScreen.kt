package io.github.vinaygaykar.mp1.ui.nowplaying

import android.annotation.SuppressLint
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOn
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.media3.common.Player
import coil.compose.AsyncImage
import io.github.vinaygaykar.mp1.domain.models.VisualizerState
import io.github.vinaygaykar.mp1.playback.LyricsControls
import io.github.vinaygaykar.mp1.playback.LyricsUiState
import io.github.vinaygaykar.mp1.playback.PlaybackControls
import io.github.vinaygaykar.mp1.playback.PlaybackProgressState
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.QueueControls
import io.github.vinaygaykar.mp1.playback.QueueUiState
import io.github.vinaygaykar.mp1.playback.session.PlaybackSessionContract
import io.github.vinaygaykar.mp1.ui.components.AutoResizedText
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.library.DragValue
import io.github.vinaygaykar.mp1.ui.library.calculateAngle
import io.github.vinaygaykar.mp1.ui.library.formatTime
import io.github.vinaygaykar.mp1.utils.AudioEnergyExtractor
import io.github.vinaygaykar.mp1.utils.collectArtistNames
import io.github.vinaygaykar.mp1.utils.joinArtistsForDisplay
import kotlin.math.abs
import kotlin.math.roundToInt

@SuppressLint("DiscouragedApi", "InternalInsetResource")
@Composable
fun NowPlayingScreen(
    modifier: Modifier = Modifier,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    queueState: QueueUiState,
    lyricsState: LyricsUiState = LyricsUiState.None,
    playbackControls: PlaybackControls,
    queueControls: QueueControls,
    lyricsControls: LyricsControls,
    onProgressUpdate: (Float) -> Unit,
    visualizerState: VisualizerState = VisualizerState.None,
    peekHeight: Dp = 72.dp,
    bottomOffset: Dp = 0.dp,
    initialExpanded: Boolean = false,
    bulgeTrigger: Long = 0L,
    isCollapsedOnScroll: Boolean = false,
    targetState: DragValue? = null,
    onAlbumClick: (String) -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    onMiniPlayerPositioned: ((Offset) -> Unit)? = null
) {
    if (playbackState.trackTitle.isEmpty()) return

    val density = LocalDensity.current
    val context = LocalContext.current

    val currentPlaybackControls by rememberUpdatedState(playbackControls)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenHeight = this.maxHeight
        val screenWidth = this.maxWidth

        val peekHeightPx = with(density) { peekHeight.toPx() }
        val screenHeightPx = with(density) { screenHeight.toPx() }
        val bottomOffsetPx = with(density) { bottomOffset.toPx() }
        val floatOffsetPx = with(density) { 16.dp.toPx() }
        val navBarResourceHeight = remember(context) {
            val resId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
            if (resId > 0) context.resources.getDimensionPixelSize(resId) else 0
        }
        val composeNavBarBottom = WindowInsets.navigationBars.getBottom(density)
        val navBarBottomPx = maxOf(composeNavBarBottom, navBarResourceHeight).toFloat()
        val totalBottomGapPx = bottomOffsetPx + floatOffsetPx + navBarBottomPx

        val state = rememberNowPlayingScreenState(
            playbackState = playbackState,
            queueState = queueState,
            playbackControls = playbackControls,
            peekHeight = peekHeight,
            screenHeightPx = screenHeightPx,
            totalBottomGapPx = totalBottomGapPx,
            initialExpanded = initialExpanded,
            bulgeTrigger = bulgeTrigger,
            isCollapsedOnScroll = isCollapsedOnScroll
        )

        LaunchedEffect(targetState) {
            targetState?.let { state.moveToState(it) }
        }

        val isBackHandlerEnabled = state.showArtistsDialog ||
                state.lyricsProgress > 0f ||
                state.showLyrics ||
                state.showQueue ||
                state.queueProgress > 0f ||
                state.anchoredDraggableState.currentValue != DragValue.COLLAPSED ||
                state.anchoredDraggableState.targetValue != DragValue.COLLAPSED ||
                state.progress > 0.01f

        BackHandler(
            enabled = isBackHandlerEnabled
        ) {
            if (state.showArtistsDialog) {
                state.showArtistsDialog = false
            } else if (state.lyricsProgress > 0f || state.showLyrics) {
                state.collapseLyrics()
            } else if (state.queueProgress > 0f || state.showQueue) {
                state.collapseQueue()
            } else {
                state.collapse()
            }
        }

        LaunchedEffect(state.progress) {
            onProgressUpdate(state.progress)
        }

        val isPlayerVisible = state.progress > 0.8f && state.isScreenActive
        val activeSongId = remember(queueState.items, queueState.currentIndex) {
            if (queueState.currentIndex in queueState.items.indices) {
                queueState.items[queueState.currentIndex].mediaId
            } else {
                "${queueState.currentIndex}_${playbackState.trackTitle}"
            }
        }

        LaunchedEffect(activeSongId, isPlayerVisible, playbackState.playbackWave) {
            currentPlaybackControls.onUpdateVisualizerVisibility(isPlayerVisible)
        }

        val horizontalPadding = lerp(20.dp, 0.dp, state.progress)

        val collapsedPillWidth = minOf(screenWidth, screenHeight)
        val collapsedStartPadding = screenWidth - collapsedPillWidth + 20.dp

        val rawStartPadding = lerp(screenWidth - 92.dp, collapsedStartPadding, state.effectiveExpandProgress)
        val rawEndPadding = 20.dp

        val startPadding = lerp(rawStartPadding, 0.dp, state.progress)
        val endPadding = lerp(rawEndPadding, 0.dp, state.progress)

        val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

        val rightPaneWidth = if (isWideWindow) 64.dp else 0.dp
        val availableWidth = if (isWideWindow) screenWidth - rightPaneWidth else screenWidth
        val leftPaneWidth = if (isWideWindow) availableWidth * 0.5f else screenWidth

        val cornerRadius = lerp(50.dp, 0.dp, state.progress)
        val sheetShadowElevation = lerp(8.dp, 0.dp, state.progress)

        val targetRecordSize = when {
            isWideWindow -> min(screenHeight * 0.72f, leftPaneWidth * 0.85f)
            isCompactHeight -> min(screenWidth * 0.85f, 260.dp)
            else -> screenWidth * 0.85f
        }
        val recordSize = lerp(56.dp, targetRecordSize, state.progress)
        val artworkSize = lerp(56.dp, min(210.dp, recordSize * 0.6f), state.progress)

        val targetRecordX = when {
            isWideWindow -> leftPaneWidth + (leftPaneWidth - targetRecordSize) / 2
            else -> (screenWidth - targetRecordSize) / 2 - horizontalPadding
        }
        val recordX = lerp(screenWidth - recordSize - 8.dp - endPadding, targetRecordX, state.progress)

        val targetRecordY = when {
            isWideWindow -> (screenHeight - targetRecordSize) / 2
            isCompactHeight -> 140.dp
            else -> screenHeight * 0.44f
        }
        val recordY = lerp(8.dp, targetRecordY, state.progress)

        val overlayAlpha by animateFloatAsState(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 400),
            label = "overlay_alpha"
        )

        val scrubFactor by animateFloatAsState(
            targetValue = if (state.isDraggingScrub) 1f else 0f,
            animationSpec = tween(400),
            label = "scrub_factor"
        )

        val rowWidthFraction by animateFloatAsState(
            targetValue = 0.9f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "row_width_fraction"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(lerp(peekHeight, screenHeight, state.progress))
                .offset { IntOffset(0, state.dragOffset.roundToInt()) }
                .padding(start = startPadding, end = endPadding)
                .anchoredDraggable(state.anchoredDraggableState, Orientation.Vertical)
        ) {
            NowPlayingScreenBackground(
                state = state,
                startPadding = startPadding,
                recordX = recordX,
                recordY = recordY,
                recordSize = recordSize,
                cornerRadius = cornerRadius,
                sheetShadowElevation = sheetShadowElevation
            ) {
                val controlsAlpha = ((state.progress - 0.8f) / 0.2f).coerceIn(0f, 1f)
                val expandedAlpha = ((state.progress - 0.8f) / 0.2f).coerceIn(0f, 1f)

                when {
                    isWideWindow -> {
                        NowPlayingLandscapeContent(
                            state = state,
                            playbackState = playbackState,
                            progressState = progressState,
                            queueState = queueState,
                            lyricsState = lyricsState,
                            playbackControls = playbackControls,
                            queueControls = queueControls,
                            lyricsControls = lyricsControls,
                            visualizerState = visualizerState,
                            recordSize = recordSize,
                            artworkSize = artworkSize,
                            startPadding = startPadding,
                            endPadding = endPadding,
                            recordX = recordX,
                            recordY = recordY,
                            screenWidth = screenWidth,
                            leftPaneWidth = leftPaneWidth,
                            peekHeight = peekHeight,
                            overlayAlpha = overlayAlpha,
                            scrubFactor = scrubFactor,
                            controlsAlpha = controlsAlpha,
                            expandedAlpha = expandedAlpha,
                            onAlbumClick = onAlbumClick,
                            onArtistClick = onArtistClick,
                            onMiniPlayerPositioned = onMiniPlayerPositioned
                        )
                    }
                    isCompactHeight -> {
                        NowPlayingCompactContent(
                            state = state,
                            playbackState = playbackState,
                            progressState = progressState,
                            queueState = queueState,
                            lyricsState = lyricsState,
                            playbackControls = playbackControls,
                            queueControls = queueControls,
                            lyricsControls = lyricsControls,
                            recordSize = recordSize,
                            artworkSize = artworkSize,
                            startPadding = startPadding,
                            endPadding = endPadding,
                            recordX = recordX,
                            recordY = recordY,
                            screenWidth = screenWidth,
                            peekHeight = peekHeight,
                            overlayAlpha = overlayAlpha,
                            controlsAlpha = controlsAlpha,
                            expandedAlpha = expandedAlpha,
                            onArtistClick = onArtistClick,
                            onMiniPlayerPositioned = onMiniPlayerPositioned
                        )
                    }
                    else -> {
                        NowPlayingPortraitContent(
                            state = state,
                            playbackState = playbackState,
                            progressState = progressState,
                            queueState = queueState,
                            lyricsState = lyricsState,
                            playbackControls = playbackControls,
                            queueControls = queueControls,
                            lyricsControls = lyricsControls,
                            visualizerState = visualizerState,
                            recordSize = recordSize,
                            artworkSize = artworkSize,
                            startPadding = startPadding,
                            endPadding = endPadding,
                            recordX = recordX,
                            recordY = recordY,
                            screenWidth = screenWidth,
                            peekHeight = peekHeight,
                            rowWidthFraction = rowWidthFraction,
                            overlayAlpha = overlayAlpha,
                            scrubFactor = scrubFactor,
                            controlsAlpha = controlsAlpha,
                            expandedAlpha = expandedAlpha,
                            onAlbumClick = onAlbumClick,
                            onArtistClick = onArtistClick,
                            onMiniPlayerPositioned = onMiniPlayerPositioned
                        )
                    }
                }
            }
        }
    }
}



@Composable
private fun NowPlayingCompactContent(
    state: NowPlayingScreenState,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    queueState: QueueUiState,
    lyricsState: LyricsUiState,
    playbackControls: PlaybackControls,
    queueControls: QueueControls,
    lyricsControls: LyricsControls,
    recordSize: Dp,
    artworkSize: Dp,
    startPadding: Dp,
    endPadding: Dp,
    recordX: Dp,
    recordY: Dp,
    screenWidth: Dp,
    peekHeight: Dp,
    overlayAlpha: Float,
    controlsAlpha: Float,
    expandedAlpha: Float,
    onMiniPlayerPositioned: ((Offset) -> Unit)?,
    onArtistClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(state.progress, state.showQueue, state.showLyrics, state.showArtistsDialog, state.totalRange) {
                if (state.progress > 0.8f && !state.showQueue && !state.showLyrics && !state.showArtistsDialog) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            val currentPlayerOffset = try {
                                state.anchoredDraggableState.requireOffset()
                            } catch (_: Exception) { 0f }
                            if (dragAmount > 0f) {
                                if (currentPlayerOffset < state.totalRange) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtMost(state.totalRange)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            } else if (dragAmount < 0f) {
                                if (currentPlayerOffset > 0f) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtLeast(0f)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            }
                        },
                        onDragEnd = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        },
                        onDragCancel = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        }
                    )
                }
            }
    ) {
        if (state.progress > 0.8f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .displayCutoutPadding()
                    .statusBarsPadding()
                    .alpha(expandedAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top drag handle bar
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 8.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )

                // 1. Show action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NowPlayingActionRow(
                        repeatMode = playbackState.repeatMode,
                        onLyricsClick = { state.showLyrics = true },
                        onRepeatToggle = { playbackControls.onRepeatToggle() },
                        onQueueClick = { state.showQueue = true },
                        isCompact = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Show track title and artists (no album title) both 1 liner, track title will marquee and artists text will overflow with ellipses
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    val displayArtist = remember(playbackState.artist, playbackState.trackTitle) {
                        collectArtistNames(playbackState.artist, playbackState.trackTitle).joinArtistsForDisplay()
                    }

                    Text(
                        text = playbackState.trackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee()
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = displayArtist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { state.showArtistsDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Show song time stamp (no wave only text) current time/total time
                if (state.progress > 0.8f) {
                    val displayPosition = if (state.isDraggingScrub) state.draggedPosition else progressState.positionMs
                    val formattedPosition = formatTime(displayPosition)
                    val formattedDuration = formatTime(progressState.durationMs)

                    Text(
                        text = "$formattedPosition / $formattedDuration",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .alpha(controlsAlpha)
                    )
                }
            }
        }

        // Collapsed View Content
        if (state.progress < 0.8f) {
            val miniPlayerAlpha = ((0.8f - state.progress) / 0.8f).coerceIn(0f, 1f)
            val isMiniState = state.effectiveExpandProgress == 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(peekHeight)
                    .alpha(miniPlayerAlpha)
                    .clickable {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    }
            ) {
                NowPlayingCollapsedView(
                    playbackState = playbackState,
                    progressState = progressState,
                    queueState = queueState,
                    actions = playbackControls,
                    showRecord = false,
                    rotation = { state.visualRotation },
                    textAlpha = { ((state.effectiveExpandProgress - 0.15f) / 0.85f).coerceIn(0f, 1f) * state.effectiveTextAlpha },
                    onClick = {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    },
                    state = state
                )
            }
        }

        // 4. Show vinyl record, but only 50% rest is off screen below
        NowPlayingVinylPager(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            playbackControls = playbackControls,
            recordSize = recordSize,
            artworkSize = artworkSize,
            startPadding = startPadding,
            endPadding = endPadding,
            recordX = recordX,
            recordY = recordY,
            screenWidth = screenWidth,
            overlayAlpha = overlayAlpha,
            onMiniPlayerPositioned = onMiniPlayerPositioned
        )

        // Overlays
        NowPlayingOverlays(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            queueState = queueState,
            lyricsState = lyricsState,
            playbackControls = playbackControls,
            queueControls = queueControls,
            lyricsControls = lyricsControls,
            onArtistClick = onArtistClick
        )
    }
}

// TODO: move somewhere else
private fun calculateEnergy(
    visualizerState: VisualizerState,
    displayPosition: Long
): Pair<Float?, Float> {
    return if (visualizerState is VisualizerState.Energy) {
        val curve = visualizerState.curve
        val bucketIndex = (displayPosition / AudioEnergyExtractor.ENERGY_INTERVAL_MS).toInt()
        if (bucketIndex in curve.indices) {
            val curr = curve[bucketIndex]
            val prev = if (bucketIndex > 0) curve[bucketIndex - 1] else curr
            val delta = abs(curr - prev)
            (curr as Float?) to delta
        } else {
            null to 0f
        }
    } else {
        null to 0f
    }
}

@Composable
private fun NowPlayingPortraitContent(
    state: NowPlayingScreenState,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    queueState: QueueUiState,
    lyricsState: LyricsUiState,
    playbackControls: PlaybackControls,
    queueControls: QueueControls,
    lyricsControls: LyricsControls,
    visualizerState: VisualizerState,
    recordSize: Dp,
    artworkSize: Dp,
    startPadding: Dp,
    endPadding: Dp,
    recordX: Dp,
    recordY: Dp,
    screenWidth: Dp,
    peekHeight: Dp,
    rowWidthFraction: Float,
    overlayAlpha: Float,
    scrubFactor: Float,
    controlsAlpha: Float,
    expandedAlpha: Float,
    onAlbumClick: (String) -> Unit = {},
    onMiniPlayerPositioned: ((Offset) -> Unit)?,
    onArtistClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(state.progress, state.showQueue, state.showLyrics, state.showArtistsDialog, state.totalRange) {
                if (state.progress > 0.8f && !state.showQueue && !state.showLyrics && !state.showArtistsDialog) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            val currentPlayerOffset = try {
                                state.anchoredDraggableState.requireOffset()
                            } catch (_: Exception) { 0f }
                            if (dragAmount > 0f) {
                                if (currentPlayerOffset < state.totalRange) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtMost(state.totalRange)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            } else if (dragAmount < 0f) {
                                if (currentPlayerOffset > 0f) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtLeast(0f)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            }
                        },
                        onDragEnd = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        },
                        onDragCancel = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        }
                    )
                }
            }
    ) {
        // Handle Bar & Track Content
        if (state.progress > 0.8f) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .displayCutoutPadding()
                    .statusBarsPadding()
                    .alpha(expandedAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top drag handle bar
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 12.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )

                NowPlayingTrackInfo(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    playbackState = playbackState,
                    queueState = queueState,
                    pagerState = state.pagerState,
                    onAlbumClick = { albumId ->
                        state.collapse()
                        onAlbumClick(albumId)
                    },
                    onArtistClick = {
                        state.showArtistsDialog = true
                    }
                )
            }
        }

        // Collapsed View Content
        if (state.progress < 0.8f) {
            val miniPlayerAlpha = ((0.8f - state.progress) / 0.8f).coerceIn(0f, 1f)
            val isMiniState = state.effectiveExpandProgress == 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(peekHeight)
                    .alpha(miniPlayerAlpha)
                    .clickable {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    }
            ) {
                NowPlayingCollapsedView(
                    playbackState = playbackState,
                    progressState = progressState,
                    queueState = queueState,
                    actions = playbackControls,
                    showRecord = false,
                    rotation = { state.visualRotation },
                    textAlpha = { ((state.effectiveExpandProgress - 0.15f) / 0.85f).coerceIn(0f, 1f) * state.effectiveTextAlpha },
                    onClick = {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    },
                    state = state
                )
            }
        }

        // Waveform / Timestamp Bar
        if (state.progress > 0.8f) {
            val displayPosition = if (state.isDraggingScrub) state.draggedPosition else progressState.positionMs
            val (currentEnergy, currentEnergyDelta) = calculateEnergy(visualizerState, displayPosition)
            PlayerTimestampBar(
                displayPositionMs = displayPosition,
                durationMs = progressState.durationMs,
                isPlaying = playbackState.isPlaying,
                scrubFactor = scrubFactor,
                rowWidthFraction = rowWidthFraction,
                recordY = recordY,
                progress = controlsAlpha,
                energy = currentEnergy,
                energyDelta = currentEnergyDelta,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // Vinyl Record Pager
        NowPlayingVinylPager(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            playbackControls = playbackControls,
            recordSize = recordSize,
            artworkSize = artworkSize,
            startPadding = startPadding,
            endPadding = endPadding,
            recordX = recordX,
            recordY = recordY,
            screenWidth = screenWidth,
            overlayAlpha = overlayAlpha,
            onMiniPlayerPositioned = onMiniPlayerPositioned
        )

        // Action Buttons
        NowPlayingActionButtons(
            state = state,
            playbackState = playbackState,
            playbackControls = playbackControls,
            isLandscape = false
        )

        // Overlays
        NowPlayingOverlays(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            queueState = queueState,
            lyricsState = lyricsState,
            playbackControls = playbackControls,
            queueControls = queueControls,
            lyricsControls = lyricsControls,
            onArtistClick = onArtistClick
        )
    }
}

@Composable
private fun NowPlayingLandscapeContent(
    state: NowPlayingScreenState,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    queueState: QueueUiState,
    lyricsState: LyricsUiState,
    playbackControls: PlaybackControls,
    queueControls: QueueControls,
    lyricsControls: LyricsControls,
    visualizerState: VisualizerState,
    recordSize: Dp,
    artworkSize: Dp,
    startPadding: Dp,
    endPadding: Dp,
    recordX: Dp,
    recordY: Dp,
    screenWidth: Dp,
    leftPaneWidth: Dp,
    peekHeight: Dp,
    overlayAlpha: Float,
    scrubFactor: Float,
    controlsAlpha: Float,
    expandedAlpha: Float,
    onAlbumClick: (String) -> Unit = {},
    onMiniPlayerPositioned: ((Offset) -> Unit)?,
    onArtistClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(state.progress, state.showQueue, state.showLyrics, state.showArtistsDialog, state.totalRange) {
                if (state.progress > 0.8f && !state.showQueue && !state.showLyrics && !state.showArtistsDialog) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            val currentPlayerOffset = try {
                                state.anchoredDraggableState.requireOffset()
                            } catch (_: Exception) { 0f }
                            if (dragAmount > 0f) {
                                if (currentPlayerOffset < state.totalRange) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtMost(state.totalRange)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            } else if (dragAmount < 0f) {
                                if (currentPlayerOffset > 0f) {
                                    val newOffset = (currentPlayerOffset + dragAmount).coerceAtLeast(0f)
                                    state.anchoredDraggableState.dispatchRawDelta(newOffset - currentPlayerOffset)
                                    change.consume()
                                }
                            }
                        },
                        onDragEnd = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        },
                        onDragCancel = {
                            val currentPlayerOffset = try { state.anchoredDraggableState.requireOffset() } catch (_: Exception) { 0f }
                            if (currentPlayerOffset > 0f) {
                                if (currentPlayerOffset > state.totalRange * 0.4f) state.collapse() else state.expand()
                            }
                        }
                    )
                }
            }
    ) {
        // Left Pane Column (Track Content & Waveform)
        if (state.progress > 0.8f) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(leftPaneWidth)
                    .padding(top = 16.dp)
                    .displayCutoutPadding()
                    .statusBarsPadding()
                    .alpha(expandedAlpha)
            ) {
                NowPlayingTrackInfo(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    playbackState = playbackState,
                    queueState = queueState,
                    pagerState = state.pagerState,
                    titleMaxLines = 1,
                    onAlbumClick = { albumId ->
                        state.collapse()
                        onAlbumClick(albumId)
                    },
                    onArtistClick = {
                        state.showArtistsDialog = true
                    }
                )

                if (state.progress > 0.8f) {
                    val displayPosition = if (state.isDraggingScrub) state.draggedPosition else progressState.positionMs
                    val (currentEnergy, currentEnergyDelta) = calculateEnergy(visualizerState, displayPosition)
                    val landscapeWaveCycles = remember(currentEnergy) {
                        val energyVal = (currentEnergy ?: 0.2f).coerceIn(0f, 1f)
                        val energyForCycles = ((energyVal - 0.6f) / 0.4f).coerceIn(0f, 1f)
                        5.0f + (energyForCycles * 3.0f)
                    }
                    PlayerTimestampBar(
                        displayPositionMs = displayPosition,
                        durationMs = progressState.durationMs,
                        isPlaying = playbackState.isPlaying,
                        scrubFactor = scrubFactor,
                        rowWidthFraction = 1f,
                        recordY = null,
                        progress = controlsAlpha,
                        energy = currentEnergy,
                        energyDelta = currentEnergyDelta,
                        waveCycles = landscapeWaveCycles,
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }

        // Collapsed View Content
        if (state.progress < 0.8f) {
            val miniPlayerAlpha = ((0.8f - state.progress) / 0.8f).coerceIn(0f, 1f)
            val isMiniState = state.effectiveExpandProgress == 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(peekHeight)
                    .alpha(miniPlayerAlpha)
                    .clickable {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    }
            ) {
                NowPlayingCollapsedView(
                    playbackState = playbackState,
                    progressState = progressState,
                    queueState = queueState,
                    actions = playbackControls,
                    showRecord = false,
                    rotation = { state.visualRotation },
                    textAlpha = { ((state.effectiveExpandProgress - 0.15f) / 0.85f).coerceIn(0f, 1f) * state.effectiveTextAlpha },
                    onClick = {
                        if (isMiniState) {
                            if (playbackState.isPlaying) {
                                playbackControls.pause()
                            }
                            state.moveToState(DragValue.COLLAPSED)
                        } else {
                            state.expand()
                        }
                    },
                    state = state
                )
            }
        }

        // Middle Pane: Vinyl Record Pager (Floating in Middle Pane)
        NowPlayingVinylPager(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            playbackControls = playbackControls,
            recordSize = recordSize,
            artworkSize = artworkSize,
            startPadding = startPadding,
            endPadding = endPadding,
            recordX = recordX,
            recordY = recordY,
            screenWidth = screenWidth,
            overlayAlpha = overlayAlpha,
            onMiniPlayerPositioned = onMiniPlayerPositioned
        )

        // Action Buttons (Left Pane, bottom left)
        NowPlayingActionButtons(
            state = state,
            playbackState = playbackState,
            playbackControls = playbackControls,
            isLandscape = true
        )

        // Top Drag Handle Bar
        if (state.progress > 0.8f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .displayCutoutPadding()
                    .statusBarsPadding()
                    .alpha(expandedAlpha),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )
            }
        }

        // Overlays
        NowPlayingOverlays(
            state = state,
            playbackState = playbackState,
            progressState = progressState,
            queueState = queueState,
            lyricsState = lyricsState,
            playbackControls = playbackControls,
            queueControls = queueControls,
            lyricsControls = lyricsControls,
            onArtistClick = onArtistClick
        )
    }
}

@Composable
internal fun NowPlayingTrackInfo(
    modifier: Modifier = Modifier,
    playbackState: PlaybackUiState,
    queueState: QueueUiState = QueueUiState(),
    pagerState: PagerState? = null,
    titleMaxLines: Int = 2,
    onAlbumClick: (String) -> Unit = {},
    titleTrailing: (@Composable () -> Unit)? = null,
    onArtistClick: (() -> Unit)? = null
) {
    val currentIndex = queueState.currentIndex
    var prevIndexState by remember { mutableIntStateOf(currentIndex) }
    var isNextDirection by remember { mutableStateOf(true) }

    LaunchedEffect(currentIndex) {
        if (currentIndex != prevIndexState) {
            isNextDirection = currentIndex >= prevIndexState
            prevIndexState = currentIndex
        }
    }

    if (pagerState == null) {
        AnimatedContent(
            targetState = Triple(playbackState.trackTitle, playbackState.artist, playbackState.album),
            transitionSpec = {
                val slideInStart = if (isNextDirection) {
                    slideInVertically(
                        animationSpec = tween(durationMillis = 250, delayMillis = 50),
                        initialOffsetY = { it / 2 }
                    )
                } else {
                    slideInVertically(
                        animationSpec = tween(durationMillis = 250, delayMillis = 50),
                        initialOffsetY = { -it / 2 }
                    )
                }
                (fadeIn(animationSpec = tween(durationMillis = 250, delayMillis = 50)) + slideInStart) togetherWith
                    (fadeOut(animationSpec = tween(durationMillis = 120)) + scaleOut(
                        animationSpec = tween(durationMillis = 120),
                        targetScale = 0.92f
                    ))
            },
            label = "track_text_transition",
            modifier = modifier.fillMaxWidth()
        ) { (title, artist, album) ->
            NowPlayingTrackTextContext(
                title = title,
                artist = artist,
                album = album,
                albumId = playbackState.albumId,
                titleMaxLines = titleMaxLines,
                onAlbumClick = onAlbumClick,
                onArtistClick = onArtistClick,
                titleTrailing = titleTrailing,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        val isSwitchingTrack = pagerState.isScrollInProgress || pagerState.currentPageOffsetFraction != 0f

        val artistAlbumAnimProgress by animateFloatAsState(
            targetValue = if (isSwitchingTrack) 1f else 0f,
            animationSpec = tween(
                durationMillis = 200,
                easing = if (isSwitchingTrack) EaseOut else EaseIn
            ),
            label = "artist_album_transition"
        )

        val density = LocalDensity.current
        val slideOffsetYPx = with(density) { 36.dp.toPx() }
        val artistAlbumSlideOffsetYPx = with(density) { 28.dp.toPx() }

        val artistAlbumAlpha = (1f - artistAlbumAnimProgress).coerceIn(0f, 1f)
        val artistAlbumTranslationY = -artistAlbumAnimProgress * artistAlbumSlideOffsetYPx

        val items = queueState.items

        val hasPrevPage = remember(items.size, currentIndex, playbackState.repeatMode) {
            if (items.size <= 1) {
                playbackState.repeatMode == Player.REPEAT_MODE_ALL
            } else {
                playbackState.repeatMode == Player.REPEAT_MODE_ALL || currentIndex > 0
            }
        }

        val hasNextPage = remember(items.size, currentIndex, playbackState.repeatMode) {
            if (items.size <= 1) {
                playbackState.repeatMode == Player.REPEAT_MODE_ALL
            } else {
                playbackState.repeatMode == Player.REPEAT_MODE_ALL || currentIndex in 0 until items.size - 1
            }
        }

        val prevItem = remember(items, currentIndex, hasPrevPage) {
            if (!hasPrevPage || items.isEmpty()) null
            else {
                val prevIndex = if (currentIndex > 0) currentIndex - 1 else items.size - 1
                items.getOrNull(prevIndex)
            }
        }

        val nextItem = remember(items, currentIndex, hasNextPage) {
            if (!hasNextPage || items.isEmpty()) null
            else {
                val nextIndex = if (currentIndex in 0 until items.size - 1) currentIndex + 1 else 0
                items.getOrNull(nextIndex)
            }
        }

        val currentTrackPageIndex = if (hasPrevPage) 1 else 0
        val totalPageCount = 1 + (if (hasPrevPage) 1 else 0) + (if (hasNextPage) 1 else 0)

        Box(
            modifier = modifier.fillMaxWidth()
        ) {
            for (page in 0 until totalPageCount) {
                val isCurrent = page == currentTrackPageIndex
                val isPrev = hasPrevPage && page == currentTrackPageIndex - 1
                val isNext = hasNextPage && page == currentTrackPageIndex + 1

                val item = when {
                    isPrev -> prevItem
                    isNext -> nextItem
                    else -> null
                }

                val title = if (isCurrent) playbackState.trackTitle else item?.mediaMetadata?.title?.toString().orEmpty()
                val artist = if (isCurrent) playbackState.artist else item?.mediaMetadata?.artist?.toString().orEmpty()
                val album = if (isCurrent) playbackState.album else item?.mediaMetadata?.albumTitle?.toString().orEmpty()
                val albumId = if (isCurrent) playbackState.albumId else item?.mediaMetadata?.extras?.getString(PlaybackSessionContract.EXTRA_ALBUM_ID)

                if (isCurrent || isPrev || isNext) {
                    NowPlayingTrackTextContext(
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        titleMaxLines = titleMaxLines,
                        onArtistClick = if (isCurrent) onArtistClick else null,
                        onAlbumClick = onAlbumClick,
                        titleTrailing = if (isCurrent) titleTrailing else null,
                        artistAlbumAlpha = if (isCurrent) artistAlbumAlpha else 0f,
                        artistAlbumTranslationY = if (isCurrent) artistAlbumTranslationY else -artistAlbumSlideOffsetYPx,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val pageOffset =
                                    (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                                val absOffset = abs(pageOffset).coerceIn(0f, 1f)

                                if (isCurrent) {
                                    // Current track text: quickly fade out and scale in (scale down) in first ~30% of swipe
                                    val fadeOutProgress = (absOffset / 0.3f).coerceIn(0f, 1f)
                                    alpha = 1f - fadeOutProgress
                                    val scale = 1f - (fadeOutProgress * 0.08f)
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = 0f
                                    translationY = 0f
                                } else {
                                    // New track text: slide in and fade in over remaining ~70% of swipe
                                    // Previous track text slides in from top (-Y), next track text slides in from bottom (+Y)
                                    val fadeInProgress = ((1f - absOffset) / 0.7f).coerceIn(0f, 1f)
                                    val directionSign = if (isPrev) -1f else 1f
                                    alpha = fadeInProgress
                                    scaleX = 1f
                                    scaleY = 1f
                                    translationX = 0f
                                    translationY = directionSign * (1f - fadeInProgress) * slideOffsetYPx
                                }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun NowPlayingTrackTextContext(
    title: String,
    artist: String,
    album: String,
    albumId: String?,
    titleMaxLines: Int,
    onAlbumClick: (String) -> Unit,
    onArtistClick: (() -> Unit)?,
    titleTrailing: (@Composable () -> Unit)? = null,
    artistAlbumAlpha: Float = 1f,
    artistAlbumTranslationY: Float = 0f,
    modifier: Modifier = Modifier
) {
    val displayArtist = remember(artist, title) {
        collectArtistNames(artist, title).joinArtistsForDisplay()
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        if (titleTrailing != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AutoResizedText(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Light,
//            letterSpacing = 0.02.em,
                    lineHeight = 1.3.em,
                    textAlign = TextAlign.Start,
                    maxLines = titleMaxLines,
                    minFontSize = 20.sp,
                    maxFontSize = 36.sp,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(16.dp))
                titleTrailing()
            }
        } else {
            AutoResizedText(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Light,
//            letterSpacing = 0.02.em,
                lineHeight = 1.3.em,
                textAlign = TextAlign.Start,
                maxLines = titleMaxLines,
                minFontSize = 20.sp,
                maxFontSize = 36.sp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = artistAlbumAlpha
                    translationY = artistAlbumTranslationY
                }
        ) {
            Text(
                text = displayArtist,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .then(
                        if (onArtistClick != null) {
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onArtistClick() }
                        } else Modifier
                    ),
            )
            Text(
                text = album,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clickable {
                        val albumIdentifier = albumId?.ifEmpty { null } ?: album
                        if (albumIdentifier.isNotBlank()) {
                            onAlbumClick(albumIdentifier)
                        }
                    },
            )
        }
    }
}

@Composable
fun NowPlayingIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.05f),
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun NowPlayingRepeatButton(
    repeatMode: Int,
    onRepeatToggle: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 110.dp,
    height: Dp = 48.dp,
    iconSize: Dp = 20.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    showText: Boolean = true
) {
    val (repeatIcon, repeatText) = when (repeatMode) {
        1 -> Icons.Rounded.RepeatOne to "Song"
        2 -> Icons.Rounded.RepeatOn to "List"
        else -> Icons.Rounded.Repeat to "Off"
    }

    Surface(
        onClick = onRepeatToggle,
        modifier = modifier
            .width(width)
            .height(height),
        shape = CircleShape,
        color = if (repeatMode != 0) {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.05f)
        },
        contentColor = if (repeatMode != 0) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showText) Modifier.padding(horizontal = 8.dp) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = repeatIcon,
                contentDescription = repeatText,
                modifier = Modifier.size(iconSize)
            )
            if (showText) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = repeatText,
                    style = textStyle,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NowPlayingActionRow(
    repeatMode: Int,
    onLyricsClick: () -> Unit,
    onRepeatToggle: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false
) {
    val buttonSize = if (isCompact) 36.dp else 48.dp
    val iconSize = if (isCompact) 18.dp else 24.dp
    val repeatWidth = if (isCompact) 36.dp else 110.dp
    val repeatHeight = if (isCompact) 36.dp else 48.dp
    val repeatIconSize = if (isCompact) 18.dp else 20.dp
    val repeatTextStyle = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge
    val spacing = if (isCompact) 8.dp else 12.dp

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NowPlayingIconButton(
            icon = Icons.Rounded.Lyrics,
            contentDescription = "Lyrics",
            onClick = onLyricsClick,
            size = buttonSize,
            iconSize = iconSize
        )
        NowPlayingRepeatButton(
            repeatMode = repeatMode,
            onRepeatToggle = onRepeatToggle,
            width = repeatWidth,
            height = repeatHeight,
            iconSize = repeatIconSize,
            textStyle = repeatTextStyle,
            showText = !isCompact
        )
        NowPlayingIconButton(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            contentDescription = "Playing Queue",
            onClick = onQueueClick,
            size = buttonSize,
            iconSize = iconSize
        )
    }
}

@Composable
fun BoxScope.NowPlayingActionButtons(
    state: NowPlayingScreenState,
    playbackState: PlaybackUiState,
    playbackControls: PlaybackControls,
    isLandscape: Boolean
) {
    if (state.progress <= 0.8f) return

    val controlsAlpha = ((state.progress - 0.8f) / 0.2f).coerceIn(0f, 1f)

    if (isLandscape) {
        NowPlayingActionRow(
            repeatMode = playbackState.repeatMode,
            onLyricsClick = { state.showLyrics = true },
            onRepeatToggle = { playbackControls.onRepeatToggle() },
            onQueueClick = { state.showQueue = true },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .displayCutoutPadding()
                .padding(start = 24.dp, bottom = 24.dp)
                .alpha(controlsAlpha)
        )
    } else {
        NowPlayingIconButton(
            icon = Icons.Rounded.Lyrics,
            contentDescription = "Lyrics",
            onClick = { state.showLyrics = true },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 48.dp)
                .alpha(controlsAlpha)
        )

        NowPlayingRepeatButton(
            repeatMode = playbackState.repeatMode,
            onRepeatToggle = { playbackControls.onRepeatToggle() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(controlsAlpha)
        )

        NowPlayingIconButton(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            contentDescription = "Playing Queue",
            onClick = { state.showQueue = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 48.dp)
                .alpha(controlsAlpha)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingVinylPager(
    state: NowPlayingScreenState,
    playbackState: PlaybackUiState,
    progressState: PlaybackProgressState,
    playbackControls: PlaybackControls,
    recordSize: Dp,
    artworkSize: Dp,
    startPadding: Dp,
    endPadding: Dp,
    recordX: Dp,
    recordY: Dp,
    screenWidth: Dp,
    overlayAlpha: Float,
    modifier: Modifier = Modifier,
    onMiniPlayerPositioned: ((Offset) -> Unit)? = null
) {
    val currentProgressState by rememberUpdatedState(progressState)
    val currentPlaybackState by rememberUpdatedState(playbackState)
    val currentPlaybackControls by rememberUpdatedState(playbackControls)

    val containerSize = recordSize * 1.15f
    val sizeDiff = (containerSize - recordSize) / 2

    val isExpanded = state.progress > 0.9f
    val containerWidth = screenWidth - startPadding - endPadding
    val defaultRecordX = (containerWidth - recordSize) / 2
    val targetRecordX = recordX - startPadding
    val offsetX = if (isExpanded) (targetRecordX - defaultRecordX) else (targetRecordX - sizeDiff)
    val offsetY = recordY - sizeDiff

    val maxSlidePx = with(state.density) { 24.dp.toPx() }

    Box(
        modifier = modifier
            .then(
                if (isExpanded) {
                    Modifier
                        .fillMaxWidth()
                        .height(containerSize)
                } else {
                    Modifier.size(containerSize)
                }
            )
            .offset {
                IntOffset(
                    x = with(state.density) { offsetX.toPx() }.roundToInt(),
                    y = with(state.density) { offsetY.toPx() }.roundToInt()
                )
            }
            .graphicsLayer {
                alpha = (1f - state.queueOverlayAlpha).coerceIn(0f, 1f)
            }
            .onGloballyPositioned { coords ->
                onMiniPlayerPositioned?.invoke(coords.positionInRoot())
            }
    ) {
        if (isExpanded) {
            @Suppress("DEPRECATION")
            CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
                HorizontalPager(
                    state = state.pagerState,
                    userScrollEnabled = !state.showQueue && state.queueProgress == 0f && !state.showLyrics && state.lyricsProgress == 0f && !state.showArtistsDialog,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(state.boundaryNestedScrollConnection)
                        .pointerInput(artworkSize, recordSize) {
                            awaitPointerEventScope {
                                while (true) {
                                    val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
                                    val localCenter = Offset(size.width / 2f, size.height / 2f)
                                    val distFromCenter = (down.position - localCenter).getDistance()
                                    val artworkRadiusPx = with(state.density) { (artworkSize / 2).toPx() }
                                    val recordRadiusPx = with(state.density) { (recordSize / 2).toPx() }

                                    if (distFromCenter > artworkRadiusPx && state.queueProgress == 0f && !state.showQueue) {
                                        val isVinylRing = distFromCenter <= recordRadiusPx
                                        val pointerId = down.id
                                        var isDragging = false
                                        var wasPlayingOnDragStart = false
                                        var lastAngle = calculateAngle(down.position, localCenter)

                                        while (true) {
                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                            val change = event.changes.firstOrNull { it.id == pointerId } ?: break

                                            if (change.pressed) {
                                                val dragAmount = (change.position - down.position).getDistance()
                                                val touchSlop = viewConfiguration.touchSlop

                                                if (!isDragging) {
                                                    if (dragAmount > touchSlop) {
                                                        isDragging = true
                                                        change.consume()
                                                        if (isVinylRing) {
                                                            wasPlayingOnDragStart = currentPlaybackState.isPlaying
                                                            state.wasPlayingOnDragStart = currentPlaybackState.isPlaying
                                                            state.draggedPosition = currentProgressState.positionMs
                                                            state.hapticAccumulator = 0f
                                                            state.invalidHapticAccumulator = 0f
                                                            lastAngle = calculateAngle(change.position, localCenter)
                                                            if (wasPlayingOnDragStart) currentPlaybackControls.pause()
                                                        }
                                                    }
                                                } else {
                                                    change.consume()
                                                    if (isVinylRing) {
                                                        val currentCenter = Offset(size.width / 2f, size.height / 2f)
                                                        val currentAngle = calculateAngle(change.position, currentCenter)
                                                        var delta = currentAngle - lastAngle
                                                        if (delta > 180f) delta -= 360f
                                                        if (delta < -180f) delta += 360f

                                                        val positionDelta = (delta / 360f) * 60000f
                                                        val unconstrainedPosition = state.draggedPosition + positionDelta.toLong()
                                                        val minPos = 0L
                                                        val maxPos = currentProgressState.durationMs

                                                        if (unconstrainedPosition in minPos..maxPos) {
                                                            state.visualRotation += delta
                                                            state.draggedPosition = unconstrainedPosition
                                                            state.invalidHapticAccumulator = 0f

                                                            state.hapticAccumulator += abs(delta)
                                                            if (state.hapticAccumulator >= 10f) {
                                                                state.view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                                state.hapticAccumulator = 0f
                                                            }
                                                        } else {
                                                            val boundaryPos = if (unconstrainedPosition < minPos) minPos else maxPos
                                                            val posDeltaToBoundary = (boundaryPos - state.draggedPosition).toFloat()
                                                            val validFraction = if (positionDelta != 0f) {
                                                                (posDeltaToBoundary / positionDelta).coerceIn(0f, 1f)
                                                            } else {
                                                                0f
                                                            }

                                                            val validDelta = delta * validFraction
                                                            val invalidDelta = delta - validDelta

                                                            state.visualRotation += validDelta
                                                            state.draggedPosition = boundaryPos

                                                            val invalidDegrees = abs(invalidDelta)
                                                            if (state.invalidHapticAccumulator == 0f || state.invalidHapticAccumulator + invalidDegrees >= 12f) {
                                                                state.view.performHapticFeedback(HapticFeedbackConstantsCompat.REJECT)
                                                                state.invalidHapticAccumulator = if (state.invalidHapticAccumulator == 0f) 0.001f else ((state.invalidHapticAccumulator + invalidDegrees) % 12f)
                                                            } else {
                                                                state.invalidHapticAccumulator += invalidDegrees
                                                            }
                                                        }

                                                        lastAngle = currentAngle
                                                        state.isDraggingScrub = true
                                                    }
                                                }
                                            } else {
                                                // Released
                                                if (isDragging && isVinylRing) {
                                                    state.isDraggingScrub = false
                                                    currentPlaybackControls.onSeek(state.draggedPosition)
                                                    if (wasPlayingOnDragStart) {
                                                        currentPlaybackControls.play()
                                                    } else {
                                                        state.wasPlayingOnDragStart = false
                                                    }
                                                }
                                                break
                                            }
                                        }
                                    }
                                }
                            }
                        }
                ) { page ->
                    val pageArtworkUri = when {
                        page == state.currentTrackPageIndex -> playbackState.artworkUri
                        state.hasPrevPage && page == state.currentTrackPageIndex - 1 -> state.prevArtworkUri
                        state.hasNextPage && page == state.currentTrackPageIndex + 1 -> state.nextArtworkUri
                        else -> null
                    }

                    val isSwitchingTrack = state.pagerState.isScrollInProgress || state.pagerState.currentPageOffsetFraction != 0f

                    val rawOffset = state.boundaryOffsetAnimatable.value
                    val slideTranslationX = rawOffset.coerceIn(-maxSlidePx, maxSlidePx)
                    val excessPx = (abs(rawOffset) - maxSlidePx).coerceAtLeast(0f)
                    val stretchScaleX = 1f + (excessPx / 3200f).coerceAtMost(0.05f)

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        RedesignedRecordSurface(
                            artworkUri = pageArtworkUri,
                            recordSize = recordSize,
                            artworkSize = artworkSize,
                            rotation = if (page == state.currentTrackPageIndex) state.visualRotation else 0f,
                            overlayAlpha = if (page == state.currentTrackPageIndex) overlayAlpha else 0f,
                            isSwitchingTrack = isSwitchingTrack,
                            isPlaying = playbackState.isPlaying || state.wasPlayingOnDragStart,
                            modifier = Modifier
                                .size(containerSize)
                                .pointerInput(artworkSize) {
                                    detectTapGestures(
                                        onPress = { pressOffset ->
                                            val localCenter = Offset(size.width / 2f, size.height / 2f)
                                            val distFromCenter = (pressOffset - localCenter).getDistance()
                                            val artworkRadiusPx = with(state.density) { (artworkSize / 2).toPx() }
                                            if (distFromCenter <= artworkRadiusPx) {
                                                state.view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                state.scale.animateTo(0.96f, animationSpec = tween(100))
                                                try {
                                                    awaitRelease()
                                                    currentPlaybackControls.onPlayPause()
                                                } finally {
                                                    state.scale.animateTo(
                                                        1.0f,
                                                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                                .graphicsLayer {
                                    if (page == state.currentTrackPageIndex && rawOffset != 0f) {
                                        translationX = slideTranslationX
                                        scaleX = stretchScaleX
                                    }
                                }
                                .scale(state.scale.value * 0.85f),
                            isScrubbing = page == state.currentTrackPageIndex && state.isDraggingScrub
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                RedesignedRecordSurface(
                    artworkUri = playbackState.artworkUri,
                    recordSize = recordSize,
                    artworkSize = artworkSize,
                    rotation = state.visualRotation,
                    overlayAlpha = 0f,
                    isPlaying = playbackState.isPlaying || state.wasPlayingOnDragStart,
                    modifier = Modifier
                        .size(containerSize)
                        .pointerInput(artworkSize) {
                            detectTapGestures(
                                onTap = { tapOffset ->
                                    val localCenter = Offset(size.width / 2f, size.height / 2f)
                                    val distFromCenter = (tapOffset - localCenter).getDistance()
                                    val artworkRadiusPx = with(state.density) { (artworkSize / 2).toPx() }
                                    if (distFromCenter <= artworkRadiusPx) {
                                        currentPlaybackControls.onPlayPause()
                                    }
                                }
                            )
                        }
                        .scale(state.scale.value * 0.85f),
                    isScrubbing = false
                )
            }
        }
    }
}

@Composable
fun NowPlayingScreenBackground(
    state: NowPlayingScreenState,
    startPadding: Dp = 0.dp,
    recordX: Dp,
    recordY: Dp,
    recordSize: Dp,
    cornerRadius: Dp,
    sheetShadowElevation: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val surfaceAlpha = 1f

    MaterialTheme(colorScheme = state.currentColorScheme) {
        Surface(
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = state.animatableBulge.value
                }
                .shadow(
                    elevation = sheetShadowElevation,
                    shape = RoundedCornerShape(cornerRadius)
                )
                .clip(RoundedCornerShape(cornerRadius))
                .drawBehind {
                    val localRecordX = recordX - startPadding
                    val center = Offset(
                        x = (localRecordX + recordSize / 2).toPx(),
                        y = (recordY + recordSize / 2).toPx()
                    )
                    val pColor =
                        (state.bgColorPair?.first ?: state.displayedColorState ?: state.targetBgColor).copy(alpha = surfaceAlpha)
                    val cColor =
                        (state.bgColorPair?.second ?: state.displayedColorState ?: state.targetBgColor).copy(alpha = surfaceAlpha)
                    val maxRadius = size.width.coerceAtLeast(size.height) * 1.5f

                    if (state.isReverseRipple) {
                        drawRect(cColor)
                        drawCircle(
                            color = pColor,
                            radius = maxRadius * (1f - state.rippleProgress.value),
                            center = center
                        )
                    } else {
                        drawRect(pColor)
                        drawCircle(
                            color = cColor,
                            radius = maxRadius * state.rippleProgress.value,
                            center = center
                        )
                    }
                },
            color = Color.Transparent,
            shape = RoundedCornerShape(cornerRadius),
            tonalElevation = 8.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}

@Composable
fun RecordSurface(
    artworkUri: Uri?,
    recordSize: Dp,
    artworkSize: Dp,
    rotation: Float,
    overlayAlpha: Float,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.Transparent,
    isScrubbing: Boolean = false,
    isSwitchingTrack: Boolean = false,
    isPlaying: Boolean = true
) {
    val blendMode = if (lineColor == Color.Transparent) BlendMode.Clear else BlendMode.SrcOver

    val outerCircleAlpha by animateFloatAsState(
        targetValue = if (isSwitchingTrack) 0f else 1f,
        animationSpec = tween(
            durationMillis = 200,
            easing = if (isSwitchingTrack) EaseOut else EaseIn
        ),
        label = "outer_circle_alpha_transition"
    )

    val targetArtworkSize = when {
        isSwitchingTrack -> recordSize
        isScrubbing -> artworkSize
        !isPlaying -> recordSize * 0.75f
        else -> artworkSize
    }

    val currentArtworkSize by animateDpAsState(
        targetValue = targetArtworkSize,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "artwork_size_transition"
    )

    val containerSize = recordSize * 1.15f

    Box(
        modifier = modifier
            .size(containerSize)
            .graphicsLayer {
                rotationZ = rotation % 360f
                compositingStrategy = CompositingStrategy.Offscreen
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer Vinyl Circle & Canvas Lines (keeps vinyl record at recordSize, hides when switching tracks)
        if (outerCircleAlpha > 0f) {
            Box(
                modifier = Modifier
                    .size(recordSize)
                    .align(Alignment.Center)
                    .graphicsLayer {
                        alpha = outerCircleAlpha
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
            ) {
                // Rotating indicator line segments behind album art
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val inset = 8.dp.toPx()
                    val strokeWidthPx = 4.dp.toPx()
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val artworkRadius = currentArtworkSize.toPx() / 2f

                    val leftLineStart = inset
                    val leftLineEnd = centerX - artworkRadius - inset

                    val rightLineStart = centerX + artworkRadius + inset
                    val rightLineEnd = size.width - inset

                    if (leftLineEnd > leftLineStart) {
                        // Left line segment
                        drawLine(
                            color = lineColor,
                            start = Offset(leftLineStart, centerY),
                            end = Offset(leftLineEnd, centerY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                            blendMode = blendMode
                        )
                    }

                    if (rightLineEnd > rightLineStart) {
                        // Right line segment
                        drawLine(
                            color = lineColor,
                            start = Offset(rightLineStart, centerY),
                            end = Offset(rightLineEnd, centerY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                            blendMode = blendMode
                        )
                    }
                }
            }
        }

        // Album Artwork (dimensions increase when paused, and expand to recordSize when switching tracks)
        Box(
            modifier = Modifier
                .size(currentArtworkSize)
                .align(Alignment.Center)
                .clip(CircleShape)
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
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Album Artwork Fallback",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(currentArtworkSize * 0.4f)
                    )
                }
            }

            // Pause Overlay
            if (overlayAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = overlayAlpha))
                )
            }
        }
    }
}

@Composable
fun RedesignedRecordSurface(
    artworkUri: Uri?,
    recordSize: Dp,
    @Suppress("UNUSED_PARAMETER") artworkSize: Dp,
    rotation: Float,
    overlayAlpha: Float,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.Transparent,
    isScrubbing: Boolean = false,
    isSwitchingTrack: Boolean = false,
    isPlaying: Boolean = true
) {
    val blendMode = if (lineColor == Color.Transparent) BlendMode.Clear else BlendMode.SrcOver

    val outerCircleAlpha by animateFloatAsState(
        targetValue = if (isSwitchingTrack) 0f else 1f,
        animationSpec = tween(
            durationMillis = 200,
            easing = if (isSwitchingTrack) EaseOut else EaseIn
        ),
        label = "outer_circle_alpha_transition"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationZ = rotation % 360f
                compositingStrategy = CompositingStrategy.Offscreen
            },
        contentAlignment = Alignment.Center
    ) {
        val outerSize = if (this.maxWidth > 0.dp && this.maxWidth != Dp.Unspecified) {
            min(this.maxWidth, this.maxHeight)
        } else {
            recordSize
        }

        val expandedFraction = ((outerSize - 80.dp) / (240.dp - 80.dp)).coerceIn(0f, 1f)

        val playingDistance = lerp(0.dp, 72.dp, expandedFraction)
        val pausedDistance = lerp(0.dp, 84.dp, expandedFraction)

        val baseDistance = when {
            isSwitchingTrack -> 0.dp
            isPlaying || isScrubbing -> playingDistance
            else -> pausedDistance
        }

        val targetArtworkSize = (outerSize - (baseDistance * 2)).coerceAtLeast(0.dp)

        val currentArtworkSize by animateDpAsState(
            targetValue = targetArtworkSize,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "artwork_size_transition"
        )

        val effectiveOuterAlpha = outerCircleAlpha * expandedFraction

        // Outer Vinyl Circle & Canvas Lines (fills outerSize with no padding or margin, hidden in collapsed mode)
        if (effectiveOuterAlpha > 0f) {
            Box(
                modifier = Modifier
                    .size(outerSize)
                    .align(Alignment.Center)
                    .graphicsLayer {
                        alpha = effectiveOuterAlpha
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
            ) {
                // Rotating indicator line segments behind album art
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val inset = 8.dp.toPx()
                    val strokeWidthPx = 4.dp.toPx()
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val artworkRadius = currentArtworkSize.toPx() / 2f

                    val leftLineStart = inset
                    val leftLineEnd = centerX - artworkRadius - inset

                    val rightLineStart = centerX + artworkRadius + inset
                    val rightLineEnd = size.width - inset

                    if (leftLineEnd > leftLineStart) {
                        drawLine(
                            color = lineColor,
                            start = Offset(leftLineStart, centerY),
                            end = Offset(leftLineEnd, centerY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                            blendMode = blendMode
                        )
                    }

                    if (rightLineEnd > rightLineStart) {
                        drawLine(
                            color = lineColor,
                            start = Offset(rightLineStart, centerY),
                            end = Offset(rightLineEnd, centerY),
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round,
                            blendMode = blendMode
                        )
                    }
                }
            }
        }

        // Album Artwork
        Box(
            modifier = Modifier
                .size(currentArtworkSize)
                .align(Alignment.Center)
                .clip(CircleShape)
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
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Album Artwork Fallback",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(currentArtworkSize * 0.4f)
                    )
                }
            }

            // Pause Overlay
            if (overlayAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = overlayAlpha))
                )
            }
        }
    }
}
