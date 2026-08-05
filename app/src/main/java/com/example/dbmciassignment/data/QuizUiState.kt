package com.example.dbmciassignment.data

import com.example.dbmciassignment.model.Question
import com.example.dbmciassignment.model.Subjects
import com.example.dbmciassignment.viewmodel.Screen


// Wrapper to hold API data + Local Progress

// Update QuizUiState
data class QuizUiState(
    val screen: Screen = Screen.SPLASH,
    val isLoading: Boolean = true,
    val questions: List<Question> = emptyList(),
    val subjects: List<SubjectItemState> = emptyList(), // Changed to wrapper
    val currentSubject: Subjects? = null, // Track currently active module
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int = -1,
    val isAnswered: Boolean = false,
    val correctCount: Int = 0,
    val skippedCount: Int = 0,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val showStreakCelebration: Boolean = false,
    val errorResId: Int? = null
)