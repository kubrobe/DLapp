package uz.yolchi.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.yolchi.app.data.Question
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.SignArt
import uz.yolchi.app.ui.theme.Motion
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

enum class OptionState { Idle, Selected, Correct, Wrong, Dim }

/** Sign (if any), question text and big tappable answer cards. */
@Composable
fun QuestionView(q: Question, states: List<OptionState>, enabled: Boolean, onTap: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        if (q.signId != null) {
            Box(
                Modifier.fillMaxWidth().padding(bottom = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(168.dp).clip(RoundedCornerShape(20.dp)).background(Palette.Glass)
                        .border(1.dp, Palette.Hairline, RoundedCornerShape(20.dp)).padding(18.dp)
                ) { SignArt(q.signId, Modifier.fillMaxWidth().height(132.dp)) }
            }
        }
        Text(q.text.t(), style = Type.h3)
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.forEachIndexed { i, opt ->
                AnswerCard(letter = "ABCDE"[i].toString(), text = opt.t(), state = states[i], enabled = enabled) { onTap(i) }
            }
        }
    }
}

@Composable
private fun AnswerCard(letter: String, text: String, state: OptionState, enabled: Boolean, onClick: () -> Unit) {
    val border by animateColorAsState(
        when (state) {
            OptionState.Selected -> Palette.Cream.copy(alpha = 0.8f)
            OptionState.Correct -> Palette.Sage
            OptionState.Wrong -> Palette.Clay
            else -> Palette.Hairline
        }, Motion.springy(), label = "b",
    )
    val textColor = when (state) {
        OptionState.Dim -> Palette.Muted
        OptionState.Correct -> Palette.Cream
        else -> Palette.Cream
    }
    val pop by animateFloatAsState(if (state == OptionState.Correct || state == OptionState.Wrong) 1.02f else 1f, Motion.springy(), label = "pop")
    Glass(
        Modifier.fillMaxWidth().scale(pop),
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
                    else -> Text(letter, style = Type.label.copy(color = badgeColor), textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(text, style = Type.body.copy(color = textColor), modifier = Modifier.weight(1f))
        }
    }
}

