package com.example.quiz_firebase_android.model

data class HistoryStats(
    val totalQuizzes: Int = 0,
    val totalCorrect: Int = 0,
    val averagePercent: Int = 0,
    val bestScore: Int = 0,
    val totalTimeMs: Long = 0L
)