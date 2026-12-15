package uz.yolchi.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test
import uz.yolchi.app.data.L10n
import uz.yolchi.app.data.Lang
import uz.yolchi.app.data.Question
import uz.yolchi.app.data.Signs
import uz.yolchi.app.data.Topic
import uz.yolchi.app.i18n.LocalLang
import uz.yolchi.app.ui.components.Glass
import uz.yolchi.app.ui.components.Grain
import uz.yolchi.app.ui.components.Mascot
import uz.yolchi.app.ui.components.Mood
import uz.yolchi.app.ui.components.SignArt
import uz.yolchi.app.ui.screens.OptionState
import uz.yolchi.app.ui.screens.QuestionView
import uz.yolchi.app.ui.screens.SessionResult
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type
import uz.yolchi.app.ui.theme.YolchiTheme

/** Renders key screens to PNG (./gradlew recordPaparazziDebug) so the look can be reviewed without a device. */
class SnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, theme = "android:Theme.Material.NoActionBar")

    @Composable
    private fun Frame(lang: Lang = Lang.UZ, content: @Composable () -> Unit) {
        YolchiTheme {
            CompositionLocalProvider(LocalLang provides lang, androidx.compose.ui.platform.LocalInspectionMode provides true) {
                Box(Modifier.fillMaxSize().background(Palette.Black)) {
                    content()
                    Grain()
                }
            }
        }
    }

    @Test
    fun signs() = paparazzi.snapshot {
        Frame {
            Column(Modifier.padding(12.dp)) {
                Signs.all.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                        row.forEach { s ->
                            Column(Modifier.weight(1f)) {
                                SignArt(s.id, Modifier.fillMaxWidth().aspectRatio(1f))
                                Text(s.id, style = Type.tiny, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    private val sample = Question(
        id = "demo", topic = Topic.INTERSECTIONS, signId = "p_main",
        text = L10n("Siz «Asosiy yo‘l» belgisi bo‘ylab ketyapsiz. Kim yo‘l berishi kerak?", "Вы едете по главной дороге. Кто должен уступить?"),
        options = listOf(L10n("U sizga yo‘l beradi", "Он уступает вам"), L10n("Siz unga", "Вы ему"), L10n("Kim o‘ngda bo‘lsa", "Кто справа")),
        answer = 0, explain = L10n("", ""),
    )

    @Test
    fun questionIdle() = paparazzi.snapshot {
        Frame { Box(Modifier.padding(20.dp)) { QuestionView(sample, List(3) { OptionState.Idle }, true) {} } }
    }

    @Test
    fun questionAnsweredRu() = paparazzi.snapshot {
        Frame(Lang.RU) {
            Box(Modifier.padding(20.dp)) {
                QuestionView(sample, listOf(OptionState.Correct, OptionState.Wrong, OptionState.Dim), false) {}
            }
        }
    }

    private val bankScenes: List<Pair<String, uz.yolchi.app.data.Scene>> by lazy {
        val text = java.io.File("src/main/assets/questions.json").readText()
        val file = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            .decodeFromString(uz.yolchi.app.data.QuestionFile.serializer(), text)
        file.questions.mapNotNull { q -> q.scene?.let { q.id to it } }
    }

    private fun sceneGrid(from: Int) = paparazzi.snapshot {
        Frame {
            Column(Modifier.padding(8.dp)) {
                bankScenes.drop(from).take(9).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                        row.forEach { (id, sc) ->
                            Column(Modifier.weight(1f)) {
                                uz.yolchi.app.ui.components.SceneArt(sc, Modifier.fillMaxWidth().aspectRatio(1f))
                                Text(id, style = Type.tiny)
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    @Test fun scenes1() = sceneGrid(0)
    @Test fun scenes2() = sceneGrid(9)
    @Test fun scenes3() = sceneGrid(18)

    @Test
    fun sceneQuestion() = paparazzi.snapshot {
        val (_, sc) = bankScenes[11]
        Frame {
            Box(Modifier.padding(20.dp)) {
                QuestionView(
                    sample.copy(signId = null, scene = sc, text = L10n("Transport vositalari qaysi tartibda o‘tadi?", "")),
                    listOf(OptionState.Idle, OptionState.Idle, OptionState.Idle), true,
                ) {}
            }
        }
    }

    @Test
    fun signPick() = paparazzi.snapshot {
        Frame {
            Box(Modifier.padding(20.dp)) {
                QuestionView(
                    sample.copy(
                        signId = null, text = L10n("Qaysi belgi: «To‘xtab turish taqiqlangan»?", ""),
                        options = List(4) { L10n("", "") },
                        optionSigns = listOf("x_no_stopping", "x_no_parking", "x_no_entry", "x_no_vehicles"), answer = 0,
                    ),
                    listOf(OptionState.Correct, OptionState.Wrong, OptionState.Dim, OptionState.Dim), false,
                ) {}
            }
        }
    }

    @Test
    fun result() = paparazzi.snapshot {
        Frame { SessionResult("Dars tugadi", 0.83f, 70, perfect = false, empty = false) {} }
    }

    @Test
    fun mascotAndGlass() = paparazzi.snapshot {
        Frame {
            Column(Modifier.padding(20.dp)) {
                Row { Mood.entries.forEach { Mascot(it, Modifier.size(80.dp)) } }
                Spacer(Modifier.size(20.dp))
                Glass(Modifier.fillMaxWidth()) {
                    Text("IMTIHON SANASI", style = Type.label)
                    Row { Text("24", style = Type.hero); Text(" kun qoldi", style = Type.body) }
                }
            }
        }
    }
}
