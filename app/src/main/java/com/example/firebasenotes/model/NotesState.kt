package com.example.firebasenotes.model

import com.google.firebase.firestore.DocumentId

data class NotesState(
    @DocumentId val idDoc: String = "",
    val userId: String = "",
    val title: String = "",
    val note: String = "",
    val date: String = ""
    // El campo emailUser ya no es necesario
)
