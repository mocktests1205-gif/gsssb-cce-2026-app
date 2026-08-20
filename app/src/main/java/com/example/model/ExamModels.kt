package com.example.model

enum class Subject(val displayName: String, val gujaratiName: String, val totalQuestions: Int) {
    MATHS("Quantitative Aptitude", "ગણિત", 30),
    REASONING("Reasoning & Logic", "રિઝનિંગ અને તર્ક", 60),
    GUJARATI("Gujarati Language", "ગુજરાતી ભાષા", 15),
    ENGLISH("English Language", "અંગ્રેજી ભાષા", 15),
    GA_CA("General Awareness & CA", "સામાન્ય જ્ઞાન અને વર્તમાન પ્રવાહો", 30)
}

enum class Difficulty {
    EASY, MODERATE, DIFFICULT
}

data class Question(
    val id: Int,
    val subject: Subject,
    val topic: String,
    val subtopic: String,
    val difficulty: Difficulty,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val optionE: String = "પ્રયાસ કરેલ નથી (Not Attempted)",
    val correctOption: String, // "A", "B", "C", "D", "E"
    val explanation: String
)

data class UserAnswer(
    val questionId: Int,
    val selectedOption: String?, // null if not attempted, or "A", "B", "C", "D", "E"
    val isMarkedForReview: Boolean = false,
    val timeSpentSeconds: Long = 0
)

data class SubjectResult(
    val subject: Subject,
    val totalQuestions: Int,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val score: Double,
    val accuracy: Double
)

data class ExamResult(
    val candidateName: String,
    val totalQuestions: Int = 150,
    val totalAttempted: Int,
    val totalCorrect: Int,
    val totalIncorrect: Int,
    val totalUnattempted: Int,
    val grossScore: Double,
    val negativeMarks: Double,
    val netScore: Double,
    val maxMarks: Double = 150.0,
    val accuracy: Double,
    val timeTakenSeconds: Long,
    val subjectBreakdown: List<SubjectResult>
)

enum class ReviewFilter(val label: String) {
    ALL("બધા પ્રશ્નો (All)"),
    CORRECT("સાચા (Correct)"),
    INCORRECT("ખોટા (Incorrect)"),
    UNATTEMPTED("અણઉકેલાયેલ (Skipped)"),
    MARKED_REVIEW("રીવ્યુ માટે ચિહ્નિત (Marked)")
}

enum class MockTestType(
    val id: Int,
    val title: String,
    val shortName: String,
    val subtitle: String,
    val description: String,
    val totalQuestions: Int = 150,
    val durationMinutes: Int = 120,
    val difficultyBadge: String = "Certified CCE"
) {
    MOCK_01(
        id = 1,
        title = "CCE 2026 MOCK TEST - 01",
        shortName = "Mock 01",
        subtitle = "Master Examination Blueprint Standard",
        description = "સંપૂર્ણ 2026 અભ્યાસક્રમ આધારિત સર્ટિફાઇડ પ્રશ્નપત્ર 01",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Master Set"
    ),
    MOCK_02(
        id = 2,
        title = "CCE 2026 MOCK TEST - 02",
        shortName = "Mock 02",
        subtitle = "Analytical & Reasoning Intensive Standard",
        description = "પરીક્ષક સ્તર આધારિત સર્ટિફાઇડ પ્રશ્નપત્ર 02",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Certified Set"
    ),
    MOCK_03(
        id = 3,
        title = "CCE 2026 MOCK TEST - 03",
        shortName = "Mock 03",
        subtitle = "Real Competition Level Examination Standard",
        description = "વાસ્તવિક સ્પર્ધાત્મક સ્તર આધારિત સર્ટિફાઇડ પ્રશ્નપત્ર 03",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Real Competition"
    ),
    MOCK_04(
        id = 4,
        title = "CCE 2026 MOCK TEST - 04",
        shortName = "Mock 04",
        subtitle = "Advanced Competition & Analytical Edge Standard",
        description = "સ્પર્ધાત્મક કઠિનતા આધારિત સર્ટિફાઇડ પ્રશ્નપત્ર 04",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Advanced Edge"
    ),
    MOCK_05(
        id = 5,
        title = "CCE 2026 MOCK TEST - 05",
        shortName = "Mock 05",
        subtitle = "Grand Final Master Simulation Standard",
        description = "સંપૂર્ણ અભ્યાસક્રમ આધારિત ગ્રાન્ડ ફાઈનલ સર્ટિફાઇડ પ્રશ્નપત્ર 05",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Grand Master"
    ),
    MOCK_06(
        id = 6,
        title = "CCE 2026 MOCK TEST - 06",
        shortName = "Mock 06",
        subtitle = "Intensive Analytical & Logic Challenge",
        description = "પરીક્ષા લક્ષી ઊંડાણપૂર્વક વિશ્લેષણ પ્રશ્નપત્ર 06",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Intensive Tier"
    ),
    MOCK_07(
        id = 7,
        title = "CCE 2026 MOCK TEST - 07",
        shortName = "Mock 07",
        subtitle = "Strategic Reasoning & Speed Accuracy Test",
        description = "ઝડપ અને ચોકસાઈ ચકાસણી પ્રશ્નપત્ર 07",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Strategic Edge"
    ),
    MOCK_08(
        id = 8,
        title = "CCE 2026 MOCK TEST - 08",
        shortName = "Mock 08",
        subtitle = "Comprehensive Syllabus Mastery Blueprint",
        description = "સંપૂર્ણ અભ્યાસક્રમ નિપુણતા પ્રશ્નપત્ર 08",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Syllabus Mastery"
    ),
    MOCK_09(
        id = 9,
        title = "CCE 2026 MOCK TEST - 09",
        shortName = "Mock 09",
        subtitle = "Advanced Competitive Qualifier Standard",
        description = "ઉચ્ચ સ્પર્ધાત્મક ક્વોલિફાયર પ્રશ્નપત્ર 09",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Competitive Qualifier"
    ),
    MOCK_10(
        id = 10,
        title = "CCE 2026 MOCK TEST - 10",
        shortName = "Mock 10",
        subtitle = "Ultimate Zenith Championship Standard",
        description = "સર્વોચ્ચ કક્ષાનું અંતિમ ચેમ્પિયનશિપ પ્રશ્નપત્ર 10",
        totalQuestions = 150,
        durationMinutes = 120,
        difficultyBadge = "Zenith Ultimate"
    )
}

