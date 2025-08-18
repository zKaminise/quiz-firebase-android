package com.example.quiz_firebase_android.screens.registration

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
import androidx.compose.runtime.Composable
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
import com.example.quiz_firebase_android.ui.theme.QuizfirebaseandroidTheme
import androidx.compose.material3.TextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterClick: (String, String) -> Unit,
    onNavigateToLogin: () -> Unit // Novo callback para o botão "Voltar"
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
        Text(
            "Criar uma Nova Conta",
            fontWeight = FontWeight.Bold, // Negrito para o título
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(32.dp)) // Espaço entre o título e o primeiro campo

        // Campo para o Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(16.dp)) // Espaço entre os campos

        // Campo para a Senha
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha") }
        )

        Spacer(modifier = Modifier.height(24.dp)) // Espaço entre o campo e o botão de registro

        // Botão de Registro
        Button(
            onClick = { onRegisterClick(email, password) }
        ) {
            Text("Registrar")
        }

        Spacer(modifier = Modifier.height(16.dp)) // Espaço entre os botões

        // Novo botão para voltar para o login
        TextButton(onClick = onNavigateToLogin) {
            Text("Já tem uma conta? Faça login")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    QuizfirebaseandroidTheme {
        RegisterScreen(
            onRegisterClick = { _, _ -> },   // aceita (email, senha)
            onNavigateToLogin = {}
        )
    }
}

