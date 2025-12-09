package com.example.firebasenotes.views.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.firebasenotes.viewModels.LoginViewModel

@Composable
fun AuthCheckView(navController: NavController, loginVM: LoginViewModel) {
    // LaunchedEffect se ejecuta una sola vez cuando el composable entra en la pantalla
    LaunchedEffect(Unit) {
        // Llama a la función del ViewModel que decide a dónde navegar
        loginVM.checkForActiveSession { isLoggedIn ->
            // El callback nos dice si el usuario está logueado o no
            if (isLoggedIn) {
                // Si está logueado, vamos a Home y limpiamos el historial de navegación
                navController.navigate("Home") {
                    popUpTo("AuthCheck") { inclusive = true }
                }
            } else {
                // Si NO está logueado, vamos a Login y limpiamos el historial
                navController.navigate("Login") {
                    popUpTo("AuthCheck") { inclusive = true }
                }
            }
        }
    }

    // Mientras se verifica, muestra un indicador de carga en el centro.
    // Esto es lo que el usuario verá por un instante.
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
    }
}
