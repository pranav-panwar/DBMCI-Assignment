package com.example.dbmciassignment.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.dbmciassignment.model.Subjects
import com.example.dbmciassignment.ui.components.QuestionComponent
import com.example.dbmciassignment.ui.components.ResultsComponent
import com.example.dbmciassignment.ui.components.SplashComponent
import com.example.dbmciassignment.ui.components.SubjectsComponent
import com.example.dbmciassignment.viewmodel.QuizViewModel
import com.example.dbmciassignment.viewmodel.Screen

@Composable
fun QuizApp(
    viewModel: QuizViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
        },
        label = "screenTransition",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            Screen.SPLASH -> {
                SplashComponent(
                    isLoading = state.isLoading,
                    errorResId = state.errorResId,
                    onRetry = { viewModel.loadSubjects() }
                )
            }
            Screen.SUBJECTS->{
                SubjectsComponent(state=state
                , onSubjectTap = {
                        viewModel.loadQuestions(it)
                    }
                )
            }
            Screen.QUIZ -> {
                QuestionComponent(
                    state = state,
                    onOptionSelected = { index -> viewModel.selectOption(index) },
                    onSkip = { viewModel.skipQuestion() }
                )
            }
            Screen.RESULTS -> {
                ResultsComponent(
                    state = state,
                    onRestart = { viewModel.finishQuiz() }
                )
            }
        }
    }
}
