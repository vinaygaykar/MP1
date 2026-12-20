package io.github.vinaygaykar.mp1.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import io.github.vinaygaykar.mp1.domain.models.PlaylistCoverAlbum
import io.github.vinaygaykar.mp1.domain.models.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Layout Constants (normalized fractions of the icon's side length)
// ---------------------------------------------------------------------------

// --- Bubble Counts & Resolution ---
private const val MAX_ICON_BUBBLES = 5
private const val MAX_EXTRA_BUBBLES = 30
private const val ICON_BITMAP_PX = 480

/** Height of the cover area relative to the icon side, so extras above/below the icon fit. */
const val PLAYLIST_COVER_HEIGHT_FACTOR = 1.5f

/** Height of the cover area relative to the icon side in landscape mode. */
const val PLAYLIST_COVER_LANDSCAPE_HEIGHT_FACTOR = 2.7f

// --- Bubble Dimensions (Diameters) ---
/** Center disc diameter: 48% of icon side. */
private const val CENTER_RADIUS = 0.24f

/** Minimum surrounding icon bubble diameter: 18% of icon side. */
private const val ICON_BUBBLE_MIN_RADIUS = 0.090f

/** Maximum surrounding icon bubble diameter: 30% of icon side. */
private const val ICON_BUBBLE_MAX_RADIUS = 0.150f

/** Minimum extra cover bubble diameter: 15% of icon side. */
private const val EXTRA_BUBBLE_MIN_RADIUS = 0.075f

/** Maximum extra cover bubble diameter: 40% of icon side. */
private const val EXTRA_BUBBLE_MAX_RADIUS = 0.200f

// --- Bubble Placement & Distances ---
/** Minimum distance from center (0.5, 0.5) for extra cover bubbles. */
private const val EXTRA_BUBBLE_MIN_DIST = 0.30f

/** Maximum distance from center (0.5, 0.5) for extra cover bubbles. */
private const val EXTRA_BUBBLE_MAX_DIST = 1.80f

// --- Extra Bubble Placement Bounds (Portrait) ---
/** Extra bubbles horizontal coordinate bounds (minimum X). */
private const val EXTRA_MIN_X = -0.85f

/** Extra bubbles horizontal coordinate bounds (maximum X). */
private const val EXTRA_MAX_X = 1.85f

/** Extra bubbles vertical coordinate bounds (minimum Y). */
private const val EXTRA_MIN_Y = -0.25f

/** Extra bubbles vertical coordinate bounds (maximum Y). */
private const val EXTRA_MAX_Y = 1.25f

// --- Extra Bubble Placement Bounds (Landscape) ---
/** Extra bubbles horizontal coordinate bounds in landscape (minimum X). */
private const val EXTRA_MIN_X_LANDSCAPE = -0.85f

/** Extra bubbles horizontal coordinate bounds in landscape (maximum X). */
private const val EXTRA_MAX_X_LANDSCAPE = 1.85f

/** Extra bubbles vertical coordinate bounds in landscape (minimum Y). */
private const val EXTRA_MIN_Y_LANDSCAPE = -0.85f

/** Extra bubbles vertical coordinate bounds in landscape (maximum Y). */
private const val EXTRA_MAX_Y_LANDSCAPE = 1.85f

/** All coordinates / radii are fractions of the icon's side. (0.5, 0.5) is the box centre. */
data class CoverBubble(
    val cx: Float,
    val cy: Float,
    val radius: Float,
    val artworkUri: Uri?,
    val isSlot: Boolean = false
)

data class PlaylistCoverLayout(
    /** Bubbles baked into the icon bitmap. First one is the dominant (centre) disc. */
    val primary: List<CoverBubble>,
    /** Bubbles that only exist on the details cover and pop in after the transition. */
    val extras: List<CoverBubble>
)

/** Albums of a playlist, dominant first (most songs, ties -> most recently added). */
fun List<Song>.toCoverAlbums(): List<PlaylistCoverAlbum> =
    withIndex()
        .groupBy { it.value.albumId ?: "" }
        .map { (albumId, entries) ->
            PlaylistCoverAlbum(
                albumId = albumId,
                artworkUri = entries.mapNotNull { it.value.artworkUri }.maxByOrNull { it.toString() },
                songCount = entries.size,
                lastPosition = entries.maxOf { it.index }
            )
        }
        .sortedWith(
            compareByDescending<PlaylistCoverAlbum> { it.songCount }
                .thenByDescending { it.lastPosition }
        )

private fun lerpF(a: Float, b: Float, t: Float) = a + (b - a) * t

fun computePlaylistCoverLayout(
    playlistId: Long,
    albums: List<PlaylistCoverAlbum>,
    isLandscape: Boolean = false
): PlaylistCoverLayout {
    val center = albums.firstOrNull()
    val rnd = Random(playlistId)

    val primary = mutableListOf(
        CoverBubble(0.5f, 0.5f, CENTER_RADIUS, center?.artworkUri)
    )

    val totalSongs = albums.sumOf { it.songCount }
    val centerCount = (center?.songCount ?: 1).coerceAtLeast(1)

    // Remaining song count budget per album after allocating 1 disc for each unique album
    val remainingSongCounts = albums.associate {
        it.albumId to (it.songCount - 1).coerceAtLeast(0)
    }.toMutableMap()

    // --- Icon bubbles around the centre disc -------------------------------
    // 1. Unique secondary albums first (up to MAX_ICON_BUBBLES)
    val uniqueIconAlbums = albums.drop(1).take(MAX_ICON_BUBBLES)
    val iconAlbums = uniqueIconAlbums.toMutableList()

    // 2. Fill remaining surrounding icon slots with duplicates if total songs allow
    val maxPrimaryDiscs = minOf(1 + MAX_ICON_BUBBLES, totalSongs)
    val targetIconCount = (maxPrimaryDiscs - 1).coerceAtLeast(0)
    if (iconAlbums.size < targetIconCount) {
        while (iconAlbums.size < targetIconCount) {
            val candidate = albums.firstOrNull { (remainingSongCounts[it.albumId] ?: 0) > 0 } ?: break
            iconAlbums.add(candidate)
            remainingSongCounts[candidate.albumId] = (remainingSongCounts[candidate.albumId] ?: 1) - 1
        }
    }

    // Fewer than 2 songs: reserve a gradient "slot" bubble so a playlist never
    // looks like a single song's circular artwork.
    val isSlot = iconAlbums.isEmpty()
    val albumsToPlace: List<Uri?> = if (isSlot) {
        listOf(null)
    } else {
        iconAlbums.map { it.artworkUri }
    }

    albumsToPlace.forEachIndexed { index, uri ->
        val album = iconAlbums.getOrNull(index)
        val ratio = album?.let { (it.songCount.toFloat() / centerCount).coerceIn(0f, 1f) } ?: 0.5f

        // Surrounding discs radius: random between 18% .. 35% diameter (0.090f .. 0.175f radius)
        val rMin = ICON_BUBBLE_MIN_RADIUS
        val rMax = ICON_BUBBLE_MAX_RADIUS
        val r = lerpF(rMin, rMax, lerpF(rnd.nextFloat(), ratio, 0.4f)).coerceIn(rMin, rMax)

        var placedBubble: CoverBubble? = null

        // Try random angles & distances around center disc (no clipping, no overlap)
        repeat(150) {
            val angleDeg = rnd.nextFloat() * 360f
            val rad = Math.toRadians(angleDeg.toDouble())

            val minDist = CENTER_RADIUS + r + 0.005f
            val maxDist = hypot(0.5f - r - 0.005f, 0.5f - r - 0.005f).coerceAtLeast(minDist)
            val dist = lerpF(minDist, maxDist, rnd.nextFloat())

            val x = 0.5f + dist * cos(rad).toFloat()
            val y = 0.5f + dist * sin(rad).toFloat()

            val inBounds = x in (r + 0.005f)..(1f - r - 0.005f) && y in (r + 0.005f)..(1f - r - 0.005f)
            val noOverlap = inBounds && primary.none { p ->
                hypot(x - p.cx, y - p.cy) < p.radius + r + 0.008f
            }

            if (noOverlap) {
                placedBubble = CoverBubble(x, y, r, uri, isSlot = isSlot)
                return@repeat
            }
        }

        // Fallback: retry with slightly smaller radius if space was tight
        if (placedBubble == null) {
            val rSmaller = r * 0.82f
            repeat(150) {
                val angleDeg = rnd.nextFloat() * 360f
                val rad = Math.toRadians(angleDeg.toDouble())

                val minDist = CENTER_RADIUS + rSmaller + 0.005f
                val maxDist = hypot(0.5f - rSmaller - 0.005f, 0.5f - rSmaller - 0.005f).coerceAtLeast(minDist)
                val dist = lerpF(minDist, maxDist, rnd.nextFloat())

                val x = (0.5f + dist * cos(rad).toFloat()).coerceIn(rSmaller + 0.005f, 1f - rSmaller - 0.005f)
                val y = (0.5f + dist * sin(rad).toFloat()).coerceIn(rSmaller + 0.005f, 1f - rSmaller - 0.005f)

                val noOverlap = primary.none { p ->
                    hypot(x - p.cx, y - p.cy) < p.radius + rSmaller + 0.005f
                }

                if (noOverlap) {
                    placedBubble = CoverBubble(x, y, rSmaller, uri, isSlot = isSlot)
                    return@repeat
                }
            }
        }

        placedBubble?.let { primary += it }
    }

    // --- Extra bubbles (details cover only) --------------------------------
    val placed = primary.toMutableList()
    val extras = mutableListOf<CoverBubble>()
    val extraRnd = Random(playlistId * 31 + 7)

    // 1. Unique extra albums first
    val uniqueExtraAlbums = albums.drop(1 + uniqueIconAlbums.size)
    val extraAlbums = uniqueExtraAlbums.take(MAX_EXTRA_BUBBLES).toMutableList()

    // 2. Fill remaining extra slots with duplicate artwork up to total song count limit
    val maxTotalDiscs = minOf(1 + MAX_ICON_BUBBLES + MAX_EXTRA_BUBBLES, totalSongs)
    val targetExtraCount = (maxTotalDiscs - primary.size).coerceAtLeast(0)
    if (extraAlbums.size < targetExtraCount) {
        while (extraAlbums.size < targetExtraCount) {
            val candidate = albums.firstOrNull { (remainingSongCounts[it.albumId] ?: 0) > 0 } ?: break
            extraAlbums.add(candidate)
            remainingSongCounts[candidate.albumId] = (remainingSongCounts[candidate.albumId] ?: 1) - 1
        }
    }

    val minX = if (isLandscape) EXTRA_MIN_X_LANDSCAPE else EXTRA_MIN_X
    val maxX = if (isLandscape) EXTRA_MAX_X_LANDSCAPE else EXTRA_MAX_X
    val minY = if (isLandscape) EXTRA_MIN_Y_LANDSCAPE else EXTRA_MIN_Y
    val maxY = if (isLandscape) EXTRA_MAX_Y_LANDSCAPE else EXTRA_MAX_Y

    extraAlbums.forEach { a ->
        val ratio = (a.songCount.toFloat() / centerCount).coerceIn(0f, 1f)
        // Blend pseudo-random size with song weight ratio so every bubble gets distinct diameter
        val r = lerpF(
            EXTRA_BUBBLE_MIN_RADIUS,
            EXTRA_BUBBLE_MAX_RADIUS,
            lerpF(extraRnd.nextFloat(), ratio, 0.3f)
        ).coerceIn(EXTRA_BUBBLE_MIN_RADIUS, EXTRA_BUBBLE_MAX_RADIUS)
        repeat(150) {
            val x = lerpF(minX + r, maxX - r, extraRnd.nextFloat())
            val y = lerpF(minY + r, maxY - r, extraRnd.nextFloat())
            val fromCenter = hypot(x - 0.5f, y - 0.5f)
            val free = fromCenter in EXTRA_BUBBLE_MIN_DIST..EXTRA_BUBBLE_MAX_DIST && placed.none {
                hypot(x - it.cx, y - it.cy) < it.radius + r + 0.015f
            }
            if (free) {
                val b = CoverBubble(x, y, r, a.artworkUri)
                placed += b
                extras += b
                return@forEach
            }
        }
    }
    return PlaylistCoverLayout(primary, extras)
}

// ---------------------------------------------------------------------------
// Colours + caches
// ---------------------------------------------------------------------------

/** Same hue source as the details screen theme seed, so gradient and theme agree. */
fun playlistGradientColors(name: String): Pair<Int, Int> {
    val hue = ((name.hashCode().toLong() and 0x7FFFFFFF) % 360).toFloat()
    return ColorUtils.HSLToColor(floatArrayOf(hue, 0.75f, 0.58f)) to
        ColorUtils.HSLToColor(floatArrayOf((hue + 40f) % 360f, 0.80f, 0.40f))
}

/**
 * In-memory cache of composed icon bitmaps (keyed by playlist + layout) and the last layout
 * shown per playlist, so the details screen can start from exactly what the list showed.
 */
object PlaylistCoverCache {
    private val bitmaps = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }
    private val layouts = LruCache<Long, PlaylistCoverLayout>(128)

    fun getBitmap(key: String): ImageBitmap? = bitmaps.get(key)
    fun putBitmap(key: String, bitmap: ImageBitmap) { bitmaps.put(key, bitmap) }
    fun getLayout(playlistId: Long): PlaylistCoverLayout? = layouts.get(playlistId)
    fun putLayout(playlistId: Long, layout: PlaylistCoverLayout) { layouts.put(playlistId, layout) }
}

