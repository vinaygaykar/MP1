package io.github.vinaygaykar.mp1.ui.library.tabs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.components.StaggeredItemWrapper
import io.github.vinaygaykar.mp1.ui.components.albumSharedElement
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * AlbumGridCompact renders a vertical list of album titles overlaid on top of selected album artwork.
 *
 * 1. List is on a higher z-index (10f) than the background artwork image (1f).
 * 2. Image is always 1:1, sharp-cornered (RectangleShape), with max dimension equal to min(parent_width, parent_height).
 * 3. List titles span full width without dimension capping.
 * 4. List is top-left aligned.
 * 5. Image is bottom-right aligned.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AlbumGridCompact(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false,
    nestedScrollConnection: NestedScrollConnection? = null,
    state: LazyListState = rememberLazyListState()
) {
    if (albums.isEmpty()) return

    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val layoutDirection = LocalLayoutDirection.current
    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val cutoutStart = cutoutPadding.calculateStartPadding(layoutDirection)
    val cutoutEnd = cutoutPadding.calculateEndPadding(layoutDirection)

    val lazyListState = state
    val coroutineScope = rememberCoroutineScope()
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState)

    // Find the item index closest to the vertical center of the viewport
    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = lazyListState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) 0
            else if (lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0) 0
            else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + (item.size / 2f)
                    abs(itemCenter - viewportCenter)
                }?.index ?: 0
            }
        }
    }

    val selectedAlbum = remember(albums, centerIndex) {
        albums.getOrNull(centerIndex.coerceIn(0, albums.size - 1))
    }

    val titlesExitTransition = slideOutHorizontally(
        targetOffsetX = { -it },
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
    ) + fadeOut(animationSpec = tween(350))

    val titlesEnterTransition = slideInHorizontally(
        initialOffsetX = { -it },
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
    ) + fadeIn(animationSpec = tween(350))

    val titlesAnimateModifier = if (animatedVisibilityScope != null) {
        with(animatedVisibilityScope) {
            Modifier.animateEnterExit(
                exit = titlesExitTransition,
                enter = titlesEnterTransition
            )
        }
    } else Modifier

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val context = LocalContext.current
        val imageSize = minOf(this@BoxWithConstraints.maxWidth, this@BoxWithConstraints.maxHeight)
        val topPadding = 20.dp + contentPadding.calculateTopPadding()
        val bottomPadding = 20.dp + contentPadding.calculateBottomPadding()

        // 1. Bottom-right aligned Album Artwork (1:1 aspect ratio, sharp corners, lower z-index)
        selectedAlbum?.let { album ->
            AnimatedContent(
                targetState = album,
                transitionSpec = {
                    fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "AlbumArtCompactCrossfade",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(imageSize)
                    .zIndex(1f)
            ) { targetAlbum ->
                Card(
                    modifier = Modifier
                        .albumSharedElement(key = "album_art_${targetAlbum.id}")
                        .fillMaxSize()
                        .padding(24.dp)
                        .clip(RectangleShape)
                        .semantics {
                            role = Role.Button
                            onClick(label = "View album details") {
                                onAlbumClick(targetAlbum)
                                true
                            }
                        }
                        .pointerInput(targetAlbum, lazyListState) {
                            detectTapOrScroll(
                                onTap = { onAlbumClick(targetAlbum) },
                                onScrollDelta = { delta ->
                                    lazyListState.dispatchRawDelta(delta)
                                },
                                onFling = { velocity ->
                                    coroutineScope.launch {
                                        lazyListState.scroll {
                                            with(snapFlingBehavior) {
                                                performFling(velocity)
                                            }
                                        }
                                    }
                                }
                            )
                        },
                    shape = RectangleShape,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val artworkUriString = targetAlbum.artworkUri?.toString()
                        val albumPlaceholder = rememberVectorPainter(Icons.Default.Album)
                        val request = remember(artworkUriString, targetAlbum.id) {
                            ImageRequest.Builder(context)
                                .data(artworkUriString)
                                .apply {
                                    if (targetAlbum.id.isNotEmpty()) {
                                        memoryCacheKey("album_art_${targetAlbum.id}")
                                        placeholderMemoryCacheKey("album_art_${targetAlbum.id}")
                                    }
                                }
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = request,
                            contentDescription = targetAlbum.name,
                            error = albumPlaceholder,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // 2. Top-left aligned full-width Titles LazyColumn (higher z-index)
        LazyColumn(
            state = lazyListState,
            flingBehavior = snapFlingBehavior,
            contentPadding = PaddingValues(
                top = topPadding,
                bottom = bottomPadding,
                start = 20.dp + cutoutStart,
                end = 20.dp + cutoutEnd
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (nestedScrollConnection != null) {
                        Modifier.nestedScroll(nestedScrollConnection)
                    } else Modifier
                )
                .then(titlesAnimateModifier)
                .zIndex(10f)
        ) {
            itemsIndexed(albums, key = { _, album -> album.id }) { index, album ->
                val isSelected = index == centerIndex
                val onClickLambda = remember(album.id, onAlbumClick) {
                    { onAlbumClick(album) }
                }
                StaggeredItemWrapper(
                    index = index,
                    categoryKey = categoryKey,
                    detailProgress = detailProgress,
                    isSplashActive = isSplashActive,
                    isCategoryEntranceComplete = isCategoryEntranceComplete
                ) {
                    CompactAlbumTitleItem(
                        album = album,
                        isSelected = isSelected,
                        onClick = onClickLambda
                    )
                }
            }
        }

        // 3. Scrollbar overlay
        SimpleScrollBar(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .zIndex(100f)
                .padding(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding(),
                    end = cutoutEnd
                ),
            listState = lazyListState
        )
    }
}

/**
 * Album title text row for Compact view.
 * Full width layout (no capping on dimensions).
 */
@Composable
fun CompactAlbumTitleItem(
    album: Album,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = album.name,
            style = if (isSelected) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.titleMedium
            },
            color = if (isSelected) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.28f)
            },
            maxLines = if (isSelected) 3 else 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(name = "Portrait", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun AlbumGridCompactPortraitPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumGridCompact(
                albums = samplePreviewAlbums,
                onAlbumClick = {}
            )
        }
    }
}

