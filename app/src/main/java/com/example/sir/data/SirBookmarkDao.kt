package com.example.sir.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SirBookmarkDao {
    @Query("SELECT * FROM sir_al_asrar_bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SirBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SirBookmarkEntity): Long

    @Query("DELETE FROM sir_al_asrar_bookmarks WHERE pageNumber = :pageNumber")
    suspend fun deleteByPage(pageNumber: Int)

    @Query("DELETE FROM sir_al_asrar_bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)
}
