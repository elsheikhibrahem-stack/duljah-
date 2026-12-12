package com.example.data.notes

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DuljahDatabaseMigrationTest {
    private lateinit var databaseFile: File
    private var database: DuljahDatabase? = null

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        databaseFile = context.getDatabasePath("migration-5-7-test.db")
        databaseFile.parentFile?.mkdirs()
        databaseFile.delete()

        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { db ->
            db.execSQL("PRAGMA user_version = 5")
            db.execSQL("CREATE TABLE `personal_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE `mushaf_bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `pageNumber` INTEGER, `surahName` TEXT, `createdAt` INTEGER NOT NULL)")
            db.execSQL("CREATE UNIQUE INDEX `index_mushaf_bookmarks_surahNumber_ayahNumber` ON `mushaf_bookmarks` (`surahNumber`, `ayahNumber`)")
            db.execSQL("CREATE TABLE `sir_al_asrar_bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `pageNumber` INTEGER NOT NULL, `chapterTitle` TEXT, `createdAt` INTEGER NOT NULL)")
            db.execSQL("CREATE UNIQUE INDEX `index_sir_al_asrar_bookmarks_pageNumber` ON `sir_al_asrar_bookmarks` (`pageNumber`)")
            db.execSQL(
                """
                CREATE TABLE `kunnash_entries` (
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
            db.execSQL(
                """
                INSERT INTO `kunnash_entries`
                    (`id`, `title`, `content`, `spansJson`, `categoryKey`, `linkedWirdKey`,
                     `seasonKey`, `isFavorite`, `isArchived`, `createdAtMillis`, `updatedAtMillis`)
                VALUES ('legacy-1', 'عنوان قديم', 'نص مداد محفوظ', '[{"start":0}]',
                        'illumination', 'wird-1', 'season-1', 1, 0, 1000, 2000)
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `kunnash_entries`
                    (`id`, `title`, `content`, `spansJson`, `categoryKey`, `linkedWirdKey`,
                     `seasonKey`, `isFavorite`, `isArchived`, `createdAtMillis`, `updatedAtMillis`)
                VALUES ('legacy-2', 'عنوان مجهول', 'نص آخر', '[]', 'old_category',
                        NULL, NULL, 0, 1, 3000, 4000)
                """.trimIndent()
            )
        }
    }

    @After
    fun tearDown() {
        database?.close()
        databaseFile.delete()
    }

    @Test
    fun migratesVisibleDataKeepsLegacyTableAndDoesNotDuplicateRows() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.databaseBuilder(context, DuljahDatabase::class.java, databaseFile.name)
            .addMigrations(DuljahDatabase.MIGRATION_5_6)
            .addMigrations(DuljahDatabase.MIGRATION_6_7)
            .build()

        val supportDb = database!!.openHelper.writableDatabase
        assertEquals(2, countRows(supportDb, "reflection_entries"))
        assertEquals(2, countRows(supportDb, "kunnash_entries"))

        supportDb.query(
            "SELECT title, content, categoryKey, isPinned, isFavorite, isArchived, createdAt, updatedAt " +
                "FROM reflection_entries WHERE title = 'عنوان قديم'"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("نص مداد محفوظ", cursor.getString(1))
            assertEquals("illumination", cursor.getString(2))
            assertEquals(0, cursor.getInt(3))
            assertEquals(1, cursor.getInt(4))
            assertEquals(0, cursor.getInt(5))
            assertEquals(1000L, cursor.getLong(6))
            assertEquals(2000L, cursor.getLong(7))
        }

        supportDb.query(
            "SELECT sectionKey FROM reflection_entries WHERE title = 'عنوان قديم'"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("thoughts", cursor.getString(0))
        }

        supportDb.query(
            "SELECT categoryKey FROM reflection_entries WHERE title = 'عنوان مجهول'"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("thought", cursor.getString(0))
        }
        supportDb.query(
            "SELECT spansJson, linkedWirdKey, seasonKey FROM kunnash_entries WHERE id = 'legacy-1'"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("[{\"start\":0}]", cursor.getString(0))
            assertEquals("wird-1", cursor.getString(1))
            assertEquals("season-1", cursor.getString(2))
        }

        // The guard makes the copy safe if the migration body is encountered again.
        DuljahDatabase.MIGRATION_5_6.migrate(supportDb)
        DuljahDatabase.MIGRATION_6_7.migrate(supportDb)
        assertEquals(2, countRows(supportDb, "reflection_entries"))
    }

    @Test
    fun migrates6To7DirectlyAndPreservesExistingSectionOnRerun() {
        databaseFile.delete()
        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { db ->
            db.execSQL("PRAGMA user_version = 6")
            db.execSQL(
                """
                CREATE TABLE `reflection_entries` (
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
                CREATE TABLE `daily_practice_trackers` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title` TEXT NOT NULL,
                    `targetCount` INTEGER NOT NULL,
                    `currentCount` INTEGER NOT NULL,
                    `dateKey` TEXT NOT NULL,
                    `isCompletedToday` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO reflection_entries (title, content, categoryKey, tagsEncoded, cardToneKey, isPinned, isFavorite, isArchived, createdAt, updatedAt) " +
                    "VALUES ('تأمل', 'نص تأمل', 'meditation', '', 'warm_paper', 0, 0, 0, 1, 1)"
            )
            db.execSQL(
                "INSERT INTO reflection_entries (title, content, categoryKey, tagsEncoded, cardToneKey, isPinned, isFavorite, isArchived, createdAt, updatedAt) " +
                    "VALUES ('ذكر', 'نص ذكر', 'dhikr_dua', '', 'warm_paper', 0, 0, 0, 2, 2)"
            )
            db.execSQL(
                "INSERT INTO daily_practice_trackers (id, title, targetCount, currentCount, dateKey, isCompletedToday) " +
                    "VALUES (7, 'ورد قديم', 33, 17, '2025-01-15', 1)"
            )
        }

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(
                ApplicationProvider.getApplicationContext()
            )
                .name(databaseFile.name)
                .callback(object : SupportSQLiteOpenHelper.Callback(7) {
                    override fun onCreate(db: SupportSQLiteDatabase) = Unit
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {
                        if (oldVersion == 6) DuljahDatabase.MIGRATION_6_7.migrate(db)
                    }
                })
                .build()
        )
        val supportDb = helper.writableDatabase
        supportDb.query("SELECT title, sectionKey FROM reflection_entries ORDER BY id").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("تأمل", cursor.getString(0))
            assertEquals("thoughts", cursor.getString(1))
            assertTrue(cursor.moveToNext())
            assertEquals("ذكر", cursor.getString(0))
            assertEquals("adhkar", cursor.getString(1))
        }

        supportDb.query(
            "SELECT id, title, targetCount, currentCount, dateKey, isCompletedToday " +
                "FROM daily_practice_trackers WHERE id = 7"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(7L, cursor.getLong(0))
            assertEquals("ورد قديم", cursor.getString(1))
            assertEquals(33, cursor.getInt(2))
            assertEquals(17, cursor.getInt(3))
            assertEquals("2025-01-15", cursor.getString(4))
            assertEquals(1, cursor.getInt(5))
        }

        supportDb.execSQL("UPDATE reflection_entries SET sectionKey = 'thoughts' WHERE title = 'ذكر'")
        DuljahDatabase.MIGRATION_6_7.migrate(supportDb)
        supportDb.query("SELECT sectionKey FROM reflection_entries WHERE title = 'ذكر'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("thoughts", cursor.getString(0))
        }
        helper.close()
    }

    private fun countRows(database: SupportSQLiteDatabase, table: String): Int =
        database.query("SELECT COUNT(*) FROM `$table`").use { cursor ->
            assertTrue(cursor.moveToFirst())
            cursor.getInt(0)
        }
}
