package uz.yolchi.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

/** Leitner card for spaced repetition. Box 1 = due again soon, box 5 = mastered. */
@Serializable
data class Card(val box: Int = 1, val due: Long = 0, val seen: Int = 0, val wrong: Int = 0)

@Serializable
data class TopicStat(val seen: Int = 0, val correct: Int = 0) {
    val accuracy: Float get() = if (seen == 0) 0f else correct.toFloat() / seen
}

@Serializable
data class ExamRecord(val day: Long, val correct: Int, val total: Int, val seconds: Int, val passed: Boolean)

@Serializable
data class ProgressState(
    val onboarded: Boolean = false,
    val lang: Lang = Lang.UZ,
    val examDay: Long? = null,
    val xp: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDay: Long? = null,
    val todayDay: Long = 0,
    val todayXp: Int = 0,
    val dailyGoal: Int = 50,
    val lessonsDone: Set<Int> = emptySet(),
    val cards: Map<String, Card> = emptyMap(),
    val topics: Map<String, TopicStat> = emptyMap(),
    val exams: List<ExamRecord> = emptyList(),
    val haptics: Boolean = true,
)

/** Everything the app remembers, kept offline in one JSON blob in SharedPreferences. */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("yolchi", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _state = MutableStateFlow(load())
    val state: StateFlow<ProgressState> = _state.asStateFlow()

    private fun load(): ProgressState = prefs.getString(KEY, null)?.let {
        runCatching { json.decodeFromString(ProgressState.serializer(), it) }.getOrNull()
    } ?: ProgressState()

    private fun update(f: (ProgressState) -> ProgressState) {
        val next = f(_state.value)
        _state.value = next
        prefs.edit().putString(KEY, json.encodeToString(ProgressState.serializer(), next)).apply()
    }

    fun today(): Long = LocalDate.now().toEpochDay()

    fun finishOnboarding(lang: Lang, examDay: Long?) = update { it.copy(onboarded = true, lang = lang, examDay = examDay) }
    fun setLang(lang: Lang) = update { it.copy(lang = lang) }
    fun setExamDay(day: Long?) = update { it.copy(examDay = day) }
    fun setDailyGoal(goal: Int) = update { it.copy(dailyGoal = goal) }
    fun setHaptics(on: Boolean) = update { it.copy(haptics = on) }
    fun reset() = update { ProgressState(onboarded = true, lang = it.lang, examDay = it.examDay) }

    fun recordAnswer(q: Question, correct: Boolean) = update { s ->
        val today = today()
        val old = s.cards[q.id] ?: Card()
        val card = if (correct) {
            val box = if (old.seen == 0) 2 else (old.box + 1).coerceAtMost(5)
            old.copy(box = box, due = today + INTERVALS[box], seen = old.seen + 1)
        } else {
            old.copy(box = 1, due = today, seen = old.seen + 1, wrong = old.wrong + 1)
        }
        val t = s.topics[q.topic.id] ?: TopicStat()
        s.copy(
            cards = s.cards + (q.id to card),
            topics = s.topics + (q.topic.id to TopicStat(t.seen + 1, t.correct + if (correct) 1 else 0)),
        )
    }

    /** Adds XP, moves the streak forward once per day and marks a lesson done. */
    fun finishSession(xp: Int, lessonIndex: Int? = null) = update { s ->
        val today = today()
        val streak = when (s.lastActiveDay) {
            today -> s.streak
            today - 1 -> s.streak + 1
            else -> 1
        }
        val todayXp = if (s.todayDay == today) s.todayXp + xp else xp
        s.copy(
            xp = s.xp + xp,
            streak = streak,
            bestStreak = maxOf(s.bestStreak, streak),
            lastActiveDay = today,
            todayDay = today,
            todayXp = todayXp,
            lessonsDone = if (lessonIndex != null) s.lessonsDone + lessonIndex else s.lessonsDone,
        )
    }

    fun recordExam(record: ExamRecord) = update { it.copy(exams = (it.exams + record).takeLast(30)) }

    companion object {
        private const val KEY = "progress_v1"
        /** Days until a card in box N comes back. */
        val INTERVALS = longArrayOf(0, 0, 1, 3, 7, 16)
    }
}

/** Derived values used by several screens. */
fun ProgressState.currentStreak(today: Long): Int =
    if (lastActiveDay != null && lastActiveDay >= today - 1) streak else 0

fun ProgressState.xpToday(today: Long): Int = if (todayDay == today) todayXp else 0

fun ProgressState.dueIds(today: Long): List<String> =
    cards.filter { (_, c) -> c.due <= today && c.box < 5 }
        .entries.sortedWith(compareBy({ it.value.box }, { -it.value.wrong })).map { it.key }

fun ProgressState.mistakeIds(): List<String> =
    cards.filter { it.value.wrong > 0 && it.value.box <= 2 }.keys.toList()

fun ProgressState.masteredCount(): Int = cards.count { it.value.box >= 4 }

/** 0..1 estimate: half coverage of the bank, half recent accuracy (mock exams weigh in when present). */
fun ProgressState.readiness(totalQuestions: Int): Float {
    if (totalQuestions == 0) return 0f
    val coverage = cards.size.toFloat() / totalQuestions
    val seen = topics.values.sumOf { it.seen }
    val acc = if (seen == 0) 0f else topics.values.sumOf { it.correct }.toFloat() / seen
    val recent = exams.takeLast(3)
    val examScore = if (recent.isEmpty()) acc else recent.map { it.correct.toFloat() / it.total }.average().toFloat()
    return (coverage * 0.4f + acc * 0.3f + examScore * 0.3f).coerceIn(0f, 1f)
}
