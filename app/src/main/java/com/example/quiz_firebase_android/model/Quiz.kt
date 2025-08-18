package com.example.quiz_firebase_android.model

class Quiz (
    // Um ID único para cada quiz. O Firebase irá gerá-lo.
    var id: String? = null,
    // O título do quiz, por exemplo: "Quiz de História Geral"
    val title: String? = null,
    // A lista de perguntas que compõem o quiz.
    val questions: List<Question> = emptyList()
)