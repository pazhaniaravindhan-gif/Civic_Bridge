package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppLanguage
import com.example.data.model.Role
import com.example.data.repository.AppRepository
import com.example.ui.components.JharkhandAppHeader
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChallengeDetailScreen
import com.example.ui.screens.ChallengeFeedScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IndustryAdminScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineSyncQueueScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ReportProblemScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeamFormationScreen
import com.example.ui.screens.UniversityDashboardScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.PrimaryNavy
import com.example.ui.theme.PrimaryTeal

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Splash : Screen("splash", "Splash")
    object Onboarding : Screen("onboarding", "Onboarding")
    object Auth : Screen("auth", "Auth")
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Challenges : Screen("challenges", "Challenges", Icons.AutoMirrored.Filled.Assignment)
    object Report : Screen("report", "Report Issue", Icons.Default.AddCircle)
    object University : Screen("university", "Universities", Icons.Default.School)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object IndustryAdmin : Screen("industry_admin", "CSR & Industry", Icons.Default.Business)
    object Admin : Screen("admin", "Governance", Icons.Default.AdminPanelSettings)
    object OfflineQueue : Screen("offline_queue", "Offline Queue")
    object Notifications : Screen("notifications", "Notifications")
    object ChallengeDetail : Screen("challenge_detail/{challengeId}", "Challenge Detail") {
        fun createRoute(challengeId: String) = "challenge_detail/$challengeId"
    }
    object TeamFormation : Screen("team_formation/{challengeId}/{universityId}", "Team Formation") {
        fun createRoute(challengeId: String, universityId: String) = "team_formation/$challengeId/$universityId"
    }
    object ProjectDetail : Screen("project_detail/{projectId}", "Project Detail") {
        fun createRoute(projectId: String) = "project_detail/$projectId"
    }
}

val CITIZEN_NAV_ITEMS = listOf(
    Screen.Home,
    Screen.Challenges,
    Screen.Report,
    Screen.Profile,
)

val FACULTY_STUDENT_NAV_ITEMS = listOf(
    Screen.Home,
    Screen.Challenges,
    Screen.University,
    Screen.Profile,
)

val INDUSTRY_NAV_ITEMS = listOf(
    Screen.Home,
    Screen.Challenges,
    Screen.IndustryAdmin,
    Screen.Profile,
)

val ALL_PRIMARY_NAV_ITEMS = listOf(
    Screen.Home,
    Screen.Challenges,
    Screen.Report,
    Screen.University,
    Screen.IndustryAdmin,
    Screen.Profile
)

