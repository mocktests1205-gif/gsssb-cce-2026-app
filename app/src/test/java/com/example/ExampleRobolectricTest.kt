package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
import com.example.model.MockTestType
import com.example.model.Subject
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ExamViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun testAppNameResource() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CCE 2026", appName)
    }

    @Test
    fun testAllMocksIntegrity() {
        val allMocks = listOf(
            Mock01QuestionRepository.allQuestions,
            Mock02QuestionRepository.allQuestions,
            Mock03QuestionRepository.allQuestions,
            Mock04QuestionRepository.allQuestions,
            Mock05QuestionRepository.allQuestions,
            Mock06QuestionRepository.allQuestions,
            Mock07QuestionRepository.allQuestions,
            Mock08QuestionRepository.allQuestions,
            Mock09QuestionRepository.allQuestions,
            Mock10QuestionRepository.allQuestions
        )

        assertEquals(10, allMocks.size)

        allMocks.forEachIndexed { mockIndex, questions ->
            assertEquals("Mock ${mockIndex + 1} count mismatch", 150, questions.size)

            questions.forEachIndexed { qIndex, question ->
                assertEquals("Question ID mismatch in Mock ${mockIndex + 1}", qIndex + 1, question.id)
                assertNotNull(question.questionText)
                assertTrue("Question text empty in Mock ${mockIndex + 1} Q${question.id}", question.questionText.isNotBlank())
                assertTrue(question.optionA.isNotBlank())
                assertTrue(question.optionB.isNotBlank())
                assertTrue(question.optionC.isNotBlank())
                assertTrue(question.optionD.isNotBlank())
                assertTrue(listOf("A", "B", "C", "D").contains(question.correctOption))
                assertTrue("Explanation empty in Mock ${mockIndex + 1} Q${question.id}", question.explanation.isNotBlank())
            }

            val maths = questions.filter { it.subject == Subject.MATHS }
            val reasoning = questions.filter { it.subject == Subject.REASONING }
            val gujarati = questions.filter { it.subject == Subject.GUJARATI }
            val english = questions.filter { it.subject == Subject.ENGLISH }
            val gaca = questions.filter { it.subject == Subject.GA_CA }

            assertEquals(30, maths.size)
            assertEquals(60, reasoning.size)
            assertEquals(15, gujarati.size)
            assertEquals(15, english.size)
            assertEquals(30, gaca.size)
        }
    }

    @Test
    fun testMockSelectionAndExamFlow() {
        val vm = ExamViewModel()
        
        // 1. Initial state is login
        assertEquals(AppScreen.LOGIN, vm.uiState.value.currentScreen)
        assertEquals(MockTestType.MOCK_01, vm.uiState.value.selectedMock)

        // 2. Select Mock 02
        vm.selectMock(MockTestType.MOCK_02)
        assertEquals(MockTestType.MOCK_02, vm.uiState.value.selectedMock)
        assertEquals(150, vm.uiState.value.questions.size)

        // 3. Start Mock 02 exam
        vm.startExam("ઉમેદવાર મોક ૦૨", MockTestType.MOCK_02)
        assertEquals(AppScreen.TEST, vm.uiState.value.currentScreen)
        assertEquals(150, vm.uiState.value.questions.size)
        assertEquals(120 * 60L, vm.uiState.value.timeRemainingSeconds)

        // 4. Test Navigation and Option Selection
        vm.selectOption(1, "B") // Correct (+1.00)
        vm.selectOption(2, "A") // Incorrect (-0.25)
        vm.toggleMarkForReview(3)
        vm.selectOption(3, "E") // Skipped (0)

        vm.nextQuestion()
        assertEquals(1, vm.uiState.value.currentQuestionIndex)
        vm.previousQuestion()
        assertEquals(0, vm.uiState.value.currentQuestionIndex)

        // 5. Submit Exam
        vm.submitExam()
        assertEquals(AppScreen.RESULT, vm.uiState.value.currentScreen)

        val result = vm.uiState.value.examResult
        assertNotNull(result)
        assertEquals(1, result!!.totalCorrect)
        assertEquals(1, result.totalIncorrect)
        assertEquals(148, result.totalUnattempted)
        assertEquals(2, result.totalAttempted)

        // Net score: 1.00 - 0.25 = 0.75
        assertEquals(0.75, result.netScore, 0.001)
        assertEquals(50.0, result.accuracy, 0.001)

        // 6. Retake test & Exit to Home
        vm.retakeExam()
        assertEquals(AppScreen.TEST, vm.uiState.value.currentScreen)
        assertEquals(MockTestType.MOCK_02, vm.uiState.value.selectedMock)

        vm.exitToHome()
        assertEquals(AppScreen.LOGIN, vm.uiState.value.currentScreen)
    }

    @Test
    fun testMock10SelectionAndExamFlow() {
        val vm = ExamViewModel()

        // 1. Select Mock 10
        vm.selectMock(MockTestType.MOCK_10)
        assertEquals(MockTestType.MOCK_10, vm.uiState.value.selectedMock)
        assertEquals(150, vm.uiState.value.questions.size)

        // 2. Start Mock 10 exam
        vm.startExam("ટોપર ઉમેદવાર", MockTestType.MOCK_10)
        assertEquals(AppScreen.TEST, vm.uiState.value.currentScreen)
        assertEquals(150, vm.uiState.value.questions.size)
        assertEquals(120 * 60L, vm.uiState.value.timeRemainingSeconds)

        // 3. Option Selection
        // In Mock 10, Q1 correct is A, Q2 correct is B
        vm.selectOption(1, "A") // Correct (+1.00)
        vm.selectOption(2, "A") // Incorrect (-0.25)
        vm.toggleMarkForReview(3)
        vm.selectOption(3, "E") // Skipped (0)

        // 4. Submit Exam
        vm.submitExam()
        assertEquals(AppScreen.RESULT, vm.uiState.value.currentScreen)

        val result = vm.uiState.value.examResult
        assertNotNull(result)
        assertEquals(1, result!!.totalCorrect)
        assertEquals(1, result.totalIncorrect)
        assertEquals(148, result.totalUnattempted)
        assertEquals(2, result.totalAttempted)

        // Net score: 1.00 - 0.25 = 0.75
        assertEquals(0.75, result.netScore, 0.001)
        assertEquals(50.0, result.accuracy, 0.001)

        // 5. Retake test & Exit to Home
        vm.retakeExam()
        assertEquals(AppScreen.TEST, vm.uiState.value.currentScreen)
        assertEquals(MockTestType.MOCK_10, vm.uiState.value.selectedMock)

        vm.exitToHome()
        assertEquals(AppScreen.LOGIN, vm.uiState.value.currentScreen)
    }
}
