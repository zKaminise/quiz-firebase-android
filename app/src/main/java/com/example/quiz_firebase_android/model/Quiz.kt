package com.example.quiz_firebase_android.model

data class Quiz(
    var id: String? = null,
    val title: String? = null,
    val questions: List<Question> = emptyList()
)
