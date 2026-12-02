package io.github.vinaygaykar.mp1.ui.components

import android.content.res.Configuration
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme
import io.github.vinaygaykar.mp1.utils.collectArtistNames
import io.github.vinaygaykar.mp1.utils.joinArtistsForDisplay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SongListItemTrailingContent {
    KEBAB_MENU,
    DRAG_HANDLE,
}

@Composable
fun SongListItem(
    song: Song,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFastScrolling: Boolean = false,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    showTrackNumber: Boolean = false,
    containerColor: Color = Color.Transparent,
    trailingContent: SongListItemTrailingContent = SongListItemTrailingContent.KEBAB_MENU,
    dragModifier: Modifier = Modifier,
    onDragStart: (() -> Unit)? = null,
    onDrag: ((Float) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    onMoreClick: (Offset, IntSize) -> Unit = { _, _ -> },
    onSlideLeft: (() -> Unit)? = null,
    slideLeftIcon: ImageVector? = null,
    slideLeftInitialColor: Color = Color.Transparent,
    slideLeftTargetColor: Color = MaterialTheme.colorScheme.primary,
) {
    val displayArtist = remember(song.artistsDisplayString, song.artist) {
        song.artistsDisplayString.ifBlank { song.artist.ifBlank { "Unknown Artist" } }
    }

    SongListItemContent(
        title = song.title,
        subtitle = displayArtist,
        artworkUri = song.artworkUri,
        trackNumber = song.trackNumber,
        onClick = onClick,
        modifier = modifier,
        isFastScrolling = isFastScrolling,
        isSelected = isSelected,
        isSelectionMode = isSelectionMode,
        showTrackNumber = showTrackNumber,
        containerColor = containerColor,
        trailingContent = trailingContent,
        dragModifier = dragModifier,
        onDragStart = onDragStart,
        onDrag = onDrag,
        onDragEnd = onDragEnd,
        onLongClick = onLongClick,
        onMoreClick = onMoreClick,
        onSlideLeft = onSlideLeft,
        slideLeftIcon = slideLeftIcon,
        slideLeftInitialColor = slideLeftInitialColor,
        slideLeftTargetColor = slideLeftTargetColor,
    )
}

@Composable
fun MediaItemListItem(
    mediaItem: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFastScrolling: Boolean = false,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    showTrackNumber: Boolean = false,
    containerColor: Color = Color.Transparent,
    trailingContent: SongListItemTrailingContent = SongListItemTrailingContent.KEBAB_MENU,
    dragModifier: Modifier = Modifier,
    onDragStart: (() -> Unit)? = null,
    onDrag: ((Float) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    onMoreClick: (Offset, IntSize) -> Unit = { _, _ -> },
    onSlideLeft: (() -> Unit)? = null,
    slideLeftIcon: ImageVector? = null,
    slideLeftInitialColor: Color = Color.Transparent,
    slideLeftTargetColor: Color = MaterialTheme.colorScheme.primary,
) {
    val rawTitle = mediaItem.mediaMetadata.title?.toString() ?: ""
    val rawArtist = mediaItem.mediaMetadata.artist?.toString() ?: ""

    val title = remember(rawTitle) {
        rawTitle.ifBlank { "Unknown Track" }
    }

    val displayArtist = remember(rawArtist, rawTitle) {
        val artistList = collectArtistNames(rawArtist, rawTitle)
        if (artistList.isNotEmpty()) {
            artistList.joinArtistsForDisplay()
        } else {
            rawArtist.ifBlank { "Unknown Artist" }
        }
    }

    SongListItemContent(
        title = title,
        subtitle = displayArtist,
        artworkUri = mediaItem.mediaMetadata.artworkUri,
        trackNumber = null,
        onClick = onClick,
        modifier = modifier,
        isFastScrolling = isFastScrolling,
        isSelected = isSelected,
        isSelectionMode = isSelectionMode,
        showTrackNumber = showTrackNumber,
        containerColor = containerColor,
        trailingContent = trailingContent,
        dragModifier = dragModifier,
        onDragStart = onDragStart,
        onDrag = onDrag,
        onDragEnd = onDragEnd,
        onLongClick = onLongClick,
        onMoreClick = onMoreClick,
        onSlideLeft = onSlideLeft,
        slideLeftIcon = slideLeftIcon,
        slideLeftInitialColor = slideLeftInitialColor,
        slideLeftTargetColor = slideLeftTargetColor,
    )
}

@Composable
private fun SlideableContainer(
    onSlideLeft: () -> Unit,
    slideLeftIcon: ImageVector?,
    slideLeftInitialColor: Color,
    slideLeftTargetColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable (itemModifier: Modifier, defaultContainerColor: Color) -> Unit,
) {
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { 96.dp.toPx() }
    val maxSwipePx = with(density) { 160.dp.toPx() }
    val offsetX = remember { Animatable(0f) }

    val currentOnSlideLeft by rememberUpdatedState(onSlideLeft)
    val progress = (abs(offsetX.value) / thresholdPx).coerceIn(0f, 1f)
    val backgroundColor = lerp(
        slideLeftInitialColor,
        slideLeftTargetColor,
        progress,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RectangleShape),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(backgroundColor),
            contentAlignment = Alignment.CenterEnd,
        ) {
            if (slideLeftIcon != null) {
                val iconTint = MaterialTheme.colorScheme.contentColorFor(backgroundColor)
                    .takeOrElse {
                        lerp(
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            MaterialTheme.colorScheme.onPrimary,
                            progress,
                        )
                    }

                Icon(
                    imageVector = slideLeftIcon,
                    contentDescription = "Slide left action",
                    tint = iconTint,
                    modifier = Modifier
                        .padding(end = 24.dp)
                        .graphicsLayer {
                            alpha = progress
                            scaleX = 0.7f + (0.3f * progress)
                            scaleY = 0.7f + (0.3f * progress)
                        },
                )
            }
        }

        content(
            Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                if (abs(offsetX.value) >= thresholdPx) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                    currentOnSlideLeft()
                                }
                                offsetX.animateTo(0f)
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                offsetX.animateTo(0f)
                            }
                        },
                    ) { change, dragAmount ->
                        val targetOffset = (offsetX.value + dragAmount).coerceIn(-maxSwipePx, 0f)
                        if (targetOffset != offsetX.value) {
                            change.consume()
                            coroutineScope.launch {
                                offsetX.snapTo(targetOffset)
                            }
                        }
                    }
                },
            if (offsetX.value != 0f) MaterialTheme.colorScheme.surface else Color.Transparent,
        )
    }
}

