package com.example.quiz_firebase_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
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
import com.example.quiz_firebase_android.screens.home.HomeScreen
import com.example.quiz_firebase_android.screens.ranking.RankingScreen
import com.example.quiz_firebase_android.screens.result.ResultScreen   // <- use a tela externa
import com.example.quiz_firebase_android.screens.quiz.QuizScreen       // <- use a tela externa
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.example.quiz_firebase_android.viewmodel.AuthViewModel
import com.example.quiz_firebase_android.viewmodel.HistoryViewModel
import com.example.quiz_firebase_android.viewmodel.QuizViewModel
import com.example.quiz_firebase_android.viewmodel.RankingViewModel

// =================== TELAS LOCAIS (apenas Login/Register) ===================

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

// =================== ROTAS ===================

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
            val quizViewModel: QuizViewModel = viewModel()          // uma única instância
            val rankingViewModel: RankingViewModel = viewModel()
            val historyViewModel: HistoryViewModel = viewModel()

            val startDestination = if (user == null) Routes.Login.route else Routes.Home.route

            QuizfirebaseandroidTheme {
                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable(Routes.Login.route) {
                        LoginScreen(
                            onLoginClick = { email, password ->
                                authViewModel.signInWithEmailAndPassword(email, password)
                            },
                            onNavigateToRegister = { navController.navigate(Routes.Register.route) }
                        )
                    }

                    composable(Routes.Register.route) {
                        RegisterScreen(
                            onRegisterClick = { email, password ->
                                authViewModel.registerWithEmailAndPassword(email, password)
                            },
                            onNavigateToLogin = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.Home.route) {
                        HomeScreen(
                            onSignOutClick = { authViewModel.signOut() },
                            onOpenRanking  = { navController.navigate(Routes.Ranking.route) },
                            onOpenHistory  = { navController.navigate(Routes.History.route) },
                            onStartQuizClick = { selectedQuiz ->
                                quizViewModel.selectQuiz(selectedQuiz)
                                navController.navigate(Routes.Quiz.route)
                            },
                            quizViewModel = quizViewModel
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
                                // 3) Navegar pra Results
                                navController.navigate(Routes.Results.route) {
                                    popUpTo(Routes.Home.route)
                                }
                            },
                            quizViewModel = quizViewModel   // garante MESMA instância
                        )
                    }

                    composable(Routes.Results.route) {
                        ResultScreen(
                            quizViewModel = quizViewModel,
                            onNavigateToHome = {
                                val popped = navController.popBackStack(Routes.Home.route, inclusive = false)
                                if (!popped) {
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

                    composable(Routes.Ranking.route) {
                        RankingScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.History.route) {
                        HistoryScreen(onBack = { navController.popBackStack() })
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
    QuizfirebaseandroidTheme {
        LoginScreen(onLoginClick = { _, _ -> }, onNavigateToRegister = {})
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    QuizfirebaseandroidTheme {
        RegisterScreen(onRegisterClick = { _, _ -> }, onNavigateToLogin = {})
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    QuizfirebaseandroidTheme {
        // só pra não quebrar o preview; passe lambdas vazios
        HomeScreen(
            onSignOutClick = {},
            onOpenRanking = {},
            onOpenHistory = {},
            onStartQuizClick = {},
            quizViewModel = viewModel()
        )
    }
}
