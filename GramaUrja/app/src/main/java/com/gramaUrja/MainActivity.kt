package com.gramaUrja

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.gramaUrja.data.PowerStatus
import com.gramaUrja.ui.screens.*
import com.gramaUrja.ui.theme.GramaUrjaTheme
import com.gramaUrja.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home    : Screen("home",    "Status", Icons.Default.Power)
    object Timer   : Screen("timer",   "Timer",  Icons.Default.Timer)
    object Zones   : Screen("zones",   "Map",    Icons.Default.Map)
    object Profile : Screen("profile", "Profile",Icons.Default.Person)
}

val bottomNavScreens = listOf(Screen.Home, Screen.Timer, Screen.Zones, Screen.Profile)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GramaUrjaTheme {
                GramaUrjaRoot()
            }
        }
    }
}

@Composable
fun GramaUrjaRoot(viewModel: MainViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()

    // Show login if not signed in
    if (uiState.currentUser == null && !uiState.isLoading) {
        LoginScreen()
        return
    }

    // Loading
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
                color = com.gramaUrja.ui.theme.Green700
            )
        }
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomNavScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = com.gramaUrja.ui.theme.Green700,
                            selectedTextColor   = com.gramaUrja.ui.theme.Green700,
                            indicatorColor      = com.gramaUrja.ui.theme.GreenLight
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    uiState      = uiState,
                    onZoneSelected = viewModel::selectZone,
                    onPowerOn    = { viewModel.togglePower(PowerStatus.ON) },
                    onPowerOff   = { viewModel.togglePower(PowerStatus.OFF) },
                    onSignOut    = viewModel::signOut
                )
            }
            composable(Screen.Timer.route) {
                PumpTimerScreen(
                    uiState        = uiState,
                    onCropSelected = viewModel::selectCrop,
                    onAcresChanged = viewModel::setAcres
                )
            }
            composable(Screen.Zones.route) {
                ZonesMapScreen(zones = uiState.zones)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    user      = uiState.currentUser,
                    onSignOut = viewModel::signOut
                )
            }
        }
    }
}
