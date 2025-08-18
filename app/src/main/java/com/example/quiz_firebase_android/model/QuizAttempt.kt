package com.example.quiz_firebase_android.model

data class QuizAttempt(
    val attemptId: String? = null,
    val quizId: String? = null,
    val quizTitle: String? = null,
    val score: Int = 0,
    val total: Int = 0,
    val percent: Int = 0,
    val durationMs: Long = 0L,
    val finishedAt: Long = 0L
)