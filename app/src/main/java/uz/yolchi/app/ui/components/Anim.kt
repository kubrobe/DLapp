package uz.yolchi.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.yolchi.app.ui.theme.Motion
import uz.yolchi.app.ui.theme.Palette
import kotlin.math.cos
import kotlin.math.sin

/** Content fades in and springs up, [index] steps after the screen appears. */
fun Modifier.staggerIn(index: Int, stepMs: Long = 60): Modifier = composed {
    val preview = androidx.compose.ui.platform.LocalInspectionMode.current
    var shown by remember { mutableStateOf(preview) }
    LaunchedEffect(Unit) { delay(stepMs * index); shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(320), label = "sa")
    val y by animateFloatAsState(if (shown) 0f else 24f, Motion.springy(), label = "sy")
    graphicsLayer { alpha = a; translationY = y * density }
}

/** A circle and check mark (or cross) that draw themselves, with a soft glow. */
@Composable
fun DrawnMark(success: Boolean, modifier: Modifier = Modifier, size: Dp = 64.dp, color: Color = if (success) Palette.Sage else Palette.Clay) {
    val ring = remember { Animatable(0f) }
    val mark = remember { Animatable(0f) }
    LaunchedEffect(success) {
        ring.snapTo(0f); mark.snapTo(0f)
        ring.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        mark.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
    }
    Canvas(modifier.size(size)) {
        val w = this.size.minDimension
        val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        for (i in 1..4) drawCircle(color.copy(alpha = 0.05f * mark.value), w / 2 + i * 3.dp.toPx(), center)
        drawArc(color, -90f, 360f * ring.value, false, topLeft = Offset(stroke.width, stroke.width),
            size = androidx.compose.ui.geometry.Size(w - stroke.width * 2, w - stroke.width * 2), style = stroke)
        val path = Path().apply {
            if (success) {
                moveTo(w * 0.3f, w * 0.52f); lineTo(w * 0.44f, w * 0.66f); lineTo(w * 0.72f, w * 0.38f)
            } else {
                moveTo(w * 0.35f, w * 0.35f); lineTo(w * 0.65f, w * 0.65f)
                moveTo(w * 0.65f, w * 0.35f); lineTo(w * 0.35f, w * 0.65f)
            }
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val partial = Path()
        measure.getSegment(0f, measure.length * mark.value, partial, true)
        if (!success && mark.value > 0.5f) {
            // the cross is two strokes; draw both progressively
            drawPath(Path().apply { moveTo(w * 0.35f, w * 0.35f); lineTo(w * 0.65f, w * 0.65f) }, color, style = stroke)
            val k = (mark.value - 0.5f) * 2f
            drawLine(color, Offset(w * 0.65f, w * 0.35f), Offset(w * (0.65f - 0.3f * k), w * (0.35f + 0.3f * k)), stroke.width, StrokeCap.Round)
        } else if (!success) {
            val k = mark.value * 2f
            drawLine(color, Offset(w * 0.35f, w * 0.35f), Offset(w * (0.35f + 0.3f * k), w * (0.35f + 0.3f * k)), stroke.width, StrokeCap.Round)
        } else {
            drawPath(partial, color, style = stroke)
        }
    }
}

/** A number that counts up from zero when it first appears. */
@Composable
fun CountUp(target: Int, style: TextStyle, modifier: Modifier = Modifier, prefix: String = "", suffix: String = "", durationMs: Int = 900) {
    val v = remember { Animatable(0f) }
    LaunchedEffect(target) { v.animateTo(target.toFloat(), tween(durationMs, easing = FastOutSlowInEasing)) }
    Text("$prefix${v.value.toInt()}$suffix", style = style, modifier = modifier)
}

/** A few slow sage sparks drifting outward: a quiet celebration, never confetti. */
@Composable
fun Sparks(modifier: Modifier, count: Int = 14) {
    val t = rememberInfiniteTransition(label = "sparks")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "p")
    val seeds = remember { List(count) { i -> Triple((i * 137.5f) % 360f, 0.55f + (i % 5) * 0.09f, (i % 7) / 7f) } }
    Canvas(modifier) {
        val c = center
        val r = size.minDimension / 2
        seeds.forEach { (angle, reach, phase) ->
            val k = (p + phase) % 1f
            val a = Math.toRadians(angle.toDouble())
            val dist = r * (0.35f + reach * 0.6f * k)
            val o = Offset(c.x + (cos(a) * dist).toFloat(), c.y + (sin(a) * dist).toFloat())
            drawCircle(Palette.Sage.copy(alpha = (1f - k) * 0.55f), 2.dp.toPx() * (1f - k * 0.5f), o)
        }
    }
}

/** Gentle repeating breathe, used for the "you are here" lesson ring. */
@Composable
fun rememberBreath(periodMs: Int = 1600): Float {
    val t = rememberInfiniteTransition(label = "breath")
    val v by t.animateFloat(0f, 1f, infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "b")
    return v
}
