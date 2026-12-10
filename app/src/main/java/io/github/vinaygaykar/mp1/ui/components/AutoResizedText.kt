package io.github.vinaygaykar.mp1.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp

@Composable
fun AutoResizedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 2,
    minFontSize: TextUnit = 18.sp,
    maxFontSize: TextUnit = 40.sp,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    // Old behavior: style.fontSize acts as an upper cap
    val cappedMax =
        if (style.fontSize.isSp && style.fontSize.value < maxFontSize.value) style.fontSize else maxFontSize
    val safeMax = if (cappedMax.value < minFontSize.value) minFontSize else cappedMax

    // Keep line height proportional to the fitted size by using em
    val rawLineHeight = if (!lineHeight.isUnspecified) lineHeight else style.lineHeight
    val emLineHeight = when {
        rawLineHeight.isEm -> rawLineHeight

        rawLineHeight.isSp && style.fontSize.isSp && style.fontSize.value > 0f ->
            (rawLineHeight.value / style.fontSize.value).em

        else -> 1.15.em
    }

    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = overflow,
        style = style.copy(
            lineHeight = emLineHeight,
            letterSpacing = if (style.letterSpacing.isUnspecified) (-0.03).em else style.letterSpacing,
        ),
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = safeMax,
            stepSize = 0.5.sp,
        ),
    )
}