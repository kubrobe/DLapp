package uz.yolchi.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import uz.yolchi.app.data.Scene
import uz.yolchi.app.data.SceneVehicle
import kotlin.math.atan2

private val Ground = Color(0xFF14170F)
private val Asphalt = Color(0xFF2E2E2C)
private val Paint = Color(0xFFE9E6DC)
private val Rail = Color(0xFF8A857A)

private val carColors = mapOf(
    "A" to Color(0xFFC0503F), "B" to Color(0xFF4A7AB5), "C" to Color(0xFFE6DFCF),
    "D" to Color(0xFFD7A945), "E" to Color(0xFF6F9A68), "T" to Color(0xFFD7A945),
)

private const val W = 0.34f // road width (two lanes)
private const val HALF = W / 2f

/** Unit vector pointing from the centre out along an arm. */
private fun dir(arm: String) = when (arm) {
    "N" -> Offset(0f, -1f); "S" -> Offset(0f, 1f); "E" -> Offset(1f, 0f); else -> Offset(-1f, 0f)
}

/** Lateral offset of the lane that drives INTO the junction from [arm] (right-hand traffic). */
private fun inLane(arm: String) = when (arm) {
    "S" -> Offset(W / 4, 0f); "N" -> Offset(-W / 4, 0f); "E" -> Offset(0f, -W / 4); else -> Offset(0f, W / 4)
}

private fun outLane(arm: String) = Offset(-inLane(arm).x, -inLane(arm).y)

/**
 * Draws a road situation. Vehicles show their intended path as an arrow; the arrows gently
 * flow so the picture feels alive, like the animated questions in the real exam.
 */
@Composable
fun SceneArt(scene: Scene, modifier: Modifier = Modifier) {
    val tm = rememberTextMeasurer()
    val t = rememberInfiniteTransition(label = "scene")
    val flow by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "flow")
    val blink by t.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "blink")
    Canvas(modifier) { drawScene(scene, tm, flow, blink > 0.5f) }
}

