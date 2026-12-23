package io.github.vinaygaykar.mp1.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private const val MAX_NEW_SONG_DISCS = 10
private const val APPEAR_MILLIS = 600
private const val HOLD_MILLIS = 400L
private const val MERGE_MILLIS = 500

/**
 * Playlist icon with one disc per new song: the discs pop in, wait, then move into the icon
 * and fade out. [onFinished] is called when the sequence ends.
 */
@Composable
fun PlaylistAddAnimation(
    playlist: Playlist,
    songs: List<Song>,
    iconSize: Dp,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = remember(playlist.id, playlist.coverAlbums) {
        computePlaylistCoverLayout(playlist.id, playlist.coverAlbums)
    }
    // Same placement and sizing rules as the details cover, random on each showing
    val discs = remember(layout, songs) {
        val shown = songs.take(MAX_NEW_SONG_DISCS)
        val albumCounts = shown.groupingBy { it.albumId }.eachCount()
        val maxCount = albumCounts.values.maxOrNull() ?: 1
        placeExtraBubbles(
            discs = shown.map { it.artworkUri to albumCounts.getValue(it.albumId).toFloat() / maxCount },
            occupied = layout.primary,
            rnd = Random(Random.nextLong())
        )
    }
    val maxDist = remember(discs) {
        discs.maxOfOrNull { hypot(it.cx - 0.5f, it.cy - 0.5f) }?.coerceAtLeast(0.01f) ?: 1f
    }

    val wave = remember { Animatable(0f) }
    val merge = remember { Animatable(0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    android.util.Log.d("PlaylistAdd", "songs=${songs.size} discs=${discs.size}")

    LaunchedEffect(Unit) {
        wave.animateTo(1f, tween(APPEAR_MILLIS, easing = LinearEasing))
        delay(HOLD_MILLIS)
        merge.animateTo(1f, tween(MERGE_MILLIS, easing = FastOutSlowInEasing))
        currentOnFinished()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(iconSize * PLAYLIST_COVER_HEIGHT_FACTOR)
            .coverEdgeFade(),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(iconSize)) {
            PlaylistBubbleIcon(
                playlistId = playlist.id,
                playlistName = playlist.name,
                layout = layout,
                modifier = Modifier.fillMaxSize()
            )

            discs.forEach { b ->
                val delayFraction = hypot(b.cx - 0.5f, b.cy - 0.5f) / maxDist * 0.6f
                Box(
                    modifier = Modifier
                        .offset(x = iconSize * (b.cx - b.radius), y = iconSize * (b.cy - b.radius))
                        .size(iconSize * (b.radius * 2f))
                        .graphicsLayer {
                            val progress = merge.value
                            val pop = popScale(((wave.value - delayFraction) / 0.4f).coerceIn(0f, 1f))
                            val scale = pop * (1f - 0.6f * progress)
                            scaleX = scale
                            scaleY = scale
                            translationX = (0.5f - b.cx) * iconSize.toPx() * progress
                            translationY = (0.5f - b.cy) * iconSize.toPx() * progress
                            alpha = 1f - progress * progress
                        }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    // Stays visible if the artwork is missing or fails to load
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.fillMaxSize(0.55f)
                    )
                    if (b.artworkUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(b.artworkUri)
                                .size(160)
                                .crossfade(false)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
