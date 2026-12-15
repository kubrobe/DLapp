package uz.yolchi.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import uz.yolchi.app.ui.theme.Palette
import kotlin.random.Random

private fun noiseTile(size: Int = 160): ImageBitmap {
    val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
    val px = IntArray(size * size)
    val rnd = Random(7)
    for (i in px.indices) {
        val v = rnd.nextInt(256)
        val a = rnd.nextInt(40, 110)
        px[i] = (a shl 24) or (v shl 16) or (v shl 8) or v
    }
    bmp.setPixels(px, 0, size, 0, 0, size, size)
    return bmp.asImageBitmap()
}

/** Film grain overlay. With [breathing] it slowly pulses, which is also the loading state. */
@Composable
fun Grain(modifier: Modifier = Modifier.fillMaxSize(), opacity: Float = 0.07f, breathing: Boolean = false) {
    val tile = remember { noiseTile() }
    val brush = remember { ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated)) }
    val alpha = if (breathing) {
        val t = rememberInfiniteTransition(label = "grain")
        val a by t.animateFloat(opacity * 0.6f, opacity * 1.6f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse), label = "a")
        a
    } else opacity
    Canvas(modifier) { drawRect(brush, alpha = alpha) }
}

/** Soft radial glow for special moments (onboarding, results). */
@Composable
fun HeroGlow(modifier: Modifier = Modifier.fillMaxSize(), color: Color = Palette.Sage, strength: Float = 0.22f, centerY: Float = 0.3f) {
    Canvas(modifier) {
        drawRect(
            Brush.radialGradient(
                listOf(color.copy(alpha = strength), Color.Transparent),
                center = Offset(size.width / 2, size.height * centerY),
                radius = size.width * 0.9f,
            )
        )
    }
}