@Preview(name = "Landscape", showBackground = true, widthDp = 740, heightDp = 360)
@Composable
fun AlbumGridCompactLandscapePreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumGridCompact(
                albums = samplePreviewAlbums,
                onAlbumClick = {}
            )
        }
    }
}

@Preview(name = "Compact", showBackground = true, widthDp = 300, heightDp = 300)
@Composable
fun AlbumGridCompactCompactPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumGridCompact(
                albums = samplePreviewAlbums,
                onAlbumClick = {}
            )
        }
    }
}


private val samplePreviewAlbums = listOf(
    Album("1", "Lorem Ipsum Dolor Sit Amet Consectetur Adipiscing Elit", "Artist 1", 2024, null, 12),
    Album("2", "Sed Do Eiusmod Tempor Incididunt Ut Labore Et Dolore Magna Aliqua", "Artist 2", 2024, null, 10),
    Album("3", "Ut Enim Ad Minim Veniam Quis Nostrud Exercitation Ullamco Laboris Nisi Ut Aliquip Ex Ea Commodo Consequat", "Artist 3", 2024, null, 8),
    Album("4", "Duis Aute Irure Dolor In Reprehenderit In Voluptate Velit Esse Cillum Dolore Eu Fugiat Nulla Pariatur", "Artist 4", 2024, null, 15),
    Album("5", "Excepteur Sint Occaecat Cupidatat Non Proident Sunt In Culpa Qui Officia Deserunt Mollit Anim Id Est Laborum", "Artist 5", 2023, null, 11),
    Album("6", "Curabitur Pretium Tincidunt Lacus Nulla Gravida Orci A Odio Nullam Varius", "Artist 6", 2023, null, 9),
    Album("7", "Fusce Feugiat Malesuada Odio Morbi Nunc Odio Gravida At Cursus Nec Luctus A Lorem", "Artist 7", 2023, null, 14),
    Album("8", "Maecenas Tristique Orci Ac Sem Duis Ultricies Pharetra Magna Donec Accumsan Malesuada Orci", "Artist 8", 2022, null, 10),
    Album("9", "Donec Sit Amet Eros Lorem Ipsum Dolor Sit Amet Consectetur Adipiscing Elit", "Artist 9", 2022, null, 7)
)

private suspend fun PointerInputScope.detectTapOrScroll(
    onTap: () -> Unit,
    onScrollDelta: (Float) -> Unit,
    onFling: (Float) -> Unit
) {
    val touchSlop = viewConfiguration.touchSlop
    val velocityTracker = VelocityTracker()

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        velocityTracker.resetTracking()
        velocityTracker.addPosition(down.uptimeMillis, down.position)

        val pointerId = down.id
        var totalDragY = 0f
        var isDragging = false

        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            val change = event.changes.firstOrNull { it.id == pointerId } ?: break

            velocityTracker.addPosition(change.uptimeMillis, change.position)

            if (change.changedToUp()) {
                if (isDragging) {
                    val velocity = velocityTracker.calculateVelocity().y
                    onFling(-velocity)
                } else {
                    change.consume()
                    onTap()
                }
                break
            }

            val dragDeltaY = change.position.y - change.previousPosition.y
            totalDragY += dragDeltaY

            if (abs(totalDragY) > touchSlop || isDragging) {
                if (!isDragging) {
                    isDragging = true
                }
                change.consume()
                onScrollDelta(-dragDeltaY)
            }
        }
    }
}
