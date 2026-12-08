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
import com.example.mushaf.model.RecitationBookmark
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

data class ScrollToAyahRequest(
    val surahNumber: Int,
    val ayahNumber: Int,
    val smooth: Boolean = false,
)

data class ScrollToPageRequest(
    val pageNumber: Int,
    val pulseBookmark: Boolean = false,
    val seq: Long = 0L,
)

data class RecitationBookmarkNotice(
    val message: String,
    val seq: Long,
)

internal fun resolveRecitationBookmarkActionMessage(
    previous: RecitationBookmark,
    targetSurahNumber: Int,
    targetAyahNumber: Int,
): String = when {
    !previous.isSet -> "تم وضع علامة التلاوة على هذه الآية"
    previous.surahNumber == targetSurahNumber && previous.ayahNumber == targetAyahNumber ->
        "علامة التلاوة محفوظة على هذه الآية"
    else -> "تم نقل علامة التلاوة إلى هذه الآية"
}

internal fun resolveImageBookmarkActionMessage(previous: RecitationBookmark): String =
    if (previous.isSet) "تم نقل علامة التلاوة" else "تم وضع علامة التلاوة"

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

    private val _scrollToAyahRequest = MutableStateFlow<ScrollToAyahRequest?>(null)
    val scrollToAyahRequest: StateFlow<ScrollToAyahRequest?> = _scrollToAyahRequest.asStateFlow()

    private val _scrollToPageRequest = MutableStateFlow<ScrollToPageRequest?>(null)
    val scrollToPageRequest: StateFlow<ScrollToPageRequest?> = _scrollToPageRequest.asStateFlow()

    private val _bookmarkPulseSignal = MutableStateFlow(0)
    val bookmarkPulseSignal: StateFlow<Int> = _bookmarkPulseSignal.asStateFlow()

    private val _recitationNotice = MutableStateFlow<RecitationBookmarkNotice?>(null)
    val recitationNotice: StateFlow<RecitationBookmarkNotice?> = _recitationNotice.asStateFlow()
    private var noticeSeq = 0L
    private var pageScrollSeq = 0L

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

    val recitationBookmark: StateFlow<RecitationBookmark> = prefsRepository.recitationBookmarkFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecitationBookmark())

    val recitationBookmarkSurahName: StateFlow<String?> = recitationBookmark
        .map { bm ->
            if (!bm.isSet) null
            else bm.surahName ?: mushafRepository.getSurah(bm.surahNumber)?.nameArabic
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val currentSurah: StateFlow<SurahIndexEntry?> = _currentSurahNumber
        .map { surah -> mushafRepository.getSurah(surah) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val bookmarks: StateFlow<List<MushafBookmark>> = bookmarkRepository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var searchJob: Job? = null
    private var versesLoadJob: Job? = null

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
        versesLoadJob?.cancel()
        versesLoadJob = viewModelScope.launch {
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
        _scrollToAyahRequest.value = ScrollToAyahRequest(surah.number, 1, smooth = false)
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
        _scrollToAyahRequest.value = ScrollToAyahRequest(result.surahNumber, result.ayahNumber, smooth = true)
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
        _scrollToAyahRequest.value = ScrollToAyahRequest(bookmark.surahNumber, bookmark.ayahNumber, smooth = true)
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
        _scrollToAyahRequest.value = ScrollToAyahRequest(last.surahNumber, last.ayahNumber, smooth = true)
        loadSurahVerses(last.surahNumber)
    }

    fun setRecitationBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        pageNumber: Int? = null,
    ) {
        val previous = recitationBookmark.value
        val resolvedPage = pageNumber ?: mushafRepository.pageForAyah(surahNumber, ayahNumber)
        val surahName = mushafRepository.getSurah(surahNumber)?.nameArabic
        val message = resolveRecitationBookmarkActionMessage(previous, surahNumber, ayahNumber)
        noticeSeq += 1
        val seq = noticeSeq
        _recitationNotice.value = RecitationBookmarkNotice(message = message, seq = seq)

        viewModelScope.launch {
            prefsRepository.saveRecitationBookmark(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                pageNumber = resolvedPage,
                surahName = surahName,
            )
        }
    }

    fun setImageRecitationBookmark(
        pageNumber: Int,
        xPercent: Float,
        yPercent: Float,
    ) {
        val totalPages = (assetStatus.value as? MushafAssetStatus.Ready)?.totalPages ?: 604
        val clampedPage = pageNumber.coerceIn(1, totalPages)
        val clampedX = xPercent.coerceIn(0.02f, 0.98f)
        val clampedY = yPercent.coerceIn(0.02f, 0.98f)
        val previous = recitationBookmark.value
        val (surahNum, ayahNum) = mushafRepository.firstAyahOnPage(clampedPage)
        val surahName = mushafRepository.getSurah(surahNum)?.nameArabic
        val message = resolveImageBookmarkActionMessage(previous)
        noticeSeq += 1
        _recitationNotice.value = RecitationBookmarkNotice(message = message, seq = noticeSeq)

        viewModelScope.launch {
            prefsRepository.saveRecitationBookmark(
                surahNumber = surahNum,
                ayahNumber = ayahNum,
                pageNumber = clampedPage,
                surahName = surahName,
                xPercent = clampedX,
                yPercent = clampedY,
            )
        }
    }

    fun clearRecitationBookmark() {
        noticeSeq += 1
        _recitationNotice.value = RecitationBookmarkNotice(
            message = "تمت إزالة علامة التلاوة",
            seq = noticeSeq,
        )
        viewModelScope.launch {
            prefsRepository.clearRecitationBookmark()
        }
    }

    fun resumeRecitationBookmark() {
        viewModelScope.launch {
            val saved = prefsRepository.recitationBookmarkFlow.first()
            if (!saved.isSet) return@launch
            val totalPages = (assetStatus.value as? MushafAssetStatus.Ready)?.totalPages ?: 604
            val targetPage = saved.pageNumber.coerceIn(1, totalPages)
            val (fallbackSurah, fallbackAyah) = mushafRepository.firstAyahOnPage(targetPage)
            val targetSurah = if (saved.surahNumber in 1..114) saved.surahNumber else fallbackSurah
            val targetAyah = if (saved.ayahNumber >= 1) saved.ayahNumber else fallbackAyah

            if (saved.hasImageCoordinates) {
                _preferImageMode.value = true
                _currentPage.value = targetPage
                _currentSurahNumber.value = targetSurah
                _currentAyahNumber.value = targetAyah
                _highlightedAyah.value = null
                if (_currentSurahVerses.value.firstOrNull()?.surahNumber != targetSurah) {
                    loadSurahVerses(targetSurah)
                }
                _bookmarkPulseSignal.value += 1
                pageScrollSeq += 1
                _scrollToPageRequest.value = ScrollToPageRequest(
                    pageNumber = targetPage,
                    pulseBookmark = true,
                    seq = pageScrollSeq,
                )
                prefsRepository.saveMushafLastPosition(targetPage, targetSurah, targetAyah)
            } else {
                _preferImageMode.value = false
                _currentPage.value = targetPage
                _currentSurahNumber.value = targetSurah
                _currentAyahNumber.value = targetAyah
                _highlightedAyah.value = targetAyah
                if (_currentSurahVerses.value.firstOrNull()?.surahNumber != targetSurah) {
                    loadSurahVerses(targetSurah)
                }
                _scrollToAyahRequest.value = ScrollToAyahRequest(
                    surahNumber = targetSurah,
                    ayahNumber = targetAyah,
                    smooth = true,
                )
                prefsRepository.saveMushafLastPosition(targetPage, targetSurah, targetAyah)
            }
        }
    }

    fun consumeRecitationNotice() {
        _recitationNotice.value = null
    }

    fun consumeScrollRequest() {
        _scrollToAyahRequest.value = null
    }

    fun consumeScrollToPageRequest() {
        _scrollToPageRequest.value = null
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
