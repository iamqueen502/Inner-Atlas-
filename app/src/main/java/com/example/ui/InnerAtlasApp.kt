package com.example.ui

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.ChakraJournalScreen
import com.example.ui.screens.ChakraStudioScreen
import com.example.ui.screens.ChartLearningGuideScreen
import com.example.ui.screens.ChartNotebookScreen
import com.example.ui.screens.CourseLessonScreen
import com.example.ui.screens.DailyDashboardScreen
import com.example.ui.screens.FrequencyExplorerScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.GuidedJourneyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HumanDesignScreen
import com.example.ui.screens.LearningDashboardScreen
import com.example.ui.screens.LunarCalendarScreen
import com.example.ui.screens.MeditationTimerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecommendationsScreen
import com.example.ui.screens.SacredGeometryScreen
import com.example.ui.screens.SoulBlueprintScreen
import com.example.ui.screens.UniverseMapScreen
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.ElevatedPanel
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

object AtlasRoutes {
    const val HOME = "home"
    const val UNIVERSE = "universe"
    const val DAILY_DASHBOARD = "daily_dashboard"
    const val GUIDED_JOURNEY = "guided_journey"
    const val PROFILE = "profile"
    const val SOUL_BLUEPRINT = "soul_blueprint"
    const val CHART_NOTEBOOK = "chart_notebook"
    const val CHART_GUIDE = "chart_guide"
    const val HUMAN_DESIGN = "human_design"
    const val COURSE_PATTERN = "course/{courseName}"
    const val CHAKRA_STUDIO = "chakra_studio"
    const val CHAKRA_JOURNAL = "chakra_journal"
    const val SACRED_GEOMETRY = "sacred_geometry"
    const val FREQUENCY_LAB = "frequency_lab"
    const val LUNAR_CALENDAR = "lunar_calendar"
    const val MEDITATION = "meditation"
    const val LEARNING_DASHBOARD = "learning_dashboard"
    const val RECOMMENDATIONS = "recommendations"
    const val GLOSSARY = "glossary"
    const val BACKUP = "backup"

    fun courseRoute(name: String): String = "course/${Uri.encode(name)}"
}

