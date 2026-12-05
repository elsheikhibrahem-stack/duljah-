package com.example.mushaf.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DuljahPreferencesRepository
import com.example.data.notes.DuljahDatabase
import com.example.mushaf.data.MushafBookmarkRepository
import com.example.mushaf.data.MushafRepository
import com.example.mushaf.model.MushafAssetStatus
import com.example.mushaf.model.MushafBookmark
import com.example.mushaf.model.MushafLastPosition
import com.example.mushaf.model.QuranSearchResult
import com.example.mushaf.model.QuranVerse
import com.example.mushaf.model.SurahIndexEntry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<QuranSearchResult> = emptyList(),
    val hasSearched: Boolean = false,
)

class MushafViewModel(application: Application) : AndroidViewModel(application) {
    private val mushafRepository = MushafRepository(application)
    private val prefsRepository = DuljahPreferencesRepository(application)
    private val bookmarkRepository = MushafBookmarkRepository(
        DuljahDatabase.getInstance(application).mushafBookmarkDao()
    )

    private val _assetStatus = MutableStateFlow<MushafAssetStatus>(MushafAssetStatus.Loading)
    val assetStatus: StateFlow<MushafAssetStatus> = _assetStatus.asStateFlow()

    private val _currentSurahNumber = MutableStateFlow(1)
    val currentSurahNumber: StateFlow<Int> = _currentSurahNumber.asStateFlow()

    private val _currentAyahNumber = MutableStateFlow(1)
    val currentAyahNumber: StateFlow<Int> = _currentAyahNumber.asStateFlow()

    private val _highlightedAyah = MutableStateFlow<Int?>(null)
    val highlightedAyah: StateFlow<Int?> = _highlightedAyah.asStateFlow()

    private val _scrollToAyahRequest = MutableStateFlow<Pair<Int, Int>?>(null)
    val scrollToAyahRequest: StateFlow<Pair<Int, Int>?> = _scrollToAyahRequest.asStateFlow()

    private val _currentSurahVerses = MutableStateFlow<List<QuranVerse>>(emptyList())
    val currentSurahVerses: StateFlow<List<QuranVerse>> = _currentSurahVerses.asStateFlow()

    private val _isLoadingVerses = MutableStateFlow(false)
    val isLoadingVerses: StateFlow<Boolean> = _isLoadingVerses.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _preferImageMode = MutableStateFlow(true)
    val preferImageMode: StateFlow<Boolean> = _preferImageMode.asStateFlow()

