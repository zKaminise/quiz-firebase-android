package com.example.quiz_firebase_android.model

// Incluímos também o campo "text" para compatibilidade com dados antigos.
// Se vier "questionText" usamos ele; senão, caímos no "text".
data class Question(
    val questionText: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String? = null,

    // compatibilidade com JSON antigo
    val text: String? = null
) {
    val displayText: String
        get() = questionText ?: text ?: ""
}
