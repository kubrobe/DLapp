package uz.yolchi.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.yolchi.app.ui.theme.Motion
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

/** Soft sage glow drawn behind an element (medium strength, never above 35%). */
fun Modifier.sageGlow(alpha: Float, radius: Dp): Modifier = drawBehind {
    if (alpha <= 0f) return@drawBehind
    val r = radius.toPx()
    for (i in 1..5) {
        val spread = i * 4.dp.toPx()
        drawRoundRect(
            color = Palette.Sage.copy(alpha = alpha * 0.06f * (6 - i)),
            topLeft = androidx.compose.ui.geometry.Offset(-spread, -spread),
            size = androidx.compose.ui.geometry.Size(size.width + spread * 2, size.height + spread * 2),
            cornerRadius = CornerRadius(r + spread),
            style = Stroke(4.dp.toPx()),
        )
    }
}

/**
 * Frosted glass panel: 8% white surface, 1px hairline, faint top highlight.
 * When [onClick] is set it brightens and its border glows sage while pressed.
 */
@Composable
fun Glass(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    borderColor: Color? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val active = pressed || selected
    val fill by animateColorAsState(if (active) Palette.GlassBright else Palette.Glass, Motion.springy(), label = "fill")
    val border by animateColorAsState(
        borderColor ?: if (active) Palette.Sage.copy(alpha = 0.55f) else Palette.Hairline, Motion.springy(), label = "border",
    )
    val glow by animateFloatAsState(if (pressed) 1f else 0f, tween(180), label = "glow")
    val shape: Shape = RoundedCornerShape(radius)
    Column(
        modifier
            .sageGlow(glow * 0.3f, radius)
            .clip(shape)
            .background(fill)
            .drawBehind {
                drawLine(Palette.Highlight, androidx.compose.ui.geometry.Offset(radius.toPx(), 0.5f), androidx.compose.ui.geometry.Offset(size.width - radius.toPx(), 0.5f), 1.dp.toPx())
            }
            .border(1.dp, border, shape)
            .then(
                if (onClick != null) Modifier.clickable(source, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                } else Modifier
            )
            .padding(padding),
        content = content,
    )
}

enum class ButtonKind { Primary, Secondary, Solid }

/** Glass button with a sage label (primary), cream label (secondary) or solid sage fill for one critical action. */
@Composable
fun GlassButton(
    text: String,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(12.dp)
    val bg = when (kind) {
        ButtonKind.Solid -> if (pressed) Palette.SageHover else Palette.Sage
        else -> if (pressed) Palette.GlassBright else Palette.Glass
    }
    val fg = when (kind) {
        ButtonKind.Primary -> Palette.Sage
        ButtonKind.Secondary -> Palette.Cream
        ButtonKind.Solid -> Palette.OnSage
    }
    val glow by animateFloatAsState(if (pressed && enabled) 1f else 0f, tween(160), label = "g")
    Box(
        modifier
            .height(54.dp)
            .sageGlow(glow * 0.3f, 12.dp)
            .clip(shape)
            .background(if (enabled) bg else Palette.Glass)
            .border(1.dp, if (pressed && kind != ButtonKind.Solid) Palette.Sage.copy(alpha = 0.5f) else Palette.Hairline, shape)
            .clickable(source, indication = null, enabled = enabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = Type.bodyMedium.copy(color = if (enabled) fg else Palette.Muted),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}

/** Thin rounded progress bar: sage fill on a glass track. */
@Composable
fun SageBar(progress: Float, modifier: Modifier = Modifier, height: Dp = 6.dp, color: Color = Palette.Sage) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), Motion.springy(), label = "bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Palette.Glass)
    ) {
        Box(
            Modifier
                .fillMaxWidth(p)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

@Composable
fun BoxWithBg(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.background(Palette.Black), content = content)
}
