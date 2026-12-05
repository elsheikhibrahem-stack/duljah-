package com.example.mushaf.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MushafBookmarkDao {
    @Query("SELECT * FROM mushaf_bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MushafBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MushafBookmarkEntity): Long

    @Query("DELETE FROM mushaf_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteByAyah(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM mushaf_bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)
}
