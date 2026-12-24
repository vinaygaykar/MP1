package io.github.vinaygaykar.mp1.ui.components

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.domain.models.Song
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_NEW_SONG_DISCS = 10
private const val APPEAR_MILLIS = 600
private const val HOLD_MILLIS = 400L
private const val MERGE_MILLIS = 500

// All distances and sizes are fractions of the icon's side
private const val DISC_MIN_RADIUS = 0.075f
private const val DISC_MAX_RADIUS = 0.200f
private const val RING_INNER_DIST = 0.30f
private const val RING_BASE_DIST = 0.60f
private const val RING_DIST_PER_SONG = 0.05f
private const val MAX_HALF_WIDTH = 1.1f
private const val MAX_HALF_HEIGHT = 0.9f
private const val PLACEMENT_ATTEMPTS = 200

/** Places one disc per slice of a band around the icon. The band widens with the disc count. */
private fun placeRingBubbles(
    discs: List<Pair<Uri?, Float>>,
    occupied: List<CoverBubble>,
    rnd: Random
): List<CoverBubble> {
    val placed = occupied.toMutableList()
    val fullTurn = 2f * PI.toFloat()
    val slice = fullTurn / discs.size.coerceAtLeast(1)
    val rotation = rnd.nextFloat() * fullTurn
    val outerDist = RING_BASE_DIST + RING_DIST_PER_SONG * discs.size

    return discs.mapIndexedNotNull { index, (uri, ratio) ->
        val mix = rnd.nextFloat() * 0.7f + ratio * 0.3f
        val radius = DISC_MIN_RADIUS + (DISC_MAX_RADIUS - DISC_MIN_RADIUS) * mix

        (0 until PLACEMENT_ATTEMPTS * 2).firstNotNullOfOrNull { attempt ->
            // If its own slice is full, try any angle with a slightly smaller disc
            val fallback = attempt >= PLACEMENT_ATTEMPTS
            val r = if (fallback) radius * 0.75f else radius
            val angle = if (fallback) {
                rnd.nextFloat() * fullTurn
            } else {
                rotation + slice * (index + (rnd.nextFloat() - 0.5f) * 0.6f)
            }
            // Widen the band gradually when a disc does not fit
            val maxDist = outerDist + 0.1f * ((attempt % PLACEMENT_ATTEMPTS) / 40)
            val dist = RING_INNER_DIST + (maxDist - RING_INNER_DIST) * rnd.nextFloat()
            val x = 0.5f + dist * cos(angle)
            val y = 0.5f + dist * sin(angle)

            val fits = abs(x - 0.5f) + r <= MAX_HALF_WIDTH &&
                abs(y - 0.5f) + r <= MAX_HALF_HEIGHT &&
                placed.none { hypot(x - it.cx, y - it.cy) < it.radius + r + 0.015f }

            if (fits) CoverBubble(x, y, r, uri) else null
        }?.also { placed += it }
    }
}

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
    val discs = remember(layout, songs) {
        val shown = songs.take(MAX_NEW_SONG_DISCS)
        val albumCounts = shown.groupingBy { it.albumId }.eachCount()
        val maxCount = albumCounts.values.maxOrNull() ?: 1
        placeRingBubbles(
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
            .height(iconSize * (MAX_HALF_HEIGHT * 2f)),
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
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(width = 1.dp, color = Color.Black, shape = CircleShape),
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
