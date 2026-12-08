package com.example.mushaf.model

data class SurahIndexEntry(
    val number: Int,
    val nameArabic: String,
    val ayahCount: Int,
    val revelationType: String,
    val startPage: Int? = null,
)

data class AyahPageKey(
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
)

data class QuranVerse(
    val surahNumber: Int,
    val ayahNumber: Int,
    val textUthmani: String,
    val textClean: String,
    val textCleanAlef: String,
    val pageNumber: Int? = null,
)

data class QuranSearchResult(
    val surahNumber: Int,
    val surahNameArabic: String,
    val ayahNumber: Int,
    val pageNumber: Int?,
    val textUthmani: String,
    val matchStartIndex: Int = -1,
    val matchLength: Int = 0,
)

data class MushafBookmark(
    val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int? = null,
    val surahName: String? = null,
    val createdAt: Long,
)

data class MushafLastPosition(
    val pageNumber: Int = 1,
    val surahNumber: Int = 1,
    val ayahNumber: Int = 1,
)

data class RecitationBookmark(
    val surahNumber: Int = 0,
    val ayahNumber: Int = 0,
    val pageNumber: Int = 1,
    val surahName: String? = null,
    val xPercent: Float? = null,
    val yPercent: Float? = null,
    val updatedAt: Long = 0L,
) {
    val hasImageCoordinates: Boolean
        get() = pageNumber >= 1 &&
            xPercent != null &&
            yPercent != null &&
            xPercent in 0f..1f &&
            yPercent in 0f..1f

    val isSet: Boolean
        get() = hasImageCoordinates || (surahNumber in 1..114 && ayahNumber >= 1)
}

data class MushafEditionManifest(
    val editionId: String,
    val editionName: String,
    val totalPages: Int,
    val pageImageExtension: String,
    val pageFilenameDigits: Int,
    val source: String,
    val license: String,
    val licenseVerified: Boolean,
)

data class AssetFileCheck(
    val path: String,
    val label: String,
    val exists: Boolean,
    val details: String,
)

sealed interface MushafAssetStatus {
    data object Loading : MushafAssetStatus

    data class Ready(
        val manifest: MushafEditionManifest,
        val surahs: List<SurahIndexEntry>,
        val hasPageImages: Boolean,
        val pageImageExtension: String,
        val pageFilenameDigits: Int,
        val totalPages: Int,
        val ayahCount: Int,
        val attributionSource: String,
        val attributionUrl: String,
        val checks: List<AssetFileCheck>,
    ) : MushafAssetStatus

    data class MissingOrInvalid(
        val summaryMessage: String,
        val checks: List<AssetFileCheck>,
    ) : MushafAssetStatus
}
