package com.example.midad

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class EditorTextSnapshot(val title: String, val content: String)

private fun markdownBoldText(content: String) = buildAnnotatedString {
    val boldPattern = Regex("\\*\\*(.+?)\\*\\*", RegexOption.DOT_MATCHES_ALL)
    var cursor = 0
    boldPattern.findAll(content).forEach { match ->
        append(content.substring(cursor, match.range.first))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            append(match.groupValues[1])
        }
        cursor = match.range.last + 1
    }
    append(content.substring(cursor))
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MidadEditorScreen(
    draft: ReflectionEntry,
    isZenMode: Boolean,
    isEditingDraft: Boolean,
    isSavingDraft: Boolean,
    onClose: () -> Unit,
    onSaveNow: () -> Unit,
    onToggleZenMode: () -> Unit,
    onStartEditing: () -> Unit,
    onFinishEditing: () -> Unit,
    onUpdateDraft: ((ReflectionEntry) -> ReflectionEntry) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette
    val context = LocalContext.current
    var newTagInput by rememberSaveable { mutableStateOf("") }
    var showCustomizeSheet by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    val undoHistory = remember { mutableStateListOf<EditorTextSnapshot>() }
    val redoHistory = remember { mutableStateListOf<EditorTextSnapshot>() }
    val historyEntryId = remember { mutableStateOf(draft.id) }

    fun closeEditor() = onClose()

    fun copyDraft() {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(
            ClipData.newPlainText("ملاحظة مداد", "${draft.title}\n\n${draft.content}".trim()),
        )
        Toast.makeText(context, "تم نسخ الملاحظة", Toast.LENGTH_SHORT).show()
    }

    BackHandler {
        if (isZenMode) onToggleZenMode() else closeEditor()
    }

    SideEffect {
        if (historyEntryId.value != draft.id) {
            val firstSaveOfNewEntry = historyEntryId.value == 0L && draft.id > 0L
            if (!firstSaveOfNewEntry) {
                undoHistory.clear()
                redoHistory.clear()
            }
            historyEntryId.value = draft.id
        }
    }

    fun updateEditorText(transform: (EditorTextSnapshot) -> EditorTextSnapshot) {
        val current = EditorTextSnapshot(draft.title, draft.content)
        val next = transform(current)
        if (next == current) return
        undoHistory.add(current)
        if (undoHistory.size > 80) undoHistory.removeAt(0)
        redoHistory.clear()
        onUpdateDraft { it.copy(title = next.title, content = next.content) }
    }

    fun undoEditorText() {
        if (undoHistory.isEmpty()) return
        redoHistory.add(EditorTextSnapshot(draft.title, draft.content))
        val previous = undoHistory.removeAt(undoHistory.lastIndex)
        onUpdateDraft { it.copy(title = previous.title, content = previous.content) }
    }

    fun redoEditorText() {
        if (redoHistory.isEmpty()) return
        undoHistory.add(EditorTextSnapshot(draft.title, draft.content))
        val next = redoHistory.removeAt(redoHistory.lastIndex)
        onUpdateDraft { it.copy(title = next.title, content = next.content) }
    }

    val editorSurfaceColor by animateColorAsState(
        targetValue = palette.colorForTone(draft.cardTone),
        animationSpec = tween(durationMillis = 250),
        label = "editor_tone_bg",
    )
    var contentFieldValue by remember(draft.id) { mutableStateOf(TextFieldValue(draft.content)) }
    LaunchedEffect(draft.content) {
        if (contentFieldValue.text != draft.content) {
            contentFieldValue = TextFieldValue(
                text = draft.content,
                selection = TextRange(draft.content.length),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(editorSurfaceColor),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !isZenMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = ::closeEditor,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surfaceVariant.copy(alpha = 0.72f))
                            .testTag("editor_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isEditingDraft) "رجوع مع حفظ التغييرات" else "العودة إلى مداد",
                            tint = palette.textPrimary,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (isEditingDraft) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                IconButton(
                                    onClick = { showCustomizeSheet = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                        .testTag("editor_options_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MoreVert,
                                        contentDescription = "خيارات الخاطرة",
                                        tint = palette.textPrimary,
                                    )
                                }
                                IconButton(
                                    onClick = ::redoEditorText,
                                    enabled = redoHistory.isNotEmpty(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                        .testTag("editor_redo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Redo,
                                        contentDescription = "إعادة الكتابة",
                                        tint = if (redoHistory.isNotEmpty()) palette.textPrimary else palette.textMuted.copy(alpha = 0.45f),
                                    )
                                }
                                IconButton(
                                    onClick = ::undoEditorText,
                                    enabled = undoHistory.isNotEmpty(),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                        .testTag("editor_undo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Undo,
                                        contentDescription = "تراجع عن الكتابة",
                                        tint = if (undoHistory.isNotEmpty()) palette.textPrimary else palette.textMuted.copy(alpha = 0.45f),
                                    )
                                }
                                Button(
                                    onClick = onFinishEditing,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.oliveAccent,
                                        contentColor = palette.onAccent,
                                    ),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier.testTag("editor_save_button"),
                                ) {
                                    Text("حفظ", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else {
                            IconButton(
                                onClick = { onUpdateDraft { it.copy(isPinned = !it.isPinned) } },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                    .testTag("reader_pin_button"),
                            ) {
                                Icon(
                                    imageVector = if (draft.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = if (draft.isPinned) "إلغاء التثبيت" else "تثبيت الخاطرة",
                                    tint = if (draft.isPinned) palette.goldAccent else palette.textPrimary,
                                )
                            }
                            IconButton(
                                onClick = ::copyDraft,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                    .testTag("reader_copy_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "نسخ الملاحظة",
                                    tint = palette.textPrimary,
                                )
                            }
                            IconButton(
                                onClick = onStartEditing,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                    .testTag("reader_edit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "تحرير الخاطرة",
                                    tint = palette.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(0.dp),
                color = editorSurfaceColor,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 22.dp,
                            end = 22.dp,
                            top = if (isZenMode) 28.dp else 22.dp,
                            bottom = 112.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.oliveAccent.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = isEditingDraft) { showCustomizeSheet = true },
                            ) {
                                Text(
                                    text = draft.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.oliveAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            draft.tags.take(2).forEach { tag ->
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent,
                                    maxLines = 1,
                                )
                            }
                            if (draft.tags.size > 2) {
                                Text(
                                    text = "+${MidadFormatting.toArabicDigits((draft.tags.size - 2).toString())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isEditingDraft && isSavingDraft) {
                                Text(
                                    text = "جارٍ الحفظ…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted,
                                    modifier = Modifier.testTag("editor_save_status"),
                                )
                            }
                            if (draft.isFavorite) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "مفضلة",
                                    tint = palette.danger,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    if (isEditingDraft) {
                        BasicTextField(
                            value = draft.title,
                            onValueChange = { nextTitle -> updateEditorText { it.copy(title = nextTitle) } },
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MidadLiteraryFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 40.sp,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Right,
                            ),
                            cursorBrush = SolidColor(palette.oliveAccent),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (draft.title.isEmpty()) {
                                        Text(
                                            text = "عنوان الملاحظة",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = MidadLiteraryFontFamily,
                                                fontSize = 27.sp,
                                                lineHeight = 40.sp,
                                            ),
                                            color = palette.textPrimary.copy(alpha = 0.86f),
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_title_input"),
                        )
                    } else if (draft.title.isNotBlank()) {
                        Text(
                            text = draft.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MidadLiteraryFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 40.sp,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Right,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reader_title"),
                        )
                    }

                    if (isEditingDraft) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("editor_category_choices"),
                        ) {
                            ReflectionCategory.entries.forEach { category ->
                                val selected = draft.category == category
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) palette.oliveAccent else palette.surface,
                                    border = BorderStroke(1.dp, if (selected) palette.oliveAccent else palette.border),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onUpdateDraft { it.copy(category = category) } }
                                        .testTag("editor_quick_category_${category.key}"),
                                ) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) palette.onAccent else palette.textMuted,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surface.copy(alpha = 0.76f),
                            border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = {
                                        val field = contentFieldValue
                                        val start = field.selection.min
                                        val end = field.selection.max
                                        val selected = field.text.substring(start, end)
                                        val replacement = "**$selected**"
                                        updateEditorText { current ->
                                            current.copy(content = current.content.replaceRange(start, end, replacement))
                                        }
                                        contentFieldValue = field.copy(
                                            text = field.text.replaceRange(start, end, replacement),
                                            selection = TextRange(start + 2, start + replacement.length - 2),
                                        )
                                    },
                                    modifier = Modifier.testTag("editor_bold_button"),
                                ) {
                                    Text("B", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                }
                                TextButton(
                                    onClick = {
                                        val field = contentFieldValue
                                        val cursor = field.selection.end
                                        val lineStart = field.text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)) + 1
                                        val prefix = "• "
                                        if (!field.text.startsWith(prefix, lineStart)) {
                                            updateEditorText { current ->
                                                current.copy(content = current.content.substring(0, lineStart) + prefix + current.content.substring(lineStart))
                                            }
                                            fun shifted(offset: Int) = offset + if (offset >= lineStart) prefix.length else 0
                                            contentFieldValue = field.copy(
                                                text = field.text.substring(0, lineStart) + prefix + field.text.substring(lineStart),
                                                selection = TextRange(shifted(field.selection.start), shifted(field.selection.end)),
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("editor_bullet_button"),
                                ) {
                                    Text("•", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                }
                                Text(
                                    text = "${MidadFormatting.toArabicDigits(draft.content.length.toString())} حرف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted,
                                )
                            }
                        }
                        BasicTextField(
                            value = contentFieldValue,
                            onValueChange = { nextBody ->
                                contentFieldValue = nextBody
                                updateEditorText { it.copy(content = nextBody.text) }
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = MidadLiteraryFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 40.sp,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Right,
                            ),
                            cursorBrush = SolidColor(palette.oliveAccent),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (draft.content.isEmpty()) {
                                        Text(
                                            text = "اكتب ما يجول في خاطرك…",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = MidadLiteraryFontFamily,
                                                fontSize = 20.sp,
                                                lineHeight = 40.sp,
                                                textAlign = TextAlign.Right,
                                            ),
                                            color = palette.textMuted.copy(alpha = 0.62f),
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 460.dp)
                                .testTag("editor_content_input"),
                        )
                    } else if (draft.content.isNotBlank()) {
                        Text(
                            text = markdownBoldText(draft.content),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = MidadLiteraryFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 40.sp,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Right,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 460.dp)
                                .testTag("reader_content"),
                        )
                    }

                    val wordsArabic = MidadFormatting.toArabicDigits(draft.wordCount.toString())
                    val minutesArabic = MidadFormatting.toArabicDigits(draft.estimatedReadingMinutes.toString())
                    val charactersArabic = MidadFormatting.toArabicDigits(draft.content.length.toString())
                    Text(
                        text = if (isEditingDraft) {
                            "$charactersArabic حرف · تُحفظ تلقائيًا"
                        } else {
                            "$wordsArabic كلمة · $minutesArabic د"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !isZenMode && isEditingDraft,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.surfaceVariant.copy(alpha = 0.90f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, palette.border.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(0.88f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    IconButton(
                        onClick = { showCustomizeSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_customize_button"),
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = "لون الورقة والوسوم", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = onToggleZenMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_zen_button"),
                    ) {
                        Icon(Icons.Rounded.Draw, contentDescription = "وضع الكتابة المريح", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            if (draft.title.isBlank() && draft.content.isBlank()) {
                                Toast.makeText(context, "اكتب نصاً أولاً للمشاركة", Toast.LENGTH_SHORT).show()
                            } else {
                                MidadShareHelper.shareReflectionAsText(context, draft)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_share_text_button"),
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "مشاركة النص", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            if (draft.title.isBlank() && draft.content.isBlank()) {
                                Toast.makeText(context, "اكتب نصاً أولاً لتصدير البطاقة", Toast.LENGTH_SHORT).show()
                            } else {
                                val ok = MidadShareHelper.exportAndShareReflectionCard(context, draft, palette)
                                if (!ok) Toast.makeText(context, "تعذر تصدير البطاقة", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_export_card_button"),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = "مشاركة بطاقة فنية", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            onFinishEditing()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_finish_button"),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "إنهاء التحرير والعودة للقراءة", tint = palette.oliveAccent)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isZenMode && !isEditingDraft,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.surfaceVariant.copy(alpha = 0.90f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, palette.border.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(0.72f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    IconButton(
                        onClick = onToggleZenMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_fullscreen_button"),
                    ) {
                        Icon(Icons.Outlined.Fullscreen, contentDescription = "قراءة بملء الشاشة", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            if (draft.title.isBlank() && draft.content.isBlank()) {
                                Toast.makeText(context, "اكتب نصاً أولاً للمشاركة", Toast.LENGTH_SHORT).show()
                            } else {
                                MidadShareHelper.shareReflectionAsText(context, draft)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_share_text_button"),
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "مشاركة النص", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = {
                            if (draft.title.isBlank() && draft.content.isBlank()) {
                                Toast.makeText(context, "اكتب نصاً أولاً لتصدير البطاقة", Toast.LENGTH_SHORT).show()
                            } else {
                                val ok = MidadShareHelper.exportAndShareReflectionCard(context, draft, palette)
                                if (!ok) Toast.makeText(context, "تعذر تصدير البطاقة", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_export_card_button"),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = "مشاركة بطاقة فنية", tint = palette.textPrimary)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isZenMode && isEditingDraft,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = editorSurfaceColor.copy(alpha = 0.97f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button, onClick = onToggleZenMode)
                            .padding(horizontal = 14.dp)
                            .testTag("editor_exit_zen_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FullscreenExit,
                            contentDescription = "إنهاء ملء الشاشة",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("إنهاء", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    }

                    VerticalDivider(modifier = Modifier.height(22.dp), color = palette.border)

                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button) {
                                onSaveNow()
                                Toast.makeText(context, "تم الحفظ", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("editor_zen_save_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "حفظ التغييرات",
                            tint = palette.oliveAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "حفظ",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.oliveAccent,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isZenMode && !isEditingDraft,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = editorSurfaceColor.copy(alpha = 0.97f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, palette.border.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button, onClick = onToggleZenMode)
                            .padding(horizontal = 14.dp)
                            .testTag("reader_exit_zen_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FullscreenExit,
                            contentDescription = "إنهاء القراءة بملء الشاشة",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("إنهاء", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                    }

                    VerticalDivider(modifier = Modifier.height(22.dp), color = palette.border)

                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.Button, onClick = onStartEditing)
                            .padding(horizontal = 14.dp)
                            .testTag("reader_zen_edit_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "تحرير الخاطرة",
                            tint = palette.oliveAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("تحرير", style = MaterialTheme.typography.labelLarge, color = palette.oliveAccent)
                    }
                }
            }
        }

    }

        // Customization & entry options bottom sheet
    if (isEditingDraft && showCustomizeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            sheetState = sheetState,
            containerColor = palette.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = "تنسيق الخاطرة والوسوم",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                )

                // Quick actions: Pin, Favorite, Archive, Delete
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SheetActionToggle(
                        label = if (draft.isPinned) "مثبتة" else "تثبيت",
                        active = draft.isPinned,
                        icon = if (draft.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        activeColor = palette.goldAccent,
                        onClick = { onUpdateDraft { it.copy(isPinned = !it.isPinned) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_pin_button"),
                    )
                    SheetActionToggle(
                        label = "مفضلة",
                        active = draft.isFavorite,
                        icon = if (draft.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        activeColor = palette.danger,
                        onClick = { onUpdateDraft { it.copy(isFavorite = !it.isFavorite) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_favorite_button"),
                    )
                    SheetActionToggle(
                        label = if (draft.isArchived) "نشطة" else "أرشفة",
                        active = draft.isArchived,
                        icon = if (draft.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                        activeColor = palette.oliveAccent,
                        onClick = { onUpdateDraft { it.copy(isArchived = !it.isArchived) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_archive_button"),
                    )
                    if (draft.id > 0L) {
                        SheetActionToggle(
                            label = "حذف",
                            active = false,
                            icon = Icons.Outlined.DeleteOutline,
                            activeColor = palette.danger,
                            inactiveTint = palette.danger,
                            onClick = {
                                showCustomizeSheet = false
                                showDeleteConfirmation = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_delete_button"),
                        )
                    }
                }

                // Category selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "التصنيف",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textMuted,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReflectionCategory.entries.forEach { category ->
                            val selected = draft.category == category
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateDraft { it.copy(category = category) } },
                                label = {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.oliveAccent,
                                    selectedLabelColor = palette.onAccent,
                                    containerColor = palette.surfaceVariant,
                                    labelColor = palette.textPrimary,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = palette.border,
                                    selectedBorderColor = palette.oliveAccent,
                                ),
                                modifier = Modifier.testTag("editor_category_${category.key}"),
                            )
                        }
                    }
                }

                // Card tone swatches
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "لون الورق",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textMuted,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ReflectionCardTone.entries.forEach { tone ->
                            val selected = draft.cardTone == tone
                            val toneColor = palette.colorForTone(tone)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.RadioButton) {
                                        onUpdateDraft { it.copy(cardTone = tone) }
                                    }
                                    .testTag("editor_tone_${tone.key}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(toneColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) palette.oliveAccent else palette.border,
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = tone.label,
                                            tint = palette.oliveAccent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Tags management
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الوسوم",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textMuted,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newTagInput,
                            onValueChange = { newTagInput = it },
                            placeholder = { Text("إضافة وسم جديد...") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.oliveAccent,
                                unfocusedBorderColor = palette.border,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_tag_input"),
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    if (newTagInput.trim().isNotEmpty()) {
                                        onAddTag(newTagInput)
                                        newTagInput = ""
                                    }
                                }
                                .testTag("editor_add_tag_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "إضافة وسم",
                                    tint = palette.oliveAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "وسم",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary,
                                )
                            }
                        }
                    }

                    if (draft.tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            draft.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.surfaceVariant,
                                    border = BorderStroke(1.dp, palette.border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "إزالة الوسم",
                                            tint = palette.textMuted,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { onRemoveTag(tag) },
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

    if (isEditingDraft && showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "حذف التدوينة",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                )
            },
            text = {
                Text(
                    text = "هل تريد حذف هذه الخاطرة نهائياً؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete(draft.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.danger,
                        contentColor = palette.onAccent,
                    ),
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("إلغاء", color = palette.textMuted)
                }
            },
        )
    }
}

@Composable
private fun SheetActionToggle(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inactiveTint: androidx.compose.ui.graphics.Color = MidadThemeTokens.palette.textMuted,
) {
    val palette = MidadThemeTokens.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) activeColor.copy(alpha = 0.14f) else palette.surfaceVariant,
        border = BorderStroke(1.dp, if (active) activeColor else palette.border),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeColor else inactiveTint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) activeColor else palette.textPrimary,
            )
        }
    }
}
