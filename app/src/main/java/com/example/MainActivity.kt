package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.ProfileScreen
import com.example.ui.screens.community.CommunityRequestsScreen
import com.example.ui.screens.dashboard.NgoDashboardScreen
import com.example.ui.screens.dashboard.UserDashboardScreen
import com.example.ui.screens.dashboard.VolunteerDashboardScreen
import com.example.ui.screens.deliverables.DeliverablesScreen
import com.example.ui.screens.more.*
import com.example.ui.screens.radar.ResourceMatchingRadarScreen
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HelpBridgeTheme {
                val navController = rememberNavController()
                val viewModel: HelpBridgeViewModel = viewModel()
                val context = androidx.compose.ui.platform.LocalContext.current
                LaunchedEffect(Unit) {
                    viewModel.initFirestore(context)
                }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "login"
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                val isSessionRestoring by viewModel.isSessionRestoring.collectAsState()
                val currentUser by viewModel.currentUser.collectAsState()
                val isAdmin = viewModel.isUserAdmin()

                LaunchedEffect(isLoggedIn) {
                    if (isLoggedIn && currentRoute == "login") {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }

                if (isSessionRestoring) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = TealPrimary)
                        }
                    }
                } else {
                    val bottomBarRoutes = if (isAdmin) {
                        listOf("home", "user_dashboard", "radar", "deliverables", "more")
                    } else {
                        listOf("home", "user_dashboard", "radar", "more")
                    }
                    val showBottomBar = currentRoute in bottomBarRoutes && isLoggedIn

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (showBottomBar) {
                                val navItemColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TealPrimary,
                                    selectedTextColor = TealPrimary,
                                    indicatorColor = TealContainer,
                                    unselectedIconColor = Slate500,
                                    unselectedTextColor = Slate600
                                )
                                Column {
                                    HorizontalDivider(thickness = 1.dp, color = Slate200)
                                    NavigationBar(
                                        containerColor = Color.White,
                                        tonalElevation = 0.dp,
                                        modifier = Modifier.testTag("main_navigation_bar")
                                    ) {
                                        NavigationBarItem(
                                            selected = currentRoute == "home",
                                            onClick = {
                                                if (currentRoute != "home") {
                                                    navController.navigate("home") {
                                                        popUpTo("home") { inclusive = true }
                                                    }
                                                }
                                            },
                                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                            label = { Text("Home") },
                                            colors = navItemColors
                                        )
                                        NavigationBarItem(
                                            selected = currentRoute == "user_dashboard",
                                            onClick = {
                                                if (currentRoute != "user_dashboard") navController.navigate("user_dashboard")
                                            },
                                            icon = { Icon(Icons.Default.Warning, contentDescription = "Requests") },
                                            label = { Text("Requests") },
                                            colors = navItemColors
                                        )
                                        NavigationBarItem(
                                            selected = currentRoute == "radar",
                                            onClick = {
                                                if (currentRoute != "radar") navController.navigate("radar")
                                            },
                                            icon = { Icon(Icons.Default.Radar, contentDescription = "Radar") },
                                            label = { Text("Radar") },
                                            colors = navItemColors
                                        )

                                        NavigationBarItem(
                                            selected = currentRoute == "more",
                                            onClick = {
                                                if (currentRoute != "more") navController.navigate("more")
                                            },
                                            icon = { Icon(Icons.Default.MoreHoriz, contentDescription = "More") },
                                            label = { Text("More") },
                                            colors = navItemColors
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "login",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("home") {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToUserDashboard = { navController.navigate("user_dashboard") },
                                    onNavigateToVolunteer = { navController.navigate("volunteer") },
                                    onNavigateToNgo = { navController.navigate("ngo") },
                                    onNavigateToAdmin = { navController.navigate("admin") },
                                    onNavigateToRadar = { navController.navigate("radar") },
                                    onNavigateToDeliverables = { navController.navigate("deliverables") },
                                    onNavigateToAi = { navController.navigate("ai") },
                                    onNavigateToProfile = { navController.navigate("profile") },
                                    onNavigateToCommunityRequests = { navController.navigate("community_requests") },
                                    onNavigateToMessages = { navController.navigate("messages") },
                                    onNavigateToComplaints = { navController.navigate("complaints") }
                                )
                            }
                            composable("community_requests") {
                                CommunityRequestsScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("user_dashboard") {
                                UserDashboardScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onOpenRadar = { navController.navigate("radar") },
                                    onNavigateToTracking = { reqId ->
                                        viewModel.selectRequestForTracking(reqId)
                                        navController.navigate("tracking")
                                    },
                                    onNavigateToMessages = { _ -> navController.navigate("messages") },
                                    onNavigateToComplaints = { navController.navigate("complaints") }
                                )
                            }
                            composable("volunteer") {
                                VolunteerDashboardScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onNavigateToMessages = { navController.navigate("messages") }
                                )
                            }
                            composable("ngo") {
                                NgoDashboardScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("radar") {
                                ResourceMatchingRadarScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("admin") {
                                AdminPanelScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("deliverables") {
                                DeliverablesScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("ai") {
                                AiAssistantScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("more") {
                                MoreHubScreen(
                                    viewModel = viewModel,
                                    onNavigateToPersonalData = { navController.navigate("personal_data") },
                                    onNavigateToAdminFraud = { navController.navigate("admin_fraud") },
                                    onNavigateToProfile = { navController.navigate("profile") },
                                    onNavigateToCommunityRequests = { navController.navigate("community_requests") },
                                    onNavigateToTracking = { navController.navigate("tracking") },
                                    onNavigateToResourceMap = { navController.navigate("radar") },
                                    onNavigateToPrivacySupport = { navController.navigate("privacy_support") },
                                    onNavigateToMessages = { navController.navigate("messages") },
                                    onNavigateToComplaints = { navController.navigate("complaints") }
                                )
                            }
                            composable("messages") {
                                MessagingScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("complaints") {
                                ComplaintsScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("tracking") {
                                TrackingScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("privacy_support") {
                                PrivacySupportScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("personal_data") {
                                PersonalDataScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("academic") {
                                AcademicDeliverablesScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("schemas") {
                                DatabaseSchemasScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("admin_fraud") {
                                AdminFraudConsoleScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("profile") {
                                ProfileScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onSignOut = {
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onNavigateToMessages = { navController.navigate("messages") },
                                    onNavigateToComplaints = { navController.navigate("complaints") }
                                )
                            }
                            composable("login") {
                                LoginScreen(
                                    viewModel = viewModel,
                                    onLoginSuccess = {
                                        navController.navigate("home") {
                                            popUpTo("login") { inclusive = true }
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
