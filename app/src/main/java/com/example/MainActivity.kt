package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.TestScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ExamViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ExamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CCEExamApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CCEExamApp(viewModel: ExamViewModel) {
    val state by viewModel.uiState.collectAsState()

    when (state.currentScreen) {
        AppScreen.LOGIN -> {
            LoginScreen(
                initialName = state.candidateName,
                selectedMock = state.selectedMock,
                onSelectMock = { mock -> viewModel.selectMock(mock) },
                onStartExam = { name, mock -> viewModel.startExam(name, mock) }
            )
        }
        AppScreen.TEST -> {
            TestScreen(
                state = state,
                onSelectOption = { qId, opt -> viewModel.selectOption(qId, opt) },
                onClearResponse = { qId -> viewModel.clearResponse(qId) },
                onToggleMarkReview = { qId -> viewModel.toggleMarkForReview(qId) },
                onNavigateToQuestion = { idx -> viewModel.navigateToQuestion(idx) },
                onNextQuestion = { viewModel.nextQuestion() },
                onPrevQuestion = { viewModel.previousQuestion() },
                onFilterSubject = { sub -> viewModel.filterSubjectTab(sub) },
                onOpenPaletteSheet = { show -> viewModel.openPaletteSheet(show) },
                onOpenSubmitDialog = { show -> viewModel.openSubmitDialog(show) },
                onSubmitExam = { viewModel.submitExam() }
            )
        }
        AppScreen.RESULT -> {
            val result = state.examResult
            if (result != null) {
                ResultScreen(
                    result = result,
                    mockTitle = state.selectedMock.title,
                    questions = state.questions,
                    userAnswers = state.userAnswers,
                    currentFilter = state.reviewFilter,
                    onFilterChanged = { filter -> viewModel.setReviewFilter(filter) },
                    onRetakeTest = { viewModel.retakeExam() },
                    onExitHome = { viewModel.exitToHome() }
                )
            }
        }
    }
}
