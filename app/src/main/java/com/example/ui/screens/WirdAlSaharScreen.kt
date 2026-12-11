package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DuljahDataRepository
import com.example.model.DuljahSettings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

// ألوان ورق المصحف القديم
private val PaperBg = Color(0xFFF6EEDB)
private val PaperBorder = Color(0xFFC8A96E)

// نماذج بيانات أجزاء النص والعدادات
private sealed class WirdSegment {
    data class PlainText(val text: String) : WirdSegment()
    data class Counter(val id: String, val target: Int) : WirdSegment()
    data class SectionTitle(val title: String) : WirdSegment()
    data class Bismillah(val text: String) : WirdSegment()
    data class SubNote(val text: String) : WirdSegment()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WirdAlSaharScreen(
    settings: DuljahSettings,
    onBack: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onCycleFontScale: () -> Unit,
    onToggleTheme: () -> Unit,
    onReadingChromeVisibleChange: (Boolean) -> Unit = {},
) {
    // استخدام remember بدون rememberSaveable يضمن التصفير التلقائي بمجرد الخروج من الشاشة
    val counts = remember { mutableStateMapOf<String, Int>() }
    val scrollState = rememberScrollState()
    val colors = DuljahThemeTokens.colors
    var showChrome by rememberSaveable { mutableStateOf(true) }
    val currentChromeCallback by rememberUpdatedState(onReadingChromeVisibleChange)

    LaunchedEffect(Unit) {
        showChrome = true
    }

    LaunchedEffect(showChrome) {
        currentChromeCallback(showChrome)
    }

    LaunchedEffect(scrollState) {
        var previousOffset = scrollState.value
        var accumulatedDelta = 0
        currentChromeCallback(true)
        snapshotFlow { scrollState.value }
            .distinctUntilChanged()
            .collect { currentOffset ->
                val delta = currentOffset - previousOffset
                previousOffset = currentOffset
                if (currentOffset <= 0) {
                    accumulatedDelta = 0
                    showChrome = true
                } else {
                    if ((delta > 0 && accumulatedDelta < 0) || (delta < 0 && accumulatedDelta > 0)) {
                        accumulatedDelta = 0
                    }
                    accumulatedDelta += delta
                    if (accumulatedDelta > 44) {
                        showChrome = false
                        accumulatedDelta = 0
                    } else if (accumulatedDelta < -36) {
                        showChrome = true
                        accumulatedDelta = 0
                    }
                }
            }
    }

    val pageBackground = if (colors.isDark) colors.background else Color(0xFFDFD3B8)
    val paperBackground = if (colors.isDark) colors.surface else PaperBg
    val paperBorder = if (colors.isDark) colors.border else PaperBorder

    // فرض اتجاه الصفحة من اليمين إلى اليسار (RTL)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(44.dp).testTag("night_wird_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = colors.text)
                        }
                        Text(
                            text = "وِرْدُ السَّحَرِ",
                            modifier = Modifier.weight(1f),
                            color = colors.text,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                        TextButton(
                            onClick = onToggleTashkeel,
                            modifier = Modifier.heightIn(min = 44.dp).testTag("night_wird_tashkeel_toggle"),
                        ) {
                            Text(
                                text = if (settings.showTashkeel) "تشكيل ✓" else "بلا تشكيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.gold,
                                maxLines = 1,
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.size(44.dp).testTag("night_wird_theme_toggle"),
                        ) {
                            Icon(
                                imageVector = if (colors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (colors.isDark) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                tint = colors.gold,
                            )
                        }
                        IconButton(
                            onClick = onCycleFontScale,
                            modifier = Modifier.size(44.dp).testTag("night_wird_font_scale_button"),
                        ) {
                            Icon(Icons.Outlined.FormatSize, contentDescription = "تغيير حجم الخط", tint = colors.gold)
                        }
                    }
                }
            }

