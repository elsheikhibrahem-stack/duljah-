package com.example.sir.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sir_al_asrar_bookmarks",
    indices = [Index(value = ["pageNumber"], unique = true)],
)
data class SirBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageNumber: Int,
    val chapterTitle: String? = null,
    val createdAt: Long,
)
