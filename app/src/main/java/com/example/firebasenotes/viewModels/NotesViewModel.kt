package com.example.firebasenotes.viewModels

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasenotes.model.NotesState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(FlowPreview::class)
class NotesViewModel: ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val firestore = Firebase.firestore
    private var notesListener: ListenerRegistration? = null

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    var showSignOutAlert by mutableStateOf(false)
        private set

    fun openSignOutAlert() {
        showSignOutAlert = true
    }

    fun closeSignOutAlert() {
        showSignOutAlert = false
    }

    private val _allNotes = MutableStateFlow<List<NotesState>>(emptyList())
    val filteredNotes: StateFlow<List<NotesState>> = searchText
        .debounce(300L)
        .combine(_allNotes) { text, notes ->
            if (text.isBlank()) {
                notes
            } else {
                notes.filter { it.title.contains(text, ignoreCase = true) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedNotes = mutableStateListOf<NotesState>()
    val selectedNotes: List<NotesState> = _selectedNotes

    var showDeleteConfirmAlert by mutableStateOf(false)
        private set

    init {
        // Observador que reacciona a los inicios y cierres de sesión
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                // Usuario ha iniciado sesión: obtenemos sus notas por su UID
                fetchNotes(user.uid)
            } else {
                // Usuario ha cerrado sesión: detenemos la escucha y limpiamos la lista
                stopNotesListener()
                _allNotes.value = emptyList()
            }
        }
    }

    // Se asegura de limpiar la escucha si el ViewModel se destruye
    override fun onCleared() {
        super.onCleared()
        stopNotesListener()
    }

    private fun stopNotesListener() {
        notesListener?.remove()
    }

    private fun fetchNotes(userId: String) {
        stopNotesListener() // Detiene cualquier escucha anterior
        notesListener = firestore.collection("Notes")
            // ¡LA CORRECCIÓN MÁS IMPORTANTE! Filtramos por el UID del usuario.
            .whereEqualTo("userId", userId)
            .addSnapshotListener { querySnapshot, error ->
                if (error != null) {
                    Log.w("ViewModel", "Error al escuchar notas", error)
                    return@addSnapshotListener
                }
                if (querySnapshot != null) {
                    _allNotes.value = querySnapshot.toObjects(NotesState::class.java)
                }
            }
    }

    fun saveNewNote(title: String, note: String, onSuccess: () -> Unit) {
        val userId = auth.currentUser?.uid ?: return // No guardar si no hay usuario

        viewModelScope.launch(Dispatchers.IO) {
            // Creamos el objeto directamente
            val newNote = NotesState(
                userId = userId, // <-- Guardamos el UID del usuario
                title = title,
                note = note,
                date = formatDate()
            )
            firestore.collection("Notes").add(newNote)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { Log.w("ViewModel", "Error al guardar nota", it) }
        }
    }

    fun updateNote(idDoc: String, title: String, note: String, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val noteData = mapOf(
                "title" to title,
                "note" to note,
                "date" to formatDate()
            )
            firestore.collection("Notes").document(idDoc).update(noteData)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { Log.w("ViewModel", "Error al actualizar nota", it) }
        }
    }

    fun deleteSelectedNotes(onSuccess: () -> Unit) {
        val notesToDelete = _selectedNotes.toList()
        clearSelection() // Limpia la UI inmediatamente

        viewModelScope.launch(Dispatchers.IO) {
            val batch = firestore.batch()
            notesToDelete.forEach { note ->
                val docRef = firestore.collection("Notes").document(note.idDoc)
                batch.delete(docRef)
            }
            batch.commit()
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { Log.w("ViewModel", "Error al borrar notas", it) }
        }
    }

    fun getNoteById(documentId: String, onSuccess: (NotesState) -> Unit) {
        firestore.collection("Notes").document(documentId).get()
            .addOnSuccessListener { snapshot ->
                snapshot?.toObject(NotesState::class.java)?.let(onSuccess)
            }
            .addOnFailureListener{ Log.w("ViewModel", "Error al obtener nota por ID", it) }
    }

    fun signOut(onSuccess: () -> Unit) {
        closeSignOutAlert()
        auth.signOut() // Esto disparará el AuthStateListener, que limpiará las notas.
        onSuccess()
    }

    private fun formatDate(): String {
        val currentDate: Date = Calendar.getInstance().time
        val res = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return res.format(currentDate)
    }

    // --- Funciones para manejar la UI de selección y búsqueda ---

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun openDeleteConfirmAlert() {
        showDeleteConfirmAlert = true
    }

    fun closeDeleteConfirmAlert() {
        showDeleteConfirmAlert = false
    }

    fun toggleSelection(note: NotesState) {
        if (_selectedNotes.contains(note)) {
            _selectedNotes.remove(note)
        } else {
            _selectedNotes.add(note)
        }
        if (_selectedNotes.isEmpty()) {
            _selectionMode.value = false
        }
    }

    fun startSelectionMode(initialNote: NotesState) {
        _selectionMode.value = true
        toggleSelection(initialNote)
    }

    fun clearSelection() {
        _selectedNotes.clear()
        _selectionMode.value = false
        closeDeleteConfirmAlert()
    }

    fun toggleSelectAll() {
        val allNotes = filteredNotes.value
        if (_selectedNotes.size == allNotes.size) {
            clearSelection()
        } else {
            _selectedNotes.clear()
            _selectedNotes.addAll(allNotes)
        }
    }
}
