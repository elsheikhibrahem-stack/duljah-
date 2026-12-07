package com.example.data.notes

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.midad.DailyPracticeDao
import com.example.midad.DailyPracticeEntity
import com.example.midad.ReflectionDao
import com.example.midad.ReflectionEntity
import com.example.mushaf.data.MushafBookmarkDao
import com.example.mushaf.data.MushafBookmarkEntity
import com.example.sir.data.SirBookmarkDao
import com.example.sir.data.SirBookmarkEntity

@Database(
    entities = [
        NoteEntity::class,
        MushafBookmarkEntity::class,
        SirBookmarkEntity::class,
        ReflectionEntity::class,
        DailyPracticeEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class DuljahDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun mushafBookmarkDao(): MushafBookmarkDao
    abstract fun sirBookmarkDao(): SirBookmarkDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun dailyPracticeDao(): DailyPracticeDao

    companion object {
        @Volatile
        private var INSTANCE: DuljahDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mushaf_bookmarks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `surahName` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_mushaf_bookmarks_pageNumber` ON `mushaf_bookmarks` (`pageNumber`)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mushaf_bookmarks_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `pageNumber` INTEGER,
                        `surahName` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `mushaf_bookmarks_new` (`id`, `surahNumber`, `ayahNumber`, `pageNumber`, `surahName`, `createdAt`)
                    SELECT `id`, 1, `pageNumber`, `pageNumber`, `surahName`, `createdAt` FROM `mushaf_bookmarks`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `mushaf_bookmarks`")
                db.execSQL("ALTER TABLE `mushaf_bookmarks_new` RENAME TO `mushaf_bookmarks`")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_mushaf_bookmarks_surahNumber_ayahNumber` ON `mushaf_bookmarks` (`surahNumber`, `ayahNumber`)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sir_al_asrar_bookmarks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `pageNumber` INTEGER NOT NULL,
                        `chapterTitle` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_sir_al_asrar_bookmarks_pageNumber` ON `sir_al_asrar_bookmarks` (`pageNumber`)"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `kunnash_entries` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `spansJson` TEXT NOT NULL,
                        `categoryKey` TEXT NOT NULL,
                        `linkedWirdKey` TEXT,
                        `seasonKey` TEXT,
                        `isFavorite` INTEGER NOT NULL,
                        `isArchived` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `kunnash_entries`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reflection_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `categoryKey` TEXT NOT NULL,
                        `tagsEncoded` TEXT NOT NULL,
                        `cardToneKey` TEXT NOT NULL,
                        `isPinned` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `isArchived` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_practice_trackers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `targetCount` INTEGER NOT NULL,
                        `currentCount` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `isCompletedToday` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DuljahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuljahDatabase::class.java,
                    "duljah_notes.db",
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
