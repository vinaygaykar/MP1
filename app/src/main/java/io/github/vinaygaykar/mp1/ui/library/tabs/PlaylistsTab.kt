package io.github.vinaygaykar.mp1.ui.library.tabs

import android.content.res.Configuration
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.components.PlaylistBubbleIcon
import io.github.vinaygaykar.mp1.ui.components.StaggeredItemWrapper
import io.github.vinaygaykar.mp1.ui.components.computePlaylistCoverLayout
import io.github.vinaygaykar.mp1.ui.components.playlistSharedElement
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import io.github.vinaygaykar.mp1.ui.theme.RoundedPolygonShape

private const val EMPTY_STATE_MESSAGE = "No Playlists found.\nCreate new or import."
private val PLAYLIST_ERROR_FACES = listOf(
    "( ￣▽￣)/",
    "( •_•)-^",
    "(ノ ◑‿◑)ノ"
)

// 4-Side Cookie Shape using androidx.graphics.shapes.RoundedPolygon
private val FourSideCookiePolygon = RoundedPolygon.star(
    numVerticesPerRadius = 4,
    innerRadius = 0.72f,
    rounding = CornerRounding(radius = 0.28f, smoothing = 0.6f)
)

private val FourSideCookieShape: Shape = RoundedPolygonShape(FourSideCookiePolygon)

@Composable
fun PlaylistGrid(
    playlists: List<Playlist>,
    onCreateClick: () -> Unit,
    onImportClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onPlaylistClick: (Playlist) -> Unit = {},
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false,
    nestedScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState()
) {
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    val itemExitTransition = remember {
        slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        ) + fadeOut(animationSpec = tween(350, easing = FastOutSlowInEasing))
    }
    val itemEnterTransition = remember {
        slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(350, easing = FastOutSlowInEasing)
        ) + fadeIn(animationSpec = tween(350, easing = FastOutSlowInEasing))
    }

    val animateModifier = if (animatedVisibilityScope != null) {
        with(animatedVisibilityScope) {
            Modifier.animateEnterExit(
                exit = itemExitTransition,
                enter = itemEnterTransition
            )
        }
    } else Modifier

    val layoutDirection = LocalLayoutDirection.current
    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val cutoutStart = cutoutPadding.calculateStartPadding(layoutDirection)
    val cutoutEnd = cutoutPadding.calculateEndPadding(layoutDirection)

    val mergedContentPadding = PaddingValues(
        start = 16.dp + cutoutStart,
        top = contentPadding.calculateTopPadding(),
        end = 16.dp + cutoutEnd,
        bottom = contentPadding.calculateBottomPadding()
    )

    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    val columns = when {
        isWideWindow -> 4
        isCompactHeight -> 2
        else -> 2
    }

    val gridState = state
    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = mergedContentPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (nestedScrollConnection != null) {
                        Modifier.nestedScroll(nestedScrollConnection)
                    } else Modifier
                )
        ) {
            // 24.dp Spacer above the list
            item(span = { GridItemSpan(maxLineSpan) }, key = "top_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Always 1st item in the grid: Create new or Import playlist
            item(key = "create_new_playlist") {
                StaggeredItemWrapper(
                    index = 0,
                    modifier = animateModifier,
                    categoryKey = categoryKey,
                    detailProgress = detailProgress,
                    isSplashActive = isSplashActive,
                    isCategoryEntranceComplete = isCategoryEntranceComplete
                ) {
                    CreateAndImportItemCard(
                        onCreateClick = onCreateClick,
                        onImportClick = onImportClick
                    )
                }
            }

            if (playlists.isNotEmpty()) {
                itemsIndexed(
                    items = playlists,
                    key = { _, item -> item.id }
                ) { index, playlist ->
                    val onClickLambda = remember(playlist.id, onPlaylistClick) {
                        { onPlaylistClick(playlist) }
                    }
                    StaggeredItemWrapper(
                        index = index + 1,
                        modifier = animateModifier,
                        categoryKey = categoryKey,
                        detailProgress = detailProgress,
                        isSplashActive = isSplashActive,
                        isCategoryEntranceComplete = isCategoryEntranceComplete
                    ) {
                        PlaylistItemCard(
                            playlist = playlist,
                            onClick = onClickLambda
                        )
                    }
                }
            }
        }

        if (playlists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(mergedContentPadding)
                    .then(animateModifier),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    message = EMPTY_STATE_MESSAGE,
                    faces = PLAYLIST_ERROR_FACES
                )
            }
        }
    }
}

@Composable
fun CreateAndImportItemCard(
    onCreateClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCreateClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            // New Button (6-side cookie shape, 74% size, aligned bottom-start)
            Surface(
                onClick = onCreateClick,
                shape = FourSideCookieShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxSize(0.74f)
                    .align(Alignment.BottomStart)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Playlist",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Import Button (Plain Circle shape, 35% size, shifted inward closer to New icon)
            Surface(
                onClick = onImportClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxSize(0.35f)
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = "Import Playlist",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "New/Import",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PlaylistItemCard(
    playlist: Playlist,
    onClick: () -> Unit = {},
    enableSharedElement: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val coverLayout = remember(playlist.id, playlist.coverAlbums) {
            computePlaylistCoverLayout(playlist.id, playlist.coverAlbums)
        }
        // Single cached bitmap = the shared element that flies to the details cover.
        PlaylistBubbleIcon(
            playlistId = playlist.id,
            playlistName = playlist.name,
            layout = coverLayout,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .then(
                    if (enableSharedElement) {
                        Modifier.playlistSharedElement(key = "playlist_cover_${playlist.id}")
                    } else Modifier
                )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal val samplePreviewPlaylists = listOf(
    Playlist(id = 1, name = "Favorites", songCount = 42),
    Playlist(id = 2, name = "Workout Beats", songCount = 18),
    Playlist(id = 3, name = "Chill Lofi", songCount = 35),
    Playlist(id = 4, name = "Road Trip Hits", songCount = 20),
    Playlist(id = 5, name = "Party Mix", songCount = 50),
    Playlist(id = 6, name = "Night Vibes", songCount = 15),
    Playlist(id = 7, name = "Acoustic Covers", songCount = 28),
    Playlist(id = 8, name = "Focus Instrumentals", songCount = 64)
)

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Playlists Tab - Content
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Playlists Tab - Content",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistGridContentPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistGrid(
                playlists = samplePreviewPlaylists,
                onCreateClick = {},
                onImportClick = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Playlists Tab - Empty State
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Playlists Tab - Empty State",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun PlaylistGridEmptyPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PlaylistGrid(
                playlists = emptyList(),
                onCreateClick = {},
                onImportClick = {}
            )
        }
    }
}


