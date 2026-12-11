package com.example.sir.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.ScheherazadeNewFontFamily
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private const val SIR_INTERACTIVE_CONTENT_ASSET = "sir_al_asrar_interactive_content.json"
private val SirTashkeelRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED]")

private data class SirBookToken(
    val type: String,
    val text: String = "",
    val style: String = "normal",
    val id: String = "",
    val target: Int = 0,
    val label: String = "",
    val linkTarget: String = "",
)

private data class SirBookPoemLine(val left: String, val right: String)
private data class SirBookChapter(val id: String, val label: String)
private data class SirBookChapterGroup(val title: String, val items: List<SirBookChapter>)

private data class SirBookBlock(
    val type: String,
    val anchor: String = "",
    val title: String = "",
    val subtitle: String = "",
    val tokens: List<SirBookToken> = emptyList(),
    val lines: List<SirBookPoemLine> = emptyList(),
    val returnLabel: String = "",
    val returnTarget: String = "",
)

private data class SirBookContent(
    val counterCount: Int,
    val chapters: List<SirBookChapterGroup>,
    val blocks: List<SirBookBlock>,
) {
    companion object {
        fun read(context: Context): SirBookContent {
            val json = context.assets.open(SIR_INTERACTIVE_CONTENT_ASSET)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(json)
            val chapters = root.getJSONArray("chapters").toSirChapterGroups()
            val blocks = root.getJSONArray("blocks").toSirBookBlocks()
            return SirBookContent(
                counterCount = root.optInt("counterCount", 38),
                chapters = chapters,
                blocks = blocks,
            )
        }
    }
}

private fun JSONArray.toSirChapterGroups(): List<SirBookChapterGroup> = buildList {
    for (i in 0 until length()) {
        val group = getJSONObject(i)
        val itemsJson = group.getJSONArray("items")
        val items = buildList {
            for (j in 0 until itemsJson.length()) {
                val item = itemsJson.getJSONObject(j)
                add(SirBookChapter(item.optString("id"), item.optString("label")))
            }
        }
        add(SirBookChapterGroup(group.optString("title"), items))
    }
}

private fun JSONArray.toSirBookBlocks(): List<SirBookBlock> = buildList {
    for (i in 0 until length()) {
        val item = getJSONObject(i)
        val tokensJson = item.optJSONArray("tokens") ?: JSONArray()
        val tokens = buildList {
            for (j in 0 until tokensJson.length()) {
                val token = tokensJson.getJSONObject(j)
                add(
                    SirBookToken(
                        type = token.optString("type", "text"),
                        text = token.optString("text"),
                        style = token.optString("style", "normal"),
                        id = token.optString("id"),
                        target = token.optInt("target", 0),
                        label = token.optString("label"),
                        linkTarget = token.optString("target"),
                    ),
                )
            }
        }
        val linesJson = item.optJSONArray("lines") ?: JSONArray()
        val lines = buildList {
            for (j in 0 until linesJson.length()) {
                val line = linesJson.getJSONObject(j)
                add(SirBookPoemLine(line.optString("left"), line.optString("right")))
            }
        }
        add(
            SirBookBlock(
                type = item.optString("type"),
                anchor = item.optString("anchor"),
                title = item.optString("title"),
                subtitle = item.optString("subtitle"),
                tokens = tokens,
                lines = lines,
                returnLabel = item.optString("returnLabel"),
                returnTarget = item.optString("returnTarget"),
            ),
        )
    }
}

