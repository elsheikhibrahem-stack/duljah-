package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.midad.MidadScreen
import com.example.midad.MidadViewModel
import com.example.model.SectionId
import com.example.mushaf.ui.MushafScreen
import com.example.mushaf.ui.MushafViewModel
import com.example.sir.ui.SirAlAsrarScreen
import com.example.sir.ui.SirAlAsrarViewModel
import com.example.ui.components.IslamicLanternIcon
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.WirdAlSaharScreen
import com.example.ui.theme.DuljahTheme
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.viewmodel.DuljahViewModel

object DuljahRoutes {
    const val HOME = "home"
    const val MUSHAF = "mushaf"
    const val SIR_AL_ASRAR = "sir_al_asrar"
    const val NOTES = "notes"
    const val SETTINGS = "settings"
    const val TASBIH = "tasbih"
    const val READER = "reader/{sectionId}"

    fun reader(sectionId: SectionId): String = "reader/${sectionId.key}"
}

private fun navigateTopLevelRoute(
    navController: androidx.navigation.NavHostController,
    route: String,
) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private data class DuljahNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopLevelTabs = listOf(
    DuljahNavTab(
        route = DuljahRoutes.HOME,
        label = "الرئيسية",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    DuljahNavTab(
        route = DuljahRoutes.MUSHAF,
        label = "المصحف",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_mushaf",
    ),
    DuljahNavTab(
        route = DuljahRoutes.SIR_AL_ASRAR,
        label = "سر الأسرار",
        selectedIcon = Icons.Rounded.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_sir_al_asrar",
    ),
    DuljahNavTab(
        route = DuljahRoutes.NOTES,
        label = "مِداد",
        selectedIcon = Icons.Rounded.EditNote,
        unselectedIcon = Icons.Outlined.EditNote,
        testTag = "nav_notes",
    ),
    DuljahNavTab(
        route = DuljahRoutes.SETTINGS,
        label = "الإعدادات",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
    ),
)

@Composable
fun DuljahApp(
    initialSectionKey: String? = null,
    sectionNavigationSeq: Int = 0,
    initialOpenRoute: String? = null,
    routeNavigationSeq: Int = 0,
    onTasbihLockModeChanged: (Boolean, (() -> Unit)?) -> Unit = { _, _ -> },
    duljahViewModel: DuljahViewModel = viewModel(),
    midadViewModel: MidadViewModel = viewModel(),
    mushafViewModel: MushafViewModel = viewModel(),
    sirAlAsrarViewModel: SirAlAsrarViewModel = viewModel(),
) {
    val settings by duljahViewModel.settings.collectAsStateWithLifecycle()
    val progress by duljahViewModel.progress.collectAsStateWithLifecycle()
    val tasbihState by duljahViewModel.tasbihState.collectAsStateWithLifecycle()
    val sirBookmark by duljahViewModel.sirAlAsrarBookmark.collectAsStateWithLifecycle()
    val readerState by duljahViewModel.readerState.collectAsStateWithLifecycle()
    val midadUiState by midadViewModel.uiState.collectAsStateWithLifecycle()
    val mushafLastPosition by mushafViewModel.lastSavedPosition.collectAsStateWithLifecycle()
    val mushafLastSurahName by mushafViewModel.lastSavedSurahName.collectAsStateWithLifecycle()
    val recitationBookmark by mushafViewModel.recitationBookmark.collectAsStateWithLifecycle()
    val recitationBookmarkSurahName by mushafViewModel.recitationBookmarkSurahName.collectAsStateWithLifecycle()
    val sirLastPage by sirAlAsrarViewModel.lastSavedPage.collectAsStateWithLifecycle()
    val activeInAppAlert by duljahViewModel.activeInAppAlert.collectAsStateWithLifecycle()
    val isFetchingLocation by duljahViewModel.isFetchingLocation.collectAsStateWithLifecycle()
    val locationStatusMessage by duljahViewModel.locationStatusMessage.collectAsStateWithLifecycle()
    val citySearchResults by duljahViewModel.citySearchResults.collectAsStateWithLifecycle()
    val playingPreviewSoundId by duljahViewModel.playingPreviewSoundId.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        while (true) {
            duljahViewModel.checkAndTriggerDueReminder()
            kotlinx.coroutines.delay(5_000L)
        }
    }

    DuljahTheme(themeMode = settings.themeMode) {
        val colors = DuljahThemeTokens.colors
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val showBottomNav = currentRoute == DuljahRoutes.HOME ||
            (currentRoute == DuljahRoutes.NOTES && midadUiState.editorDraft == null && !midadUiState.isZenMode) ||
            currentRoute == DuljahRoutes.SETTINGS
        var isReadingChromeVisible by rememberSaveable { mutableStateOf(true) }

        LaunchedEffect(currentRoute) {
            isReadingChromeVisible = true
            if (currentRoute != DuljahRoutes.SETTINGS) {
                duljahViewModel.stopSoundPreview()
            }
        }

        LaunchedEffect(sectionNavigationSeq, initialSectionKey) {
            if (!initialSectionKey.isNullOrBlank()) {
                val targetSection = SectionId.fromKey(initialSectionKey)
                if (targetSection == SectionId.SIR_AL_ASRAR) {
                    navController.navigate(DuljahRoutes.SIR_AL_ASRAR) {
                        launchSingleTop = true
                    }
                } else {
                    if (targetSection != SectionId.NIGHT) {
                        duljahViewModel.openSection(targetSection)
                    }
                    navController.navigate(DuljahRoutes.reader(targetSection)) {
                        launchSingleTop = true
                    }
                }
            }
        }

        LaunchedEffect(routeNavigationSeq, initialOpenRoute) {
            when (initialOpenRoute) {
                "prayer" -> navigateTopLevelRoute(navController, DuljahRoutes.HOME)
                "mushaf" -> navigateTopLevelRoute(navController, DuljahRoutes.MUSHAF)
                "tasbih" -> navController.navigate(DuljahRoutes.TASBIH) {
                    launchSingleTop = true
                }
            }
        }

        val navigateTopTab: (String) -> Unit = { route ->
            isReadingChromeVisible = true
            if (route == DuljahRoutes.SIR_AL_ASRAR) {
                duljahViewModel.openSection(SectionId.SIR_AL_ASRAR)
            }
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp
            val isMushafRoute = currentRoute == DuljahRoutes.MUSHAF

            Scaffold(
                containerColor = colors.background,
                contentWindowInsets = if (isMushafRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                bottomBar = {
                    AnimatedVisibility(
                        visible = showBottomNav && !useNavRail && isReadingChromeVisible,
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                    ) {
                        DuljahBottomNavBar(
                            tabs = TopLevelTabs,
                            currentRoute = currentRoute,
                            onSelectTab = navigateTopTab,
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .let { base ->
                            if (isMushafRoute) base else base.padding(innerPadding)
                        },
                ) {
                    if (showBottomNav && useNavRail) {
                        NavigationRail(
                            containerColor = colors.surface,
                            contentColor = colors.text,
                        ) {
                            TopLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        NavTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            tint = if (selected) colors.gold else colors.emerald,
                                            accentTint = colors.gold,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.gold,
                                        selectedTextColor = colors.text,
                                        indicatorColor = colors.goldLight.copy(alpha = 0.28f),
                                        unselectedIconColor = colors.emerald,
                                        unselectedTextColor = colors.muted,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = DuljahRoutes.HOME,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        composable(DuljahRoutes.HOME) {
                            HomeScreen(
                                sections = duljahViewModel.sections,
                                settings = settings,
                                progress = progress,
                                tasbihState = tasbihState,
                                sirBookmark = sirBookmark,
                                sirLastPage = sirLastPage,
                                mushafLastPosition = mushafLastPosition,
                                mushafLastSurahName = mushafLastSurahName,
                                recitationBookmark = recitationBookmark,
                                recitationBookmarkSurahName = recitationBookmarkSurahName,
                                onOpenSection = { sectionId ->
                                    if (sectionId != SectionId.NIGHT) {
                                        duljahViewModel.openSection(sectionId)
                                    }
                                    navController.navigate(DuljahRoutes.reader(sectionId))
                                },
                                onOpenMushaf = { navigateTopTab(DuljahRoutes.MUSHAF) },
                                onResumeRecitationBookmark = {
                                    mushafViewModel.resumeRecitationBookmark()
                                    navigateTopTab(DuljahRoutes.MUSHAF)
                                },
                                onOpenTasbih = {
                                    navController.navigate(DuljahRoutes.TASBIH)
                                },
                                onOpenPrayerSettings = { navigateTopTab(DuljahRoutes.SETTINGS) },
                                onQuickIncrementTasbih = { duljahViewModel.tapTasbih() },
                                onRefreshDate = duljahViewModel::refreshSystemDate,
                            )
                        }

                        composable(DuljahRoutes.MUSHAF) {
                            MushafScreen(
                                viewModel = mushafViewModel,
                                onBack = { navController.popBackStack() },
                                onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
                                onReadingChromeVisibleChange = { visible ->
                                    isReadingChromeVisible = visible
                                },
                                bottomBarPadding = innerPadding.calculateBottomPadding(),
                            )
                        }

                        composable(DuljahRoutes.SIR_AL_ASRAR) {
                            LaunchedEffect(Unit) {
                                duljahViewModel.openSection(SectionId.SIR_AL_ASRAR)
                            }
                            SirAlAsrarScreen(
                                viewModel = sirAlAsrarViewModel,
                                settings = settings,
                                readerUiState = readerState,
                                sirTextBookmark = sirBookmark,
                                onBack = { navController.popBackStack() },
                                onToggleTashkeel = duljahViewModel::toggleTashkeel,
                                onCycleFontScale = duljahViewModel::cycleFontScale,
                                onSaveSirTextBookmark = duljahViewModel::saveSirAlAsrarBookmark,
                                onRetryText = { duljahViewModel.openSection(SectionId.SIR_AL_ASRAR) },
                                onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
                                showBackButton = true,
                                onReadingChromeVisibleChange = { visible ->
                                    isReadingChromeVisible = visible
                                },
                            )
                        }

                        composable(DuljahRoutes.NOTES) {
                            MidadScreen(
                                appIsDark = colors.isDark,
                                onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
                                midadViewModel = midadViewModel,
                            )
                        }

                        composable(DuljahRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                citySearchResults = citySearchResults,
                                playingPreviewSoundId = playingPreviewSoundId,
                                isFetchingLocation = isFetchingLocation,
                                locationStatusMessage = locationStatusMessage,
                                onSetThemeMode = duljahViewModel::setThemeMode,
                                onToggleTashkeel = duljahViewModel::toggleTashkeel,
                                onToggleHaptics = duljahViewModel::toggleHaptics,
                                onSetFontScale = duljahViewModel::setFontScale,
                                onSetMorningReminder = duljahViewModel::setMorningReminder,
                                onSetEveningReminder = duljahViewModel::setEveningReminder,
                                onSetNightReminder = duljahViewModel::setNightReminder,
                                onSearchCities = duljahViewModel::searchCities,
                                onSelectCity = duljahViewModel::selectCity,
                                onRefreshLocationFromDevice = duljahViewModel::refreshLocationFromDevice,
                                onUpdateManualLocation = duljahViewModel::updateManualLocation,
                                onSetCalculationMethod = duljahViewModel::setCalculationMethod,
                                onSetAsrMadhab = duljahViewModel::setAsrMadhab,
                                onUpdatePrayerAlertConfig = duljahViewModel::updatePrayerAlertConfig,
                                onToggleSoundPreview = duljahViewModel::toggleSoundPreview,
                                onStopSoundPreview = duljahViewModel::stopSoundPreview,
                                onSetGhadwahOffsetMinutes = duljahViewModel::setGhadwahOffsetMinutes,
                                onSetRawhahOffsetMinutes = duljahViewModel::setRawhahOffsetMinutes,
                            )
                        }

                        composable(DuljahRoutes.TASBIH) {
                            TasbihScreen(
                                tasbihState = tasbihState,
                                settings = settings,
                                todayTotal = progress.total,
                                onBack = { navController.popBackStack() },
                                onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
                                onTapTasbih = duljahViewModel::tapTasbih,
                                onUndoTap = duljahViewModel::undoTasbihTap,
                                onResetSession = duljahViewModel::resetTasbihSession,
                                onSelectPhrase = duljahViewModel::selectTasbihPhrase,
                                onSelectTarget = duljahViewModel::selectTasbihTarget,
                                onLockModeChanged = onTasbihLockModeChanged,
                            )
                        }

                        composable(
                            route = DuljahRoutes.READER,
                            arguments = listOf(
                                navArgument("sectionId") { type = NavType.StringType },
                            ),
                        ) { entry ->
                            val sectionId = SectionId.fromKey(entry.arguments?.getString("sectionId"))
                            LaunchedEffect(sectionId) {
                                if (sectionId != SectionId.NIGHT) {
                                    duljahViewModel.openSection(sectionId)
                                }
                            }
                            if (sectionId == SectionId.NIGHT) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(colors.surface)
                                            .padding(horizontal = 8.dp)
                                            .height(56.dp),
                                    ) {
                                        TextButton(
                                            onClick = { navController.popBackStack() },
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .width(72.dp),
                                        ) {
                                            Text("رجوع", color = colors.gold)
                                        }
                                        Text(
                                            text = "وِرْدُ السَّحَرِ",
                                            modifier = Modifier.align(Alignment.Center),
                                            color = colors.text,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .width(72.dp),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                    ) {
                                        WirdAlSaharScreen()
                                    }
                                }
                            } else if (sectionId == SectionId.SIR_AL_ASRAR) {
                                SirAlAsrarScreen(
                                    viewModel = sirAlAsrarViewModel,
                                    settings = settings,
                                    readerUiState = readerState,
                                    sirTextBookmark = sirBookmark,
                                    onBack = { navController.popBackStack() },
                                    onToggleTashkeel = duljahViewModel::toggleTashkeel,
                                    onCycleFontScale = duljahViewModel::cycleFontScale,
                                    onSaveSirTextBookmark = duljahViewModel::saveSirAlAsrarBookmark,
                                    onRetryText = { duljahViewModel.openSection(SectionId.SIR_AL_ASRAR) },
                                    onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
                                    showBackButton = true,
                                )
                            } else {
                                ReaderScreen(
                                    uiState = readerState,
                                    settings = settings,
                                    sirAlAsrarBookmark = sirBookmark,
                                    onBack = { navController.popBackStack() },
                                    onToggleTashkeel = duljahViewModel::toggleTashkeel,
                                    onCycleFontScale = duljahViewModel::cycleFontScale,
                                    onIncrementDhikr = { id -> duljahViewModel.incrementDhikr(id) },
                                    onResetDhikr = { id -> duljahViewModel.resetDhikr(id) },
                                    onResetSectionCounters = { ids -> duljahViewModel.resetSectionCounters(ids) },
                                    onSaveSirBookmark = duljahViewModel::saveSirAlAsrarBookmark,
                                    onRetry = { duljahViewModel.openSection(sectionId) },
                                    progress = progress,
                                    showBackButton = true,
                                )
                            }
                        }
                    }
                }
            }

            activeInAppAlert?.let { alert ->
                AlertDialog(
                    onDismissRequest = duljahViewModel::dismissInAppAlert,
                    containerColor = colors.surface,
                    icon = {
                        com.example.ui.components.DuljahNotificationBadge(
                            isActive = true,
                            badgeSize = 44.dp,
                            iconSize = 24.dp,
                        )
                    },
                    title = {
                        Text(
                            text = alert.title,
                            color = colors.gold,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    text = {
                        Text(
                            text = alert.body,
                            color = colors.text,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val targetSection = SectionId.fromKey(alert.slot.sectionIdKey)
                                duljahViewModel.dismissInAppAlert()
                                duljahViewModel.openSection(targetSection)
                                navController.navigate(DuljahRoutes.reader(targetSection)) {
                                    launchSingleTop = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.gold,
                                contentColor = colors.onGold,
                            ),
                            modifier = Modifier.testTag("in_app_alert_open_button"),
                        ) {
                            Text("فتح الأذكار")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = duljahViewModel::dismissInAppAlert,
                            modifier = Modifier.testTag("in_app_alert_dismiss_button"),
                        ) {
                            Text("إغلاق", color = colors.muted)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DuljahBottomNavBar(
    tabs: List<DuljahNavTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    val barShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = barShape,
                ambientColor = colors.shadow.copy(alpha = 0.20f),
                spotColor = colors.shadow.copy(alpha = 0.25f),
            )
            .drawWithContent {
                drawContent()
                val strokePx = 2.6.dp.toPx()
                val radiusPx = 24.dp.toPx()
                val halfStroke = strokePx / 2f
                val topBorder = Path().apply {
                    moveTo(halfStroke, radiusPx)
                    arcTo(
                        rect = Rect(
                            left = halfStroke,
                            top = halfStroke,
                            right = radiusPx * 2f - halfStroke,
                            bottom = radiusPx * 2f - halfStroke,
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(size.width - radiusPx, halfStroke)
                    arcTo(
                        rect = Rect(
                            left = size.width - radiusPx * 2f + halfStroke,
                            top = halfStroke,
                            right = size.width - halfStroke,
                            bottom = radiusPx * 2f - halfStroke,
                        ),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                }
                drawPath(
                    path = topBorder,
                    color = colors.emerald,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            },
        shape = barShape,
        color = colors.surface,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(72.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true, color = colors.gold),
                            role = Role.Tab,
                            onClick = { onSelectTab(tab.route) },
                        )
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(
                                if (selected) colors.goldLight.copy(alpha = 0.34f) else Color.Transparent,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        NavTabIcon(
                            tab = tab,
                            selected = selected,
                            tint = if (selected) colors.gold else colors.emerald,
                            accentTint = colors.gold,
                        )
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = if (selected) colors.text else colors.text.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: DuljahNavTab,
    selected: Boolean,
    tint: Color,
    accentTint: Color,
) {
    if (tab.route == DuljahRoutes.SIR_AL_ASRAR) {
        IslamicLanternIcon(
            tint = tint,
            accentTint = accentTint,
            filled = selected,
            modifier = Modifier.size(23.dp),
        )
    } else {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(23.dp),
        )
    }
}
