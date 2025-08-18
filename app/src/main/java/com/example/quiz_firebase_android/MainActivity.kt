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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

// =================== MODELOS DE DADOS ===================

// data class que representa uma única pergunta.
data class Question(
    val questionText: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String? = null
)

// data class que representa um quiz completo.
data class Quiz(
    var id: String? = null,
    val title: String? = null,
    val questions: List<Question> = emptyList()
)

// =================== VIEWMODELS ===================

// ViewModel para gerenciar a autenticação de usuários com o Firebase Auth.
class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _user.value = firebaseAuth.currentUser
        }
    }

    fun registerWithEmailAndPassword(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // addAuthStateListener vai detectar a mudança.
                } else {
                    // TODO: Lidar com o erro de registro.
                }
            }
    }

    fun signInWithEmailAndPassword(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // addAuthStateListener vai detectar a mudança.
                } else {
                    // TODO: Lidar com o erro de login.
                }
            }
    }

    fun signOut() {
        auth.signOut()
    }
}

// ViewModel para gerenciar a lógica do quiz.
class QuizViewModel : ViewModel() {
    private val database = Firebase.database.reference

    private val _availableQuizzes = MutableStateFlow<List<Quiz>>(emptyList())
    val availableQuizzes: StateFlow<List<Quiz>> = _availableQuizzes.asStateFlow()

    private val _currentQuiz = MutableStateFlow<Quiz?>(null)
    val currentQuiz: StateFlow<Quiz?> = _currentQuiz.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    init {
        fetchQuizzes()
    }

    private fun fetchQuizzes() {
        database.child("quizzes").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val quizzes = mutableListOf<Quiz>()
                for (quizSnapshot in snapshot.children) {
                    val quiz = quizSnapshot.getValue(Quiz::class.java)
                    quiz?.let {
                        it.id = quizSnapshot.key
                        quizzes.add(it)
                    }
                }
                _availableQuizzes.value = quizzes
            }

            override fun onCancelled(error: DatabaseError) {
                // TODO: Adicionar tratamento de erro.
            }
        })
    }

    fun selectQuiz(quiz: Quiz) {
        _currentQuiz.value = quiz
        resetQuiz()
    }

    fun checkAnswer(selectedAnswer: String) {
        val currentQuestion: Question? = _currentQuiz.value?.questions?.getOrNull(_currentQuestionIndex.value)
        if (currentQuestion != null && currentQuestion.correctAnswer == selectedAnswer) {
            _score.value++
        }
    }

    fun nextQuestion() {
        _currentQuestionIndex.value++
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _score.value = 0
    }
}

// =================== TELAS (UI) ===================

// Telas de Autenticação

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

@Composable
fun HomeScreen(onSignOutClick: () -> Unit, onStartQuizClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bem-vindo! Você está logado.", fontSize = 18.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onStartQuizClick) { Text("Iniciar Quiz") }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onSignOutClick) { Text("Sair") }
    }
}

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
                            onNavigateToRegister = {
                                navController.navigate(Routes.Register.route)
                            }
                        )
                    }

                    composable(Routes.Register.route) {
                        RegisterScreen(
                            onRegisterClick = { email, password ->
                                authViewModel.registerWithEmailAndPassword(email, password)
                            },
                            onNavigateToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(Routes.Home.route) {
                        HomeScreen(
                            onSignOutClick = {
                                authViewModel.signOut()
                            },
                            onStartQuizClick = {
                                // Seleciona um quiz para começar (usando o primeiro da lista, por exemplo)
                                val firstQuiz = quizViewModel.availableQuizzes.value.firstOrNull()
                                if (firstQuiz != null) {
                                    quizViewModel.selectQuiz(firstQuiz)
                                    navController.navigate(Routes.Quiz.route)
                                } else {
                                    // TODO: Lidar com o caso de não haver quizzes disponíveis
                                }
                            }
                        )
                    }

                    composable(Routes.Quiz.route) {
                        QuizScreen(
                            onQuizFinished = { score ->
                                navController.navigate("${Routes.Results.route}/$score") {
                                    popUpTo(Routes.Home.route)
                                }
                            }
                        )
                    }

                    composable("${Routes.Results.route}/{score}") { backStackEntry ->
                        val score = backStackEntry.arguments?.getString("score")?.toIntOrNull() ?: 0
                        ResultScreen(
                            score = score,
                            onNavigateToHome = {
                                navController.navigate(Routes.Home.route) {
                                    popUpTo(Routes.Home.route) { inclusive = true }
                                }
                            }
                        )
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
    QuizfirebaseandroidTheme { LoginScreen({}, {}) }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    QuizfirebaseandroidTheme { RegisterScreen({}, {}) }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    QuizfirebaseandroidTheme { HomeScreen({}, {}) }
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
