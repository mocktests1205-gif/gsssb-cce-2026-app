package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamResult
import com.example.model.Question
import com.example.model.ReviewFilter
import com.example.model.Subject
import com.example.model.SubjectResult
import com.example.model.UserAnswer
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.Navy100
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDark
import com.example.ui.theme.StatusCorrect
import com.example.ui.theme.StatusCorrectBg
import com.example.ui.theme.StatusIncorrect
import com.example.ui.theme.StatusIncorrectBg
import com.example.ui.theme.StatusReview
import com.example.ui.theme.StatusUnattempted
import com.example.ui.theme.getSubjectBgColor
import com.example.ui.theme.getSubjectColor

@Composable
fun ResultScreen(
    result: ExamResult,
    mockTitle: String = "CCE 2026 MOCK TEST",
    questions: List<Question>,
    userAnswers: Map<Int, UserAnswer>,
    currentFilter: ReviewFilter,
    onFilterChanged: (ReviewFilter) -> Unit,
    onRetakeTest: () -> Unit,
    onExitHome: () -> Unit
) {
    val filteredQuestions = questions.filter { q ->
        val ans = userAnswers[q.id]?.selectedOption
        val isMarked = userAnswers[q.id]?.isMarkedForReview == true
        when (currentFilter) {
            ReviewFilter.ALL -> true
            ReviewFilter.CORRECT -> ans != null && ans != "E" && ans == q.correctOption
            ReviewFilter.INCORRECT -> ans != null && ans != "E" && ans != q.correctOption
            ReviewFilter.UNATTEMPTED -> ans == null || ans == "E"
            ReviewFilter.MARKED_REVIEW -> isMarked
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header Score Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Navy900, PrimaryBlueDark)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Gold500.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = Gold500,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "$mockTitle - પરિણામ પત્રક",
                        color = Gold500,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = result.candidateName,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Score Badge
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Navy800.copy(alpha = 0.9f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "કુલ મેળવેલ ગુણ (Net Score)",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format("%.2f / 150.00", result.netScore),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (result.netScore >= 75) StatusCorrect else Gold500,
                                modifier = Modifier.testTag("net_score_text")
                            )
                            Text(
                                text = "ચોકસાઈ (Accuracy): ${String.format("%.1f", result.accuracy)}%",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Key Metrics Breakdown Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ગુણ વિશ્લેષણ (Score Breakdown)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ScoreMetricBox(
                                label = "સાચા (+1.0)",
                                count = result.totalCorrect,
                                value = "+${String.format("%.2f", result.grossScore)}",
                                color = StatusCorrect
                            )
                            ScoreMetricBox(
                                label = "ખોટા (-0.25)",
                                count = result.totalIncorrect,
                                value = "-${String.format("%.2f", result.negativeMarks)}",
                                color = StatusIncorrect
                            )
                            ScoreMetricBox(
                                label = "છોડેલા (0.0)",
                                count = result.totalUnattempted,
                                value = "0.00",
                                color = StatusUnattempted
                            )
                        }
                    }
                }

                // Subject-wise Performance Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "વિષયવાર ગુણ વિશ્લેષણ (Subject-wise Analysis)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        result.subjectBreakdown.forEach { sub ->
                            SubjectPerformanceItem(sub)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                // Answer Review & Filters Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "પ્રશ્નવાર ઉત્તર અને સચોટ સમજૂતી (Answer Review)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Review Filter Chips Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReviewFilter.values().forEach { filter ->
                                val isSelected = currentFilter == filter
                                val count = when (filter) {
                                    ReviewFilter.ALL -> questions.size
                                    ReviewFilter.CORRECT -> result.totalCorrect
                                    ReviewFilter.INCORRECT -> result.totalIncorrect
                                    ReviewFilter.UNATTEMPTED -> result.totalUnattempted
                                    ReviewFilter.MARKED_REVIEW -> userAnswers.values.count { it.isMarkedForReview }
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onFilterChanged(filter) },
                                    label = { Text("${filter.label} ($count)") },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Question Explanations List
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    filteredQuestions.forEach { question ->
                        val ans = userAnswers[question.id]
                        val userSelected = ans?.selectedOption
                        ReviewQuestionCard(
                            question = question,
                            userSelected = userSelected,
                            isMarked = ans?.isMarkedForReview == true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Final Motivational Quote Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Gold500.copy(alpha = 0.15f)
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Gold500)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Gold600,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "“સતત પરિશ્રમ અને સચોટ માર્ગદર્શન જ સફળતાની ચાવી છે. CCE 2026 માં તમારી સફળતા સુનિશ્ચિત કરો!”",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons (Retake & Home)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onExitHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("exit_home_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("મુખ્ય પૃષ્ઠ (Home)")
                    }

                    Button(
                        onClick = onRetakeTest,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("retake_test_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ફરી ટેસ્ટ આપો (Retake)")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Creator & Contact Attribution Footer
                com.example.ui.components.CreatorAttribution()

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ScoreMetricBox(label: String, count: Int, value: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 11.sp, color = Navy800, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = "$count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = "($value)", fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SubjectPerformanceItem(sub: SubjectResult) {
    val color = getSubjectColor(sub.subject)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Navy100)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${sub.subject.gujaratiName} (${sub.subject.displayName})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Navy900
            )
            Text(
                text = "${String.format("%.2f", sub.score)} / ${sub.totalQuestions}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "સાચા: ${sub.correct} | ખોટા: ${sub.incorrect} | છોડેલા: ${sub.unattempted}",
                fontSize = 11.sp,
                color = Navy700
            )
            Text(
                text = "ચોકસાઈ: ${String.format("%.0f", sub.accuracy)}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Navy800
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        val progress = if (sub.totalQuestions > 0) (sub.score.coerceAtLeast(0.0) / sub.totalQuestions).toFloat() else 0f
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color.White
        )
    }
}

