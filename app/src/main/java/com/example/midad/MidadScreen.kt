package com.example.midad

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MidadScreen(
    appIsDark: Boolean,
    onToggleTheme: (() -> Unit)? = null,
    midadViewModel: MidadViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by midadViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(appIsDark) {
        midadViewModel.syncWithAppTheme(appIsDark)
    }

    val effectiveDarkTheme = if (onToggleTheme == null) uiState.isDarkTheme else appIsDark

    MidadTheme(darkTheme = effectiveDarkTheme) {
        val palette = MidadThemeTokens.palette
        val isEditorOpen = uiState.editorDraft != null

        Surface(
            color = palette.background,
            modifier = modifier.fillMaxSize(),
        ) {
            Crossfade(
                targetState = isEditorOpen,
                animationSpec = tween(durationMillis = 220),
                label = "midad_editor_crossfade",
            ) { editorOpen ->
                val currentDraft = uiState.editorDraft
                if (editorOpen && currentDraft != null) {
                    MidadEditorScreen(
                        draft = currentDraft,
                        isZenMode = uiState.isZenMode,
                        isEditingDraft = uiState.isEditingDraft,
                        isSavingDraft = uiState.isSavingDraft,
                        onClose = midadViewModel::closeEditor,
                        onSaveNow = midadViewModel::saveDraftNow,
                        onToggleZenMode = midadViewModel::toggleZenMode,
                        onStartEditing = midadViewModel::startEditingDraft,
                        onFinishEditing = midadViewModel::finishEditingDraft,
                        onUpdateDraft = midadViewModel::updateDraft,
                        onAddTag = midadViewModel::addDraftTag,
                        onRemoveTag = midadViewModel::removeDraftTag,
                        onDelete = midadViewModel::deleteReflection,
                    )
                } else {
                    MidadMainDashboard(
                        uiState = uiState.copy(isDarkTheme = effectiveDarkTheme),
                        onToggleDarkTheme = {
                            if (onToggleTheme != null) {
                                onToggleTheme()
                            } else {
                                midadViewModel.toggleDarkTheme()
                            }
                        },
                        onToggleViewMode = midadViewModel::toggleViewMode,
                        onSelectTab = midadViewModel::selectTab,
                        onSearchQueryChange = midadViewModel::setSearchQuery,
                        onSelectArchiveFilter = midadViewModel::setArchiveFilter,
                        onSelectCategory = midadViewModel::selectCategory,
                        onSelectTag = midadViewModel::selectTag,
                        onOpenNewEditor = midadViewModel::openNewReflectionEditor,
                        onOpenEntry = midadViewModel::openReflectionEditor,
                        onOpenEntryZen = midadViewModel::openReflectionZen,
                        onTogglePinned = midadViewModel::toggleReflectionPinned,
                        onToggleFavorite = midadViewModel::toggleReflectionFavorite,
                        onAddPractice = midadViewModel::addDailyPractice,
                        onEditPractice = midadViewModel::updateDailyPractice,
                        onIncrementPractice = midadViewModel::incrementPractice,
                        onDecrementPractice = midadViewModel::decrementPractice,
                        onResetPractice = midadViewModel::resetPractice,
                        onDeletePractice = midadViewModel::deletePractice,
                    )
                }
            }
        }
    }
}

