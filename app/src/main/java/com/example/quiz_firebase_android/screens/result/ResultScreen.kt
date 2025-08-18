package com.example.quiz_firebase_android.screens.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.QuizViewModel
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    quizViewModel: QuizViewModel = viewModel(),
    onNavigateToHome: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenHistory: () -> Unit,
    onRestartQuiz: () -> Unit
) {
    val score by quizViewModel.score.collectAsState()
    val currentQuiz by quizViewModel.currentQuiz.collectAsState()
    val total = quizViewModel.totalQuestions()
    val percent = quizViewModel.accuracyPercent()
    val seconds = (quizViewModel.durationMs() / 1000.0).roundToInt()

    val (bg, headline, emoji) = when {
        percent >= 80 -> Triple(Color(0xFFE3F7E8), "Excelente!", "🏆")
        percent >= 50 -> Triple(Color(0xFFFFF6D8), "Bom trabalho!", "💪")
        else -> Triple(Color(0xFFFFE6E6), "Continue praticando!", "📚")
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
                    )
                )
            )
            .padding(16.dp),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Card(
                    colors = CardDefaults.cardColors(containerColor = bg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("$emoji  $headline",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(8.dp))
                        Text("Quiz: ${currentQuiz?.title ?: "—"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(Modifier.height(10.dp))
                        val progress = if (total > 0) score.toFloat() / total else 0f
                        LinearProgressIndicator(
                            progress = progress,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatChip("Pontuação", "$score de $total")
                            StatChip("Aproveitamento", "${percent}%")
                            StatChip("Tempo", "${seconds}s")
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalButton(onClick = onOpenRanking, modifier = Modifier.weight(1f)) { Text("Ver Ranking") }
                    FilledTonalButton(onClick = onOpenHistory, modifier = Modifier.weight(1f)) { Text("Meu Histórico") }
                }
            }

            Column {
                ElevatedButton(
                    onClick = onNavigateToHome,
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) { Text("Voltar ao Início") }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        quizViewModel.resetQuiz()
                        onRestartQuiz()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Refazer este Quiz") }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    QuizfirebaseandroidTheme {
        ResultScreen(
            quizViewModel = viewModel(),
            onNavigateToHome = {},
            onOpenRanking = {},
            onOpenHistory = {},
            onRestartQuiz = {}
        )
    }
}
