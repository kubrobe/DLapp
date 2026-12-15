package uz.yolchi.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import uz.yolchi.app.data.ProgressStore
import uz.yolchi.app.data.Question
import uz.yolchi.app.data.QuestionBank
import uz.yolchi.app.data.Topic
import uz.yolchi.app.data.dueIds
import uz.yolchi.app.data.mistakeIds

/** Kinds of practice sessions that share the quiz screen. */
enum class Mode { LESSON, TOPIC, MIXED, REVIEW, SIGNS, MISTAKES }

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val bank = QuestionBank(app)
    val store = ProgressStore(app)
    val state = store.state

    fun buildSession(mode: Mode, arg: String?): List<Question> = rawSession(mode, arg).map { it.shuffled() }

    private fun rawSession(mode: Mode, arg: String?): List<Question> {
        val s = state.value
        return when (mode) {
            Mode.LESSON -> bank.lessons.getOrNull(arg?.toIntOrNull() ?: 0)?.questionIds.orEmpty().mapNotNull(bank::get).shuffled()
            Mode.TOPIC -> bank.byTopic(Topic.byId(arg ?: Topic.SIGNS.id)).let { list ->
                // Weak and unseen questions first, then the rest.
                list.sortedBy { (s.cards[it.id]?.box ?: 0) * 10 + (0..9).random() }.take(12)
            }
            Mode.MIXED -> bank.questions.shuffled().take(15)
            Mode.REVIEW -> s.dueIds(store.today()).mapNotNull(bank::get).take(15).shuffled()
            Mode.MISTAKES -> s.mistakeIds().mapNotNull(bank::get).shuffled().take(15)
            Mode.SIGNS -> bank.byTopic(Topic.SIGNS).filter { it.id.startsWith("sign") }.shuffled().take(12)
        }
    }
}
