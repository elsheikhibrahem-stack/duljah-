package com.example.prayer

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object CitySearchEngine {

    private val COMMON_ARABIC_CITY_ALIASES: Map<String, List<String>> = mapOf(
        "Makkah" to listOf("مكة", "مكة المكرمة", "مكه"),
        "Madinah" to listOf("المدينة", "المدينة المنورة", "المدينه"),
        "Riyadh" to listOf("الرياض"),
        "Jeddah" to listOf("جدة", "جده"),
        "Dammam" to listOf("الدمام"),
        "Cairo" to listOf("القاهرة", "القاهره", "مصر"),
        "Alexandria" to listOf("الاسكندرية", "الاسكندريه"),
        "Amman" to listOf("عمان"),
        "Jerusalem" to listOf("القدس"),
        "Damascus" to listOf("دمشق", "الشام"),
        "Baghdad" to listOf("بغداد"),
        "Dubai" to listOf("دبي"),
        "Abu Dhabi" to listOf("ابوظبي", "ابو ظبي"),
        "Doha" to listOf("الدوحة", "الدوحه"),
        "Kuwait City" to listOf("الكويت", "مدينة الكويت"),
        "Manama" to listOf("المنامة", "المنامه"),
        "Muscat" to listOf("مسقط"),
        "Sanaa" to listOf("صنعاء"),
        "Khartoum" to listOf("الخرطوم"),
        "Rabat" to listOf("الرباط"),
        "Casablanca" to listOf("الدار البيضاء", "كازابلانكا"),
        "Algiers" to listOf("الجزائر"),
        "Tunis" to listOf("تونس"),
        "Tripoli" to listOf("طرابلس"),
        "Istanbul" to listOf("اسطنبول", "إسطنبول"),
        "Kuala Lumpur" to listOf("كوالالمبور"),
        "Jakarta" to listOf("جاكرتا"),
        "London" to listOf("لندن"),
        "Paris" to listOf("باريس"),
        "Berlin" to listOf("برلين"),
        "New York City" to listOf("نيويورك"),
        "Toronto" to listOf("تورنتو"),
    )

    private val FEATURED_ENGLISH_ORDER = listOf(
        "Makkah", "Madinah", "Riyadh", "Jeddah", "Cairo", "Alexandria",
        "Amman", "Jerusalem", "Damascus", "Baghdad", "Dubai", "Abu Dhabi",
        "Doha", "Kuwait City", "Manama", "Muscat", "Sanaa", "Khartoum",
        "Rabat", "Casablanca", "Algiers", "Tunis", "Tripoli", "Istanbul",
        "Kuala Lumpur", "Jakarta", "London", "Paris", "New York City",
    )

    fun parseCitiesJson(inputStream: InputStream): List<CityRecord> {
        val rawText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseCitiesJsonText(rawText)
    }

    /**
     * Pure-Kotlin parser for JSON array of flat city objects:
     * [{"n":"...","a":"...","c":"...","lat":...,"lng":...,"tz":"..."}, ...]
     */
    fun parseCitiesJsonText(rawText: String): List<CityRecord> {
        val result = ArrayList<CityRecord>(6000)
        val n = rawText.length
        var i = 0

        fun skipWs() {
            while (i < n && rawText[i].isWhitespace()) i++
        }

        fun readJsonString(): String {
            if (i >= n || rawText[i] != '"') return ""
            i++ // skip opening quote
            val sb = StringBuilder()
            while (i < n) {
                val ch = rawText[i++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= n) break
                        when (val esc = rawText[i++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 <= n) {
                                    val hex = rawText.substring(i, i + 4)
                                    val code = hex.toIntOrNull(16)
                                    if (code != null) {
                                        sb.append(code.toChar())
                                    }
                                    i += 4
                                }
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            return sb.toString()
        }

        fun readJsonToken(): String {
            val start = i
            while (i < n) {
                val ch = rawText[i]
                if (ch == ',' || ch == '}' || ch == ']' || ch.isWhitespace()) break
                i++
            }
            return rawText.substring(start, i)
        }

        skipWs()
        if (i >= n || rawText[i] != '[') return result
        i++ // skip '['

        while (i < n) {
            skipWs()
            if (i >= n) break
            if (rawText[i] == ']') break
            if (rawText[i] == ',') {
                i++
                continue
            }
            if (rawText[i] != '{') {
                i++
                continue
            }
            i++ // skip '{'

            var nameEn = ""
            var rawAr = ""
            var countryCode = ""
            var lat = Double.NaN
            var lng = Double.NaN
            var tz = ""

            while (i < n) {
                skipWs()
                if (i >= n) break
                if (rawText[i] == '}') {
                    i++
                    break
                }
                if (rawText[i] == ',') {
                    i++
                    continue
                }
                if (rawText[i] != '"') {
                    i++
                    continue
                }
                val key = readJsonString()
                skipWs()
                if (i < n && rawText[i] == ':') i++
                skipWs()
                if (i >= n) break

                when {
                    rawText[i] == '"' -> {
                        val value = readJsonString()
                        when (key) {
                            "n" -> nameEn = value.trim()
                            "a" -> rawAr = value.trim()
                            "c" -> countryCode = value.trim().uppercase()
                            "tz" -> tz = value.trim()
                        }
                    }
                    else -> {
                        val numStr = readJsonToken()
                        when (key) {
                            "lat" -> lat = numStr.toDoubleOrNull() ?: Double.NaN
                            "lng" -> lng = numStr.toDoubleOrNull() ?: Double.NaN
                        }
                    }
                }
            }

            if (nameEn.isNotEmpty() && !lat.isNaN() && !lng.isNaN() && tz.isNotEmpty()) {
                val aliasAr = COMMON_ARABIC_CITY_ALIASES[nameEn]?.firstOrNull()
                val nameAr = when {
                    rawAr.isNotEmpty() && aliasAr != null && shouldPreferCuratedArabic(nameEn, rawAr) -> aliasAr
                    rawAr.isNotEmpty() -> rawAr
                    aliasAr != null -> aliasAr
                    else -> ""
                }
                result.add(
                    CityRecord(
                        nameEn = nameEn,
                        nameAr = nameAr,
                        countryCode = countryCode,
                        latitude = lat,
                        longitude = lng,
                        timeZoneId = tz,
                    )
                )
            }
        }
        return result
    }

    private fun shouldPreferCuratedArabic(nameEn: String, rawAr: String): Boolean {
        return when (nameEn) {
            "Makkah", "Madinah", "Amman", "Tripoli", "London", "Dubai",
            "Istanbul", "Alexandria", "Casablanca", "Khartoum", "Algiers", "Damascus" -> true
            else -> rawAr.any { it in listOf('ئ', 'ۆ', 'ۇ', 'ې', 'ێ', 'گ', 'چ', 'پ', 'ژ', 'ھ', 'ک', 'ی') }
        }
    }

    fun normalizeForSearch(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.trim().lowercase()) {
            when (ch) {
                '\u0640' -> Unit // Tatweel
                in '\u064B'..'\u065F', '\u0670', in '\u06D6'..'\u06ED' -> Unit // Tashkeel
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى', 'ی', 'ێ' -> sb.append('ي')
                'ة', 'ھ', 'ە' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                'ک' -> sb.append('ك')
                'گ' -> sb.append('ج')
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    fun search(
        cities: List<CityRecord>,
        query: String,
        limit: Int = 80,
    ): List<CityRecord> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            val rankMap = FEATURED_ENGLISH_ORDER.withIndex().associate { (idx, name) -> name to idx }
            val featured = cities
                .filter { rankMap.containsKey(it.nameEn) }
                .sortedBy { rankMap[it.nameEn] ?: Int.MAX_VALUE }
            val rest = cities.filterNot { rankMap.containsKey(it.nameEn) }.take((limit - featured.size).coerceAtLeast(0))
            return (featured + rest).take(limit)
        }

        val normQuery = normalizeForSearch(trimmed)
        val lowerQuery = trimmed.lowercase()

        val scored = ArrayList<Pair<Int, CityRecord>>()
        for (city in cities) {
            val enLower = city.nameEn.lowercase()
            val normAr = normalizeForSearch(city.nameAr)
            val aliases = COMMON_ARABIC_CITY_ALIASES[city.nameEn].orEmpty()
                .map { normalizeForSearch(it) }
            val ccLower = city.countryCode.lowercase()

            val score = when {
                enLower == lowerQuery || normAr == normQuery || aliases.any { it == normQuery } -> 0
                enLower.startsWith(lowerQuery) || normAr.startsWith(normQuery) || aliases.any { it.startsWith(normQuery) } -> 1
                enLower.contains(lowerQuery) || normAr.contains(normQuery) || aliases.any { it.contains(normQuery) } -> 2
                ccLower == lowerQuery || city.timeZoneId.lowercase().contains(lowerQuery) -> 3
                else -> -1
            }
            if (score >= 0) {
                scored.add(score to city)
            }
        }

        return scored
            .sortedBy { it.first }
            .take(limit)
            .map { it.second }
    }

    fun findNearestCity(
        cities: List<CityRecord>,
        latitude: Double,
        longitude: Double,
        maxDistanceKm: Double = Double.MAX_VALUE,
    ): Pair<CityRecord, Double>? {
        var best: CityRecord? = null
        var bestDist = Double.MAX_VALUE
        for (city in cities) {
            val d = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (d < bestDist) {
                bestDist = d
                best = city
            }
        }
        return if (best != null && bestDist <= maxDistanceKm) best to bestDist else null
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

class CityRepository(private val context: Context) {
    private val mutex = Mutex()
    @Volatile
    private var cachedCities: List<CityRecord>? = null

    suspend fun loadAllCities(): List<CityRecord> {
        cachedCities?.let { return it }
        return mutex.withLock {
            cachedCities?.let { return it }
            val loaded = withContext(Dispatchers.IO) {
                context.assets.open("data/cities.json").use { stream ->
                    CitySearchEngine.parseCitiesJson(stream)
                }
            }
            cachedCities = loaded
            loaded
        }
    }

    suspend fun searchCities(query: String, limit: Int = 80): List<CityRecord> {
        val all = loadAllCities()
        return withContext(Dispatchers.Default) {
            CitySearchEngine.search(all, query, limit)
        }
    }

    suspend fun findNearestCity(
        latitude: Double,
        longitude: Double,
        maxDistanceKm: Double = 250.0,
    ): CityRecord? {
        val all = loadAllCities()
        return withContext(Dispatchers.Default) {
            CitySearchEngine.findNearestCity(all, latitude, longitude, maxDistanceKm)?.first
        }
    }

    suspend fun loadLicenseText(): String = withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open("data/CITIES_LICENSE.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault(
            "GeoNames cities dataset — Creative Commons Attribution 4.0 (CC BY 4.0)."
        )
    }
}