// ---------------------------------------------------------------------------
// Icon bitmap (the shared element)
// ---------------------------------------------------------------------------

private suspend fun renderPlaylistIcon(
    context: Context,
    layout: PlaylistCoverLayout,
    gradient: Pair<Int, Int>,
    initial: String
): ImageBitmap {
    val size = ICON_BITMAP_PX
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = size * 0.012f
        color = android.graphics.Color.argb(70, 0, 0, 0)
    }
    val loader = context.imageLoader

    // Centre first, bubbles on top.
    layout.primary.forEachIndexed { index, b ->
        val cx = b.cx * size
        val cy = b.cy * size
        val r = b.radius * size

        val art: Bitmap? = b.artworkUri?.let { uri ->
            val request = ImageRequest.Builder(context)
                .data(uri)
                .size((r * 2).roundToInt())
                .allowHardware(false)
                .build()
            (loader.execute(request) as? SuccessResult)?.drawable?.toBitmap()
        }

        fill.reset()
        fill.isAntiAlias = true
        fill.isFilterBitmap = true
        if (art != null) {
            val side = min(art.width, art.height)
            val shader = BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            shader.setLocalMatrix(
                Matrix().apply {
                    postTranslate(-(art.width - side) / 2f, -(art.height - side) / 2f)
                    postScale(2 * r / side, 2 * r / side)
                    postTranslate(cx - r, cy - r)
                }
            )
            fill.shader = shader
        } else {
            fill.shader = LinearGradient(
                cx - r, cy - r, cx + r, cy + r,
                gradient.first, gradient.second, Shader.TileMode.CLAMP
            )
            if (b.isSlot) fill.alpha = 150
        }
        canvas.drawCircle(cx, cy, r, fill)
        canvas.drawCircle(cx, cy, r, ring)

        if (index == 0 && art == null && initial.isNotEmpty()) {
            fill.reset()
            fill.isAntiAlias = true
            fill.color = android.graphics.Color.WHITE
            fill.textAlign = Paint.Align.CENTER
            fill.typeface = Typeface.DEFAULT_BOLD
            fill.textSize = r
            canvas.drawText(initial, cx, cy - (fill.ascent() + fill.descent()) / 2f, fill)
        }
    }
    return bitmap.asImageBitmap()
}

