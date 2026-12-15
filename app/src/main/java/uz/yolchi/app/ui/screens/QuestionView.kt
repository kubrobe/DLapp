package uz.yolchi.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.yolchi.app.data.Question
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.SceneArt
import uz.yolchi.app.ui.components.SignArt
import uz.yolchi.app.ui.theme.Motion
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

enum class OptionState { Idle, Selected, Correct, Wrong, Dim }

/** Picture (scene or sign), question text and big tappable answers that spring in one by one. */
@Composable
fun QuestionView(q: Question, states: List<OptionState>, enabled: Boolean, onTap: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        when {
            q.scene != null -> Box(Modifier.fillMaxWidth().padding(bottom = 18.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.widthIn(max = 380.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Palette.Hairline, RoundedCornerShape(20.dp))
                ) { SceneArt(q.scene, Modifier.fillMaxWidth().aspectRatio(1f)) }
            }
            q.signId != null -> Box(Modifier.fillMaxWidth().padding(bottom = 20.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(168.dp).clip(RoundedCornerShape(20.dp)).background(Palette.Glass)
                        .border(1.dp, Palette.Hairline, RoundedCornerShape(20.dp)).padding(18.dp)
                ) { SignArt(q.signId, Modifier.fillMaxWidth().height(132.dp)) }
            }
        }
        Text(q.text.t(), style = Type.h3)
        Spacer(Modifier.height(20.dp))
        val signs = q.optionSigns
        if (signs != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                signs.indices.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { i ->
                            Entrance(i, Modifier.weight(1f)) {
                                SignOption(signs[i], states[i], enabled) { onTap(i) }
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                q.options.forEachIndexed { i, opt ->
                    Entrance(i) {
                        AnswerCard(letter = "ABCDE"[i].toString(), text = opt.t(), state = states[i], enabled = enabled) { onTap(i) }
                    }
                }
            }
        }
    }
}

/** Fades and springs each answer in with a small delay after the previous one. */
@Composable
private fun Entrance(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val preview = androidx.compose.ui.platform.LocalInspectionMode.current
    var shown by remember { mutableStateOf(preview) }
    LaunchedEffect(Unit) { delay(70L * index + 60); shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(260), label = "a")
    val y by animateFloatAsState(if (shown) 0f else 18f, Motion.springy(), label = "y")
    Box(modifier.graphicsLayer { alpha = a; translationY = y * density }) { content() }
}

/** Horizontal shake for a wrong answer. */
@Composable
private fun shakeOffset(active: Boolean): Float {
    val x = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) x.animateTo(0f, keyframes { durationMillis = 380; -10f at 50; 9f at 110; -6f at 170; 4f at 230; -2f at 290 })
    }
    return x.value
}

@Composable
private fun borderFor(state: OptionState) = animateColorAsState(
    when (state) {
        OptionState.Selected -> Palette.Cream.copy(alpha = 0.8f)
        OptionState.Correct -> Palette.Sage
        OptionState.Wrong -> Palette.Clay
        else -> Palette.Hairline
    }, Motion.springy(), label = "b",
).value

@Composable
private fun AnswerCard(letter: String, text: String, state: OptionState, enabled: Boolean, onClick: () -> Unit) {
    val border = borderFor(state)
    val pop by animateFloatAsState(if (state == OptionState.Correct) 1.025f else 1f, Motion.springy(), label = "pop")
    val shake = shakeOffset(state == OptionState.Wrong)
    Glass(
        Modifier.fillMaxWidth().scale(pop).graphicsLayer { translationX = shake * density },
        radius = 14.dp,
        onClick = if (enabled) onClick else null,
        selected = state == OptionState.Selected,
        borderColor = border.takeIf { state != OptionState.Idle && state != OptionState.Dim },
        padding = 14.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val badgeColor = when (state) {
                OptionState.Correct -> Palette.Sage
                OptionState.Wrong -> Palette.Clay
                OptionState.Selected -> Palette.Cream
                else -> Palette.Muted
            }
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).border(1.dp, badgeColor.copy(alpha = 0.7f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                when (state) {
                    OptionState.Correct -> LineIcon(Icon.Check, Palette.Sage, size = 18.dp)
                    OptionState.Wrong -> LineIcon(Icon.Close, Palette.Clay, size = 16.dp)
                    else -> Text(letter, style = Type.label.copy(color = badgeColor))
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(text, style = Type.body.copy(color = if (state == OptionState.Dim) Palette.Muted else Palette.Cream), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SignOption(signId: String, state: OptionState, enabled: Boolean, onClick: () -> Unit) {
    val border = borderFor(state)
    val pop by animateFloatAsState(if (state == OptionState.Correct) 1.04f else 1f, Motion.springy(), label = "pop")
    val shake = shakeOffset(state == OptionState.Wrong)
    Glass(
        Modifier.fillMaxWidth().scale(pop).graphicsLayer { translationX = shake * density; alpha = if (state == OptionState.Dim) 0.45f else 1f },
        radius = 16.dp,
        onClick = if (enabled) onClick else null,
        selected = state == OptionState.Selected,
        borderColor = border.takeIf { state != OptionState.Idle && state != OptionState.Dim },
        padding = 16.dp,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            SignArt(signId, Modifier.fillMaxWidth().aspectRatio(1f).padding(6.dp))
            when (state) {
                OptionState.Correct -> Box(Modifier.align(Alignment.TopEnd).size(26.dp).clip(RoundedCornerShape(50)).background(Palette.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) { LineIcon(Icon.Check, Palette.Sage, size = 16.dp) }
                OptionState.Wrong -> Box(Modifier.align(Alignment.TopEnd).size(26.dp).clip(RoundedCornerShape(50)).background(Palette.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) { LineIcon(Icon.Close, Palette.Clay, size = 14.dp) }
                else -> Unit
            }
        }
    }
}
