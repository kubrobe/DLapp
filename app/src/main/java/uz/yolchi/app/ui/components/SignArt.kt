package uz.yolchi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val SignRed = Color(0xFFD32F2F)
private val SignBlue = Color(0xFF1E5AAE)
private val SignYellow = Color(0xFFF4C430)
private val SignWhite = Color(0xFFFAFAF7)
private val SignBlack = Color(0xFF151515)

/** Draws a road sign in true-to-life colours. Shapes are simplified but follow the official layout. */
@Composable
fun SignArt(signId: String, modifier: Modifier = Modifier) {
    val tm = rememberTextMeasurer()
    Canvas(modifier) { drawSign(signId, tm) }
}

/** Draws sign [id] centred in [area] (the whole canvas when null). */
fun DrawScope.drawSign(id: String, tm: TextMeasurer, area: Rect? = null) {
    val r = area ?: Rect(0f, 0f, size.width, size.height)
    val s = minOf(r.width, r.height)
    val ox = r.left + (r.width - s) / 2f
    val oy = r.top + (r.height - s) / 2f
    fun p(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

    when (id.first()) {
        'w' -> {
            warningTriangle(s, ox, oy)
            val cx = 0.5f; val cy = 0.67f
            when (id) {
                "w_traffic_light" -> {
                    drawRoundRect(SignBlack, p(cx - 0.07f, cy - 0.2f), Size(0.14f * s, 0.38f * s), CornerRadius(0.04f * s))
                    listOf(SignRed, SignYellow, Color(0xFF2E9E5B)).forEachIndexed { i, c ->
                        drawCircle(c, 0.045f * s, p(cx, cy - 0.13f + i * 0.12f))
                    }
                }
                "w_bend_right" -> {
                    val path = Path().apply {
                        moveTo(p(cx - 0.05f, cy + 0.17f).x, p(0f, cy + 0.17f).y)
                        lineTo(p(cx - 0.05f, 0f).x, p(0f, cy - 0.02f).y)
                        quadraticBezierTo(p(cx - 0.05f, 0f).x, p(0f, cy - 0.15f).y, p(cx + 0.1f, 0f).x, p(0f, cy - 0.19f).y)
                    }
                    drawPath(path, SignBlack, style = Stroke(0.055f * s, cap = StrokeCap.Butt, join = StrokeJoin.Round))
                    arrowHead(p(cx + 0.03f, cy - 0.17f), p(cx + 0.16f, cy - 0.21f), 0.1f * s, SignBlack)
                }
                "w_pedestrian" -> {
                    for (i in 0..3) drawRect(SignBlack, p(cx - 0.17f + i * 0.09f, cy + 0.13f), Size(0.05f * s, 0.035f * s))
                    walker(p(cx, cy - 0.03f), 0.27f * s, SignBlack)
                }
                "w_children" -> {
                    walker(p(cx - 0.07f, cy - 0.01f), 0.3f * s, SignBlack)
                    walker(p(cx + 0.09f, cy + 0.04f), 0.21f * s, SignBlack)
                }
                "w_bump" -> {
                    drawLine(SignBlack, p(cx - 0.2f, cy + 0.12f), p(cx + 0.2f, cy + 0.12f), 0.04f * s)
                    val hump = Path().apply {
                        moveTo(p(cx - 0.13f, 0f).x, p(0f, cy + 0.12f).y)
                        cubicTo(p(cx - 0.06f, 0f).x, p(0f, cy - 0.06f).y, p(cx + 0.06f, 0f).x, p(0f, cy - 0.06f).y, p(cx + 0.13f, 0f).x, p(0f, cy + 0.12f).y)
                        close()
                    }
                    drawPath(hump, SignBlack)
                }
                "w_roundabout" -> roundArrows(p(cx, cy + 0.02f), 0.13f * s, SignBlack, 0.038f * s)
                "w_danger" -> {
                    drawLine(SignBlack, p(cx, cy - 0.17f), p(cx, cy + 0.06f), 0.07f * s, StrokeCap.Round)
                    drawCircle(SignBlack, 0.04f * s, p(cx, cy + 0.15f))
                }
                "w_rail_barrier" -> {
                    for (i in 0..4) drawRect(SignBlack, p(cx - 0.2f + i * 0.09f, cy - 0.12f), Size(0.035f * s, 0.27f * s))
                    drawRect(SignBlack, p(cx - 0.22f, cy - 0.07f), Size(0.44f * s, 0.035f * s))
                    drawRect(SignBlack, p(cx - 0.22f, cy + 0.05f), Size(0.44f * s, 0.035f * s))
                }
            }
        }
        'p' -> when (id) {
            "p_main", "p_main_end" -> {
                rotate(45f, Offset(ox + s / 2, oy + s / 2)) {
                    val o = 0.16f; val w = 1f - 2 * o
                    drawRoundRect(SignWhite, p(o, o), Size(w * s, w * s), CornerRadius(0.03f * s))
                    drawRoundRect(SignBlack, p(o, o), Size(w * s, w * s), CornerRadius(0.03f * s), style = Stroke(0.012f * s))
                    val i = 0.27f; val wi = 1f - 2 * i
                    drawRect(SignYellow, p(i, i), Size(wi * s, wi * s))
                }
                if (id == "p_main_end") {
                    for (k in -1..1) {
                        val d = k * 0.07f
                        drawLine(SignBlack, p(0.3f + d, 0.7f + d), p(0.7f + d, 0.3f + d), 0.025f * s)
                    }
                }
            }
            "p_give_way" -> {
                val path = Path().apply {
                    moveTo(p(0.06f, 0.14f).x, p(0.06f, 0.14f).y)
                    lineTo(p(0.94f, 0.14f).x, p(0.94f, 0.14f).y)
                    lineTo(p(0.5f, 0.9f).x, p(0.5f, 0.9f).y)
                    close()
                }
                drawPath(path, SignRed)
                val inner = Path().apply {
                    moveTo(p(0.23f, 0.24f).x, p(0.23f, 0.24f).y)
                    lineTo(p(0.77f, 0.24f).x, p(0.77f, 0.24f).y)
                    lineTo(p(0.5f, 0.71f).x, p(0.5f, 0.71f).y)
                    close()
                }
                drawPath(inner, SignWhite)
            }
            "p_stop" -> {
                val path = Path()
                for (i in 0 until 8) {
                    val a = (PI / 8 + i * PI / 4).toFloat()
                    val pt = Offset(ox + s / 2 + cos(a) * s * 0.47f, oy + s / 2 + sin(a) * s * 0.47f)
                    if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                path.close()
                drawPath(path, SignRed)
                drawPath(path, SignWhite, style = Stroke(0.02f * s))
                centeredText(tm, "STOP", p(0.5f, 0.5f), (s * 0.24f), SignWhite)
            }
        }
        'x' -> {
            val blueField = id == "x_no_stopping" || id == "x_no_parking"
            when (id) {
                "x_no_entry" -> {
                    drawCircle(SignRed, 0.46f * s, p(0.5f, 0.5f))
                    drawRect(SignWhite, p(0.22f, 0.43f), Size(0.56f * s, 0.14f * s))
                    return
                }
                else -> prohibitoryCircle(s, ox, oy, if (blueField) SignBlue else SignWhite)
            }
            when (id) {
                "x_speed_40" -> centeredText(tm, "40", p(0.5f, 0.5f), s * 0.36f, SignBlack)
                "x_no_overtaking" -> {
                    car(p(0.36f, 0.52f), 0.2f * s, SignRed)
                    car(p(0.64f, 0.52f), 0.2f * s, SignBlack)
                }
                "x_no_stopping" -> {
                    drawLine(SignRed, p(0.24f, 0.24f), p(0.76f, 0.76f), 0.09f * s)
                    drawLine(SignRed, p(0.76f, 0.24f), p(0.24f, 0.76f), 0.09f * s)
                }
                "x_no_parking" -> drawLine(SignRed, p(0.24f, 0.24f), p(0.76f, 0.76f), 0.09f * s)
                "x_no_left" -> {
                    arrow(listOf(p(0.56f, 0.76f), p(0.56f, 0.46f), p(0.32f, 0.46f)), 0.07f * s, 0.18f * s, SignBlack)
                    slash(s, ox, oy)
                }
                "x_no_uturn" -> {
                    val pts = mutableListOf(p(0.6f, 0.76f), p(0.6f, 0.46f))
                    for (k in 1..10) {
                        val a = (k / 10f) * PI.toFloat()
                        pts += p(0.48f + 0.12f * cos(a), 0.46f - 0.12f * sin(a))
                    }
                    pts += p(0.36f, 0.6f)
                    arrow(pts, 0.065f * s, 0.17f * s, SignBlack)
                    slash(s, ox, oy)
                }
                "x_no_pedestrians" -> {
                    walker(p(0.5f, 0.5f), 0.44f * s, SignBlack)
                    slash(s, ox, oy)
                }
            }
        }
        'm' -> {
            drawCircle(SignBlue, 0.47f * s, p(0.5f, 0.5f))
            drawCircle(SignWhite, 0.47f * s, p(0.5f, 0.5f), style = Stroke(0.02f * s))
            val w = 0.08f * s; val h = 0.2f * s
            when (id) {
                "m_straight" -> arrow(listOf(p(0.5f, 0.8f), p(0.5f, 0.2f)), w, h, SignWhite)
                "m_right" -> arrow(listOf(p(0.38f, 0.8f), p(0.38f, 0.46f), p(0.8f, 0.46f)), w, h, SignWhite)
                "m_straight_right" -> {
                    arrow(listOf(p(0.4f, 0.82f), p(0.4f, 0.2f)), w, h, SignWhite)
                    arrow(listOf(p(0.4f, 0.6f), p(0.52f, 0.5f), p(0.82f, 0.5f)), w, h, SignWhite)
                }
                "m_roundabout" -> roundArrows(p(0.5f, 0.5f), 0.24f * s, SignWhite, 0.065f * s)
                "m_keep_right" -> arrow(listOf(p(0.3f, 0.3f), p(0.72f, 0.72f)), w, h, SignWhite)
                "m_min_speed" -> centeredText(tm, "50", p(0.5f, 0.5f), s * 0.36f, SignWhite)
            }
        }
        'i' -> {
            if (id == "i_town_start" || id == "i_town_end") {
                drawRoundRect(SignWhite, p(0.03f, 0.27f), Size(0.94f * s, 0.46f * s), CornerRadius(0.04f * s))
                drawRoundRect(SignBlack, p(0.06f, 0.3f), Size(0.88f * s, 0.4f * s), CornerRadius(0.03f * s), style = Stroke(0.015f * s))
                centeredText(tm, "TOSHKENT", p(0.5f, 0.5f), s * 0.13f, SignBlack)
                if (id == "i_town_end") drawLine(SignRed, p(0.1f, 0.66f), p(0.9f, 0.34f), 0.05f * s)
                return
            }
            drawRoundRect(SignBlue, p(0.05f, 0.05f), Size(0.9f * s, 0.9f * s), CornerRadius(0.07f * s))
            drawRoundRect(SignWhite, p(0.08f, 0.08f), Size(0.84f * s, 0.84f * s), CornerRadius(0.05f * s), style = Stroke(0.015f * s))
            when (id) {
                "i_one_way" -> arrow(listOf(p(0.5f, 0.84f), p(0.5f, 0.18f)), 0.13f * s, 0.26f * s, SignWhite)
                "i_parking" -> centeredText(tm, "P", p(0.5f, 0.5f), s * 0.6f, SignWhite)
                "i_dead_end" -> {
                    drawRect(SignWhite, p(0.43f, 0.32f), Size(0.14f * s, 0.52f * s))
                    drawRect(SignRed, p(0.24f, 0.2f), Size(0.52f * s, 0.12f * s))
                }
                "i_crosswalk" -> {
                    val tri = Path().apply {
                        moveTo(p(0.5f, 0.14f).x, p(0.5f, 0.14f).y)
                        lineTo(p(0.88f, 0.84f).x, p(0.88f, 0.84f).y)
                        lineTo(p(0.12f, 0.84f).x, p(0.12f, 0.84f).y)
                        close()
                    }
                    drawPath(tri, SignWhite)
                    for (k in 0..3) drawRect(SignBlack, p(0.27f + k * 0.13f, 0.75f), Size(0.07f * s, 0.04f * s))
                    walker(p(0.5f, 0.52f), 0.36f * s, SignBlack)
                }
            }
        }
    }
}

private fun DrawScope.warningTriangle(s: Float, ox: Float, oy: Float) {
    val h = sqrt(3f) / 2f * 0.92f
    val top = 0.5f - h / 2f + 0.06f
    val verts = listOf(0.5f to top, 0.96f to top + h, 0.04f to top + h)
    val gx = verts.map { it.first }.average().toFloat()
    val gy = verts.map { it.second }.average().toFloat()
    fun tri(scale: Float) = Path().apply {
        verts.forEachIndexed { i, (x, y) ->
            val px = ox + (gx + (x - gx) * scale) * s
            val py = oy + (gy + (y - gy) * scale) * s
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(tri(1f), SignRed)
    drawPath(tri(0.68f), SignWhite)
}

private fun DrawScope.prohibitoryCircle(s: Float, ox: Float, oy: Float, field: Color) {
    val c = Offset(ox + s / 2, oy + s / 2)
    drawCircle(SignRed, 0.47f * s, c)
    drawCircle(field, 0.37f * s, c)
}

private fun DrawScope.slash(s: Float, ox: Float, oy: Float) {
    drawLine(SignRed, Offset(ox + 0.24f * s, oy + 0.24f * s), Offset(ox + 0.76f * s, oy + 0.76f * s), 0.08f * s)
}

/** A polyline arrow with a filled head at the last point. */
private fun DrawScope.arrow(points: List<Offset>, width: Float, head: Float, color: Color) {
    val last = points.last()
    val prev = points[points.size - 2]
    val ang = atan2(last.y - prev.y, last.x - prev.x)
    val stop = Offset(last.x - cos(ang) * head * 0.6f, last.y - sin(ang) * head * 0.6f)
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size - 1) lineTo(points[i].x, points[i].y)
        lineTo(stop.x, stop.y)
    }
    drawPath(path, color, style = Stroke(width, join = StrokeJoin.Round))
    arrowHead(prev, last, head, color)
}

private fun DrawScope.arrowHead(from: Offset, tip: Offset, size: Float, color: Color) {
    val ang = atan2(tip.y - from.y, tip.x - from.x)
    val back = Offset(tip.x - cos(ang) * size, tip.y - sin(ang) * size)
    val nx = -sin(ang) * size * 0.55f
    val ny = cos(ang) * size * 0.55f
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(back.x + nx, back.y + ny)
        lineTo(back.x - nx, back.y - ny)
        close()
    }
    drawPath(path, color)
}

/** Three arrows chasing each other anticlockwise, as on the roundabout signs. */
private fun DrawScope.roundArrows(c: Offset, r: Float, color: Color, width: Float) {
    for (k in 0 until 3) {
        val start = k * 120f + 10f
        val pts = (0..12).map { i ->
            val a = Math.toRadians((start + i * 8.0)).toFloat()
            Offset(c.x + r * cos(a), c.y - r * sin(a))
        }
        arrow(pts, width, width * 2.2f, color)
    }
}

/** A simple walking person: head, body, arms, legs. [h] is the full height. */
private fun DrawScope.walker(center: Offset, h: Float, color: Color) {
    val w = h * 0.09f
    val head = Offset(center.x + h * 0.04f, center.y - h * 0.4f)
    drawCircle(color, h * 0.1f, head)
    val neck = Offset(center.x + h * 0.02f, center.y - h * 0.26f)
    val hip = Offset(center.x - h * 0.02f, center.y + h * 0.06f)
    drawLine(color, neck, hip, w, StrokeCap.Round)
    drawLine(color, Offset(neck.x, neck.y + h * 0.06f), Offset(center.x + h * 0.2f, center.y - h * 0.02f), w * 0.8f, StrokeCap.Round)
    drawLine(color, Offset(neck.x, neck.y + h * 0.06f), Offset(center.x - h * 0.17f, center.y - h * 0.06f), w * 0.8f, StrokeCap.Round)
    drawLine(color, hip, Offset(center.x + h * 0.18f, center.y + h * 0.45f), w, StrokeCap.Round)
    drawLine(color, hip, Offset(center.x - h * 0.17f, center.y + h * 0.45f), w, StrokeCap.Round)
}

/** A car seen from behind. [w] is its width. */
private fun DrawScope.car(center: Offset, w: Float, color: Color) {
    val h = w * 0.5f
    drawRoundRect(color, Offset(center.x - w / 2, center.y - h / 2), Size(w, h), CornerRadius(w * 0.12f))
    val roof = Path().apply {
        moveTo(center.x - w * 0.36f, center.y - h / 2)
        lineTo(center.x - w * 0.24f, center.y - h * 1.25f)
        lineTo(center.x + w * 0.24f, center.y - h * 1.25f)
        lineTo(center.x + w * 0.36f, center.y - h / 2)
        close()
    }
    drawPath(roof, color)
    drawRect(color, Offset(center.x - w * 0.44f, center.y + h / 2 - 1f), Size(w * 0.2f, h * 0.45f))
    drawRect(color, Offset(center.x + w * 0.24f, center.y + h / 2 - 1f), Size(w * 0.2f, h * 0.45f))
}

private fun DrawScope.centeredText(tm: TextMeasurer, text: String, center: Offset, px: Float, color: Color) {
    val style = TextStyle(color = color, fontSize = (px / density / fontScale).sp, fontWeight = FontWeight.Bold)
    val layout = tm.measure(text, style)
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}
