package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.model.Subject

// Primary Palette - Deep Royal Navy & Gold
val Navy900 = Color(0xFF0F172A)
val Navy800 = Color(0xFF1E293B)
val Navy700 = Color(0xFF334155)
val Navy600 = Color(0xFF475569)
val Navy100 = Color(0xFFF1F5F9)
val Navy50 = Color(0xFFF8FAFC)

val Gold500 = Color(0xFFF59E0B)
val Gold600 = Color(0xFFD97706)
val Gold700 = Color(0xFFB45309)
val Gold100 = Color(0xFFFEF3C7)

val PrimaryBlue = Color(0xFF1D4ED8)
val PrimaryBlueLight = Color(0xFF3B82F6)
val PrimaryBlueDark = Color(0xFF1E3A8A)

// Status Colors
val StatusCorrect = Color(0xFF16A34A)
val StatusCorrectBg = Color(0xFFDCFCE7)
val StatusIncorrect = Color(0xFFDC2626)
val StatusIncorrectBg = Color(0xFFFEE2E2)
val StatusReview = Color(0xFF9333EA)
val StatusReviewBg = Color(0xFFF3E8FF)
val StatusUnattempted = Color(0xFF64748B)
val StatusUnattemptedBg = Color(0xFFF1F5F9)

// Subject Badge Colors
val SubjectMaths = Color(0xFF2563EB)
val SubjectMathsBg = Color(0xFFEFF6FF)

val SubjectReasoning = Color(0xFF0D9488)
val SubjectReasoningBg = Color(0xFFF0FDFA)

val SubjectGujarati = Color(0xFFD97706)
val SubjectGujaratiBg = Color(0xFFFFFBEB)

val SubjectEnglish = Color(0xFFE11D48)
val SubjectEnglishBg = Color(0xFFFFF1F2)

val SubjectGACA = Color(0xFF059669)
val SubjectGACABg = Color(0xFFECFDF5)

fun getSubjectColor(subject: Subject): Color = when (subject) {
    Subject.MATHS -> SubjectMaths
    Subject.REASONING -> SubjectReasoning
    Subject.GUJARATI -> SubjectGujarati
    Subject.ENGLISH -> SubjectEnglish
    Subject.GA_CA -> SubjectGACA
}

fun getSubjectBgColor(subject: Subject): Color = when (subject) {
    Subject.MATHS -> SubjectMathsBg
    Subject.REASONING -> SubjectReasoningBg
    Subject.GUJARATI -> SubjectGujaratiBg
    Subject.ENGLISH -> SubjectEnglishBg
    Subject.GA_CA -> SubjectGACABg
}
