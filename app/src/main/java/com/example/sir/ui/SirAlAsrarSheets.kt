package com.example.sir.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sir.model.SirBookmark
import com.example.sir.model.SirChapterEntry
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SirChapterIndexSheet(
    chapters: List<SirChapterEntry>,
    currentChapterNumber: Int,
    onSelectChapter: (SirChapterEntry) -> Unit,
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
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "فهرس ورد سر الأسرار",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.text,
                    )
                    Text(
                        text = "أقسام وفصول النسخة المصوّرة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .testTag("sir_chapter_index_list"),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(chapters, key = { it.number }) { chapter ->
                    val isSelected = chapter.number == currentChapterNumber
                    Surface(
                        onClick = {
                            onSelectChapter(chapter)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sir_chapter_item_${chapter.number}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) colors.surfaceAlt else colors.background,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.gold else colors.border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) colors.gold else colors.surfaceAlt),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chapter.number.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) colors.onGold else colors.gold,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    color = colors.text,
                                )
                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.muted,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surfaceAlt,
                            ) {
                                Text(
                                    text = "صفحة ${chapter.startPage}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.gold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
fun SirGoToPageSheet(
    currentPage: Int,
    totalPages: Int,
    chapterForPage: (Int) -> SirChapterEntry,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPage by rememberSaveable { mutableIntStateOf(currentPage.coerceIn(1, totalPages)) }
    var textInput by rememberSaveable { mutableStateOf(selectedPage.toString()) }

    val previewChapter = remember(selectedPage) { chapterForPage(selectedPage) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.text,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "الانتقال إلى صفحة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceAlt,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "صفحة $selectedPage من $totalPages",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.gold,
                    )
                    Text(
                        text = previewChapter.title,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = colors.text,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Slider(
                value = selectedPage.toFloat(),
                onValueChange = { v ->
                    val p = v.toInt().coerceIn(1, totalPages)
                    selectedPage = p
                    textInput = p.toString()
                },
                valueRange = 1f..totalPages.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = colors.gold,
                    activeTrackColor = colors.gold,
                    inactiveTrackColor = colors.border,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { raw ->
                        textInput = raw
                        val parsed = raw.trim().toIntOrNull()
                        if (parsed != null) {
                            selectedPage = parsed.coerceIn(1, totalPages)
                        }
                    },
                    label = { Text("رقم الصفحة (1 - $totalPages)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                    ),
                )

                Button(
                    onClick = {
                        onJumpToPage(selectedPage)
                        onDismiss()
                    },
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("sir_jump_confirm_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.gold,
                        contentColor = colors.onGold,
                    ),
                ) {
                    Text("انتقال", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SirBookmarksSheet(
    lastSavedPage: Int,
    lastChapterTitle: String?,
    bookmarks: List<SirBookmark>,
    onRestoreLastPage: () -> Unit,
    onSelectBookmark: (SirBookmark) -> Unit,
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
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "العلامات وموضع القراءة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    onRestoreLastPage()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("sir_restore_last_page_button"),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, colors.gold),
            ) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = colors.gold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "متابعة آخر موضع: صفحة $lastSavedPage${lastChapterTitle?.let { " · $it" }.orEmpty()}",
                    color = colors.text,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (bookmarks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = colors.muted,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "لا توجد علامات مرجعية محفوظة بعد",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted,
                    )
                    Text(
                        text = "اضغط أيقونة العلامة في أعلى الصفحة لحفظ موضعك في الورد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(bookmarks, key = { it.id }) { bookmark ->
                        Surface(
                            onClick = {
                                onSelectBookmark(bookmark)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp),
                            color = colors.background,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = colors.gold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "صفحة ${bookmark.pageNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.text,
                                    )
                                    bookmark.chapterTitle?.let {
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.muted,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteBookmark(bookmark.id) },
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
fun SirEditionInfoSheet(
    totalPages: Int,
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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "بيانات النسخة المصوّرة",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.text,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                }
            }

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircleOutline,
                        contentDescription = null,
                        tint = colors.success,
                    )
                    Column {
                        Text(
                            text = "سر الأسرار في ذكر الصلاة على النبي المختار ﷺ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            color = colors.text,
                        )
                        Text(
                            text = "نسخة مصوّرة كاملة ($totalPages صفحة) تعمل دون إنترنت مع فهرس الفصول والعلامات المرجعية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
