package io.github.vinaygaykar.mp1.ui.nowplaying

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class NowPlayingVisibilityController(
    private val coroutineScope: CoroutineScope,
    private val slideDistancePx: Float,
    private val nowPlayingOffsetY: Animatable<Float, AnimationVector1D>,
    private val onHiddenStateChange: (Boolean) -> Unit = {}
) {
    /**
     * Slides the collapsed Now Playing view downward below the screen bounds.
     */
    fun hide() {
        onHiddenStateChange(true)
        coroutineScope.launch {
            nowPlayingOffsetY.animateTo(
                targetValue = slideDistancePx,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    /**
     * Slides the collapsed Now Playing view back up into its original screen position.
     */
    fun show() {
        onHiddenStateChange(false)
        coroutineScope.launch {
            nowPlayingOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }
}

@Composable
fun rememberNowPlayingVisibilityController(
    bottomPadding: Dp = 0.dp,
    onNowPlayingOffsetYChange: (Float) -> Unit = {}
): NowPlayingVisibilityController {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    var isHidden by rememberSaveable { mutableStateOf(false) }

    val slideDistancePx = remember(density, bottomPadding) {
        with(density) { (72.dp + bottomPadding).toPx() }
    }

    val nowPlayingOffsetY = remember(slideDistancePx) {
        Animatable(if (isHidden) slideDistancePx else 0f)
    }

    LaunchedEffect(slideDistancePx, isHidden) {
        if (isHidden) {
            nowPlayingOffsetY.snapTo(slideDistancePx)
        }
    }

    LaunchedEffect(nowPlayingOffsetY.value) {
        onNowPlayingOffsetYChange(nowPlayingOffsetY.value)
    }

    return remember(coroutineScope, slideDistancePx, nowPlayingOffsetY) {
        NowPlayingVisibilityController(
            coroutineScope = coroutineScope,
            slideDistancePx = slideDistancePx,
            nowPlayingOffsetY = nowPlayingOffsetY,
            onHiddenStateChange = { isHidden = it }
        )
    }
}
