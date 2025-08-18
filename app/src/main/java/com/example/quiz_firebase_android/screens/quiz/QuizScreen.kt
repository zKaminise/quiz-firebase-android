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
fun QuizScreen(onQuizFinished: (Int) -> Unit, quizViewModel: QuizViewModel = viewModel()) {
    // Coleta os estados do ViewModel.
    val currentQuiz by quizViewModel.currentQuiz.collectAsState()
    val currentQuestionIndex by quizViewModel.currentQuestionIndex.collectAsState()
    val score by quizViewModel.score.collectAsState()

    val quizFinished = currentQuiz != null && currentQuestionIndex >= currentQuiz!!.questions.size

    if (currentQuiz == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (quizFinished) {
        LaunchedEffect(Unit) {
            onQuizFinished(score)
        }
    } else {
        val currentQuestion = currentQuiz!!.questions[currentQuestionIndex]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Pontuação: $score", fontSize = 18.sp, modifier = Modifier.padding(bottom = 16.dp))

            // Aqui está a linha corrigida
            Text(currentQuestion.questionText ?: "", fontSize = 24.sp)

            Spacer(modifier = Modifier.height(32.dp))

            currentQuestion.options.forEach { option ->
                Button(
                    onClick = {
                        quizViewModel.checkAnswer(option)
                        quizViewModel.nextQuestion()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(option)
                }
                Spacer(modifier = Modifier.height(8.dp))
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