private fun DrawScope.drawScene(sc: Scene, tm: TextMeasurer, flow: Float, blinkOn: Boolean) {
    val s = size.minDimension
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    fun pt(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)
    fun p(o: Offset) = pt(o.x, o.y)
    val c = Offset(0.5f, 0.5f)

    drawRoundRect(Ground, pt(0f, 0f), Size(s, s), CornerRadius(0.05f * s))

    val isJunction = sc.arms.size > 2 || (sc.arms.toSet() != setOf("N", "S") && sc.arms.toSet() != setOf("E", "W"))

    // Asphalt
    sc.arms.forEach { a ->
        val d = dir(a)
        val r = when (a) {
            "N" -> Rect(pt(0.5f - HALF, 0f), pt(0.5f + HALF, 0.5f + HALF))
            "S" -> Rect(pt(0.5f - HALF, 0.5f - HALF), pt(0.5f + HALF, 1f))
            "E" -> Rect(pt(0.5f - HALF, 0.5f - HALF), pt(1f, 0.5f + HALF))
            else -> Rect(pt(0f, 0.5f - HALF), pt(0.5f + HALF, 0.5f + HALF))
        }
        drawRect(Asphalt, r.topLeft, r.size)
    }

    // Tram rails
    sc.rails.forEach { a ->
        val d = dir(a)
        val lat = Offset(d.y, d.x)
        listOf(-0.05f, -0.025f, 0.025f, 0.05f).forEach { k ->
            val from = c + lat * k
            val to = c + d * 0.5f + lat * k
            drawLine(Rail, p(from), p(to), 0.006f * s)
        }
    }

    // Centre and edge lines, stop lines
    sc.arms.forEach { a ->
        val d = dir(a)
        val start = if (isJunction) c + d * HALF else c
        val end = c + d * 0.5f
        val effect = PathEffect.dashPathEffect(floatArrayOf(0.035f * s, 0.03f * s))
        when (sc.center) {
            "solid" -> drawLine(Paint, p(start), p(end), 0.008f * s)
            "double" -> {
                val lat = Offset(d.y, d.x) * 0.008f
                drawLine(Paint, p(start + lat), p(end + lat), 0.006f * s)
                drawLine(Paint, p(start - lat), p(end - lat), 0.006f * s)
            }
            else -> drawLine(Paint, p(start), p(end), 0.006f * s, pathEffect = effect)
        }
        if (isJunction) {
            // stop line across the incoming lane
            val lane = inLane(a)
            val sp = c + d * (HALF + 0.01f)
            val half = Offset(lane.x.coerceIn(-1f, 1f), lane.y.coerceIn(-1f, 1f))
            drawLine(Paint.copy(alpha = 0.8f), p(sp), p(sp + half * 2f), 0.008f * s)
        }
    }

    // Zebra crossings
    sc.crosswalks.forEach { a ->
        val d = dir(a)
        val lat = Offset(d.y, d.x)
        val mid = c + d * (HALF + 0.06f)
        for (k in -3..3) {
            val o = mid + lat * (k * 0.045f)
            val rectCenter = p(o)
            val sz = if (d.x == 0f) Size(0.022f * s, 0.07f * s) else Size(0.07f * s, 0.022f * s)
            drawRect(Paint.copy(alpha = 0.85f), Offset(rectCenter.x - sz.width / 2, rectCenter.y - sz.height / 2), sz)
        }
    }

    // Level crossing
    sc.railway?.let { state ->
        val y = 0.3f
        drawLine(Rail, pt(0f, y - 0.02f), pt(1f, y - 0.02f), 0.007f * s)
        drawLine(Rail, pt(0f, y + 0.02f), pt(1f, y + 0.02f), 0.007f * s)
        var x = 0.02f
        while (x < 1f) { drawLine(Rail.copy(alpha = 0.6f), pt(x, y - 0.035f), pt(x, y + 0.035f), 0.01f * s); x += 0.045f }
        // barrier on the right side of the incoming (northbound) lane
        val pivot = pt(0.5f + HALF + 0.04f, y + 0.09f)
        if (state == "down") {
            val end = pt(0.5f, y + 0.09f)
            val seg = (pivot.x - end.x) / 6
            for (i in 0 until 6) {
                val col = if (i % 2 == 0) Color(0xFFD9483B) else Paint
                drawLine(col, Offset(pivot.x - i * seg, pivot.y), Offset(pivot.x - (i + 1) * seg, pivot.y), 0.018f * s)
            }
        } else {
            drawLine(Color(0xFFD9483B), pivot, Offset(pivot.x, pivot.y - 0.12f * s), 0.018f * s)
        }
        // flashing red signal
        val light = pt(0.5f + HALF + 0.09f, y + 0.13f)
        drawRoundRect(Color(0xFF0E0E0E), Offset(light.x - 0.04f * s, light.y - 0.02f * s), Size(0.08f * s, 0.04f * s), CornerRadius(0.02f * s))
        val on = state == "down"
        drawCircle(if (on && blinkOn) Color(0xFFE5483A) else Color(0xFF3A2020), 0.013f * s, Offset(light.x - 0.02f * s, light.y))
        drawCircle(if (on && !blinkOn) Color(0xFFE5483A) else Color(0xFF3A2020), 0.013f * s, Offset(light.x + 0.02f * s, light.y))
    }

    // Peds on crossings
    sc.peds.forEach { ped ->
        val d = dir(ped.at)
        val across = if (d.x == 0f) Offset(1f, 0f) else Offset(0f, 1f)
        val sign = if (ped.side == "E" || ped.side == "S") 1f else -1f
        val pos = c + d * (HALF + 0.06f) + across * (sign * 0.08f)
        drawCircle(Color(0xFFE6DFCF), 0.024f * s, p(pos))
        drawCircle(Color(0xFF2B2B2B), 0.012f * s, p(pos))
    }

    // Signs and lights at the right-hand corner of each arm
    sc.signs.groupBy { it.at }.forEach { (a, list) ->
        list.forEachIndexed { i, sign ->
            val anchor = cornerFor(a) + dir(a) * (i * 0.13f)
            val sz = 0.12f * s
            val cen = p(anchor)
            drawCircle(Color.Black.copy(alpha = 0.35f), sz * 0.62f, cen)
            drawSign(sign.id, tm, Rect(cen.x - sz / 2, cen.y - sz / 2, cen.x + sz / 2, cen.y + sz / 2))
        }
    }
    sc.lights.forEach { (a, state) ->
        val offset = sc.signs.count { it.at == a }
        val anchor = cornerFor(a) + dir(a) * (offset * 0.13f)
        drawTrafficLight(p(anchor), s, state, blinkOn, horizontal = a == "E" || a == "W")
    }

    // Vehicles and paths
    sc.vehicles.forEach { v -> drawVehiclePath(v, s, ::p, flow) }
    sc.vehicles.forEach { v -> drawVehicle(v, s, ::p, tm) }
}

