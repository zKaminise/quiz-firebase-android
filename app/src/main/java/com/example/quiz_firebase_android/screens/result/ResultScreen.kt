package com.example.quiz_firebase_android.screens.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.QuizViewModel

@Composable
fun ResultScreen(
    quizViewModel: com.example.quiz_firebase_android.viewmodel.QuizViewModel,
    onNavigateToHome: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val score by quizViewModel.score.collectAsState()
    val total = quizViewModel.totalQuestions()
    val percent = quizViewModel.accuracyPercent()
    val durationMs = quizViewModel.durationMs()

    val (title, bgColor) = when {
        score >= 8 -> "Excelente!" to Color(0xFFDFF5E1)   // verde claro
        score >= 5 -> "Bom trabalho!" to Color(0xFFFFF4CC) // amarelo claro
        else       -> "Continue praticando!" to Color(0xFFFFE1E1) // vermelho claro
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Pontuação: $score de $total", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Aproveitamento: $percent%", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Tempo: ${formatDuration(durationMs)}", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onOpenRanking,
                    modifier = Modifier.weight(1f)
                ) { Text("Ver Ranking") }
                Button(
                    onClick = onOpenHistory,
                    modifier = Modifier.weight(1f)
                ) { Text("Meu Histórico") }
            }
        }

        Button(
            onClick = onNavigateToHome,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Voltar ao Início") }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return if (m > 0) "%dmin %02ds".format(m, s) else "%ds".format(s)
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    // Prévia estática apenas para ver o layout (sem VM real)
    QuizfirebaseandroidTheme {
        // Mock rápido: crie uma VM fake se quiser, mas aqui mostramos apenas estrutura.
        Column(Modifier.padding(16.dp)) {
            Text("Prévia do ResultScreen (forneça QuizViewModel real na navegação).")
        }
    }
}
