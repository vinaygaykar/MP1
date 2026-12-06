package io.github.vinaygaykar.mp1.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DynamicThemeHelper {

    suspend fun extractSeedColor(context: Context, model: Any?): Color? {
        if (model == null) return null
        if (model is String && model.isBlank()) return null
        return withContext(Dispatchers.IO) {
            try {
                val loader = context.imageLoader
                val request = ImageRequest.Builder(context)
                    .data(model)
                    .allowHardware(false)
                    .size(128, 128)
                    .build()

                val result = loader.execute(request)
                if (result is SuccessResult) {
                    val bitmap = (result.drawable as? BitmapDrawable)?.bitmap
                    if (bitmap != null) {
                        extractSeedColorFromBitmap(bitmap)
                    } else null
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    fun extractSeedColorFromBitmap(bitmap: Bitmap): Color? {
        val palette = Palette.from(bitmap)
            .maximumColorCount(24)
            .generate()
        val swatch = palette.swatches
            .filter { it.hsl[1] > 0.25f }
            .maxByOrNull { it.population * it.hsl[1] }
            ?: palette.dominantSwatch
        return swatch?.let { Color(it.rgb) }
    }

    fun createDynamicColorScheme(seedColor: Color, isDark: Boolean): ColorScheme =
        dynamicColorScheme(
            seedColor = seedColor,
            isDark = isDark,
            isAmoled = false,
            style = PaletteStyle.Vibrant
        )
}
