package com.example.sir.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.sir.model.SirBookStatus
import com.example.sir.model.SirChapterEntry
import com.example.sir.model.SirReadingMode
import com.example.ui.components.DuljahCard
import com.example.ui.screens.LocalAssetHtmlWebView
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.viewmodel.ReaderUiState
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
    showBackButton: Boolean = true,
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
                topModeSlot = {
                    SirReadingModeBar(
                        currentMode = readingMode,
                        onSelectMode = viewModel::setReadingMode,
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
                onSelectMode = viewModel::setReadingMode,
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
                    onToggleBookmark = { viewModel.toggleBookmark(currentPage) },
                    onSelectMode = viewModel::setReadingMode,
                    onOpenIndex = { showChapterIndex = true },
                    onOpenGoToPage = { showGoToPage = true },
                    onOpenBookmarks = { showBookmarks = true },
                    onOpenInfo = { showInfoSheet = true },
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
) {
    val colors = DuljahThemeTokens.colors
    Surface(
        modifier = modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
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
                    color = if (selected) colors.gold else colors.surfaceAlt.copy(alpha = 0.55f),
                    border = if (selected) null else BorderStroke(1.dp, colors.border.copy(alpha = 0.6f)),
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
    onSelectMode: (SirReadingMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = DuljahThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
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
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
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
                        text = "النسخة التفاعلية · ٢٨ عدادًا للذكر",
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

        LocalAssetHtmlWebView(
            assetName = "wird_sir_al_asrar.html",
            isDark = colors.isDark,
            fontScale = settings.fontScale,
            showTashkeel = settings.showTashkeel,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("sir_interactive_webview"),
        )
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
    onToggleBookmark: () -> Unit,
    onSelectMode: (SirReadingMode) -> Unit,
    onOpenIndex: () -> Unit,
    onOpenGoToPage: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenInfo: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val scope = rememberCoroutineScope()
    val safeTotalPages = totalPages.coerceAtLeast(1)

    val pagerState = rememberPagerState(
        initialPage = (currentPage - 1).coerceIn(0, safeTotalPages - 1),
        pageCount = { safeTotalPages },
    )
    var showOverlayControls by rememberSaveable { mutableStateOf(true) }
    var currentPageZoom by remember { mutableFloatStateOf(1f) }
    var zoomResetSignal by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentPage) {
        val targetIndex = (currentPage - 1).coerceIn(0, safeTotalPages - 1)
        if (pagerState.currentPage != targetIndex) {
            pagerState.scrollToPage(targetIndex)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settledIdx ->
                currentPageZoom = 1f
                onPageChanged(settledIdx + 1)
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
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
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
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
                                text = "صفحة ${toArabicIndic(pagerState.currentPage + 1)} من ${toArabicIndic(safeTotalPages)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.gold,
                            )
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

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = currentPageZoom <= 1.03f,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("sir_pager"),
        ) { pageIndex ->
            val pageNumber = pageIndex + 1
            ZoomableSirPage(
                pageNumber = pageNumber,
                isCurrentPage = pageIndex == pagerState.currentPage,
                zoomResetSignal = zoomResetSignal,
                loadBitmap = loadBitmap,
                onZoomChanged = { scale ->
                    if (pageIndex == pagerState.currentPage) {
                        currentPageZoom = scale
                    }
                },
                onSingleTap = { showOverlayControls = !showOverlayControls },
            )
        }

        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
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
                        onClick = {
                            val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                            scope.launch { pagerState.animateScrollToPage(prev) }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sir_prev_page_button"),
                    ) {
                        Text(
                            text = "السابقة",
                            color = if (pagerState.currentPage > 0) colors.text else colors.muted.copy(alpha = 0.4f),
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
                            val next = (pagerState.currentPage + 1).coerceAtMost(safeTotalPages - 1)
                            scope.launch { pagerState.animateScrollToPage(next) }
                        },
                        enabled = pagerState.currentPage < safeTotalPages - 1,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sir_next_page_button"),
                    ) {
                        Text(
                            text = "التالية",
                            color = if (pagerState.currentPage < safeTotalPages - 1) colors.text else colors.muted.copy(alpha = 0.4f),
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
    zoomResetSignal: Int,
    loadBitmap: suspend (Int, Int) -> Result<Bitmap>,
    onZoomChanged: (Float) -> Unit,
    onSingleTap: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val density = LocalDensity.current

    var bitmap by remember(pageNumber) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(pageNumber) { mutableStateOf<String?>(null) }
    var reloadKey by remember(pageNumber) { mutableIntStateOf(0) }

    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offset by remember(pageNumber) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(zoomResetSignal, isCurrentPage) {
        if (!isCurrentPage || zoomResetSignal > 0) {
            scale = 1f
            offset = Offset.Zero
            onZoomChanged(1f)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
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
                val maxWidthPx = with(density) { maxWidth.toPx() }
                val maxHeightPx = with(density) { maxHeight.toPx() }

                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = "صفحة $pageNumber من ورد سر الأسرار",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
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

            else -> {
                CircularProgressIndicator(color = colors.gold)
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
