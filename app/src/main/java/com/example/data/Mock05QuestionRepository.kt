package com.example.data

import com.example.model.Question

object Mock05QuestionRepository {
    val allQuestions: List<Question> by lazy {
        val list = mutableListOf<Question>()
        list.addAll(Mock05MathsQuestions.questions)               // Q1 - Q30
        list.addAll(Mock05ReasoningQuestionsPart1.questions)      // Q31 - Q60
        list.addAll(Mock05ReasoningQuestionsPart2.questions)      // Q61 - Q90
        list.addAll(Mock05LanguageQuestions.questions)            // Q91 - Q120
        list.addAll(Mock05GeneralAwarenessQuestions.questions)    // Q121 - Q150
        list
    }
}
