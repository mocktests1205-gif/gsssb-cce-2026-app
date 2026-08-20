package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Mock01QuestionRepository
import com.example.data.Mock02QuestionRepository
import com.example.data.Mock03QuestionRepository
import com.example.data.Mock04QuestionRepository
import com.example.data.Mock05QuestionRepository
import com.example.data.Mock06QuestionRepository
import com.example.data.Mock07QuestionRepository
import com.example.data.Mock08QuestionRepository
import com.example.data.Mock09QuestionRepository
import com.example.data.Mock10QuestionRepository
import com.example.model.ExamResult
import com.example.model.MockTestType
import com.example.model.Question
import com.example.model.ReviewFilter
import com.example.model.Subject
import com.example.model.SubjectResult
import com.example.model.UserAnswer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    LOGIN,
    TEST,
    RESULT
}

data class ExamUiState(
    val currentScreen: AppScreen = AppScreen.LOGIN,
    val candidateName: String = "ઉમેદવાર (Candidate)",
    val selectedMock: MockTestType = MockTestType.MOCK_01,
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedSubjectTab: Subject? = null, // null means all
    val userAnswers: Map<Int, UserAnswer> = emptyMap(),
    val timeRemainingSeconds: Long = 120 * 60L, // 120 mins
    val isTimerRunning: Boolean = false,
    val showSubmitDialog: Boolean = false,
    val showPaletteSheet: Boolean = false,
    val examResult: ExamResult? = null,
    val reviewFilter: ReviewFilter = ReviewFilter.ALL,
    val selectedReviewQuestionIndex: Int = 0
)

class ExamViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        ExamUiState(
            selectedMock = MockTestType.MOCK_01,
            questions = Mock01QuestionRepository.allQuestions
        )
    )
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun selectMock(mock: MockTestType) {
        val questionList = when (mock) {
            MockTestType.MOCK_01 -> Mock01QuestionRepository.allQuestions
            MockTestType.MOCK_02 -> Mock02QuestionRepository.allQuestions
            MockTestType.MOCK_03 -> Mock03QuestionRepository.allQuestions
            MockTestType.MOCK_04 -> Mock04QuestionRepository.allQuestions
            MockTestType.MOCK_05 -> Mock05QuestionRepository.allQuestions
            MockTestType.MOCK_06 -> Mock06QuestionRepository.allQuestions
            MockTestType.MOCK_07 -> Mock07QuestionRepository.allQuestions
            MockTestType.MOCK_08 -> Mock08QuestionRepository.allQuestions
            MockTestType.MOCK_09 -> Mock09QuestionRepository.allQuestions
            MockTestType.MOCK_10 -> Mock10QuestionRepository.allQuestions
        }
        _uiState.update {
            it.copy(
                selectedMock = mock,
                questions = questionList
            )
        }
    }

    fun setCandidateName(name: String) {
        _uiState.update { it.copy(candidateName = name.ifBlank { "ઉમેદવાર" }) }
    }

    fun startExam(candidateName: String, mockTest: MockTestType = _uiState.value.selectedMock) {
        val name = candidateName.trim().ifBlank { "ઉમેદવાર (Candidate)" }
        val targetQuestions = when (mockTest) {
            MockTestType.MOCK_01 -> Mock01QuestionRepository.allQuestions
            MockTestType.MOCK_02 -> Mock02QuestionRepository.allQuestions
            MockTestType.MOCK_03 -> Mock03QuestionRepository.allQuestions
            MockTestType.MOCK_04 -> Mock04QuestionRepository.allQuestions
            MockTestType.MOCK_05 -> Mock05QuestionRepository.allQuestions
            MockTestType.MOCK_06 -> Mock06QuestionRepository.allQuestions
            MockTestType.MOCK_07 -> Mock07QuestionRepository.allQuestions
            MockTestType.MOCK_08 -> Mock08QuestionRepository.allQuestions
            MockTestType.MOCK_09 -> Mock09QuestionRepository.allQuestions
            MockTestType.MOCK_10 -> Mock10QuestionRepository.allQuestions
        }

        val initialAnswers = targetQuestions.associate { q ->
            q.id to UserAnswer(questionId = q.id, selectedOption = null)
        }

        _uiState.update {
            it.copy(
                candidateName = name,
                selectedMock = mockTest,
                currentScreen = AppScreen.TEST,
                questions = targetQuestions,
                currentQuestionIndex = 0,
                selectedSubjectTab = null,
                userAnswers = initialAnswers,
                timeRemainingSeconds = 120 * 60L,
                isTimerRunning = true,
                showSubmitDialog = false,
                showPaletteSheet = false,
                examResult = null
            )
        }

        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeRemainingSeconds > 0 && _uiState.value.isTimerRunning) {
                delay(1000L)
                _uiState.update { state ->
                    val newTime = state.timeRemainingSeconds - 1
                    if (newTime <= 0) {
                        state.copy(timeRemainingSeconds = 0, isTimerRunning = false)
                    } else {
                        state.copy(timeRemainingSeconds = newTime)
                    }
                }
                if (_uiState.value.timeRemainingSeconds <= 0) {
                    submitExam()
                    break
                }
            }
        }
    }

    fun selectOption(questionId: Int, option: String) {
        _uiState.update { state ->
            val existing = state.userAnswers[questionId] ?: UserAnswer(questionId = questionId, selectedOption = null)
            val updated = existing.copy(selectedOption = option)
            state.copy(userAnswers = state.userAnswers + (questionId to updated))
        }
    }

    fun clearResponse(questionId: Int) {
        _uiState.update { state ->
            val existing = state.userAnswers[questionId] ?: UserAnswer(questionId = questionId, selectedOption = null)
            val updated = existing.copy(selectedOption = null)
            state.copy(userAnswers = state.userAnswers + (questionId to updated))
        }
    }

    fun toggleMarkForReview(questionId: Int) {
        _uiState.update { state ->
            val existing = state.userAnswers[questionId] ?: UserAnswer(questionId = questionId, selectedOption = null)
            val updated = existing.copy(isMarkedForReview = !existing.isMarkedForReview)
            state.copy(userAnswers = state.userAnswers + (questionId to updated))
        }
    }

    fun navigateToQuestion(index: Int) {
        if (index in 0 until _uiState.value.questions.size) {
            _uiState.update { it.copy(currentQuestionIndex = index, showPaletteSheet = false) }
        }
    }

    fun nextQuestion() {
        val currentIndex = _uiState.value.currentQuestionIndex
        if (currentIndex < _uiState.value.questions.size - 1) {
            _uiState.update { it.copy(currentQuestionIndex = currentIndex + 1) }
        }
    }

    fun previousQuestion() {
        val currentIndex = _uiState.value.currentQuestionIndex
        if (currentIndex > 0) {
            _uiState.update { it.copy(currentQuestionIndex = currentIndex - 1) }
        }
    }

    fun filterSubjectTab(subject: Subject?) {
        _uiState.update { state ->
            val targetQuestionIndex = if (subject != null) {
                state.questions.indexOfFirst { it.subject == subject }.takeIf { it != -1 } ?: state.currentQuestionIndex
            } else {
                state.currentQuestionIndex
            }
            state.copy(selectedSubjectTab = subject, currentQuestionIndex = targetQuestionIndex)
        }
    }

    fun openSubmitDialog(show: Boolean) {
        _uiState.update { it.copy(showSubmitDialog = show) }
    }

    fun openPaletteSheet(show: Boolean) {
        _uiState.update { it.copy(showPaletteSheet = show) }
    }

    fun submitExam() {
        timerJob?.cancel()
        val state = _uiState.value
        val questions = state.questions
        val answers = state.userAnswers
        val timeSpent = (120 * 60L) - state.timeRemainingSeconds

        var totalCorrect = 0
        var totalIncorrect = 0
        var totalUnattempted = 0
        var totalAttempted = 0

        val subjectStats = Subject.values().map { subject ->
            val subjectQuestions = questions.filter { it.subject == subject }
            var subCorrect = 0
            var subIncorrect = 0
            var subUnattempted = 0
            var subAttempted = 0

            subjectQuestions.forEach { q ->
                val answer = answers[q.id]?.selectedOption
                when {
                    answer == null || answer == "E" -> {
                        subUnattempted++
                    }
                    answer == q.correctOption -> {
                        subCorrect++
                        subAttempted++
                    }
                    else -> {
                        subIncorrect++
                        subAttempted++
                    }
                }
            }

            val subScore = (subCorrect * 1.0) - (subIncorrect * 0.25)
            val subAccuracy = if (subAttempted > 0) (subCorrect.toDouble() / subAttempted * 100) else 0.0

            SubjectResult(
                subject = subject,
                totalQuestions = subjectQuestions.size,
                attempted = subAttempted,
                correct = subCorrect,
                incorrect = subIncorrect,
                unattempted = subUnattempted,
                score = subScore,
                accuracy = subAccuracy
            )
        }

        subjectStats.forEach {
            totalAttempted += it.attempted
            totalCorrect += it.correct
            totalIncorrect += it.incorrect
            totalUnattempted += it.unattempted
        }

        val grossScore = totalCorrect * 1.0
        val negativeMarks = totalIncorrect * 0.25
        val netScore = grossScore - negativeMarks
        val accuracy = if (totalAttempted > 0) (totalCorrect.toDouble() / totalAttempted * 100) else 0.0

        val result = ExamResult(
            candidateName = state.candidateName,
            totalQuestions = questions.size,
            totalAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            totalIncorrect = totalIncorrect,
            totalUnattempted = totalUnattempted,
            grossScore = grossScore,
            negativeMarks = negativeMarks,
            netScore = netScore,
            maxMarks = 150.0,
            accuracy = accuracy,
            timeTakenSeconds = timeSpent,
            subjectBreakdown = subjectStats
        )

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.RESULT,
                isTimerRunning = false,
                showSubmitDialog = false,
                showPaletteSheet = false,
                examResult = result,
                reviewFilter = ReviewFilter.ALL,
                selectedReviewQuestionIndex = 0
            )
        }
    }

    fun setReviewFilter(filter: ReviewFilter) {
        _uiState.update { it.copy(reviewFilter = filter) }
    }

    fun retakeExam() {
        startExam(_uiState.value.candidateName, _uiState.value.selectedMock)
    }

    fun exitToHome() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.LOGIN,
                isTimerRunning = false,
                showSubmitDialog = false,
                showPaletteSheet = false,
                examResult = null
            )
        }
    }
}
