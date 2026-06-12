package com.miplano.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.miplano.ui.screens.addtask.AddTaskScreen
import com.miplano.ui.screens.calendar.CalendarScreen
import com.miplano.ui.screens.home.HomeScreen
import com.miplano.ui.theme.*

// ─── Routes ──────────────────────────────────────────────────────────────────

object Routes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val ADD_TASK = "add_task?date={date}"

    fun addTask(date: String? = null): String =
        if (date != null) "add_task?date=$date" else "add_task?date="
}

// ─── Bottom Nav Items ────────────────────────────────────────────────────────

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Home(Routes.HOME, "Accueil", Icons.Rounded.Home),
    Calendar(Routes.CALENDAR, "Calendrier", Icons.Rounded.CalendarMonth),
}

// ─── App Shell ───────────────────────────────────────────────────────────────

@Composable
fun MiPlanoNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.CALENDAR)

    Scaffold(
        containerColor = LavenderBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = SurfaceWhite,
                    tonalElevation = 0.dp,
                ) {
                    BottomNavItem.entries.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label,
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Indigo,
                                selectedTextColor = Indigo,
                                unselectedIconColor = TextTertiary,
                                unselectedTextColor = TextTertiary,
                                indicatorColor = Indigo.copy(alpha = 0.1f),
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateToAddTask = { date ->
                        navController.navigate(Routes.addTask(date))
                    },
                )
            }

            composable(Routes.CALENDAR) {
                CalendarScreen(
                    onNavigateToAddTask = { date ->
                        navController.navigate(Routes.addTask(date))
                    },
                )
            }

            composable(Routes.ADD_TASK) { backStack ->
                val date = backStack.arguments?.getString("date")
                AddTaskScreen(
                    initialDate = date,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
