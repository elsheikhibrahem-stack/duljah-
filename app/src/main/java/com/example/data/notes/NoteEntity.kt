package com.example.data.notes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long,
)
