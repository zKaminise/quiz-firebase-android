package com.example.quiz_firebase_android.viewmodel

import androidx.lifecycle.ViewModel
import com.example.quiz_firebase_android.model.HistoryStats
import com.example.quiz_firebase_android.model.QuizAttempt
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class HistoryViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = Firebase.database.reference

    private val _attempts = MutableStateFlow<List<QuizAttempt>>(emptyList())
    val attempts: StateFlow<List<QuizAttempt>> = _attempts.asStateFlow()

    private val _stats = MutableStateFlow(HistoryStats())
    val stats: StateFlow<HistoryStats> = _stats.asStateFlow()

    /** Registra uma tentativa no caminho /history/{uid}/{attemptId} */
    fun logAttempt(
        quizId: String?,
        quizTitle: String?,
        score: Int,
        total: Int,
        percent: Int,
        durationMs: Long
    ) {
        val user = auth.currentUser ?: return
        val uid = user.uid
        val attemptId = db.child("history").child(uid).push().key ?: UUID.randomUUID().toString()

        val attempt = QuizAttempt(
            attemptId = attemptId,
            quizId = quizId,
            quizTitle = quizTitle,
            score = score,
            total = total,
            percent = percent,
            durationMs = durationMs,
            finishedAt = System.currentTimeMillis()
        )

        db.child("history").child(uid).child(attemptId).setValue(attempt)
    }

    /** Começa a escutar o histórico do usuário atual em tempo real */
    fun listenMyHistory() {
        val user = auth.currentUser ?: return
        val uid = user.uid

        db.child("history").child(uid)
            .orderByChild("finishedAt")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull { it.getValue(QuizAttempt::class.java) }
                        .sortedByDescending { it.finishedAt }

                    _attempts.value = list
                    _stats.value = computeStats(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    // TODO: log/tratar erro se quiser
                }
            })
    }

    private fun computeStats(list: List<QuizAttempt>): HistoryStats {
        if (list.isEmpty()) return HistoryStats()
        val totalQuizzes = list.size
        val totalCorrect = list.sumOf { it.score }
        val averagePercent = (list.sumOf { it.percent } / totalQuizzes.toDouble()).toInt()
        val bestScore = list.maxOf { it.score }
        val totalTimeMs = list.sumOf { it.durationMs }
        return HistoryStats(
            totalQuizzes = totalQuizzes,
            totalCorrect = totalCorrect,
            averagePercent = averagePercent,
            bestScore = bestScore,
            totalTimeMs = totalTimeMs
        )
    }
}
