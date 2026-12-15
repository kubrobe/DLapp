package uz.yolchi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class Icon { Home, Practice, Signs, Exam, Stats, Close, Lock, Check, Flame, Bolt, Repeat, Target, Book, Cross, Light, Turn, Rail, Tow, Heart, Calendar, ChevronRight, Shuffle }

/** Thin 1.5dp outline icons drawn in code, on a 24-unit grid. */
@Composable
fun LineIcon(icon: Icon, color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val st = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(color, o(x1, y1), o(x2, y2), st.width, StrokeCap.Round)
        fun poly(vararg pts: Float, close: Boolean = false) {
            val p = Path()
            for (i in pts.indices step 2) if (i == 0) p.moveTo(pts[i] * u, pts[i + 1] * u) else p.lineTo(pts[i] * u, pts[i + 1] * u)
            if (close) p.close()
            drawPath(p, color, style = st)
        }
        when (icon) {
            Icon.Home -> { poly(3f, 11f, 12f, 3.5f, 21f, 11f); poly(5.5f, 9.5f, 5.5f, 20f, 18.5f, 20f, 18.5f, 9.5f); poly(10f, 20f, 10f, 14f, 14f, 14f, 14f, 20f) }
            Icon.Practice -> { drawRoundRect(color, o(4f, 6f), Size(16f * u, 14f * u), CornerRadius(2.5f * u), style = st); line(7f, 3.5f, 17f, 3.5f); line(8f, 11f, 16f, 11f); line(8f, 15f, 13f, 15f) }
            Icon.Signs -> { poly(12f, 3.5f, 21f, 19.5f, 3f, 19.5f, close = true); line(12f, 9.5f, 12f, 13.5f); drawCircle(color, 0.9f * u, o(12f, 16.5f)) }
            Icon.Exam -> { drawCircle(color, 8f * u, o(12f, 13f), style = st); line(12f, 13f, 12f, 9f); line(12f, 13f, 15f, 15f); line(10f, 2.5f, 14f, 2.5f) }
            Icon.Stats -> { line(5f, 20f, 5f, 13f); line(10f, 20f, 10f, 8f); line(15f, 20f, 15f, 11f); line(20f, 20f, 20f, 4f) }
            Icon.Close -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
            Icon.Lock -> { drawRoundRect(color, o(5f, 10.5f), Size(14f * u, 10f * u), CornerRadius(2.5f * u), style = st); drawArc(color, 180f, 180f, false, o(8f, 4f), Size(8f * u, 9f * u), style = st); line(8f, 8.5f, 8f, 10.5f); line(16f, 8.5f, 16f, 10.5f) }
            Icon.Check -> poly(5f, 12.5f, 10f, 17.5f, 19f, 7f)
            Icon.Flame -> {
                val p = Path().apply {
                    moveTo(12f * u, 21f * u)
                    cubicTo(7f * u, 21f * u, 5f * u, 17.5f * u, 5.5f * u, 14f * u)
                    cubicTo(6f * u, 10.5f * u, 9f * u, 9f * u, 9.5f * u, 4f * u)
                    cubicTo(12.5f * u, 6f * u, 13.5f * u, 9f * u, 13f * u, 11f * u)
                    cubicTo(14.5f * u, 10f * u, 15f * u, 8.5f * u, 15f * u, 7.5f * u)
                    cubicTo(17.5f * u, 10f * u, 18.8f * u, 13f * u, 18.5f * u, 15f * u)
                    cubicTo(18f * u, 18.5f * u, 15.5f * u, 21f * u, 12f * u, 21f * u)
                    close()
                }
                drawPath(p, color, style = st)
            }
            Icon.Bolt -> poly(13f, 2.5f, 5f, 13.5f, 11.5f, 13.5f, 10.5f, 21.5f, 19f, 10f, 12.5f, 10f, 13f, 2.5f)
            Icon.Repeat -> { poly(4f, 11f, 4f, 9f, 6f, 7f, 19f, 7f); poly(16f, 4f, 19f, 7f, 16f, 10f); poly(20f, 13f, 20f, 15f, 18f, 17f, 5f, 17f); poly(8f, 14f, 5f, 17f, 8f, 20f) }
            Icon.Target -> { drawCircle(color, 8.5f * u, o(12f, 12f), style = st); drawCircle(color, 4.5f * u, o(12f, 12f), style = st); drawCircle(color, 1f * u, o(12f, 12f)) }
            Icon.Book -> { poly(12f, 6.5f, 12f, 20f); poly(12f, 6.5f, 8.5f, 4.5f, 3.5f, 4.5f, 3.5f, 18f, 8.5f, 18f, 12f, 20f, 15.5f, 18f, 20.5f, 18f, 20.5f, 4.5f, 15.5f, 4.5f, 12f, 6.5f) }
            Icon.Cross -> { line(12f, 3f, 12f, 21f); line(3f, 12f, 21f, 12f); drawCircle(color, 3f * u, o(12f, 12f), style = st) }
            Icon.Light -> { drawRoundRect(color, o(8f, 2.5f), Size(8f * u, 19f * u), CornerRadius(3f * u), style = st); drawCircle(color, 1.6f * u, o(12f, 7f), style = st); drawCircle(color, 1.6f * u, o(12f, 12f), style = st); drawCircle(color, 1.6f * u, o(12f, 17f), style = st) }
            Icon.Turn -> { poly(7f, 21f, 7f, 12f, 9f, 9f, 18f, 9f); poly(15f, 5.5f, 18.5f, 9f, 15f, 12.5f) }
            Icon.Rail -> { line(8f, 3f, 5f, 21f); line(16f, 3f, 19f, 21f); line(7f, 8f, 17f, 8f); line(6.3f, 13f, 17.7f, 13f); line(5.5f, 18f, 18.5f, 18f) }
            Icon.Tow -> { drawRoundRect(color, o(2.5f, 10f), Size(8f * u, 6f * u), CornerRadius(1.5f * u), style = st); drawRoundRect(color, o(13.5f, 10f), Size(8f * u, 6f * u), CornerRadius(1.5f * u), style = st); line(10.5f, 13f, 13.5f, 13f); drawCircle(color, 1.4f * u, o(5f, 18f), style = st); drawCircle(color, 1.4f * u, o(19f, 18f), style = st) }
            Icon.Heart -> {
                val p = Path().apply {
                    moveTo(12f * u, 20f * u)
                    cubicTo(4f * u, 14.5f * u, 2.5f * u, 10.5f * u, 3.5f * u, 7.5f * u)
                    cubicTo(4.5f * u, 4.5f * u, 9.5f * u, 3.5f * u, 12f * u, 7.5f * u)
                    cubicTo(14.5f * u, 3.5f * u, 19.5f * u, 4.5f * u, 20.5f * u, 7.5f * u)
                    cubicTo(21.5f * u, 10.5f * u, 20f * u, 14.5f * u, 12f * u, 20f * u)
                    close()
                }
                drawPath(p, color, style = st)
            }
            Icon.Calendar -> { drawRoundRect(color, o(3.5f, 5f), Size(17f * u, 15.5f * u), CornerRadius(2.5f * u), style = st); line(3.5f, 10f, 20.5f, 10f); line(8f, 3f, 8f, 6.5f); line(16f, 3f, 16f, 6.5f) }
            Icon.ChevronRight -> poly(9f, 5.5f, 15.5f, 12f, 9f, 18.5f)
            Icon.Shuffle -> { poly(3f, 7f, 7f, 7f, 15f, 17f, 20f, 17f); poly(3f, 17f, 7f, 17f, 15f, 7f, 20f, 7f); poly(17.5f, 4.5f, 20f, 7f, 17.5f, 9.5f); poly(17.5f, 14.5f, 20f, 17f, 17.5f, 19.5f) }
        }
    }
}

fun topicIcon(id: String): Icon = when (id) {
    "signs" -> Icon.Signs
    "intersections" -> Icon.Cross
    "signals" -> Icon.Light
    "maneuvers" -> Icon.Turn
    "special" -> Icon.Rail
    "general" -> Icon.Book
    "transport" -> Icon.Tow
    else -> Icon.Heart
}
