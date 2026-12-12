package com.example.sir.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DuljahSettings
import com.example.model.ReadingBookmark
import com.example.mushaf.ui.MushafNightColorFilter
import com.example.sir.model.SirBookStatus
import com.example.sir.model.SirChapterEntry
import com.example.sir.model.SirReadingMode
import com.example.ui.components.DuljahCard
import com.example.ui.components.rememberLazyListScrollChromeConnection
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.theme.ReadingPaperBorderColor
import com.example.ui.theme.ReadingPaperColor
import com.example.ui.theme.ReadingPaperSoftColor
import com.example.ui.viewmodel.ReaderUiState
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun SirAlAsrarScreen(
    viewModel: SirAlAsrarViewModel,
    settings: DuljahSettings,
    readerUiState: ReaderUiState,
    sirTextBookmark: ReadingBookmark,
    onBack: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onCycleFontScale: () -> Unit,
    onSaveSirTextBookmark: (Int, Int, Float) -> Unit,
    onRetryText: () -> Unit,
    onToggleTheme: (() -> Unit)? = null,
    showBackButton: Boolean = true,
    onReadingChromeVisibleChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val bookStatus by viewModel.bookStatus.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val lastSavedPage by viewModel.lastSavedPage.collectAsStateWithLifecycle()
    val lastSavedChapterName by viewModel.lastSavedChapterName.collectAsStateWithLifecycle()
    val currentChapter by viewModel.currentChapter.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val readingMode by viewModel.readingMode.collectAsStateWithLifecycle()

    var showChapterIndex by rememberSaveable { mutableStateOf(false) }
    var showGoToPage by rememberSaveable { mutableStateOf(false) }
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var showInfoSheet by rememberSaveable { mutableStateOf(false) }

    when (readingMode) {
        SirReadingMode.TEXT -> {
            ReaderScreen(
                uiState = readerUiState,
                settings = settings,
                sirAlAsrarBookmark = sirTextBookmark,
                onBack = onBack,
                onToggleTashkeel = onToggleTashkeel,
                onCycleFontScale = onCycleFontScale,
                onIncrementDhikr = {},
                onSaveSirBookmark = onSaveSirTextBookmark,
                onRetry = onRetryText,
                showBackButton = showBackButton,
                onReadingChromeVisibleChange = onReadingChromeVisibleChange,
                topModeSlot = {
                    SirReadingModeBar(
                        currentMode = readingMode,
                        usePaperPalette = true,
                        onSelectMode = { mode ->
                            onReadingChromeVisibleChange(true)
                            viewModel.setReadingMode(mode)
                        },
                    )
                },
                modifier = modifier,
            )
            return
        }

        SirReadingMode.INTERACTIVE -> {
            SirInteractiveReader(
                readingMode = readingMode,
                settings = settings,
                showBackButton = showBackButton,
                onBack = onBack,
                onToggleTashkeel = onToggleTashkeel,
                onCycleFontScale = onCycleFontScale,
                onToggleTheme = onToggleTheme,
                onSelectMode = { mode ->
                    onReadingChromeVisibleChange(true)
                    viewModel.setReadingMode(mode)
                },
                onReadingChromeVisibleChange = onReadingChromeVisibleChange,
                modifier = modifier,
            )
            return
        }

        SirReadingMode.IMAGE -> Unit
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (val status = bookStatus) {
            is SirBookStatus.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = colors.gold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "جارٍ تجهيز ورد سر الأسرار…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                        )
                    }
                }
            }

            is SirBookStatus.Error -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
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
                                text = status.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.text,
                                textAlign = TextAlign.Center,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = viewModel::refreshBook,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.gold,
                                        contentColor = colors.onGold,
                                    ),
                                ) {
                                    Text("إعادة المحاولة")
                                }
                                TextButton(onClick = { viewModel.setReadingMode(SirReadingMode.INTERACTIVE) }) {
                                    Text("التفاعلي", color = colors.gold)
                                }
                                TextButton(onClick = { viewModel.setReadingMode(SirReadingMode.TEXT) }) {
                                    Text("النص", color = colors.gold)
                                }
                            }
                        }
                    }
                }
            }

            is SirBookStatus.Ready -> {
                val isBookmarked = remember(bookmarks, currentPage) {
                    bookmarks.any { it.pageNumber == currentPage }
                }

                SirReadyImageReader(
                    totalPages = status.totalPages,
                    currentPage = currentPage,
                    currentChapter = currentChapter,
                    isBookmarked = isBookmarked,
                    readingMode = readingMode,
                    loadBitmap = viewModel::loadPageBitmap,
                    onPageChanged = viewModel::onPageSelected,
                    showBackButton = showBackButton,
                    onBack = onBack,
                    onToggleTheme = onToggleTheme,
                    onToggleBookmark = { viewModel.toggleBookmark(currentPage) },
                    onSelectMode = { mode ->
                        onReadingChromeVisibleChange(true)
                        viewModel.setReadingMode(mode)
                    },
                    onOpenIndex = { showChapterIndex = true },
                    onOpenGoToPage = { showGoToPage = true },
                    onOpenBookmarks = { showBookmarks = true },
                    onOpenInfo = { showInfoSheet = true },
                    onReadingChromeVisibleChange = onReadingChromeVisibleChange,
                )

                if (showChapterIndex) {
                    SirChapterIndexSheet(
                        chapters = status.chapters,
                        currentChapterNumber = currentChapter.number,
                        onSelectChapter = viewModel::openChapter,
                        onDismiss = { showChapterIndex = false },
                    )
                }

                if (showGoToPage) {
                    SirGoToPageSheet(
                        currentPage = currentPage,
                        totalPages = status.totalPages,
                        chapterForPage = { p ->
                            status.chapters.lastOrNull { it.startPage <= p } ?: status.chapters.first()
                        },
                        onJumpToPage = viewModel::jumpToPage,
                        onDismiss = { showGoToPage = false },
                    )
                }

                if (showBookmarks) {
                    SirBookmarksSheet(
                        lastSavedPage = lastSavedPage,
                        lastChapterTitle = lastSavedChapterName,
                        bookmarks = bookmarks,
                        onRestoreLastPage = viewModel::restoreLastSavedPage,
                        onSelectBookmark = viewModel::openBookmark,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        onDismiss = { showBookmarks = false },
                    )
                }

                if (showInfoSheet) {
                    SirEditionInfoSheet(
                        totalPages = status.totalPages,
                        onDismiss = { showInfoSheet = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun SirReadingModeBar(
    currentMode: SirReadingMode,
    onSelectMode: (SirReadingMode) -> Unit,
    modifier: Modifier = Modifier,
    usePaperPalette: Boolean = false,
) {
    val colors = DuljahThemeTokens.colors
    val barBg = if (usePaperPalette && !colors.isDark) ReadingPaperColor else colors.surface
    val barBorder = if (usePaperPalette && !colors.isDark) ReadingPaperBorderColor else colors.border
    val unselectedBg = if (usePaperPalette && !colors.isDark) {
        ReadingPaperSoftColor
    } else {
        colors.surfaceAlt.copy(alpha = 0.55f)
    }

    Surface(
        modifier = modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = barBg,
        border = BorderStroke(1.dp, barBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SirReadingMode.entries.forEach { mode ->
                val selected = mode == currentMode
                val icon = when (mode) {
                    SirReadingMode.IMAGE -> Icons.Outlined.PhotoLibrary
                    SirReadingMode.INTERACTIVE -> Icons.Outlined.TouchApp
                    SirReadingMode.TEXT -> Icons.AutoMirrored.Outlined.Article
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.gold else unselectedBg,
                    border = if (selected) null else BorderStroke(1.dp, barBorder.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { onSelectMode(mode) }
                        .testTag("sir_mode_${mode.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) colors.onGold else colors.muted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.onGold else colors.text,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SirInteractiveReader(
    readingMode: SirReadingMode,
    settings: DuljahSettings,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleTashkeel: () -> Unit,
    onCycleFontScale: () -> Unit,
    onToggleTheme: (() -> Unit)?,
    onSelectMode: (SirReadingMode) -> Unit,
    onReadingChromeVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    val paperBackground = if (colors.isDark) colors.background else ReadingPaperColor
    val paperSurface = if (colors.isDark) colors.surface else ReadingPaperColor
    val paperBorder = if (colors.isDark) colors.border else ReadingPaperBorderColor
    val listState = rememberLazyListState()
    var showOverlayControls by rememberSaveable { mutableStateOf(true) }
    val scrollChromeConnection = rememberLazyListScrollChromeConnection(listState) { visible ->
        showOverlayControls = visible
    }

    LaunchedEffect(showOverlayControls) {
        onReadingChromeVisibleChange(showOverlayControls)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paperBackground),
    ) {
        SirInteractiveBookView(
            isDark = colors.isDark,
            fontScale = settings.fontScale,
            showTashkeel = settings.showTashkeel,
            hapticsEnabled = settings.haptics,
            listState = listState,
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 140.dp, bottom = 18.dp),
            nestedScrollConnection = scrollChromeConnection,
            onToggleChrome = { showOverlayControls = !showOverlayControls },
            modifier = Modifier
                .fillMaxSize()
                .testTag("sir_interactive_book"),
        )

        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.displayCutout),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SirReadingModeBar(
                    currentMode = readingMode,
                    usePaperPalette = true,
                    onSelectMode = onSelectMode,
                )

                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = paperSurface,
                    border = BorderStroke(1.dp, paperBorder),
                    shadowElevation = 6.dp,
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
                                    .testTag("sir_interactive_back_button"),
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
                                text = "ورد سر الأسرار التفاعلي",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "النسخة التفاعلية · ٣٨ عدادًا للذكر",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        TextButton(
                            onClick = onToggleTashkeel,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sir_interactive_tashkeel_toggle"),
                        ) {
                            Text(
                                text = if (settings.showTashkeel) "تشكيل ✓" else "بلا تشكيل",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.gold,
                            )
                        }

                        if (onToggleTheme != null) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sir_interactive_theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (colors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (colors.isDark) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                    tint = colors.gold,
                                )
                            }
                        }

                        IconButton(
                            onClick = onCycleFontScale,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_interactive_font_scale_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FormatSize,
                                contentDescription = "تغيير حجم الخط",
                                tint = colors.gold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SirReadyImageReader(
    totalPages: Int,
    currentPage: Int,
    currentChapter: SirChapterEntry,
    isBookmarked: Boolean,
    readingMode: SirReadingMode,
    loadBitmap: suspend (Int, Int) -> Result<Bitmap>,
    onPageChanged: (Int) -> Unit,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleTheme: (() -> Unit)?,
    onToggleBookmark: () -> Unit,
    onSelectMode: (SirReadingMode) -> Unit,
    onOpenIndex: () -> Unit,
    onOpenGoToPage: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenInfo: () -> Unit,
    onReadingChromeVisibleChange: (Boolean) -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val isNightMode = colors.isDark
    val stageBackground = if (isNightMode) Color.Black else colors.background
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
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollChromeConnection)
                .testTag("sir_pager"),
        ) {
            items(
                count = safeTotalPages,
                key = { pageIndex -> pageIndex + 1 },
            ) { pageIndex ->
                val pageNumber = pageIndex + 1
                ZoomableSirPage(
                    pageNumber = pageNumber,
                    isCurrentPage = pageNumber == activePage,
                    isNightMode = isNightMode,
                    zoomResetSignal = zoomResetSignal,
                    loadBitmap = loadBitmap,
                    onZoomChanged = { scale ->
                        if (pageNumber == activePage) {
                            currentPageZoom = scale
                        }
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
                .windowInsetsPadding(WindowInsets.displayCutout),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SirReadingModeBar(
                    currentMode = readingMode,
                    onSelectMode = onSelectMode,
                )

                Surface(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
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
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sir_back_button"),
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

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenIndex)
                                .padding(horizontal = 4.dp),
                        ) {
                            Text(
                                text = currentChapter.title,
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 27.sp,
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
                                    .testTag("sir_theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (isNightMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (isNightMode) "التبديل إلى الوضع النهاري" else "التبديل إلى الوضع الليلي",
                                    tint = colors.gold,
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenInfo,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_info_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "بيانات النسخة المصوّرة",
                                tint = colors.muted,
                            )
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_toggle_bookmark_button"),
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

        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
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
                            .testTag("sir_prev_page_button"),
                    ) {
                        Text(
                            text = "السابقة",
                            color = if (activePage > 1) colors.text else colors.muted.copy(alpha = 0.4f),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenIndex,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_index_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                contentDescription = "فهرس الفصول",
                                tint = colors.gold,
                            )
                        }

                        IconButton(
                            onClick = onOpenGoToPage,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_goto_page_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FindInPage,
                                contentDescription = "الانتقال إلى صفحة",
                                tint = colors.gold,
                            )
                        }

                        IconButton(
                            onClick = onOpenBookmarks,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sir_bookmarks_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bookmarks,
                                contentDescription = "العلامات وموضع القراءة",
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
                            .testTag("sir_next_page_button"),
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
private fun ZoomableSirPage(
    pageNumber: Int,
    isCurrentPage: Boolean,
    isNightMode: Boolean,
    zoomResetSignal: Int,
    loadBitmap: suspend (Int, Int) -> Result<Bitmap>,
    onZoomChanged: (Float) -> Unit,
    onSingleTap: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val density = LocalDensity.current
    val pageStageBg = if (isNightMode) Color.Black else colors.background
    val pageColorFilter = if (isNightMode) MushafNightColorFilter else null

    var bitmap by remember(pageNumber) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(pageNumber) { mutableStateOf<String?>(null) }
    var reloadKey by remember(pageNumber) { mutableIntStateOf(0) }

    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offset by remember(pageNumber) { mutableStateOf(Offset.Zero) }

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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(pageStageBg),
        contentAlignment = Alignment.Center,
    ) {
        val targetWidthPx = with(density) { maxWidth.toPx().toInt() }.coerceIn(720, 1600)

        LaunchedEffect(pageNumber, targetWidthPx, reloadKey) {
            loadError = null
            val res = loadBitmap(pageNumber, targetWidthPx)
            res.onSuccess { bmp ->
                bitmap = bmp
            }.onFailure { err ->
                loadError = err.message ?: "تعذّر تحميل الصفحة $pageNumber"
            }
        }

        val currentBitmap = bitmap
        val currentError = loadError
        when {
            currentBitmap != null -> {
                val pageAspectRatio = (currentBitmap.width.toFloat() / currentBitmap.height.toFloat().coerceAtLeast(1f))
                    .coerceIn(0.45f, 1.5f)
                val maxWidthPx = with(density) { maxWidth.toPx() }
                val maxHeightPx = maxWidthPx / pageAspectRatio

                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "صفحة $pageNumber من ورد سر الأسرار",
                    contentScale = ContentScale.FillWidth,
                    colorFilter = pageColorFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(pageAspectRatio)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                        .pointerInput(pageNumber) {
                            detectTapGestures(
                                onTap = { onSingleTap() },
                                onDoubleTap = {
                                    if (scale > 1.05f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.2f
                                    }
                                    onZoomChanged(scale)
                                },
                            )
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

                                    if (pointerCount >= 2 || scale > 1.03f) {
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
                )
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

private fun toArabicIndic(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
