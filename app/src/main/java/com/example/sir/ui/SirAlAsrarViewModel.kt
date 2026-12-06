package com.example.sir.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DuljahPreferencesRepository
import com.example.data.notes.DuljahDatabase
import com.example.sir.data.SirAlAsrarBookRepository
import com.example.sir.data.SirBookmarkRepository
import com.example.sir.model.SirBookStatus
import com.example.sir.model.SirBookmark
import com.example.sir.model.SirChapterEntry
import com.example.sir.model.SirReadingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SirAlAsrarViewModel(application: Application) : AndroidViewModel(application) {
    private val bookRepository = SirAlAsrarBookRepository(application)
    private val prefsRepository = DuljahPreferencesRepository(application)
    private val bookmarkRepository = SirBookmarkRepository(
        DuljahDatabase.getInstance(application).sirBookmarkDao()
    )

    private val _bookStatus = MutableStateFlow<SirBookStatus>(SirBookStatus.Loading)
    val bookStatus: StateFlow<SirBookStatus> = _bookStatus.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _readingMode = MutableStateFlow(SirReadingMode.IMAGE)
    val readingMode: StateFlow<SirReadingMode> = _readingMode.asStateFlow()

    val lastSavedPage: StateFlow<Int> = prefsRepository.sirLastPageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 1)

    val lastSavedChapterName: StateFlow<String?> = lastSavedPage
        .map { page -> bookRepository.chapterForPage(page).title }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val currentChapter: StateFlow<SirChapterEntry> = _currentPage
        .map { page -> bookRepository.chapterForPage(page) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), bookRepository.chapters.first())

    val bookmarks: StateFlow<List<SirBookmark>> = bookmarkRepository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val saved = prefsRepository.sirLastPageFlow.first()
            _currentPage.value = saved
            refreshBook()
        }
    }

    fun refreshBook() {
        viewModelScope.launch {
            _bookStatus.value = SirBookStatus.Loading
            val status = bookRepository.initialize()
            _bookStatus.value = status
            if (status is SirBookStatus.Ready) {
                _currentPage.value = _currentPage.value.coerceIn(1, status.totalPages)
            }
        }
    }

    fun onPageSelected(pageNumber: Int) {
        val total = (bookStatus.value as? SirBookStatus.Ready)?.totalPages ?: SirAlAsrarBookRepository.DEFAULT_TOTAL_PAGES
        val clamped = pageNumber.coerceIn(1, total)
        if (_currentPage.value != clamped) {
            _currentPage.value = clamped
        }
        viewModelScope.launch {
            prefsRepository.saveSirLastPage(clamped)
            // Prefetch adjacent pages for smooth swiping
            if (clamped + 1 <= total) {
                launch { bookRepository.renderPage(clamped + 1, 1200) }
            }
            if (clamped - 1 >= 1) {
                launch { bookRepository.renderPage(clamped - 1, 1200) }
            }
        }
    }

    suspend fun loadPageBitmap(pageNumber: Int, targetWidthPx: Int): Result<Bitmap> {
        return bookRepository.renderPage(pageNumber, targetWidthPx)
    }

    fun jumpToPage(pageNumber: Int) {
        onPageSelected(pageNumber)
    }

    fun openChapter(chapter: SirChapterEntry) {
        onPageSelected(chapter.startPage)
    }

    fun restoreLastSavedPage() {
        onPageSelected(lastSavedPage.value)
    }

    fun openBookmark(bookmark: SirBookmark) {
        onPageSelected(bookmark.pageNumber)
    }

    fun toggleBookmark(pageNumber: Int) {
        viewModelScope.launch {
            val existing = bookmarks.value.any { it.pageNumber == pageNumber }
            if (existing) {
                bookmarkRepository.removeByPage(pageNumber)
            } else {
                val chapterTitle = bookRepository.chapterForPage(pageNumber).title
                bookmarkRepository.addBookmark(pageNumber, chapterTitle)
            }
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            bookmarkRepository.deleteBookmark(id)
        }
    }

    fun setReadingMode(mode: SirReadingMode) {
        _readingMode.value = mode
    }

    override fun onCleared() {
        super.onCleared()
        bookRepository.close()
    }
}
