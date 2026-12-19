package io.github.vinaygaykar.mp1.ui.tutorial

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vinaygaykar.mp1.playback.PlaybackControls
import io.github.vinaygaykar.mp1.playback.PlaybackProgressState
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.QueueUiState
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingCollapsedView
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

/**
 * Data representation for a single page in the tutorial guide.
 */
data class TutorialPageData(
    val title: String,
    val steps: List<String>
)

/**
 * Main Tutorial Screen containing detailed sections:
 * 1. Play/Pause & Swipe
 * 2. Scrub
 * 3. Mini player
 */
@Composable
fun TutorialScreen(
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val tutorialPages = rememberTutorialPages()

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        TutorialPageItem(
            pageIndex = 0,
            data = tutorialPages[0],
            onFinish = onFinish,
            modifier = Modifier.fillMaxSize()
        )

        // Floating Close (Cross) Button on Top Right
        IconButton(
            onClick = onFinish,
            modifier = Modifier
                .statusBarsPadding()
                .padding(end = 16.dp, top = 8.dp)
                .align(Alignment.TopEnd)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Individual Page Item rendering the Visual Placeholder containers alongside step-by-step text guides.
 */
@Composable
fun TutorialPageItem(
    pageIndex: Int,
    data: TutorialPageData,
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Space above the title
        Spacer(modifier = Modifier.height(64.dp))

        // Page Title
        Text(
            text = data.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION 1: 1. Play/Pause & Swipe
        SectionHeader(title = "1. Play/Pause & Swipe")
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            VinylRecordGraphicRepresentation(
                recordSize = 170.dp,
                artworkSize = 100.dp,
                rotate = true,
                dimOuter = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TutorialStepsCard(
            steps = listOf(
                "Tap on the artwork to play/pause",
                "Swipe on the artwork to switch tracks"
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 2: 2. Scrub
        SectionHeader(title = "2. Scrub")
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            VinylRecordGraphicRepresentation(
                recordSize = 170.dp,
                artworkSize = 100.dp,
                rotate = true,
                dimInner = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TutorialStepsCard(
            steps = listOf(
                "Rotate the outer disc to scrub or seek to timestamp"
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 3: 3. Mini player
        SectionHeader(title = "3. Mini player")
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            NowPlayingCollapsedVisualPlaceholder()
        }

        Spacer(modifier = Modifier.height(12.dp))

        TutorialStepsCard(
            steps = listOf(
                "Tap on the artwork image to play/pause",
                "Swipe across to change tracks",
                "Tap or drag up to open the player"
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Finish Button at the end
        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Finish",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

// ─── STEP INSTRUCTIONS CARD ───────────────────────────────────────────────────

@Composable
private fun TutorialStepsCard(
    steps: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "How to use:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        steps.forEachIndexed { _, step ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Text(
                    text = step,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

// ─── VISUAL GRAPHICS FOR TUTORIAL PAGES ───────────────────────────────────────

/**
 * Custom graphic mimicking the vinyl record appearance:
 * - 2 Concentric Circles (outer vinyl disc & inner circle)
 * - Music note icon in the center
 * - 2 lines extending across the vinyl surface
 *
 * @param dimOuter Dim the outer vinyl circle to highlight the inner artwork circle.
 * @param dimInner Dim the inner musical note circle to highlight the outer vinyl ring.
 */
@Composable
private fun VinylRecordGraphicRepresentation(
    modifier: Modifier = Modifier,
    recordSize: Dp = 170.dp,
    artworkSize: Dp = 100.dp,
    rotate: Boolean = true,
    dimOuter: Boolean = false,
    dimInner: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_rotation")
    val rotationAngle by if (rotate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rotation"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val outerAlpha = if (dimOuter) 0.35f else 1.0f
    val innerAlpha = if (dimInner) 0.35f else 1.0f

    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .requiredSize(recordSize)
            .graphicsLayer { rotationZ = rotationAngle },
        contentAlignment = Alignment.Center
    ) {
        // Outer Vinyl Concentric Circle 1
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = outerAlpha }
                .clip(CircleShape)
                .background(
                    if (dimOuter) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onPrimary.copy(
                        alpha = 0.8f
                    )
                )
        ) {
            // 2 Lines across the vinyl disc
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidthPx = 3.dp.toPx()
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val outerRadius = (size.width / 2f) - 8.dp.toPx()
                val innerRadius = (artworkSize.toPx() / 2f) + 6.dp.toPx()

                // Left line segment
                drawLine(
                    color = lineColor,
                    start = Offset(centerX - outerRadius, centerY),
                    end = Offset(centerX - innerRadius, centerY),
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round
                )

                // Right line segment
                drawLine(
                    color = lineColor,
                    start = Offset(centerX + innerRadius, centerY),
                    end = Offset(centerX + outerRadius, centerY),
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round
                )
            }
        }

        // Inner Concentric Circle 2 with Music Note Icon
        Box(
            modifier = Modifier
                .size(artworkSize)
                .graphicsLayer { alpha = innerAlpha }
                .clip(CircleShape)
                .background(if (dimInner) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(artworkSize * 0.45f)
            )
        }
    }
}

private object DummyPlaybackControls : PlaybackControls {
    override fun onPlayPause() {}
    override fun play() {}
    override fun pause() {}
    override fun onNext() {}
    override fun onPrevious() {}
    override fun onSeek(positionMs: Long) {}
    override fun onShuffleToggle() {}
    override fun onRepeatToggle() {}
}

/**
 * Placeholder graphic for Page 2: NowPlayingCollapsedView.kt (Mini Player)
 */
@Composable
private fun NowPlayingCollapsedVisualPlaceholder() {
    val mockPlaybackState = remember {
        PlaybackUiState(
            trackTitle = "Midnight Groove",
            artist = "Pixel Player Band",
            isPlaying = true
        )
    }
    val mockProgressState = remember {
        PlaybackProgressState(
            positionMs = 45000L,
            durationMs = 180000L
        )
    }
    val mockQueueState = remember { QueueUiState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Drag Up Gesture Arrow Indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Swipe up or tap to expand full player",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        // Real NowPlayingCollapsedView embedded & made non-interactable with a touch-interceptor overlay
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp)
                .shadow(elevation = 8.dp, shape = CircleShape)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            tonalElevation = 8.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                NowPlayingCollapsedView(
                    playbackState = mockPlaybackState,
                    progressState = mockProgressState,
                    queueState = mockQueueState,
                    actions = DummyPlaybackControls,
                    onClick = {}
                )

                // Transparent overlay box to intercept and consume all touch inputs
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent()
                                }
                            }
                        }
                )
            }
        }
    }
}

/**
 * Data provider for tutorial pages.
 */
private fun rememberTutorialPages(): List<TutorialPageData> {
    return listOf(
        TutorialPageData(
            title = "Player & Gesture Guide",
            steps = emptyList()
        )
    )
}

// ─── PREVIEWS ──────────────────────────────────────────────────────────────────

@Preview(name = "Tutorial Screen - Light Mode", showBackground = true)
@Preview(
    name = "Tutorial Screen - Dark Mode",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
private fun TutorialScreenPreview() {
    MusicPlayerTheme {
        TutorialScreen()
    }
}

@Preview(name = "Page 1: Player & Gesture Guide", showBackground = true)
@Composable
private fun TutorialPage1Preview() {
    MusicPlayerTheme {
        TutorialPageItem(
            pageIndex = 0,
            data = rememberTutorialPages()[0]
        )
    }
}
