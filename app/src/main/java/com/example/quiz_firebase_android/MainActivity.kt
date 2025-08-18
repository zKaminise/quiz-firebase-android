package com.example.quiz_firebase_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quiz_firebase_android.screens.history.HistoryScreen
import com.example.quiz_firebase_android.screens.ranking.RankingScreen
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.AuthViewModel
import com.example.quiz_firebase_android.viewmodel.QuizViewModel
import com.example.quiz_firebase_android.viewmodel.RankingViewModel
import com.example.quiz_firebase_android.screens.home.HomeScreen
import com.example.quiz_firebase_android.viewmodel.HistoryViewModel
import com.example.quiz_firebase_android.screens.result.ResultScreen



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginClick: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Fazer Login", fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Senha") })
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onLoginClick(email, password) }) { Text("Entrar") }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onNavigateToRegister) { Text("Não tem uma conta? Cadastre-se") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterClick: (String, String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Criar uma Nova Conta", fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Senha") })
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onRegisterClick(email, password) }) { Text("Registrar") }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onNavigateToLogin) { Text("Já tem uma conta? Faça login") }
    }
}

// Telas do Aplicativo

//@Composable
//fun HomeScreen(onSignOutClick: () -> Unit, onStartQuizClick: () -> Unit) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text("Bem-vindo! Você está logado.", fontSize = 18.sp)
//        Spacer(Modifier.height(24.dp))
//        Button(onClick = onStartQuizClick) { Text("Iniciar Quiz") }
//        Spacer(Modifier.height(16.dp))
//        Button(onClick = onSignOutClick) { Text("Sair") }
//    }
//}

@Composable
fun QuizScreen(onQuizFinished: (Int) -> Unit, quizViewModel: QuizViewModel = viewModel()) {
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

@Composable
fun ResultScreen(score: Int, onNavigateToHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz finalizado! Sua pontuação: $score", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onNavigateToHome) { Text("Voltar para o Início") }
    }
}



// =================== ORQUESTRADOR PRINCIPAL ===================

// Definimos as rotas do nosso app.
sealed class Routes(val route: String) {
    object Login : Routes("login")
    object Register : Routes("register")
    object Home : Routes("home")
    object Quiz : Routes("quiz")
    object Results : Routes("results")

    object Ranking : Routes("ranking")

    object History : Routes("history")

}

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val user by authViewModel.user.collectAsState()
            val quizViewModel: QuizViewModel = viewModel()

            val startDestination = if (user == null) Routes.Login.route else Routes.Home.route

            val rankingViewModel: RankingViewModel = viewModel()
            val historyViewModel: HistoryViewModel = viewModel()

            QuizfirebaseandroidTheme {
                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable(Routes.Login.route) {
                        LoginScreen(
                            onLoginClick = { email, password -> authViewModel.signInWithEmailAndPassword(email, password) },
                            onNavigateToRegister = { navController.navigate(Routes.Register.route) }
                        )
                    }

                    composable(Routes.Register.route) {
                        RegisterScreen(
                            onRegisterClick = { email, password -> authViewModel.registerWithEmailAndPassword(email, password) },
                            onNavigateToLogin = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.Home.route) {
                        HomeScreen(
                            onSignOutClick = { authViewModel.signOut() },
                            onStartQuizClick = {
                                val firstQuiz = quizViewModel.availableQuizzes.value.firstOrNull()
                                if (firstQuiz != null) {
                                    quizViewModel.selectQuiz(firstQuiz)
                                    navController.navigate(Routes.Quiz.route)
                                } else {
                                    // TODO: mostrar snackbar "Nenhum quiz disponível"
                                }
                            },
                            onOpenRanking = { navController.navigate(Routes.Ranking.route) },
                            onOpenHistory = { navController.navigate(Routes.History.route) }
                        )
                    }



                    composable(Routes.Quiz.route) {
                        QuizScreen(
                            onQuizFinished = { score ->
                                // 1) Ranking
                                rankingViewModel.submitScoreGlobal(score)

                                // 2) Histórico
                                val quiz = quizViewModel.currentQuiz.value
                                val total = quizViewModel.totalQuestions()
                                val percent = quizViewModel.accuracyPercent()
                                val duration = quizViewModel.durationMs()

                                historyViewModel.logAttempt(
                                    quizId = quiz?.id,
                                    quizTitle = quiz?.title,
                                    score = score,
                                    total = total,
                                    percent = percent,
                                    durationMs = duration
                                )

                                // 3) Navegar
                                navController.navigate(Routes.Results.route) {
                                    popUpTo(Routes.Home.route)
                                }
                            },
                            quizViewModel = quizViewModel
                        )
                    }

                    composable(Routes.History.route) {
                        HistoryScreen(onBack = { navController.popBackStack() })
                    }



                    composable(Routes.Results.route) {
                        ResultScreen(
                            quizViewModel = quizViewModel,
                            onNavigateToHome = {
                                // 1) tenta voltar para a Home se ela estiver na pilha
                                val popped = navController.popBackStack(Routes.Home.route, inclusive = false)
                                if (!popped) {
                                    // 2) se não estiver, navega limpando tudo
                                    navController.navigate(Routes.Home.route) {
                                        popUpTo(0)
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onOpenRanking = { navController.navigate(Routes.Ranking.route) },
                            onOpenHistory = { navController.navigate(Routes.History.route) }
                        )
                    }

                    // NOVA ROTA
                    composable(Routes.Ranking.route) {
                        RankingScreen(onBack = { navController.popBackStack() })
                    }
                }

                }
            }
        }
    }

// =================== PREVIEWS ===================

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    QuizfirebaseandroidTheme { LoginScreen(onLoginClick = { _, _ -> }, onNavigateToRegister = {}) }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    QuizfirebaseandroidTheme { RegisterScreen(onRegisterClick = { _, _ -> }, onNavigateToLogin = {}) }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    QuizfirebaseandroidTheme { HomeScreen({}, {}, onOpenRanking = {},
        onOpenHistory = {}) }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizfirebaseandroidTheme { QuizScreen({}) }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    QuizfirebaseandroidTheme { ResultScreen(score = 10, onNavigateToHome = {}) }
}