@Composable
private fun MidadMainDashboard(
    uiState: MidadUiState,
    onToggleDarkTheme: () -> Unit,
    onToggleViewMode: () -> Unit,
    onSelectTab: (MidadSectionTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectArchiveFilter: (MidadArchiveFilter) -> Unit,
    onSelectCategory: (ReflectionCategory?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onOpenNewEditor: () -> Unit,
    onOpenEntry: (ReflectionEntry) -> Unit,
    onOpenEntryZen: (ReflectionEntry) -> Unit,
    onTogglePinned: (ReflectionEntry) -> Unit,
    onToggleFavorite: (ReflectionEntry) -> Unit,
    onAddPractice: (String, Int) -> Unit,
    onEditPractice: (DailyPracticeTracker, String, Int) -> Unit,
    onIncrementPractice: (DailyPracticeTracker) -> Unit,
    onDecrementPractice: (DailyPracticeTracker) -> Unit,
    onResetPractice: (DailyPracticeTracker) -> Unit,
    onDeletePractice: (Long) -> Unit,
) {
    val palette = MidadThemeTokens.palette
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.background, palette.background, palette.surfaceVariant.copy(alpha = 0.24f)),
                ),
            ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact top bar with title, collapsible search toggle, list/grid switch, and theme switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.goldAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Draw,
                            contentDescription = null,
                            tint = palette.goldAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "مداد",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                            color = palette.goldAccent,
                            maxLines = 1,
                        )
                        Text(
                            text = "مساحة هادئة لأفكارك",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                            maxLines = 1,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.activeTab != MidadSectionTab.DAILY_PRACTICE) {
                        IconButton(
                            onClick = {
                                if (isSearchExpanded) {
                                    onSearchQueryChange("")
                                    isSearchExpanded = false
                                } else {
                                    isSearchExpanded = true
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("midad_search_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded || uiState.searchQuery.isNotEmpty()) {
                                    Icons.Rounded.Close
                                } else {
                                    Icons.Outlined.Search
                                },
                                contentDescription = if (isSearchExpanded || uiState.searchQuery.isNotEmpty()) {
                                    "إغلاق البحث"
                                } else {
                                    "بحث"
                                },
                                tint = if (isSearchExpanded || uiState.searchQuery.isNotEmpty()) palette.oliveAccent else palette.textMuted,
                            )
                        }

                        IconButton(
                            onClick = onToggleViewMode,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("midad_view_mode_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.viewMode == MidadViewMode.LIST) {
                                    Icons.Outlined.GridView
                                } else {
                                    Icons.AutoMirrored.Rounded.FormatListBulleted
                                },
                                contentDescription = if (uiState.viewMode == MidadViewMode.LIST) {
                                    "عرض الشبكة"
                                } else {
                                    "عرض القائمة"
                                },
                                tint = if (uiState.viewMode == MidadViewMode.GRID) palette.oliveAccent else palette.textMuted,
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleDarkTheme,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("midad_theme_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "تبديل وضع القراءة",
                            tint = palette.goldAccent,
                        )
                    }
                }
            }

            // Compact segmented section switcher
            Surface(
                shape = CircleShape,
                color = palette.surfaceVariant,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(MidadSectionTab.THOUGHTS, MidadSectionTab.ADHKAR).forEach { tab ->
                        val selected = uiState.activeTab == tab
                        Surface(
                            shape = CircleShape,
                            color = if (selected) palette.surface else palette.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Tab) { onSelectTab(tab) }
                                .testTag("midad_tab_${tab.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) palette.oliveAccent else palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            when (uiState.activeTab) {
                MidadSectionTab.THOUGHTS -> MidadReflectionsPane(
                    uiState = uiState,
                    section = ReflectionSection.THOUGHTS,
                    isSearchVisible = isSearchExpanded || uiState.searchQuery.isNotEmpty(),
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectArchiveFilter = onSelectArchiveFilter,
                    onSelectCategory = onSelectCategory,
                    onSelectTag = onSelectTag,
                    onOpenNewEditor = onOpenNewEditor,
                    onOpenEntry = onOpenEntry,
                    onOpenEntryZen = onOpenEntryZen,
                    onTogglePinned = onTogglePinned,
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                )

                MidadSectionTab.ADHKAR -> MidadReflectionsPane(
                        uiState = uiState,
                        section = ReflectionSection.ADHKAR,
                        isSearchVisible = isSearchExpanded || uiState.searchQuery.isNotEmpty(),
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectArchiveFilter = onSelectArchiveFilter,
                        onSelectCategory = onSelectCategory,
                        onSelectTag = onSelectTag,
                        onOpenNewEditor = onOpenNewEditor,
                        onOpenEntry = onOpenEntry,
                        onOpenEntryZen = onOpenEntryZen,
                        onTogglePinned = onTogglePinned,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier.weight(1f),
                    )

                // Kept as a non-user-facing state for backwards compatibility; the practice
                // tracker is intentionally no longer rendered or reachable from this UI.
                MidadSectionTab.DAILY_PRACTICE -> MidadReflectionsPane(
                    uiState = uiState,
                    section = ReflectionSection.ADHKAR,
                    isSearchVisible = isSearchExpanded || uiState.searchQuery.isNotEmpty(),
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectArchiveFilter = onSelectArchiveFilter,
                    onSelectCategory = onSelectCategory,
                    onSelectTag = onSelectTag,
                    onOpenNewEditor = onOpenNewEditor,
                    onOpenEntry = onOpenEntry,
                    onOpenEntryZen = onOpenEntryZen,
                    onTogglePinned = onTogglePinned,
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                )
            }
        }

    }
}

