package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.content.LearningContent
import com.example.data.content.QuizTrack
import com.example.data.local.QuizProgressEntity
import com.example.data.repository.LearnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveQuizSession(
    val track: QuizTrack,
    val questionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false
)

enum class LearnSectionTab(val label: String) {
    QUIZZES("Quizzes"),
    GLOSSARY("Glossary"),
    INDIA("India Guide"),
    SCHEMES("Sarkari Schemes")
}

data class LearnUiState(
    val selectedTab: LearnSectionTab = LearnSectionTab.QUIZZES,
    val progressMap: Map<String, QuizProgressEntity> = emptyMap(),
    val completedTracksCount: Int = 0,
    val totalTracksCount: Int = LearningContent.quizTracks.size,
    val overallAccuracyPercent: Int = 0,
    val glossaryQuery: String = "",
    val glossaryCategory: String = "All",
    val schemeQuery: String = "",
    val schemeCategory: String = "All",
    val activeQuiz: ActiveQuizSession? = null
)

class LearnViewModel(
    private val learnRepository: LearnRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(LearnSectionTab.QUIZZES)
    private val glossaryQuery = MutableStateFlow("")
    private val glossaryCategory = MutableStateFlow("All")
    private val schemeQuery = MutableStateFlow("")
    private val schemeCategory = MutableStateFlow("All")
    private val activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)

    private val filterFlow = combine(
        glossaryQuery,
        glossaryCategory,
        schemeQuery,
        schemeCategory
    ) { gQ, gC, sQ, sC -> listOf(gQ, gC, sQ, sC) }

    val uiState: StateFlow<LearnUiState> = combine(
        learnRepository.progressList,
        selectedTab,
        filterFlow,
        activeQuiz
    ) { progressList, tab, filters, quiz ->
        val map = progressList.associateBy { it.trackId }
        val completed = map.values.count { it.isCompleted }
        val totalBest = map.values.sumOf { it.bestScore }
        val totalPossible = map.values.sumOf { it.totalQuestions }
        val accuracy = if (totalPossible > 0) ((totalBest * 100.0) / totalPossible).toInt() else 0

        LearnUiState(
            selectedTab = tab,
            progressMap = map,
            completedTracksCount = completed,
            totalTracksCount = LearningContent.quizTracks.size,
            overallAccuracyPercent = accuracy,
            glossaryQuery = filters[0],
            glossaryCategory = filters[1],
            schemeQuery = filters[2],
            schemeCategory = filters[3],
            activeQuiz = quiz
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearnUiState()
    )

    fun selectTab(tab: LearnSectionTab) {
        selectedTab.value = tab
    }

    fun updateGlossaryQuery(query: String) {
        glossaryQuery.value = query
    }

    fun selectGlossaryCategory(category: String) {
        glossaryCategory.value = category
    }

    fun updateSchemeQuery(query: String) {
        schemeQuery.value = query
    }

    fun selectSchemeCategory(category: String) {
        schemeCategory.value = category
    }

    fun startQuiz(track: QuizTrack) {
        activeQuiz.value = ActiveQuizSession(track = track)
    }

    fun selectAnswer(optionIndex: Int) {
        val current = activeQuiz.value ?: return
        if (current.isAnswerRevealed || current.isFinished) return
        val question = current.track.questions[current.questionIndex]
        val isCorrect = optionIndex == question.correctIndex
        activeQuiz.value = current.copy(
            selectedOptionIndex = optionIndex,
            isAnswerRevealed = true,
            score = if (isCorrect) current.score + 1 else current.score
        )
    }

    fun advanceQuiz() {
        val current = activeQuiz.value ?: return
        if (!current.isAnswerRevealed) return
        val isLast = current.questionIndex >= current.track.questions.lastIndex
        if (isLast) {
            activeQuiz.value = current.copy(isFinished = true)
            viewModelScope.launch {
                learnRepository.recordQuizAttempt(
                    trackId = current.track.id,
                    score = current.score,
                    totalQuestions = current.track.questions.size
                )
            }
        } else {
            activeQuiz.value = current.copy(
                questionIndex = current.questionIndex + 1,
                selectedOptionIndex = null,
                isAnswerRevealed = false
            )
        }
    }

    fun retryQuiz() {
        val current = activeQuiz.value ?: return
        activeQuiz.value = ActiveQuizSession(track = current.track)
    }

    fun closeQuiz() {
        activeQuiz.value = null
    }

    class Factory(
        private val learnRepository: LearnRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LearnViewModel(learnRepository) as T
        }
    }
}
