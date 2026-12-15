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
            Question(dto.id, topic, dto.sign, dto.q, dto.options, dto.answer, dto.explain, dto.scene)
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
        // Picture questions first, as in the real exam where most questions have an image.
        weights.forEach { (topic, n) ->
            val pool = byTopic(topic).shuffled(rnd).sortedByDescending { it.scene != null || it.signId != null || it.optionSigns != null }
            picked += pool.take(n)
        }
        val rest = questions.filter { it !in picked }.shuffled(rnd)
        return (picked + rest).take(20).shuffled(rnd).map { it.shuffled(rnd) }
    }

    /** Signs people mix up, used first as wrong answers so sign questions need real knowledge. */
    private val confusable = mapOf(
        "x_no_stopping" to listOf("x_no_parking", "x_no_entry", "x_no_vehicles"),
        "x_no_parking" to listOf("x_no_stopping", "x_no_vehicles", "x_no_entry"),
        "x_no_entry" to listOf("x_no_vehicles", "x_no_stopping", "i_one_way"),
        "x_no_vehicles" to listOf("x_no_entry", "x_no_parking", "x_no_stopping"),
        "p_main" to listOf("p_main_end", "p_give_way", "i_one_way"),
        "p_main_end" to listOf("p_main", "p_give_way", "i_town_end"),
        "p_give_way" to listOf("p_stop", "p_main_end", "w_danger"),
        "p_stop" to listOf("p_give_way", "x_no_entry", "x_no_stopping"),
        "w_pedestrian" to listOf("i_crosswalk", "w_children", "x_no_pedestrians"),
        "i_crosswalk" to listOf("w_pedestrian", "x_no_pedestrians", "w_children"),
        "w_children" to listOf("w_pedestrian", "i_crosswalk", "x_no_pedestrians"),
        "x_no_pedestrians" to listOf("w_pedestrian", "i_crosswalk", "w_children"),
        "w_roundabout" to listOf("m_roundabout", "w_traffic_light", "w_danger"),
        "m_roundabout" to listOf("w_roundabout", "m_straight_right", "m_keep_right"),
        "x_speed_40" to listOf("m_min_speed", "x_no_overtaking", "w_danger"),
        "m_min_speed" to listOf("x_speed_40", "m_straight", "i_one_way"),
        "i_one_way" to listOf("m_straight", "x_no_entry", "i_dead_end"),
        "m_straight" to listOf("i_one_way", "m_straight_right", "m_right"),
        "m_right" to listOf("m_straight_right", "m_keep_right", "x_no_left"),
        "m_straight_right" to listOf("m_right", "m_straight", "m_keep_right"),
        "m_keep_right" to listOf("m_right", "m_straight_right", "i_one_way"),
        "x_no_left" to listOf("x_no_uturn", "m_right", "m_straight_right"),
        "x_no_uturn" to listOf("x_no_left", "x_no_entry", "m_roundabout"),
        "i_town_start" to listOf("i_town_end", "p_main", "i_dead_end"),
        "i_town_end" to listOf("i_town_start", "p_main_end", "i_dead_end"),
        "i_dead_end" to listOf("x_no_entry", "i_one_way", "p_main_end"),
        "i_parking" to listOf("x_no_parking", "x_no_stopping", "i_dead_end"),
        "w_rail_barrier" to listOf("w_danger", "w_traffic_light", "w_bump"),
        "w_bump" to listOf("w_danger", "w_bend_right", "w_rail_barrier"),
        "w_bend_right" to listOf("m_right", "w_danger", "w_roundabout"),
        "w_traffic_light" to listOf("w_danger", "w_rail_barrier", "w_roundabout"),
        "w_danger" to listOf("w_traffic_light", "w_bump", "w_bend_right"),
        "x_no_overtaking" to listOf("x_no_vehicles", "x_speed_40", "x_no_entry"),
    )

    private fun distractorsFor(sign: RoadSign, rnd: Random): List<RoadSign> {
        val picked = confusable[sign.id].orEmpty().map { Signs.get(it) }.toMutableList()
        val extra = Signs.all.filter { it.group == sign.group && it != sign && it !in picked }.shuffled(rnd)
        picked += extra
        return picked.distinct().take(3)
    }

    private fun signQuestions(): List<Question> = Signs.all.flatMap { sign ->
        val rnd = Random(sign.id.hashCode())
        val wrong = distractorsFor(sign, rnd)
        val options = listOf(sign) + wrong
        listOf(
            Question(
                id = "sign_${sign.id}",
                topic = Topic.SIGNS,
                signId = sign.id,
                text = L10n("Bu belgi nimani bildiradi?", "Что означает этот знак?"),
                options = options.map { it.name },
                answer = 0,
                explain = sign.meaning,
            ),
            Question(
                id = "signpick_${sign.id}",
                topic = Topic.SIGNS,
                signId = null,
                text = L10n("Qaysi belgi: «${sign.name.uz}»?", "Какой знак: «${sign.name.ru}»?"),
                options = options.map { it.name },
                answer = 0,
                explain = sign.meaning,
                optionSigns = options.map { it.id },
            ),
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
