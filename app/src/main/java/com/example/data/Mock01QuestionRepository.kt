package com.example.data

import com.example.model.Question
import com.example.model.Subject

object Mock01QuestionRepository {

    val allQuestions: List<Question> by lazy {
        val list = ArrayList<Question>(150)
        list.addAll(mathsQuestions)              // Q1 - Q30  (30 Qs)
        list.addAll(reasoningQuestionsPart1)     // Q31 - Q60 (30 Qs)
        list.addAll(reasoningQuestionsPart2)     // Q61 - Q90 (30 Qs)
        list.addAll(languageQuestions)           // Q91 - Q120 (30 Qs: 15 Guj + 15 Eng)
        list.addAll(generalAwarenessQuestions)   // Q121 - Q150 (30 Qs)
        list
    }

    fun getQuestionsBySubject(subject: Subject): List<Question> {
        return allQuestions.filter { it.subject == subject }
    }

    fun getQuestionById(id: Int): Question? {
        return allQuestions.find { it.id == id }
    }
}