/**
 * The cluster of bubbles as ONE cached image. Used in the playlist list and (same composable,
 * same layout) as the shared element on the details cover.
 */
@Composable
fun PlaylistBubbleIcon(
    playlistId: Long,
    playlistName: String,
    layout: PlaylistCoverLayout,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val key = remember(playlistId, playlistName, layout) {
        "$playlistId|$playlistName|${layout.primary.hashCode()}"
    }
    // Not keyed on `key`: keeps showing the previous bitmap while the new one is composed.
    var image by remember { mutableStateOf(PlaylistCoverCache.getBitmap(key)) }

    LaunchedEffect(key) {
        PlaylistCoverCache.putLayout(playlistId, layout)
        val cached = PlaylistCoverCache.getBitmap(key)
        if (cached != null) {
            image = cached
        } else {
            val gradient = playlistGradientColors(playlistName)
            val initial = playlistName.trim().take(1).uppercase()
            val rendered = withContext(Dispatchers.Default) {
                renderPlaylistIcon(context, layout, gradient, initial)
            }
            PlaylistCoverCache.putBitmap(key, rendered)
            image = rendered
        }
    }

    image?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            filterQuality = FilterQuality.Medium,
            modifier = modifier
        )
    } ?: Spacer(modifier)
}

// ---------------------------------------------------------------------------
// Details cover: icon (shared element) + extra bubbles that pop in as a wave
// ---------------------------------------------------------------------------

