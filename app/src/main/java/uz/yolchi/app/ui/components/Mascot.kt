package uz.yolchi.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import uz.yolchi.app.ui.theme.Motion
import uz.yolchi.app.ui.theme.Palette

enum class Mood { Calm, Happy, Sad, Cheer }

/**
 * "Yo‘lchi", the mascot: a small car drawn as a 1.5dp cream line, seen from the front.
 * Its headlights are the eyes, the grille is the mouth. It bobs gently and reacts to answers.
 */
@Composable
fun Mascot(mood: Mood, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "bob")
    val bob by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val blink by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3800), RepeatMode.Restart), label = "blink")
    val smile by animateFloatAsState(
        when (mood) { Mood.Happy, Mood.Cheer -> 1f; Mood.Calm -> 0.45f; Mood.Sad -> -0.6f }, Motion.springy(), label = "smile",
    )
    val jump by animateFloatAsState(if (mood == Mood.Cheer) 1f else 0f, Motion.springy(), label = "jump")

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(1.5.dp.toPx() * (w / 64.dp.toPx()).coerceIn(1f, 2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val dy = -bob * h * 0.03f - jump * h * 0.06f
        fun o(x: Float, y: Float) = Offset(x * w, y * h + dy)

        // Roof
        val roof = Path().apply {
            moveTo(o(0.24f, 0.42f).x, o(0f, 0.42f).y)
            lineTo(o(0.32f, 0.2f).x, o(0f, 0.2f).y)
            lineTo(o(0.68f, 0.2f).x, o(0f, 0.2f).y)
            lineTo(o(0.76f, 0.42f).x, o(0f, 0.42f).y)
        }
        drawPath(roof, Palette.Cream, style = stroke)
        // Windscreen line
        drawLine(Palette.Muted, o(0.3f, 0.36f), o(0.7f, 0.36f), stroke.width, StrokeCap.Round)
        // Body
        drawRoundRect(Palette.Cream, o(0.12f, 0.42f), Size(0.76f * w, 0.32f * h), androidx.compose.ui.geometry.CornerRadius(0.1f * w), style = stroke)
        // Wheels
        drawLine(Palette.Cream, o(0.2f, 0.74f), o(0.2f, 0.84f), stroke.width * 2.2f, StrokeCap.Round)
        drawLine(Palette.Cream, o(0.8f, 0.74f), o(0.8f, 0.84f), stroke.width * 2.2f, StrokeCap.Round)
        // Headlight eyes
        val eyeOpen = if (blink > 0.96f) 0.15f else 1f
        listOf(0.3f, 0.7f).forEach { x ->
            drawCircle(Palette.Cream, 0.075f * w, o(x, 0.54f), style = stroke)
            drawOval(
                Palette.Sage,
                topLeft = Offset(o(x, 0.54f).x - 0.03f * w, o(x, 0.54f).y - 0.03f * w * eyeOpen),
                size = Size(0.06f * w, 0.06f * w * eyeOpen),
            )
        }
        // Grille mouth
        val mouth = Path().apply {
            moveTo(o(0.42f, 0.64f).x, o(0f, 0.64f).y)
            quadraticBezierTo(o(0.5f, 0f).x, o(0f, 0.64f + 0.08f * smile).y, o(0.58f, 0f).x, o(0f, 0.64f).y)
        }
        drawPath(mouth, Palette.Cream, style = stroke)
        // Ground shadow line
        drawLine(Palette.Muted.copy(alpha = 0.5f), Offset(w * (0.26f + bob * 0.03f), h * 0.93f), Offset(w * (0.74f - bob * 0.03f), h * 0.93f), stroke.width, StrokeCap.Round)
    }
}
