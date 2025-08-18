@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.quiz_firebase_android.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quiz_firebase_android.model.Quiz
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.QuizViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    onSignOutClick: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenHistory: () -> Unit,
    onStartQuizClick: (Quiz) -> Unit,              // <<< agora recebe o Quiz escolhido
    quizViewModel: QuizViewModel = viewModel()     // coleta a lista do VM
) {
    val quizzes by quizViewModel.availableQuizzes.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFFFBF8FF),
                    0.6f to Color(0xFFF0ECFF),
                    1f to Color(0xFFE7E2FF)
                )
            )
            .padding(16.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            // Cabeçalho
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Quiz Firebase", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Escolha um quiz para começar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(16.dp))

            // Lista de quizzes
            if (quizzes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Carregando quizzes…")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(quizzes) { quiz ->
                        QuizCard(quiz = quiz, onStart = { onStartQuizClick(quiz) })
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Ações
            OutlinedButton(onClick = onOpenRanking, modifier = Modifier.fillMaxWidth()) {
                Text("Ver Ranking (Top 10)")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Meu Histórico")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onSignOutClick, modifier = Modifier.fillMaxWidth()) {
                Text("Sair")
            }
        }
    }
}

@Composable
private fun QuizCard(quiz: Quiz, onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(quiz.title ?: "Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            val count = quiz.questions.size
            Text("$count perguntas", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            ElevatedButton(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                Text("Começar")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    QuizfirebaseandroidTheme {
        HomeScreen(
            onSignOutClick = {},
            onOpenRanking = {},
            onOpenHistory = {},
            onStartQuizClick = {}
        )
    }
}
