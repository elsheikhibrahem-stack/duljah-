package com.example.midad

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.notes.DuljahDatabase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MidadUiState(
    val activeTab: MidadSectionTab = MidadSectionTab.REFLECTIONS,
    val reflections: List<ReflectionEntry> = emptyList(),
    val filteredReflections: List<ReflectionEntry> = emptyList(),
    val availableTags: List<String> = emptyList(),
    val practices: List<DailyPracticeTracker> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ReflectionCategory? = null,
    val selectedTag: String? = null,
    val archiveFilter: MidadArchiveFilter = MidadArchiveFilter.ACTIVE,
    val viewMode: MidadViewMode = MidadViewMode.LIST,
    val isDarkTheme: Boolean = false,
    val editorDraft: ReflectionEntry? = null,
    val isEditingDraft: Boolean = false,
    val isZenMode: Boolean = false,
    val isSavingDraft: Boolean = false,
) {
    val completedPracticesCount: Int
        get() = practices.count { it.isCompletedToday }

    val overallDailyCompletionFraction: Float
        get() = if (practices.isEmpty()) {
            0f
        } else {
            practices.map { it.progressFraction }.average().toFloat().coerceIn(0f, 1f)
        }
}

class MidadViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DuljahDatabase.getInstance(application)
    private val repository = MidadRepository(
        reflectionDao = db.reflectionDao(),
        practiceDao = db.dailyPracticeDao(),
    )

    private data class MidadFilterAndEditorState(
        val activeTab: MidadSectionTab = MidadSectionTab.REFLECTIONS,
        val searchQuery: String = "",
        val selectedCategory: ReflectionCategory? = null,
        val selectedTag: String? = null,
        val archiveFilter: MidadArchiveFilter = MidadArchiveFilter.ACTIVE,
        val viewMode: MidadViewMode = MidadViewMode.LIST,
        val isDarkTheme: Boolean = false,
        val editorDraft: ReflectionEntry? = null,
        val isEditingDraft: Boolean = false,
        val isZenMode: Boolean = false,
        val isSavingDraft: Boolean = false,
    )

    private val localState = MutableStateFlow(MidadFilterAndEditorState())
    private var autoSaveJob: Job? = null

    val uiState: StateFlow<MidadUiState> = combine(
        repository.reflectionsFlow,
        repository.practicesFlow,
        localState,
    ) { reflections, practices, ui ->
        val filtered = MidadFilterEngine.filterReflections(
            entries = reflections,
            archiveFilter = ui.archiveFilter,
            category = ui.selectedCategory,
            tag = ui.selectedTag,
            query = ui.searchQuery,
        )
        val tags = reflections
            .asSequence()
            .flatMap { it.tags.asSequence() }
            .distinct()
            .sorted()
            .toList()

        MidadUiState(
            activeTab = ui.activeTab,
            reflections = reflections,
            filteredReflections = filtered,
            availableTags = tags,
            practices = practices,
            searchQuery = ui.searchQuery,
            selectedCategory = ui.selectedCategory,
            selectedTag = ui.selectedTag,
            archiveFilter = ui.archiveFilter,
            viewMode = ui.viewMode,
            isDarkTheme = ui.isDarkTheme,
            editorDraft = ui.editorDraft,
            isEditingDraft = ui.isEditingDraft,
            isZenMode = ui.isZenMode,
            isSavingDraft = ui.isSavingDraft,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MidadUiState())

    init {
        viewModelScope.launch {
            repository.ensureDailyRollover()
        }
    }

    fun syncWithAppTheme(appIsDark: Boolean) {
        localState.update { state ->
            if (state.isDarkTheme == appIsDark) state else state.copy(isDarkTheme = appIsDark)
        }
    }

    fun toggleDarkTheme() {
        localState.update { state ->
            state.copy(isDarkTheme = !state.isDarkTheme)
        }
    }

    fun selectTab(tab: MidadSectionTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun setSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ReflectionCategory?) {
        localState.update { state ->
            state.copy(selectedCategory = if (state.selectedCategory == category) null else category)
        }
    }

    fun selectTag(tag: String?) {
        localState.update { state ->
            state.copy(selectedTag = if (state.selectedTag == tag) null else tag)
        }
    }

    fun setArchiveFilter(filter: MidadArchiveFilter) {
        localState.update { it.copy(archiveFilter = filter) }
    }

    fun toggleViewMode() {
        localState.update { state ->
            val next = if (state.viewMode == MidadViewMode.LIST) {
                MidadViewMode.GRID
            } else {
                MidadViewMode.LIST
            }
            state.copy(viewMode = next)
        }
    }

    fun openNewReflectionEditor() {
        val preselectedCategory = localState.value.selectedCategory ?: ReflectionCategory.THOUGHT
        localState.update {
            it.copy(
                editorDraft = ReflectionEntry(category = preselectedCategory),
                isEditingDraft = true,
                isZenMode = false,
            )
        }
    }

    fun openReflectionEditor(entry: ReflectionEntry) {
        localState.update {
            it.copy(
                editorDraft = entry,
                isEditingDraft = false,
                isZenMode = false,
            )
        }
    }

    fun openReflectionZen(entry: ReflectionEntry) {
        localState.update {
            it.copy(
                editorDraft = entry,
                isEditingDraft = false,
                isZenMode = true,
            )
        }
    }

    fun startEditingDraft() {
        localState.update { state ->
            if (state.editorDraft == null) state else state.copy(isEditingDraft = true, isZenMode = false)
        }
    }

    fun finishEditingDraft() {
        val draft = localState.value.editorDraft
        localState.update { it.copy(isEditingDraft = false, isZenMode = false) }
        if (draft != null && (draft.title.isNotBlank() || draft.content.isNotBlank())) {
            scheduleDraftAutoSave(draft)
        }
    }

    fun closeEditor() {
        autoSaveJob?.cancel()
        val draft = localState.value.editorDraft
        localState.update {
            it.copy(
                editorDraft = null,
                isEditingDraft = false,
                isZenMode = false,
                isSavingDraft = false,
            )
        }
        if (draft != null && (draft.title.isNotBlank() || draft.content.isNotBlank())) {
            viewModelScope.launch {
                repository.saveReflection(draft)
            }
        }
    }

    fun updateDraft(transform: (ReflectionEntry) -> ReflectionEntry) {
        var updatedDraft: ReflectionEntry? = null
        localState.update { state ->
            val current = state.editorDraft ?: return@update state
            val next = transform(current)
            updatedDraft = next
            state.copy(editorDraft = next)
        }
        val draftToSave = updatedDraft ?: return
        if (draftToSave.title.isNotBlank() || draftToSave.content.isNotBlank()) {
            scheduleDraftAutoSave(draftToSave)
        }
    }

    fun addDraftTag(rawTag: String) {
        val clean = rawTag.trim()
        if (clean.isEmpty()) return
        updateDraft { entry ->
            if (clean in entry.tags) entry else entry.copy(tags = entry.tags + clean)
        }
    }

    fun removeDraftTag(tag: String) {
        updateDraft { entry ->
            entry.copy(tags = entry.tags.filterNot { it == tag })
        }
    }

    fun saveDraftNow() {
        autoSaveJob?.cancel()
        val draft = localState.value.editorDraft ?: return
        if (draft.title.isBlank() && draft.content.isBlank()) {
            closeEditor()
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isSavingDraft = true) }
            val savedId = repository.saveReflection(draft)
            localState.update { state ->
                val current = state.editorDraft
                state.copy(
                    editorDraft = current?.copy(
                        id = if (current.id == 0L) savedId else current.id,
                        updatedAt = System.currentTimeMillis(),
                    ),
                    isSavingDraft = false,
                )
            }
        }
    }

    fun toggleZenMode() {
        localState.update { it.copy(isZenMode = !it.isZenMode) }
    }

    fun toggleReflectionPinned(entry: ReflectionEntry) {
        val updated = entry.copy(isPinned = !entry.isPinned)
        if (localState.value.editorDraft?.id == entry.id) {
            localState.update { it.copy(editorDraft = updated) }
        }
        viewModelScope.launch {
            repository.saveReflection(updated)
        }
    }

    fun toggleReflectionFavorite(entry: ReflectionEntry) {
        val updated = entry.copy(isFavorite = !entry.isFavorite)
        if (localState.value.editorDraft?.id == entry.id) {
            localState.update { it.copy(editorDraft = updated) }
        }
        viewModelScope.launch {
            repository.saveReflection(updated)
        }
    }

    fun toggleReflectionArchived(entry: ReflectionEntry) {
        val updated = entry.copy(isArchived = !entry.isArchived)
        if (localState.value.editorDraft?.id == entry.id) {
            localState.update { it.copy(editorDraft = updated) }
        }
        viewModelScope.launch {
            repository.saveReflection(updated)
        }
    }

    fun deleteReflection(entryId: Long) {
        if (localState.value.editorDraft?.id == entryId) {
            autoSaveJob?.cancel()
            localState.update { it.copy(editorDraft = null, isEditingDraft = false, isZenMode = false) }
        }
        viewModelScope.launch {
            repository.deleteReflection(entryId)
        }
    }

    // Daily Practice Tracker Actions
    fun refreshPracticeDay() {
        viewModelScope.launch {
            repository.ensureDailyRollover()
        }
    }

    fun addDailyPractice(title: String, targetCount: Int) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || targetCount <= 0) return
        viewModelScope.launch {
            repository.savePractice(
                DailyPracticeTracker(
                    title = cleanTitle,
                    targetCount = targetCount,
                    currentCount = 0,
                    dateKey = MidadFormatting.todayDateKey(),
                    isCompletedToday = false,
                )
            )
        }
    }

    fun updateDailyPractice(tracker: DailyPracticeTracker, newTitle: String, newTarget: Int) {
        val cleanTitle = newTitle.trim()
        if (cleanTitle.isEmpty() || newTarget <= 0) return
        viewModelScope.launch {
            repository.savePractice(
                tracker.copy(
                    title = cleanTitle,
                    targetCount = newTarget,
                    isCompletedToday = tracker.currentCount >= newTarget,
                )
            )
        }
    }

    fun incrementPractice(tracker: DailyPracticeTracker) {
        val nextCount = tracker.currentCount + 1
        viewModelScope.launch {
            repository.savePractice(
                tracker.copy(
                    currentCount = nextCount,
                    dateKey = MidadFormatting.todayDateKey(),
                    isCompletedToday = nextCount >= tracker.targetCount,
                )
            )
        }
    }

    fun decrementPractice(tracker: DailyPracticeTracker) {
        val nextCount = (tracker.currentCount - 1).coerceAtLeast(0)
        viewModelScope.launch {
            repository.savePractice(
                tracker.copy(
                    currentCount = nextCount,
                    dateKey = MidadFormatting.todayDateKey(),
                    isCompletedToday = nextCount >= tracker.targetCount,
                )
            )
        }
    }

    fun resetPractice(tracker: DailyPracticeTracker) {
        viewModelScope.launch {
            repository.savePractice(
                tracker.copy(
                    currentCount = 0,
                    dateKey = MidadFormatting.todayDateKey(),
                    isCompletedToday = false,
                )
            )
        }
    }

    fun deletePractice(trackerId: Long) {
        viewModelScope.launch {
            repository.deletePractice(trackerId)
        }
    }

    private fun scheduleDraftAutoSave(draft: ReflectionEntry) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            localState.update { it.copy(isSavingDraft = true) }
            delay(400L)
            val savedId = repository.saveReflection(draft)
            localState.update { state ->
                val current = state.editorDraft
                if (current != null && current.id == 0L) {
                    state.copy(editorDraft = current.copy(id = savedId), isSavingDraft = false)
                } else {
                    state.copy(isSavingDraft = false)
                }
            }
        }
    }
}

object MidadFilterEngine {
    fun filterReflections(
        entries: List<ReflectionEntry>,
        archiveFilter: MidadArchiveFilter,
        category: ReflectionCategory?,
        tag: String?,
        query: String,
    ): List<ReflectionEntry> {
        val trimmedQuery = query.trim()
        return entries.filter { entry ->
            val archiveMatch = when (archiveFilter) {
                MidadArchiveFilter.ACTIVE -> !entry.isArchived
                MidadArchiveFilter.FAVORITES -> entry.isFavorite && !entry.isArchived
                MidadArchiveFilter.ARCHIVED -> entry.isArchived
            }
            val categoryMatch = category == null || entry.category == category
            val tagMatch = tag == null || tag in entry.tags
            val queryMatch = if (trimmedQuery.isEmpty()) {
                true
            } else {
                entry.title.contains(trimmedQuery, ignoreCase = true) ||
                    entry.content.contains(trimmedQuery, ignoreCase = true) ||
                    entry.tags.any { it.contains(trimmedQuery, ignoreCase = true) } ||
                    entry.category.label.contains(trimmedQuery, ignoreCase = true)
            }
            archiveMatch && categoryMatch && tagMatch && queryMatch
        }
    }
}
