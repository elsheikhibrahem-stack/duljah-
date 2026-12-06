package com.example.sir.model

data class SirChapterEntry(
    val number: Int,
    val title: String,
    val subtitle: String,
    val startPage: Int,
    val printedLabel: String,
)

data class SirBookmark(
    val id: Long = 0,
    val pageNumber: Int,
    val chapterTitle: String?,
    val createdAt: Long,
)

sealed interface SirBookStatus {
    data object Loading : SirBookStatus
    data class Ready(
        val totalPages: Int,
        val chapters: List<SirChapterEntry>,
    ) : SirBookStatus
    data class Error(val message: String) : SirBookStatus
}

enum class SirReadingMode(val label: String) {
    IMAGE("مصوّر"),
    INTERACTIVE("تفاعلي"),
    TEXT("نص"),
}