@Composable
private fun MidadInspirationBanner(
    featuredEntry: ReflectionEntry?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette
    val shape = RoundedCornerShape(24.dp)
    val windowShape = RoundedCornerShape(
        topStart = 40.dp,
        topEnd = 40.dp,
        bottomStart = 8.dp,
        bottomEnd = 8.dp,
    )
    val glow = Color(0xFFFFD984)
    val windowPane = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFE9B1).copy(alpha = 0.74f),
            Color(0xFFD6A95A).copy(alpha = 0.24f),
        ),
    )
    val headline = featuredEntry?.title?.trim()?.takeIf { it.isNotEmpty() } ?: "خواطر وإشراقات"
    val preview = featuredEntry?.content
        ?.replace('\n', ' ')
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { if (it.length > 72) "${it.take(72)}…" else it }
        ?: "نافذة للتأمل، الإلهام، والسكينة."
    val heroColors = if (palette.isDark) {
        listOf(Color(0xFF211B16), Color(0xFF463322), Color(0xFF30251C))
    } else {
        listOf(Color(0xFF39281D), Color(0xFF68492C), Color(0xFF4A3322))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(154.dp)
            .clip(shape)
            .background(Brush.linearGradient(heroColors))
            .border(1.dp, palette.goldAccent.copy(alpha = 0.38f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("midad_inspiration_banner"),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(132.dp)
                .background(
                    Brush.radialGradient(listOf(glow.copy(alpha = 0.32f), Color.Transparent)),
                    CircleShape,
                ),
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 21.dp, bottom = 14.dp)
                .size(width = 72.dp, height = 96.dp)
                .clip(windowShape)
                .background(Color(0xFFFFEBC3).copy(alpha = 0.12f))
                .border(1.5.dp, glow.copy(alpha = 0.92f), windowShape),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(windowPane))
                    Spacer(modifier = Modifier.width(3.dp).fillMaxHeight().background(glow.copy(alpha = 0.78f)))
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(windowPane))
                }
                Spacer(modifier = Modifier.height(3.dp).fillMaxWidth().background(glow.copy(alpha = 0.78f)))
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(windowPane))
                    Spacer(modifier = Modifier.width(3.dp).fillMaxHeight().background(glow.copy(alpha = 0.78f)))
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(windowPane))
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 15.dp, bottom = 10.dp)
                .width(100.dp)
                .height(20.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 3.dp))
                    .background(Color(0xFFFFF0D1)),
            )
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color(0xFF9B7747)))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 3.dp))
                    .background(Color(0xFFF0DDB8)),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.67f)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = if (featuredEntry == null) "إشراقة اليوم" else "من خواطرك المحفوظة",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFE9C980),
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 25.sp),
                color = Color(0xFFFFF7E8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Right,
            )
            Text(
                text = preview,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = Color(0xFFFFF7E8).copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Right,
            )
            Text(
                text = if (featuredEntry == null) "دوّن إشراقتك" else "اقرأ الخاطرة",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFE9C980),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MidadReflectionsPane(
    uiState: MidadUiState,
    section: ReflectionSection,
    isSearchVisible: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectArchiveFilter: (MidadArchiveFilter) -> Unit,
    onSelectCategory: (ReflectionCategory?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onOpenNewEditor: () -> Unit,
    onOpenEntry: (ReflectionEntry) -> Unit,
    onOpenEntryZen: (ReflectionEntry) -> Unit,
    onTogglePinned: (ReflectionEntry) -> Unit,
    onToggleFavorite: (ReflectionEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var sortPinnedFirst by rememberSaveable { mutableStateOf(false) }
    val displayedReflections = if (sortPinnedFirst) {
        uiState.filteredReflections.sortedWith(compareByDescending<ReflectionEntry> { it.isPinned }.thenByDescending { it.updatedAt })
    } else {
        uiState.filteredReflections.sortedByDescending { it.updatedAt }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
        // Collapsible search field (hidden by default so saved texts lead immediately)
        AnimatedVisibility(
            visible = isSearchVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث في ملاحظاتك") },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "بحث",
                        tint = palette.textMuted,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "مسح البحث",
                                tint = palette.textMuted,
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.oliveAccent,
                    unfocusedBorderColor = palette.border,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
                    .testTag("midad_search_input"),
            )
        }

        // Single concise horizontal filter strip: Filter sheet trigger + "الكل" + categories
        val hasSecondaryFilter = uiState.archiveFilter != MidadArchiveFilter.ACTIVE || uiState.selectedTag != null
        val filterButtonLabel = buildString {
            append("تصفية")
            if (uiState.archiveFilter != MidadArchiveFilter.ACTIVE) {
                val archiveName = when (uiState.archiveFilter) {
                    MidadArchiveFilter.FAVORITES -> "المفضلة"
                    MidadArchiveFilter.ARCHIVED -> "الأرشيف"
                    MidadArchiveFilter.ACTIVE -> ""
                }
                if (archiveName.isNotEmpty()) append(" · $archiveName")
            }
            uiState.selectedTag?.let { append(" · #$it") }
        }

        Surface(
            shape = RoundedCornerShape(0.dp),
            color = palette.surfaceVariant,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
            TextButton(
                onClick = { sortPinnedFirst = !sortPinnedFirst },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.testTag("midad_sort_toggle"),
            ) {
                Icon(Icons.Outlined.Sort, contentDescription = "تغيير الفرز", modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (sortPinnedFirst) "المثبتة أولاً" else "حسب التعديل", maxLines = 1)
            }

            FilterChip(
                selected = hasSecondaryFilter,
                onClick = { showFilterSheet = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "تصفية",
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = { Text(filterButtonLabel) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.goldAccent,
                    selectedLabelColor = palette.onAccent,
                    selectedLeadingIconColor = palette.onAccent,
                    containerColor = palette.surface,
                    labelColor = palette.textPrimary,
                    iconColor = palette.oliveAccent,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = hasSecondaryFilter,
                    borderColor = palette.border,
                    selectedBorderColor = palette.goldAccent,
                ),
                modifier = Modifier.testTag("midad_filter_sheet_button"),
            )

            FilterChip(
                selected = uiState.selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("الكل") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.oliveAccent,
                    selectedLabelColor = palette.onAccent,
                    containerColor = palette.surface,
                    labelColor = palette.textPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = uiState.selectedCategory == null,
                    borderColor = palette.border,
                    selectedBorderColor = palette.oliveAccent,
                ),
                modifier = Modifier.testTag("midad_filter_all"),
            )

            ReflectionCategory.entries.forEach { category ->
                val selected = uiState.selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.oliveAccent,
                        selectedLabelColor = palette.onAccent,
                        containerColor = palette.surface,
                        labelColor = palette.textPrimary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = palette.border,
                        selectedBorderColor = palette.oliveAccent,
                    ),
                    modifier = Modifier.testTag("midad_filter_${category.key}"),
                )
            }
            }
        }

        if (displayedReflections.isEmpty()) {
            MidadReflectionsEmptyState(
                hasAnyReflections = uiState.reflections.isNotEmpty(),
                onOpenNewEditor = onOpenNewEditor,
                modifier = Modifier.weight(1f),
            )
        } else if (uiState.viewMode == MidadViewMode.LIST) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(displayedReflections, key = { it.id }) { entry ->
                    MidadFeedRow(
                        entry = entry,
                        onClick = { onOpenEntry(entry) },
                        onTogglePinned = { onTogglePinned(entry) },
                        onToggleFavorite = { onToggleFavorite(entry) },
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 164.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(displayedReflections, key = { it.id }) { entry ->
                    MidadFeedGridCard(
                        entry = entry,
                        onClick = { onOpenEntry(entry) },
                    )
                }
            }
        }
        }

        IconButton(
            onClick = onOpenNewEditor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 22.dp, bottom = 24.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(palette.goldAccent, palette.goldAccent.copy(alpha = 0.78f)),
                    ),
                )
                .testTag("midad_new_reflection_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "ملاحظة جديدة",
                tint = palette.onAccent,
                modifier = Modifier.size(26.dp),
            )
        }
    }

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = palette.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (section == ReflectionSection.ADHKAR) "تصفية الأذكار والتأمل" else "تصفية الخواطر",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                    if (uiState.archiveFilter != MidadArchiveFilter.ACTIVE || uiState.selectedTag != null) {
                        TextButton(
                            onClick = {
                                onSelectArchiveFilter(MidadArchiveFilter.ACTIVE)
                                onSelectTag(null)
                            },
                        ) {
                            Text("إعادة ضبط", color = palette.oliveAccent)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "الحالة",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textMuted,
                    )
                    val archiveItems = listOf(
                        MidadArchiveFilter.ACTIVE to "النشطة",
                        MidadArchiveFilter.FAVORITES to "المفضلة",
                        MidadArchiveFilter.ARCHIVED to "الأرشيف",
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        archiveItems.forEach { (filter, label) ->
                            val selected = uiState.archiveFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectArchiveFilter(filter) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldAccent,
                                    selectedLabelColor = palette.onAccent,
                                    containerColor = palette.surfaceVariant,
                                    labelColor = palette.textPrimary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = palette.border,
                                    selectedBorderColor = palette.goldAccent,
                                ),
                                modifier = Modifier.testTag("midad_archive_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                if (uiState.availableTags.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "الوسوم",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textMuted,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            uiState.availableTags.forEach { tag ->
                                val selected = uiState.selectedTag == tag
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectTag(tag) },
                                    label = { Text("#$tag") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.oliveAccent.copy(alpha = 0.20f),
                                        selectedLabelColor = palette.oliveAccent,
                                        containerColor = palette.surfaceVariant,
                                        labelColor = palette.textPrimary,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = palette.border,
                                        selectedBorderColor = palette.oliveAccent,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MidadReflectionsEmptyState(
    hasAnyReflections: Boolean,
    onOpenNewEditor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Draw,
                        contentDescription = "دفتر مِداد",
                        tint = palette.goldAccent,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Text(
                    text = if (hasAnyReflections) {
                        "لا توجد نتائج مطابقة للتصفية"
                    } else {
                        "صفحتك البيضاء بانتظار مدادك"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = if (hasAnyReflections) {
                        "جرّب تغيير التصنيف أو البحث أو أضف تدوينة جديدة."
                    } else {
                        "دوّن خواطرك أو أذكارك وتأملاتك الخاصة في هذا الدفتر الهادئ."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onOpenNewEditor,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.oliveAccent,
                        contentColor = palette.onAccent,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("midad_empty_new_reflection_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تدوين أول خاطرة")
                }
            }
        }
    }
}

@Composable
private fun ReflectionCard(
    entry: ReflectionEntry,
    isCompactGrid: Boolean,
    onClick: () -> Unit,
    onOpenZen: () -> Unit,
    onTogglePinned: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val palette = MidadThemeTokens.palette
    val cardColor = palette.colorForTone(entry.cardTone)

    val sideAccent = when (entry.cardTone) {
        ReflectionCardTone.OLIVE_MIST -> palette.oliveAccent
        ReflectionCardTone.AMBER -> palette.goldAccent
        ReflectionCardTone.SAND -> Color(0xFFB8894A)
        ReflectionCardTone.STONE -> Color(0xFF6F8791)
        ReflectionCardTone.WARM_PAPER -> Color(0xFFB56D79)
    }

    Surface(
        shape = if (isCompactGrid) RoundedCornerShape(14.dp) else RoundedCornerShape(0.dp),
        color = cardColor,
        border = BorderStroke(
            width = if (entry.isPinned) 1.5.dp else 1.dp,
            color = if (entry.isPinned) palette.goldAccent.copy(alpha = 0.7f) else palette.border,
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(if (isCompactGrid) RoundedCornerShape(14.dp) else RoundedCornerShape(0.dp))
            .clickable(onClick = onClick)
            .testTag("reflection_card_${entry.id}"),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(if (isCompactGrid) 4.dp else 3.dp)
                    .fillMaxHeight()
                    .background(sideAccent),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 13.dp, vertical = if (isCompactGrid) 10.dp else 7.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactGrid) 5.dp else 3.dp),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.oliveAccent.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.oliveAccent),
                        )
                        Text(
                            text = entry.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.oliveAccent,
                        )
                    }
                }

                if (entry.updatedAt > 0L) {
                    Text(
                        text = MidadFormatting.formatArabicDate(entry.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (entry.title.isNotBlank()) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textPrimary,
                    maxLines = if (isCompactGrid) 2 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (entry.content.isNotBlank()) {
                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = palette.textPrimary.copy(alpha = 0.9f),
                    maxLines = if (isCompactGrid) 4 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (entry.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    entry.tags.take(if (isCompactGrid) 2 else 2).forEach { tag ->
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onOpenZen,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("reflection_fullscreen_${entry.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = "قراءة بملء الشاشة",
                        tint = palette.oliveAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onTogglePinned,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("reflection_pin_${entry.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "تثبيت",
                        tint = if (entry.isPinned) palette.goldAccent else palette.textMuted.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("reflection_favorite_${entry.id}"),
                ) {
                    Icon(
                        imageVector = if (entry.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = if (entry.isFavorite) palette.danger else palette.textMuted.copy(alpha = 0.55f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
}
