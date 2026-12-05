package com.example.sir.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.example.sir.model.SirBookStatus
import com.example.sir.model.SirChapterEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class SirAlAsrarBookRepository(private val context: Context) {

    private val renderMutex = Mutex()
    private val fileMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var cachedPageCount: Int = DEFAULT_TOTAL_PAGES

    private val bitmapCache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    val chapters: List<SirChapterEntry> = DEFAULT_CHAPTERS

    fun assetExists(): Boolean {
        return try {
            context.assets.open(ASSET_PATH).use { true }
        } catch (_: Throwable) {
            false
        }
    }

    fun chapterForPage(pageNumber: Int): SirChapterEntry {
        return chapters.lastOrNull { it.startPage <= pageNumber } ?: chapters.first()
    }

    suspend fun initialize(): SirBookStatus = withContext(Dispatchers.IO) {
        try {
            val renderer = ensureRenderer()
            cachedPageCount = renderer.pageCount.coerceAtLeast(1)
            SirBookStatus.Ready(
                totalPages = cachedPageCount,
                chapters = chapters,
            )
        } catch (t: Throwable) {
            SirBookStatus.Error("تعذّر فتح النسخة المصورة من ورد سر الأسرار: ${t.message ?: "خطأ غير متوقع"}")
        }
    }

    suspend fun renderPage(pageNumber: Int, targetWidthPx: Int): Result<Bitmap> {
        val cacheKey = "${pageNumber}_$targetWidthPx"
        bitmapCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return Result.success(cached)
        }

        return withContext(Dispatchers.IO) {
            try {
                val bitmap = renderMutex.withLock {
                    bitmapCache.get(cacheKey)?.let { cached ->
                        if (!cached.isRecycled) return@withLock cached
                    }
                    val renderer = ensureRenderer()
                    val safeIndex = (pageNumber - 1).coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                    renderer.openPage(safeIndex).use { page ->
                        val width = targetWidthPx.coerceIn(720, 1800)
                        val ratio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                        val height = (width * ratio).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmapCache.put(cacheKey, bmp)
                        bmp
                    }
                }
                Result.success(bitmap)
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
    }

    fun close() {
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
        bitmapCache.evictAll()
    }

    private suspend fun ensureRenderer(): PdfRenderer = fileMutex.withLock {
        pdfRenderer?.let { return it }
        val targetFile = File(context.filesDir, "sir_al_asrar_book.pdf")
        val versionFile = File(context.filesDir, "sir_al_asrar_book.version")
        val currentVersion = runCatching { versionFile.readText() }.getOrNull()
        if (!targetFile.exists() || targetFile.length() == 0L || currentVersion != ASSET_VERSION) {
            val tmpFile = File(context.filesDir, "sir_al_asrar_book.pdf.tmp")
            context.assets.open(ASSET_PATH).use { input ->
                tmpFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (targetFile.exists()) targetFile.delete()
            tmpFile.renameTo(targetFile)
            versionFile.writeText(ASSET_VERSION)
        }
        val fd = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fd)
        fileDescriptor = fd
        pdfRenderer = renderer
        renderer
    }

    companion object {
        const val ASSET_PATH = "sir_al_asrar/sir_al_asrar.pdf"
        const val ASSET_VERSION = "v1_143p"
        const val DEFAULT_TOTAL_PAGES = 143

        val DEFAULT_CHAPTERS: List<SirChapterEntry> = listOf(
            SirChapterEntry(1, "الغلاف", "سر الأسرار ويليه الصلوات الطيبية", 1, "الغلاف"),
            SirChapterEntry(2, "المقدمة", "في فضل هذه الصلاة وآداب تلاوتها", 2, "ص ٣"),
            SirChapterEntry(3, "القصيدة الأولى: في فضل الصلاة", "يا طالبًا من الإله وطرا", 10, "ص ١١"),
            SirChapterEntry(4, "نظم في آداب قراءة الصلوات الطيبية", "منظومة الآداب والشروط", 14, "ص ١٥"),
            SirChapterEntry(5, "أذكار تُقدَّم بين يدي الصلاة", "الاستغفار والتهليل والذكر التمهيدي", 16, "ص ١٧"),
            SirChapterEntry(6, "الصلاة: الثلث الأول", "بدء صلاة سر الأسرار", 24, "ص ٢٥"),
            SirChapterEntry(7, "الثلث الثاني: الصلاة بأسماء الله الحسنى", "التوسل بالأسماء الحسنى", 55, "ص ٥٦"),
            SirChapterEntry(8, "الثلث الثالث", "خاتمة صلاة سر الأسرار", 82, "ص ٨٣"),
            SirChapterEntry(9, "الدعاء بعد الصلاة", "الدعاء الختامي المأثور", 105, "ص ١٠٦"),
            SirChapterEntry(10, "تنبيه", "إرشاد لقارئ الورد", 109, "ص ١١٠"),
            SirChapterEntry(11, "الصلوات الطيبية — الصلاة الأولى", "الصلاة المسماة باللاهوتية", 110, "ص ١١١"),
            SirChapterEntry(12, "الصلاة الثانية: صلاة العظمة", "من الصلوات الطيبية", 114, "ص ١١٥"),
            SirChapterEntry(13, "الصلاة الثالثة والرابعة", "الصلاة النورية وصلاة الاسم الأعظم", 118, "ص ١١٩"),
            SirChapterEntry(14, "الصلاة الخامسة", "من الصلوات الطيبية", 120, "ص ١٢١"),
            SirChapterEntry(15, "الصلاة السادسة والسابعة", "السادسة والصلاة الكمالية", 121, "ص ١٢٢"),
            SirChapterEntry(16, "الصلاة الثامنة: صلاة الأوصاف", "من الصلوات الطيبية", 122, "ص ١٢٣"),
            SirChapterEntry(17, "حزب الأمان من سطوات الزمان", "حزب مبارك للحفظ والأمان", 129, "ص ١٣٠"),
            SirChapterEntry(18, "صلاة النقطة", "خاتمة الصلوات المباركة", 140, "ص ١٤١"),
            SirChapterEntry(19, "الغلاف الخلفي والتوثيق", "دار الكتب · مكتبة الفجر الجديد", 143, "١٤٣"),
        )
    }
}
