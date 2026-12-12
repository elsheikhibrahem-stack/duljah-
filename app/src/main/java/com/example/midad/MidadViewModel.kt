package com.example.midad

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.notes.DuljahDatabase
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class MidadUiState(
    val activeTab: MidadSectionTab = MidadSectionTab.THOUGHTS,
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

internal class MidadDraftSaveCoordinator(
    private val save: suspend (ReflectionEntry) -> Long,
) {
    data class Session internal constructor(val id: Long)

    private data class SessionState(
        val session: Session,
        var revision: Long = 0L,
        var active: Boolean = true,
        var terminalSaveStarted: Boolean = false,
        var persistedId: Long? = null,
        var persistedCreatedAt: Long? = null,
    )

    private val writeMutex = Mutex()
    private val sessions = mutableMapOf<Long, SessionState>()
    private var nextSessionId = 0L

    @Synchronized
    fun beginSession(): Session {
        sessions.values.forEach { it.active = false }
        val session = Session(++nextSessionId)
        sessions[session.id] = SessionState(session)
        return session
    }

    @Synchronized
    fun nextRevision(session: Session): Long {
        val state = sessions[session.id] ?: return 0L
        if (!state.active) return state.revision
        state.revision += 1L
        return state.revision
    }

    @Synchronized
    fun close(session: Session) {
        sessions[session.id]?.active = false
    }

    suspend fun save(session: Session, revision: Long, draft: ReflectionEntry, terminal: Boolean): Long? =
        writeMutex.withLock {
            val state = synchronized(this@MidadDraftSaveCoordinator) { sessions[session.id] }
                ?: return@withLock null
            synchronized(this@MidadDraftSaveCoordinator) {
                val eligible = if (terminal) {
                    !state.terminalSaveStarted
                } else {
                    state.active && state.revision == revision
                }
                if (!eligible) return@withLock null
                if (terminal) state.terminalSaveStarted = true
            }
            val createdAt = state.persistedCreatedAt ?: draft.createdAt.takeIf { it > 0L }
                ?: System.currentTimeMillis()
            val draftToSave = draft.copy(
                id = if (draft.id == 0L) state.persistedId ?: 0L else draft.id,
                createdAt = createdAt,
            )
            val savedId = save(draftToSave)
            synchronized(this@MidadDraftSaveCoordinator) {
                if (savedId > 0L) {
                    state.persistedId = savedId
                    state.persistedCreatedAt = createdAt
                }
            }
            savedId
        }

    suspend fun delete(session: Session, delete: suspend () -> Unit) {
        writeMutex.withLock {
            synchronized(this@MidadDraftSaveCoordinator) {
                sessions[session.id]?.apply {
                    active = false
                    terminalSaveStarted = true
                }
            }
            delete()
        }
    }
}

class MidadViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DuljahDatabase.getInstance(application)
    private val repository = MidadRepository(
        reflectionDao = db.reflectionDao(),
        practiceDao = db.dailyPracticeDao(),
    )

    private data class MidadFilterAndEditorState(
        val activeTab: MidadSectionTab = MidadSectionTab.THOUGHTS,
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
    private val draftSaveCoordinator = MidadDraftSaveCoordinator { draft ->
        repository.saveReflection(draft)
    }
    private var editorSession: MidadDraftSaveCoordinator.Session? = null
    private var draftRevision = 0L
    private var editorHasHadContent = false

    val uiState: StateFlow<MidadUiState> = combine(
        repository.reflectionsFlow,
        repository.practicesFlow,
        localState,
    ) { reflections, practices, ui ->
        val section = when (ui.activeTab) {
            MidadSectionTab.THOUGHTS -> ReflectionSection.THOUGHTS
            MidadSectionTab.ADHKAR -> ReflectionSection.ADHKAR
            MidadSectionTab.DAILY_PRACTICE -> null
        }
        val filtered = MidadFilterEngine.filterReflections(
            entries = reflections,
            section = section,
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
        localState.update { state ->
            state.copy(activeTab = tab, searchQuery = "", selectedCategory = null, selectedTag = null)
        }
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
        val state = localState.value
        val section = if (state.activeTab == MidadSectionTab.ADHKAR) ReflectionSection.ADHKAR else ReflectionSection.THOUGHTS
        val preselectedCategory = state.selectedCategory ?: if (section == ReflectionSection.ADHKAR) ReflectionCategory.DHIKR_DUA else ReflectionCategory.THOUGHT
        beginEditorSession()
        localState.update {
            it.copy(
                editorDraft = ReflectionEntry(section = section, category = preselectedCategory),
                isEditingDraft = true,
                isZenMode = false,
            )
        }
    }

    fun openReflectionEditor(entry: ReflectionEntry) {
        beginEditorSession()
        localState.update {
            it.copy(
                editorDraft = entry,
                isEditingDraft = false,
                isZenMode = false,
            )
        }
    }

    fun openReflectionZen(entry: ReflectionEntry) {
        beginEditorSession()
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
        if (draft != null && shouldSaveDraft(draft)) {
            saveDraftNow()
        }
    }

    fun closeEditor() {
        autoSaveJob?.cancel()
        val draft = localState.value.editorDraft
        val session = editorSession
        val terminalRevision = draftRevision
        if (session != null) draftSaveCoordinator.close(session)
        editorSession = null
        localState.update {
            it.copy(
                editorDraft = null,
                isEditingDraft = false,
                isZenMode = false,
                isSavingDraft = false,
            )
        }
        if (draft != null && shouldSaveDraft(draft)) {
            viewModelScope.launch {
                draftSaveCoordinator.save(
                    session = session ?: return@launch,
                    revision = terminalRevision,
                    draft = draft,
                    terminal = true,
                )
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
            editorHasHadContent = true
        }
        if (shouldSaveDraft(draftToSave)) {
            val session = editorSession ?: return
            draftRevision = draftSaveCoordinator.nextRevision(session)
            scheduleDraftAutoSave(draftToSave, session, draftRevision)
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
        if (!shouldSaveDraft(draft)) {
            closeEditor()
            return
        }
        val session = editorSession ?: return
        val revision = draftRevision
        viewModelScope.launch {
            localState.update { it.copy(isSavingDraft = true) }
            val savedId = draftSaveCoordinator.save(session, revision, draft, terminal = false)
            localState.update { state ->
                val current = state.editorDraft
                if (savedId == null || editorSession != session || revision != draftRevision) {
                    state.copy(isSavingDraft = false)
                } else {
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
        val session = editorSession
        if (localState.value.editorDraft?.id == entryId) {
            autoSaveJob?.cancel()
            if (session != null) draftSaveCoordinator.close(session)
            editorSession = null
            localState.update { it.copy(editorDraft = null, isEditingDraft = false, isZenMode = false) }
        }
        viewModelScope.launch {
            if (session != null) {
                draftSaveCoordinator.delete(session) { repository.deleteReflection(entryId) }
            } else {
                repository.deleteReflection(entryId)
            }
        }
    }

    // Daily Practice Tracker Actions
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

    private fun scheduleDraftAutoSave(
        draft: ReflectionEntry,
        session: MidadDraftSaveCoordinator.Session,
        revision: Long,
    ) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            localState.update { it.copy(isSavingDraft = true) }
            delay(400L)
            val savedId = withContext(NonCancellable) {
                draftSaveCoordinator.save(session, revision, draft, terminal = false)
            }
            localState.update { state ->
                val current = state.editorDraft
                if (
                    savedId != null &&
                    editorSession == session &&
                    draftRevision == revision &&
                    current != null &&
                    current.id == 0L
                ) {
                    state.copy(editorDraft = current.copy(id = savedId), isSavingDraft = false)
                } else {
                    state.copy(isSavingDraft = false)
                }
            }
        }
    }

    private fun beginEditorSession() {
        autoSaveJob?.cancel()
        editorSession = draftSaveCoordinator.beginSession()
        draftRevision = 0L
        editorHasHadContent = false
    }

    private fun shouldSaveDraft(draft: ReflectionEntry): Boolean =
        draft.id > 0L || editorHasHadContent || draft.title.isNotBlank() || draft.content.isNotBlank()
}

object MidadFilterEngine {
    fun filterReflections(
        entries: List<ReflectionEntry>,
        section: ReflectionSection? = null,
        archiveFilter: MidadArchiveFilter,
        category: ReflectionCategory?,
        tag: String?,
        query: String,
    ): List<ReflectionEntry> {
        val trimmedQuery = query.trim()
        return entries.filter { entry ->
            val sectionMatch = section == null || entry.section == section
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
            sectionMatch && archiveMatch && categoryMatch && tagMatch && queryMatch
        }
    }
}
