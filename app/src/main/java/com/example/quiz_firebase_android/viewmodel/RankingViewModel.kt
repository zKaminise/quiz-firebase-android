package com.example.quiz_firebase_android.viewmodel

import androidx.lifecycle.ViewModel
import com.example.quiz_firebase_android.model.RankingEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RankingViewModel : ViewModel() {
    private val db = Firebase.database.reference
    private val auth = FirebaseAuth.getInstance()

    private val _top10 = MutableStateFlow<List<RankingEntry>>(emptyList())
    val top10: StateFlow<List<RankingEntry>> = _top10.asStateFlow()

    /** Chame isso na tela de Ranking (onStart) para ficar “ao vivo”. */
    fun listenTop10Global() {
        // Pega os 10 MAIORES: orderByChild("score") + limitToLast(10) e depois inverte (vem crescente)
        db.child("rankings")
            .orderByChild("score")
            .limitToLast(10)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val entries = mutableListOf<RankingEntry>()
                    for (child in snapshot.children) {
                        child.getValue(RankingEntry::class.java)?.let { entries.add(it) }
                    }
                    // O Firebase retorna crescente; precisamos decrescer
                    _top10.value = entries.sortedByDescending { it.score }
                }
                override fun onCancelled(error: DatabaseError) {
                    // TODO: tratar erro se quiser (log/snackbar)
                }
            })
    }

    /** Salva/atualiza o score do usuário logado. */
    fun submitScoreGlobal(score: Int) {
        val user = auth.currentUser ?: return
        val name = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Usuário"
        val entry = RankingEntry(
            uid = user.uid,
            name = name,
            email = user.email,
            score = score,
            updatedAt = System.currentTimeMillis()
        )
        db.child("rankings").child(user.uid).setValue(entry)
    }
}
