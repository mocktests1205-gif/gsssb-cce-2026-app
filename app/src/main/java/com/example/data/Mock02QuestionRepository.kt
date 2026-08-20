package com.example.data

import com.example.model.Question
import com.example.model.Subject

object Mock02QuestionRepository {

    val allQuestions: List<Question> by lazy {
        val list = ArrayList<Question>(150)
        list.addAll(mock02MathsQuestions)              // Q1 - Q30  (30 Qs)
        list.addAll(mock02ReasoningQuestionsPart1)     // Q31 - Q60 (30 Qs)
        list.addAll(mock02ReasoningQuestionsPart2)     // Q61 - Q90 (30 Qs)
        list.addAll(mock02LanguageQuestions)           // Q91 - Q120 (30 Qs: 15 Guj + 15 Eng)
        list.addAll(mock02GeneralAwarenessQuestions)   // Q121 - Q150 (30 Qs)
        list
    }

    fun getQuestionsBySubject(subject: Subject): List<Question> {
        return allQuestions.filter { it.subject == subject }
    }

    fun getQuestionById(id: Int): Question? {
        return allQuestions.find { it.id == id }
    }
}
