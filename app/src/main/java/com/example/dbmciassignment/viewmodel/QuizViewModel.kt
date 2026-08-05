package com.example.dbmciassignment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dbmciassignment.R
import com.example.dbmciassignment.data.QuizPreference
import com.example.dbmciassignment.data.QuizRepository
import com.example.dbmciassignment.data.QuizUiState
import com.example.dbmciassignment.data.SubjectItemState
import com.example.dbmciassignment.model.Question
import com.example.dbmciassignment.model.Subjects
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen {
    SPLASH,
    QUIZ,
    SUBJECTS,
    RESULTS
}


class QuizViewModel(private val repository: QuizRepository,private val prefs: QuizPreference) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var autoAdvanceJob: Job? = null

    init {
        loadSubjects()
    }

    fun loadSubjects() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null) }

            val subjects = try {
                repository.getSubjects()
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }

            // Map API subjects to local progress state
            val subjectStates = subjects.map { subject ->
                SubjectItemState(
                    subject = subject,
                    isCompleted = prefs.isCompleted(subject.id),
                    score = prefs.getScore(subject.id),
                    totalQuestions = prefs.getTotalQuestions(subject.id)
                )
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    subjects = subjectStates,
                    screen = Screen.SUBJECTS
                )
            }
        }
    }

    fun loadQuestions(subject: Subjects) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null, currentSubject = subject) }

            val questions = try {
                repository.getQuestions(subject.questions_url.removePrefix("https://gist.githubusercontent.com/"))
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }

            if (questions.isNotEmpty()) {
                _uiState.update { it.copy(isLoading = false, questions = questions, screen = Screen.QUIZ) }
            } else {
                _uiState.update { it.copy(isLoading = false, errorResId = R.string.error_load_questions) }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val currentState = _uiState.value
        if (currentState.isAnswered) return // Prevent multiple selections

        val currentQuestion = currentState.questions.getOrNull(currentState.currentIndex) ?: return
        val isCorrect = optionIndex == currentQuestion.correctOptionIndex

        val newStreak = if (isCorrect) currentState.streak + 1 else 0
        val newMaxStreak = maxOf(currentState.maxStreak, newStreak)
        val newCorrectCount = if (isCorrect) currentState.correctCount + 1 else currentState.correctCount

        // Trigger streak badge overlay if streak hits 3
        val triggerCelebration = isCorrect && (newStreak == 3)

        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                isAnswered = true,
                streak = newStreak,
                maxStreak = newMaxStreak,
                correctCount = newCorrectCount,
                showStreakCelebration = triggerCelebration
            )
        }

        // Auto advance after 2 seconds
        autoAdvanceJob = viewModelScope.launch {
            if (triggerCelebration) {
                // Keep celebration on screen for a moment
                delay(1200)
                _uiState.update { it.copy(showStreakCelebration = false) }
                delay(800)
            } else {
                delay(2000)
            }
            advanceToNextQuestion()
        }
    }

    fun skipQuestion() {
        // Cancel any pending auto-advance
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null

        val currentState = _uiState.value
        _uiState.update {
            it.copy(
                skippedCount = currentState.skippedCount + 1,
                streak = 0, // Reset current streak on skip
                isAnswered = false,
                selectedOptionIndex = -1,
                showStreakCelebration = false
            )
        }
        advanceToNextQuestion()
    }

    private fun advanceToNextQuestion() {
        val currentState = _uiState.value
        val nextIndex = currentState.currentIndex + 1

        if (nextIndex < currentState.questions.size) {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedOptionIndex = -1,
                    isAnswered = false
                )
            }
        } else {
            // End of quiz
            _uiState.update {
                it.copy(
                    screen = Screen.RESULTS
                )
            }
        }
    }

    fun finishQuiz(){
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        _uiState.update {
            it.copy(
                screen = Screen.SUBJECTS,
                currentIndex = 0,
                selectedOptionIndex = -1,
                isAnswered = false,
                correctCount = 0,
                skippedCount = 0,
                streak = 0,
                maxStreak = 0,
                showStreakCelebration = false,
                questions = emptyList()
            )
        }

    }

    fun goBack() {
        val currentScreen = _uiState.value.screen
        if (currentScreen == Screen.QUIZ || currentScreen == Screen.RESULTS) {
            finishQuiz()
        }
    }

    fun restartQuiz() {
        autoAdvanceJob?.cancel()
        autoAdvanceJob = null
        
        _uiState.update {
            QuizUiState(
                screen = Screen.QUIZ,
                isLoading = false,
                questions = it.questions, // Keep parsed questions
                currentIndex = 0,
                selectedOptionIndex = -1,
                isAnswered = false,
                correctCount = 0,
                skippedCount = 0,
                streak = 0,
                maxStreak = 0,
                showStreakCelebration = false
            )
        }
    }

    fun dismissStreakCelebration() {
        _uiState.update { it.copy(showStreakCelebration = false) }
    }
}

class QuizViewModelFactory(private val repository: QuizRepository,private val quizPreference: QuizPreference) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            return QuizViewModel(repository,quizPreference) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
