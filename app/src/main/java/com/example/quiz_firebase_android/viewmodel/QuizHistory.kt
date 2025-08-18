package com.example.quiz_firebase_android.viewmodel

data class QuizHistory(
    val score: Int = 0,          // Pontuação final
    val percentage: Int = 0,     // Percentual de acertos
    val timeTaken: Long = 0L,    // Tempo gasto em segundos
    val date: String = ""        // Data da realização do quiz
)