private data class SirBookPalette(
    val outside: Color,
    val paperTop: Color,
    val paperMiddle: Color,
    val paperBottom: Color,
    val paperEdge: Color,
    val frame: Color,
    val ink: Color,
    val muted: Color,
    val gold: Color,
    val goldDark: Color,
    val goldWash: Color,
    val rubric: Color,
    val pill: Color,
    val pillBorder: Color,
    val done: Color,
    val note: Color,
    val line: Color,
) {
    companion object {
        fun forTheme(isDark: Boolean) = if (isDark) {
            SirBookPalette(
                outside = Color(0xFF101713),
                paperTop = Color(0xFF1C2720),
                paperMiddle = Color(0xFF19231D),
                paperBottom = Color(0xFF151E19),
                paperEdge = Color(0xFF344131),
                frame = Color(0xFF84936D),
                ink = Color(0xFFF0E8D8),
                muted = Color(0xFFC8BAA0),
                gold = Color(0xFFB89B61),
                goldDark = Color(0xFFDDBD7E),
                goldWash = Color(0x25DDBD7E),
                rubric = Color(0xFFE5A39A),
                pill = Color(0x1FDDBD7E),
                pillBorder = Color(0xFFDDBD7E),
                done = Color(0xFF2E7044),
                note = Color(0xE619231D),
                line = Color(0x4DDDBD7E),
            )
        } else {
            SirBookPalette(
                outside = Color(0xFFECEAE3),
                paperTop = Color(0xFFFFFBEF),
                paperMiddle = Color(0xFFFFF8E3),
                paperBottom = Color(0xFFF5EACD),
                paperEdge = Color(0xFFD6C9A8),
                frame = Color(0xFF355B42),
                ink = Color(0xFF352616),
                muted = Color(0xFF705A37),
                gold = Color(0xFFC5A45F),
                goldDark = Color(0xFF77521D),
                goldWash = Color(0x29C5A45F),
                rubric = Color(0xFF8A3024),
                pill = Color(0x24C5A45F),
                pillBorder = Color(0xFFB3924E),
                done = Color(0xFF2E6F40),
                note = Color(0x66FFFDF4),
                line = Color(0x55B3924E),
            )
        }
    }
}