    private val _readerFontScale = MutableStateFlow(1.0f)
    val readerFontScale: StateFlow<Float> = _readerFontScale.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    val lastSavedPosition: StateFlow<MushafLastPosition> = prefsRepository.mushafLastPositionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MushafLastPosition())

    val lastSavedSurahName: StateFlow<String?> = lastSavedPosition
        .map { pos -> mushafRepository.getSurah(pos.surahNumber)?.nameArabic }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val currentSurah: StateFlow<SurahIndexEntry?> = _currentSurahNumber
        .map { surah -> mushafRepository.getSurah(surah) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val bookmarks: StateFlow<List<MushafBookmark>> = bookmarkRepository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = prefsRepository.mushafLastPositionFlow.first()
            _currentPage.value = saved.pageNumber
            _currentSurahNumber.value = saved.surahNumber
            _currentAyahNumber.value = saved.ayahNumber
            refreshAssets()
        }
    }

    fun refreshAssets() {
        viewModelScope.launch {
            _assetStatus.value = MushafAssetStatus.Loading
            val status = mushafRepository.initialize()
            _assetStatus.value = status
            if (status is MushafAssetStatus.Ready) {
                if (!status.hasPageImages) {
                    _preferImageMode.value = false
                }
                _currentPage.value = _currentPage.value.coerceIn(1, status.totalPages)
                loadSurahVerses(_currentSurahNumber.value)
            }
        }
    }

    private fun loadSurahVerses(surahNumber: Int) {
        viewModelScope.launch {
            _isLoadingVerses.value = true
            _currentSurahVerses.value = mushafRepository.getVersesForSurah(surahNumber)
            _isLoadingVerses.value = false
        }
    }

    suspend fun loadPageBitmap(pageNumber: Int): Result<Bitmap> {
        val status = assetStatus.value as? MushafAssetStatus.Ready
        val ext = status?.pageImageExtension ?: "png"
        val digits = status?.pageFilenameDigits ?: 3
        return mushafRepository.loadPageBitmap(pageNumber, ext, digits)
    }

    fun onPageSelected(pageNumber: Int) {
        val totalPages = (assetStatus.value as? MushafAssetStatus.Ready)?.totalPages ?: 604
        val clamped = pageNumber.coerceIn(1, totalPages)
        if (_currentPage.value != clamped) {
            _currentPage.value = clamped
        }
        val (surahNum, ayahNum) = mushafRepository.firstAyahOnPage(clamped)
        if (_currentSurahNumber.value != surahNum) {
            _currentSurahNumber.value = surahNum
            loadSurahVerses(surahNum)
        }
        _currentAyahNumber.value = ayahNum

        viewModelScope.launch {
            prefsRepository.saveMushafLastPosition(clamped, surahNum, ayahNum)
            val status = assetStatus.value as? MushafAssetStatus.Ready
            if (status?.hasPageImages == true) {
                if (clamped + 1 <= totalPages) {
                    launch { mushafRepository.loadPageBitmap(clamped + 1, status.pageImageExtension, status.pageFilenameDigits) }
                }
                if (clamped - 1 >= 1) {
                    launch { mushafRepository.loadPageBitmap(clamped - 1, status.pageImageExtension, status.pageFilenameDigits) }
                }
            }
        }
    }

    fun openSurah(surah: SurahIndexEntry) {
        val targetPage = surah.startPage ?: mushafRepository.pageForAyah(surah.number, 1)
        _currentSurahNumber.value = surah.number
        _currentAyahNumber.value = 1
        _currentPage.value = targetPage
        _highlightedAyah.value = null
        _scrollToAyahRequest.value = surah.number to 1
        loadSurahVerses(surah.number)
        viewModelScope.launch {
            prefsRepository.saveMushafLastPosition(targetPage, surah.number, 1)
        }
    }

    fun openSearchResult(result: QuranSearchResult) {
        val targetPage = result.pageNumber ?: mushafRepository.pageForAyah(result.surahNumber, result.ayahNumber)
        _currentSurahNumber.value = result.surahNumber
        _currentAyahNumber.value = result.ayahNumber
        _currentPage.value = targetPage
        _highlightedAyah.value = result.ayahNumber
        _scrollToAyahRequest.value = result.surahNumber to result.ayahNumber
        loadSurahVerses(result.surahNumber)
        viewModelScope.launch {
            prefsRepository.saveMushafLastPosition(targetPage, result.surahNumber, result.ayahNumber)
        }
    }

    fun openBookmark(bookmark: MushafBookmark) {
        val targetPage = bookmark.pageNumber ?: mushafRepository.pageForAyah(bookmark.surahNumber, bookmark.ayahNumber)
        _currentSurahNumber.value = bookmark.surahNumber
        _currentAyahNumber.value = bookmark.ayahNumber
        _currentPage.value = targetPage
        _highlightedAyah.value = bookmark.ayahNumber
        _scrollToAyahRequest.value = bookmark.surahNumber to bookmark.ayahNumber
        loadSurahVerses(bookmark.surahNumber)
        viewModelScope.launch {
            prefsRepository.saveMushafLastPosition(targetPage, bookmark.surahNumber, bookmark.ayahNumber)
        }
    }

    fun restoreLastSavedPosition() {
        val last = lastSavedPosition.value
        _currentPage.value = last.pageNumber
        _currentSurahNumber.value = last.surahNumber
        _currentAyahNumber.value = last.ayahNumber
        _highlightedAyah.value = last.ayahNumber
        _scrollToAyahRequest.value = last.surahNumber to last.ayahNumber
        loadSurahVerses(last.surahNumber)
    }

    fun consumeScrollRequest() {
        _scrollToAyahRequest.value = null
    }

    fun onVisibleAyahChanged(ayahNumber: Int) {
        val surahNum = _currentSurahNumber.value
        val page = mushafRepository.pageForAyah(surahNum, ayahNumber)
        _currentAyahNumber.value = ayahNumber
        _currentPage.value = page
        viewModelScope.launch {
            prefsRepository.saveMushafLastPosition(page, surahNum, ayahNumber)
        }
    }

    fun selectPreviousSurah() {
        val prev = (_currentSurahNumber.value - 1).coerceAtLeast(1)
        mushafRepository.getSurah(prev)?.let { openSurah(it) }
    }

    fun selectNextSurah() {
        val next = (_currentSurahNumber.value + 1).coerceAtMost(114)
        mushafRepository.getSurah(next)?.let { openSurah(it) }
    }

    fun toggleCurrentBookmark() {
        toggleAyahBookmark(_currentSurahNumber.value, _currentAyahNumber.value, _currentPage.value)
    }

    fun toggleAyahBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        pageNumber: Int? = mushafRepository.pageForAyah(surahNumber, ayahNumber),
    ) {
        viewModelScope.launch {
            val existing = bookmarks.value.any { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            if (existing) {
                bookmarkRepository.removeByAyah(surahNumber, ayahNumber)
            } else {
                val surahName = mushafRepository.getSurah(surahNumber)?.nameArabic
                bookmarkRepository.addBookmark(surahNumber, ayahNumber, pageNumber, surahName)
            }
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            bookmarkRepository.deleteBookmark(id)
        }
    }

    fun setImageReaderMode(imageMode: Boolean) {
        _preferImageMode.value = imageMode
    }

    fun decreaseReaderFont() {
        _readerFontScale.value = (_readerFontScale.value - 0.1f).coerceIn(0.8f, 1.6f)
    }

    fun increaseReaderFont() {
        _readerFontScale.value = (_readerFontScale.value + 0.1f).coerceIn(0.8f, 1.6f)
    }

    fun updateSearchQuery(query: String) {
        _searchState.value = _searchState.value.copy(query = query)
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchState.value = SearchUiState(query = query)
            return
        }
        searchJob = viewModelScope.launch {
            delay(220)
            executeSearch(query)
        }
    }

    fun submitSearchNow() {
        searchJob?.cancel()
        val query = _searchState.value.query
        if (query.isBlank()) {
            _searchState.value = SearchUiState(query = query)
            return
        }
        searchJob = viewModelScope.launch {
            executeSearch(query)
        }
    }

    private suspend fun executeSearch(query: String) {
        _searchState.value = _searchState.value.copy(isSearching = true)
        val results = mushafRepository.searchVerses(query)
        _searchState.value = _searchState.value.copy(
            isSearching = false,
            results = results,
            hasSearched = true,
        )
    }

    override fun onCleared() {
        super.onCleared()
        mushafRepository.close()
    }
}
