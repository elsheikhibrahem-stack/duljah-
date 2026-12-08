package com.example.mushaf.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mushaf.model.MushafAssetStatus
import com.example.mushaf.model.MushafBookmark
import com.example.mushaf.model.QuranVerse
import com.example.mushaf.model.RecitationBookmark
import com.example.mushaf.model.SurahIndexEntry
import com.example.ui.components.DuljahCard
import com.example.ui.components.IslamicBookmarkRibbonIcon
import com.example.ui.components.MushafAyahHeadRibbon
import com.example.ui.components.rememberLazyListScrollChromeConnection
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun MushafScreen(
    viewModel: MushafViewModel,
    onBack: (() -> Unit)? = null,
    onToggleTheme: (() -> Unit)? = null,
    onReadingChromeVisibleChange: (Boolean) -> Unit = {},
    bottomBarPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val context = LocalContext.current
    val assetStatus by viewModel.assetStatus.collectAsStateWithLifecycle()
    val currentSurahNumber by viewModel.currentSurahNumber.collectAsStateWithLifecycle()
    val currentAyahNumber by viewModel.currentAyahNumber.collectAsStateWithLifecycle()
    val highlightedAyah by viewModel.highlightedAyah.collectAsStateWithLifecycle()
    val scrollToAyahRequest by viewModel.scrollToAyahRequest.collectAsStateWithLifecycle()
    val scrollToPageRequest by viewModel.scrollToPageRequest.collectAsStateWithLifecycle()
    val bookmarkPulseSignal by viewModel.bookmarkPulseSignal.collectAsStateWithLifecycle()
    val currentSurahVerses by viewModel.currentSurahVerses.collectAsStateWithLifecycle()
    val isLoadingVerses by viewModel.isLoadingVerses.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val preferImageMode by viewModel.preferImageMode.collectAsStateWithLifecycle()
    val readerFontScale by viewModel.readerFontScale.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val lastSavedPosition by viewModel.lastSavedPosition.collectAsStateWithLifecycle()
    val lastSavedSurahName by viewModel.lastSavedSurahName.collectAsStateWithLifecycle()
    val recitationBookmark by viewModel.recitationBookmark.collectAsStateWithLifecycle()
    val recitationBookmarkSurahName by viewModel.recitationBookmarkSurahName.collectAsStateWithLifecycle()
    val recitationNotice by viewModel.recitationNotice.collectAsStateWithLifecycle()
    val currentSurah by viewModel.currentSurah.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()

    var showSurahIndex by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var showAttribution by rememberSaveable { mutableStateOf(false) }
    var activeToastBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recitationNotice?.seq) {
        val notice = recitationNotice ?: return@LaunchedEffect
        Toast.makeText(context, notice.message, Toast.LENGTH_SHORT).show()
        activeToastBanner = notice.message
        viewModel.consumeRecitationNotice()
        delay(2600L)
        activeToastBanner = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (val status = assetStatus) {
            is MushafAssetStatus.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = colors.gold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "جارٍ تجهيز المصحف الشريف…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }
            }

            is MushafAssetStatus.MissingOrInvalid -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DuljahCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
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
                                text = status.summaryMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.text,
                                textAlign = TextAlign.Center,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = viewModel::refreshAssets,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.gold,
                                        contentColor = colors.onGold,
                                    ),
                                ) {
                                    Text("إعادة الفحص")
                                }
                                TextButton(onClick = { showAttribution = true }) {
                                    Text("تفاصيل الملفات", color = colors.gold)
                                }
                            }
                        }
                    }
                }
            }

            is MushafAssetStatus.Ready -> {
                val isBookmarked = remember(bookmarks, currentSurahNumber, currentAyahNumber, currentPage) {
                    bookmarks.any {
                        it.pageNumber == currentPage ||
                            (it.surahNumber == currentSurahNumber && it.ayahNumber == currentAyahNumber)
                    }
                }

                if (preferImageMode && status.hasPageImages) {
                    MushafImageReader(
                        totalPages = status.totalPages,
                        currentPage = currentPage,
                        currentSurah = currentSurah,
                        isBookmarked = isBookmarked,
                        recitationBookmark = recitationBookmark,
                        scrollToPageRequest = scrollToPageRequest,
                        bookmarkPulseSignal = bookmarkPulseSignal,
                        loadBitmap = viewModel::loadPageBitmap,
                        onPageChanged = viewModel::onPageSelected,
                        onConsumeScrollToPageRequest = viewModel::consumeScrollToPageRequest,
                        onSetImageRecitationBookmark = viewModel::setImageRecitationBookmark,
                        onBack = onBack,
                        onToggleBookmark = viewModel::toggleCurrentBookmark,
                        onSwitchToText = {
                            onReadingChromeVisibleChange(true)
                            viewModel.setImageReaderMode(false)
                        },
                        onToggleTheme = onToggleTheme,
                        onOpenSurahIndex = { showSurahIndex = true },
                        onOpenSearch = { showSearch = true },
                        onOpenBookmarks = { showBookmarks = true },
                        onOpenAttribution = { showAttribution = true },
                        onReadingChromeVisibleChange = onReadingChromeVisibleChange,
                        bottomBarPadding = bottomBarPadding,
                    )
                } else {
                    MushafUthmaniTextReader(
                        currentSurah = currentSurah,
                        currentPage = currentPage,
                        verses = currentSurahVerses,
                        isLoading = isLoadingVerses,
                        highlightedAyah = highlightedAyah,
                        scrollToAyahRequest = scrollToAyahRequest,
                        bookmarks = bookmarks,
                        recitationBookmark = recitationBookmark,
                        recitationBookmarkSurahName = recitationBookmarkSurahName,
                        fontScale = readerFontScale,
                        hasPageImages = status.hasPageImages,
                        onConsumeScrollRequest = viewModel::consumeScrollRequest,
                        onVisibleAyahChanged = viewModel::onVisibleAyahChanged,
                        onToggleAyahBookmark = { ayah ->
                            viewModel.toggleAyahBookmark(currentSurahNumber, ayah)
                        },
                        onSetRecitationBookmark = viewModel::setRecitationBookmark,
                        onClearRecitationBookmark = viewModel::clearRecitationBookmark,
                        onBack = onBack,
                        onPrevSurah = viewModel::selectPreviousSurah,
                        onNextSurah = viewModel::selectNextSurah,
                        onDecreaseFont = viewModel::decreaseReaderFont,
                        onIncreaseFont = viewModel::increaseReaderFont,
                        onSwitchToImage = {
                            onReadingChromeVisibleChange(true)
                            viewModel.setImageReaderMode(true)
                        },
                        onToggleTheme = onToggleTheme,
                        onOpenSurahIndex = { showSurahIndex = true },
                        onOpenSearch = { showSearch = true },
                        onOpenBookmarks = { showBookmarks = true },
                        onOpenAttribution = { showAttribution = true },
                        onReadingChromeVisibleChange = onReadingChromeVisibleChange,
                        bottomBarPadding = bottomBarPadding,
                    )
                }

                if (showSurahIndex) {
                    SurahIndexSheet(
                        surahs = status.surahs,
                        currentSurahNumber = currentSurahNumber,
                        onSelectSurah = viewModel::openSurah,
                        onDismiss = { showSurahIndex = false },
                    )
                }

                if (showSearch) {
                    QuranSearchSheet(
                        searchState = searchState,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSubmitSearch = viewModel::submitSearchNow,
                        onSelectResult = viewModel::openSearchResult,
                        onDismiss = { showSearch = false },
                    )
                }

                if (showBookmarks) {
                    MushafBookmarksSheet(
                        lastSavedPosition = lastSavedPosition,
                        lastSavedSurahName = lastSavedSurahName,
                        recitationBookmark = recitationBookmark,
                        recitationBookmarkSurahName = recitationBookmarkSurahName,
                        bookmarks = bookmarks,
                        onRestoreLastPosition = viewModel::restoreLastSavedPosition,
                        onResumeRecitationBookmark = viewModel::resumeRecitationBookmark,
                        onClearRecitationBookmark = viewModel::clearRecitationBookmark,
                        onSelectBookmark = viewModel::openBookmark,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        onDismiss = { showBookmarks = false },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = activeToastBanner != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 80.dp, start = 20.dp, end = 20.dp),
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.emerald,
                    border = BorderStroke(1.2.dp, colors.gold),
                    shadowElevation = 8.dp,
                    modifier = Modifier.testTag("mushaf_recitation_toast_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IslamicBookmarkRibbonIcon(
                            tint = colors.gold,
                            accentTint = colors.onGold,
                            filled = true,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = activeToastBanner.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (showAttribution) {
            MushafAttributionAndStatusSheet(
                assetStatus = assetStatus,
                preferImageMode = preferImageMode,
                onSelectReaderMode = viewModel::setImageReaderMode,
                onRefreshStatus = viewModel::refreshAssets,
                onDismiss = { showAttribution = false },
            )
        }
    }
}

@Composable
private fun MushafImageReader(
    totalPages: Int,
    currentPage: Int,
    currentSurah: SurahIndexEntry?,
    isBookmarked: Boolean,
    recitationBookmark: RecitationBookmark,
    scrollToPageRequest: ScrollToPageRequest?,
    bookmarkPulseSignal: Int,
    loadBitmap: suspend (Int) -> Result<Bitmap>,
    onPageChanged: (Int) -> Unit,
    onConsumeScrollToPageRequest: () -> Unit,
    onSetImageRecitationBookmark: (pageNumber: Int, xPercent: Float, yPercent: Float) -> Unit,
    onBack: (() -> Unit)?,
    onToggleBookmark: () -> Unit,
    onSwitchToText: () -> Unit,
    onToggleTheme: (() -> Unit)?,
    onOpenSurahIndex: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenAttribution: () -> Unit,
    onReadingChromeVisibleChange: (Boolean) -> Unit,
    bottomBarPadding: Dp,
) {
    val colors = DuljahThemeTokens.colors
    val isNightMode = colors.isDark
    val stageBackground = if (isNightMode) Color.Black else MushafLightPaperColor
    val barSurfaceColor = if (isNightMode) Color(0xEE0E1319) else colors.surface.copy(alpha = 0.96f)
    val barBorderColor = if (isNightMode) Color(0xFF283747) else colors.border
    val scope = rememberCoroutineScope()
    val safeTotalPages = totalPages.coerceAtLeast(1)
    val initialIndex = (currentPage - 1).coerceIn(0, safeTotalPages - 1)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    var showOverlayControls by rememberSaveable { mutableStateOf(true) }
    var currentPageZoom by remember { mutableFloatStateOf(1f) }
    var zoomResetSignal by remember { mutableIntStateOf(0) }
    var lastReportedPage by remember { mutableIntStateOf(currentPage.coerceIn(1, safeTotalPages)) }

    val activePage by remember(safeTotalPages) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                (listState.firstVisibleItemIndex + 1).coerceIn(1, safeTotalPages)
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                val centerItem = visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2
                    abs(itemCenter - viewportCenter)
                } ?: visibleItems.first()
                (centerItem.index + 1).coerceIn(1, safeTotalPages)
            }
        }
    }

    val scrollChromeConnection = rememberLazyListScrollChromeConnection(listState) { visible ->
        showOverlayControls = visible
    }

    LaunchedEffect(showOverlayControls) {
        onReadingChromeVisibleChange(showOverlayControls)
    }

    LaunchedEffect(currentPage) {
        val clamped = currentPage.coerceIn(1, safeTotalPages)
        if (clamped != lastReportedPage) {
            lastReportedPage = clamped
            listState.scrollToItem(clamped - 1)
        }
    }

    LaunchedEffect(scrollToPageRequest?.seq) {
        val req = scrollToPageRequest ?: return@LaunchedEffect
        val clamped = req.pageNumber.coerceIn(1, safeTotalPages)
        val targetIndex = clamped - 1
        lastReportedPage = clamped
        zoomResetSignal += 1
        currentPageZoom = 1f
        val distance = abs(listState.firstVisibleItemIndex - targetIndex)
        if (distance in 1..6) {
            listState.animateScrollToItem(targetIndex)
        } else {
            listState.scrollToItem(targetIndex)
        }
        onConsumeScrollToPageRequest()
    }

    LaunchedEffect(listState) {
        snapshotFlow { activePage }
            .distinctUntilChanged()
            .collect { page ->
                currentPageZoom = 1f
                lastReportedPage = page
                onPageChanged(page)
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBackground),
    ) {
        LazyColumn(
            state = listState,
            userScrollEnabled = currentPageZoom <= 1.03f,
            contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollChromeConnection)
                .testTag("mushaf_pager"),
        ) {
            items(
                count = safeTotalPages,
                key = { pageIndex -> pageIndex + 1 },
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                ZoomableMushafPage(
                    pageNumber = pageNumber,
                    isCurrentPage = pageNumber == activePage,
                    isNightMode = isNightMode,
                    zoomResetSignal = zoomResetSignal,
                    recitationBookmark = recitationBookmark,
                    bookmarkPulseSignal = bookmarkPulseSignal,
                    loadBitmap = loadBitmap,
                    onZoomChanged = { scale ->
                        if (pageNumber == activePage) {
                            currentPageZoom = scale
                        }
                    },
                    onPlaceBookmark = { xPercent, yPercent ->
                        onSetImageRecitationBookmark(pageNumber, xPercent, yPercent)
                    },
                    onSingleTap = { showOverlayControls = !showOverlayControls },
                )
            }
        }

        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = barSurfaceColor,
                    border = BorderStroke(1.dp, barBorderColor),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mushaf_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = colors.text,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenSurahIndex)
                                .padding(horizontal = 4.dp),
                        ) {
                            Text(
                                text = currentSurah?.let { "سورة ${it.nameArabic}" } ?: "المصحف الشريف",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "صفحة ${toArabicIndic(activePage)} من ${toArabicIndic(safeTotalPages)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.gold,
                            )
                        }

                        if (onToggleTheme != null) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mushaf_theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (isNightMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (isNightMode) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                    tint = colors.gold,
                                )
                            }
                        }

                        TextButton(
                            onClick = onSwitchToText,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mushaf_switch_to_text"),
                        ) {
                            Text("نص", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                        }

                        IconButton(
                            onClick = onOpenAttribution,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mushaf_info_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "بيانات المصحف",
                                tint = colors.muted,
                            )
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mushaf_toggle_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "إزالة العلامة" else "حفظ علامة للصفحة",
                                tint = colors.gold,
                            )
                        }
                    }
                }
            }
        }

        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val effectiveBottomPadding = if (bottomBarPadding > navBarBottom) bottomBarPadding else navBarBottom
        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = effectiveBottomPadding),
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = barSurfaceColor,
                border = BorderStroke(1.dp, barBorderColor),
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        onClick = {
                            val prevIndex = (activePage - 2).coerceAtLeast(0)
                            scope.launch { listState.animateScrollToItem(prevIndex) }
                        },
                        enabled = activePage > 1,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mushaf_prev_page_button"),
                    ) {
                        Text(
                            text = "السابقة",
                            color = if (activePage > 1) colors.text else colors.muted.copy(alpha = 0.4f),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenSurahIndex,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mushaf_index_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                contentDescription = "فهرس السور",
                                tint = colors.gold,
                            )
                        }

                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mushaf_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "بحث في القرآن",
                                tint = colors.gold,
                            )
                        }

                        IconButton(
                            onClick = onOpenBookmarks,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mushaf_bookmarks_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bookmarks,
                                contentDescription = "العلامات وموضع التلاوة",
                                tint = colors.gold,
                            )
                        }

                        if (currentPageZoom > 1.03f) {
                            IconButton(
                                onClick = {
                                    zoomResetSignal += 1
                                    currentPageZoom = 1f
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ZoomOutMap,
                                    contentDescription = "إعادة ضبط التكبير",
                                    tint = colors.muted,
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            val nextIndex = activePage.coerceAtMost(safeTotalPages - 1)
                            scope.launch { listState.animateScrollToItem(nextIndex) }
                        },
                        enabled = activePage < safeTotalPages,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mushaf_next_page_button"),
                    ) {
                        Text(
                            text = "التالية",
                            color = if (activePage < safeTotalPages) colors.text else colors.muted.copy(alpha = 0.4f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableMushafPage(
    pageNumber: Int,
    isCurrentPage: Boolean,
    isNightMode: Boolean,
    zoomResetSignal: Int,
    recitationBookmark: RecitationBookmark,
    bookmarkPulseSignal: Int,
    loadBitmap: suspend (Int) -> Result<Bitmap>,
    onZoomChanged: (Float) -> Unit,
    onPlaceBookmark: (xPercent: Float, yPercent: Float) -> Unit,
    onSingleTap: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val density = LocalDensity.current
    val pageStageBg = if (isNightMode) Color.Black else MushafLightPaperColor
    val pageColorFilter = if (isNightMode) MushafNightColorFilter else null

    var bitmap by remember(pageNumber) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(pageNumber) { mutableStateOf<String?>(null) }
    var reloadKey by remember(pageNumber) { mutableIntStateOf(0) }

    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offset by remember(pageNumber) { mutableStateOf(Offset.Zero) }

    val pageBookmarkX = if (recitationBookmark.hasImageCoordinates && recitationBookmark.pageNumber == pageNumber) {
        recitationBookmark.xPercent
    } else {
        null
    }
    val pageBookmarkY = if (recitationBookmark.hasImageCoordinates && recitationBookmark.pageNumber == pageNumber) {
        recitationBookmark.yPercent
    } else {
        null
    }

    LaunchedEffect(zoomResetSignal) {
        if (zoomResetSignal > 0 && (scale != 1f || offset != Offset.Zero)) {
            scale = 1f
            offset = Offset.Zero
            onZoomChanged(1f)
        }
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage && (scale != 1f || offset != Offset.Zero)) {
            scale = 1f
            offset = Offset.Zero
            onZoomChanged(1f)
        }
    }

    LaunchedEffect(pageNumber, reloadKey) {
        loadError = null
        loadBitmap(pageNumber)
            .onSuccess { bmp -> bitmap = bmp }
            .onFailure { err -> loadError = err.message ?: "تعذّر تحميل صفحة $pageNumber" }
    }

    val toggleDoubleTapZoom = {
        if (scale > 1.05f) {
            scale = 1f
            offset = Offset.Zero
        } else {
            scale = 2.2f
        }
        onZoomChanged(scale)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(pageStageBg),
        contentAlignment = Alignment.Center,
    ) {
        val currentBitmap = bitmap
        val currentError = loadError

        when {
            currentBitmap != null -> {
                val bmpRatio = (currentBitmap.width.toFloat() / currentBitmap.height.toFloat().coerceAtLeast(1f))
                    .coerceIn(0.45f, 1.2f)
                val targetRatio = if (pageNumber >= 3) bmpRatio * 1.13f else bmpRatio
                val maxWidthPx = with(density) { maxWidth.toPx() }
                val maxHeightPx = maxWidthPx / targetRatio
                val borderWidth = (maxWidth * 0.048f).coerceIn(10.dp, 24.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(targetRatio)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                        .pointerInput(pageNumber, maxWidthPx, maxHeightPx) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                do {
                                    val event = awaitPointerEvent()
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                    val pointerCount = event.changes.count { it.pressed }

                                    if (pointerCount >= 2 || (scale > 1.03f && (zoomChange != 1f || panChange != Offset.Zero))) {
                                        if (zoomChange != 1f || centroidSize > 0f || scale > 1.03f) {
                                            val nextScale = (scale * zoomChange).coerceIn(1f, 3.8f)
                                            val maxOffsetX = (maxWidthPx * (nextScale - 1f)) / 2f
                                            val maxOffsetY = (maxHeightPx * (nextScale - 1f)) / 2f
                                            val nextOffset = if (nextScale <= 1.02f) {
                                                Offset.Zero
                                            } else {
                                                Offset(
                                                    x = (offset.x + panChange.x).coerceIn(-maxOffsetX, maxOffsetX),
                                                    y = (offset.y + panChange.y).coerceIn(-maxOffsetY, maxOffsetY),
                                                )
                                            }
                                            scale = nextScale
                                            offset = nextOffset
                                            onZoomChanged(nextScale)
                                            if (pointerCount >= 2 || nextScale > 1.03f) {
                                                event.changes.forEach { it.consume() }
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (pageNumber >= 3) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(pageStageBg),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MushafOrnateSideBorder(
                                    isNightMode = isNightMode,
                                    isLeftSide = true,
                                    modifier = Modifier
                                        .width(borderWidth)
                                        .fillMaxHeight(),
                                )
                                MushafPageImageStage(
                                    pageNumber = pageNumber,
                                    bitmap = currentBitmap,
                                    pageColorFilter = pageColorFilter,
                                    isNightMode = isNightMode,
                                    bookmarkXPercent = pageBookmarkX,
                                    bookmarkYPercent = pageBookmarkY,
                                    bookmarkUpdatedAt = recitationBookmark.updatedAt,
                                    bookmarkPulseSignal = bookmarkPulseSignal,
                                    onPlaceBookmark = onPlaceBookmark,
                                    onSingleTap = onSingleTap,
                                    onDoubleTap = toggleDoubleTapZoom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(horizontal = 2.dp, vertical = 2.dp),
                                )
                                MushafOrnateSideBorder(
                                    isNightMode = isNightMode,
                                    isLeftSide = false,
                                    modifier = Modifier
                                        .width(borderWidth)
                                        .fillMaxHeight(),
                                )
                            }
                        }
                    } else {
                        MushafPageImageStage(
                            pageNumber = pageNumber,
                            bitmap = currentBitmap,
                            pageColorFilter = pageColorFilter,
                            isNightMode = isNightMode,
                            bookmarkXPercent = pageBookmarkX,
                            bookmarkYPercent = pageBookmarkY,
                            bookmarkUpdatedAt = recitationBookmark.updatedAt,
                            bookmarkPulseSignal = bookmarkPulseSignal,
                            onPlaceBookmark = onPlaceBookmark,
                            onSingleTap = onSingleTap,
                            onDoubleTap = toggleDoubleTapZoom,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 2.dp),
                        )
                    }
                }
            }

            currentError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.70f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = currentError,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = { reloadKey += 1 }) {
                            Text("إعادة المحاولة", color = colors.gold)
                        }
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.70f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.gold)
                }
            }
        }
    }
}

