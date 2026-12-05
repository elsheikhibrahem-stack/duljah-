package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DuljahSettings
import com.example.model.TasbihState
import com.example.ui.components.DuljahCard
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens

val DEFAULT_TASBIH_PHRASES = listOf(
    "سبحان الله",
    "الحمد لله",
    "لا إله إلا الله",
    "الله أكبر",
    "أستغفر الله العظيم",
    "اللهم صلِّ على سيدنا محمد",
    "تسبيح حر",
)

val TASBIH_TARGETS = listOf(33, 99, 100, 1000, 0)

@Composable
fun TasbihScreen(
    tasbihState: TasbihState,
    settings: DuljahSettings,
    todayTotal: Int,
    onBack: () -> Unit,
    onTapTasbih: (onRoundCompleted: () -> Unit) -> Unit,
    onUndoTap: () -> Unit,
    onResetSession: (resetRounds: Boolean) -> Unit,
    onSelectPhrase: (String) -> Unit,
    onSelectTarget: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    var showCustomPhraseDialog by remember { mutableStateOf(false) }
    var customPhraseInput by remember(tasbihState.phrase) { mutableStateOf(tasbihState.phrase) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tasbih_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = colors.text,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "السبحة والتسبيح",
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            color = colors.text,
                        )
                        Text(
                            text = "مجموع اليوم: ${toArabicIndic(todayTotal)} · الدورات: ${toArabicIndic(tasbihState.rounds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.gold,
                        )
                    }
                    IconButton(
                        onClick = { showCustomPhraseDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tasbih_custom_phrase_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "تخصيص الذكر",
                            tint = colors.gold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DEFAULT_TASBIH_PHRASES.forEach { phrase ->
                    val selected = tasbihState.phrase == phrase
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPhrase(phrase) },
                        label = { Text(phrase, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.gold.copy(alpha = 0.2f),
                            selectedLabelColor = colors.gold,
                            containerColor = colors.surface,
                            labelColor = colors.muted,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.border,
                            selectedBorderColor = colors.gold,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TASBIH_TARGETS.forEach { target ->
                    val selected = tasbihState.target == target
                    val label = if (target == 0) "مفتوح ∞" else toArabicIndic(target)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTarget(target) },
                        label = { Text("الهدف: $label", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.success.copy(alpha = 0.2f),
                            selectedLabelColor = colors.success,
                            containerColor = colors.surface,
                            labelColor = colors.muted,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.border,
                            selectedBorderColor = colors.success,
                        ),
                    )
                }
            }

            DuljahCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text(
                        text = tasbihState.phrase,
                        fontFamily = AmiriFontFamily,
                        fontSize = 28.sp,
                        lineHeight = 40.sp,
                        color = colors.gold,
                        textAlign = TextAlign.Center,
                    )

                    val sweepFraction = if (tasbihState.target > 0) {
                        (tasbihState.currentCount.toFloat() / tasbihState.target.toFloat()).coerceIn(0f, 1f)
                    } else {
                        1f
                    }

                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceAlt)
                            .clickable {
                                performGentleHaptic(settings.haptics, view, haptic, strong = false)
                                onTapTasbih {
                                    performGentleHaptic(settings.haptics, view, haptic, strong = true)
                                }
                            }
                            .testTag("tasbih_tap_circle"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            drawArc(
                                color = colors.border,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                            )
                            if (tasbihState.target > 0 && sweepFraction > 0f) {
                                drawArc(
                                    color = colors.gold,
                                    startAngle = -90f,
                                    sweepAngle = 360f * sweepFraction,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = toArabicIndic(tasbihState.currentCount),
                                fontFamily = AmiriFontFamily,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.text,
                            )
                            Text(
                                text = if (tasbihState.target > 0) {
                                    "من ${toArabicIndic(tasbihState.target)}"
                                } else {
                                    "تسبيح مفتوح"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onUndoTap,
                            enabled = tasbihState.currentCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tasbih_undo_button"),
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, tint = colors.text)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تراجع", color = colors.text)
                        }
                        OutlinedButton(
                            onClick = { onResetSession(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tasbih_reset_button"),
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, tint = colors.danger)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصفير", color = colors.danger)
                        }
                    }
                }
            }
        }
    }

    if (showCustomPhraseDialog) {
        AlertDialog(
            onDismissRequest = { showCustomPhraseDialog = false },
            containerColor = colors.surface,
            title = { Text("تخصيص صيغة التسبيح", color = colors.text) },
            text = {
                OutlinedTextField(
                    value = customPhraseInput,
                    onValueChange = { customPhraseInput = it },
                    singleLine = true,
                    placeholder = { Text("مثال: سبحان الله وبحمده", color = colors.muted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectPhrase(customPhraseInput)
                        showCustomPhraseDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.gold,
                        contentColor = colors.onGold,
                    ),
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPhraseDialog = false }) {
                    Text("إلغاء", color = colors.muted)
                }
            },
        )
    }
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
