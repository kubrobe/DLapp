package uz.yolchi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.Mode
import uz.yolchi.app.data.Lang
import uz.yolchi.app.data.RoadSign
import uz.yolchi.app.data.SignGroup
import uz.yolchi.app.data.Signs
import uz.yolchi.app.data.Topic
import uz.yolchi.app.data.TopicStat
import uz.yolchi.app.data.currentStreak
import uz.yolchi.app.data.masteredCount
import uz.yolchi.app.data.mistakeIds
import uz.yolchi.app.data.readiness
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.ButtonKind
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.GlassButton
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.components.Mascot
import uz.yolchi.app.ui.components.Mood
import uz.yolchi.app.ui.components.SageBar
import uz.yolchi.app.ui.components.SignArt
import uz.yolchi.app.ui.components.topicIcon
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

@Composable
private fun TabHeader(title: String, sub: String) {
    Text(title, style = Type.h1)
    Spacer(Modifier.height(4.dp))
    Text(sub, style = Type.small)
    Spacer(Modifier.height(20.dp))
}

private val tabPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = NavClearance)

// ---------------------------------------------------------------- Practice

@Composable
fun PracticeTab(vm: AppViewModel, openQuiz: (Mode, String?) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val mistakes = state.mistakeIds().size
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = tabPadding) {
        item {
            TabHeader(S.practiceTitle.t(), S.practiceSub.t())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Glass(Modifier.weight(1f).height(120.dp), onClick = { openQuiz(Mode.MIXED, null) }) {
                    LineIcon(Icon.Shuffle, Palette.Secondary)
                    Spacer(Modifier.weight(1f))
                    Text(S.mixed.t(), style = Type.bodyMedium)
                    Text(S.mixedSub.t(), style = Type.small, maxLines = 2)
                }
                Glass(Modifier.weight(1f).height(120.dp), onClick = { openQuiz(Mode.MISTAKES, null) }) {
                    LineIcon(Icon.Target, if (mistakes > 0) Palette.Clay else Palette.Secondary)
                    Spacer(Modifier.weight(1f))
                    Text(S.mistakes.t(), style = Type.bodyMedium, maxLines = 2)
                    Text("$mistakes ${S.questions.t()}", style = Type.label.copy(color = Palette.Sage))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        items(Topic.entries) { topic ->
            TopicRow(topic.title.t(), topic.id, vm.bank.count(topic), state.topics[topic.id]) { openQuiz(Mode.TOPIC, topic.id) }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TopicRow(title: String, id: String, count: Int, stat: TopicStat?, onClick: () -> Unit) {
    Glass(Modifier.fillMaxWidth(), onClick = onClick, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LineIcon(topicIcon(id), Palette.Secondary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = Type.bodyMedium)
                Spacer(Modifier.height(6.dp))
                SageBar(stat?.accuracy ?: 0f, height = 4.dp)
            }
            Spacer(Modifier.width(14.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(stat?.let { "${(it.accuracy * 100).toInt()}%" } ?: "—", style = Type.label.copy(color = Palette.Sage))
                Text("$count ${S.questions.t()}", style = Type.tiny)
            }
        }
    }
}

// ---------------------------------------------------------------- Signs

@Composable
fun SignsTab(openQuiz: (Mode, String?) -> Unit) {
    var open by remember { mutableStateOf<RoadSign?>(null) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = tabPadding) {
            item {
                TabHeader(S.signsTitle.t(), S.signsSub.t())
                Glass(Modifier.fillMaxWidth(), onClick = { openQuiz(Mode.SIGNS, null) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SignArt("p_give_way", Modifier.size(44.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(S.signsTrain.t(), style = Type.bodyMedium)
                            Text(S.signsTrainSub.t(), style = Type.small)
                        }
                        LineIcon(Icon.ChevronRight, Palette.Sage)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            SignGroup.entries.forEach { group ->
                val signs = Signs.all.filter { it.group == group }
                item(key = group.name) {
                    SectionTitle(group.title.t(), Modifier.padding(top = 16.dp), trailing = "${signs.size}")
                }
                items(signs.chunked(3), key = { row -> row.first().id }) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                        row.forEach { sign ->
                            Glass(Modifier.weight(1f), onClick = { open = sign }, padding = 10.dp) {
                                SignArt(sign.id, Modifier.fillMaxWidth().aspectRatio(1f).padding(6.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(sign.name.t(), style = Type.tiny.copy(color = Palette.Secondary), maxLines = 2, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        val sign = open
        GlassSheet(visible = sign != null, onDismiss = { open = null }) {
            if (sign != null) {
                SignArt(sign.id, Modifier.size(150.dp))
                Spacer(Modifier.height(16.dp))
                Text(sign.group.title.t().uppercase(), style = Type.label)
                Spacer(Modifier.height(6.dp))
                Text(sign.name.t(), style = Type.h3, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(sign.meaning.t(), style = Type.body.copy(color = Palette.Secondary), textAlign = TextAlign.Center)
            }
        }
    }
}

// ---------------------------------------------------------------- Exam

@Composable
fun ExamTab(vm: AppViewModel, openExam: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = tabPadding) {
        item {
            TabHeader(S.examTitle.t(), S.examSub.t())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(S.question.t(), "20", Modifier.weight(1f))
                StatCard(uz.yolchi.app.data.L10n("Vaqt", "Время").t(), "25:00", Modifier.weight(1f))
                StatCard(S.wrong.t(), "≤ 2", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Glass(Modifier.fillMaxWidth()) {
                listOf(S.examRule1, S.examRule2, S.examRule3).forEachIndexed { i, r ->
                    Row(Modifier.padding(vertical = 6.dp)) {
                        Text("0${i + 1}", style = Type.label.copy(color = Palette.Sage))
                        Spacer(Modifier.width(12.dp))
                        Text(r.t(), style = Type.small.copy(color = Palette.Warm2))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            GlassButton(S.examStart.t(), Modifier.fillMaxWidth(), ButtonKind.Solid, onClick = openExam)
            Spacer(Modifier.height(28.dp))
            SectionTitle(S.lastAttempts.t())
            if (state.exams.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mascot(Mood.Calm, Modifier.size(48.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(S.noAttempts.t(), style = Type.small)
                }
            } else {
                ExamBars(state.exams.takeLast(8).map { it.correct.toFloat() / it.total to it.passed })
            }
        }
        items(state.exams.reversed().take(10)) { e ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(formatDay(e.day), style = Type.label.copy(color = Palette.Muted), modifier = Modifier.weight(1f))
                Text("${e.correct}/${e.total}", style = Type.label.copy(color = Palette.Cream))
                Spacer(Modifier.width(16.dp))
                Text(if (e.passed) "✓" else "✕", style = Type.label.copy(color = if (e.passed) Palette.Sage else Palette.Clay))
            }
        }
    }
}

/** Rounded sage bars, opacity rising toward the newest attempt. */
@Composable
private fun ExamBars(values: List<Pair<Float, Boolean>>) {
    Glass(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
            values.forEachIndexed { i, (v, passed) ->
                val alpha = 0.35f + 0.65f * (i + 1) / values.size
                Box(
                    Modifier.weight(1f).fillMaxHeight(v.coerceAtLeast(0.06f)).clip(RoundedCornerShape(50))
                        .background((if (passed) Palette.Sage else Palette.Clay).copy(alpha = alpha))
                )
            }
        }
    }
}


// ---------------------------------------------------------------- Stats & settings

@Composable
fun StatsTab(vm: AppViewModel, openQuiz: (Mode, String?) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val today = vm.store.today()
    var picking by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = tabPadding) {
            item {
                Text(S.statsTitle.t(), style = Type.h1)
                Spacer(Modifier.height(20.dp))
                val r = state.readiness(vm.bank.questions.size)
                Glass(Modifier.fillMaxWidth()) {
                    Text(S.readiness.t().uppercase(), style = Type.label)
                    Text("${(r * 100).toInt()}%", style = Type.hero)
                    Spacer(Modifier.height(8.dp))
                    SageBar(r)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(S.answered.t(), "${state.cards.size}", Modifier.weight(1f), sub = "/${vm.bank.questions.size}")
                    StatCard(S.learned.t(), "${state.masteredCount()}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(S.xp.t(), shortNumber(state.xp), Modifier.weight(1f))
                    StatCard(S.bestStreak.t(), "${maxOf(state.bestStreak, state.currentStreak(today))}", Modifier.weight(1f), sub = S.days.t())
                }
                Spacer(Modifier.height(28.dp))
                SectionTitle(S.weakTopics.t())
                Text(S.weakHint.t(), style = Type.small)
                Spacer(Modifier.height(12.dp))
            }
            val ranked = Topic.entries.mapNotNull { t -> state.topics[t.id]?.takeIf { it.seen >= 3 }?.let { t to it } }
                .sortedBy { it.second.accuracy }
            if (ranked.isEmpty()) {
                item { Text(S.notEnough.t(), style = Type.small.copy(color = Palette.Muted)) }
            }
            items(ranked.take(4)) { (topic, stat) ->
                Glass(Modifier.fillMaxWidth().padding(bottom = 10.dp), padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LineIcon(topicIcon(topic.id), Palette.Secondary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(topic.title.t(), style = Type.bodyMedium)
                            Text("${(stat.accuracy * 100).toInt()}% · ${stat.seen}", style = Type.label.copy(color = if (stat.accuracy < 0.7f) Palette.Amber else Palette.Sage))
                        }
                        Text(
                            S.practiceThis.t(), style = Type.small.copy(color = Palette.Sage),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { openQuiz(Mode.TOPIC, topic.id) }.padding(8.dp),
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(20.dp))
                SectionTitle(S.settings.t())
                Glass(Modifier.fillMaxWidth()) {
                    Text(S.language.t(), style = Type.label)
                    Spacer(Modifier.height(10.dp))
                    Segmented(listOf("O‘zbekcha", "Русский"), if (state.lang == Lang.UZ) 0 else 1) {
                        vm.store.setLang(if (it == 0) Lang.UZ else Lang.RU)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(S.dailyGoal.t(), style = Type.label)
                    Spacer(Modifier.height(10.dp))
                    val goals = listOf(20, 50, 100)
                    Segmented(goals.map { "$it XP" }, goals.indexOf(state.dailyGoal).coerceAtLeast(0)) { vm.store.setDailyGoal(goals[it]) }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { picking = true }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(S.examDate.t(), style = Type.body, modifier = Modifier.weight(1f))
                        Text(state.examDay?.let { formatDay(it) } ?: "—", style = Type.label.copy(color = Palette.Sage))
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { vm.store.setHaptics(!state.haptics) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(S.sound.t(), style = Type.body, modifier = Modifier.weight(1f))
                        Toggle(state.haptics)
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { resetting = true }.padding(vertical = 6.dp),
                    ) { Text(S.resetProgress.t(), style = Type.body.copy(color = Palette.Clay)) }
                }
                Spacer(Modifier.height(20.dp))
                Text(S.about.t().uppercase(), style = Type.label)
                Spacer(Modifier.height(6.dp))
                Text(S.aboutBody.t(), style = Type.small.copy(color = Palette.Muted))
            }
        }
        if (picking) ExamDatePicker(state.examDay, onDismiss = { picking = false }) { vm.store.setExamDay(it); picking = false }
        ConfirmSheet(resetting, S.resetProgress.t(), S.resetConfirm.t(), S.reset.t(), onConfirm = { vm.store.reset(); resetting = false }, onDismiss = { resetting = false })
    }
}

/** Glass segmented control; the selected option is cream on a brighter pill. */
@Composable
private fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Glass).border(1.dp, Palette.Hairline, RoundedCornerShape(12.dp)).padding(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(if (on) Palette.GlassBright else Palette.Black.copy(alpha = 0f))
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, style = Type.small.copy(color = if (on) Palette.Cream else Palette.Muted)) }
        }
    }
}

@Composable
private fun Toggle(on: Boolean) {
    Box(
        Modifier.width(46.dp).height(28.dp).clip(RoundedCornerShape(50)).background(if (on) Palette.Sage else Palette.Glass)
            .border(1.dp, Palette.Hairline, RoundedCornerShape(50)).padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) { Box(Modifier.size(22.dp).clip(RoundedCornerShape(50)).background(Palette.Cream)) }
}

fun shortNumber(n: Int): String = when {
    n >= 1_000_000 -> "%.1fM".format(n / 1_000_000f)
    n >= 10_000 -> "${n / 1000}K"
    n >= 1_000 -> "%.1fK".format(n / 1000f)
    else -> "$n"
}
