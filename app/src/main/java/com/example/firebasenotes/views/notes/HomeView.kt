package com.example.firebasenotes.views.notes

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.firebasenotes.viewModels.NotesViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(navController: NavController, notesVM: NotesViewModel) {
    val searchText by notesVM.searchText.collectAsState()
    val filteredNotes by notesVM.filteredNotes.collectAsState()
    val selectionMode by notesVM.selectionMode.collectAsState()
    val selectedNotes = notesVM.selectedNotes
    val showDeleteAlert = notesVM.showDeleteConfirmAlert

    // --- 1. OBTENEMOS EL ESTADO DE LA NUEVA ALERTA ---
    val showSignOutAlert by notesVM::showSignOutAlert

    Scaffold(
        topBar = {
            if (selectionMode) {
                SelectionTopAppBar(
                    selectedItemCount = selectedNotes.size,
                    onClearSelection = { notesVM.clearSelection() },
                    onDeleteRequest = { notesVM.openDeleteConfirmAlert() },
                    onSelectAll = { notesVM.toggleSelectAll() },
                    allSelected = filteredNotes.isNotEmpty() && selectedNotes.size == filteredNotes.size
                )
            } else {
                NormalTopAppBar(
                    // --- 2. EL BOTÓN AHORA ABRE LA ALERTA ---
                    onSignOutRequest = { notesVM.openSignOutAlert() }
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(visible = !selectionMode, enter = fadeIn(), exit = fadeOut()) {
                FloatingActionButton(onClick = { navController.navigate("AddNoteView") }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva Nota")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // El resto de la UI (SearchBar, LazyVerticalGrid, etc.) no cambia...
            AnimatedVisibility(visible = !selectionMode) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = notesVM::onSearchTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    label = { Text("Buscar por título...") },
                    leadingIcon = { Icon(Icons.Default.Search, "Buscar") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (filteredNotes.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredNotes, key = { note -> note.idDoc }) { note ->
                        NoteCard(
                            note = note,
                            isSelected = selectedNotes.contains(note),
                            onLongClick = { if (!selectionMode) notesVM.startSelectionMode(note) },
                            onClick = {
                                if (selectionMode) {
                                    notesVM.toggleSelection(note)
                                } else {
                                    navController.navigate("EditNoteView/${note.idDoc}")
                                }
                            }
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchText.isBlank()) "Aún no tienes notas.\n¡Presiona el botón + para agregar una!" else "No se encontraron notas",
                        textAlign = TextAlign.Center
                    )
                }
            }

            // --- 3. AÑADIMOS EL NUEVO ALER DIALOG ---
            if (showSignOutAlert) {
                AlertDialog(
                    onDismissRequest = { notesVM.closeSignOutAlert() },
                    title = { Text("Cerrar Sesión") },
                    text = { Text("¿Estás seguro de que quieres cerrar sesión?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                // Llama a la función que realmente cierra la sesión y navega
                                notesVM.signOut {
                                    navController.navigate("Login") {
                                        popUpTo("Login") { inclusive = true }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                        ) { Text("Sí, salir") }
                    },
                    dismissButton = {
                        Button(onClick = { notesVM.closeSignOutAlert() }) { Text("Cancelar") }
                    }
                )
            }


            // Alerta de borrado (esta ya la tenías)
            if (showDeleteAlert) {
                AlertDialog(
                    onDismissRequest = { notesVM.clearSelection() },
                    title = { Text("Confirmar Borrado") },
                    text = { Text("¿Estás seguro de que quieres eliminar ${selectedNotes.size} nota(s)?") },
                    confirmButton = {
                        Button(
                            onClick = { notesVM.deleteSelectedNotes {} },
                            colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                        ) { Text("Eliminar") }
                    },
                    dismissButton = {
                        Button(onClick = { notesVM.clearSelection() }) { Text("Cancelar") }
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalTopAppBar(onSignOutRequest: () -> Unit) { // <-- Parámetro actualizado
    TopAppBar(
        title = {
            Text(
                text = "Mis Notas",
                fontWeight = FontWeight.Bold) },
        actions = {
            IconButton(onClick = onSignOutRequest) { // <-- Usa el nuevo callback
                Icon(Icons.Default.ExitToApp, "Cerrar Sesión")
            }
        }
    )
}

// SelectionTopAppBar se queda igual
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionTopAppBar(
    selectedItemCount: Int,
    onClearSelection: () -> Unit,
    onDeleteRequest: () -> Unit,
    onSelectAll: () -> Unit,
    allSelected: Boolean
) {
    TopAppBar(
        navigationIcon = { IconButton(onClick = onClearSelection) { Icon(Icons.Default.Close, "Cancelar") } },
        title = { Text(text = "$selectedItemCount", fontWeight = FontWeight.Bold) },
        actions = {
            IconButton(onClick = onSelectAll) { Icon(Icons.Default.CheckCircle, "Seleccionar Todo") }
            IconButton(onClick = onDeleteRequest) { Icon(Icons.Default.Delete, "Eliminar") }
        }
    )
}

