package com.example.quiz_firebase_android.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz_firebase_android.model.Question
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    onQuizFinished: (Int) -> Unit,
    quizViewModel: QuizViewModel = viewModel()
) {
    val currentQuiz by quizViewModel.currentQuiz.collectAsState()
    val currentQuestionIndex by quizViewModel.currentQuestionIndex.collectAsState()
    val score by quizViewModel.score.collectAsState()

    val total = currentQuiz?.questions?.size ?: 0
    val finished = currentQuiz != null && currentQuestionIndex >= total

    LaunchedEffect(finished) {
        if (finished) {
            quizViewModel.finishQuiz()
            onQuizFinished(score)
        }
    }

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
            .padding(18.dp)
    ) {
        when {
            currentQuiz == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            finished -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                val q: Question = currentQuiz!!.questions[currentQuestionIndex]

                // progresso: (índice atual + 1) / total
                val progress: Float = if (total > 0) (currentQuestionIndex + 1f) / total else 0f

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Título / cabeçalho
                    Text(
                        text = currentQuiz?.title ?: "Quiz",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))

                    // Linha com “Pergunta X de N” e Pontuação
                    Text(
                        text = "Pergunta ${currentQuestionIndex + 1} de $total  •  Pontuação: $score",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))

                    // Barra de progresso determinate (0f..1f)
                    LinearProgressIndicator(
                        progress = progress,         // <<-- passa o Float diretamente
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // Card do enunciado + opções
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // ENUNCIADO (se você usa Question com displayText, pode trocar para q.displayText)
                            Text(
                                text = q.questionText ?: "",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(18.dp))

                            q.options.forEach { option ->
                                ElevatedButton(
                                    onClick = {
                                        quizViewModel.checkAnswer(option)
                                        quizViewModel.nextQuestion()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(option)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizfirebaseandroidTheme {
        QuizScreen(onQuizFinished = {})
    }
}
