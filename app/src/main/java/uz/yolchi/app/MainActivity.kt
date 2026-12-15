package uz.yolchi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uz.yolchi.app.i18n.LocalLang
import uz.yolchi.app.ui.components.BoxWithBg
import uz.yolchi.app.ui.components.Grain
import uz.yolchi.app.ui.screens.ExamScreen
import uz.yolchi.app.ui.screens.MainScreen
import uz.yolchi.app.ui.screens.OnboardingScreen
import uz.yolchi.app.ui.screens.QuizScreen
import uz.yolchi.app.ui.theme.YolchiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { YolchiTheme { App() } }
    }
}

@Composable
fun App(vm: AppViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    CompositionLocalProvider(LocalLang provides state.lang) {
        BoxWithBg(Modifier.fillMaxSize()) {
            NavHost(
                navController = nav,
                startDestination = if (state.onboarded) "main" else "onboarding",
                enterTransition = { fadeIn(tween(260)) + slideInVertically(tween(320)) { it / 24 } },
                exitTransition = { fadeOut(tween(180)) },
                popEnterTransition = { fadeIn(tween(260)) },
                popExitTransition = { fadeOut(tween(180)) },
            ) {
                composable("onboarding") {
                    OnboardingScreen(vm) {
                        nav.navigate("main") { popUpTo("onboarding") { inclusive = true } }
                    }
                }
                composable("main") {
                    MainScreen(
                        vm = vm,
                        openQuiz = { mode, arg -> nav.navigate("quiz/${mode.name}/${arg ?: "-"}") },
                        openExam = { nav.navigate("exam") },
                    )
                }
                composable(
                    "quiz/{mode}/{arg}",
                    arguments = listOf(navArgument("mode") { type = NavType.StringType }, navArgument("arg") { type = NavType.StringType }),
                ) { entry ->
                    val mode = Mode.valueOf(entry.arguments?.getString("mode") ?: Mode.MIXED.name)
                    val arg = entry.arguments?.getString("arg")?.takeIf { it != "-" }
                    QuizScreen(vm, mode, arg, onClose = { nav.popBackStack() })
                }
                composable("exam") { ExamScreen(vm, onClose = { nav.popBackStack() }) }
            }
            Grain()
        }
    }
}