@Composable
private fun MushafPageImageStage(
    pageNumber: Int,
    bitmap: Bitmap,
    pageColorFilter: androidx.compose.ui.graphics.ColorFilter?,
    isNightMode: Boolean,
    bookmarkXPercent: Float?,
    bookmarkYPercent: Float?,
    bookmarkUpdatedAt: Long,
    bookmarkPulseSignal: Int,
    onPlaceBookmark: (xPercent: Float, yPercent: Float) -> Unit,
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestPlaceBookmark by rememberUpdatedState(onPlaceBookmark)
    val latestSingleTap by rememberUpdatedState(onSingleTap)
    val latestDoubleTap by rememberUpdatedState(onDoubleTap)

    BoxWithConstraints(
        modifier = modifier
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { latestSingleTap() },
                    onLongPress = { pressOffset ->
                        if (size.width > 0 && size.height > 0) {
                            val xPct = (pressOffset.x / size.width.toFloat()).coerceIn(0.02f, 0.98f)
                            val yPct = (pressOffset.y / size.height.toFloat()).coerceIn(0.02f, 0.98f)
                            latestPlaceBookmark(xPct, yPct)
                        }
                    },
                    onDoubleTap = { latestDoubleTap() },
                )
            }
            .testTag("mushaf_page_image_stage_$pageNumber"),
    ) {
        val stageWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "صفحة $pageNumber من المصحف الشريف",
            contentScale = ContentScale.FillBounds,
            colorFilter = pageColorFilter,
            modifier = Modifier.fillMaxSize(),
        )

        if (bookmarkXPercent != null && bookmarkYPercent != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MushafImageBookmarkMarker(
                        xPercent = bookmarkXPercent,
                        yPercent = bookmarkYPercent,
                        stageWidthPx = stageWidthPx,
                        stageHeightPx = stageHeightPx,
                        isNightMode = isNightMode,
                        bookmarkUpdatedAt = bookmarkUpdatedAt,
                        bookmarkPulseSignal = bookmarkPulseSignal,
                        modifier = Modifier.align(Alignment.TopStart),
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafImageBookmarkMarker(
    xPercent: Float,
    yPercent: Float,
    stageWidthPx: Float,
    stageHeightPx: Float,
    isNightMode: Boolean,
    bookmarkUpdatedAt: Long,
    bookmarkPulseSignal: Int,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val density = LocalDensity.current
    val targetXPx = (stageWidthPx * xPercent).coerceIn(0f, stageWidthPx)
    val targetYPx = (stageHeightPx * yPercent).coerceIn(0f, stageHeightPx)

    val ribbonWidthPx = with(density) {
        (stageWidthPx * 0.036f).coerceIn(11.dp.toPx(), 19.dp.toPx())
    }
    val ribbonHeightPx = ribbonWidthPx * 1.56f
    val ribbonWidthDp = with(density) { ribbonWidthPx.toDp() }
    val ribbonHeightDp = with(density) { ribbonHeightPx.toDp() }

    // Anchor the ribbon bottom notch onto the top head/crown of the tapped Ayah rosette
    // while keeping the Ayah numeral unobstructed beneath.
    val headAnchorOffsetPx = stageWidthPx * 0.021f
    val ribbonLeftPx = (targetXPx - ribbonWidthPx / 2f)
        .coerceIn(0f, (stageWidthPx - ribbonWidthPx).coerceAtLeast(0f))
    val ribbonTopPx = (targetYPx - headAnchorOffsetPx - ribbonHeightPx)
        .coerceIn(0f, (stageHeightPx - ribbonHeightPx).coerceAtLeast(0f))

    val pulseBoxSize = 52.dp
    val pulseHalfPx = with(density) { (pulseBoxSize / 2).toPx() }
    val pulseProgress = remember { Animatable(0f) }

    LaunchedEffect(bookmarkPulseSignal, bookmarkUpdatedAt) {
        val repeatCount = if (bookmarkPulseSignal > 0) 3 else 1
        repeat(repeatCount) {
            pulseProgress.snapTo(0f)
            pulseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            )
        }
        pulseProgress.snapTo(0f)
    }

    val p = pulseProgress.value
    if (p > 0f && p < 1f) {
        Canvas(
            modifier = modifier
                .offset {
                    IntOffset(
                        x = (targetXPx - pulseHalfPx).roundToInt(),
                        y = (targetYPx - pulseHalfPx).roundToInt(),
                    )
                }
                .size(pulseBoxSize),
        ) {
            val baseRadius = size.minDimension * 0.24f
            val maxRadius = size.minDimension * 0.49f
            val radius = baseRadius + (maxRadius - baseRadius) * p
            drawCircle(
                color = colors.gold.copy(alpha = (1f - p) * 0.55f),
                radius = radius,
                style = Stroke(width = 2.4.dp.toPx()),
            )
            drawCircle(
                color = colors.gold.copy(alpha = (1f - p) * 0.16f),
                radius = radius,
            )
        }
    }

    MushafAyahHeadRibbon(
        fillTopColor = if (isNightMode) colors.goldLight else colors.goldDeep,
        fillBottomColor = if (isNightMode) colors.gold else colors.goldDeep,
        borderColor = if (isNightMode) colors.goldDeep else colors.gold,
        modifier = modifier
            .offset {
                IntOffset(
                    x = ribbonLeftPx.roundToInt(),
                    y = ribbonTopPx.roundToInt(),
                )
            }
            .size(width = ribbonWidthDp, height = ribbonHeightDp)
            .testTag("mushaf_image_bookmark_marker"),
    )
}

@Composable
private fun MushafUthmaniTextReader(
    currentSurah: SurahIndexEntry?,
    currentPage: Int,
    verses: List<QuranVerse>,
    isLoading: Boolean,
    highlightedAyah: Int?,
    scrollToAyahRequest: ScrollToAyahRequest?,
    bookmarks: List<MushafBookmark>,
    recitationBookmark: RecitationBookmark,
    recitationBookmarkSurahName: String?,
    fontScale: Float,
    hasPageImages: Boolean,
    onConsumeScrollRequest: () -> Unit,
    onVisibleAyahChanged: (Int) -> Unit,
    onToggleAyahBookmark: (Int) -> Unit,
    onSetRecitationBookmark: (surahNumber: Int, ayahNumber: Int, pageNumber: Int?) -> Unit,
    onClearRecitationBookmark: () -> Unit,
    onBack: (() -> Unit)?,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onSwitchToImage: () -> Unit,
    onToggleTheme: (() -> Unit)?,
    onOpenSurahIndex: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenAttribution: () -> Unit,
    onReadingChromeVisibleChange: (Boolean) -> Unit,
    bottomBarPadding: Dp,
) {
    val colors = DuljahThemeTokens.colors
    val isNightMode = colors.isDark
    val stageBackground = if (isNightMode) Color.Black else MushafLightPaperColor
    val cardSurface = if (isNightMode) Color(0xFF0C1118) else colors.surface
    val ayahTextColor = if (isNightMode) Color.White else colors.text
    val listState = rememberLazyListState()
    var showOverlayControls by rememberSaveable { mutableStateOf(true) }
    var selectedVerseForMenu by remember { mutableStateOf<QuranVerse?>(null) }

    LaunchedEffect(showOverlayControls) {
        onReadingChromeVisibleChange(showOverlayControls)
    }

    LaunchedEffect(currentSurah?.number) {
        selectedVerseForMenu = null
    }

    val scrollChromeConnection = rememberLazyListScrollChromeConnection(
        listState = listState,
        onChromeVisibleChange = { showOverlayControls = it },
    )

    LaunchedEffect(scrollToAyahRequest, verses, isLoading) {
        val req = scrollToAyahRequest ?: return@LaunchedEffect
        if (!isLoading && verses.isNotEmpty() && verses.first().surahNumber == req.surahNumber) {
            val idx = verses.indexOfFirst { it.ayahNumber == req.ayahNumber }.coerceAtLeast(0)
            if (req.smooth) {
                listState.animateScrollToItem(idx)
            } else {
                listState.scrollToItem(idx)
            }
            onConsumeScrollRequest()
        }
    }

    LaunchedEffect(listState, verses) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
                verses.getOrNull(idx)?.let { onVisibleAyahChanged(it.ayahNumber) }
            }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val effectiveBottomPadding = if (bottomBarPadding > navBarBottom) bottomBarPadding else navBarBottom

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(stageBackground),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = showOverlayControls,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                    modifier = Modifier.statusBarsPadding(),
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (onBack != null) {
                                    IconButton(
                                        onClick = onBack,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("mushaf_text_back_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "رجوع",
                                            tint = colors.text,
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = onOpenSurahIndex),
                                ) {
                                    Text(
                                        text = currentSurah?.let { "سورة ${it.nameArabic}" } ?: "المصحف الشريف",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        color = colors.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "نص المصحف · صفحة ${toArabicIndic(currentPage)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.gold,
                                    )
                                }

                                if (onToggleTheme != null) {
                                    IconButton(
                                        onClick = onToggleTheme,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("mushaf_text_theme_toggle_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (isNightMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                            contentDescription = if (isNightMode) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                            tint = colors.gold,
                                        )
                                    }
                                }

                                IconButton(onClick = onDecreaseFont, modifier = Modifier.size(48.dp)) {
                                    Text("أ-", style = MaterialTheme.typography.labelLarge, color = colors.text)
                                }
                                IconButton(onClick = onIncreaseFont, modifier = Modifier.size(48.dp)) {
                                    Text("أ+", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                                }
                                if (hasPageImages) {
                                    TextButton(
                                        onClick = onSwitchToImage,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("mushaf_switch_to_image"),
                                    ) {
                                        Text("مصوّر", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                                    }
                                }
                                IconButton(onClick = onOpenAttribution, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Outlined.Info, contentDescription = "بيانات المصحف", tint = colors.muted)
                                }
                            }
                        }
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .nestedScroll(scrollChromeConnection),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(verses, key = { "${it.surahNumber}:${it.ayahNumber}" }) { verse ->
                            val isHighlighted = highlightedAyah == verse.ayahNumber
                            val isRecitationBookmarked = recitationBookmark.isSet &&
                                verse.surahNumber == recitationBookmark.surahNumber &&
                                verse.ayahNumber == recitationBookmark.ayahNumber
                            val isMenuSelected = selectedVerseForMenu?.surahNumber == verse.surahNumber &&
                                selectedVerseForMenu?.ayahNumber == verse.ayahNumber
                            val isBookmarked = bookmarks.any {
                                it.surahNumber == verse.surahNumber && it.ayahNumber == verse.ayahNumber
                            }

                            val cardBgColor = when {
                                isRecitationBookmarked -> colors.gold.copy(alpha = if (isNightMode) 0.20f else 0.14f)
                                isMenuSelected || isHighlighted -> colors.gold.copy(alpha = if (isNightMode) 0.14f else 0.10f)
                                else -> cardSurface
                            }
                            val cardBorderStroke = when {
                                isRecitationBookmarked -> BorderStroke(1.6.dp, colors.gold)
                                isMenuSelected || isHighlighted -> BorderStroke(1.3.dp, colors.gold.copy(alpha = 0.75f))
                                else -> BorderStroke(1.dp, colors.border)
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cardBgColor,
                                border = cardBorderStroke,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedVerseForMenu = if (isMenuSelected) null else verse
                                    }
                                    .testTag("mushaf_verse_${verse.surahNumber}_${verse.ayahNumber}"),
                            ) {
                                val onToggleRecitationBookmarkOnAyahNumber = {
                                    if (isRecitationBookmarked) {
                                        onClearRecitationBookmark()
                                    } else {
                                        onSetRecitationBookmark(
                                            verse.surahNumber,
                                            verse.ayahNumber,
                                            verse.pageNumber,
                                        )
                                    }
                                    selectedVerseForMenu = null
                                }

                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isRecitationBookmarked) {
                                                colors.emerald.copy(alpha = if (isNightMode) 0.34f else 0.14f)
                                            } else {
                                                colors.gold.copy(alpha = if (isNightMode) 0.14f else 0.09f)
                                            },
                                            border = BorderStroke(
                                                width = if (isRecitationBookmarked) 1.3.dp else 0.9.dp,
                                                color = if (isRecitationBookmarked) colors.gold else colors.gold.copy(alpha = 0.45f),
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(onClick = onToggleRecitationBookmarkOnAyahNumber)
                                                .testTag("ayah_number_bookmark_${verse.surahNumber}_${verse.ayahNumber}"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                            ) {
                                                IslamicBookmarkRibbonIcon(
                                                    tint = colors.gold,
                                                    accentTint = if (isRecitationBookmarked) colors.emerald else colors.gold,
                                                    filled = isRecitationBookmarked,
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .let { m ->
                                                            if (isRecitationBookmarked) {
                                                                m.testTag("mushaf_recitation_bookmark_ribbon")
                                                            } else {
                                                                m
                                                            }
                                                        },
                                                )
                                                Text(
                                                    text = "آية ${toArabicIndic(verse.ayahNumber)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.gold,
                                                    fontWeight = if (isRecitationBookmarked) FontWeight.Bold else FontWeight.SemiBold,
                                                )
                                                if (isRecitationBookmarked) {
                                                    Text(
                                                        text = "· علامة التلاوة",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isNightMode) colors.gold else colors.emerald,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                        IconButton(
                                            onClick = { onToggleAyahBookmark(verse.ayahNumber) },
                                            modifier = Modifier.size(48.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = "علامة مرجعية للآية",
                                                tint = colors.gold,
                                            )
                                        }
                                    }

                                    val ayahArabic = toArabicIndic(verse.ayahNumber)
                                    val ayahMarkerText = "﴿$ayahArabic﴾"
                                    val annotatedVerse = buildAnnotatedString {
                                        append(verse.textUthmani)
                                        append(" ")
                                        withLink(
                                            LinkAnnotation.Clickable(
                                                tag = "ayah_number",
                                                styles = TextLinkStyles(
                                                    style = SpanStyle(
                                                        color = colors.gold,
                                                        fontWeight = if (isRecitationBookmarked) FontWeight.Bold else FontWeight.Normal,
                                                    ),
                                                ),
                                                linkInteractionListener = {
                                                    onToggleRecitationBookmarkOnAyahNumber()
                                                },
                                            ),
                                        ) {
                                            if (isRecitationBookmarked) {
                                                appendInlineContent("recitation_ayah_head_bookmark", ayahMarkerText)
                                            } else {
                                                withStyle(
                                                    SpanStyle(
                                                        color = colors.gold,
                                                        fontWeight = FontWeight.Medium,
                                                    ),
                                                ) {
                                                    append(ayahMarkerText)
                                                }
                                            }
                                        }
                                    }
                                    val inlineContentMap = remember(
                                        verse.ayahNumber,
                                        isNightMode,
                                        colors.gold,
                                        colors.goldLight,
                                        colors.goldDeep,
                                        fontScale,
                                    ) {
                                        val digitsCount = ayahArabic.length.coerceAtLeast(1)
                                        mapOf(
                                            "recitation_ayah_head_bookmark" to InlineTextContent(
                                                placeholder = Placeholder(
                                                    width = ((24f + digitsCount * 9.5f) * fontScale).sp,
                                                    height = (40f * fontScale).sp,
                                                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                                                ),
                                            ) {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.BottomCenter,
                                                ) {
                                                    Text(
                                                        text = ayahMarkerText,
                                                        fontFamily = AmiriFontFamily,
                                                        fontSize = (23f * fontScale).sp,
                                                        lineHeight = (25f * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.gold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.align(Alignment.BottomCenter),
                                                    )
                                                    MushafAyahHeadRibbon(
                                                        fillTopColor = if (isNightMode) colors.goldLight else colors.goldDeep,
                                                        fillBottomColor = if (isNightMode) colors.gold else colors.goldDeep,
                                                        borderColor = if (isNightMode) colors.goldDeep else colors.gold,
                                                        modifier = Modifier
                                                            .align(Alignment.TopCenter)
                                                            .padding(top = 1.dp)
                                                            .size(
                                                                width = (11.5f * fontScale).dp,
                                                                height = (17f * fontScale).dp,
                                                            ),
                                                    )
                                                }
                                            },
                                        )
                                    }

                                    Text(
                                        text = annotatedVerse,
                                        inlineContent = inlineContentMap,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (24f * fontScale).sp,
                                        lineHeight = if (isRecitationBookmarked) (44f * fontScale).sp else (40f * fontScale).sp,
                                        color = ayahTextColor,
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showOverlayControls,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                    modifier = Modifier.padding(bottom = effectiveBottomPadding),
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = cardSurface,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(
                                onClick = onPrevSurah,
                                enabled = (currentSurah?.number ?: 1) > 1,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("السابقة", color = colors.text)
                            }

                            Row {
                                IconButton(onClick = onOpenSurahIndex, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                        contentDescription = "فهرس السور",
                                        tint = colors.gold,
                                    )
                                }
                                IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = "بحث",
                                        tint = colors.gold,
                                    )
                                }
                                IconButton(onClick = onOpenBookmarks, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bookmarks,
                                        contentDescription = "العلامات وموضع التلاوة",
                                        tint = colors.gold,
                                    )
                                }
                            }

                            TextButton(
                                onClick = onNextSurah,
                                enabled = (currentSurah?.number ?: 1) < 114,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("التالية", color = colors.text)
                            }
                        }
                    }
                }
            }

            if (selectedVerseForMenu != null) {
                val scrimInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.24f))
                        .clickable(
                            interactionSource = scrimInteraction,
                            indication = null,
                        ) {
                            selectedVerseForMenu = null
                        },
                )
            }

            AnimatedVisibility(
                visible = selectedVerseForMenu != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = effectiveBottomPadding + if (showOverlayControls) 78.dp else 16.dp),
            ) {
                selectedVerseForMenu?.let { verse ->
                    val isSelectedRecitationBookmarked = recitationBookmark.isSet &&
                        verse.surahNumber == recitationBookmark.surahNumber &&
                        verse.ayahNumber == recitationBookmark.ayahNumber
                    val isSelectedGeneralBookmarked = bookmarks.any {
                        it.surahNumber == verse.surahNumber && it.ayahNumber == verse.ayahNumber
                    }
                    val movingFromAnotherVerse = recitationBookmark.isSet && !isSelectedRecitationBookmarked
                    val previousSurahLabel = (recitationBookmarkSurahName ?: recitationBookmark.surahName)
                        ?.let { "سورة $it" }
                        ?: "سورة ${toArabicIndic(recitationBookmark.surahNumber)}"

                    Surface(
                        modifier = Modifier
                            .widthIn(max = 580.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("verse_floating_action_menu"),
                        shape = RoundedCornerShape(22.dp),
                        color = cardSurface,
                        border = BorderStroke(1.4.dp, colors.gold),
                        shadowElevation = 10.dp,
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentSurah?.let {
                                            "سورة ${it.nameArabic} · آية ${toArabicIndic(verse.ayahNumber)}"
                                        } ?: "آية ${toArabicIndic(verse.ayahNumber)}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.gold,
                                    )
                                    Text(
                                        text = verse.textUthmani,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 15.sp,
                                        color = colors.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = { selectedVerseForMenu = null },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "إغلاق قائمة الآية",
                                        tint = colors.muted,
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onSetRecitationBookmark(verse.surahNumber, verse.ayahNumber, verse.pageNumber)
                                    selectedVerseForMenu = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.gold,
                                    contentColor = colors.onGold,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("verse_set_recitation_bookmark_button"),
                            ) {
                                IslamicBookmarkRibbonIcon(
                                    tint = colors.onGold,
                                    accentTint = colors.emerald,
                                    filled = true,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "وضع علامة التلاوة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            if (movingFromAnotherVerse) {
                                Text(
                                    text = "سيتم نقل العلامة تلقائيًا من $previousSurahLabel · آية ${toArabicIndic(recitationBookmark.ayahNumber)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.muted,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (isSelectedRecitationBookmarked) {
                                    OutlinedButton(
                                        onClick = {
                                            onClearRecitationBookmark()
                                            selectedVerseForMenu = null
                                        },
                                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("verse_clear_recitation_bookmark_button"),
                                    ) {
                                        Text(
                                            text = "إزالة علامة التلاوة",
                                            color = colors.danger,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        onToggleAyahBookmark(verse.ayahNumber)
                                        selectedVerseForMenu = null
                                    },
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isSelectedGeneralBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = colors.gold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isSelectedGeneralBookmarked) "إزالة المرجعية" else "علامة مرجعية",
                                        color = colors.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        showOverlayControls = !showOverlayControls
                                        selectedVerseForMenu = null
                                    },
                                    border = BorderStroke(1.dp, colors.border),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (showOverlayControls) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (showOverlayControls) "إخفاء الأشرطة" else "إظهار الأشرطة",
                                        tint = colors.muted,
                                        modifier = Modifier.size(18.dp),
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

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
