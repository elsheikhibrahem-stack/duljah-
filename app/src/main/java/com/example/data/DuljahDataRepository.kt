package com.example.data

import android.content.Context
import com.example.R
import com.example.model.DhikrItem
import com.example.model.DhikrSection
import com.example.model.SectionGroup
import com.example.model.SectionId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

class DuljahDataRepository(private val context: Context) {

    private val loadMutex = Mutex()
    private var cachedItems: Map<SectionId, List<DhikrItem>>? = null

    val sections: List<DhikrSection> = listOf(
        DhikrSection(
            id = SectionId.MORNING,
            title = "الغدوة",
            subtitle = "أذكار الصباح",
            group = SectionGroup.CORE_TIMES,
            itemCountLabel = "٢٤ ذكرًا مرتبًا",
        ),
        DhikrSection(
            id = SectionId.EVENING,
            title = "الروحة",
            subtitle = "أذكار المساء",
            group = SectionGroup.CORE_TIMES,
            itemCountLabel = "٢٢ ذكرًا مرتبًا",
        ),
        DhikrSection(
            id = SectionId.NIGHT,
            title = "الدلجة",
            subtitle = "ورد السحر · للشيخ مصطفى البكري الصديقي",
            group = SectionGroup.CORE_TIMES,
            itemCountLabel = "ورد السحر التفاعلي · ١٧ عدّادًا",
        ),
        DhikrSection(
            id = SectionId.DAILY,
            title = "زاد اليوم",
            subtitle = "ذكرٌ على مهل",
            group = SectionGroup.CORE_TIMES,
            itemCountLabel = "٥ أوراد تسبيح",
        ),
        DhikrSection(
            id = SectionId.SAMMANI_WIRD,
            title = "الورد السماني",
            subtitle = "راتب السعادة وصلاة النقطة والقصيدة الرائية",
            group = SectionGroup.SPECIAL_AWRAD,
            itemCountLabel = "٣ أقسام · ١٠ عدّادات تفاعلية",
        ),
        DhikrSection(
            id = SectionId.SIR_AL_ASRAR,
            title = "ورد سر الأسرار",
            subtitle = "ثلاثة نماذج للقراءة: مصوّر وتفاعلي ونص كامل",
            group = SectionGroup.SPECIAL_AWRAD,
            itemCountLabel = "٣ نماذج قراءة · ١٤٣ صفحة و٢٩ عدادًا",
        ),
        DhikrSection(
            id = SectionId.NIGHT_SUPPLICATIONS,
            title = "أدعية قيام الليل",
            subtitle = "مناجاة وأدعية مختارة للقيام",
            group = SectionGroup.SPECIAL_AWRAD,
            itemCountLabel = "مناجاة وأدعية مختارة",
        ),
        DhikrSection(
            id = SectionId.OPENING_MORNING,
            title = "أذكار استفتاحية الصباح",
            subtitle = "دعاء البسملة وأذكار افتتاح اليوم",
            group = SectionGroup.SPECIAL_AWRAD,
            itemCountLabel = "٧ فقرات · عدّاد تفاعلي",
        ),
        DhikrSection(
            id = SectionId.SUPPLICATIONS,
            title = "أدعية الصباح والمساء",
            subtitle = "دعاء قبل طلوع الشمس وقبل غروبها",
            group = SectionGroup.SPECIAL_AWRAD,
            itemCountLabel = "دعاء تفاعلي · ٤ عدّادات",
        ),
    )

    fun getSection(sectionId: SectionId): DhikrSection =
        sections.firstOrNull { it.id == sectionId } ?: sections.first()

    suspend fun getItems(sectionId: SectionId): List<DhikrItem> {
        val map = ensureLoaded()
        return map[sectionId].orEmpty()
    }

    private suspend fun ensureLoaded(): Map<SectionId, List<DhikrItem>> {
        cachedItems?.let { return it }
        return loadMutex.withLock {
            cachedItems?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val rawJson = context.resources.openRawResource(R.raw.adhkar_data)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val jsonArray = JSONArray(rawJson)
                val grouped = LinkedHashMap<SectionId, MutableList<DhikrItem>>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val section = SectionId.fromKey(obj.getString("section"))
                    val item = DhikrItem(
                        id = obj.getString("id"),
                        section = section,
                        title = obj.getString("title"),
                        text = obj.getString("text"),
                        count = obj.getInt("count"),
                        virtue = obj.getString("virtue"),
                    )
                    grouped.getOrPut(section) { mutableListOf() }.add(item)
                }

                val sirText = context.resources.openRawResource(R.raw.sir_al_asrar)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                grouped[SectionId.SIR_AL_ASRAR] = mutableListOf(
                    DhikrItem(
                        id = "sir-al-asrar-1",
                        section = SectionId.SIR_AL_ASRAR,
                        title = "ورد سر الأسرار",
                        text = sirText,
                        count = 1,
                        virtue = "ورد يومي متكامل من الصلاة على النبي المختار والصلوات الطيبية.",
                    )
                )
                grouped
            }
            cachedItems = loaded
            loaded
        }
    }

    companion object {
        private val TASHKEEL_REGEX =
            Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED]")

        fun formatText(text: String, showTashkeel: Boolean): String {
            return if (showTashkeel) text else TASHKEEL_REGEX.replace(text, "")
        }
    }
}
