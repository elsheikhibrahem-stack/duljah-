package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DuljahSettings
import com.example.model.TasbihState
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import kotlinx.coroutines.launch

val DEFAULT_TASBIH_PHRASES = listOf(
    "سبحان الله",
    "الحمد لله",
    "لا إله إلا الله",
    "الله أكبر",
    "سبحان الله وبحمده",
    "أستغفر الله العظيم",
    "لا حول ولا قوة إلا بالله",
    "اللهم صلِّ على سيدنا محمد",
    "تسبيح حر",
)

val TASBIH_TARGETS = listOf(0, 33, 99, 100, 1000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    tasbihState: TasbihState,
    settings: DuljahSettings,
    todayTotal: Int,
    onBack: () -> Unit,
    onToggleTheme: (() -> Unit)? = null,
    onTapTasbih: (onRoundCompleted: () -> Unit) -> Unit,
    onUndoTap: () -> Unit,
    onResetSession: (resetRounds: Boolean) -> Unit,
    onSelectPhrase: (String) -> Unit,
    onSelectTarget: (Int) -> Unit,
    onLockModeChanged: (Boolean, (() -> Unit)?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showPhraseSheet by rememberSaveable { mutableStateOf(false) }
    var showTargetSheet by rememberSaveable { mutableStateOf(false) }
    var showHistoryDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomPhraseDialog by rememberSaveable { mutableStateOf(false) }
    var isScreenLocked by rememberSaveable { mutableStateOf(false) }
    var customPhraseInput by remember(tasbihState.phrase) {
        mutableStateOf(if (tasbihState.phrase == "تسبيح حر") "" else tasbihState.phrase)
    }

    val countPulseScale = remember { Animatable(1f) }
    val tapAreaInteraction = remember { MutableInteractionSource() }
    val incrementTasbih = {
        performGentleHaptic(settings.haptics, view, haptic, strong = false)
        scope.launch {
            countPulseScale.snapTo(1f)
            countPulseScale.animateTo(1.07f, tween(durationMillis = 65))
            countPulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
        onTapTasbih {
            performGentleHaptic(settings.haptics, view, haptic, strong = true)
        }
    }
    val latestLockModeChanged by rememberUpdatedState(onLockModeChanged)
    val latestIncrementTasbih by rememberUpdatedState(incrementTasbih)

    SideEffect {
        latestLockModeChanged(
            isScreenLocked,
            latestIncrementTasbih.takeIf { isScreenLocked },
        )
    }
    DisposableEffect(Unit) {
        onDispose { latestLockModeChanged(false, null) }
    }

    val hasSelectedPhrase = tasbihState.phrase.isNotBlank() && tasbihState.phrase != "تسبيح حر"
    val phraseChipLabel = if (hasSelectedPhrase) tasbihState.phrase else "اختر ذكرًا"
    val targetChipLabel = if (tasbihState.target == 0) {
        "بلا عدد محدد"
    } else {
        "الهدف: ${toArabicIndic(tasbihState.target)}"
    }
    val counterColor = if (colors.isDark) colors.goldLight else colors.emerald

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.background),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Clean minimal top header matching the spacious Tasbih layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                        Text(
                            text = "المسبحة",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isScreenLocked = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tasbih_lock_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "قفل الشاشة للعدّ بالأزرار",
                                tint = colors.text,
                            )
                        }
                        IconButton(
                            onClick = { showHistoryDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tasbih_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "سجل التسبيح",
                                tint = colors.text,
                            )
                        }
                        if (onToggleTheme != null) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("tasbih_theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (colors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (colors.isDark) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                    tint = colors.text,
                                )
                            }
                        }
                    }
                }

                // Centered selector pills row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 220.dp)
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable { showPhraseSheet = true }
                            .testTag("tasbih_phrase_picker_chip"),
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (hasSelectedPhrase) colors.gold else colors.border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = phraseChipLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Outlined.FormatQuote,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable { showTargetSheet = true }
                            .testTag("tasbih_target_picker_chip"),
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (tasbihState.target > 0) colors.emerald else colors.border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = targetChipLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Outlined.Flag,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Full-screen spacious tap-anywhere counting stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = tapAreaInteraction,
                            indication = ripple(color = counterColor.copy(alpha = 0.14f)),
                            onClick = { incrementTasbih() },
                        )
                        .testTag("tasbih_tap_area"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (hasSelectedPhrase) {
                            Text(
                                text = tasbihState.phrase,
                                fontFamily = AmiriFontFamily,
                                fontSize = 27.sp,
                                lineHeight = 38.sp,
                                color = colors.gold,
                                textAlign = TextAlign.Center,
                            )
                        }

                        Text(
                            text = toArabicIndic(tasbihState.currentCount),
                            fontFamily = AmiriFontFamily,
                            fontSize = 84.sp,
                            lineHeight = 96.sp,
                            fontWeight = FontWeight.Medium,
                            color = counterColor,
                            modifier = Modifier.graphicsLayer {
                                scaleX = countPulseScale.value
                                scaleY = countPulseScale.value
                            },
                        )

                        if (tasbihState.target > 0) {
                            val progress = (tasbihState.currentCount.toFloat() / tasbihState.target.toFloat())
                                .coerceIn(0f, 1f)
                            Text(
                                text = "من ${toArabicIndic(tasbihState.target)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.muted,
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = counterColor,
                                trackColor = colors.border.copy(alpha = 0.45f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .width(150.dp)
                                    .height(4.dp)
                                    .clip(CircleShape),
                            )
                        }

                        if (tasbihState.rounds > 0) {
                            Text(
                                text = "الدورات: ${toArabicIndic(tasbihState.rounds)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.gold,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "اضغط في أي مكان للعدّ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Bottom wide action buttons row (Undo / Reset)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onUndoTap,
                        enabled = tasbihState.currentCount > 0,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (tasbihState.currentCount > 0) colors.border else colors.border.copy(alpha = 0.5f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surface,
                            disabledContainerColor = colors.surface.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tasbih_undo_button"),
                    ) {
                        Text(
                            text = "تراجع",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (tasbihState.currentCount > 0) colors.text else colors.muted.copy(alpha = 0.5f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = null,
                            tint = if (tasbihState.currentCount > 0) colors.text else colors.muted.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    OutlinedButton(
                        onClick = { onResetSession(true) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tasbih_reset_button"),
                    ) {
                        Text(
                            text = "تصفير",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            if (isScreenLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(isScreenLocked) {
                            detectTapGestures(
                                onTap = { incrementTasbih() },
                                onLongPress = { isScreenLocked = false },
                            )
                        }
                        .testTag("tasbih_locked_overlay"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = Color(0xff3c3c3c),
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "اضغط مطولًا للفتح",
                            color = Color(0xff3c3c3c),
                            fontSize = 18.sp,
                        )
                        Spacer(modifier = Modifier.height(64.dp))
                        Text(
                            text = toArabicIndic(tasbihState.currentCount),
                            fontFamily = AmiriFontFamily,
                            fontSize = 84.sp,
                            lineHeight = 96.sp,
                            color = Color(0xff3c3c3c),
                        )
                    }
                }
            }
        }
    }

    if (showPhraseSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPhraseSheet = false },
            sheetState = sheetState,
            containerColor = colors.surface,
            contentColor = colors.text,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                            text = "اختر ذكرًا للتسبيح",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.text,
                        )
                        IconButton(
                            onClick = { showPhraseSheet = false },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                    ) {
                        items(DEFAULT_TASBIH_PHRASES) { phrase ->
                            val isSelected = tasbihState.phrase == phrase
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectPhrase(phrase)
                                        showPhraseSheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) colors.gold.copy(alpha = 0.14f) else colors.surfaceAlt,
                                border = BorderStroke(1.dp, if (isSelected) colors.gold else colors.border),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = phrase,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        color = colors.text,
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = colors.gold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showPhraseSheet = false
                            customPhraseInput = if (hasSelectedPhrase) tasbihState.phrase else ""
                            showCustomPhraseDialog = true
                        },
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Text("إضافة أو تخصيص ذكر آخر", color = colors.gold, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showTargetSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var customTargetText by remember(tasbihState.target) {
            mutableStateOf(if (tasbihState.target > 0) tasbihState.target.toString() else "")
        }
        ModalBottomSheet(
            onDismissRequest = { showTargetSheet = false },
            sheetState = sheetState,
            containerColor = colors.surface,
            contentColor = colors.text,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "تحديد عدد التسبيح",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.text,
                        )
                        IconButton(
                            onClick = { showTargetSheet = false },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.muted)
                        }
                    }

                    TASBIH_TARGETS.forEach { target ->
                        val isSelected = tasbihState.target == target
                        val label = if (target == 0) "بلا عدد محدد (مفتوح ∞)" else toArabicIndic(target)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectTarget(target)
                                    showTargetSheet = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) colors.emerald.copy(alpha = 0.14f) else colors.surfaceAlt,
                            border = BorderStroke(1.dp, if (isSelected) colors.emerald else colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.text,
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = customTargetText,
                            onValueChange = { input ->
                                customTargetText = input.filter { it.isDigit() }.take(5)
                            },
                            singleLine = true,
                            label = { Text("عدد مخصص") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.gold,
                                unfocusedBorderColor = colors.border,
                                focusedTextColor = colors.text,
                                unfocusedTextColor = colors.text,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val parsed = customTargetText.toIntOrNull()
                                if (parsed != null && parsed >= 0) {
                                    onSelectTarget(parsed)
                                    showTargetSheet = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.emerald,
                                contentColor = colors.onGold,
                            ),
                            modifier = Modifier.heightIn(min = 52.dp),
                        ) {
                            Text("تطبيق", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "إحصائيات التسبيح",
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    color = colors.text,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الذكر الحالي: ${tasbihState.phrase}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.text,
                    )
                    Text(
                        text = "مجموع اليوم: ${toArabicIndic(todayTotal)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.gold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "الدورات المكتملة: ${toArabicIndic(tasbihState.rounds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.text,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("إغلاق", color = colors.gold, fontWeight = FontWeight.Bold)
                }
            },
        )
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