private fun cornerFor(arm: String): Offset {
    val k = HALF + 0.08f
    return when (arm) {
        "S" -> Offset(0.5f + k, 0.5f + k)
        "N" -> Offset(0.5f - k, 0.5f - k)
        "E" -> Offset(0.5f + k, 0.5f - k)
        else -> Offset(0.5f - k, 0.5f + k)
    }
}

private fun DrawScope.drawTrafficLight(at: Offset, s: Float, state: String, blinkOn: Boolean, horizontal: Boolean) {
    val w = 0.05f * s
    val h = 0.13f * s
    val size = if (horizontal) Size(h, w) else Size(w, h)
    drawRoundRect(Color(0xFF0B0B0B), Offset(at.x - size.width / 2, at.y - size.height / 2), size, CornerRadius(0.015f * s))
    drawRoundRect(Color(0x33FFFFFF), Offset(at.x - size.width / 2, at.y - size.height / 2), size, CornerRadius(0.015f * s), style = Stroke(0.004f * s))
    val red = state == "red" || state == "red_yellow"
    val yellow = state == "yellow" || state == "red_yellow" || (state == "yellow_flash" && blinkOn)
    val green = state == "green"
    val colors = listOf(
        if (red) Color(0xFFE5483A) else Color(0xFF3A2020),
        if (yellow) Color(0xFFF0B93A) else Color(0xFF3A3220),
        if (green) Color(0xFF4CC27A) else Color(0xFF1E3326),
    )
    colors.forEachIndexed { i, col ->
        val k = (i - 1) * 0.04f * s
        val o = if (horizontal) Offset(at.x + k, at.y) else Offset(at.x, at.y + k)
        drawCircle(col, 0.015f * s, o)
    }
}

private fun vehicleCenter(v: SceneVehicle): Offset {
    val d = dir(v.from)
    val lane = if (v.lane == "left") outLane(v.from) else inLane(v.from)
    val len = if (v.type == "tram") 0.2f else if (v.type == "truck") 0.15f else 0.11f
    val gap = 0.025f + len / 2 + v.back * 0.15f
    val laneOffset = if (v.type == "tram") Offset(lane.x * 0.3f, lane.y * 0.3f) else lane
    return Offset(0.5f, 0.5f) + d * (HALF + gap) + laneOffset
}

private fun DrawScope.drawVehiclePath(v: SceneVehicle, s: Float, p: (Offset) -> Offset, flow: Float) {
    if (v.to == v.from) return
    val d = dir(v.from)
    val start = vehicleCenter(v) - d * 0.07f
    val col0 = (carColors[v.id] ?: Paint).copy(alpha = 0.9f)
    if (v.to == "pass") {
        // overtaking manoeuvre on a straight N–S road, coming from S
        val lx = start.x - W / 2
        val path = Path().apply {
            moveTo(p(start).x, p(start).y)
            cubicTo(p(Offset(start.x, start.y - 0.1f)).x, p(Offset(start.x, start.y - 0.1f)).y,
                p(Offset(lx, start.y - 0.08f)).x, p(Offset(lx, start.y - 0.08f)).y,
                p(Offset(lx, start.y - 0.2f)).x, p(Offset(lx, start.y - 0.2f)).y)
            lineTo(p(Offset(lx, 0.1f)).x, p(Offset(lx, 0.1f)).y)
        }
        val dash = 0.03f * s
        drawPath(path, col0, style = Stroke(0.012f * s, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.8f), -flow * dash * 1.8f)))
        val tip = p(Offset(lx, 0.06f))
        val hs = 0.045f * s
        drawPath(Path().apply { moveTo(tip.x, tip.y); lineTo(tip.x - hs * 0.55f, tip.y + hs); lineTo(tip.x + hs * 0.55f, tip.y + hs); close() }, col0)
        return
    }
    val c = Offset(0.5f, 0.5f)
    val exitDir = dir(v.to)
    val exitLane = if (v.type == "tram") outLane(v.to) * 0.3f else outLane(v.to)
    val end = c + exitDir * (HALF + 0.12f) + exitLane
    val straight = exitDir.x == -d.x && exitDir.y == -d.y
    val path = Path().apply {
        moveTo(p(start).x, p(start).y)
        if (straight) lineTo(p(end).x, p(end).y)
        else {
            // control point where entry and exit lanes cross
            val ctrl = if (d.x == 0f) Offset(start.x, end.y) else Offset(end.x, start.y)
            quadraticBezierTo(p(ctrl).x, p(ctrl).y, p(end).x, p(end).y)
        }
    }
    val col = (carColors[v.id] ?: Paint).copy(alpha = 0.9f)
    val dash = 0.03f * s
    drawPath(
        path, col,
        style = Stroke(0.012f * s, cap = StrokeCap.Round, join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.8f), -flow * dash * 1.8f)),
    )
    // arrow head
    val prev = if (straight) start else if (d.x == 0f) Offset(start.x, end.y) else Offset(end.x, start.y)
    val tip = p(end + exitDir * 0.03f)
    val from = p(prev)
    val ang = atan2(tip.y - from.y, tip.x - from.x)
    val hs = 0.045f * s
    val back = Offset(tip.x - kotlin.math.cos(ang) * hs, tip.y - kotlin.math.sin(ang) * hs)
    val nx = -kotlin.math.sin(ang) * hs * 0.55f
    val ny = kotlin.math.cos(ang) * hs * 0.55f
    drawPath(Path().apply { moveTo(tip.x, tip.y); lineTo(back.x + nx, back.y + ny); lineTo(back.x - nx, back.y - ny); close() }, col)
}

