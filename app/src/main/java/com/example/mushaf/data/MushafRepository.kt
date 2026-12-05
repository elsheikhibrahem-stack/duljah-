package com.example.mushaf.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.mushaf.model.AssetFileCheck
import com.example.mushaf.model.MushafAssetStatus
import com.example.mushaf.model.MushafEditionManifest
import com.example.mushaf.model.QuranSearchResult
import com.example.mushaf.model.QuranVerse
import com.example.mushaf.model.SurahIndexEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MushafRepository(private val context: Context) {

    private val initMutex = Mutex()
    private val dbMutex = Mutex()

    private var cachedSurahs: List<SurahIndexEntry> = emptyList()
    private var cachedSurahMap: Map<Int, SurahIndexEntry> = emptyMap()
    private var cachedVersesBySurah: Map<Int, List<QuranVerse>> = emptyMap()
    private var cachedAyahPageMap: Map<String, Int> = emptyMap()
    private var cachedPageFirstAyah: Map<Int, Pair<Int, Int>> = emptyMap()
    private var cachedPageSurahs: Map<Int, List<Int>> = emptyMap()
    private var searchDb: SQLiteDatabase? = null

    private val pageCache = object : LruCache<Int, Bitmap>(16 * 1024) {
        override fun sizeOf(key: Int, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    suspend fun initialize(): MushafAssetStatus = withContext(Dispatchers.IO) {
        initMutex.withLock {
            val checks = mutableListOf<AssetFileCheck>()

            val manifestText = readAssetTextOrNull("$BASE_DIR/manifest.json")
            val manifest = parseManifest(manifestText)
            checks += AssetFileCheck(
                path = "$BASE_DIR/manifest.json",
                label = "بيانات الطبعة المعتمدة",
                exists = manifest != null,
                details = manifest?.editionName ?: "ملف manifest.json مفقود أو غير صالح",
            )

            val surahText = readAssetTextOrNull("$BASE_DIR/surah_index.json")
            val surahs = parseSurahIndex(surahText)
            checks += AssetFileCheck(
                path = "$BASE_DIR/surah_index.json",
                label = "فهرس السور (١١٤ سورة)",
                exists = surahs.size == 114,
                details = if (surahs.size == 114) "مكتمل (${surahs.size} سورة)" else "عدد السور ${surahs.size}",
            )

            val ayahMapText = readAssetTextOrNull("$BASE_DIR/ayah_page_map.json")
            val ayahPageMap = parseAyahPageMap(ayahMapText)
            checks += AssetFileCheck(
                path = "$BASE_DIR/ayah_page_map.json",
                label = "خريطة مواضع الآيات",
                exists = ayahPageMap.isNotEmpty(),
                details = if (ayahPageMap.isNotEmpty()) "${ayahPageMap.size} موضع آية" else "مفقود",
            )

            val uthmaniText = readAssetTextOrNull("$BASE_DIR/quran-uthmani.txt")
            val parsedVerses = parseUthmaniVerses(uthmaniText, ayahPageMap)
            val totalAyahs = parsedVerses.values.sumOf { it.size }
            checks += AssetFileCheck(
                path = "$BASE_DIR/quran-uthmani.txt",
                label = "النص العثماني (تنزيل)",
                exists = totalAyahs == 6236,
                details = if (totalAyahs == 6236) "٦٢٣٦ آية موثقة" else "$totalAyahs آية",
            )

            val sqliteExists = assetExists("$BASE_DIR/quran_search.sqlite")
            checks += AssetFileCheck(
                path = "$BASE_DIR/quran_search.sqlite",
                label = "قاعدة بيانات البحث السريع",
                exists = sqliteExists,
                details = if (sqliteExists) "متوفرة للعمل دون اتصال" else "غير متوفرة",
            )

            val ext = manifest?.pageImageExtension ?: "png"
            val digits = manifest?.pageFilenameDigits ?: 3
            val firstPageExists = assetExists(pageAssetPath(1, ext, digits))
            val lastPageExists = assetExists(pageAssetPath(manifest?.totalPages ?: 604, ext, digits))
            val hasImages = firstPageExists && lastPageExists
            checks += AssetFileCheck(
                path = "$BASE_DIR/pages/001.$ext",
                label = "صفحات المصحف المصوّرة",
                exists = hasImages,
                details = if (hasImages) "${manifest?.totalPages ?: 604} صفحة مصوّرة جاهزة" else "صور الصفحات غير متوفرة",
            )

            val licenseText = readAssetTextOrNull("$BASE_DIR/LICENSES.txt")
            checks += AssetFileCheck(
                path = "$BASE_DIR/LICENSES.txt",
                label = "التراخيص والتوثيق",
                exists = !licenseText.isNullOrBlank(),
                details = if (!licenseText.isNullOrBlank()) "موثّق" else "غير متوفر",
            )

            if (manifest == null || surahs.size != 114 || totalAyahs != 6236) {
                return@withLock MushafAssetStatus.MissingOrInvalid(
                    summaryMessage = "تعذّر التحقق من ملفات المصحف الأساسية داخل الحزمة.",
                    checks = checks,
                )
            }

            cachedSurahs = surahs
            cachedSurahMap = surahs.associateBy { it.number }
            cachedAyahPageMap = ayahPageMap
            cachedVersesBySurah = parsedVerses

            val firstOnPage = LinkedHashMap<Int, Pair<Int, Int>>()
            val surahsOnPage = LinkedHashMap<Int, LinkedHashSet<Int>>()
            for ((key, page) in ayahPageMap) {
                val parts = key.split(':')
                if (parts.size == 2) {
                    val s = parts[0].toIntOrNull() ?: continue
                    val a = parts[1].toIntOrNull() ?: continue
                    val existing = firstOnPage[page]
                    if (existing == null || s < existing.first || (s == existing.first && a < existing.second)) {
                        firstOnPage[page] = s to a
                    }
                    surahsOnPage.getOrPut(page) { linkedSetOf() }.add(s)
                }
            }
            cachedPageFirstAyah = firstOnPage
            cachedPageSurahs = surahsOnPage.mapValues { it.value.toList().sorted() }

            if (sqliteExists) {
                ensureSearchDatabase()
            }

            MushafAssetStatus.Ready(
                manifest = manifest,
                surahs = surahs,
                hasPageImages = hasImages,
                pageImageExtension = ext,
                pageFilenameDigits = digits,
                totalPages = manifest.totalPages,
                ayahCount = totalAyahs,
                attributionSource = manifest.source,
                attributionUrl = "https://github.com/Miftah-Fentaw/Quran-Images",
                checks = checks,
            )
        }
    }

    suspend fun getVersesForSurah(surahNumber: Int): List<QuranVerse> = withContext(Dispatchers.IO) {
        cachedVersesBySurah[surahNumber].orEmpty()
    }

    fun getSurah(surahNumber: Int): SurahIndexEntry? = cachedSurahMap[surahNumber]

    fun getAllSurahs(): List<SurahIndexEntry> = cachedSurahs

    fun pageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        return cachedAyahPageMap["$surahNumber:$ayahNumber"]
            ?: cachedSurahMap[surahNumber]?.startPage
            ?: 1
    }

    fun firstAyahOnPage(pageNumber: Int): Pair<Int, Int> {
        return cachedPageFirstAyah[pageNumber] ?: (1 to 1)
    }

    fun primarySurahForPage(pageNumber: Int): SurahIndexEntry? {
        val (surahNum, _) = firstAyahOnPage(pageNumber)
        return cachedSurahMap[surahNum]
    }

    suspend fun loadPageBitmap(pageNumber: Int, ext: String = "png", digits: Int = 3): Result<Bitmap> {
        pageCache.get(pageNumber)?.let { cached ->
            if (!cached.isRecycled) return Result.success(cached)
        }
        return withContext(Dispatchers.IO) {
            try {
                val path = pageAssetPath(pageNumber, ext, digits)
                val bitmap = context.assets.open(path).use { input ->
                    BitmapFactory.decodeStream(input)
                } ?: return@withContext Result.failure(IllegalStateException("فشل فك ترميز الصفحة $pageNumber"))
                pageCache.put(pageNumber, bitmap)
                Result.success(bitmap)
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
    }

    suspend fun searchVerses(rawQuery: String, limit: Int = 80): List<QuranSearchResult> = withContext(Dispatchers.IO) {
        val strictQuery = ArabicSearchNormalizer.normalizeStrict(rawQuery)
        val normalizedQuery = ArabicSearchNormalizer.normalizeForSearch(rawQuery, normalizeAlifAndYa = true)
        if (normalizedQuery.isBlank() && strictQuery.isBlank()) return@withContext emptyList()

        val dbResults = searchViaSqlite(strictQuery, normalizedQuery, limit)
        if (dbResults != null) return@withContext dbResults

        val results = mutableListOf<QuranSearchResult>()
        for (surah in cachedSurahs) {
            val verses = cachedVersesBySurah[surah.number].orEmpty()
            for (verse in verses) {
                val matched = (strictQuery.isNotBlank() && verse.textClean.contains(strictQuery)) ||
                    (normalizedQuery.isNotBlank() && verse.textCleanAlef.contains(normalizedQuery))
                if (matched) {
                    results.add(
                        QuranSearchResult(
                            surahNumber = verse.surahNumber,
                            surahNameArabic = surah.nameArabic,
                            ayahNumber = verse.ayahNumber,
                            pageNumber = verse.pageNumber,
                            textUthmani = verse.textUthmani,
                        )
                    )
                    if (results.size >= limit) return@withContext results
                }
            }
        }
        results
    }

    private suspend fun ensureSearchDatabase(): SQLiteDatabase? = dbMutex.withLock {
        searchDb?.let { if (it.isOpen) return it }
        return try {
            val dbFile = File(context.filesDir, "quran_search_v1.sqlite")
            if (!dbFile.exists() || dbFile.length() == 0L) {
                val tmp = File(context.filesDir, "quran_search_v1.sqlite.tmp")
                context.assets.open("$BASE_DIR/quran_search.sqlite").use { input ->
                    tmp.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (dbFile.exists()) dbFile.delete()
                tmp.renameTo(dbFile)
            }
            SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY).also {
                searchDb = it
            }
        } catch (_: Throwable) {
            null
        }
    }

    private suspend fun searchViaSqlite(
        strictQuery: String,
        normalizedQuery: String,
        limit: Int,
    ): List<QuranSearchResult>? {
        val db = ensureSearchDatabase() ?: return null
        return try {
            val queryToUse = normalizedQuery.ifBlank { strictQuery }
            val sql = """
                SELECT surah_number, ayah_number, page_number, text_uthmani
                FROM verses
                WHERE text_clean_alef LIKE ? OR text_clean LIKE ?
                ORDER BY surah_number ASC, ayah_number ASC
                LIMIT ?
            """.trimIndent()
            val args = arrayOf("%$queryToUse%", "%${strictQuery.ifBlank { queryToUse }}%", limit.toString())
            val list = mutableListOf<QuranSearchResult>()
            db.rawQuery(sql, args).use { cursor ->
                while (cursor.moveToNext()) {
                    val s = cursor.getInt(0)
                    val a = cursor.getInt(1)
                    val p = cursor.getInt(2)
                    val text = cursor.getString(3)
                    list.add(
                        QuranSearchResult(
                            surahNumber = s,
                            surahNameArabic = cachedSurahMap[s]?.nameArabic ?: "سورة $s",
                            ayahNumber = a,
                            pageNumber = p,
                            textUthmani = text,
                        )
                    )
                }
            }
            list
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseManifest(text: String?): MushafEditionManifest? {
        if (text.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(text)
            MushafEditionManifest(
                editionId = obj.getString("edition_id"),
                editionName = obj.getString("edition_name"),
                totalPages = obj.getInt("total_pages"),
                pageImageExtension = obj.optString("page_image_extension", "png"),
                pageFilenameDigits = obj.optInt("page_filename_digits", 3),
                source = obj.optString("source", ""),
                license = obj.optString("license", ""),
                licenseVerified = obj.optBoolean("license_verified", false),
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseSurahIndex(text: String?): List<SurahIndexEntry> {
        if (text.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(text)
            val list = ArrayList<SurahIndexEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SurahIndexEntry(
                        number = obj.getInt("number"),
                        nameArabic = obj.getString("name_arabic"),
                        ayahCount = obj.getInt("ayah_count"),
                        revelationType = obj.optString("revelation_type", ""),
                        startPage = if (obj.has("start_page") && !obj.isNull("start_page")) obj.getInt("start_page") else null,
                    )
                )
            }
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun parseAyahPageMap(text: String?): Map<String, Int> {
        if (text.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(text)
            val map = HashMap<String, Int>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.getInt(k)
            }
            map
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun parseUthmaniVerses(
        text: String?,
        ayahPageMap: Map<String, Int>,
    ): Map<Int, List<QuranVerse>> {
        if (text.isNullOrBlank()) return emptyMap()
        val grouped = LinkedHashMap<Int, MutableList<QuranVerse>>(114)
        text.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) return@forEach
            val firstSep = line.indexOf('|')
            val secondSep = if (firstSep >= 0) line.indexOf('|', firstSep + 1) else -1
            if (firstSep <= 0 || secondSep <= firstSep) return@forEach
            val surahNum = line.substring(0, firstSep).toIntOrNull() ?: return@forEach
            val ayahNum = line.substring(firstSep + 1, secondSep).toIntOrNull() ?: return@forEach
            val verseText = line.substring(secondSep + 1)
            val page = ayahPageMap["$surahNum:$ayahNum"]
            val clean = ArabicSearchNormalizer.normalizeStrict(verseText)
            val cleanAlef = ArabicSearchNormalizer.normalizeForSearch(verseText, normalizeAlifAndYa = true)
            grouped.getOrPut(surahNum) { mutableListOf() }.add(
                QuranVerse(
                    surahNumber = surahNum,
                    ayahNumber = ayahNum,
                    textUthmani = verseText,
                    textClean = clean,
                    textCleanAlef = cleanAlef,
                    pageNumber = page,
                )
            )
        }
        return grouped
    }

    private fun pageAssetPath(pageNumber: Int, ext: String, digits: Int): String {
        val padded = pageNumber.toString().padStart(digits, '0')
        return "$BASE_DIR/pages/$padded.$ext"
    }

    private fun assetExists(path: String): Boolean {
        return try {
            context.assets.open(path).use { true }
        } catch (_: Throwable) {
            false
        }
    }

    private fun readAssetTextOrNull(path: String): String? {
        return try {
            context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Throwable) {
            null
        }
    }

    fun close() {
        runCatching { searchDb?.close() }
        searchDb = null
        pageCache.evictAll()
    }

    companion object {
        private const val BASE_DIR = "mushaf"
    }
}
