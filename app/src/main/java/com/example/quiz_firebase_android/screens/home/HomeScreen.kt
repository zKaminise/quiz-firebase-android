package com.example.quiz_firebase_android.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme

@Composable
fun HomeScreen(
    onSignOutClick: () -> Unit,
    onStartQuizClick: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bem-vindo! Você está logado.")
        Spacer(Modifier.height(24.dp))
        Button(onClick = onStartQuizClick) { Text("Iniciar Quiz") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpenRanking) { Text("Ver Ranking (Top 10)") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpenHistory) { Text("Meu Histórico") }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onSignOutClick) { Text("Sair") }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    QuizfirebaseandroidTheme {
        HomeScreen(
            onStartQuizClick = {},
            onSignOutClick = {},
            onOpenRanking = {},
            onOpenHistory = {}
        )
    }
}
