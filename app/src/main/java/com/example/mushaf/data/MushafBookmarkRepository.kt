package com.example.mushaf.data

import com.example.mushaf.model.MushafBookmark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MushafBookmarkRepository(private val dao: MushafBookmarkDao) {
    val bookmarksFlow: Flow<List<MushafBookmark>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            MushafBookmark(
                id = entity.id,
                surahNumber = entity.surahNumber,
                ayahNumber = entity.ayahNumber,
                pageNumber = entity.pageNumber,
                surahName = entity.surahName,
                createdAt = entity.createdAt,
            )
        }
    }

    suspend fun addBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        pageNumber: Int?,
        surahName: String?,
    ) {
        dao.insert(
            MushafBookmarkEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                pageNumber = pageNumber,
                surahName = surahName,
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun removeByAyah(surahNumber: Int, ayahNumber: Int) {
        dao.deleteByAyah(surahNumber, ayahNumber)
    }

    suspend fun deleteBookmark(id: Long) {
        dao.deleteById(id)
    }
}
