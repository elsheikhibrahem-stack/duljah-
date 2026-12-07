package com.example.midad

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

    LaunchedEffect(uiState.activeTab) {
        if (uiState.activeTab == MidadSectionTab.DAILY_PRACTICE) {
            midadViewModel.refreshPracticeDay()
        }
    }

    MidadTheme(darkTheme = appIsDark) {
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
                        isSavingDraft = uiState.isSavingDraft,
                        onClose = midadViewModel::closeEditor,
                        onSaveNow = midadViewModel::saveDraftNow,
                        onToggleZenMode = midadViewModel::toggleZenMode,
                        onUpdateDraft = midadViewModel::updateDraft,
                        onAddTag = midadViewModel::addDraftTag,
                        onRemoveTag = midadViewModel::removeDraftTag,
                        onDelete = midadViewModel::deleteReflection,
                    )
                } else {
                    MidadMainDashboard(
                        uiState = uiState.copy(isDarkTheme = appIsDark),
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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with Midad title, theme switch, and list/grid switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "مِداد",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "دفتر الخواطر والإشراقات والأوراد اليومية",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.activeTab == MidadSectionTab.REFLECTIONS) {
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
                                tint = palette.oliveAccent,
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

            // Segmented section switcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceVariant,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MidadSectionTab.entries.forEach { tab ->
                        val selected = uiState.activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.surface else palette.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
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

            Spacer(modifier = Modifier.height(10.dp))

            when (uiState.activeTab) {
                MidadSectionTab.REFLECTIONS -> {
                    MidadReflectionsPane(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectArchiveFilter = onSelectArchiveFilter,
                        onSelectCategory = onSelectCategory,
                        onSelectTag = onSelectTag,
                        onOpenNewEditor = onOpenNewEditor,
                        onOpenEntry = onOpenEntry,
                        onTogglePinned = onTogglePinned,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier.weight(1f),
                    )
                }

                MidadSectionTab.DAILY_PRACTICE -> {
                    MidadPracticeScreen(
                        practices = uiState.practices,
                        completedCount = uiState.completedPracticesCount,
                        overallProgressFraction = uiState.overallDailyCompletionFraction,
                        onAddPractice = onAddPractice,
                        onEditPractice = onEditPractice,
                        onIncrement = onIncrementPractice,
                        onDecrement = onDecrementPractice,
                        onReset = onResetPractice,
                        onDelete = onDeletePractice,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (uiState.activeTab == MidadSectionTab.REFLECTIONS && uiState.reflections.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = onOpenNewEditor,
                containerColor = palette.oliveAccent,
                contentColor = palette.onAccent,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "خاطرة جديدة",
                    )
                },
                text = {
                    Text(
                        text = "خاطرة جديدة",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("midad_new_reflection_fab"),
            )
        }
    }
}

@Composable
private fun MidadReflectionsPane(
    uiState: MidadUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectArchiveFilter: (MidadArchiveFilter) -> Unit,
    onSelectCategory: (ReflectionCategory?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onOpenNewEditor: () -> Unit,
    onOpenEntry: (ReflectionEntry) -> Unit,
    onTogglePinned: (ReflectionEntry) -> Unit,
    onToggleFavorite: (ReflectionEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette

    Column(modifier = modifier.fillMaxSize()) {
        // Instant search box
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("ابحث في خواطرك وإشراقاتك...") },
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
            shape = RoundedCornerShape(16.dp),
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
                .padding(horizontal = 16.dp)
                .testTag("midad_search_input"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Archive status + Category filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val archiveItems = listOf(
                MidadArchiveFilter.ACTIVE to "النشطة",
                MidadArchiveFilter.FAVORITES to "المفضلة",
                MidadArchiveFilter.ARCHIVED to "الأرشيف",
            )
            archiveItems.forEach { (filter, label) ->
                val selected = uiState.archiveFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectArchiveFilter(filter) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.goldAccent,
                        selectedLabelColor = palette.onAccent,
                        containerColor = palette.surface,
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

        // Dynamic user-authored tags row (only visible once user adds tags)
        if (uiState.availableTags.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            labelColor = palette.textMuted,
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

        Spacer(modifier = Modifier.height(6.dp))

        if (uiState.filteredReflections.isEmpty()) {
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.filteredReflections, key = { it.id }) { entry ->
                    ReflectionCard(
                        entry = entry,
                        isCompactGrid = false,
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
                items(uiState.filteredReflections, key = { it.id }) { entry ->
                    ReflectionCard(
                        entry = entry,
                        isCompactGrid = true,
                        onClick = { onOpenEntry(entry) },
                        onTogglePinned = { onTogglePinned(entry) },
                        onToggleFavorite = { onToggleFavorite(entry) },
                    )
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
                        "جرّب تغيير التصنيف أو البحث أو أضف خاطرة جديدة."
                    } else {
                        "دوّن خواطرك وإشراقاتك وتأملاتك الخاصة في هذا الدفتر الهادئ."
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
    onTogglePinned: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val palette = MidadThemeTokens.palette
    val cardColor = palette.colorForTone(entry.cardTone)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(
            width = if (entry.isPinned) 1.5.dp else 1.dp,
            color = if (entry.isPinned) palette.goldAccent.copy(alpha = 0.7f) else palette.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("reflection_card_${entry.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.oliveAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePinned,
                        modifier = Modifier
                            .size(48.dp)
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
                            .size(48.dp)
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

            if (entry.title.isNotBlank()) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    maxLines = if (isCompactGrid) 2 else 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (entry.content.isNotBlank()) {
                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary.copy(alpha = 0.88f),
                    maxLines = if (isCompactGrid) 4 else 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (entry.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    entry.tags.take(if (isCompactGrid) 2 else 4).forEach { tag ->
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent,
                        )
                    }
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
    }
}
