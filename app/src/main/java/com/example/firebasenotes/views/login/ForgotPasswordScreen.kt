// En: app/src/main/java/com/example/firebasenotes/views/login/ForgotPasswordScreen.kt
package com.example.firebasenotes.views.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebasenotes.components.Alert
import com.example.firebasenotes.viewModels.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(navController: NavController, loginVM: LoginViewModel) {
    var email by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Restablecer Contraseña") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Encabezado AHORA DENTRO de la Card
                    Text(
                        text = "¿Problemas para iniciar sesión?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Introduce tu correo y te enviaremos un enlace para que recuperes el acceso.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center // Centramos el texto para que se vea mejor
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // 2. Campo de email y botón (ya estaban dentro)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { loginVM.resetPassword(email) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enviar Enlace")
                    }
                }
            }

            // Alerta fuera de la tarjeta
            if (loginVM.showAlert) {
                Alert(
                    title = "Aviso",
                    message = loginVM.alertMessage,
                    confirmText = "Aceptar",
                    onConfirmClick = {
                        loginVM.closeAlert()
                        if (loginVM.alertMessage.contains("Se ha enviado un correo")) {
                            navController.popBackStack()
                        }
                    }
                ) {}
            }
        }
    }
}
