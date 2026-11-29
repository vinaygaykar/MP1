package io.github.vinaygaykar.mp1.ui.nowplaying

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

class NowPlayingVisibilityController(
    private val onHide: () -> Unit = {},
    private val onShow: () -> Unit = {}
) {
    /**
     * Slides the collapsed Now Playing view downward below the screen bounds.
     */
    fun hide() {
        onHide()
    }

    /**
     * Slides the collapsed Now Playing view back up into its original screen position.
     */
    fun show() {
        onShow()
    }
}

@Composable
fun rememberNowPlayingVisibilityController(
    bottomPadding: Dp = 0.dp,
    onNowPlayingOffsetYChange: (Float) -> Unit = {}
): NowPlayingVisibilityController {
    val density = LocalDensity.current
    var isHidden by rememberSaveable { mutableStateOf(false) }

    val slideDistancePx = remember(density, bottomPadding) {
        with(density) { (72.dp + bottomPadding).toPx() }
    }

    val targetOffsetY = if (isHidden) slideDistancePx else 0f
    val nowPlayingOffsetY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "now_playing_offset"
    )

    LaunchedEffect(nowPlayingOffsetY) {
        onNowPlayingOffsetYChange(nowPlayingOffsetY)
    }

    return remember(slideDistancePx) {
        NowPlayingVisibilityController(
            onHide = { isHidden = true },
            onShow = { isHidden = false }
        )
    }
}
