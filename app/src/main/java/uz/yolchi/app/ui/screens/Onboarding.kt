package uz.yolchi.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.data.Lang
import uz.yolchi.app.i18n.LocalLang
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.ButtonKind
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.GlassButton
import uz.yolchi.app.ui.components.HeroGlow
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.Mascot
import uz.yolchi.app.ui.components.Mood
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type
import java.time.LocalDate

@Composable
fun OnboardingScreen(vm: AppViewModel, onDone: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var lang by rememberSaveable { mutableStateOf(Lang.UZ) }
    var examDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var picking by rememberSaveable { mutableStateOf(false) }

    CompositionLocalProvider(LocalLang provides lang) {
        Box(Modifier.fillMaxSize()) {
            HeroGlow(strength = if (step == 2) 0.26f else 0.16f, centerY = 0.32f)
            Column(
                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { i ->
                        Box(
                            Modifier.height(4.dp).width(if (i == step) 22.dp else 8.dp).clip(CircleShape)
                                .background(if (i == step) Palette.Cream else Palette.Muted.copy(alpha = 0.5f))
                        )
                    }
                }
                Spacer(Modifier.weight(0.6f))
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { (fadeIn(tween(300)) + slideInHorizontally(tween(360)) { it / 6 }) togetherWith fadeOut(tween(160)) },
                    label = "ob",
                ) { s ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Mascot(if (s == 2) Mood.Cheer else Mood.Happy, Modifier.size(132.dp))
                        MovingRoad(Modifier.width(180.dp).height(14.dp))
                        Spacer(Modifier.height(24.dp))
                        when (s) {
                            0 -> {
                                Text(S.ob1Title.t(), style = Type.h1, textAlign = TextAlign.Center)
                                Text(S.ob1Sub.t(), style = Type.h1.copy(color = Palette.Muted), textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Text(S.ob1Body.t(), style = Type.body.copy(color = Palette.Secondary), textAlign = TextAlign.Center)
                            }
                            1 -> {
                                Text(S.ob2Title.t(), style = Type.h1, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(24.dp))
                                LangOption("O‘zbekcha", "Lotin yozuvi", lang == Lang.UZ) { lang = Lang.UZ }
                                Spacer(Modifier.height(12.dp))
                                LangOption("Русский", "Кириллица", lang == Lang.RU) { lang = Lang.RU }
                            }
                            else -> {
                                Text(S.ob3Title.t(), style = Type.h1, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(12.dp))
                                Text(S.ob3Body.t(), style = Type.body.copy(color = Palette.Secondary), textAlign = TextAlign.Center)
                                Spacer(Modifier.height(24.dp))
                                Glass(Modifier.fillMaxWidth(), onClick = { picking = true }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LineIcon(Icon.Calendar, Palette.Secondary)
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            examDay?.let { formatDay(it) } ?: S.pickDate.t(),
                                            style = if (examDay != null) Type.number else Type.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                GlassButton(
                    text = if (step < 2) S.next.t() else S.start.t(),
                    kind = if (step == 2) ButtonKind.Solid else ButtonKind.Primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (step < 2) step++ else {
                        vm.store.finishOnboarding(lang, examDay)
                        onDone()
                    }
                }
            }
            if (picking) {
                ExamDatePicker(initial = examDay, onDismiss = { picking = false }) {
                    examDay = it
                    picking = false
                }
            }
        }
    }
}

@Composable
private fun LangOption(title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    Glass(Modifier.fillMaxWidth(), onClick = onClick, selected = selected, borderColor = if (selected) Palette.Cream.copy(alpha = 0.7f) else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = Type.bodyMedium)
                Text(sub, style = Type.small)
            }
            if (selected) LineIcon(Icon.Check, Palette.Cream)
        }
    }
}

fun formatDay(epochDay: Long): String {
    val d = LocalDate.ofEpochDay(epochDay)
    val m = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")[d.monthValue - 1]
    return "${d.dayOfMonth} $m ${d.year}"
}

/** Dashes slide under the mascot so it looks like it is driving. */
@Composable
private fun MovingRoad(modifier: Modifier) {
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "road")
    val shift by t.animateFloat(
        0f, 1f,
        androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(700, easing = androidx.compose.animation.core.LinearEasing)),
        label = "s",
    )
    androidx.compose.foundation.Canvas(modifier) {
        val dash = 18.dp.toPx(); val gap = 14.dp.toPx(); val period = dash + gap
        var x = -period + shift * period * -1 + period
        x -= period
        while (x < size.width) {
            val fadeL = (x / (size.width * 0.3f)).coerceIn(0f, 1f)
            val fadeR = ((size.width - x) / (size.width * 0.3f)).coerceIn(0f, 1f)
            drawLine(
                Palette.Muted.copy(alpha = 0.7f * minOf(fadeL, fadeR)),
                androidx.compose.ui.geometry.Offset(x, size.height / 2),
                androidx.compose.ui.geometry.Offset(x + dash, size.height / 2),
                1.5.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round,
            )
            x += period
        }
    }
}
