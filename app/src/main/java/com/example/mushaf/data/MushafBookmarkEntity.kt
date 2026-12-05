package com.example.mushaf.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mushaf_bookmarks",
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)],
)
data class MushafBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int? = null,
    val surahName: String? = null,
    val createdAt: Long,
)
