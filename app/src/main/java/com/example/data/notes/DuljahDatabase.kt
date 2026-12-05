package com.example.data.notes

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mushaf.data.MushafBookmarkDao
import com.example.mushaf.data.MushafBookmarkEntity
import com.example.sir.data.SirBookmarkDao
import com.example.sir.data.SirBookmarkEntity

@Database(
    entities = [NoteEntity::class, MushafBookmarkEntity::class, SirBookmarkEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class DuljahDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun mushafBookmarkDao(): MushafBookmarkDao
    abstract fun sirBookmarkDao(): SirBookmarkDao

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

        fun getInstance(context: Context): DuljahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuljahDatabase::class.java,
                    "duljah_notes.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
