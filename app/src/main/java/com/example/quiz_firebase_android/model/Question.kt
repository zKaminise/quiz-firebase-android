package com.example.quiz_firebase_android.model

data class Question (
    val questionText: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String? = null
)
