package com.islammicapp.islamicquizz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.islammicapp.islamicquizz.domain.QuizSpec
import com.islammicapp.islamicquizz.domain.Rewards
import com.islammicapp.islamicquizz.ui.screens.MainScreen
import com.islammicapp.islamicquizz.ui.screens.QuizScreen
import com.islammicapp.islamicquizz.ui.screens.ResultScreen
import com.islammicapp.islamicquizz.ui.screens.SplashScreen
import com.islammicapp.islamicquizz.ui.screens.StageMapScreen
import com.islammicapp.islamicquizz.ui.components.IslamicBackground

sealed interface Screen {
    data object Splash : Screen
    data object Main : Screen
    data class Stages(val category: String) : Screen
    data class Quiz(val spec: QuizSpec, val id: Int) : Screen
    data class Result(val rewards: Rewards, val id: Int) : Screen
}

/** Pile de navigation minimale : l'application n'a que quelques écrans, pas besoin d'une bibliothèque. */
class NavViewModel : ViewModel() {
    var stack by mutableStateOf<List<Screen>>(listOf(Screen.Splash))
        private set
    var mainTab by mutableStateOf(0)

    private var counter = 0
    val top: Screen get() = stack.last()
    val canPop: Boolean get() = stack.size > 1 && top !is Screen.Main

    fun push(s: Screen) { stack = stack + s }
    fun pop() { if (stack.size > 1) stack = stack.dropLast(1) }
    fun replaceTop(s: Screen) { stack = stack.dropLast(1) + s }
    fun reset(vararg s: Screen) { stack = s.toList() }

    fun startQuiz(spec: QuizSpec) = push(Screen.Quiz(spec, ++counter))
    fun restartQuiz(spec: QuizSpec) = replaceTop(Screen.Quiz(spec, ++counter))
    fun showResult(r: Rewards) = replaceTop(Screen.Result(r, ++counter))
    fun goHome(tab: Int = mainTab) { mainTab = tab; reset(Screen.Main) }
}

@Composable
fun AppRoot() {
    val nav = viewModel<NavViewModel>()
    BackHandler(enabled = nav.canPop) { nav.pop() }

    IslamicBackground {
        AnimatedContent(
            targetState = nav.top,
            contentKey = { it::class to ((it as? Screen.Quiz)?.id ?: (it as? Screen.Result)?.id ?: (it as? Screen.Stages)?.category) },
            transitionSpec = {
                if (initialState is Screen.Splash) {
                    fadeIn(tween(500)) togetherWith fadeOut(tween(300))
                } else {
                    (fadeIn(tween(280)) + scaleIn(tween(280), initialScale = 0.96f) + slideInVertically(tween(280)) { it / 24 }) togetherWith
                        (fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 1.02f))
                }
            },
            label = "screens",
        ) { screen ->
            when (screen) {
                Screen.Splash -> SplashScreen(onDone = { nav.reset(Screen.Main) })
                Screen.Main -> MainScreen(nav)
                is Screen.Stages -> StageMapScreen(
                    categoryId = screen.category,
                    onBack = nav::pop,
                    onPlay = { stage -> nav.startQuiz(QuizSpec(com.islammicapp.islamicquizz.domain.QuizKind.STAGE, screen.category, stage)) },
                )
                is Screen.Quiz -> QuizScreen(
                    spec = screen.spec, instanceId = screen.id,
                    onExit = nav::pop,
                    onFinished = nav::showResult,
                )
                is Screen.Result -> ResultScreen(
                    rewards = screen.rewards,
                    onRetry = { nav.restartQuiz(screen.rewards.spec) },
                    onNext = { spec -> nav.restartQuiz(spec) },
                    onHome = { nav.goHome(0) },
                    onThemes = { nav.goHome(1) },
                )
            }
        }
    }
}
