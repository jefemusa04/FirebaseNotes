package com.example.firebasenotes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firebasenotes.viewModels.LoginViewModel
import com.example.firebasenotes.viewModels.NotesViewModel
import com.example.firebasenotes.views.login.AuthCheckView
import com.example.firebasenotes.views.login.LoginScreen
import com.example.firebasenotes.views.login.RegisterView
import com.example.firebasenotes.views.notes.AddNoteView
import com.example.firebasenotes.views.notes.EditNoteView
import com.example.firebasenotes.views.notes.HomeView
import com.example.firebasenotes.views.login.ForgotPasswordScreen

@Composable
fun NavManager(loginVM: LoginViewModel, notesVM: NotesViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "AuthCheck"
    ) {

        composable("AuthCheck") {
            AuthCheckView(navController, loginVM)
        }

        composable("ForgotPassword") {
            ForgotPasswordScreen(navController, loginVM)
        }

        composable("Login") {
            LoginScreen(navController, loginVM)
        }
        composable("Register") {
            RegisterView(navController, loginVM)
        }
        composable("Home") {
            HomeView(navController, notesVM)
        }
        composable("AddNoteView") {
            AddNoteView(navController, notesVM)
        }
        composable(
            "EditNoteView/{idDoc}",
            arguments = listOf(navArgument("idDoc") { defaultValue = "" })
        ) {
            val idDoc = it.arguments?.getString("idDoc") ?: ""
            EditNoteView(navController, notesVM, idDoc)
        }
    }
}
