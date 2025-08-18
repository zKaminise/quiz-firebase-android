package com.example.quiz_firebase_android.model

data class RankingEntry(
    val uid: String? = null,
    val name: String? = null,
    val email: String? = null,
    val score: Int = 0,
    val updatedAt: Long = 0L
)