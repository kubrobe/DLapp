package uz.yolchi.app.data

import android.content.Context
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * Loads assets/questions.json and adds one "what does this sign mean?" question per drawn sign.
 * To add questions, append to questions.json (see README for the format). No code change needed.
 */
class QuestionBank(context: Context) {
    val questions: List<Question>
    val lessons: List<Lesson>
    private val byId: Map<String, Question>

    init {
        val json = Json { ignoreUnknownKeys = true }
        val text = context.assets.open("questions.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val file = json.decodeFromString(QuestionFile.serializer(), text)
        val fromFile = file.questions.mapNotNull { dto ->
            val topic = Topic.entries.firstOrNull { it.id == dto.topic } ?: return@mapNotNull null
            if (dto.answer !in dto.options.indices) return@mapNotNull null
            Question(dto.id, topic, dto.sign, dto.q, dto.options, dto.answer, dto.explain)
        }
        questions = signQuestions() + fromFile
        byId = questions.associateBy { it.id }
        lessons = buildLessons()
    }

    fun get(id: String): Question? = byId[id]
    fun byTopic(topic: Topic): List<Question> = questions.filter { it.topic == topic }
    fun count(topic: Topic): Int = questions.count { it.topic == topic }

    /** Mock exam: 20 questions spread across topics like the real test. */
    fun examSet(rnd: Random = Random.Default): List<Question> {
        val weights = mapOf(
            Topic.SIGNS to 4, Topic.INTERSECTIONS to 3, Topic.SIGNALS to 3, Topic.MANEUVERS to 4,
            Topic.SPECIAL to 2, Topic.GENERAL to 1, Topic.TRANSPORT to 1, Topic.SAFETY to 2,
        )
        val picked = mutableListOf<Question>()
        weights.forEach { (topic, n) -> picked += byTopic(topic).shuffled(rnd).take(n) }
        val rest = questions.filter { it !in picked }.shuffled(rnd)
        return (picked + rest).take(20).shuffled(rnd)
    }

    private fun signQuestions(): List<Question> = Signs.all.map { sign ->
        val rnd = Random(sign.id.hashCode())
        val sameGroup = Signs.all.filter { it.group == sign.group && it.id != sign.id }.shuffled(rnd)
        val others = Signs.all.filter { it.group != sign.group }.shuffled(rnd)
        val distractors = (sameGroup.take(2) + others.take(1) + sameGroup.drop(2)).take(3)
        val options = (distractors + sign).shuffled(rnd)
        Question(
            id = "sign_${sign.id}",
            topic = Topic.SIGNS,
            signId = sign.id,
            text = L10n("Bu belgi nimani bildiradi?", "Что означает этот знак?"),
            options = options.map { it.name },
            answer = options.indexOf(sign),
            explain = sign.meaning,
        )
    }

    private fun buildLessons(): List<Lesson> {
        val order = listOf(
            Topic.GENERAL, Topic.SIGNS, Topic.SIGNALS, Topic.INTERSECTIONS,
            Topic.MANEUVERS, Topic.SPECIAL, Topic.TRANSPORT, Topic.SAFETY,
        )
        val chunks = order.associateWith { topic ->
            val list = byTopic(topic)
            val c = list.chunked(LESSON_SIZE).toMutableList()
            if (c.size > 1 && c.last().size < 3) {
                val tail = c.removeAt(c.size - 1)
                c[c.size - 1] = c.last() + tail
            }
            c
        }
        // Interleave: first lesson of each topic, then second of each, so the path mixes subjects.
        val out = mutableListOf<Lesson>()
        val maxRounds = chunks.values.maxOf { it.size }
        for (round in 0 until maxRounds) {
            for (topic in order) {
                val chunk = chunks[topic]?.getOrNull(round) ?: continue
                out += Lesson(out.size, topic, topic.title, chunk.map { it.id })
            }
        }
        return out
    }

    companion object { const val LESSON_SIZE = 6 }
}
