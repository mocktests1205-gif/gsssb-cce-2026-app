package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.Subject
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
import com.example.ui.theme.StatusIncorrect
import com.example.ui.theme.StatusReview
import com.example.ui.theme.StatusUnattempted
import com.example.ui.theme.getSubjectBgColor
import com.example.ui.theme.getSubjectColor
import com.example.viewmodel.ExamUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen(
    state: ExamUiState,
    onSelectOption: (Int, String) -> Unit,
    onClearResponse: (Int) -> Unit,
    onToggleMarkReview: (Int) -> Unit,
    onNavigateToQuestion: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPrevQuestion: () -> Unit,
    onFilterSubject: (Subject?) -> Unit,
    onOpenPaletteSheet: (Boolean) -> Unit,
    onOpenSubmitDialog: (Boolean) -> Unit,
    onSubmitExam: () -> Unit
) {
    val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex) ?: return
    val currentAnswer = state.userAnswers[currentQuestion.id]
    val selectedOption = currentAnswer?.selectedOption
    val isMarked = currentAnswer?.isMarkedForReview == true

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.selectedMock.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = state.candidateName,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    // Timer display
                    val minutes = state.timeRemainingSeconds / 60
                    val seconds = state.timeRemainingSeconds % 60
                    val isUrgent = state.timeRemainingSeconds < 600 // under 10 mins

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isUrgent) StatusIncorrect.copy(alpha = 0.2f) else Navy800)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = if (isUrgent) StatusIncorrect else Gold500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            color = if (isUrgent) Color.Red else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Question Palette Toggle Button
                    IconButton(
                        onClick = { onOpenPaletteSheet(true) },
                        modifier = Modifier.testTag("palette_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "Questions Grid",
                            tint = Color.White
                        )
                    }

                    // Submit Test Button
                    Button(
                        onClick = { onOpenSubmitDialog(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold500),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("submit_test_button")
                    ) {
                        Text(
                            text = "Submit",
                            color = Navy900,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlueDark)
            )
        },
        bottomBar = {
            // Navigation & Action Controls Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mark for review toggle
                        OutlinedButton(
                            onClick = { onToggleMarkReview(currentQuestion.id) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isMarked) StatusReview else Navy700
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    if (isMarked) StatusReview else Navy100
                                )
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("mark_review_button")
                        ) {
                            Icon(
                                imageVector = if (isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isMarked) StatusReview else Navy700
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isMarked) "Marked" else "Review",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Clear response button
                        TextButton(
                            onClick = { onClearResponse(currentQuestion.id) },
                            enabled = selectedOption != null,
                            modifier = Modifier.testTag("clear_response_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", fontSize = 12.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Previous button
                            Button(
                                onClick = onPrevQuestion,
                                enabled = state.currentQuestionIndex > 0,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Navy800
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("prev_question_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Previous",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Prev", fontSize = 13.sp)
                            }

                            // Next button
                            Button(
                                onClick = {
                                    if (state.currentQuestionIndex < state.questions.size - 1) {
                                        onNextQuestion()
                                    } else {
                                        onOpenSubmitDialog(true)
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryBlue
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("next_question_button")
                            ) {
                                Text(
                                    text = if (state.currentQuestionIndex == state.questions.size - 1) "Review & Submit" else "Next",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Next",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Subject Tabs Bar
            SubjectTabsRow(
                selectedSubject = state.selectedSubjectTab,
                onSelectSubject = onFilterSubject
            )

            // Main Question Body
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                QuestionCard(
                    question = currentQuestion,
                    questionIndex = state.currentQuestionIndex,
                    totalQuestions = state.questions.size,
                    selectedOption = selectedOption,
                    isMarked = isMarked,
                    onSelectOption = { opt -> onSelectOption(currentQuestion.id, opt) }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Numbered Question Palette Bottom Sheet
    if (state.showPaletteSheet) {
        ModalBottomSheet(
            onDismissRequest = { onOpenPaletteSheet(false) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            QuestionPaletteContent(
                questions = state.questions,
                userAnswers = state.userAnswers,
                currentIndex = state.currentQuestionIndex,
                onSelectQuestion = { idx ->
                    onNavigateToQuestion(idx)
                    onOpenPaletteSheet(false)
                },
                onClose = { onOpenPaletteSheet(false) }
            )
        }
    }

    // Submit Confirmation Dialog
    if (state.showSubmitDialog) {
        SubmitConfirmationDialog(
            state = state,
            onDismiss = { onOpenSubmitDialog(false) },
            onConfirmSubmit = onSubmitExam
        )
    }
}

@Composable
private fun SubjectTabsRow(
    selectedSubject: Subject?,
    onSelectSubject: (Subject?) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .horizontalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedSubject == null,
            onClick = { onSelectSubject(null) },
            label = { Text("બધા (All 150)") },
            shape = RoundedCornerShape(20.dp),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = PrimaryBlue,
                selectedLabelColor = Color.White
            )
        )

        Subject.values().forEach { subject ->
            val isSelected = selectedSubject == subject
            val subjectColor = getSubjectColor(subject)
            FilterChip(
                selected = isSelected,
                onClick = { onSelectSubject(subject) },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(subjectColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${subject.gujaratiName} (${subject.totalQuestions})")
                    }
                },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = subjectColor,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun QuestionCard(
    question: Question,
    questionIndex: Int,
    totalQuestions: Int,
    selectedOption: String?,
    isMarked: Boolean,
    onSelectOption: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Q.${questionIndex + 1}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = " / $totalQuestions",
                        fontSize = 14.sp,
                        color = Navy700
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Subject tag
                    val subjectColor = getSubjectColor(question.subject)
                    val subjectBg = getSubjectBgColor(question.subject)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(subjectBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = question.subject.gujaratiName,
                            color = subjectColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Difficulty tag
                    val diffColor = when (question.difficulty) {
                        Difficulty.EASY -> StatusCorrect
                        Difficulty.MODERATE -> Gold600
                        Difficulty.DIFFICULT -> StatusIncorrect
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(diffColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = question.difficulty.name,
                            color = diffColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtopic label
            Text(
                text = "${question.topic} • ${question.subtopic}",
                fontSize = 12.sp,
                color = Navy700.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Question Stem
            Text(
                text = question.questionText,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("question_text")
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OptionChoiceRow(
                    optionKey = "A",
                    optionText = question.optionA,
                    isSelected = selectedOption == "A",
                    onSelect = { onSelectOption("A") }
                )
                OptionChoiceRow(
                    optionKey = "B",
                    optionText = question.optionB,
                    isSelected = selectedOption == "B",
                    onSelect = { onSelectOption("B") }
                )
                OptionChoiceRow(
                    optionKey = "C",
                    optionText = question.optionC,
                    isSelected = selectedOption == "C",
                    onSelect = { onSelectOption("C") }
                )
                OptionChoiceRow(
                    optionKey = "D",
                    optionText = question.optionD,
                    isSelected = selectedOption == "D",
                    onSelect = { onSelectOption("D") }
                )
                OptionChoiceRow(
                    optionKey = "E",
                    optionText = question.optionE,
                    isSelected = selectedOption == "E",
                    onSelect = { onSelectOption("E") },
                    isOptionE = true
                )
            }
        }
    }
}

@Composable
private fun OptionChoiceRow(
    optionKey: String,
    optionText: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    isOptionE: Boolean = false
) {
    val borderColor = when {
        isSelected -> PrimaryBlue
        isOptionE -> Navy100
        else -> Navy100
    }

    val bgColor = when {
        isSelected -> PrimaryBlue.copy(alpha = 0.08f)
        isOptionE -> Navy100.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .background(bgColor)
            .clickable { onSelect() }
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag("option_${optionKey}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryBlue,
                unselectedColor = Navy700
            )
        )

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isSelected) PrimaryBlue else Navy100),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "($optionKey)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isSelected) Color.White else Navy900
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = optionText,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = if (isOptionE) Navy700 else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuestionPaletteContent(
    questions: List<Question>,
    userAnswers: Map<Int, UserAnswer>,
    currentIndex: Int,
    onSelectQuestion: (Int) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "પ્રશ્ન પેલેટ (Question Palette - 150)",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Navy900
            )
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
            }
        }

        // Legend Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendBadge(color = PrimaryBlue, label = "Attempted")
            LegendBadge(color = StatusReview, label = "Review")
            LegendBadge(color = StatusUnattempted, label = "Skipped")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Grid of 150 Questions
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            itemsIndexed(questions) { index, question ->
                val answer = userAnswers[question.id]
                val isSelected = index == currentIndex
                val isAnswered = answer?.selectedOption != null && answer.selectedOption != "E"
                val isMarked = answer?.isMarkedForReview == true

                val (badgeColor, textColor) = when {
                    isMarked -> StatusReview to Color.White
                    isAnswered -> PrimaryBlue to Color.White
                    else -> Navy100 to Navy900
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor)
                        .border(
                            width = if (isSelected) 2.5.dp else 0.dp,
                            color = if (isSelected) Gold500 else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectQuestion(index) }
                        .testTag("palette_item_${index + 1}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendBadge(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = Navy800)
    }
}

@Composable
private fun SubmitConfirmationDialog(
    state: ExamUiState,
    onDismiss: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    val total = state.questions.size
    val answered = state.userAnswers.values.count { it.selectedOption != null && it.selectedOption != "E" }
    val marked = state.userAnswers.values.count { it.isMarkedForReview }
    val unattempted = total - answered

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    tint = PrimaryBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ટેસ્ટ સબમિટ કરવો છે?", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "શું તમે ખરેખર મોક ટેસ્ટ પૂર્ણ કરીને સબમિટ કરવા માંગો છો?",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Navy100)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ઉત્તર આપેલ પ્રશ્નો (Attempted):", fontSize = 13.sp)
                        Text("$answered", fontWeight = FontWeight.Bold, color = StatusCorrect)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("રીવ્યુ માટે ચિહ્નિત (Marked):", fontSize = 13.sp)
                        Text("$marked", fontWeight = FontWeight.Bold, color = StatusReview)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("અણઉકેલાયેલ પ્રશ્નો (Skipped):", fontSize = 13.sp)
                        Text("$unattempted", fontWeight = FontWeight.Bold, color = StatusUnattempted)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.testTag("confirm_submit_button")
            ) {
                Text("હા, સબમિટ કરો (Submit)")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("પાછા ફરો (Resume)")
            }
        }
    )
}