            // ورقة المصحف
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (colors.isDark) {
                                listOf(colors.surfaceAlt, paperBackground, colors.background)
                            } else {
                                listOf(Color(0xFFF8F1E1), paperBackground, Color(0xFFF2E7CE))
                            }
                        )
                    )
                    .border(2.dp, paperBorder, RoundedCornerShape(8.dp))
                    .padding(5.dp) // المسافة بين الإطار الخارجي والداخلي
            ) {
                // الإطار الداخلي المزخرف
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, paperBorder.copy(alpha = 0.75f), RoundedCornerShape(5.dp))
                        .verticalScroll(scrollState)
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // الترويسة الأولى
                    OrnamentalHeader("وِرْدُ السَّحَرِ", settings.fontScale)

                    Spacer(modifier = Modifier.height(12.dp))

                    // عرض محتوى ورد السحر
                    WirdContentFlow(
                        segments = getWirdAlSaharSegments(),
                        counts = counts,
                        fontScale = settings.fontScale,
                        showTashkeel = settings.showTashkeel,
                        hapticsEnabled = settings.haptics,
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // فاصل زخرفي بين الورد والابتهال
                    OrnamentalDivider(settings.fontScale)

                    Spacer(modifier = Modifier.height(18.dp))

                    // ترويسة الابتهال
                    OrnamentalHeader("الْابْتِهَالُ", settings.fontScale)

                    Spacer(modifier = Modifier.height(12.dp))

                    // عرض محتوى الابتهال
                    WirdContentFlow(
                        segments = getIbtihalSegments(),
                        counts = counts,
                        fontScale = settings.fontScale,
                        showTashkeel = settings.showTashkeel,
                        hapticsEnabled = settings.haptics,
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WirdContentFlow(
    segments: List<WirdSegment>,
    counts: MutableMap<String, Int>,
    fontScale: Float,
    showTashkeel: Boolean,
    hapticsEnabled: Boolean,
) {
    val colors = DuljahThemeTokens.colors
    val displaySegments = remember(segments, showTashkeel) {
        segments.map { segment ->
            when (segment) {
                is WirdSegment.PlainText -> segment.copy(
                    text = DuljahDataRepository.formatText(segment.text, showTashkeel),
                )
                is WirdSegment.Bismillah -> segment.copy(
                    text = DuljahDataRepository.formatText(segment.text, showTashkeel),
                )
                is WirdSegment.SectionTitle -> segment.copy(
                    title = DuljahDataRepository.formatText(segment.title, showTashkeel),
                )
                is WirdSegment.SubNote -> segment.copy(
                    text = DuljahDataRepository.formatText(segment.text, showTashkeel),
                )
                is WirdSegment.Counter -> segment
            }
        }
    }
    // تقسيم العناصر إلى فقرات متدفقة لتظهر العدادات داخل السطر بسلاسة
    val paragraphs = remember(displaySegments) { buildParagraphs(displaySegments) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        paragraphs.forEach { item ->
            when (item) {
                is ParagraphItem.BismillahItem -> {
                    Text(
                        text = item.text,
                        color = colors.gold,
                        fontFamily = AmiriFontFamily,
                        fontSize = (21f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
                is ParagraphItem.NoteItem -> {
                    Text(
                        text = item.text,
                        color = colors.muted,
                        fontFamily = AmiriFontFamily,
                        fontSize = (18f * fontScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )
                }
                is ParagraphItem.FlowBlock -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        item.tokens.forEach { token ->
                            when (token) {
                                is FlowToken.Word -> {
                                    Text(
                                        text = token.text,
                                        color = colors.text,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (22f * fontScale).sp,
                                        lineHeight = (38f * fontScale).sp
                                    )
                                }
                                is FlowToken.CounterChip -> {
                                    val current = counts[token.id] ?: 0
                                    InlineCounterChip(
                                        current = current,
                                        target = token.target,
                                        fontScale = fontScale,
                                        hapticsEnabled = hapticsEnabled,
                                        onClick = {
                                            if (current < token.target) {
                                                counts[token.id] = current + 1
                                            }
                                        }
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

@Composable
private fun InlineCounterChip(
    current: Int,
    target: Int,
    fontScale: Float,
    hapticsEnabled: Boolean,
    onClick: () -> Unit
) {
    val colors = DuljahThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val isDone = current >= target

    val bgColor by animateColorAsState(
        targetValue = if (isDone) colors.success else colors.surfaceAlt,
        label = "chipBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isDone) colors.onSuccess else colors.gold,
        label = "chipText"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isDone) colors.success else colors.border,
        label = "chipBorder"
    )

    Surface(
        modifier = Modifier
            .padding(horizontal = 5.dp, vertical = 2.dp)
            .clip(CircleShape)
            .clickable {
                if (!isDone) {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            },
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isDone) "✓ ${toArabicDigits(target)}" else "${toArabicDigits(current)} / ${toArabicDigits(target)}",
                color = contentColor,
                fontFamily = AmiriFontFamily,
                fontSize = (15f * fontScale).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OrnamentalHeader(title: String, fontScale: Float) {
    val colors = DuljahThemeTokens.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceAlt.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .border(1.dp, colors.border, RoundedCornerShape(6.dp))
            .padding(vertical = 8.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "۞  $title  ۞",
            color = colors.gold,
            fontFamily = AmiriFontFamily,
            fontSize = (23f * fontScale).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OrnamentalDivider(fontScale: Float) {
    val colors = DuljahThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(0.8f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
        Text(text = "۩", color = colors.gold, fontFamily = AmiriFontFamily, fontSize = (18f * fontScale).sp)
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
    }
}

// تحويل الأرقام إلى الأرقام العربية الشرقية (٠١٢٣٤٥٦٧٨٩)
private fun toArabicDigits(number: Int): String {
    val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicChars[ch - '0'] else ch
    }.joinToString("")
}

// هياكل مساعدة لتقطيع النص إلى كلمات تلتف حول العدادات داخل FlowRow
private sealed class ParagraphItem {
    data class BismillahItem(val text: String) : ParagraphItem()
    data class NoteItem(val text: String) : ParagraphItem()
    data class FlowBlock(val tokens: List<FlowToken>) : ParagraphItem()
}

private sealed class FlowToken {
    data class Word(val text: String) : FlowToken()
    data class CounterChip(val id: String, val target: Int) : FlowToken()
}

private fun buildParagraphs(segments: List<WirdSegment>): List<ParagraphItem> {
    val result = mutableListOf<ParagraphItem>()
    var currentTokens = mutableListOf<FlowToken>()

    fun flushFlow() {
        if (currentTokens.isNotEmpty()) {
            result.add(ParagraphItem.FlowBlock(currentTokens))
            currentTokens = mutableListOf()
        }
    }

    for (seg in segments) {
        when (seg) {
            is WirdSegment.Bismillah -> {
                flushFlow()
                result.add(ParagraphItem.BismillahItem(seg.text))
            }
            is WirdSegment.SubNote -> {
                flushFlow()
                result.add(ParagraphItem.NoteItem(seg.text))
            }
            is WirdSegment.SectionTitle -> {
                flushFlow()
                result.add(ParagraphItem.NoteItem(seg.title))
            }
            is WirdSegment.PlainText -> {
                val lines = seg.text.split("\n")
                lines.forEachIndexed { index, line ->
                    val words = line.trim().split(" ").filter { it.isNotEmpty() }
                    words.forEach { w ->
                        currentTokens.add(FlowToken.Word("$w "))
                    }
                    if (index < lines.lastIndex) {
                        flushFlow()
                    }
                }
            }
            is WirdSegment.Counter -> {
                currentTokens.add(FlowToken.CounterChip(seg.id, seg.target))
            }
        }
    }
    flushFlow()
    return result
}

// بيانات ورد السحر كاملة
private fun getWirdAlSaharSegments(): List<WirdSegment> = listOf(
    WirdSegment.PlainText("ثُمَّ يَأْخُذُ فِي الِاسْتِغْفَارِ، وَأَفْضَلُهُ: «أَسْتَغْفِرُ اللهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ»"),
    WirdSegment.Counter("w1", 100),
    WirdSegment.PlainText("ثُمَّ يُصَلِّي عَلَى النَّبِيِّ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، وَأَجَلُّ صِيغَةٍ هِيَ: «اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ عَدَدَ كَمَالِ اللهِ وَكَمَا يَلِيقُ بِكَمَالِهِ»"),
    WirdSegment.Counter("w2", 100),
    WirdSegment.PlainText("\nثُمَّ يَشْرَعُ فِي وِرْدِ السَّحَرِ وَهُوَ:\nأَعُوذُ بِاللهِ مِنَ الشَّيْطَانِ الرَّجِيمِ\nبِسْمِ اللهِ الرَّحْمَنِ الرَّحِيمِ ﴿١﴾ ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ ﴿٢﴾ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ ﴿٣﴾ مَـٰلِكِ يَوْمِ ٱلدِّينِ ﴿٤﴾ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ﴿٥﴾ ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ ﴿٦﴾ صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ ﴿٧﴾\nبِسْمِ اللهِ الرَّحْمَنِ الرَّحِيمِ ۞ الٓمٓ ﴿١﴾ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ هُدًى لِلْمُتَّقِينَ ﴿٢﴾ الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنْفِقُونَ ﴿٣﴾ وَالَّذِينَ يُؤْمِنُونَ بِمَا أُنْزِلَ إِلَيْكَ وَمَا أُنْزِلَ مِنْ قَبْلِكَ وَبِالْآخِرَةِ هُمْ يُوقِنُونَ ﴿٤﴾ أُولَئِكَ عَلَى هُدًى مِنْ رَبِّهِمْ وَأُولَئِكَ هُمُ الْمُفْلِحُونَ ﴿٥﴾\nوَإِلَٰهُكُمْ إِلَٰهٌ وَاحِدٌ لَا إِلَٰهَ إِلَّا هُوَ الرَّحْمَٰنُ الرَّحِيمُ ۞\nاللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ ۞ لَا إِكْرَاهَ فِي الدِّينِ قَدْ تَبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ فَمَنْ يَكْفُرْ بِالطَّاغُوتِ وَيُؤْمِنْ بِاللَّهِ فَقَدِ اسْتَمْسَكَ بِالْعُرْوَةِ الْوُثْقَى لَا انْفِصَامَ لَهَا وَاللَّهُ سَمِيعٌ عَلِيمٌ ۞\nاللَّهُ وَلِيُّ الَّذِينَ آمَنُوا يُخْرِجُهُمْ مِنَ الظُّلُمَاتِ إِلَى النُّورِ وَالَّذِينَ كَفَرُوا أَوْلِيَاؤُهُمُ الطَّاغُوتُ يُخْرِجُونَهُمْ مِنَ النُّورِ إِلَى الظُّلُمَاتِ أُولَئِكَ أَصْحَابُ النَّارِ هُمْ فِيهَا خَالِدُونَ ۞\nلِلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ وَإِنْ تُبْدُوا مَا فِي أَنْفُسِكُمْ أَوْ تُخْفُوهُ يُحَاسِبْكُمْ بِهِ اللَّهُ فَيَغْفِرُ لِمَنْ يَشَاءُ وَيُعَذِّبُ مَنْ يَشَاءُ وَاللَّهُ عَلَى كُلِّ شَيْءٍ قَدِيرٌ ۞ آمَنَ الرَّسُولُ بِمَا أُنْزِلَ إِلَيْهِ مِنْ رَبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِنْ رُسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ﴿٢٨٥﴾ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِنْ قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ (وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا)"),
    WirdSegment.Counter("w3", 3),
    WirdSegment.PlainText("أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ ﴿٢٨٦﴾\n(لَقَدْ جَاءَكُمْ رَسُولٌ مِنْ أَنْفُسِكُمْ عَزِيزٌ عَلَيْهِ مَا عَنِتُّمْ حَرِيصٌ عَلَيْكُمْ بِالْمُؤْمِنِينَ رَءُوفٌ رَحِيمٌ ۞ فَإِنْ تَوَلَّوْا فَقُلْ حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمُ)"),
    WirdSegment.Counter("w4", 7),
    WirdSegment.PlainText("\n(قُلْ هُوَ ٱللَّهُ أَحَدٌ ﴿١﴾ ٱللَّهُ ٱلصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ ﴿٤﴾)"),
    WirdSegment.Counter("w5", 3),
    WirdSegment.PlainText("\n(قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ ﴿١﴾ مِن شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾ وَمِن شَرِّ ٱلنَّفَّـٰثَـٰتِ فِى ٱلْعُقَدِ ﴿٤﴾ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴿٥﴾) ۞\n(قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ ﴿١﴾ مَلِكِ ٱلنَّاسِ ﴿٢﴾ إِلَـٰهِ ٱلنَّاسِ ﴿٣﴾ مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ ﴿٤﴾ ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ ﴿٥﴾ مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ ﴿٦﴾) ۞\n(أَسْتَغْفِرُ اللهَ الْعَظِيمَ)"),
    WirdSegment.Counter("w6", 70),
    WirdSegment.PlainText("(أَسْتَغْفِرُ اللهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ بَدِيعَ السَّمَاوَاتِ وَالْأَرْضِ وَمَا بَيْنَهُمَا مِنْ جَمِيعِ جُرْمِي وَظُلْمِي وَمَا جَنَيْتُ عَلَى نَفْسِي وَأَتُوبُ إِلَيْهِ)"),
    WirdSegment.Counter("w7", 3),
    WirdSegment.PlainText("\n(بِسْمِ اللهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ)"),
    WirdSegment.Counter("w8", 3)
)

// بيانات الابتهال كاملة
private fun getIbtihalSegments(): List<WirdSegment> = listOf(
    WirdSegment.Bismillah("بِسْمِ اللهِ الرَّحْمَنِ الرَّحِيمِ"),
    WirdSegment.PlainText(
        "إِلَهِي أَنْتَ الْمَدْعُوُّ بِكُلِّ لِسَانٍ، وَالْمَقْصُودُ فِي كُلِّ آنٍ، إِلَهِي أَنْتَ قُلْتَ ادْعُونِي أَسْتَجِبْ لَكُمْ فَهَا نَحْنُ مُتَوَجِّهُونَ إِلَيْكَ بِكُلِّيَّتِنَا فَلَا تَرُدَّنَا وَاسْتَجِبْ لَنَا كَمَا وَعَدْتَنَا. إِلَهِي أَيْنَ الْمَفَرُّ مِنْكَ وَأَنْتَ الْمُحِيطُ بِالْأَكْوَانِ، وَكَيْفَ الْبَرَاحُ عَنْكَ وَأَنْتَ الَّذِي قَيَّدْتَنَا بِلَطَائِفِ الْإِحْسَانِ، إِلَهِي إِنِّي أَخَافُ أَنْ تُعَذِّبَنِي بِأَفْضَلِ أَعْمَالِي، فَكَيْفَ لَا أَخَافُ مِنْ عِقَابِكَ بِأَسْوَأِ أَحْوَالِي. إِلَهِي بِحَقِّ جَمَالِكَ الَّذِي فَتَتَّ بِهِ أَكْبَادَ الْمُحِبِّينَ، وَبِجَلَالِكَ الَّذِي تَحَيَّرَتْ فِي عَظَمَتِهِ أَلْبَابُ الْعَارِفِينَ، إِلَهِي بِحَقِّ حَقِيقَتِكَ الَّتِي لَا تُدْرِكُهَا الْحَقَائِقُ، وَبِسِرِّ سِرِّكَ الَّذِي لَا تَفِي بِالْإِفْصَاحِ عَنْ حَقِيقَتِهِ الرَّقَائِقُ، إِلَهِي بِرُوحِ الْقُدُسِ قَدِّسْ سَرَائِرَنَا، وَبِرُوحِ مُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ خَلِّصْ مَعَارِفَنَا وَبِرُوحِ أَبِينَا آدَمَ أَبْقِ أَرْوَاحَنَا سَابِحَاتٍ فِي عَالَمِ الْجَبَرُوتِ، وَاكْشِفْ لَهُمْ عَنْ حَضَائِرِ اللَّاهُوتِ. إِلَهِي بِالنُّورِ الْمُحَمَّدِيِّ الَّذِي رَفَعْتَ عَلَى كُلِّ رَفِيعٍ مَقَامَهُ، وَضَرَبْتَ فَوْقَ خِزَانَةِ أَسْرَارِ أُلُوهِيَّتِكَ أَعْلَامَهُ افْتَحْ لَنَا فَتْحًا صَمَدَانِيًّا، وَعِلْمًا رَبَّانِيًّا، وَتَجَلِّيًا رَحْمَانِيًّا وَفَيْضًا إِحْسَانِيًّا. إِلَهِي تَوَلَّنِي بِالْهِدَايَةِ وَالرِّعَايَةِ وَالْحِمَايَةِ وَالْكِفَايَةِ، إِلَهِي تُبْ عَلَيَّ تَوْبَةً نَصُوحًا لَا أَنْقُضُ عَقْدَهَا أَبَدًا، وَاحْفَظْنِي فِي ذَلِكَ لِأَكُونَ بِهَا مِنْ جُمْلَةِ السُّعَدَا. إِلَهِي ثَبِّتْنِي لِحَمْلِ أَسْرَارِكَ الْقُدْسِيَّةِ وَقَوِّنِي بِإِمْدَادٍ مِنْ عِنْدِكَ حَتَّى أَسِيرَ بِهِ إِلَى حَضَرَاتِكَ الْعَلِيَّةِ، وَثَبِّتْ اللَّهُمَّ قَدَمَيَّ عَلَى صِرَاطِكَ الْمُسْتَقِيمِ وَطَرِيقِكَ الْقَوِيمِ. إِلَهِي جَلَا لَنَا هَذَا الظَّلَامُ عَنْ جَلَالِكَ أَسْتَارًا، وَأَفْصَحَ الصُّبْحُ عَنْ بَدِيعِ جَمَالِكَ وَبِذَلِكَ اسْتَنَارَا. إِلَهِي جَمِّلْنِي بِالْأَوْصَافِ الْمَلَكِيَّةِ وَالْأَفْعَالِ الْمَرْضِيَّةِ، إِلَهِي حَلَّا لَنَا ذِكْرَكَ فِي الْأَسْحَارِ وَحَسِّنْ تَخَضُّعَنَا عَلَى أَعْتَابِكَ يَا عَزِيزُ يَا جَبَّارُ، إِلَهِي حُلْ بَيْنِي وَبَيْنَ مَنْ يَشْغَلُنِي عَنْ شُغْلِي بِمُنَاجَاتِكَ، وَأَفِضْ عَلَيَّ مِنَ الْأَسْرَارِ الَّتِي خَبَّأْتَهَا فِي مَنِيعِ سُرَادِقَاتِكَ. إِلَهِي حُلَّ لَنَا إِزَارَ الْأَسْرَارِ عَنْ عُلُومِ الْأَنْوَارِ، إِلَهِي خَطِفَتْ عُقُولَ الْعُشَّاقِ بِمَا أَشْهَدْتَهُمْ مِنْ سَنَاءِ أَنْوَارِكَ مَعَ وُجُودِ أَسْتَارِكَ فَكَيْفَ لَوْ كَشَفْتَ لَهُمْ عَنْ بَدِيعِ جَمَالِكَ وَرَفِيعِ جَلَالِكَ. إِلَهِي خُصَّنِي بِمَدَدِكَ السُّبُوحِيِّ لِيَحْيَا بِذَلِكَ لُبِّي وَرُوحِي، إِلَهِي دَاوِنِي بِدَوَاءٍ مِنْ عِنْدِكَ كَيْ يَشْتَفِي بِهِ أَلَمِي الْقَلْبِيُّ، وَأَصْلِحْ مِنِّي يَا مَوْلَايَ ظَاهِرِي وَلُبِّي، إِلَهِي دُلَّنِي عَلَى مَنْ يَدُلُّنِي عَلَيْكَ وَأَوْصِلْنِي إِلَى مَنْ يُوصِلُنِي إِلَيْكَ، إِلَهِي ذَابَتْ قُلُوبُ الْعُشَّاقِ مِنْ فَرْطِ الْغَرَامِ، وَأَقْلَقَهُمْ إِلَيْكَ شَدِيدُ الْوَجْدِ وَالْهُيَامِ، فَتَعَطَّفْ عَلَيْهِمْ يَا عَطُوفُ يَا رَؤوفُ يَا اللَّهُ يَا رَحْمَنُ يَا رَحِيمُ.\n" +
        "اللَّهُمَّ رَقِّقْ حِجَابَ بَشَرِيَّتِي بِلَطَائِفِ إِسْعَافٍ مِنْ عِنْدِكَ، لِأَشْهَدَ مَا انْطَوَتْ عَلَيْهِ مِنْ عَجَائِبِ قُدْسِكَ. إِلَهِي رَدِّنِي بِرِدَاءٍ مِنْ عِنْدِكَ حَتَّى أَحْتَجِبَ بِهِ عَنْ وُصُولِ أَيْدِي الْأَعْدَاءِ إِلَيَّ. إِلَهِي زَيِّنْ ظَاهِرِي بِامْتِثَالِ مَا أَمَرْتَنِي بِهِ وَنَهَيْتَنِي عَنْهُ، وَزَيِّنْ سِرِّي بِالْأَسْرَارِ، وَعَنِ الْأَغْيَارِ فَصُنْهُ؛ إِلَهِي سَلِّمْنَا مِنْ كُلِّ الْأَسْوَا، وَاكْفِنَا مِنْ جَمِيعِ الْبَلْوَى، وَطَهِّرْ أَسْرَارَنَا مِنَ الشَّكْوَى، وَأَلْسِنَتَنَا مِنَ الدَّعْوَى، إِلَهِي شَرِّفْ مَسَامِعَنَا فِي خِطَابِكَ، وَفَهِّمْنَا أَسْرَارَ كِتَابِكَ، وَقَرِّبْنَا مِنْ أَعْتَابِكَ وَامْنَحْنَا مِنْ لَذِيذِ شَرَابِكَ؛ إِلَهِي صَرِّفْنَا فِي عَوَالِمِ الْمُلْكِ وَالْمَلَكُوتِ، وَهَيِّئْنَا لِقَبُولِ أَسْرَارِ الْجَبَرُوتِ، وَأَفِضْ عَلَيْنَا مِنْ رَقَائِقِ دَقَائِقِ اللَّاهُوتِ؛ إِلَهِي ضُرِبَتْ أَعْنَاقُ الطَّالِبِينَ دُونَ الْوُصُولِ إِلَى سَاحَاتِ حَضَرَاتِكَ الْعَلِيَّةِ وَتَلَذَّذُوا بِذَلِكَ فَطَابُوا بِعِيشَتِهِمُ الْمَرْضِيَّةِ؛ إِلَهِي طَهِّرْ سَرِيرَتِي مِنْ كُلِّ شَيْءٍ يُبْعِدُنِي عَنْ حَضَرَاتِكَ وَيَقْطَعُنِي عَنْ لَذِيذِ مُوَاصَلَاتِكَ، إِلَهِي ظَمَؤُنَا إِلَى شُرْبِ حُمَيَّاكَ لَا يَخْفَى، وَلَهِيبُ قُلُوبِنَا إِلَى مُشَاهَدَةِ جَمَالِكَ لَا يُطْفَى. إِلَهِي عَرِّفْنِي حَقَائِقَ أَسْمَائِكَ الْحُسْنَى وَأَطْلِعْنِي عَلَى رَقَائِقِ دَقَائِقِ مَعَارِفِكَ الْحُسْنَا، وَأَشْهِدْنِي خَفِيَّ تَجَلِّيَاتِ صِفَاتِكَ وَكُنُوزَ أَسْرَارِ ذَاتِكَ. إِلَهِي غِنَاكَ مُطْلَقٌ وَغِنَانَا مُقَيَّدٌ، فَنَسْأَلُكَ بِغِنَاكَ الْمُطْلَقِ أَنْ تُغْنِيَنَا بِكَ غِنًى لَا فَقْرَ بَعْدَهُ إِلَّا إِلَيْكَ، يَا غَنِيُّ، يَا حَمِيدُ يَا مُبْدِئُ، يَا مُعِيدُ، يَا رَحِيمُ يَا وَدُودُ، يَا اللَّهُ يَا رَحْمَنُ يَا رَحِيمُ، اللَّهُمَّ إِنَّكَ فَتَحْتَ أَقْفَالَ قُلُوبِ أَهْلِ الْإِخْتِصَاصِ، وَخَلَّصْتَهُمْ مِنْ قَيْدِ الْأَقْفَاصِ فَخَلِّصْ سَرَائِرَنَا مِنَ التَّعَلُّقِ بِمُلَاحَظَةِ سِوَاكَ، وَأَفْنِنَا عَنْ شُهُودِ نُفُوسِنَا حَتَّى لَا نَشْهَدَ إِلَّا عُلَاكَ، إِلَهِي قَدْ جِئْنَاكَ بِجَمْعِنَا مُتَوَسِّلِينَ إِلَيْكَ فِي قَبُولِنَا، مُتَشَفِّعِينَ إِلَيْكَ فِي غُفْرَانِ ذُنُوبِنَا، فَلَا تَرُدَّنَا، إِلَهِي كَفَانَا شَرَفًا أَنَّنَا خُدَّامُ حَضَرَاتِكَ وَعَبِيدٌ لِعَظِيمِ رَفِيعِ ذَاتِكَ، إِلَهِي لَوْ أَرَدْنَا الْإِعْرَاضَ عَنْكَ مَا وَجَدْنَا لَنَا سِوَاكَ، فَكَيْفَ بَعْدَ ذَلِكَ نُعْرِضُ عَنْكَ، إِلَهِي لُذْنَا بِجَنَابِكَ خَاضِعِينَ، وَعَلَى أَعْتَابِكَ وَاقِعِينَ فَلَا تَرُدَّنَا يَا عَلِيمُ يَا حَكِيمُ، إِلَهِي مَحِّصْ ذُنُوبَنَا بِظُهُورِ آثَارِ اسْمِكَ الْغَفَّارِ، وَامْحُ مِنْ دِيوَانِ الْأَشْقِيَاءِ شَقِيًّا وَاكْتُبْهُ عِنْدَكَ فِي دِيوَانِ الْأَخْيَارِ، إِلَهِي نَحْنُ الْأَسَارَى فَمِنْ قُيُودِنَا فَأَطْلِقْنَا، وَنَحْنُ الْعَبِيدُ فَمِنْ سِوَاكَ فَخَلِّصْنَا وَأَعْتِقْنَا يَا سَنَدَ الْمُسْتَنِدِينَ وَيَا رَجَاءَ الْمُسْتَجِيرِينَ، إِلَهَنَا وَإِلَهَ كُلِّ مَأْلُوهٍ، وَرَبَّ كُلِّ مَرْبُوبٍ، وَسَيِّدَ كُلِّ ذِي سِيَادَةٍ، وَغَايَةَ مَطْلَبِ كُلِّ طَالِبٍ، نَسْأَلُكَ بِأَهْلِ عِنَايَتِكَ الَّذِينَ اخْتَطَفَتْهُمْ يَدُ جَذَبَاتِكَ، وَأَدْهَشَتْهُمْ سَنَاءُ تَجَلِّيَاتِكَ فَتَاهُوا بِعَجِيبِ كَمَالَاتِكَ أَنْ تَسْقِيَنَا شَرْبَةً مِنْ صَافِي شَرَابِ أَهْلِ مَوَدَّتِكَ الرَّبَّانِيُّونَ، وَعَرَائِسِ أَهْلِ حَضَرَاتِكَ الَّذِينَ هُمْ فِي جَمَالِكَ مُهَيَّمُونَ، إِلَهِي هَذِهِ أَوْقَاتُ تَجَلِّيَاتِكَ وَمَحَلُّ تَنَزُّلَاتِكَ، وَنَحْنُ عَبِيدُكَ الْوَاقِعُونَ عَلَى أَعْتَابِكَ، الْخَاضِعُونَ لِعِزَّةِ جَنَابِكَ الطَّامِعُونَ فِي سَنَى بَهِيِّ شَرَابِكَ، فَلَا تَرُدَّنَا عَلَى أَعْقَابِنَا بَعْدَمَا قَصَدْنَاكَ مُتَذَلِّلِينَ، يَا اللَّهُ يَا رَحْمَنُ يَا رَحِيمُ. اللَّهُمَّ لَا نَقْصُدُ إِلَّا إِيَّاكَ، وَلَا نَتَشَوَّقُ إِلَّا لِشُرْبِ شَرَابِكَ، وَبَدِيعِ حُمَيَّاكَ، اللَّهُمَّ يَا وَاصِلَ الْمُنْقَطِعِينَ أَوْصِلْنَا إِلَيْكَ وَلَا تَقْطَعْنَا بِالْأَغْيَارِ عَنْكَ بِرَحْمَتِكَ يَا أَرْحَمَ الرَّاحِمِينَ. (يَا اللَّهُ)"
    ),
    WirdSegment.Counter("ib1", 66),
    WirdSegment.PlainText("(يَا وَاجِدُ)"),
    WirdSegment.Counter("ib2", 14),
    WirdSegment.PlainText("يَا مَاجِدُ، يَا وَاحِدُ، يَا أَحَدُ، يَا فَرْدُ، يَا صَمَدُ، لَا إِلَهَ إِلَّا أَنْتَ بِرَحْمَتِكَ نَسْتَغِيثُ فَأَغِثْنَا، (يَا مُغِيثُ أَغِثْنَا)"),
    WirdSegment.Counter("ib3", 3),
    WirdSegment.PlainText("الْغَوْثَ، الْغَوْثَ، مِنْ مَقْتِكَ، وَطَرْدِكَ، وَبُعْدِكَ، (يَا مُجِيرُ أَجِرْنَا)"),
    WirdSegment.Counter("ib4", 3),
    WirdSegment.PlainText("مِنْ خِزْيِكَ، وَعِقَابِكَ، وَمِنْ شَرِّ عِبَادِكَ أَجْمَعِينَ. يَا لَطِيفُ الْطُفْ بِنَا بِلُطْفِكَ (يَا لَطِيفُ)"),
    WirdSegment.Counter("ib5", 129),
    WirdSegment.PlainText("(اللَّهُ لَطِيفٌ بِعِبَادِهِ يَرْزُقُ مَنْ يَشَاءُ وَهُوَ الْقَوِيُّ الْعَزِيزُ)"),
    WirdSegment.Counter("ib6", 10),
    WirdSegment.PlainText("(اللَّهُمَّ يَا لَطِيفًا بِخَلْقِهِ، يَا عَلِيمًا بِخَلْقِهِ، يَا خَبِيرًا بِخَلْقِهِ، الْطُفْ بِنَا يَا لَطِيفُ يَا عَلِيمُ يَا خَبِيرُ)"),
    WirdSegment.Counter("ib7", 3),
    WirdSegment.PlainText("يَا لَطِيفُ عَامِلْنَا بِخَفِيِّ وَفِيّ، بَهِيّ، سَنِيّ، عَلِيّ لُطْفِكَ، يَا كَافِيَ الْمُهِمَّاتِ وَالْمُلِمَّاتِ اكْفِنَا مَا أَهَمَّنَا وَالْمُسْلِمِينَ وَالْحَاضِرِينَ وَالْغَائِبِينَ، وَالْمُنْتَقِلِينَ مِنْ إِخْوَانِنَا هُمُومَ الدُّنْيَا وَالْآخِرَةِ، يَا كَرِيمُ يَا اللَّهُ يَا رَحْمَنُ يَا رَحِيمُ. اللَّهُمَّ أَسْكِنْ وُدَّكَ فِي قُلُوبِنَا، وَوَدَّنَا فِي قُلُوبِ أَحْبَابِكَ الْمُصْطَفِينَ، وَأَهْلِ جَنَابِكَ الْمُقَرَّبِينَ آمِينَ، (يَا وَدُودُ)"),
    WirdSegment.Counter("ib8", 100),
    WirdSegment.PlainText("يَا ذَا الْعَرْشِ الْمَجِيدِ، يَا فَعَّالًا لِمَا يُرِيدُ نَسْأَلُكَ بِحُبِّكَ السَّابِقِ فِي يُحِبُّهُمْ، وَبِحُبِّنَا اللَّاحِقِ فِي يُحِبُّونَهُ، أَنْ تَجْعَلَ مَحَبَّتَكَ الْعُظْمَى، وَوُدَّكَ الْأَسْمَى، شِعَارَنَا وَدِثَارَنَا. يَا حَبِيبَ الْمُحِبِّينَ، يَا أَنِيسَ الْمُنْقَطِعِينَ، يَا جَلِيسَ الذَّاكِرِينَ، وَيَا مَنْ هُوَ عِنْدَ قُلُوبِ الْمُنْكَسِرِينَ أَدِمْ لَنَا شُهُودَكَ أَجْمَعِينَ."),
    WirdSegment.SubNote("ثُمَّ يَقُولُ مَآدًّا صَوْتَهُ فِي ذِلَّةٍ وَانْكِسَارٍ:"),
    WirdSegment.PlainText("يَا غَنِيُّ أَنْتَ الْغَنِيُّ، وَأَنَا الْفَقِيرُ، مَنْ لِلْفَقِيرِ سِوَاكَ، يَا عَزِيزُ أَنْتَ الْعَزِيزُ وَأَنَا الذَّلِيلُ مَنْ لِلذَّلِيلِ سِوَاكَ يَا قَوِيُّ أَنْتَ الْقَوِيُّ وَأَنَا الضَّعِيفُ مَنْ لِلضَّعِيفِ سِوَاكَ، يَا قَادِرُ أَنْتَ الْقَادِرُ وَأَنَا الْعَاجِزُ مَنْ لِلْعَاجِزِ سِوَاكَ، (لَا إِلَهَ إِلَّا اللَّهُ مُحَمَّدٌ رَسُولُ اللَّهِ)"),
    WirdSegment.Counter("ib9", 3),
    WirdSegment.PlainText("صَلَّى اللَّهُ عَلَيْهِ وَعَلَى آلِهِ وَأَصْحَابِهِ، وَأَزْوَاجِهِ وَأَهْلِ بَيْتِهِ بُكْرَةً أَصِيلًا، وَصَلِّ وَسَلِّمْ اللَّهُمَّ عَلَيْهِ وَعَلَى أَبِيهِ إِبْرَاهِيمَ خَلِيلِكَ، وَدَاوُدَ خَلِيفَتِكَ، وَمُوسَى كَلِيمِكَ، وَعِيسَى رُوحِكَ، وَإِسْحَقَ ذَبِيحِكَ، وَعَلَى جَمِيعِ إِخْوَانِهِمْ مِنَ الْأَنْبِيَاءِ وَالْمُرْسَلِينَ وَالْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ.")
)
