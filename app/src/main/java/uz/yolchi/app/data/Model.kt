package uz.yolchi.app.data

import kotlinx.serialization.Serializable

enum class Lang { UZ, RU }

/** A piece of text in both app languages. */
@Serializable
data class L10n(val uz: String, val ru: String) {
    fun get(lang: Lang): String = if (lang == Lang.UZ) uz else ru
}

/** The eight topics follow the official exam's sections. */
enum class Topic(val id: String, val title: L10n, val icon: String) {
    SIGNS("signs", L10n("Yo‘l belgilari", "Дорожные знаки"), "sign"),
    INTERSECTIONS("intersections", L10n("Chorrahalar", "Перекрёстки"), "cross"),
    SIGNALS("signals", L10n("Ishoralar va chiziqlar", "Сигналы и разметка"), "light"),
    MANEUVERS("maneuvers", L10n("Manyovr, tezlik, to‘xtash", "Манёвры, скорость, остановка"), "turn"),
    SPECIAL("special", L10n("Maxsus vaziyatlar", "Особые ситуации"), "rail"),
    GENERAL("general", L10n("Umumiy qoidalar", "Общие положения"), "book"),
    TRANSPORT("transport", L10n("Shatak va tashish", "Буксировка и перевозка"), "tow"),
    SAFETY("safety", L10n("Xavfsizlik va birinchi yordam", "Безопасность и первая помощь"), "heart");

    companion object {
        fun byId(id: String): Topic = entries.first { it.id == id }
    }
}

/** One multiple-choice question as stored in assets/questions.json. */
@Serializable
data class QuestionDto(
    val id: String,
    val topic: String,
    val sign: String? = null,
    val q: L10n,
    val options: List<L10n>,
    val answer: Int,
    val explain: L10n,
    val scene: Scene? = null,
)

data class Question(
    val id: String,
    val topic: Topic,
    /** Optional road sign drawn above the question. */
    val signId: String?,
    val text: L10n,
    val options: List<L10n>,
    val answer: Int,
    val explain: L10n,
    /** Optional top-down road situation drawn above the question. */
    val scene: Scene? = null,
    /** When set, each option is shown as this road sign's picture instead of text. */
    val optionSigns: List<String>? = null,
) {
    /** Same question with options in a random order, so the right answer's position can't be learned. */
    fun shuffled(rnd: kotlin.random.Random = kotlin.random.Random.Default): Question {
        val order = options.indices.shuffled(rnd)
        return copy(
            options = order.map { options[it] },
            optionSigns = optionSigns?.let { list -> order.map { list[it] } },
            answer = order.indexOf(answer),
        )
    }
}

@Serializable
data class QuestionFile(val version: Int, val source: String, val questions: List<QuestionDto>)

data class Lesson(
    val index: Int,
    val topic: Topic,
    val title: L10n,
    val questionIds: List<String>,
)
