package uz.yolchi.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import uz.yolchi.app.AppViewModel
import uz.yolchi.app.Mode
import uz.yolchi.app.data.L10n
import uz.yolchi.app.i18n.S
import uz.yolchi.app.i18n.t
import uz.yolchi.app.ui.components.Icon
import uz.yolchi.app.ui.components.LineIcon
import uz.yolchi.app.ui.theme.Palette
import uz.yolchi.app.ui.theme.Type

private data class Tab(val icon: Icon, val label: L10n)

private val tabs = listOf(
    Tab(Icon.Home, S.navHome), Tab(Icon.Practice, S.navPractice), Tab(Icon.Signs, S.navSigns),
    Tab(Icon.Exam, S.navExam), Tab(Icon.Stats, S.navStats),
)

@Composable
fun MainScreen(vm: AppViewModel, openQuiz: (Mode, String?) -> Unit, openExam: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            tab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (fadeIn(tween(240)) + androidx.compose.animation.slideInHorizontally(tween(300)) { it / 10 * dir }) togetherWith
                    (fadeOut(tween(140)) + androidx.compose.animation.slideOutHorizontally(tween(200)) { -it / 14 * dir })
            },
            label = "tab",
        ) { t ->
            when (t) {
                0 -> HomeTab(vm, openQuiz, openExam, onTab = { tab = it })
                1 -> PracticeTab(vm, openQuiz)
                2 -> SignsTab(openQuiz)
                3 -> ExamTab(vm, openExam)
                else -> StatsTab(vm, openQuiz)
            }
        }
        NavBar(tab, Modifier.align(Alignment.BottomCenter)) { tab = it }
    }
}

/** Floating glass navigation bar. Active item in cream, others muted. */
@Composable
private fun NavBar(selected: Int, modifier: Modifier, onSelect: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth()
            .clip(shape).background(Color(0xE6121212)).border(1.dp, Palette.Hairline, shape).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        tabs.forEachIndexed { i, t ->
            val c = if (i == selected) Palette.Cream else Palette.Muted
            val bounce by androidx.compose.animation.core.animateFloatAsState(if (i == selected) 1.12f else 1f, uz.yolchi.app.ui.theme.Motion.springy(), label = "nb")
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .clickable(remember { MutableInteractionSource() }, indication = null) {
                        if (i != selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(i)
                    }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LineIcon(t.icon, c, Modifier.graphicsLayer { scaleX = bounce; scaleY = bounce; translationY = (1f - bounce) * 18f })
                Spacer(Modifier.height(3.dp))
                Text(t.label.t(), style = Type.tiny.copy(color = c))
            }
        }
    }
}

/** Bottom space so content clears the floating nav bar. */
val NavClearance = 110.dp
