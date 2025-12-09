package com.example.firebasenotes.viewModels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasenotes.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.lang.Exception

class LoginViewModel: ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth

    //Estado para controlar la visibilidad de la alerta
    var showAlert by mutableStateOf(false)
        private set // Hacemos el `set` privado para controlarlo solo desde el ViewModel

    // Estado para guardar el mensaje de la alerta
    var alertMessage by mutableStateOf("")
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit){
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful){
                            onSuccess()
                        }else{
                            Log.d("ERROR EN FIREBASE","Usuario y contrasena incorrectos")
                            // Ahora usamos la función para mostrar la alerta con un mensaje
                            showAlert("Usuario y/o Contraseña Incorrectos")
                        }
                    }
            }catch (e: Exception){
                Log.d("ERROR EN JETPACK", "ERROR: ${e.localizedMessage}")
            }
        }
    }

    fun createUser(email: String, password: String, username: String, onSuccess: () -> Unit){
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful){
                            saveUser(username)
                            onSuccess()
                        }else{
                            Log.d("ERROR EN FIREBASE","Error al crear usuario")
                            // Usamos la función para mostrar la alerta con un mensaje
                            showAlert(task.exception?.message ?: "Error al crear el usuario. La contraseña debe tener al menos 6 caracteres.")
                        }
                    }
            }catch (e: Exception){
                Log.d("ERROR EN JETPACK", "ERROR: ${e.localizedMessage}")
            }
        }
    }

    private fun saveUser(username: String){
        val id = auth.currentUser?.uid
        val email = auth.currentUser?.email

        viewModelScope.launch(Dispatchers.IO){
            val user = UserModel(
                userId = id.toString(),
                email = email.toString(),
                username = username
            )

            FirebaseFirestore.getInstance().collection("Users")
                .add(user)
                .addOnSuccessListener {
                    Log.d("GUARDO", "Guardo correctamente")
                }.addOnFailureListener{
                    Log.d("ERROR AL GUARDAR", "ERROR al guardar en firestore")
                }
        }
    }

    //Muestra la alerta y establece el mensaje.
    fun showAlert(message: String) {
        alertMessage = message
        showAlert = true
    }

    fun closeAlert(){
        showAlert = false
    }

    //Envía un correo de restablecimiento de contraseña al email proporcionado.
    fun resetPassword(email: String) {
        // Validación básica: no intentes enviar si el email está vacío.
        if (email.isBlank()) {
            showAlert("Por favor, introduce tu email para restablecer la contraseña.")
            return
        }

        // Usamos el método de Firebase para enviar el correo.
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Éxito: informa al usuario que revise su correo.
                    showAlert("Se ha enviado un correo para restablecer tu contraseña. Revisa tu bandeja de entrada.")
                } else {
                    // Error: informa al usuario del problema.
                    // El mensaje puede ser "No hay ningún usuario con este correo electrónico."
                    showAlert("Error: ${task.exception?.message}")
                }
            }
    }

    fun checkForActiveSession(onResult: (Boolean) -> Unit) {
        val isLoggedIn = auth.currentUser != null

        onResult(isLoggedIn)
    }

}
