// viewmodel/AuthViewModel.kt
package com.example.quiz_firebase_android.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // StateFlow para o usuário. Pode ser nulo se o usuário não estiver logado.
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user

    // Inicialização do ViewModel para checar se já há um usuário logado
    init {
        auth.addAuthStateListener { firebaseAuth ->
            _user.value = firebaseAuth.currentUser
        }
    }

    // Função de registro (já feita)
    fun registerWithEmailAndPassword(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // O `addAuthStateListener` vai pegar a mudança aqui
                } else {
                    // TODO: Lidar com o erro de registro
                }
            }
    }

    // Função de login (você precisa implementar)
    fun signInWithEmailAndPassword(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // O `addAuthStateListener` vai pegar a mudança aqui
                } else {
                    // TODO: Lidar com o erro de login
                }
            }
    }

    // Função de logout (você precisa implementar)
    fun signOut() {
        auth.signOut()
    }
}