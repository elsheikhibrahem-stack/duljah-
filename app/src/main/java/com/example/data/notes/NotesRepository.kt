package com.example.data.notes

import com.example.model.PersonalNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotesRepository(private val noteDao: NoteDao) {
    val notesFlow: Flow<List<PersonalNote>> = noteDao.observeAll().map { entities ->
        entities.map { entity ->
            PersonalNote(
                id = entity.id,
                title = entity.title,
                body = entity.body,
                createdAt = entity.createdAt,
            )
        }
    }

    suspend fun addNote(title: String, body: String) {
        val trimmedBody = body.trim()
        if (trimmedBody.isEmpty()) return
        val finalTitle = title.trim().ifEmpty { "دعاء خاص" }
        noteDao.insert(
            NoteEntity(
                title = finalTitle,
                body = trimmedBody,
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteNote(id: Long) {
        noteDao.deleteById(id)
    }
}