private fun DrawScope.drawVehicle(v: SceneVehicle, s: Float, p: (Offset) -> Offset, tm: TextMeasurer) {
    val center = p(vehicleCenter(v))
    val d = dir(v.from)
    // vehicles point toward the centre (opposite to the arm direction)
    val heading = Math.toDegrees(atan2(-d.y.toDouble(), -d.x.toDouble())).toFloat() + 90f
    val len = (if (v.type == "tram") 0.2f else if (v.type == "truck") 0.15f else 0.11f) * s
    val wid = (if (v.type == "tram" || v.type == "truck") 0.075f else 0.065f) * s
    val body = when (v.type) {
        "emergency" -> Color(0xFFEDEAE2)
        "truck" -> Color(0xFF8E8A80)
        else -> carColors[v.id] ?: Paint
    }
    rotate(heading, center) {
        drawRoundRect(Color.Black.copy(alpha = 0.4f), Offset(center.x - wid / 2 + 2, center.y - len / 2 + 3), Size(wid, len), CornerRadius(wid * 0.3f))
        drawRoundRect(body, Offset(center.x - wid / 2, center.y - len / 2), Size(wid, len), CornerRadius(wid * 0.3f))
        if (v.type == "car" || v.type == "emergency") {
            // windscreen
            drawRoundRect(Color(0xFF1C2228), Offset(center.x - wid * 0.38f, center.y - len * 0.3f), Size(wid * 0.76f, len * 0.18f), CornerRadius(wid * 0.1f))
            drawRoundRect(Color(0xFF1C2228).copy(alpha = 0.8f), Offset(center.x - wid * 0.36f, center.y + len * 0.22f), Size(wid * 0.72f, len * 0.12f), CornerRadius(wid * 0.1f))
        }
        if (v.type == "emergency") {
            drawRoundRect(Color(0xFF3B7BE0), Offset(center.x - wid * 0.4f, center.y - len * 0.05f), Size(wid * 0.38f, len * 0.1f), CornerRadius(2f))
            drawRoundRect(Color(0xFFE0483B), Offset(center.x + wid * 0.02f, center.y - len * 0.05f), Size(wid * 0.38f, len * 0.1f), CornerRadius(2f))
        }
        if (v.type == "tram") {
            for (k in 0..2) drawLine(Color.Black.copy(alpha = 0.25f), Offset(center.x - wid / 2, center.y - len / 2 + len * (k + 1) / 4), Offset(center.x + wid / 2, center.y - len / 2 + len * (k + 1) / 4), 2f)
        }
    }
    // roof label, upright
    val dark = body.red + body.green + body.blue > 2.1f
    val style = TextStyle(color = if (dark) Color(0xFF151515) else Color.White, fontSize = (0.045f * s / density / fontScale).sp, fontWeight = FontWeight.Bold)
    val layout = tm.measure(v.id, style)
    val badge = 0.034f * s
    drawCircle((if (dark) Color.White else Color.Black).copy(alpha = 0.25f), badge, center)
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}

