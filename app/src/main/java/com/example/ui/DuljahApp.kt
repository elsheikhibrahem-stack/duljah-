package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.SectionId
import com.example.mushaf.ui.MushafScreen
import com.example.mushaf.ui.MushafViewModel
import com.example.sir.ui.SirAlAsrarScreen
import com.example.sir.ui.SirAlAsrarViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.DuljahTheme
import com.example.ui.theme.DuljahThemeTokens
import com.example.ui.viewmodel.DuljahViewModel
import com.example.ui.viewmodel.NotesViewModel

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
        label = "الملاحظات",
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
    duljahViewModel: DuljahViewModel = viewModel(),
    notesViewModel: NotesViewModel = viewModel(),
    mushafViewModel: MushafViewModel = viewModel(),
    sirAlAsrarViewModel: SirAlAsrarViewModel = viewModel(),
) {
    val settings by duljahViewModel.settings.collectAsStateWithLifecycle()
    val progress by duljahViewModel.progress.collectAsStateWithLifecycle()
    val tasbihState by duljahViewModel.tasbihState.collectAsStateWithLifecycle()
    val sirBookmark by duljahViewModel.sirAlAsrarBookmark.collectAsStateWithLifecycle()
    val readerState by duljahViewModel.readerState.collectAsStateWithLifecycle()
    val notes by notesViewModel.notes.collectAsStateWithLifecycle()
    val mushafLastPosition by mushafViewModel.lastSavedPosition.collectAsStateWithLifecycle()
    val mushafLastSurahName by mushafViewModel.lastSavedSurahName.collectAsStateWithLifecycle()
    val sirLastPage by sirAlAsrarViewModel.lastSavedPage.collectAsStateWithLifecycle()

    DuljahTheme(themeMode = settings.themeMode) {
        val colors = DuljahThemeTokens.colors
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val showBottomNav = currentRoute in TopLevelTabs.map { it.route }

        LaunchedEffect(sectionNavigationSeq, initialSectionKey) {
            if (!initialSectionKey.isNullOrBlank()) {
                val targetSection = SectionId.fromKey(initialSectionKey)
                if (targetSection == SectionId.SIR_AL_ASRAR) {
                    navController.navigate(DuljahRoutes.SIR_AL_ASRAR) {
                        launchSingleTop = true
                    }
                } else {
                    duljahViewModel.openSection(targetSection)
                    navController.navigate(DuljahRoutes.reader(targetSection)) {
                        launchSingleTop = true
                    }
                }
            }
        }

        val navigateTopTab: (String) -> Unit = { route ->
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

            Scaffold(
                containerColor = colors.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showBottomNav && !useNavRail) {
                        NavigationBar(
                            containerColor = colors.surface,
                            contentColor = colors.text,
                        ) {
                            TopLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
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
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.gold,
                                        selectedTextColor = colors.gold,
                                        indicatorColor = colors.gold.copy(alpha = 0.16f),
                                        unselectedIconColor = colors.muted,
                                        unselectedTextColor = colors.muted,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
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
                                        selectedTextColor = colors.gold,
                                        indicatorColor = colors.gold.copy(alpha = 0.16f),
                                        unselectedIconColor = colors.muted,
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
                                onOpenSection = { sectionId ->
                                    duljahViewModel.openSection(sectionId)
                                    navController.navigate(DuljahRoutes.reader(sectionId))
                                },
                                onOpenMushaf = { navigateTopTab(DuljahRoutes.MUSHAF) },
                                onOpenTasbih = {
                                    navController.navigate(DuljahRoutes.TASBIH)
                                },
                                onQuickIncrementTasbih = { duljahViewModel.tapTasbih() },
                                onRefreshDate = duljahViewModel::refreshSystemDate,
                            )
                        }

                        composable(DuljahRoutes.MUSHAF) {
                            MushafScreen(
                                viewModel = mushafViewModel,
                                onToggleTheme = { duljahViewModel.toggleTheme(colors.isDark) },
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
                                showBackButton = false,
                            )
                        }

                        composable(DuljahRoutes.NOTES) {
                            NotesScreen(
                                notes = notes,
                                onAddNote = notesViewModel::addNote,
                                onDeleteNote = notesViewModel::deleteNote,
                            )
                        }

                        composable(DuljahRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                onSetThemeMode = duljahViewModel::setThemeMode,
                                onToggleTashkeel = duljahViewModel::toggleTashkeel,
                                onToggleHaptics = duljahViewModel::toggleHaptics,
                                onSetFontScale = duljahViewModel::setFontScale,
                                onSetMorningReminder = duljahViewModel::setMorningReminder,
                                onSetEveningReminder = duljahViewModel::setEveningReminder,
                                onSetNightReminder = duljahViewModel::setNightReminder,
                            )
                        }

                        composable(DuljahRoutes.TASBIH) {
                            TasbihScreen(
                                tasbihState = tasbihState,
                                settings = settings,
                                todayTotal = progress.total,
                                onBack = { navController.popBackStack() },
                                onTapTasbih = duljahViewModel::tapTasbih,
                                onUndoTap = duljahViewModel::undoTasbihTap,
                                onResetSession = duljahViewModel::resetTasbihSession,
                                onSelectPhrase = duljahViewModel::selectTasbihPhrase,
                                onSelectTarget = duljahViewModel::selectTasbihTarget,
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
                                duljahViewModel.openSection(sectionId)
                            }
                            if (sectionId == SectionId.SIR_AL_ASRAR) {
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
        }
    }
}