@Composable
fun MainAppNavigation(
    repository: AppRepository,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by repository.currentUser.collectAsState()
    val isOffline by repository.isOfflineMode.collectAsState()
    val currentLang by repository.currentLanguage.collectAsState()
    val unreadCount by repository.getUnreadNotificationsCount(currentUser?.id ?: "usr-cit-001").collectAsState(initial = 1)
    val offlineDraftsCount by repository.offlineDraftsCount.collectAsState(initial = 0)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isFaculty = (currentUser?.role == Role.FACULTY_MENTOR) || (currentUser?.role == Role.UNIVERSITY_HEI)
    val isStudent = currentUser?.role == Role.STUDENT
    val isIndustryAdmin = (currentUser?.role == Role.INDUSTRY_ADMIN) || (currentUser?.role == Role.CSR_DONOR)

    val activeNavItems = when {
        isIndustryAdmin -> INDUSTRY_NAV_ITEMS
        isFaculty || isStudent -> FACULTY_STUDENT_NAV_ITEMS
        else -> CITIZEN_NAV_ITEMS
    }

    val showBottomBar = currentRoute in ALL_PRIMARY_NAV_ITEMS.map { it.route }
    val showTopHeader = currentRoute in ALL_PRIMARY_NAV_ITEMS.map { it.route }

    Scaffold(
        topBar = {
            if (showTopHeader) {
                JharkhandAppHeader(
                    currentUser = currentUser,
                    currentLanguage = currentLang,
                    isOffline = isOffline,
                    unreadCount = unreadCount,
                    onToggleLanguage = {
                        repository.setLanguage(
                            if (currentLang == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                        )
                    },
                    onRoleSwitched = { role ->
                        repository.switchUserRole(role)
                    },
                    onNotificationsClicked = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onOfflineBannerClicked = {
                        navController.navigate(Screen.OfflineQueue.route)
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = PrimaryNavy,
                    contentColor = Color.White
                ) {
                    activeNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if ((screen == Screen.Report) && (offlineDraftsCount > 0)) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = AccentAmber, contentColor = PrimaryNavy) {
                                                Text(offlineDraftsCount.toString(), fontSize = 8.sp)
                                            }
                                        }
                                    ) {
                                        Icon(screen.icon ?: Icons.Default.Home, contentDescription = screen.title)
                                    }
                                } else {
                                    Icon(screen.icon ?: Icons.Default.Home, contentDescription = screen.title)
                                }
                            },
                            label = {
                                Text(
                                    text = if (currentLang == AppLanguage.HINDI) {
                                        when (screen) {
                                            Screen.Home -> "होम"
                                            Screen.Challenges -> "समस्याएं"
                                            Screen.Report -> "दर्ज करें"
                                            Screen.University -> if (isFaculty) "समस्या व खर्च" else if (isStudent) "इनोवेशन व टीम" else "विश्वविद्यालय"
                                            Screen.IndustryAdmin -> "उद्योग व CSR"
                                            Screen.Profile -> "प्रोफ़ाइल"
                                            else -> screen.title
                                        }
                                    } else {
                                        when (screen) {
                                            Screen.University -> if (isFaculty) "Spending Hub" else if (isStudent) "Innovation Teams" else "Universities"
                                            Screen.IndustryAdmin -> "CSR & Grants"
                                            else -> screen.title
                                        }
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryNavy,
                                selectedTextColor = AccentAmber,
                                indicatorColor = AccentAmber,
                                unselectedIconColor = Color.White.copy(alpha = 0.7f),
                                unselectedTextColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("nav_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onComplete = {
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Auth.route) {
                    AuthScreen(
                        repository = repository,
                        onLoginSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Home.route) {
                    HomeScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToReport = { navController.navigate(Screen.Report.route) },
                        onNavigateToChallengeList = { navController.navigate(Screen.Challenges.route) },
                        onNavigateToChallengeDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onNavigateToProjectDetail = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                        onNavigateToUniversityDashboard = { navController.navigate(Screen.University.route) },
                        onNavigateToIndustryAdmin = { navController.navigate(Screen.IndustryAdmin.route) },
                        onNavigateToAdminDashboard = { navController.navigate(Screen.Admin.route) },
                        onNavigateToOfflineQueue = { navController.navigate(Screen.OfflineQueue.route) }
                    )
                }

                composable(Screen.Challenges.route) {
                    ChallengeFeedScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onNavigateToReport = { navController.navigate(Screen.Report.route) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Report.route) {
                    ReportProblemScreen(
                        repository = repository,
                        onChallengeSubmitted = { id ->
                            navController.navigate(Screen.ChallengeDetail.createRoute(id)) {
                                popUpTo(Screen.Home.route)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.University.route) {
                    UniversityDashboardScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToChallengeDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onNavigateToProjectDetail = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                        onNavigateToTeamFormation = { chId, uId -> navController.navigate(Screen.TeamFormation.createRoute(chId, uId)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.IndustryAdmin.route) {
                    IndustryAdminScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToProjectDetail = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                        onNavigateToChallengeDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Profile.route) {
                    UserProfileScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Admin.route) {
                    AdminDashboardScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToChallengeDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onNavigateToProjectDetail = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                        onNavigateToUniversityDashboard = { navController.navigate(Screen.University.route) },
                        onNavigateToChallengeList = { navController.navigate(Screen.Challenges.route) },
                        onNavigateToReport = { navController.navigate(Screen.Report.route) },
                        onNavigateToOfflineQueue = { navController.navigate(Screen.OfflineQueue.route) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.OfflineQueue.route) {
                    OfflineSyncQueueScreen(
                        repository = repository,
                        onNavigateToDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToChallengeDetail = { id -> navController.navigate(Screen.ChallengeDetail.createRoute(id)) },
                        onNavigateToProjectDetail = { id -> navController.navigate(Screen.ProjectDetail.createRoute(id)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.ChallengeDetail.route,
                    arguments = listOf(navArgument("challengeId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
                    ChallengeDetailScreen(
                        challengeId = challengeId,
                        repository = repository,
                        currentUser = currentUser,
                        onNavigateToTeamFormation = { chId, uId -> navController.navigate(Screen.TeamFormation.createRoute(chId, uId)) },
                        onNavigateToProject = { prjId -> navController.navigate(Screen.ProjectDetail.createRoute(prjId)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.TeamFormation.route,
                    arguments = listOf(
                        navArgument("challengeId") { type = NavType.StringType },
                        navArgument("universityId") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
                    val universityId = backStackEntry.arguments?.getString("universityId") ?: ""
                    TeamFormationScreen(
                        challengeId = challengeId,
                        universityId = universityId,
                        repository = repository,
                        onProjectCreated = { prjId ->
                            navController.navigate(Screen.ProjectDetail.createRoute(prjId)) {
                                popUpTo(Screen.University.route)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.ProjectDetail.route,
                    arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
                    ProjectDetailScreen(
                        projectId = projectId,
                        repository = repository,
                        currentUser = currentUser,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
