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
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    var showCustomizeSheet by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }

    val editorSurfaceColor by animateColorAsState(
        targetValue = palette.colorForTone(draft.cardTone),
        animationSpec = tween(durationMillis = 250),
        label = "editor_tone_bg",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal, clutter-free top bar (hidden in Full-Screen / Zen mode)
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.Button) { showCustomizeSheet = true }
                                .testTag("editor_customize_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = "تنسيق ووسوم",
                                    tint = palette.oliveAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "تنسيق / وسم",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary,
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleZenMode,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("editor_zen_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fullscreen,
                                contentDescription = "ملء الشاشة",
                                tint = palette.oliveAccent,
                            )
                        }
                    }
                }
            }

            // Full-height writing & reading canvas
            Surface(
                shape = if (isZenMode) {
                    RoundedCornerShape(0.dp)
                } else {
                    RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                },
                color = editorSurfaceColor,
                border = if (isZenMode) null else BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = if (isZenMode) 0.dp else 4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 22.dp,
                            end = 22.dp,
                            top = if (isZenMode) 28.dp else 18.dp,
                            bottom = if (isZenMode) 96.dp else 28.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Compact non-intrusive metadata indicators (tappable to open customization sheet)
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
                                    .clickable { if (!isZenMode) showCustomizeSheet = true },
                            ) {
                                Text(
                                    text = draft.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.oliveAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }

                            draft.tags.take(3).forEach { tag ->
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent,
                                )
                            }
                            if (draft.tags.size > 3) {
                                Text(
                                    text = "+${MidadFormatting.toArabicDigits((draft.tags.size - 3).toString())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (draft.isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "مثبتة",
                                    tint = palette.goldAccent,
                                    modifier = Modifier.size(16.dp),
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
                            if (draft.isArchived) {
                                Icon(
                                    imageVector = Icons.Outlined.Archive,
                                    contentDescription = "مؤرشفة",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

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

                    HorizontalDivider(color = palette.border.copy(alpha = 0.55f))

                    BasicTextField(
                        value = draft.content,
                        onValueChange = { nextBody -> onUpdateDraft { it.copy(content = nextBody) } },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = palette.textPrimary,
                            fontSize = 17.sp,
                            lineHeight = 30.sp,
                        ),
                        cursorBrush = SolidColor(palette.oliveAccent),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (draft.content.isEmpty()) {
                                    Text(
                                        text = "اكتب خاطرتك أو وردك هنا بهدوء...",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 17.sp,
                                            lineHeight = 30.sp,
                                        ),
                                        color = palette.textMuted.copy(alpha = 0.55f),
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
                }
            }

            // Compact bottom bar (hidden during Full-Screen / Zen mode)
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
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val wordsArabic = MidadFormatting.toArabicDigits(draft.wordCount.toString())
                        val minutesArabic = MidadFormatting.toArabicDigits(draft.estimatedReadingMinutes.toString())
                        Text(
                            text = "$wordsArabic كلمة · $minutesArabic د",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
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

                            Spacer(modifier = Modifier.width(4.dp))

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

        // Lightweight floating controls pill in Full-Screen / Zen mode
        AnimatedVisibility(
            visible = isZenMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.surface.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, palette.border),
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
                        Text(
                            text = "إنهاء",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(22.dp),
                        color = palette.border,
                    )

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
    }

    // Customization & entry options bottom sheet
    if (showCustomizeSheet) {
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
