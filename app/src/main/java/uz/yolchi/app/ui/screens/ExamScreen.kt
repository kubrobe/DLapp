package uz.yolchi.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.data.ExamRecord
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

const val EXAM_QUESTIONS = 20
const val EXAM_SECONDS = 25 * 60
const val EXAM_MAX_MISTAKES = 2

/**
 * Mock exam in the real format: 20 questions, 25 minutes, pass with at most 2 mistakes.
 * Answer in any order; pick an answer, then confirm it. Results appear at the end.
 */
@Composable
fun ExamScreen(vm: AppViewModel, onClose: () -> Unit) {
    val questions = remember { vm.bank.examSet() }
    val answers = remember { mutableStateListOf<Int?>().apply { repeat(questions.size) { add(null) } } }
    var current by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var secondsLeft by remember { mutableIntStateOf(EXAM_SECONDS) }
    var finished by remember { mutableStateOf(false) }
    var reviewing by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }

    fun finish() {
        if (finished) return
        finished = true
        questions.forEachIndexed { i, q -> vm.store.recordAnswer(q, answers[i] == q.answer) }
        val correct = questions.indices.count { answers[it] == questions[it].answer }
        val passed = questions.size - correct <= EXAM_MAX_MISTAKES
        vm.store.recordExam(ExamRecord(vm.store.today(), correct, questions.size, EXAM_SECONDS - secondsLeft, passed))
        vm.store.finishSession(correct * 5 + if (passed) 50 else 0)
    }

    LaunchedEffect(finished) {
        while (!finished && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
        if (secondsLeft <= 0) finish()
    }

    BackHandler { if (finished) onClose() else leaving = true }

    if (finished) {
        ExamResult(
            vm = vm, questions = questions, answers = answers, secondsUsed = EXAM_SECONDS - secondsLeft,
            reviewing = reviewing, onReview = { reviewing = !reviewing }, onClose = onClose,
        )
        return
    }

    val q = questions[current]
    val locked = answers[current] != null
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).clickable { leaving = true }, contentAlignment = Alignment.Center) {
                    LineIcon(Icon.Close, Palette.Secondary)
                }
                Spacer(Modifier.weight(1f))
                LineIcon(Icon.Exam, if (secondsLeft < 120) Palette.Amber else Palette.Secondary, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                    style = Type.number.copy(color = if (secondsLeft < 120) Palette.Amber else Palette.Cream),
                )
            }
            val listState = rememberLazyListState()
            LaunchedEffect(current) { listState.animateScrollToItem((current - 3).coerceAtLeast(0)) }
            LazyRow(state = listState, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(questions) { i, _ ->
                    val answered = answers[i] != null
                    val isCur = i == current
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (answered) Palette.Glass else Palette.Black)
                            .border(1.dp, if (isCur) Palette.Cream else Palette.Hairline, RoundedCornerShape(10.dp))
                            .clickable { current = i; selected = null },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${i + 1}", style = Type.label.copy(color = if (isCur) Palette.Cream else if (answered) Palette.Secondary else Palette.Muted))
                    }
                }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 120.dp)
            ) {
                val states = q.options.indices.map { o ->
                    when {
                        answers[current] == o -> OptionState.Selected
                        locked -> OptionState.Dim
                        selected == o -> OptionState.Selected
                        else -> OptionState.Idle
                    }
                }
                QuestionView(q, states, enabled = !locked) { selected = it }
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Palette.Black.copy(alpha = 0.85f))
                .navigationBarsPadding().padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassButton(S.finish.t(), Modifier.weight(1f), ButtonKind.Secondary) { finish() }
            GlassButton(
                S.confirm.t(), Modifier.weight(1.4f),
                kind = ButtonKind.Primary,
                enabled = selected != null && !locked,
            ) {
                answers[current] = selected
                selected = null
                if (answers.all { it != null }) finish()
                else {
                    val next = (1..questions.size).map { (current + it) % questions.size }.first { answers[it] == null }
                    current = next
                }
            }
        }
        ConfirmSheet(leaving, S.examLeaveTitle.t(), S.examLeaveBody.t(), S.quit.t(), onConfirm = onClose, onDismiss = { leaving = false })
    }
}

@Composable
private fun ExamResult(
    vm: AppViewModel,
    questions: List<uz.yolchi.app.data.Question>,
    answers: List<Int?>,
    secondsUsed: Int,
    reviewing: Boolean,
    onReview: () -> Unit,
    onClose: () -> Unit,
) {
    val correct = questions.indices.count { answers[it] == questions[it].answer }
    val passed = questions.size - correct <= EXAM_MAX_MISTAKES
    Box(Modifier.fillMaxSize()) {
        HeroGlow(color = if (passed) Palette.Sage else Palette.Clay, strength = 0.2f, centerY = 0.2f)
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(contentAlignment = Alignment.Center) {
                if (passed) uz.yolchi.app.ui.components.Sparks(Modifier.size(220.dp))
                Mascot(if (passed) Mood.Cheer else Mood.Sad, Modifier.size(120.dp))
            }
            Spacer(Modifier.height(12.dp))
            uz.yolchi.app.ui.components.DrawnMark(passed, size = 40.dp)
            Spacer(Modifier.height(14.dp))
            Text(if (passed) S.passed.t() else S.failed.t(), style = Type.h1, textAlign = TextAlign.Center)
            Text(if (passed) S.passedSub.t() else S.failedSub.t(), style = Type.body.copy(color = Palette.Muted), textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(S.correctCount.t(), "$correct/${questions.size}", Modifier.weight(1f), progress = correct.toFloat() / questions.size)
                StatCard(S.timeUsed.t(), "%d:%02d".format(secondsUsed / 60, secondsUsed % 60), Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            GlassButton(S.reviewAnswers.t(), Modifier.fillMaxWidth(), ButtonKind.Secondary, onClick = onReview)
            if (reviewing) {
                Spacer(Modifier.height(16.dp))
                questions.forEachIndexed { i, q ->
                    val ok = answers[i] == q.answer
                    Glass(Modifier.fillMaxWidth().padding(bottom = 10.dp), borderColor = if (ok) null else Palette.Clay.copy(alpha = 0.4f)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("${i + 1}".padStart(2, '0'), style = Type.label.copy(color = Palette.Muted))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(q.text.t(), style = Type.bodyMedium)
                                Spacer(Modifier.height(6.dp))
                                if (!ok) {
                                    Text("✕ " + (answers[i]?.let { q.options[it].t() } ?: "—"), style = Type.small.copy(color = Palette.Clay))
                                }
                                Text("✓ " + q.options[q.answer].t(), style = Type.small.copy(color = Palette.Sage))
                            }
                            if (q.scene != null) {
                                Spacer(Modifier.width(8.dp))
                                uz.yolchi.app.ui.components.SceneArt(q.scene, Modifier.size(72.dp).clip(RoundedCornerShape(10.dp)))
                            } else if (q.signId != null) {
                                Spacer(Modifier.width(8.dp))
                                uz.yolchi.app.ui.components.SignArt(q.signId, Modifier.size(44.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            GlassButton(S.backHome.t(), Modifier.fillMaxWidth(), ButtonKind.Primary, onClick = onClose)

        }
    }
}