@Composable
private fun ReviewQuestionCard(
    question: Question,
    userSelected: String?,
    isMarked: Boolean
) {
    val isCorrect = userSelected != null && userSelected != "E" && userSelected == question.correctOption
    val isIncorrect = userSelected != null && userSelected != "E" && userSelected != question.correctOption
    val isSkipped = userSelected == null || userSelected == "E"

    val (statusLabel, statusBg, statusColor) = when {
        isCorrect -> Triple("સાચો ઉત્તર (+1.0)", StatusCorrectBg, StatusCorrect)
        isIncorrect -> Triple("ખોટો ઉત્તર (-0.25)", StatusIncorrectBg, StatusIncorrect)
        else -> Triple("પ્રયાસ કરેલ નથી (0.0)", StatusUnattempted.copy(alpha = 0.15f), StatusUnattempted)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Q.${question.id}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(getSubjectBgColor(question.subject))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = question.subject.gujaratiName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = getSubjectColor(question.subject)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Question Stem
            Text(
                text = question.questionText,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Options Review List
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ReviewOptionItem("A", question.optionA, question.correctOption, userSelected)
                ReviewOptionItem("B", question.optionB, question.correctOption, userSelected)
                ReviewOptionItem("C", question.optionC, question.correctOption, userSelected)
                ReviewOptionItem("D", question.optionD, question.correctOption, userSelected)
                if (userSelected == "E") {
                    ReviewOptionItem("E", question.optionE, question.correctOption, userSelected)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Detailed Gujarati Explanation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Gold500.copy(alpha = 0.08f))
                    .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Gold600,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "સચોટ સમજૂતી / રીત (Step-by-Step Explanation):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = question.explanation,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Navy800
                )
            }
        }
    }
}

@Composable
private fun ReviewOptionItem(
    optionKey: String,
    optionText: String,
    correctKey: String,
    userSelectedKey: String?
) {
    val isThisCorrect = optionKey == correctKey
    val isThisSelectedByUser = optionKey == userSelectedKey

    val (bgColor, borderColor, textColor) = when {
        isThisCorrect -> Triple(StatusCorrectBg, StatusCorrect, StatusCorrect)
        isThisSelectedByUser && !isThisCorrect -> Triple(StatusIncorrectBg, StatusIncorrect, StatusIncorrect)
        else -> Triple(Navy100.copy(alpha = 0.4f), Color.Transparent, MaterialTheme.colorScheme.onSurface)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = if (isThisCorrect || isThisSelectedByUser) 1.5.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isThisCorrect -> StatusCorrect
                        isThisSelectedByUser -> StatusIncorrect
                        else -> Navy100
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isThisCorrect) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Correct",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else if (isThisSelectedByUser) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Incorrect",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = optionKey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "($optionKey) $optionText",
            fontSize = 13.sp,
            color = if (isThisCorrect || isThisSelectedByUser) textColor else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isThisCorrect || isThisSelectedByUser) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )

        if (isThisCorrect) {
            Text(
                text = "✓ સાચો ઉત્તર",
                fontSize = 11.sp,
                color = StatusCorrect,
                fontWeight = FontWeight.Bold
            )
        } else if (isThisSelectedByUser) {
            Text(
                text = "✗ તમારો વિકલ્પ",
                fontSize = 11.sp,
                color = StatusIncorrect,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
