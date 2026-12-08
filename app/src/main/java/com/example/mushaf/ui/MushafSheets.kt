package com.example.mushaf.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mushaf.model.MushafAssetStatus
import com.example.mushaf.model.MushafBookmark
import com.example.mushaf.model.MushafLastPosition
import com.example.mushaf.model.QuranSearchResult
import com.example.mushaf.model.RecitationBookmark
import com.example.mushaf.model.SurahIndexEntry
import com.example.ui.components.IslamicBookmarkRibbonIcon
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahIndexSheet(
    surahs: List<SurahIndexEntry>,
    currentSurahNumber: Int,
    onSelectSurah: (SurahIndexEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filterQuery by remember { mutableStateOf("") }

    val filtered = remember(surahs, filterQuery) {
        val q = filterQuery.trim()
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.nameArabic.contains(q) || it.number.toString() == q
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "فهرس السور (${surahs.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mushaf_surah_filter_input"),
                singleLine = true,
                placeholder = { Text("ابحث باسم السورة أو رقمها…", color = colors.muted) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.muted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                ),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(filtered, key = { it.number }) { surah ->
                    val isCurrent = surah.number == currentSurahNumber
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectSurah(surah)
                                onDismiss()
                            }
                            .testTag("mushaf_surah_row_${surah.number}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCurrent) colors.gold.copy(alpha = 0.14f) else colors.surfaceAlt,
                        border = BorderStroke(1.dp, if (isCurrent) colors.gold else colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(colors.gold.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = toArabicIndic(surah.number),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.gold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سورة ${surah.nameArabic}",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    color = colors.text,
                                )
                                Text(
                                    text = "${surah.revelationType} · ${toArabicIndic(surah.ayahCount)} آية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                )
                            }
                            if (surah.startPage != null) {
                                Text(
                                    text = "ص ${toArabicIndic(surah.startPage)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.gold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranSearchSheet(
    searchState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectResult: (QuranSearchResult) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "البحث في القرآن الكريم",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            OutlinedTextField(
                value = searchState.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mushaf_search_input"),
                singleLine = true,
                placeholder = { Text("اكتب كلمة أو آية (بدون تشكيل أو به)…", color = colors.muted) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.gold) },
                trailingIcon = {
                    if (searchState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "مسح البحث", tint = colors.muted)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                ),
            )

            when {
                searchState.isSearching -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                }

                searchState.hasSearched && searchState.results.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "لم يُعثر على نتائج مطابقة في المصحف.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }

                else -> {
                    if (searchState.hasSearched) {
                        Text(
                            text = "${toArabicIndic(searchState.results.size)} نتيجة",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted,
                        )
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 440.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(
                            searchState.results,
                            key = { "${it.surahNumber}:${it.ayahNumber}" },
                        ) { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectResult(item)
                                        onDismiss()
                                    }
                                    .testTag("mushaf_search_result_${item.surahNumber}_${item.ayahNumber}"),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceAlt,
                                border = BorderStroke(1.dp, colors.border),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "سورة ${item.surahNameArabic} · آية ${toArabicIndic(item.ayahNumber)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.gold,
                                        )
                                        if (item.pageNumber != null) {
                                            Text(
                                                text = "صفحة ${toArabicIndic(item.pageNumber)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.muted,
                                            )
                                        }
                                    }
                                    val annotated = buildHighlightedAyah(
                                        text = item.textUthmani,
                                        startIndex = item.matchStartIndex,
                                        length = item.matchLength,
                                        highlightColor = colors.gold,
                                    )
                                    Text(
                                        text = annotated,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        lineHeight = 30.sp,
                                        color = colors.text,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafBookmarksSheet(
    lastSavedPosition: MushafLastPosition,
    lastSavedSurahName: String?,
    recitationBookmark: RecitationBookmark,
    recitationBookmarkSurahName: String?,
    bookmarks: List<MushafBookmark>,
    onRestoreLastPosition: () -> Unit,
    onResumeRecitationBookmark: () -> Unit,
    onClearRecitationBookmark: () -> Unit = {},
    onSelectBookmark: (MushafBookmark) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "العلامات وموضع التلاوة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            if (recitationBookmark.isSet) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.gold.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, colors.gold),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IslamicBookmarkRibbonIcon(
                            tint = colors.gold,
                            accentTint = colors.emerald,
                            filled = true,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "علامة وقف التلاوة والحفظ",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.gold,
                                fontWeight = FontWeight.Bold,
                            )
                            val bmSurahLabel = (recitationBookmarkSurahName ?: recitationBookmark.surahName)
                                ?.let { "سورة $it" }
                                ?: "سورة ${toArabicIndic(recitationBookmark.surahNumber)}"
                            val bmLocationLabel = if (recitationBookmark.hasImageCoordinates) {
                                "$bmSurahLabel · صفحة ${toArabicIndic(recitationBookmark.pageNumber)}"
                            } else {
                                "$bmSurahLabel · آية ${toArabicIndic(recitationBookmark.ayahNumber)} · صفحة ${toArabicIndic(recitationBookmark.pageNumber)}"
                            }
                            Text(
                                text = bmLocationLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.text,
                            )
                        }
                        IconButton(
                            onClick = onClearRecitationBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sheet_clear_recitation_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "إزالة علامة التلاوة",
                                tint = colors.danger,
                            )
                        }
                        Button(
                            onClick = {
                                onResumeRecitationBookmark()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.emerald,
                                contentColor = colors.onGold,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sheet_resume_recitation_button"),
                        ) {
                            Text("متابعة التلاوة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, tint = colors.gold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "آخر موضع محفوظ",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.gold,
                        )
                        val surahLabel = lastSavedSurahName?.let { "سورة $it" }
                            ?: "سورة ${toArabicIndic(lastSavedPosition.surahNumber)}"
                        Text(
                            text = "$surahLabel · آية ${toArabicIndic(lastSavedPosition.ayahNumber)} · صفحة ${toArabicIndic(lastSavedPosition.pageNumber)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.text,
                        )
                    }
                    Button(
                        onClick = {
                            onRestoreLastPosition()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.gold,
                            contentColor = colors.onGold,
                        ),
                        modifier = Modifier.testTag("mushaf_restore_last_button"),
                    ) {
                        Text("متابعة")
                    }
                }
            }

            HorizontalDivider(color = colors.border)

            if (bookmarks.isEmpty()) {
                Text(
                    text = "لا توجد علامات مرجعية محفوظة بعد. اضغط على أيقونة العلامة لحفظ الصفحة أو الآية الحالية.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(bookmarks, key = { it.id }) { bm ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectBookmark(bm)
                                    onDismiss()
                                }
                                .testTag("mushaf_bookmark_item_${bm.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceAlt,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val name = bm.surahName?.let { "سورة $it" }
                                        ?: "سورة ${toArabicIndic(bm.surahNumber)}"
                                    Text(
                                        text = "$name · آية ${toArabicIndic(bm.ayahNumber)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.text,
                                    )
                                    bm.pageNumber?.let { p ->
                                        Text(
                                            text = "صفحة ${toArabicIndic(p)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.gold,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteBookmark(bm.id) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "حذف العلامة",
                                        tint = colors.danger,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafAttributionAndStatusSheet(
    assetStatus: MushafAssetStatus,
    preferImageMode: Boolean,
    onSelectReaderMode: (Boolean) -> Unit,
    onRefreshStatus: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "بيانات المصحف ووضع العرض",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            if (assetStatus is MushafAssetStatus.Ready) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceAlt,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = assetStatus.manifest.editionName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.gold,
                        )
                        Text(
                            text = "المصدر: ${assetStatus.attributionSource}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.text,
                        )
                        Text(
                            text = "الرخصة: ${assetStatus.manifest.license} · الصفحات: ${toArabicIndic(assetStatus.totalPages)} · الآيات: ${toArabicIndic(assetStatus.ayahCount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }

                if (assetStatus.hasPageImages) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val imageSelected = preferImageMode
                        OutlinedButton(
                            onClick = {
                                onSelectReaderMode(true)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (imageSelected) colors.gold.copy(alpha = 0.16f) else colors.surfaceAlt,
                                contentColor = if (imageSelected) colors.gold else colors.text,
                            ),
                            border = BorderStroke(1.dp, if (imageSelected) colors.gold else colors.border),
                        ) {
                            Text("المصحف المصوّر")
                        }
                        OutlinedButton(
                            onClick = {
                                onSelectReaderMode(false)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (!imageSelected) colors.gold.copy(alpha = 0.16f) else colors.surfaceAlt,
                                contentColor = if (!imageSelected) colors.gold else colors.text,
                            ),
                            border = BorderStroke(1.dp, if (!imageSelected) colors.gold else colors.border),
                        ) {
                            Text("القراءة النصية")
                        }
                    }
                }
            }

            val checks = when (assetStatus) {
                is MushafAssetStatus.Ready -> assetStatus.checks
                is MushafAssetStatus.MissingOrInvalid -> assetStatus.checks
                MushafAssetStatus.Loading -> emptyList()
            }

            if (checks.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(checks, key = { it.path }) { check ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceAlt, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (check.exists) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = if (check.exists) colors.success else colors.danger,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(check.label, style = MaterialTheme.typography.bodySmall, color = colors.text)
                                Text(check.details, style = MaterialTheme.typography.labelSmall, color = colors.muted)
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onRefreshStatus,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, colors.border),
            ) {
                Text("فحص الملفات مجددًا", color = colors.gold)
            }
        }
    }
}

private fun buildHighlightedAyah(
    text: String,
    startIndex: Int,
    length: Int,
    highlightColor: androidx.compose.ui.graphics.Color,
) = buildAnnotatedString {
    if (startIndex >= 0 && length > 0 && startIndex + length <= text.length) {
        append(text.substring(0, startIndex))
        withStyle(
            SpanStyle(
                color = highlightColor,
                fontWeight = FontWeight.Bold,
                background = highlightColor.copy(alpha = 0.16f),
            )
        ) {
            append(text.substring(startIndex, startIndex + length))
        }
        append(text.substring(startIndex + length))
    } else {
        append(text)
    }
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