@Composable
private fun SongListItemContent(
    title: String,
    subtitle: String,
    artworkUri: Any?,
    trackNumber: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFastScrolling: Boolean = false,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    showTrackNumber: Boolean = false,
    containerColor: Color = Color.Transparent,
    trailingContent: SongListItemTrailingContent = SongListItemTrailingContent.KEBAB_MENU,
    dragModifier: Modifier = Modifier,
    onDragStart: (() -> Unit)? = null,
    onDrag: ((Float) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    onMoreClick: (Offset, IntSize) -> Unit = { _, _ -> },
    onSlideLeft: (() -> Unit)? = null,
    slideLeftIcon: ImageVector? = null,
    slideLeftInitialColor: Color = Color.Transparent,
    slideLeftTargetColor: Color = MaterialTheme.colorScheme.primary,
) {
    val context = LocalContext.current
    val view = LocalView.current

    var artworkOffsetInRoot by remember { mutableStateOf(Offset.Zero) }
    var artworkSizePx by remember { mutableStateOf(IntSize.Zero) }

    val imageRequest = remember(artworkUri) {
        artworkUri?.let {
            ImageRequest.Builder(context)
                .data(it)
                .size(144, 144)
                .precision(Precision.INEXACT)
                .crossfade(enable = false)
                .build()
        }
    }

    val itemContent = @Composable { itemModifier: Modifier, defaultContainerColor: Color ->
        ListItem(
            headlineContent = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = { Text(subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .onGloballyPositioned { coordinates ->
                            artworkOffsetInRoot = coordinates.positionInRoot()
                            artworkSizePx = coordinates.size
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (showTrackNumber) {
                        val trackNumberText = remember(trackNumber) {
                            trackNumber?.toString() ?: "-"
                        }
                        Text(
                            text = trackNumberText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    } else if (isFastScrolling || (imageRequest == null)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        val musicPlaceholder = rememberVectorPainter(Icons.Default.MusicNote)
                        AsyncImage(
                            model = imageRequest,
                            contentDescription = null,
                            error = musicPlaceholder,
                            placeholder = musicPlaceholder,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            },
            trailingContent = {
                if (isSelectionMode) {
                    IconButton(onClick = onLongClick) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = if (isSelected) "Selected" else "Unselected",
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    when (trailingContent) {
                        SongListItemTrailingContent.KEBAB_MENU -> {
                            IconButton(
                                onClick = {
                                    onMoreClick(artworkOffsetInRoot, artworkSizePx)
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        SongListItemTrailingContent.DRAG_HANDLE -> {
                            val currentOnDragStart by rememberUpdatedState(onDragStart)
                            val currentOnDrag by rememberUpdatedState(onDrag)
                            val currentOnDragEnd by rememberUpdatedState(onDragEnd)

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .then(dragModifier)
                                    .then(
                                        if (onDrag != null) {
                                            Modifier.pointerInput(Unit) {
                                                detectVerticalDragGestures(
                                                    onDragStart = { currentOnDragStart?.invoke() },
                                                    onDragEnd = { currentOnDragEnd?.invoke() },
                                                    onDragCancel = { currentOnDragEnd?.invoke() },
                                                ) { change, dragAmount ->
                                                    change.consume()
                                                    currentOnDrag?.invoke(dragAmount)
                                                }
                                            }
                                        } else Modifier,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DragIndicator,
                                    contentDescription = "Drag to reorder",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            },
            colors = ListItemDefaults.colors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                else if (containerColor != Color.Transparent) containerColor
                else defaultContainerColor,
            ),
            modifier = itemModifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onLongClick()
                        } else {
                            onClick()
                        }
                    },
                    onLongClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onLongClick()
                    },
                ),
        )
    }

    if (onSlideLeft != null) {
        SlideableContainer(
            onSlideLeft = onSlideLeft,
            slideLeftIcon = slideLeftIcon,
            slideLeftInitialColor = slideLeftInitialColor,
            slideLeftTargetColor = slideLeftTargetColor,
            modifier = modifier,
        ) { itemModifier, defaultContainerColor ->
            itemContent(itemModifier, defaultContainerColor)
        }
    } else {
        itemContent(modifier, Color.Transparent)
    }
}

private val samplePreviewSong = Song(
    id = "1",
    uri = Uri.EMPTY,
    title = "Lorem ipsum dolor sit amet",
    artist = "Consectetur adipiscing elit",
    album = "Sed do eiusmod tempor",
    durationMs = 230000L,
    trackNumber = 1,
    discNumber = 1,
    year = 2024,
    artworkUri = null,
    fileName = "lorem_ipsum.mp3",
    lastModified = 0L,
    artistsDisplayString = "Lorem Ipsum, Dolor Sit Amet",
)

@Preview(
    name = "Normal - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Normal - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SongListItemNormalPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface {
            SongListItem(
                song = samplePreviewSong,
                onClick = {},
                isSelected = false,
                isSelectionMode = false,
            )
        }
    }
}

@Preview(
    name = "Selected - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Selected - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SongListItemSelectedPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface {
            SongListItem(
                song = samplePreviewSong,
                onClick = {},
                isSelected = true,
                isSelectionMode = true,
            )
        }
    }
}

@Preview(
    name = "Track Number 4 Digits - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Track Number 4 Digits - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SongListItemTrackNumberLongPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface {
            SongListItem(
                song = samplePreviewSong.copy(trackNumber = 1234),
                onClick = {},
                showTrackNumber = true,
            )
        }
    }
}

@Preview(
    name = "Drag Handle - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Drag Handle - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SongListItemDragHandlePreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface {
            SongListItem(
                song = samplePreviewSong,
                onClick = {},
                trailingContent = SongListItemTrailingContent.DRAG_HANDLE,
            )
        }
    }
}

@Preview(
    name = "Slide Left - Light",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Slide Left - Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SongListItemSlideLeftPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface {
            SongListItem(
                song = samplePreviewSong,
                onClick = {},
                onSlideLeft = {},
                slideLeftIcon = Icons.Default.CheckCircle,
                slideLeftInitialColor = MaterialTheme.colorScheme.surfaceVariant,
                slideLeftTargetColor = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
