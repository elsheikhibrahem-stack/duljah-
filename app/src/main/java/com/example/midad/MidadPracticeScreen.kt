package com.example.midad

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun MidadPracticeScreen(
    practices: List<DailyPracticeTracker>,
    completedCount: Int,
    overallProgressFraction: Float,
    onAddPractice: (String, Int) -> Unit,
    onEditPractice: (DailyPracticeTracker, String, Int) -> Unit,
    onIncrement: (DailyPracticeTracker) -> Unit,
    onDecrement: (DailyPracticeTracker) -> Unit,
    onReset: (DailyPracticeTracker) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MidadThemeTokens.palette
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var editingTracker by remember { mutableStateOf<DailyPracticeTracker?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        if (practices.isEmpty()) {
            Box(
                modifier = Modifier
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
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(palette.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = "تتبع الأذكار والتأمل اليومي",
                                tint = palette.oliveAccent,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            text = "لا توجد أوراد أو بنود تأمل يومية بعد",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "أضف بنفسك ما تريد المواظبة عليه يومياً من ذكر أو تأمل وحدد العدد المستهدف لكل بند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.oliveAccent,
                                contentColor = palette.onAccent,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("midad_empty_add_practice_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إضافة ذكر أو تأمل يومي")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "daily_summary_card") {
                    DailyPracticeSummaryCard(
                        totalCount = practices.size,
                        completedCount = completedCount,
                        overallProgressFraction = overallProgressFraction,
                        onOpenAdd = { showAddDialog = true },
                    )
                }

                items(practices, key = { it.id }) { tracker ->
                    DailyPracticeItemCard(
                        tracker = tracker,
                        onIncrement = { onIncrement(tracker) },
                        onDecrement = { onDecrement(tracker) },
                        onReset = { onReset(tracker) },
                        onEdit = { editingTracker = tracker },
                        onDelete = { onDelete(tracker.id) },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        PracticeEntryDialog(
            dialogTitle = "إضافة بند يومي جديد",
            initialTitle = "",
            initialTarget = "",
            confirmLabel = "إضافة",
            onDismiss = { showAddDialog = false },
            onConfirm = { title, target ->
                onAddPractice(title, target)
                showAddDialog = false
            },
        )
    }

    editingTracker?.let { tracker ->
        PracticeEntryDialog(
            dialogTitle = "تعديل البند اليومي",
            initialTitle = tracker.title,
            initialTarget = tracker.targetCount.toString(),
            confirmLabel = "حفظ التعديل",
            onDismiss = { editingTracker = null },
            onConfirm = { title, target ->
                onEditPractice(tracker, title, target)
                editingTracker = null
            },
        )
    }
}

@Composable
private fun DailyPracticeSummaryCard(
    totalCount: Int,
    completedCount: Int,
    overallProgressFraction: Float,
    onOpenAdd: () -> Unit,
) {
    val palette = MidadThemeTokens.palette
    val animatedFraction by animateFloatAsState(
        targetValue = overallProgressFraction,
        animationSpec = tween(durationMillis = 320),
        label = "daily_overall_progress",
    )
    val percent = (animatedFraction * 100f).roundToInt().coerceIn(0, 100)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "نسبة الإتمام اليومية",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "أُتم ${MidadFormatting.toArabicDigits(completedCount.toString())} من ${MidadFormatting.toArabicDigits(totalCount.toString())} اليوم",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${MidadFormatting.toArabicDigits(percent.toString())}٪",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.oliveAccent,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.oliveAccent,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onOpenAdd)
                            .testTag("midad_add_practice_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "إضافة بند يومي",
                                tint = palette.onAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "إضافة",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.onAccent,
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = palette.oliveAccent,
                trackColor = palette.surfaceVariant,
            )
        }
    }
}

@Composable
private fun DailyPracticeItemCard(
    tracker: DailyPracticeTracker,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = MidadThemeTokens.palette
    val animatedProgress by animateFloatAsState(
        targetValue = tracker.progressFraction,
        animationSpec = tween(durationMillis = 250),
        label = "tracker_item_progress",
    )
    val cardColor by animateColorAsState(
        targetValue = if (tracker.isCompletedToday) palette.cardToneOliveMist else palette.surface,
        animationSpec = tween(durationMillis = 250),
        label = "tracker_card_bg",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (tracker.isCompletedToday) palette.oliveAccent.copy(alpha = 0.55f) else palette.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onIncrement)
            .testTag("practice_card_${tracker.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (tracker.isCompletedToday) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "مكتمل اليوم",
                            tint = palette.oliveAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = tracker.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "${MidadFormatting.toArabicDigits(tracker.currentCount.toString())} / ${MidadFormatting.toArabicDigits(tracker.targetCount.toString())}",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (tracker.isCompletedToday) palette.oliveAccent else palette.goldAccent,
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (tracker.isCompletedToday) palette.oliveAccent else palette.goldAccent,
                trackColor = palette.surfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.oliveAccent,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onIncrement)
                            .testTag("practice_increment_${tracker.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "زيادة العداد",
                                tint = palette.onAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "+١",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.onAccent,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("practice_decrement_${tracker.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "إنقاص العداد",
                            tint = palette.textPrimary,
                        )
                    }

                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("practice_reset_${tracker.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "تصفير العداد",
                            tint = palette.textMuted,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("practice_edit_${tracker.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "تعديل البند",
                            tint = palette.textMuted,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("practice_delete_${tracker.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف البند",
                            tint = palette.danger,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeEntryDialog(
    dialogTitle: String,
    initialTitle: String,
    initialTarget: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit,
) {
    val palette = MidadThemeTokens.palette
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var targetText by rememberSaveable { mutableStateOf(initialTarget) }

    val parsedTarget = targetText.trim().toIntOrNull()
    val canConfirm = title.trim().isNotEmpty() && parsedTarget != null && parsedTarget > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = dialogTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الذكر أو التأمل اليومي") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.oliveAccent,
                        unfocusedBorderColor = palette.border,
                        focusedLabelColor = palette.oliveAccent,
                        unfocusedLabelColor = palette.textMuted,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_dialog_title_input"),
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            targetText = input
                        }
                    },
                    label = { Text("العدد المستهدف اليومي") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.oliveAccent,
                        unfocusedBorderColor = palette.border,
                        focusedLabelColor = palette.oliveAccent,
                        unfocusedLabelColor = palette.textMuted,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_dialog_target_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = parsedTarget ?: return@Button
                    onConfirm(title.trim(), target)
                },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.oliveAccent,
                    contentColor = palette.onAccent,
                ),
                modifier = Modifier.testTag("practice_dialog_confirm_button"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("practice_dialog_cancel_button"),
            ) {
                Text("إلغاء", color = palette.textMuted)
            }
        },
    )
}