@Composable
internal fun SirInteractiveBook(
    isDark: Boolean,
    fontScale: Float,
    showTashkeel: Boolean,
    onScrollChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val contentResult = remember(context) { runCatching { SirBookContent.read(context) } }
    val palette = remember(isDark) { SirBookPalette.forTheme(isDark) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val anchorPositions = remember { mutableStateMapOf<String, Int>() }
    val counts = remember { mutableStateMapOf<String, Int>() }
    val scrollProgress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 0f else scrollState.value.toFloat() / scrollState.maxValue
        }
    }

    LaunchedEffect(scrollState) {
        var previous = scrollState.value
        snapshotFlow { scrollState.value }.collect { current ->
            val difference = current - previous
            if (current <= 4 || difference < -6) onScrollChromeVisibleChange(true)
            else if (difference > 6) onScrollChromeVisibleChange(false)
            previous = current
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.outside),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val pageModifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .fillMaxHeight()
                .padding(vertical = 8.dp)

            Box(
                modifier = pageModifier
                    .shadow(6.dp, RoundedCornerShape(7.dp))
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(palette.paperTop, palette.paperMiddle, palette.paperBottom),
                        ),
                    ),
            ) {
                when (val content = contentResult.getOrNull()) {
                    null -> Text(
                        text = "تعذّر فتح نص الورد المحلي.",
                        color = palette.ink,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> Column(
                        modifier = Modifier
                            .widthIn(max = 660.dp)
                            .fillMaxWidth()
                            .padding(start = 25.dp, end = 25.dp, top = 52.dp, bottom = 35.dp)
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SirBookTitle(palette = palette, fontScale = fontScale)
                        Spacer(Modifier.height(10.dp))
                        SirBookContentsIndex(
                            groups = content.chapters,
                            palette = palette,
                            fontScale = fontScale,
                            onSelect = { anchor ->
                                val position = anchorPositions[anchor] ?: return@SirBookContentsIndex
                                scope.launch { scrollState.animateScrollTo(position.coerceIn(0, scrollState.maxValue)) }
                            },
                        )
                        Spacer(Modifier.height(14.dp))
                        SirCounterProgress(
                            completed = content.blocks
                                .flatMap { it.tokens }
                                .filter { it.type == "counter" }
                                .count { (counts[it.id] ?: 0) >= it.target },
                            total = content.counterCount,
                            palette = palette,
                            fontScale = fontScale,
                            onReset = {
                                counts.clear()
                                Toast.makeText(context, "تم تصفير جميع العدادات", Toast.LENGTH_SHORT).show()
                            },
                        )
                        Spacer(Modifier.height(16.dp))
                        content.blocks.forEach { block ->
                            val blockModifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coordinates ->
                                    if (block.anchor.isNotEmpty()) {
                                        anchorPositions[block.anchor] = coordinates.positionInParent().y.toInt()
                                    }
                                    block.tokens.asSequence()
                                        .filter { it.type == "link" && it.linkTarget.isNotEmpty() }
                                        .forEach { anchorPositions[it.linkTarget] = coordinates.positionInParent().y.toInt() }
                                }
                                .padding(bottom = if (block.type == "heading") 4.dp else 8.dp)

                            when (block.type) {
                                "heading" -> SirBookSectionHeading(
                                    block = block,
                                    palette = palette,
                                    fontScale = fontScale,
                                    showTashkeel = showTashkeel,
                                    modifier = blockModifier,
                                )
                                "paragraph", "note", "footnote" -> SirBookParagraph(
                                    block = block,
                                    palette = palette,
                                    fontScale = fontScale,
                                    showTashkeel = showTashkeel,
                                    counts = counts,
                                    onCounterTap = { id, target ->
                                        val current = counts[id] ?: 0
                                        if (current < target) {
                                            counts[id] = current + 1
                                            if (current + 1 == target) {
                                                Toast.makeText(context, "أتممتَ العدد", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onCounterReset = { id -> counts[id] = 0 },
                                    onLink = { target ->
                                        val position = anchorPositions[target] ?: return@SirBookParagraph
                                        scope.launch { scrollState.animateScrollTo(position.coerceIn(0, scrollState.maxValue)) }
                                    },
                                    onReturn = { target ->
                                        val position = anchorPositions[target] ?: return@SirBookParagraph
                                        scope.launch { scrollState.animateScrollTo(position.coerceIn(0, scrollState.maxValue)) }
                                    },
                                    modifier = blockModifier,
                                )
                                "poem" -> SirBookPoem(
                                    lines = block.lines,
                                    palette = palette,
                                    fontScale = fontScale,
                                    showTashkeel = showTashkeel,
                                    modifier = blockModifier,
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.gold.copy(alpha = 0.48f)))
                        Spacer(Modifier.height(10.dp))
                        Text("✦ ۞ ✦", color = palette.goldDark, fontSize = 15.sp)
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerInset = 4.dp.toPx()
                    val middleInset = 7.dp.toPx()
                    val innerInset = 10.dp.toPx()
                    drawRoundRect(
                        color = palette.frame,
                        topLeft = Offset(outerInset, outerInset),
                        size = Size(size.width - outerInset * 2f, size.height - outerInset * 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                        style = Stroke(2.dp.toPx()),
                    )
                    drawRoundRect(
                        color = palette.gold.copy(alpha = 0.95f),
                        topLeft = Offset(middleInset, middleInset),
                        size = Size(size.width - middleInset * 2f, size.height - middleInset * 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
                        style = Stroke(1.dp.toPx()),
                    )
                    drawRoundRect(
                        color = palette.frame.copy(alpha = 0.9f),
                        topLeft = Offset(innerInset, innerInset),
                        size = Size(size.width - innerInset * 2f, size.height - innerInset * 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                        style = Stroke(0.8.dp.toPx()),
                    )
                    drawSirCornerOrnaments(palette.frame, palette.goldDark)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 52.dp)
                        .padding(top = 28.dp)
                        .fillMaxWidth()
                        .height(2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxWidth(scrollProgress.coerceIn(0f, 1f))
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(palette.gold, palette.done))),
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSirCornerOrnaments(frameColor: Color, goldColor: Color) {
    val unit = 1.dp.toPx()
    val extent = 35f
    val inset = 14f * unit
    val stroke = Stroke(1.2.dp.toPx())
    val locations = listOf(
        Triple(inset, inset, 1f to 1f),
        Triple(size.width - inset, inset, -1f to 1f),
        Triple(inset, size.height - inset, 1f to -1f),
        Triple(size.width - inset, size.height - inset, -1f to -1f),
    )
    locations.forEach { (originX, originY, signs) ->
        val sx = signs.first
        val sy = signs.second
        fun point(x: Float, y: Float) = Offset(originX + sx * x * unit, originY + sy * y * unit)
        val path = Path().apply {
            moveTo(point(2f, extent).x, point(2f, extent).y)
            lineTo(point(2f, 12f).x, point(2f, 12f).y)
            quadraticTo(point(2f, 2f).x, point(2f, 2f).y, point(12f, 2f).x, point(12f, 2f).y)
            lineTo(point(extent, 2f).x, point(extent, 2f).y)
            moveTo(point(2f, 24f).x, point(2f, 24f).y)
            quadraticTo(point(24f, 24f).x, point(24f, 24f).y, point(24f, 2f).x, point(24f, 2f).y)
            moveTo(point(2f, 16f).x, point(2f, 16f).y)
            lineTo(point(12f, 16f).x, point(12f, 16f).y)
            lineTo(point(12f, 2f).x, point(12f, 2f).y)
        }
        drawPath(path = path, color = frameColor, style = stroke)
        drawLine(goldColor, point(3f, 6f), point(10f, 6f), strokeWidth = 0.7.dp.toPx())
        drawLine(goldColor, point(6f, 3f), point(6f, 10f), strokeWidth = 0.7.dp.toPx())
        drawCircle(color = goldColor, radius = 1.7.dp.toPx(), center = point(7f, 7f))
    }
}

@Composable
private fun SirBookTitle(palette: SirBookPalette, fontScale: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "✽ سر الأسرار في ذكر الصلاة على النبي المختار ✽",
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * fontScale).sp,
            lineHeight = (36f * fontScale).sp,
            textAlign = TextAlign.Center,
            color = palette.goldDark,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "ويليه الصلوات الطيبية",
            fontFamily = ScheherazadeNewFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (19f * fontScale).sp,
            color = palette.rubric,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = "تأليف الشيخ أحمد الطيب بن البشير رضي الله عنه",
            fontFamily = ScheherazadeNewFontFamily,
            fontSize = (17f * fontScale).sp,
            color = palette.muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(11.dp))
        Box(Modifier.fillMaxWidth().height(12.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, palette.gold, Color.Transparent))),
            )
            Text(
                text = "✦",
                modifier = Modifier
                    .background(palette.paperTop)
                    .padding(horizontal = 9.dp),
                color = palette.goldDark,
                fontSize = 13.sp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SirBookContentsIndex(
    groups: List<SirBookChapterGroup>,
    palette: SirBookPalette,
    fontScale: Float,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(palette.note)
            .border(BorderStroke(1.3.dp, palette.frame.copy(alpha = 0.88f)), RoundedCornerShape(5.dp))
            .padding(5.dp)
            .border(BorderStroke(0.8.dp, palette.gold.copy(alpha = 0.9f)), RoundedCornerShape(3.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "۞ فهرس الفصول ۞",
            modifier = Modifier.fillMaxWidth(),
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (23f * fontScale).sp,
            color = palette.goldDark,
            textAlign = TextAlign.Center,
        )
        groups.forEach { group ->
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = group.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp),
                    fontFamily = ScheherazadeNewFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (18f * fontScale).sp,
                    color = palette.rubric,
                    textAlign = TextAlign.End,
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.gold.copy(alpha = 0.5f)),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    group.items.forEach { chapter ->
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clickable { onSelect(chapter.id) },
                            shape = RoundedCornerShape(6.dp),
                            color = palette.goldWash,
                            border = BorderStroke(0.9.dp, palette.gold.copy(alpha = 0.9f)),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chapter.label,
                                    fontFamily = ScheherazadeNewFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (14f * fontScale).sp,
                                    color = palette.ink,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SirCounterProgress(
    completed: Int,
    total: Int,
    palette: SirBookPalette,
    fontScale: Float,
    onReset: () -> Unit,
) {
    val safeTotal = total.coerceAtLeast(1)
    val percent = ((completed.toFloat() / safeTotal) * 100f).toInt().coerceIn(0, 100)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.note)
            .border(BorderStroke(1.dp, palette.gold), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "إنجاز العدادات التفاعلية في الوِرد",
                fontFamily = ScheherazadeNewFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (17f * fontScale).sp,
                color = palette.ink,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$completed / $safeTotal مكتمل ($percent%)",
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (14f * fontScale).sp,
                color = palette.goldDark,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(9.dp)
                .clip(CircleShape)
                .background(palette.goldDark.copy(alpha = 0.16f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percent / 100f)
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(palette.gold, palette.done))),
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 8.dp)
                .clickable(onClick = onReset),
            shape = RoundedCornerShape(6.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, palette.goldDark),
        ) {
            Text(
                text = "↺ تصفير العدادات",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (14f * fontScale).sp,
                color = palette.goldDark,
            )
        }
    }
}

@Composable
private fun SirBookSectionHeading(
    block: SirBookBlock,
    palette: SirBookPalette,
    fontScale: Float,
    showTashkeel: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(Brush.horizontalGradient(listOf(Color.Transparent, palette.goldWash, Color.Transparent)))
            .border(BorderStroke(1.2.dp, palette.gold), RoundedCornerShape(7.dp))
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = formatSirText(block.title, showTashkeel),
            modifier = Modifier.padding(vertical = 5.dp),
            fontFamily = ArefRuqaaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22f * fontScale).sp,
            lineHeight = (32f * fontScale).sp,
            color = palette.goldDark,
            textAlign = TextAlign.Center,
        )
        if (block.subtitle.isNotEmpty()) {
            Text(
                text = formatSirText(block.subtitle, showTashkeel),
                fontFamily = ScheherazadeNewFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (17f * fontScale).sp,
                color = palette.rubric,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SirBookParagraph(
    block: SirBookBlock,
    palette: SirBookPalette,
    fontScale: Float,
    showTashkeel: Boolean,
    counts: Map<String, Int>,
    onCounterTap: (String, Int) -> Unit,
    onCounterReset: (String) -> Unit,
    onLink: (String) -> Unit,
    onReturn: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val note = block.type == "note" || block.type == "footnote"
    val baseSize = (if (note) 18f else 22f) * fontScale
    val lineHeight = (if (note) 32f else 44f) * fontScale

    @Composable
    fun ParagraphText() {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val inlineHeight = (32f * fontScale).sp
            val inlineContent = mutableMapOf<String, InlineTextContent>()
            val annotated = buildAnnotatedString {
                block.tokens.forEachIndexed { index, token ->
                    when (token.type) {
                        "counter" -> {
                            val key = "sir_${block.anchor}_${index}_${token.id}"
                            val inlineWidth = minOf(
                                maxWidth.value * 0.78f,
                                token.label.length * 8.5f * fontScale + 48f * fontScale,
                            ).sp
                            inlineContent[key] = InlineTextContent(
                                placeholder = Placeholder(
                                    width = inlineWidth,
                                    height = inlineHeight,
                                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                                ),
                            ) {
                                SirInlineCounter(
                                    token = token,
                                    current = counts[token.id] ?: 0,
                                    fontScale = fontScale,
                                    palette = palette,
                                    onIncrement = { onCounterTap(token.id, token.target) },
                                    onReset = { onCounterReset(token.id) },
                                )
                            }
                            appendInlineContent(key, token.label)
                        }
                        "link" -> {
                            val key = "sir_link_${block.anchor}_$index"
                            inlineContent[key] = InlineTextContent(
                                placeholder = Placeholder(
                                    width = minOf(
                                        maxWidth.value * 0.54f,
                                        token.text.length * 8.5f * fontScale + 24f * fontScale,
                                    ).sp,
                                    height = (28f * fontScale).sp,
                                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                                ),
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { onLink(token.linkTarget) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = palette.goldWash,
                                    border = BorderStroke(1.dp, palette.goldDark.copy(alpha = 0.8f)),
                                ) {
                                    Box(Modifier.padding(horizontal = 6.dp, vertical = 2.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            token.text,
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (15f * fontScale).sp,
                                            color = palette.goldDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            appendInlineContent(key, token.text)
                        }
                        else -> {
                            val color = when (token.style) {
                                "rubric" -> palette.rubric
                                "ayah" -> palette.goldDark
                                else -> palette.ink
                            }
                            val weight = if (token.style == "rubric" || token.style == "ayah") FontWeight.Bold else FontWeight.Normal
                            withStyle(SpanStyle(color = color, fontWeight = weight)) {
                                append(formatSirText(token.text, showTashkeel))
                            }
                        }
                    }
                }
            }
            Text(
                text = annotated,
                inlineContent = inlineContent,
                modifier = Modifier.fillMaxWidth(),
                style = TextStyle(
                    fontFamily = ScheherazadeNewFontFamily,
                    fontSize = baseSize.sp,
                    lineHeight = lineHeight.sp,
                    color = palette.ink,
                    textAlign = TextAlign.Justify,
                ),
            )
        }
    }

    if (note) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(7.dp),
            color = palette.note,
            border = if (block.type == "footnote") {
                BorderStroke(1.dp, palette.goldDark.copy(alpha = 0.6f))
            } else {
                null
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(3.dp).heightIn(min = 28.dp).background(palette.goldDark))
                Spacer(Modifier.width(7.dp))
                Column(modifier = Modifier.weight(1f)) {
                    ParagraphText()
                    if (block.type == "footnote" && block.returnLabel.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 6.dp)
                                .clickable { onReturn(block.returnTarget) },
                            shape = RoundedCornerShape(5.dp),
                            color = palette.paperTop.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, palette.goldDark.copy(alpha = 0.65f)),
                        ) {
                            Text(
                                text = block.returnLabel,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                fontFamily = AmiriFontFamily,
                                fontSize = (14f * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.goldDark,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(7.dp))
                Box(Modifier.width(3.dp).heightIn(min = 28.dp).background(palette.goldDark))
            }
        }
    } else {
        Box(modifier = modifier.padding(vertical = 4.dp)) { ParagraphText() }
    }
}

@Composable
private fun SirInlineCounter(
    token: SirBookToken,
    current: Int,
    fontScale: Float,
    palette: SirBookPalette,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
) {
    val done = current >= token.target
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 28.dp)
                .clickable(onClick = onIncrement),
            shape = CircleShape,
            color = if (done) palette.done else palette.pill,
            border = BorderStroke(1.5.dp, if (done) palette.done else palette.pillBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = token.label,
                    modifier = Modifier.weight(1f, fill = false),
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (14f * fontScale).sp,
                    color = if (done) Color.White else palette.goldDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$current / ${token.target}",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * fontScale).sp,
                    color = if (done) Color.White else palette.goldDark,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(3.dp))
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(palette.paperTop.copy(alpha = 0.35f))
                .border(1.dp, palette.goldDark, RoundedCornerShape(5.dp))
                .clickable(onClick = onReset),
            contentAlignment = Alignment.Center,
        ) {
            Text("↺", color = palette.goldDark, fontSize = (14f * fontScale).sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SirBookPoem(
    lines: List<SirBookPoemLine>,
    palette: SirBookPalette,
    fontScale: Float,
    showTashkeel: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
        lines.forEach { line ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
            ) {
                Text(
                    text = formatSirText(line.left, showTashkeel),
                    fontFamily = ScheherazadeNewFontFamily,
                    fontSize = (21f * fontScale).sp,
                    lineHeight = (36f * fontScale).sp,
                    color = palette.ink,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "❖",
                        color = palette.goldDark,
                        fontSize = (13f * fontScale).sp,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Text(
                        text = formatSirText(line.right, showTashkeel),
                        fontFamily = ScheherazadeNewFontFamily,
                        fontSize = (21f * fontScale).sp,
                        lineHeight = (36f * fontScale).sp,
                        color = palette.ink,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .height(1.dp)
                        .background(palette.line),
                )
            }
        }
    }
}

private fun formatSirText(text: String, showTashkeel: Boolean): String =
    if (showTashkeel) text else text.replace(SirTashkeelRegex, "")
