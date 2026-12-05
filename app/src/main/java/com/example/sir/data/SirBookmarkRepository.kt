package com.example.sir.data

import com.example.sir.model.SirBookmark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SirBookmarkRepository(private val dao: SirBookmarkDao) {
    val bookmarksFlow: Flow<List<SirBookmark>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            SirBookmark(
                id = entity.id,
                pageNumber = entity.pageNumber,
                chapterTitle = entity.chapterTitle,
                createdAt = entity.createdAt,
            )
        }
    }

    suspend fun addBookmark(pageNumber: Int, chapterTitle: String?) {
        dao.insert(
            SirBookmarkEntity(
                pageNumber = pageNumber,
                chapterTitle = chapterTitle,
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun removeByPage(pageNumber: Int) {
        dao.deleteByPage(pageNumber)
    }

    suspend fun deleteBookmark(id: Long) {
        dao.deleteById(id)
    }
}
