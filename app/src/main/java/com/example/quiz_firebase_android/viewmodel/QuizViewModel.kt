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

// Este ViewModel gerencia toda a lógica relacionada aos quizzes.
// Ele é responsável por:
// 1. Carregar a lista de quizzes disponíveis do Realtime Database.
// 2. Gerenciar o estado do quiz que está sendo jogado (pergunta atual, pontuação, etc.).
class QuizViewModel : ViewModel() {

    // Referência ao nó raiz do Realtime Database
    private val database = Firebase.database.reference

    // ============== ESTADOS OBSERVÁVEIS ==============

    // Estado da lista de quizzes disponíveis para jogar.
    // A tela Home vai observar este estado para exibir a lista.
    private val _availableQuizzes = MutableStateFlow<List<Quiz>>(emptyList())
    val availableQuizzes: StateFlow<List<Quiz>> = _availableQuizzes.asStateFlow()

    // O quiz que o usuário selecionou para jogar.
    private val _currentQuiz = MutableStateFlow<Quiz?>(null)
    val currentQuiz: StateFlow<Quiz?> = _currentQuiz.asStateFlow()

    // O índice da pergunta atual do quiz.
    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    // A pontuação atual do usuário no quiz.
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    // Estado que indica se o quiz terminou.
    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private var startTimeMs: Long = 0L
    private var endTimeMs: Long = 0L

    // ============== LÓGICA DE NEGÓCIO ==============

    init {
        // Quando o ViewModel é criado, ele imediatamente busca a lista de quizzes.
        fetchQuizzes()
    }

    /**
     * Busca a lista de quizzes do Firebase Realtime Database.
     * Esta função observa o nó "quizzes" e atualiza a lista de quizzes disponíveis.
     */
    fun fetchQuizzes() {
        // Usa `addListenerForSingleValueEvent` para ler os dados apenas uma vez.
        database.child("quizzes").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val quizzes = mutableListOf<Quiz>()
                // Itera sobre os filhos do nó "quizzes" para obter cada quiz
                for (quizSnapshot in snapshot.children) {
                    // Tenta converter o snapshot para um objeto Quiz
                    val quiz = quizSnapshot.getValue(Quiz::class.java)
                    quiz?.let {
                        // Atribui o ID do quiz (chave do nó)
                        it.id = quizSnapshot.key
                        quizzes.add(it)
                    }
                }
                _availableQuizzes.value = quizzes
            }

            override fun onCancelled(error: DatabaseError) {
                // TODO: Adicionar tratamento de erro, como exibir uma mensagem na UI.
                // Log.e("QuizViewModel", "Failed to read quizzes", error.toException())
            }
        })
    }

    /**
     * Seleciona um quiz para ser jogado e reinicia o estado do quiz.
     * @param quiz O objeto Quiz que foi selecionado.
     */
    fun selectQuiz(quiz: Quiz) {
        _currentQuiz.value = quiz
        resetQuiz()
        startTimeMs = System.currentTimeMillis()     // start aqui
    }

    /**
     * Verifica se a resposta selecionada está correta e atualiza a pontuação.
     * Se todas as perguntas forem respondidas, o quiz é finalizado.
     * @param selectedAnswer A resposta selecionada pelo usuário.
     */
    fun checkAnswer(selectedAnswer: String) {
        val currentQuestion: Question? = _currentQuiz.value?.questions?.getOrNull(_currentQuestionIndex.value)
        if (currentQuestion != null && currentQuestion.correctAnswer == selectedAnswer) {
            _score.value++
        }

        // Verifica se é a última pergunta para finalizar o quiz
        if (currentQuestionIndex.value >= (_currentQuiz.value?.questions?.size ?: 0) - 1) {
            _isQuizFinished.value = true
        }
    }

    /**
     * Avança para a próxima pergunta.
     */
    fun nextQuestion() {
        _currentQuestionIndex.value++
    }

    /**
     * Reinicia o estado do quiz para um novo jogo.
     */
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
