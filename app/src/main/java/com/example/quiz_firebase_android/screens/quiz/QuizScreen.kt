package com.example.quiz_firebase_android.screens.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    onQuizFinished: (Int) -> Unit,
    quizViewModel: QuizViewModel = viewModel() // na navegação real, passe a MESMA instância via parâmetro
) {
    val currentQuiz by quizViewModel.currentQuiz.collectAsState()
    val currentQuestionIndex by quizViewModel.currentQuestionIndex.collectAsState()
    val score by quizViewModel.score.collectAsState()

    // terminou quando já passou da última pergunta
    val totalQuestions = currentQuiz?.questions?.size ?: 0
    val quizFinished = currentQuiz != null && currentQuestionIndex >= totalQuestions

    // Quando terminar, finalize tempo e navegue (executa uma única vez na transição para true)
    LaunchedEffect(quizFinished) {
        if (quizFinished) {
            quizViewModel.finishQuiz()
            onQuizFinished(score)
        }
    }

    when {
        currentQuiz == null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        quizFinished -> {
            // Enquanto a navegação não ocorre, pode mostrar um pequeno estado
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        else -> {
            val question = currentQuiz!!.questions[currentQuestionIndex]
            val options = question.options // já é List<String>

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Cabeçalho do progresso e pontuação
                Text(
                    text = "Pergunta ${currentQuestionIndex + 1} de $totalQuestions",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Pontuação: $score",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Enunciado
                Text(
                    text = question.questionText ?: "",
                    fontSize = 22.sp
                )

                Spacer(Modifier.height(24.dp))

                // Opções
                options.forEach { option ->
                    Button(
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

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizfirebaseandroidTheme {
        QuizScreen(onQuizFinished = {})
    }
}
