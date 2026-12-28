package io.github.vinaygaykar.mp1.ui.library.tabs

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.components.albumSharedElement
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun AlbumGridPunk2(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = true,
    parentNestedScrollConnection: NestedScrollConnection? = null,
    state: LazyListState = rememberLazyListState()
) {
    if (albums.isEmpty()) return

    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val lazyListState = state

    var lastClickedIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedIndexForExit by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(lastClickedIndex) {
        val targetIndex = lastClickedIndex
        if (targetIndex != null && targetIndex in albums.indices) {
            lazyListState.scrollToItem(targetIndex)
            lastClickedIndex = null
        }
    }

    var isScrollbarInteracting by remember { mutableStateOf(false) }
    var isVelocityFastScrolling by remember { mutableStateOf(false) }
    var isScreenTouched by remember { mutableStateOf(false) }
    var lastFastScrollTime by remember { mutableLongStateOf(0L) }

    val isEntranceFastMode = !isCategoryEntranceComplete
    val isFastModeActive = isScrollbarInteracting || isVelocityFastScrolling || isEntranceFastMode

    val minFlingVelocityPxPerSec = with(LocalDensity.current) { 600.dp.toPx() }
    val minSwipeDistancePx = with(LocalDensity.current) { 100.dp.toPx() }

    val nestedScrollConnection = remember(minFlingVelocityPxPerSec, minSwipeDistancePx) {
        object : NestedScrollConnection {
            private var lastScrollTime = 0L
            private var strokeDistance = 0f
            private var swipeCount = 0
            private var lastFlingTime = 0L

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val now = System.currentTimeMillis()

                // Reset stroke distance if finger movement paused (> 200ms)
                if (now - lastScrollTime > 200L) {
                    strokeDistance = 0f
                }
                lastScrollTime = now
                strokeDistance += abs(available.y)

                if (abs(available.y) > 0.5f && isVelocityFastScrolling) {
                    lastFastScrollTime = now
                }

                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val now = System.currentTimeMillis()
                val flingSpeed = abs(available.y)
                val timeSinceLastFling = now - lastFlingTime

                // A swipe qualifies if it covered enough physical distance (>= 100dp) and had fling velocity (>= 600dp/s)
                val isQualifiedSwipe = strokeDistance >= minSwipeDistancePx && flingSpeed >= minFlingVelocityPxPerSec

                if (isQualifiedSwipe) {
                    // Check if this is a second consecutive swipe within the double-swipe window (50ms - 650ms)
                    val isQuickSuccession = timeSinceLastFling in 50L..650L

                    if (swipeCount == 1 && isQuickSuccession) {
                        // Double swipe criteria met! Switch to solitaire stack mode.
                        isVelocityFastScrolling = true
                        lastFastScrollTime = now
                        swipeCount = 0
                    } else {
                        // First qualified swipe in the sequence
                        swipeCount = 1
                        lastFlingTime = now
                    }
                } else if (timeSinceLastFling > 650L) {
                    // Reset counter if gesture didn't qualify and time window passed
                    swipeCount = 0
                }

                strokeDistance = 0f
                return super.onPreFling(available)
            }
        }
    }

    LaunchedEffect(isVelocityFastScrolling) {
        if (isVelocityFastScrolling) {
            while (true) {
                delay(100L)
                val timeSinceFastScroll = System.currentTimeMillis() - lastFastScrollTime
                val isScrolling = lazyListState.isScrollInProgress
                if (!isScreenTouched && !isScrolling && timeSinceFastScroll > 300L) {
                    isVelocityFastScrolling = false
                    break
                }
            }
        }
    }

    val animationDuration = if (isFastModeActive) 300 else 750
    val animatedFastProgress by animateFloatAsState(
        targetValue = if (isFastModeActive) 1f else 0f,
        animationSpec = tween(durationMillis = animationDuration, easing = FastOutSlowInEasing),
        label = "FastScrollProgress"
    )

    val detailFastProgress = ((0.8f - detailProgress) / 0.8f).coerceIn(0f, 1f)
    val fastScrollProgress = maxOf(animatedFastProgress, detailFastProgress)

    // Index of the album currently centered on screen in slow scrolling grid
    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) 0
            else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2f
                    abs(itemCenter - viewportCenter)
                }?.index ?: 0
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        isScreenTouched = event.changes.any { it.pressed }
                    }
                }
            }
            .nestedScroll(nestedScrollConnection)
    ) {
        val maxHeightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val entranceTranslationY = (1f - detailProgress.coerceIn(0f, 1f)) * maxHeightPx

        val targetedHeight = this@BoxWithConstraints.maxWidth * 0.90f
        val nonTargetedHeight = this@BoxWithConstraints.maxHeight * 0.072f
        val normalVerticalPadding = ((this@BoxWithConstraints.maxHeight - targetedHeight) / 2).coerceAtLeast(0.dp)
        val bottomContentPadding = (normalVerticalPadding + contentPadding.calculateBottomPadding()).coerceAtLeast(0.dp)

        val currentTopPadding = lerp(normalVerticalPadding, 24.dp, fastScrollProgress)
        val currentBottomPadding = lerp(bottomContentPadding, 24.dp + contentPadding.calculateBottomPadding(), fastScrollProgress)
        val currentSpacing = lerp(10.dp, (-95).dp, fastScrollProgress)

        val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState)
        val defaultFlingBehavior = ScrollableDefaults.flingBehavior()
        val currentFlingBehavior = if (fastScrollProgress < 0.5f) snapFlingBehavior else defaultFlingBehavior

        LazyColumn(
            state = lazyListState,
            flingBehavior = currentFlingBehavior,
            contentPadding = PaddingValues(
                top = currentTopPadding,
                bottom = currentBottomPadding,
                start = lerp(0.dp, 16.dp, fastScrollProgress),
                end = lerp(0.dp, 16.dp, fastScrollProgress)
            ),
            verticalArrangement = Arrangement.spacedBy(currentSpacing),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (parentNestedScrollConnection != null) {
                        Modifier.nestedScroll(parentNestedScrollConnection)
                    } else Modifier
                )
                .graphicsLayer {
                    translationY = entranceTranslationY
                    clip = false
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(albums, key = { _, album -> album.id }) { index, album ->
                val isTargeted = if (fastScrollProgress > 0.01f) false else index == centerIndex

                val targetIndex = selectedIndexForExit ?: centerIndex

                val itemExitTransition = remember(index, targetIndex) {
                    if (index < targetIndex) {
                        slideOutVertically(
                            targetOffsetY = { -it * 10 },
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                        )
                    } else if (index > targetIndex) {
                        slideOutVertically(
                            targetOffsetY = { it * 10 },
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                        )
                    } else {
                        ExitTransition.None
                    }
                }

                val itemEnterTransition = remember(index, targetIndex) {
                    if (index < targetIndex) {
                        slideInVertically(
                            initialOffsetY = { -it * 10 },
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                        )
                    } else if (index > targetIndex) {
                        slideInVertically(
                            initialOffsetY = { it * 10 },
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                        )
                    } else {
                        EnterTransition.None
                    }
                }

                val itemZIndex = if (selectedIndexForExit != null) {
                    if (index == selectedIndexForExit) 10f else 0f
                } else {
                    if (index == centerIndex) 10f * (1f - fastScrollProgress) else 0f
                }

                val animateModifier = if (animatedVisibilityScope != null) {
                    with(animatedVisibilityScope) {
                        Modifier
                            .zIndex(itemZIndex)
                            .animateEnterExit(
                                exit = itemExitTransition,
                                enter = itemEnterTransition
                            )
                    }
                } else Modifier

                val normalItemHeight by remember {
                    derivedStateOf {
                        val layoutInfo = lazyListState.layoutInfo
                        val itemInfo =
                            layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                        if (itemInfo != null) {
                            val viewportCenter =
                                (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            val distancePx = abs(itemCenter - viewportCenter)
                            val maxDist =
                                (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2f
                            val fraction = (1f - (distancePx / maxDist)).coerceIn(0f, 1f)
                            nonTargetedHeight + (targetedHeight - nonTargetedHeight) * fraction
                        } else {
                            nonTargetedHeight
                        }
                    }
                }

                val currentItemHeight = lerp(normalItemHeight, 170.dp, fastScrollProgress)

                val onClickLambda = remember(album.id, onAlbumClick) {
                    {
                        lastClickedIndex = index
                        selectedIndexForExit = index
                        onAlbumClick(album)
                    }
                }

                AlbumRowItem2(
                    album = album,
                    isTargeted = isTargeted,
                    itemHeight = currentItemHeight,
                    fastScrollProgress = fastScrollProgress,
                    modifier = animateModifier,
                    onClick = onClickLambda
                )
            }
        }

        // ScrollBar Overlay
        SimpleScrollBar(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .zIndex(100f)
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding()
                ),
            listState = lazyListState,
            onInteractingChanged = { interacting ->
                isScrollbarInteracting = interacting
            }
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AlbumRowItem2(
    album: Album,
    isTargeted: Boolean,
    itemHeight: Dp,
    fastScrollProgress: Float = 0f,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RectangleShape
    val density = LocalDensity.current

    val (randomRotation, randomTranslationDp) = remember(album.id) {
        val hash = album.id.hashCode()
        val random = Random(hash)
        val sign = if (random.nextBoolean()) 1f else -1f
        val rotationDeg = sign * (1f + random.nextFloat() * 2f)
        val offsetDp = (random.nextFloat() * 2f - 1f) * 15f
        rotationDeg to offsetDp
    }

    val shadowElev = lerp(0.dp, 10.dp, fastScrollProgress)
    val cardWidthFraction = lerp(0.90f, 0.92f, fastScrollProgress)

    Card(
        modifier = modifier
            .albumSharedElement(key = "album_art_${album.id}")
            .fillMaxWidth(cardWidthFraction)
            .height(itemHeight)
            .graphicsLayer {
                rotationZ = randomRotation * fastScrollProgress
                translationX = randomTranslationDp.dp.toPx() * fastScrollProgress
                shadowElevation = with(density) { shadowElev.toPx() }
                spotShadowColor = Color.Black.copy(alpha = 0.70f * fastScrollProgress)
                ambientShadowColor = Color.Black.copy(alpha = 0.50f * fastScrollProgress)
                clip = false
            }
            .clip(cardShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        shape = cardShape,
        border = null,
        elevation = CardDefaults.cardElevation(
            defaultElevation = shadowElev
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val context = LocalContext.current
            val artworkUriString = album.artworkUri?.toString()
            val albumPlaceholder = rememberVectorPainter(Icons.Default.Album)
            val request = remember(artworkUriString, album.id) {
                ImageRequest.Builder(context)
                    .data(artworkUriString)
                    .apply {
                        if (album.id.isNotEmpty()) {
                            memoryCacheKey("album_art_${album.id}")
                            placeholderMemoryCacheKey("album_art_${album.id}")
                        }
                    }
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = album.name,
                error = albumPlaceholder,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Normal Mode Overlays
            if (fastScrollProgress < 0.99f) {
                val overlayAlpha = 1f - fastScrollProgress
                if (isTargeted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .zIndex(2f)
                            .graphicsLayer { alpha = overlayAlpha }
                            .clip(RectangleShape)
                            .background(Color.Black.copy(alpha = 0.82f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = album.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(2f)
                            .graphicsLayer { alpha = overlayAlpha }
                            .background(Color.Black.copy(alpha = 0.38f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = album.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Stack Mode Top-Left Badge & Dim Overlay
            if (fastScrollProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = fastScrollProgress }
                        .background(Color.Black.copy(alpha = 0.60f))
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .graphicsLayer { alpha = fastScrollProgress }
                        .clip(RectangleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = album.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StackAlbumCardItemPreview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            AlbumRowItem2(
                album = Album(
                    id = "1",
                    name = "Abbey Road",
                    artist = "The Beatles",
                    year = 1969,
                    artworkUri = null,
                    trackCount = 17
                ),
                isTargeted = true,
                itemHeight = 170.dp,
                fastScrollProgress = 1f,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AlbumRowItem2Preview() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            AlbumRowItem2(
                album = Album(
                    id = "1",
                    name = "Abbey Road",
                    artist = "The Beatles",
                    year = 1969,
                    artworkUri = null,
                    trackCount = 17
                ),
                isTargeted = true,
                itemHeight = 260.dp,
                onClick = {}
            )
        }
    }
}
