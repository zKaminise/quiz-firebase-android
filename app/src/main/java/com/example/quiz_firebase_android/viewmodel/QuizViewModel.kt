package com.example.quiz_firebase_android.viewmodel

import androidx.lifecycle.ViewModel
import com.example.quiz_firebase_android.model.Quiz
import com.example.quiz_firebase_android.model.Question
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class QuizViewModel : ViewModel() {

    private val database = Firebase.database.reference

    private val _availableQuizzes = MutableStateFlow<List<Quiz>>(emptyList())
    val availableQuizzes: StateFlow<List<Quiz>> = _availableQuizzes.asStateFlow()

    private val _currentQuiz = MutableStateFlow<Quiz?>(null)
    val currentQuiz: StateFlow<Quiz?> = _currentQuiz.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private var startTimeMs: Long = 0L
    private var endTimeMs: Long = 0L


    init {
        fetchQuizzes()
    }


    fun fetchQuizzes() {
        database.child("quizzes").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val quizzes = mutableListOf<Quiz>()
                for (quizSnapshot in snapshot.children) {
                    val quiz = quizSnapshot.getValue(Quiz::class.java)
                    quiz?.let {
                        it.id = quizSnapshot.key
                        quizzes.add(it)
                    }
                }
                _availableQuizzes.value = quizzes
            }

            override fun onCancelled(error: DatabaseError) {
                // TODO: Adicionar tratamento de erro, como exibir uma mensagem na UI.
            }
        })
    }


    fun selectQuiz(quiz: Quiz) {
        _currentQuiz.value = quiz
        resetQuiz()
        startTimeMs = System.currentTimeMillis()     // start aqui
    }


    fun checkAnswer(selectedAnswer: String) {
        val currentQuestion: Question? = _currentQuiz.value?.questions?.getOrNull(_currentQuestionIndex.value)
        if (currentQuestion != null && currentQuestion.correctAnswer == selectedAnswer) {
            _score.value++
        }

        if (currentQuestionIndex.value >= (_currentQuiz.value?.questions?.size ?: 0) - 1) {
            _isQuizFinished.value = true
        }
    }


    fun nextQuestion() {
        _currentQuestionIndex.value++
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _score.value = 0
        _isQuizFinished.value = false
    }

    fun finishQuiz() {
        endTimeMs = System.currentTimeMillis()
    }

    fun durationMs(): Long = (if (endTimeMs == 0L) System.currentTimeMillis() else endTimeMs) - startTimeMs
    fun totalQuestions(): Int = _currentQuiz.value?.questions?.size ?: 0
    fun accuracyPercent(): Int =
        if (totalQuestions() == 0) 0 else ((score.value.toDouble() / totalQuestions()) * 100).toInt()
}
