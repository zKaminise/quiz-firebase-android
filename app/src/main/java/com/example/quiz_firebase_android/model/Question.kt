package com.example.quiz_firebase_android.model

import com.google.firebase.database.PropertyName

data class Question(
    @get:PropertyName("text") @set:PropertyName("text")
    var questionText: String? = null,

    var options: List<String> = emptyList(),

    @get:PropertyName("correctAnswer") @set:PropertyName("correctAnswer")
    var correctAnswer: String? = null
)
