package com.example.quiz_firebase_android.viewmodel

data class QuizHistory(
    val score: Int = 0,
    val percentage: Int = 0,
    val timeTaken: Long = 0L,
    val date: String = ""
)