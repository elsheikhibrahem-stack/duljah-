package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.os.SystemClock
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.DuljahDataRepository
import com.example.model.DailyProgress
import com.example.model.DhikrItem
import com.example.model.DhikrSection
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.model.SectionId
import com.example.ui.components.DuljahCard
import com.example.ui.components.performGentleHaptic
import com.example.ui.components.rememberLazyListScrollChromeConnection
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.ReadingPaperBorderColor
import com.example.ui.theme.ReadingPaperColor
import com.example.ui.theme.ReadingPaperSoftColor
import com.example.ui.viewmodel.ReaderUiState
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

const val OPENING_WIRD_AYAH = "﴿وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ﴾"
const val CLOSING_WIRD_AYAH = "﴿الْحَمْدُ لِلَّهِ الَّذِي هَدَانَا لِهَذَا وَمَا كُنَّا لِنَهْتَدِيَ لَوْلا أَنْ هَدَانَا اللَّهُ﴾"

fun SectionId.hasOpeningClosingAyahs(): Boolean = when (this) {
    SectionId.MORNING,
    SectionId.EVENING,
    SectionId.NIGHT,
    SectionId.OPENING_MORNING,
    SectionId.SUPPLICATIONS -> true
    else -> false
}

@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    settings: DuljahSettings,
    sirAlAsrarBookmark: ReadingBookmark,
    onBack: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onCycleFontScale: () -> Unit,
    onIncrementDhikr: (String) -> Unit,
    onSaveSirBookmark: (Int, Int, Float) -> Unit,
    onRetry: () -> Unit,
    onResetDhikr: (String) -> Unit = {},
    onResetSectionCounters: (List<String>) -> Unit = {},
    progress: DailyProgress = DailyProgress(),
    showBackButton: Boolean = true,
    onReadingChromeVisibleChange: (Boolean) -> Unit = {},
    topModeSlot: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var savedBookmarkFeedback by remember { mutableStateOf(false) }
    var showChrome by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(showChrome) {
        onReadingChromeVisibleChange(showChrome)
    }

    val scrollChromeConnection = rememberLazyListScrollChromeConnection(
        listState = listState,
        onChromeVisibleChange = { showChrome = it },
    )

    val pageBackground = if (colors.isDark) colors.background else ReadingPaperColor
    val pageSurface = if (colors.isDark) colors.surface else ReadingPaperColor
    val pageBorder = if (colors.isDark) colors.border else ReadingPaperBorderColor

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (uiState) {
            is ReaderUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.gold)
                }
            }

            is ReaderUiState.Error -> {
                Box(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    DuljahCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = colors.danger,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.text,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.gold,
                                    contentColor = colors.onGold,
                                ),
                            ) {
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }
            }

            is ReaderUiState.Ready -> {
                val section = uiState.section
                val items = uiState.items
                val isSir = section.id == SectionId.SIR_AL_ASRAR
                val isSammaniWird = section.id == SectionId.SAMMANI_WIRD
                val isStandaloneHtml = isSammaniWird ||
                    section.id == SectionId.OPENING_MORNING ||
                    section.id == SectionId.SUPPLICATIONS ||
                    section.id == SectionId.NIGHT_SUPPLICATIONS
                val showAyahFraming = section.id.hasOpeningClosingAyahs()
                val context = LocalContext.current
                val itemIds = remember(items) { items.map { it.id } }

                LaunchedEffect(section.id) {
                    showChrome = true
                }

                DisposableEffect(section.id, itemIds) {
                    onDispose {
                        val activity = context as? Activity
                        if (activity?.isChangingConfigurations != true && itemIds.isNotEmpty()) {
                            onResetSectionCounters(itemIds)
                        }
                    }
                }

                LaunchedEffect(section.id, sirAlAsrarBookmark.hasSavedBookmark) {
                    if (isSir && sirAlAsrarBookmark.hasSavedBookmark && items.isNotEmpty()) {
                        val idx = sirAlAsrarBookmark.itemIndex.coerceIn(0, items.lastIndex)
                        listState.scrollToItem(idx, sirAlAsrarBookmark.itemOffset)
                    }
                }

                AnimatedVisibility(
                    visible = showChrome,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        topModeSlot?.invoke()

                        Surface(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = pageSurface,
                            border = BorderStroke(1.dp, pageBorder),
                        ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reader_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = colors.text,
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section.title,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = section.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (!isStandaloneHtml) {
                            TextButton(
                                onClick = onToggleTashkeel,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("reader_tashkeel_toggle"),
                            ) {
                                Text(
                                    text = if (settings.showTashkeel) "تشكيل ✓" else "بلا تشكيل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.gold,
                                )
                            }
                        }

                        if (!isSammaniWird) {
                            IconButton(
                                onClick = onCycleFontScale,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reader_font_scale_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FormatSize,
                                    contentDescription = "تغيير حجم الخط",
                                    tint = colors.gold,
                                )
                            }
                        }

                        if (isSir) {
                            IconButton(
                                onClick = {
                                    val firstIdx = listState.firstVisibleItemIndex
                                    val offset = listState.firstVisibleItemScrollOffset
                                    val pct = if (items.isNotEmpty()) ((firstIdx + 1).toFloat() / items.size) * 100f else 0f
                                    onSaveSirBookmark(firstIdx, offset, pct)
                                    savedBookmarkFeedback = true
                                    scope.launch {
                                        kotlinx.coroutines.delay(1800)
                                        savedBookmarkFeedback = false
                                    }
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = "حفظ موضع القراءة",
                                    tint = colors.gold,
                                )
                            }
                        }
                    }
                }
                    }
                }

                if (savedBookmarkFeedback) {
                    Text(
                        text = "تم حفظ موضع القراءة",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.success,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                when (section.id) {
                    SectionId.SAMMANI_WIRD -> {
                        LocalAssetHtmlWebView(
                            assetName = "sammani_wird.html",
                            isDark = colors.isDark,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            applyAppSettings = false,
                            onScrollChromeVisibleChange = { showChrome = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("sammani_wird_webview"),
                        )
                    }
                    SectionId.NIGHT_SUPPLICATIONS -> {
                        LocalAssetHtmlWebView(
                            assetName = "night_supplications.html",
                            isDark = colors.isDark,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            onScrollChromeVisibleChange = { showChrome = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("night_supplications_webview"),
                        )
                    }
                    SectionId.OPENING_MORNING -> {
                        LocalAssetHtmlWebView(
                            assetName = "opening_morning_adhkar.html",
                            isDark = colors.isDark,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            onScrollChromeVisibleChange = { showChrome = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("opening_morning_adhkar_webview"),
                        )
                    }

                    SectionId.MORNING, SectionId.EVENING, SectionId.DAILY -> {
                        val pageDataJson = remember(section, items) {
                            buildDhikrPageDataJson(section, items)
                        }
                        val counterProgressJson = remember(items, progress.itemProgress) {
                            buildDhikrProgressJson(items, progress.itemProgress)
                        }
                        LocalAssetHtmlWebView(
                            assetName = "dhikr_sections.html",
                            isDark = colors.isDark,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            pageDataJson = pageDataJson,
                            counterProgressJson = counterProgressJson,
                            onDhikrTap = { itemId ->
                                val item = items.firstOrNull { it.id == itemId }
                                val countDone = progress.itemProgress[itemId] ?: 0
                                val willComplete = item != null && countDone + 1 >= item.count
                                performGentleHaptic(settings.haptics, view, haptic, strong = willComplete)
                                onIncrementDhikr(itemId)
                            },
                            onDhikrReset = onResetDhikr,
                            onScrollChromeVisibleChange = { showChrome = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("${section.id.key}_html_webview"),
                        )
                    }

                    SectionId.SUPPLICATIONS -> {
                        LocalAssetHtmlWebView(
                            assetName = "dua_sunrise_sunset.html",
                            isDark = colors.isDark,
                            fontScale = settings.fontScale,
                            showTashkeel = settings.showTashkeel,
                            onScrollChromeVisibleChange = { showChrome = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("supplications_dua_webview"),
                        )
                    }

                    else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .nestedScroll(scrollChromeConnection),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (showAyahFraming) {
                            item(key = "opening_ayah") {
                                WirdAyahBanner(
                                    label = "جملة استفتاحية",
                                    ayah = OPENING_WIRD_AYAH,
                                    fontScale = settings.fontScale,
                                    modifier = Modifier.testTag("reader_opening_ayah"),
                                )
                            }
                        }

                        items(items, key = { it.id }) { item ->
                            val countDone = progress.itemProgress[item.id] ?: 0
                            DhikrItemCard(
                                item = item,
                                countDone = countDone,
                                showTashkeel = settings.showTashkeel,
                                fontScale = settings.fontScale,
                                isLongReading = section.id.isLongReading,
                                onTapCount = {
                                    val willComplete = countDone + 1 >= item.count
                                    performGentleHaptic(settings.haptics, view, haptic, strong = willComplete)
                                    onIncrementDhikr(item.id)
                                },
                                onResetCount = { onResetDhikr(item.id) },
                            )
                        }

                        if (showAyahFraming) {
                            item(key = "closing_ayah") {
                                WirdAyahBanner(
                                    label = "جملة ختامية",
                                    ayah = CLOSING_WIRD_AYAH,
                                    fontScale = settings.fontScale,
                                    modifier = Modifier.testTag("reader_closing_ayah"),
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun LocalAssetHtmlWebView(
    assetName: String,
    isDark: Boolean,
    fontScale: Float,
    showTashkeel: Boolean,
    applyAppSettings: Boolean = true,
    pageDataJson: String? = null,
    counterProgressJson: String = "{}",
    onDhikrTap: (String) -> Unit = {},
    onDhikrReset: (String) -> Unit = {},
    onScrollChromeVisibleChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    var pageLoaded by remember(assetName) { mutableStateOf(false) }
    var appliedPageDataJson by remember(assetName) { mutableStateOf<String?>(null) }
    val currentScrollCallback by rememberUpdatedState(onScrollChromeVisibleChange)
    val currentIsDark by rememberUpdatedState(isDark)
    val currentFontScale by rememberUpdatedState(fontScale)
    val currentShowTashkeel by rememberUpdatedState(showTashkeel)
    val currentPageDataJson by rememberUpdatedState(pageDataJson)
    val currentCounterProgressJson by rememberUpdatedState(counterProgressJson)
    val currentDhikrTap by rememberUpdatedState(onDhikrTap)
    val currentDhikrReset by rememberUpdatedState(onDhikrReset)

    val hostBackground = if (colors.isDark) colors.background else ReadingPaperColor

    Box(
        modifier = modifier.background(hostBackground),
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val htmlContent = runCatching {
                    ctx.assets.open(assetName)
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrDefault("")

                val webView = WebView(ctx)
                webView.addJavascriptInterface(object {
                    @JavascriptInterface
                    fun increment(id: String) {
                        webView.post { currentDhikrTap(id) }
                    }

                    @JavascriptInterface
                    fun reset(id: String) {
                        webView.post { currentDhikrReset(id) }
                    }
                }, "DuljahBridge")
                webView.apply {
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    var accumulatedDelta = 0
                    var lastToggleUptime = 0L
                    setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                        val now = SystemClock.uptimeMillis()
                        if (now - lastToggleUptime < 320L) {
                            accumulatedDelta = 0
                            return@setOnScrollChangeListener
                        }
                        if (scrollY <= 16) {
                            accumulatedDelta = 0
                            currentScrollCallback(true)
                            return@setOnScrollChangeListener
                        }
                        val dy = scrollY - oldScrollY
                        if ((dy > 0 && accumulatedDelta < 0) || (dy < 0 && accumulatedDelta > 0)) {
                            accumulatedDelta = 0
                        }
                        accumulatedDelta += dy
                        if (accumulatedDelta > 44 && scrollY > 48) {
                            lastToggleUptime = now
                            accumulatedDelta = 0
                            currentScrollCallback(false)
                        } else if (accumulatedDelta < -36) {
                            lastToggleUptime = now
                            accumulatedDelta = 0
                            currentScrollCallback(true)
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            val localPath = request?.url
                                ?.takeIf { it.scheme == "https" && it.host == "duljah.local" }
                                ?.path
                                ?.removePrefix("/")
                            if (!localPath.isNullOrBlank() && localPath.split('/').none { it == "." || it == ".." }) {
                                val fontRes = when (localPath) {
                                    "amiri.ttf" -> R.font.amiri
                                    "amiri_bold.ttf" -> R.font.amiri_bold
                                    "amiri_quran.ttf" -> R.font.amiri_quran
                                    "cairo.ttf" -> R.font.cairo
                                    else -> null
                                }
                                if (fontRes != null) {
                                    val stream = runCatching {
                                        ctx.resources.openRawResource(fontRes)
                                    }.getOrNull()
                                    if (stream != null) {
                                        return WebResourceResponse("font/ttf", null, stream)
                                    }
                                }
                                val extension = localPath.substringAfterLast('.', "").lowercase()
                                val mimeType = when (extension) {
                                    "css" -> "text/css"
                                    "js" -> "application/javascript"
                                    "woff2" -> "font/woff2"
                                    else -> null
                                }
                                if (mimeType != null) {
                                    val stream = runCatching {
                                        ctx.assets.open(localPath)
                                    }.getOrNull()
                                    if (stream != null) {
                                        val encoding = if (extension == "css" || extension == "js") "UTF-8" else null
                                        return WebResourceResponse(mimeType, encoding, stream)
                                    }
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean = request?.url?.toString()?.startsWith("https://duljah.local/") != true

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            val dataJson = currentPageDataJson
                            if (!dataJson.isNullOrBlank()) {
                                view?.evaluateJavascript(
                                    "if (typeof window.setDhikrData === 'function') window.setDhikrData($dataJson);" +
                                        "if (typeof window.setDhikrProgress === 'function') window.setDhikrProgress($currentCounterProgressJson);",
                                    null,
                                )
                                appliedPageDataJson = dataJson
                            }
                            pageLoaded = true
                            if (applyAppSettings) {
                                val themeArg = if (currentIsDark) "dark" else "light"
                                val scaledFontSize = 1.55f * currentFontScale
                                view?.evaluateJavascript(
                                    "if (typeof window.setAppTheme === 'function') window.setAppTheme('$themeArg');" +
                                        "if (typeof window.setAppFontScale === 'function') window.setAppFontScale($currentFontScale); " +
                                        "else document.documentElement.style.setProperty('--font-size-base', '${scaledFontSize}rem');" +
                                        "if (typeof window.setAppShowTashkeel === 'function') window.setAppShowTashkeel($currentShowTashkeel);",
                                    null,
                                )
                            }
                        }
                    }
                    loadDataWithBaseURL(
                        "https://duljah.local/",
                        htmlContent,
                        "text/html",
                        "UTF-8",
                        null,
                    )
                }
            },
            update = { webView ->
                if (pageLoaded) {
                    val dataJson = pageDataJson
                    if (!dataJson.isNullOrBlank() && dataJson != appliedPageDataJson) {
                        webView.evaluateJavascript(
                            "if (typeof window.setDhikrData === 'function') window.setDhikrData($dataJson);",
                            null,
                        )
                        appliedPageDataJson = dataJson
                    }
                    if (!counterProgressJson.isBlank()) {
                        webView.evaluateJavascript(
                            "if (typeof window.setDhikrProgress === 'function') window.setDhikrProgress($counterProgressJson);",
                            null,
                        )
                    }
                    if (applyAppSettings) {
                        val themeArg = if (isDark) "dark" else "light"
                        val scaledFontSize = 1.55f * fontScale
                        webView.evaluateJavascript(
                            "if (typeof window.setAppTheme === 'function') window.setAppTheme('$themeArg');" +
                                "if (typeof window.setAppFontScale === 'function') window.setAppFontScale($fontScale); " +
                                "else document.documentElement.style.setProperty('--font-size-base', '${scaledFontSize}rem');" +
                                "if (typeof window.setAppShowTashkeel === 'function') window.setAppShowTashkeel($showTashkeel);",
                            null,
                        )
                    }
                }
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.destroy()
            },
        )
    }
}

private fun buildDhikrPageDataJson(section: DhikrSection, items: List<DhikrItem>): String {
    val itemArray = JSONArray()
    items.forEach { item ->
        itemArray.put(
            JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("text", item.text)
                .put("count", item.count)
                .put("virtue", item.virtue),
        )
    }
    return JSONObject()
        .put("title", section.title)
        .put("subtitle", section.subtitle)
        .put("countLabel", section.itemCountLabel)
        .put("openingAyah", if (section.id.hasOpeningClosingAyahs()) OPENING_WIRD_AYAH else "")
        .put("closingAyah", if (section.id.hasOpeningClosingAyahs()) CLOSING_WIRD_AYAH else "")
        .put("items", itemArray)
        .toString()
}

private fun buildDhikrProgressJson(items: List<DhikrItem>, progress: Map<String, Int>): String {
    val progressObject = JSONObject()
    items.forEach { item -> progressObject.put(item.id, progress[item.id] ?: 0) }
    return progressObject.toString()
}

@Composable
private fun WirdAyahBanner(
    label: String,
    ayah: String,
    fontScale: Float,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    DuljahCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = colors.gold.copy(alpha = 0.50f),
        backgroundColor = if (colors.isDark) colors.gold.copy(alpha = 0.08f) else ReadingPaperSoftColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.gold,
            )
            Text(
                text = ayah,
                style = TextStyle(
                    fontFamily = NaskhFontFamily,
                    fontSize = (21f * fontScale).sp,
                    lineHeight = (36f * fontScale).sp,
                    textDirection = TextDirection.Rtl,
                    textAlign = TextAlign.Center,
                ),
                color = colors.text,
            )
        }
    }
}

@Composable
private fun DhikrItemCard(
    item: DhikrItem,
    countDone: Int,
    showTashkeel: Boolean,
    fontScale: Float,
    isLongReading: Boolean,
    onTapCount: () -> Unit,
    onResetCount: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val target = item.count.coerceAtLeast(1)
    val completed = countDone >= target
    val displayText = remember(item.text, showTashkeel) {
        DuljahDataRepository.formatText(item.text, showTashkeel)
    }

    val cardBackground = if (colors.isDark) colors.surface else ReadingPaperColor
    val cardSoftBackground = if (colors.isDark) colors.surfaceAlt else ReadingPaperSoftColor
    val cardDefaultBorder = if (colors.isDark) colors.border else ReadingPaperBorderColor

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        DuljahCard(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .let { base ->
                    if (!isLongReading) base.clickable(onClick = onTapCount) else base
                }
                .testTag("dhikr_card_${item.id}"),
            backgroundColor = cardBackground,
            borderColor = when {
                completed && !isLongReading -> colors.success.copy(alpha = 0.65f)
                !isLongReading && target > 1 -> colors.gold.copy(alpha = 0.48f)
                else -> cardDefaultBorder
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDirection = TextDirection.Rtl,
                        ),
                        color = colors.gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (!isLongReading) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (completed) colors.success.copy(alpha = 0.16f) else cardSoftBackground,
                            border = BorderStroke(1.dp, if (completed) colors.success else cardDefaultBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.success,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = "${toArabicIndic(countDone)} / ${toArabicIndic(target)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (completed) colors.success else colors.text,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = displayText,
                    style = TextStyle(
                        fontFamily = NaskhFontFamily,
                        fontSize = (22f * fontScale).sp,
                        lineHeight = (40f * fontScale).sp,
                        textDirection = TextDirection.Rtl,
                        textAlign = TextAlign.Start,
                    ),
                    color = colors.text,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (item.virtue.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cardSoftBackground,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = item.virtue,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Start,
                            ),
                            color = colors.muted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                if (!isLongReading && target > 1) {
                    val fraction = (countDone.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (completed) colors.success else colors.gold,
                        trackColor = cardSoftBackground,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onTapCount,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (completed) colors.success.copy(alpha = 0.2f) else colors.gold,
                                contentColor = if (completed) colors.success else colors.onGold,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dhikr_counter_button_${item.id}"),
                        ) {
                            val remaining = (target - countDone).coerceAtLeast(0)
                            Text(
                                text = if (completed) {
                                    "اكتمل العدد (${toArabicIndic(countDone)}) · إضافة +"
                                } else {
                                    "عدّاد الذكر · المتبقي ${toArabicIndic(remaining)}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        if (countDone > 0) {
                            IconButton(
                                onClick = onResetCount,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dhikr_reset_button_${item.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "تصفير عداد ${item.title}",
                                    tint = colors.muted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