@Composable
fun InnerAtlasApp(
    viewModel: InnerAtlasViewModel = viewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val meditationTimer by viewModel.meditationTimer.collectAsStateWithLifecycle()
    val chakraTimer by viewModel.chakraTimer.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val reflectionPrompt by viewModel.reflectionPrompt.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AtlasRoutes.HOME

    LaunchedEffect(currentRoute) {
        viewModel.clearReflectionPrompt()
    }

    fun navigateSingleTop(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateHome() {
        navController.popBackStack(AtlasRoutes.HOME, inclusive = false)
    }

    fun enterUniverseWorld(worldId: String) {
        val targetRoute = when (worldId) {
            "inner_core" -> AtlasRoutes.PROFILE
            "chakra" -> AtlasRoutes.CHAKRA_STUDIO
            "cosmic" -> AtlasRoutes.courseRoute("Astrology")
            "human_design" -> AtlasRoutes.HUMAN_DESIGN
            "resonance" -> AtlasRoutes.FREQUENCY_LAB
            "growth" -> AtlasRoutes.LEARNING_DASHBOARD
            "geometry" -> AtlasRoutes.SACRED_GEOMETRY
            "moon" -> AtlasRoutes.LUNAR_CALENDAR
            "library" -> AtlasRoutes.GLOSSARY
            "garden" -> AtlasRoutes.DAILY_DASHBOARD
            else -> AtlasRoutes.HOME
        }
        if (targetRoute == AtlasRoutes.HOME) {
            navigateHome()
        } else {
            navController.navigate(targetRoute) {
                popUpTo(AtlasRoutes.HOME) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    val isUniverse = currentRoute == AtlasRoutes.UNIVERSE

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        val isMediumOrExpanded = maxWidth >= 600.dp
        val isWideContent = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isMediumOrExpanded && !isUniverse) {
                AtlasNavigationRail(
                    currentRoute = currentRoute,
                    onHome = { navigateHome() },
                    onUniverse = { navigateSingleTop(AtlasRoutes.UNIVERSE) },
                    onProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                    onBackup = { navigateSingleTop(AtlasRoutes.BACKUP) }
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (isUniverse) Modifier
                        else Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(
                                horizontal = if (isMediumOrExpanded) 24.dp else 16.dp,
                                vertical = 10.dp
                            )
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isMediumOrExpanded && !isUniverse) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "✦ INNER ATLAS",
                                style = MaterialTheme.typography.titleLarge,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TopNavPill(
                                    label = "Home",
                                    active = currentRoute == AtlasRoutes.HOME,
                                    onClick = { navigateHome() },
                                    testTag = "nav_home_pill"
                                )
                                TopNavPill(
                                    label = "Universe",
                                    active = false,
                                    onClick = { navigateSingleTop(AtlasRoutes.UNIVERSE) },
                                    testTag = "nav_universe_pill"
                                )
                                TopNavPill(
                                    label = "Profile",
                                    active = currentRoute == AtlasRoutes.PROFILE,
                                    onClick = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    testTag = "nav_profile_pill"
                                )
                                TopNavPill(
                                    label = "Backup",
                                    active = currentRoute == AtlasRoutes.BACKUP,
                                    onClick = { navigateSingleTop(AtlasRoutes.BACKUP) },
                                    testTag = "nav_backup_pill"
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(NeonCyan.copy(alpha = 0.75f))
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Main Content Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .then(
                            when {
                                isUniverse -> Modifier
                                isMediumOrExpanded -> Modifier.widthIn(max = 1040.dp)
                                else -> Modifier.widthIn(max = 680.dp)
                            }
                        )
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AtlasRoutes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(AtlasRoutes.UNIVERSE) {
                            UniverseMapScreen(
                                onBack = { navController.popBackStack() },
                                onEnterWorld = { worldId -> enterUniverseWorld(worldId) }
                            )
                        }

                        composable(AtlasRoutes.HOME) {
                            ScrollablePage {
                                HomeScreen(
                                    state = state,
                                    onOpenUniverse = { navigateSingleTop(AtlasRoutes.UNIVERSE) },
                                    onOpenDailyDashboard = { navigateSingleTop(AtlasRoutes.DAILY_DASHBOARD) },
                                    onOpenGuidedJourney = { navigateSingleTop(AtlasRoutes.GUIDED_JOURNEY) },
                                    onOpenChartNotebook = { navigateSingleTop(AtlasRoutes.CHART_NOTEBOOK) },
                                    onOpenSoulBlueprint = { navigateSingleTop(AtlasRoutes.SOUL_BLUEPRINT) },
                                    onOpenHumanDesign = { navigateSingleTop(AtlasRoutes.HUMAN_DESIGN) },
                                    onOpenCourse = { course -> navigateSingleTop(AtlasRoutes.courseRoute(course)) },
                                    onOpenChakraStudio = { navigateSingleTop(AtlasRoutes.CHAKRA_STUDIO) },
                                    onOpenChakraJournal = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onOpenSacredGeometry = { navigateSingleTop(AtlasRoutes.SACRED_GEOMETRY) },
                                    onOpenFrequencyLab = { navigateSingleTop(AtlasRoutes.FREQUENCY_LAB) },
                                    onOpenLunarCalendar = { navigateSingleTop(AtlasRoutes.LUNAR_CALENDAR) },
                                    onOpenMeditation = { navigateSingleTop(AtlasRoutes.MEDITATION) },
                                    onOpenLearningDashboard = { navigateSingleTop(AtlasRoutes.LEARNING_DASHBOARD) },
                                    onOpenRecommendations = { navigateSingleTop(AtlasRoutes.RECOMMENDATIONS) },
                                    onOpenGlossary = { navigateSingleTop(AtlasRoutes.GLOSSARY) }
                                )
                            }
                        }

                        composable(AtlasRoutes.DAILY_DASHBOARD) {
                            ScrollablePage {
                                DailyDashboardScreen(
                                    state = state,
                                    promptState = reflectionPrompt,
                                    isWideLayout = isWideContent,
                                    onEnsureDateReset = viewModel::ensureDailyDateReset,
                                    onToggleCompleted = viewModel::setDailyCompleted,
                                    onSaveReflection = viewModel::saveDailyReflection,
                                    onGeneratePrompt = viewModel::generateReflectionPrompt,
                                    onOpenCourse = { course -> navigateSingleTop(AtlasRoutes.courseRoute(course)) },
                                    onOpenChakra = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onOpenHumanDesign = { navigateSingleTop(AtlasRoutes.HUMAN_DESIGN) },
                                    onOpenFrequency = { navigateSingleTop(AtlasRoutes.FREQUENCY_LAB) },
                                    onOpenLunar = { navigateSingleTop(AtlasRoutes.LUNAR_CALENDAR) },
                                    onOpenProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.GUIDED_JOURNEY) {
                            ScrollablePage {
                                GuidedJourneyScreen(
                                    state = state,
                                    onToggleStage = viewModel::toggleJourneyStage,
                                    onResetChecklist = viewModel::resetJourneyChecklist,
                                    onOpenProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    onOpenCourse = { course -> navigateSingleTop(AtlasRoutes.courseRoute(course)) },
                                    onOpenChakraJournal = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.PROFILE) {
                            ScrollablePage {
                                ProfileScreen(
                                    state = state,
                                    onSaveProfile = viewModel::saveProfile,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.SOUL_BLUEPRINT) {
                            ScrollablePage {
                                SoulBlueprintScreen(
                                    state = state,
                                    onEditProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    onOpenCourse = { course -> navigateSingleTop(AtlasRoutes.courseRoute(course)) },
                                    onOpenChartNotebook = { navigateSingleTop(AtlasRoutes.CHART_NOTEBOOK) },
                                    onOpenChartGuide = { navigateSingleTop(AtlasRoutes.CHART_GUIDE) },
                                    onOpenChakraJournal = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onOpenHumanDesign = { navigateSingleTop(AtlasRoutes.HUMAN_DESIGN) },
                                    onOpenFrequencyLab = { navigateSingleTop(AtlasRoutes.FREQUENCY_LAB) },
                                    onOpenRecommendations = { navigateSingleTop(AtlasRoutes.RECOMMENDATIONS) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.CHART_NOTEBOOK) {
                            ScrollablePage {
                                ChartNotebookScreen(
                                    state = state,
                                    onSaveChartNotes = viewModel::saveChartNotes,
                                    onOpenProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.CHART_GUIDE) {
                            ScrollablePage {
                                ChartLearningGuideScreen(
                                    state = state,
                                    onSaveReflection = viewModel::saveChartLearningReflection,
                                    onOpenChartNotebook = { navigateSingleTop(AtlasRoutes.CHART_NOTEBOOK) },
                                    onOpenBirthChartsCourse = { navigateSingleTop(AtlasRoutes.courseRoute("Birth Charts")) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.HUMAN_DESIGN) {
                            ScrollablePage {
                                HumanDesignScreen(
                                    state = state,
                                    onSaveHumanDesign = viewModel::saveHumanDesign,
                                    onOpenCourse = { navigateSingleTop(AtlasRoutes.courseRoute("Human Design")) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(
                            route = AtlasRoutes.COURSE_PATTERN,
                            arguments = listOf(navArgument("courseName") { type = NavType.StringType })
                        ) { entry ->
                            val courseName = Uri.decode(entry.arguments?.getString("courseName").orEmpty())
                            ScrollablePage {
                                CourseLessonScreen(
                                    courseName = courseName,
                                    state = state,
                                    onUpdateProgress = viewModel::updateCourseProgress,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.CHAKRA_STUDIO) {
                            ScrollablePage {
                                ChakraStudioScreen(
                                    state = state,
                                    timerState = chakraTimer,
                                    audioState = audioState,
                                    promptState = reflectionPrompt,
                                    isWideLayout = isWideContent,
                                    onSelectChakra = viewModel::selectChakraSpace,
                                    onStartBreathing = viewModel::startChakraBreathing,
                                    onStopBreathing = viewModel::stopChakraBreathing,
                                    onToggleChimes = viewModel::toggleChakraChimes,
                                    onSelectSessionDuration = viewModel::selectChakraSessionDuration,
                                    onToggleSessionTimer = viewModel::toggleChakraSessionTimer,
                                    onResetSessionTimer = viewModel::resetChakraSessionTimer,
                                    onSaveReflection = viewModel::saveChakraStudioReflection,
                                    onGeneratePrompt = viewModel::generateReflectionPrompt,
                                    onStopAllTimers = viewModel::stopChakraTimers,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.CHAKRA_JOURNAL) {
                            ScrollablePage {
                                ChakraJournalScreen(
                                    state = state,
                                    onAddEntry = viewModel::addChakraJournalEntry,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.SACRED_GEOMETRY) {
                            ScrollablePage {
                                SacredGeometryScreen(
                                    state = state,
                                    onSelectForm = viewModel::selectSacredGeometryForm,
                                    onSaveReflection = viewModel::saveSacredGeometryReflection,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.FREQUENCY_LAB) {
                            ScrollablePage {
                                FrequencyExplorerScreen(
                                    state = state,
                                    audioState = audioState,
                                    isWideLayout = isWideContent,
                                    onPreviewHz = viewModel::previewFrequencyHz,
                                    onUpdateHz = viewModel::updateFrequencyHz,
                                    onToggleTone = viewModel::toggleFrequencyTone,
                                    onStopTone = viewModel::stopFrequencyTone,
                                    onSaveReflection = viewModel::saveFrequencyReflection,
                                    onOpenCourse = { navigateSingleTop(AtlasRoutes.courseRoute("Frequencies")) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.LUNAR_CALENDAR) {
                            ScrollablePage {
                                LunarCalendarScreen(
                                    state = state,
                                    promptState = reflectionPrompt,
                                    isWideLayout = isWideContent,
                                    onSaveDate = viewModel::saveLunarDate,
                                    onSaveReflection = viewModel::saveLunarReflection,
                                    onGeneratePrompt = viewModel::generateReflectionPrompt,
                                    onOpenCourse = { navigateSingleTop(AtlasRoutes.courseRoute("Lunar Cycles")) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.MEDITATION) {
                            ScrollablePage {
                                MeditationTimerScreen(
                                    timerState = meditationTimer,
                                    onResetOnOpen = viewModel::resetMeditationOnOpen,
                                    onSelectDuration = viewModel::selectMeditationDuration,
                                    onToggleTimer = viewModel::toggleMeditationTimer,
                                    onResetTimer = viewModel::resetMeditationTimer,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.LEARNING_DASHBOARD) {
                            ScrollablePage {
                                LearningDashboardScreen(
                                    state = state,
                                    onOpenChartNotebook = { navigateSingleTop(AtlasRoutes.CHART_NOTEBOOK) },
                                    onOpenChakraJournal = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.RECOMMENDATIONS) {
                            ScrollablePage {
                                RecommendationsScreen(
                                    state = state,
                                    onOpenCourse = { course -> navigateSingleTop(AtlasRoutes.courseRoute(course)) },
                                    onOpenProfile = { navigateSingleTop(AtlasRoutes.PROFILE) },
                                    onOpenChakra = { navigateSingleTop(AtlasRoutes.CHAKRA_JOURNAL) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.GLOSSARY) {
                            ScrollablePage {
                                GlossaryScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        composable(AtlasRoutes.BACKUP) {
                            ScrollablePage {
                                BackupScreen(
                                    syncState = syncState,
                                    isWideLayout = isWideContent,
                                    onExportBackupJson = viewModel::exportBackupJson,
                                    onValidateBackup = viewModel::validateBackup,
                                    onApplyBackup = viewModel::applyBackupState,
                                    onResolveCloudConflict = viewModel::resolveCloudConflict,
                                    onManualCloudSync = viewModel::triggerManualCloudSync,
                                    onSignOut = viewModel::signOut,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }

                if (!isUniverse) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A space to explore • reflect • grow",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarlightMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AtlasNavigationRail(
    currentRoute: String,
    onHome: () -> Unit,
    onUniverse: () -> Unit,
    onProfile: () -> Unit,
    onBackup: () -> Unit
) {
    NavigationRail(
        containerColor = CosmicPanel,
        contentColor = StarlightWhite,
        header = {
            Text(
                text = "✦\nATLAS",
                style = MaterialTheme.typography.labelMedium,
                color = SolarGold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    ) {
        val itemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = SolarGold,
            selectedTextColor = SolarGold,
            indicatorColor = NeonCyan.copy(alpha = 0.2f),
            unselectedIconColor = StarlightMuted,
            unselectedTextColor = StarlightMuted
        )
        NavigationRailItem(
            selected = currentRoute == AtlasRoutes.HOME,
            onClick = onHome,
            icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = itemColors,
            modifier = Modifier.testTag("nav_home_pill")
        )
        NavigationRailItem(
            selected = currentRoute == AtlasRoutes.UNIVERSE,
            onClick = onUniverse,
            icon = { Icon(Icons.Rounded.Explore, contentDescription = "Universe") },
            label = { Text("Universe") },
            colors = itemColors,
            modifier = Modifier.testTag("nav_universe_pill")
        )
        NavigationRailItem(
            selected = currentRoute == AtlasRoutes.PROFILE,
            onClick = onProfile,
            icon = { Icon(Icons.Rounded.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            colors = itemColors,
            modifier = Modifier.testTag("nav_profile_pill")
        )
        NavigationRailItem(
            selected = currentRoute == AtlasRoutes.BACKUP,
            onClick = onBackup,
            icon = { Icon(Icons.Rounded.CloudSync, contentDescription = "Backup") },
            label = { Text("Backup") },
            colors = itemColors,
            modifier = Modifier.testTag("nav_backup_pill")
        )
    }
}

@Composable
private fun ScrollablePage(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun TopNavPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (active) NeonCyan.copy(alpha = 0.2f) else ElevatedPanel,
        border = BorderStroke(1.dp, if (active) NeonCyan else PanelBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) SolarGold else StarlightWhite,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
