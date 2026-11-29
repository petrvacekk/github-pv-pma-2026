package com.example.myapp010asharedtasklist

import com.google.firebase.firestore.DocumentId

data class Task(
    val title: String = "",
    val completed: Boolean = false,
    val highPriority: Boolean = false,
    @get:DocumentId @set:DocumentId var id: String = ""
)
