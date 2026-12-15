package uz.yolchi.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.Mode
import uz.yolchi.app.data.Question
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.ButtonKind
import uz.yolchi.app.ui.components.CountUp
import uz.yolchi.app.ui.components.DrawnMark
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.Sparks
import uz.yolchi.app.ui.components.staggerIn
import uz.yolchi.app.ui.theme.Motion
import androidx.compose.ui.graphics.graphicsLayer
import uz.yolchi.app.ui.components.GlassButton
import uz.yolchi.app.ui.components.HeroGlow
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.Mascot
import uz.yolchi.app.ui.components.Mood
import uz.yolchi.app.ui.components.SageBar
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

private const val XP_PER_CORRECT = 10
private const val PERFECT_BONUS = 10

/**
 * Duolingo-style practice: tap an answer and it is checked at once.
 * A missed question comes back at the end of the same session and goes into spaced repetition.
 */
@Composable
fun QuizScreen(vm: AppViewModel, mode: Mode, arg: String?, onClose: () -> Unit) {
    val initial = remember { vm.buildSession(mode, arg) }
    val queue = remember { mutableStateListOf<Question>().apply { addAll(initial) } }
    val missedOnce = remember { mutableStateListOf<String>() }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var xp by remember { mutableIntStateOf(0) }
    var firstTryCorrect by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(initial.isEmpty()) }
    var mascotLine by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val hapticsOn = vm.state.value.haptics

    BackHandler(onBack = onClose)

    if (done) {
        val perfect = missedOnce.isEmpty() && initial.isNotEmpty()
        val total = xp + if (perfect) PERFECT_BONUS else 0
        LaunchedEffect(Unit) {
            if (initial.isNotEmpty()) vm.store.finishSession(total, if (mode == Mode.LESSON) arg?.toIntOrNull() else null)
        }
        SessionResult(
            title = if (mode == Mode.LESSON) S.lessonDone.t() else S.sessionDone.t(),
            accuracy = if (initial.isEmpty()) 0f else firstTryCorrect.toFloat() / initial.size,
            xp = total,
            perfect = perfect,
            empty = initial.isEmpty(),
            onHome = onClose,
        )
        return
    }

    val q = queue[index]
    val checked = picked != null
    val isRight = picked == q.answer

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                    LineIcon(Icon.Close, Palette.Secondary)
                }
                Spacer(Modifier.width(12.dp))
                SageBar(index.toFloat() / queue.size, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Box {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LineIcon(Icon.Bolt, Palette.Sage, size = 18.dp)
                        Spacer(Modifier.width(4.dp))
                        Text("$xp", style = Type.label.copy(color = Palette.Sage))
                    }
                    XpFloat(xp, Modifier.align(Alignment.TopEnd))
                }
            }
            AnimatedVisibility(
                visible = combo >= 3 && picked != null,
                enter = fadeIn() + androidx.compose.animation.scaleIn(Motion.springy()),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    "$combo× " + S.comboLine.t(),
                    style = Type.label.copy(color = Palette.Sage),
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Palette.SageTint).padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (slideInHorizontally(tween(340)) { it / 3 } + fadeIn(tween(260))) togetherWith
                        (slideOutHorizontally(tween(240)) { -it / 4 } + fadeOut(tween(160)))
                },
                label = "q",
                modifier = Modifier.weight(1f),
            ) { i ->
                val question = queue[i]
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 260.dp)
                ) {
                    Text("${S.question.t()} ${i + 1}/${queue.size}".uppercase(), style = Type.label.copy(color = Palette.Muted))
                    Spacer(Modifier.height(10.dp))
                    val states = question.options.indices.map { o ->
                        when {
                            i != index || picked == null -> OptionState.Idle
                            o == question.answer -> OptionState.Correct
                            o == picked -> OptionState.Wrong
                            else -> OptionState.Dim
                        }
                    }
                    QuestionView(question, states, enabled = picked == null && i == index) { o ->
                        picked = o
                        val right = o == question.answer
                        vm.store.recordAnswer(question, right)
                        mascotLine = (0..9).random()
                        if (hapticsOn) haptic.performHapticFeedback(if (right) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                        combo = if (right) combo + 1 else 0
                        if (right) {
                            xp += XP_PER_CORRECT
                            if (question.id !in missedOnce) firstTryCorrect++
                        } else if (question.id !in missedOnce) {
                            missedOnce += question.id
                            queue += question // comes back at the end
                        }
                    }
                }
            }
        }

        // Feedback panel slides up after each answer.
        AnimatedVisibility(
            visible = checked,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(320)) { it } + fadeIn(),
            exit = slideOutVertically(tween(200)) { it } + fadeOut(),
        ) {
            val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(Color(0xF0101010))
                    .border(1.dp, if (isRight) Palette.Sage.copy(alpha = 0.45f) else Palette.Clay.copy(alpha = 0.45f), shape)
                    .navigationBarsPadding().padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DrawnMark(isRight, size = 44.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (isRight) S.correct.t() else S.wrong.t(), style = Type.h3.copy(color = if (isRight) Palette.Sage else Palette.Clay))
                        Text(
                            if (isRight) S.mascotCorrect[mascotLine % S.mascotCorrect.size].t() else S.mascotWrong[mascotLine % S.mascotWrong.size].t(),
                            style = Type.small,
                        )
                    }
                    Mascot(if (isRight) Mood.Cheer else Mood.Sad, Modifier.size(52.dp))
                }
                Spacer(Modifier.height(12.dp))
                if (!isRight) {
                    Text(S.rightAnswer.t() + ": " + q.options[q.answer].t(), style = Type.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                }
                Text(q.explain.t(), style = Type.small.copy(color = Palette.Warm2))
                Spacer(Modifier.height(16.dp))
                GlassButton(S.continueBtn.t(), Modifier.fillMaxWidth()) {
                    picked = null
                    if (index + 1 >= queue.size) done = true else index++
                }
            }
        }
    }
}