private fun popScale(t: Float): Float {
    if (t <= 0f) return 0f
    if (t >= 1f) return 1f
    val s = 1.7f // overshoot
    val p = t - 1f
    return p * p * ((s + 1f) * p + s) + 1f
}

/**
 * @param wave 0f = extras hidden, 1f = all revealed. Bubbles nearer the centre appear first,
 * so animating [wave] 0 -> 1 reads as a circular ripple, and 1 -> 0 plays it in reverse.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PlaylistBubbleCover(
    playlistId: Long,
    playlistName: String,
    layout: PlaylistCoverLayout,
    iconSize: Dp,
    wave: () -> Float,
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false
) {
    val gradient = remember(playlistName) {
        Color(playlistGradientColors(playlistName).first) to Color(playlistGradientColors(playlistName).second)
    }
    val maxDist = remember(layout) {
        layout.extras.maxOfOrNull { hypot(it.cx - 0.5f, it.cy - 0.5f) }?.coerceAtLeast(0.01f) ?: 1f
    }
    val heightFactor = if (isLandscape) PLAYLIST_COVER_LANDSCAPE_HEIGHT_FACTOR else PLAYLIST_COVER_HEIGHT_FACTOR

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(iconSize * heightFactor)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()

                // Fade left edge
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        startX = 0f,
                        endX = size.width * 0.12f
                    ),
                    blendMode = BlendMode.DstOut
                )
                // Fade right edge
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        startX = size.width * 0.88f,
                        endX = size.width
                    ),
                    blendMode = BlendMode.DstOut
                )
                // Fade top edge
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.15f
                    ),
                    blendMode = BlendMode.DstOut
                )
                // Fade bottom edge
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        startY = size.height * 0.85f,
                        endY = size.height
                    ),
                    blendMode = BlendMode.DstOut
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Same box as the list icon; extras are positioned in its coordinate space and
        // may overflow it (nothing here is clipped).
        Box(modifier = Modifier.size(iconSize)) {
            PlaylistBubbleIcon(
                playlistId = playlistId,
                playlistName = playlistName,
                layout = layout,
                modifier = Modifier
                    .fillMaxSize()
                    .playlistSharedElement(key = "playlist_cover_$playlistId")
            )

            layout.extras.forEach { b ->
                val delayFraction = hypot(b.cx - 0.5f, b.cy - 0.5f) / maxDist * 0.6f
                Box(
                    modifier = Modifier
                        .offset(x = iconSize * (b.cx - b.radius), y = iconSize * (b.cy - b.radius))
                        .size(iconSize * (b.radius * 2f))
                        .graphicsLayer {
                            val s = popScale(((wave() - delayFraction) / 0.4f).coerceIn(0f, 1f))
                            scaleX = s
                            scaleY = s
                        }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(gradient.first, gradient.second)))
                ) {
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
