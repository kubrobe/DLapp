package uz.yolchi.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.Mode
import uz.yolchi.app.data.Lesson
import uz.yolchi.app.data.currentStreak
import uz.yolchi.app.data.dueIds
import uz.yolchi.app.data.readiness
import uz.yolchi.app.data.xpToday
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.CountUp
import uz.yolchi.app.ui.components.rememberBreath
import uz.yolchi.app.ui.components.staggerIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import uz.yolchi.app.ui.components.HeroGlow
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.Mascot
import uz.yolchi.app.ui.components.Mood
import uz.yolchi.app.ui.components.SageBar
import uz.yolchi.app.ui.components.sageGlow
import uz.yolchi.app.ui.components.topicIcon
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type
import java.time.LocalTime
import kotlin.math.sin

@Composable
fun HomeTab(vm: AppViewModel, openQuiz: (Mode, String?) -> Unit, openExam: () -> Unit, onTab: (Int) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val today = vm.store.today()
    val due = remember(state.cards) { state.dueIds(today).size }
    val lessons = vm.bank.lessons
    val currentLesson = lessons.indexOfFirst { it.index !in state.lessonsDone }.let { if (it < 0) lessons.size else it }
    var picking by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        HeroGlow(strength = 0.12f, centerY = 0.05f)
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = NavClearance),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.staggerIn(0)) {
                    Column(Modifier.weight(1f)) {
                        val h = LocalTime.now().hour
                        Text((if (h < 12) S.greetMorning else if (h < 18) S.greetDay else S.greetEvening).t(), style = Type.small)
                        Text(S.mascotHi[(today % S.mascotHi.size).toInt()].t(), style = Type.bodyMedium)
                    }
                    Mascot(Mood.Happy, Modifier.size(56.dp))
                }
                Spacer(Modifier.height(20.dp))
            }
            // Hero: exam countdown
            item {
                Glass(Modifier.fillMaxWidth().staggerIn(1), onClick = if (state.examDay == null) ({ picking = true }) else null) {
                    val left = state.examDay?.let { it - today }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LineIcon(Icon.Calendar, Palette.Secondary, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(S.examDate.t().uppercase(), style = Type.label, modifier = Modifier.weight(1f))
                        state.examDay?.let { Text(formatDay(it), style = Type.label.copy(color = Palette.Muted)) }
                    }
                    Spacer(Modifier.height(12.dp))
                    when {
                        left == null -> Text(S.noExamDate.t(), style = Type.h3.copy(color = Palette.Sage))
                        left <= 0 -> Text(S.examToday.t(), style = Type.h2)
                        else -> Row(verticalAlignment = Alignment.Bottom) {
                            CountUp(left.toInt(), Type.hero, durationMs = 1100)
                            Spacer(Modifier.width(10.dp))
                            Text(S.daysLeft.t(), style = Type.body.copy(color = Palette.Secondary), modifier = Modifier.padding(bottom = 10.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    val readiness = state.readiness(vm.bank.questions.size)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(S.readiness.t(), style = Type.small, modifier = Modifier.weight(1f))
                        Text("${(readiness * 100).toInt()}%", style = Type.label.copy(color = Palette.Sage))
                    }
                    Spacer(Modifier.height(8.dp))
                    SageBar(readiness)
                }
                Spacer(Modifier.height(12.dp))
            }
            // Bento stats
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.staggerIn(2)) {
                    Glass(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FlickerFlame(state.currentStreak(today) > 0)
                            Spacer(Modifier.width(6.dp))
                            Text(S.streak.t(), style = Type.label)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${state.currentStreak(today)}", style = Type.number.copy(fontSize = Type.number.fontSize * 1.3f))
                            Spacer(Modifier.width(4.dp))
                            Text(S.days.t(), style = Type.small, modifier = Modifier.padding(bottom = 3.dp))
                        }
                    }
                    Glass(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LineIcon(Icon.Bolt, Palette.Sage, size = 18.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(S.goalLine.t(), style = Type.label)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${state.xpToday(today)}", style = Type.number.copy(fontSize = Type.number.fontSize * 1.3f))
                            Text("/${state.dailyGoal} XP", style = Type.small, modifier = Modifier.padding(bottom = 3.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        SageBar(state.xpToday(today).toFloat() / state.dailyGoal, height = 4.dp)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            // Review + mock exam
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.staggerIn(3)) {
                    Glass(Modifier.weight(1f).height(118.dp), onClick = { openQuiz(Mode.REVIEW, null) }) {
                        LineIcon(Icon.Repeat, Palette.Secondary)
                        Spacer(Modifier.weight(1f))
                        Text(S.review.t(), style = Type.bodyMedium)
                        Text(if (due > 0) "$due ${S.reviewDue.t()}" else S.reviewNone.t(), style = Type.small, maxLines = 2)
                    }
                    Glass(Modifier.weight(1f).height(118.dp), onClick = openExam) {
                        LineIcon(Icon.Exam, Palette.Secondary)
                        Spacer(Modifier.weight(1f))
                        Text(S.examTitle.t(), style = Type.bodyMedium)
                        Text("20 · 25:00", style = Type.label.copy(color = Palette.Sage))
                    }
                }
                Spacer(Modifier.height(28.dp))
                SectionTitle(S.path.t(), trailing = "${state.lessonsDone.size}/${lessons.size}")
            }
            items(lessons, key = { it.index }) { lesson ->
                PathNode(
                    modifier = Modifier.staggerIn(4 + (lesson.index - currentLesson).coerceIn(0, 6), 70),
                    lesson = lesson,
                    done = lesson.index in state.lessonsDone,
                    current = lesson.index == currentLesson,
                    unlocked = lesson.index <= currentLesson || lesson.index in state.lessonsDone,
                    onClick = { openQuiz(Mode.LESSON, lesson.index.toString()) },
                )
            }
        }
        if (picking) ExamDatePicker(state.examDay, onDismiss = { picking = false }) { vm.store.setExamDay(it); picking = false }
    }
}

@Composable
private fun PathNode(modifier: Modifier, lesson: Lesson, done: Boolean, current: Boolean, unlocked: Boolean, onClick: () -> Unit) {
    val shift = (sin(lesson.index * 0.95) * 72).dp
    val pulse = if (current) {
        val t = rememberInfiniteTransition(label = "pulse")
        val v by t.animateFloat(1f, 1.08f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p")
        v
    } else 1f
    val breath = if (current) rememberBreath() else 0f
    Box(modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.offset(x = shift), horizontalAlignment = Alignment.CenterHorizontally) {
            if (current) {
                Text(
                    S.start.t(),
                    style = Type.label.copy(color = Palette.OnSage),
                    modifier = Modifier.padding(bottom = 8.dp).clip(RoundedCornerShape(8.dp)).background(Palette.Cream).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            val ring = when {
                current -> Palette.Cream
                done -> Palette.Sage.copy(alpha = 0.7f)
                else -> Palette.Hairline
            }
            Box(contentAlignment = Alignment.Center) {
            if (current) {
                Box(
                    Modifier.size(72.dp).graphicsLayer { scaleX = 1f + breath * 0.45f; scaleY = 1f + breath * 0.45f; alpha = (1f - breath) * 0.6f }
                        .border(1.5.dp, Palette.Cream, CircleShape)
                )
            }
            Box(
                Modifier.size(72.dp).scale(pulse)
                    .sageGlow(if (current) 0.3f else 0f, 36.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) Palette.Glass else Palette.Black)
                    .border(if (current) 2.dp else 1.dp, ring, CircleShape)
                    .clickable(enabled = unlocked, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    done -> LineIcon(Icon.Check, Palette.Sage, size = 28.dp)
                    unlocked -> LineIcon(topicIcon(lesson.topic.id), Palette.Cream, size = 28.dp)
                    else -> LineIcon(Icon.Lock, Palette.Muted, size = 24.dp)
                }
            }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${S.lesson.t()} ${lesson.index + 1}",
                style = Type.label.copy(color = if (current) Palette.Cream else Palette.Muted),
            )
            Text(
                lesson.title.t(),
                style = Type.tiny.copy(color = if (unlocked) Palette.Secondary else Palette.Muted),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(140.dp),
            )
        }
    }
}

/** Streak flame that flickers softly while the streak is alive. */
@Composable
private fun FlickerFlame(alive: Boolean) {
    val t = rememberInfiniteTransition(label = "flame")
    val f by t.animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "f")
    LineIcon(
        Icon.Flame, if (alive) Palette.Amber else Palette.Muted, size = 18.dp,
        modifier = Modifier.graphicsLayer { if (alive) { scaleY = f; scaleX = 2f - f } },
    )
}