@Composable
fun SessionResult(title: String, accuracy: Float, xp: Int, perfect: Boolean, empty: Boolean, onHome: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        HeroGlow(strength = 0.24f, centerY = 0.32f)
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.7f))
            Box(contentAlignment = Alignment.Center) {
                if (!empty) Sparks(Modifier.size(240.dp))
                Mascot(if (empty) Mood.Calm else Mood.Cheer, Modifier.size(140.dp).staggerIn(0))
            }
            Spacer(Modifier.height(20.dp))
            if (empty) {
                Text(S.reviewNone.t(), style = Type.h2, textAlign = TextAlign.Center)
            } else {
                DrawnMark(true, Modifier.staggerIn(1), size = 40.dp)
                Spacer(Modifier.height(14.dp))
                Text(title, style = Type.h1, textAlign = TextAlign.Center, modifier = Modifier.staggerIn(2))
                Text(if (perfect) S.perfect.t() else S.mistakesBack.t(), style = Type.h3.copy(color = Palette.Muted), textAlign = TextAlign.Center, modifier = Modifier.staggerIn(3))
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.staggerIn(4)) {
                    Glass(Modifier.weight(1f)) {
                        Text(S.accuracy.t(), style = Type.label)
                        Spacer(Modifier.height(8.dp))
                        CountUp((accuracy * 100).toInt(), Type.number.copy(fontSize = Type.number.fontSize * 1.2f), suffix = "%")
                        Spacer(Modifier.height(10.dp))
                        SageBar(accuracy, height = 4.dp)
                    }
                    Glass(Modifier.weight(1f)) {
                        Text(S.earned.t(), style = Type.label)
                        Spacer(Modifier.height(8.dp))
                        CountUp(xp, Type.number.copy(fontSize = Type.number.fontSize * 1.2f, color = Palette.Sage), prefix = "+")
                        Spacer(Modifier.height(10.dp))
                        SageBar(1f, height = 4.dp, color = Palette.Sage.copy(alpha = 0.35f))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            GlassButton(S.backHome.t(), Modifier.fillMaxWidth().staggerIn(5), ButtonKind.Primary, onClick = onHome)
        }
    }
}

/** "+10" that floats up and fades each time XP grows. */
@Composable
private fun XpFloat(xp: Int, modifier: Modifier) {
    val anim = remember { androidx.compose.animation.core.Animatable(1f) }
    var last by remember { mutableIntStateOf(xp) }
    var gained by remember { mutableIntStateOf(0) }
    LaunchedEffect(xp) {
        if (xp > last) {
            gained = xp - last
            anim.snapTo(0f)
            anim.animateTo(1f, tween(900))
        }
        last = xp
    }
    if (anim.value < 1f && gained > 0) {
        Text(
            "+$gained",
            style = Type.label.copy(color = Palette.Sage),
            modifier = modifier.graphicsLayer {
                translationY = -28f * density * anim.value
                alpha = 1f - anim.value
            },
        )
    }
}
