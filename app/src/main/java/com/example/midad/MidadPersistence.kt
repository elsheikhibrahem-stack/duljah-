package com.example.midad

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "reflection_entries")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val sectionKey: String,
    val categoryKey: String,
    val tagsEncoded: String,
    val cardToneKey: String,
    val isPinned: Boolean,
    val isFavorite: Boolean,
    val isArchived: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "daily_practice_trackers")
data class DailyPracticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetCount: Int,
    val currentCount: Int,
    val dateKey: String,
    val isCompletedToday: Boolean,
)

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflection_entries ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<ReflectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ReflectionEntity): Long

    @Query("DELETE FROM reflection_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DailyPracticeDao {
    @Query("SELECT * FROM daily_practice_trackers ORDER BY id DESC")
    fun observeAll(): Flow<List<DailyPracticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyPracticeEntity): Long

    @Query("DELETE FROM daily_practice_trackers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "UPDATE daily_practice_trackers SET currentCount = 0, isCompletedToday = 0, dateKey = :todayKey WHERE dateKey != :todayKey"
    )
    suspend fun resetPreviousDays(todayKey: String)
}

class MidadRepository(
    private val reflectionDao: ReflectionDao,
    private val practiceDao: DailyPracticeDao,
) {
    val reflectionsFlow: Flow<List<ReflectionEntry>> = reflectionDao.observeAll().map { list ->
        list.map { it.toModel() }
    }

    val practicesFlow: Flow<List<DailyPracticeTracker>> = practiceDao.observeAll().map { list ->
        list.map { it.toModel() }
    }

    suspend fun saveReflection(entry: ReflectionEntry): Long {
        val now = System.currentTimeMillis()
        val normalized = entry.copy(
            createdAt = if (entry.createdAt > 0L) entry.createdAt else now,
            updatedAt = now,
        )
        return reflectionDao.upsert(normalized.toEntity())
    }

    suspend fun deleteReflection(id: Long) {
        if (id > 0L) reflectionDao.deleteById(id)
    }

    suspend fun savePractice(tracker: DailyPracticeTracker): Long {
        val today = MidadFormatting.todayDateKey()
        val safeTarget = tracker.targetCount.coerceAtLeast(1)
        val safeCurrent = tracker.currentCount.coerceAtLeast(0)
        val completed = safeCurrent >= safeTarget
        return practiceDao.upsert(
            DailyPracticeEntity(
                id = tracker.id,
                title = tracker.title.trim(),
                targetCount = safeTarget,
                currentCount = safeCurrent,
                dateKey = tracker.dateKey.ifBlank { today },
                isCompletedToday = completed,
            )
        )
    }

    suspend fun deletePractice(id: Long) {
        if (id > 0L) practiceDao.deleteById(id)
    }

    suspend fun ensureDailyRollover(todayKey: String = MidadFormatting.todayDateKey()) {
        practiceDao.resetPreviousDays(todayKey)
    }

    private fun ReflectionEntity.toModel(): ReflectionEntry = ReflectionEntry(
        id = id,
        title = title,
        content = content,
        section = ReflectionSection.fromKey(sectionKey),
        category = ReflectionCategory.fromKey(categoryKey),
        tags = MidadFormatting.decodeTags(tagsEncoded),
        cardTone = ReflectionCardTone.fromKey(cardToneKey),
        isPinned = isPinned,
        isFavorite = isFavorite,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun ReflectionEntry.toEntity(): ReflectionEntity = ReflectionEntity(
        id = id,
        title = title,
        content = content,
        sectionKey = section.key,
        categoryKey = category.key,
        tagsEncoded = MidadFormatting.encodeTags(tags),
        cardToneKey = cardTone.key,
        isPinned = isPinned,
        isFavorite = isFavorite,
        isArchived = isArchived,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun DailyPracticeEntity.toModel(): DailyPracticeTracker = DailyPracticeTracker(
        id = id,
        title = title,
        targetCount = targetCount,
        currentCount = currentCount,
        dateKey = dateKey,
        isCompletedToday = isCompletedToday,
    )
}
