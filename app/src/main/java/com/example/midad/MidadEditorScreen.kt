package com.example.midad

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MidadEditorScreen(
    draft: ReflectionEntry,
    isZenMode: Boolean,
    isSavingDraft: Boolean,
    onClose: () -> Unit,
    onSaveNow: () -> Unit,
    onToggleZenMode: () -> Unit,
    onUpdateDraft: ((ReflectionEntry) -> ReflectionEntry) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (isZenMode) {
            onToggleZenMode()
        } else {
            onClose()
        }
    }

    val palette = MidadThemeTokens.palette
    val context = LocalContext.current
    var newTagInput by rememberSaveable { mutableStateOf("") }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }

    val editorSurfaceColor by animateColorAsState(
        targetValue = palette.colorForTone(draft.cardTone),
        animationSpec = tween(durationMillis = 250),
        label = "editor_tone_bg",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        AnimatedVisibility(
            visible = !isZenMode,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                // Top action toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = palette.textPrimary,
                            )
                        }
                        Text(
                            text = if (isSavingDraft) "جارٍ الحفظ..." else "محرر مِداد",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateDraft { it.copy(isPinned = !it.isPinned) } },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_pin_button"),
                        ) {
                            Icon(
                                imageVector = if (draft.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                contentDescription = "تثبيت",
                                tint = if (draft.isPinned) palette.goldAccent else palette.textMuted,
                            )
                        }
                        IconButton(
                            onClick = { onUpdateDraft { it.copy(isFavorite = !it.isFavorite) } },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_favorite_button"),
                        ) {
                            Icon(
                                imageVector = if (draft.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "مفضلة",
                                tint = if (draft.isFavorite) palette.danger else palette.textMuted,
                            )
                        }
                        IconButton(
                            onClick = { onUpdateDraft { it.copy(isArchived = !it.isArchived) } },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_archive_button"),
                        ) {
                            Icon(
                                imageVector = if (draft.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (draft.isArchived) "إلغاء الأرشفة" else "أرشفة",
                                tint = if (draft.isArchived) palette.oliveAccent else palette.textMuted,
                            )
                        }
                        IconButton(
                            onClick = onToggleZenMode,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_zen_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fullscreen,
                                contentDescription = "وضع التركيز",
                                tint = palette.oliveAccent,
                            )
                        }
                        if (draft.id > 0L) {
                            IconButton(
                                onClick = { showDeleteConfirmation = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("editor_delete_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "حذف",
                                    tint = palette.danger,
                                )
                            }
                        }
                    }
                }

                // Category, card tone, and tags panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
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
                                    containerColor = palette.surface,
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "لون البطاقة:",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ReflectionCardTone.entries.forEach { tone ->
                                val selected = draft.cardTone == tone
                                val toneColor = palette.colorForTone(tone)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(toneColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) palette.oliveAccent else palette.border,
                                            shape = CircleShape,
                                        )
                                        .clickable(role = Role.RadioButton) {
                                            onUpdateDraft { it.copy(cardTone = tone) }
                                        }
                                        .testTag("editor_tone_${tone.key}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = tone.label,
                                            tint = palette.oliveAccent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic custom tags input + user's tags for this entry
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
                            modifier = Modifier
                                .height(48.dp)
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
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            draft.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = palette.surfaceVariant,
                                    border = BorderStroke(1.dp, palette.border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "إزالة الوسم",
                                            tint = palette.textMuted,
                                            modifier = Modifier
                                                .size(16.dp)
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

        if (isZenMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.surfaceVariant,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(role = Role.Button, onClick = onToggleZenMode)
                        .testTag("editor_exit_zen_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FullscreenExit,
                            contentDescription = "إنهاء وضع التركيز",
                            tint = palette.oliveAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "إنهاء التركيز",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }

        // Calm paper writing canvas
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = editorSurfaceColor,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BasicTextField(
                    value = draft.title,
                    onValueChange = { nextTitle -> onUpdateDraft { it.copy(title = nextTitle) } },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.oliveAccent),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (draft.title.isEmpty()) {
                                Text(
                                    text = "عنوان الخاطرة أو الإشراقة...",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.textMuted.copy(alpha = 0.55f),
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input"),
                )

                HorizontalDivider(color = palette.border.copy(alpha = 0.7f))

                BasicTextField(
                    value = draft.content,
                    onValueChange = { nextBody -> onUpdateDraft { it.copy(content = nextBody) } },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.oliveAccent),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (draft.content.isEmpty()) {
                                Text(
                                    text = "اكتب خاطرتك أو تأملك هنا بهدوء...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textMuted.copy(alpha = 0.55f),
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .testTag("editor_content_input"),
                )
            }
        }

        // Bottom metrics & share / export bar (hidden during Zen mode)
        AnimatedVisibility(
            visible = !isZenMode,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        ) {
            Surface(
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        val wordsArabic = MidadFormatting.toArabicDigits(draft.wordCount.toString())
                        val minutesArabic = MidadFormatting.toArabicDigits(draft.estimatedReadingMinutes.toString())
                        Text(
                            text = "$wordsArabic كلمة · قراءة $minutesArabic د",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "مشاركة النص",
                                tint = palette.textPrimary,
                            )
                        }

                        IconButton(
                            onClick = {
                                if (draft.title.isBlank() && draft.content.isBlank()) {
                                    Toast.makeText(context, "اكتب نصاً أولاً لتصدير البطاقة", Toast.LENGTH_SHORT).show()
                                } else {
                                    val ok = MidadShareHelper.exportAndShareReflectionCard(context, draft, palette)
                                    if (!ok) {
                                        Toast.makeText(context, "تعذر تصدير البطاقة", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_export_card_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "مشاركة بطاقة فنية",
                                tint = palette.goldAccent,
                            )
                        }

                        Button(
                            onClick = {
                                onSaveNow()
                                onClose()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.oliveAccent,
                                contentColor = palette.onAccent,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("editor_save_button"),
                        ) {
                            Text("حفظ", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirmation) {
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
