package io.github.vinaygaykar.mp1.ui.tutorial

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import io.github.vinaygaykar.mp1.data.local.entities.ScanFolderEntity
import io.github.vinaygaykar.mp1.playback.LyricsControls
import io.github.vinaygaykar.mp1.playback.LyricsUiState
import io.github.vinaygaykar.mp1.playback.PlaybackControls
import io.github.vinaygaykar.mp1.playback.PlaybackProgressState
import io.github.vinaygaykar.mp1.playback.PlaybackUiState
import io.github.vinaygaykar.mp1.playback.QueueControls
import io.github.vinaygaykar.mp1.playback.QueueUiState
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingCollapsedView
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingScreen
import io.github.vinaygaykar.mp1.ui.settings.ScanLocationContent
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.launch

/**
 * Data representation for a single page in the tutorial guide.
 */
data class TutorialPageData(
    val title: String,
    val steps: List<String>
)

/**
 * Main Tutorial Screen containing a HorizontalPager with 3 detailed pages:
 * 1. How to scan folders in ScanLocationScreen.kt
 * 2. How to use NowPlayingScreen.kt and its controls
 * 3. How to use NowPlayingCollapsedView.kt (Mini-player)
 */
@Composable
fun TutorialScreen(
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val tutorialPages = rememberTutorialPages()
    val pagerState = rememberPagerState(pageCount = { tutorialPages.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button if not on first page
                if (pagerState.currentPage > 0) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Page"
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                // Page count badge
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} of ${tutorialPages.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Skip button
                TextButton(onClick = onSkip) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(tutorialPages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (isSelected) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Previous")
                        }
                    }

                    Button(
                        onClick = {
                            if (pagerState.currentPage < tutorialPages.size - 1) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            } else {
                                onFinish()
                            }
                        },
                        modifier = Modifier.weight(if (pagerState.currentPage > 0) 1f else 2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (pagerState.currentPage == tutorialPages.size - 1) "Get Started" else "Next"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (pagerState.currentPage == tutorialPages.size - 1) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { pageIndex ->
            val pageData = tutorialPages[pageIndex]
            TutorialPageItem(
                pageIndex = pageIndex,
                data = pageData
            )
        }
    }
}

/**
 * Individual Page Item rendering the Visual Placeholder container alongside step-by-step text guide.
 */
@Composable
fun TutorialPageItem(
    pageIndex: Int,
    data: TutorialPageData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Visual Placeholder Graphic Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            when (pageIndex) {
                0 -> ScanLocationVisualPlaceholder()
                1 -> NowPlayingVisualPlaceholder()
                2 -> NowPlayingCollapsedVisualPlaceholder()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title
        Text(
            text = data.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Step-by-Step Instructions Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "How to use:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                data.steps.forEachIndexed { index, step ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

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
    }
}

// ─── VISUAL PLACEHOLDERS FOR EACH PAGE ─────────────────────────────────────────

/**
 * Graphic for Page 1: ScanLocationScreen.kt
 * Rendered using ScanLocationContent with sample folders and non-interactable touch overlay.
 */
@Composable
private fun ScanLocationVisualPlaceholder() {
    val sampleFolders = androidx.compose.runtime.remember {
        listOf(
            ScanFolderEntity(
                id = "1",
                treeUri = "content://com.android.externalstorage.documents/tree/primary%3AMusic",
                displayName = "primary:Music",
                dateAdded = System.currentTimeMillis(),
                lastScanned = null,
                isActive = true
            ),
            ScanFolderEntity(
                id = "2",
                treeUri = "content://com.android.externalstorage.documents/tree/primary%3ADownloads",
                displayName = "primary:Downloads",
                dateAdded = System.currentTimeMillis(),
                lastScanned = null,
                isActive = true
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        ScanLocationContent(
            folders = sampleFolders,
            isScanning = false,
            currentFolder = null,
            showNotice = false,
            onBack = {},
            initialShowScanDialog = false,
            isOnboarding = true
        )

        // Transparent overlay box to intercept and swallow all touch gestures so it's non-interactable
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

/**
 * Graphic for Page 2: NowPlayingScreen.kt (Full Player - Vinyl & Controls area)
 * Rendered and shifted upwards inside a clipped container so the vinyl record and controls are focused and non-interactable.
 */
@Composable
private fun NowPlayingVisualPlaceholder() {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val fullScreenHeight = configuration.screenHeightDp.dp
    val fullScreenWidth = configuration.screenWidthDp.dp

    val mockPlaybackState = androidx.compose.runtime.remember {
        PlaybackUiState(
            trackTitle = "Midnight Groove",
            artist = "Pixel Player Band",
            isPlaying = true
        )
    }
    val mockProgressState = androidx.compose.runtime.remember {
        PlaybackProgressState(
            positionMs = 45000L,
            durationMs = 180000L
        )
    }
    val mockQueueState = androidx.compose.runtime.remember { QueueUiState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        // Force full screen dimensions on NowPlayingScreen using required attributes so it calculates 100% expanded state
        Box(
            modifier = Modifier
                .requiredWidth(fullScreenWidth)
                .requiredHeight(fullScreenHeight)
                .graphicsLayer {
                    translationY = -(fullScreenHeight * 0.32f).toPx()
                }
        ) {
            NowPlayingScreen(
                playbackState = mockPlaybackState,
                progressState = mockProgressState,
                queueState = mockQueueState,
                lyricsState = LyricsUiState.None,
                playbackControls = DummyPlaybackControls,
                queueControls = DummyQueueControls,
                lyricsControls = DummyLyricsControls,
                onProgressUpdate = {},
                initialExpanded = true,
                targetState = io.github.vinaygaykar.mp1.ui.library.DragValue.EXPANDED
            )
        }

        // Transparent overlay box to intercept and swallow all touch gestures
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

private object DummyQueueControls : QueueControls {
    override fun addToQueue(mediaItem: MediaItem) {}
    override fun onSkipToQueueItem(index: Int) {}
    override fun removeFromQueue(index: Int) {}
    override fun moveQueueItem(fromIndex: Int, toIndex: Int) {}
    override fun clearQueue() {}
}

private object DummyLyricsControls : LyricsControls {
    override fun onLyricsSearch(query: String) {}
}

/**
 * Placeholder graphic for Page 3: NowPlayingCollapsedView.kt (Mini Player)
 */
@Composable
private fun NowPlayingCollapsedVisualPlaceholder() {
    val mockPlaybackState = androidx.compose.runtime.remember {
        PlaybackUiState(
            trackTitle = "Midnight Groove",
            artist = "Pixel Player Band",
            isPlaying = true
        )
    }
    val mockProgressState = androidx.compose.runtime.remember {
        PlaybackProgressState(
            positionMs = 45000L,
            durationMs = 180000L
        )
    }
    val mockQueueState = androidx.compose.runtime.remember { QueueUiState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mock Main Screen Library Grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Library Screen",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {}
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {}
            }
        }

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
        Box(
            modifier = Modifier.fillMaxWidth()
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

/**
 * Data provider for the 3 tutorial pages.
 */
private fun rememberTutorialPages(): List<TutorialPageData> {
    return listOf(
        TutorialPageData(
            title = "Scanning Music Folders",
            steps = listOf(
                "Open Scan Locations from Settings or Initial Setup.",
                "Tap the '+' (Add Folder) button to select folders containing your audio files.",
                "Tap 'Scan Now' to index tracks into your library database."
            )
        ),
        TutorialPageData(
            title = "Full Player & Controls",
            steps = listOf(
                "Tap any playing song or expand the mini-player to open full screen.",
                "Use Play/Pause, Seekbar, Shuffle, and Repeat controls.",
                "Swipe to access synced lyrics and energy waveform visualizers.",
                "Swipe down anywhere to collapse the full player."
            )
        ),
        TutorialPageData(
            title = "Mini-Player & Gestures",
            steps = listOf(
                "The mini-player remains visible at the bottom of the screen while navigating.",
                "Use quick Play/Pause and Skip buttons without opening full player.",
                "Tap anywhere on the mini-player bar or drag upward to expand."
            )
        )
    )
}

// ─── PREVIEWS ──────────────────────────────────────────────────────────────────

@Preview(name = "Tutorial Screen - Light Mode", showBackground = true)
@Preview(name = "Tutorial Screen - Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun TutorialScreenPreview() {
    MusicPlayerTheme {
        TutorialScreen()
    }
}

@Preview(name = "Page 1: Scan Locations", showBackground = true)
@Composable
private fun TutorialPage1Preview() {
    MusicPlayerTheme {
        TutorialPageItem(
            pageIndex = 0,
            data = rememberTutorialPages()[0]
        )
    }
}

@Preview(name = "Page 2: Full Player Controls", showBackground = true)
@Composable
private fun TutorialPage2Preview() {
    MusicPlayerTheme {
        TutorialPageItem(
            pageIndex = 1,
            data = rememberTutorialPages()[1]
        )
    }
}

@Preview(name = "Page 3: Mini Player", showBackground = true)
@Composable
private fun TutorialPage3Preview() {
    MusicPlayerTheme {
        TutorialPageItem(
            pageIndex = 2,
            data = rememberTutorialPages()[2]
        )
    }
}
