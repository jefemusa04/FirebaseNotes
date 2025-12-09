package com.example.firebasenotes.views.notes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close // <- Importamos la tacha
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebasenotes.viewModels.NotesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteView(navController: NavController, notesVM: NotesViewModel, idDoc: String) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var initialTitle by remember { mutableStateOf("") }
    var initialNote by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        notesVM.getNoteById(idDoc) { noteDocument ->
            title = noteDocument.title
            note = noteDocument.note
            initialTitle = noteDocument.title
            initialNote = noteDocument.note
        }
    }

    val hasChanges = title != initialTitle || note != initialNote

    // Acción para ACTUALIZAR y volver
    val updateAndGoBack: () -> Unit = {
        if (hasChanges) {
            notesVM.updateNote(idDoc, title, note) {
                navController.popBackStack()
            }
        } else {
            navController.popBackStack()
        }
    }

    // Acción para DESCARTAR y volver
    val discardAndGoBack: () -> Unit = {
        navController.popBackStack() // Simplemente vuelve, sin guardar
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Nota") },
                navigationIcon = {
                    // La flecha SIEMPRE guarda al retroceder si hay cambios
                    IconButton(onClick = { updateAndGoBack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    // Los botones de acción solo aparecen si hay cambios
                    if (hasChanges) {
                        // Botón para descartar (la tacha)
                        IconButton(onClick = { discardAndGoBack() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Descartar Cambios")
                        }
                        // Botón para guardar (la palomita)
                        IconButton(onClick = { updateAndGoBack() }) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Guardar Cambios")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(all = 16.dp)
                .fillMaxSize()
        ) {
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Título", style = MaterialTheme.typography.headlineSmall) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            TextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("Escribe tu nota aquí...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }
}
