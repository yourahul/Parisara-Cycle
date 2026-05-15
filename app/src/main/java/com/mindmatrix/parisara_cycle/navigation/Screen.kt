package com.mindmatrix.parisara_cycle.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Splash      : Screen("splash")
    object Home        : Screen("home")
    object Map         : Screen("map")
    object EcoStats    : Screen("ecostats")
    object PitStop     : Screen("pitstop")
    object Buddy       : Screen("buddy")
    object ReportHazard: Screen("report_hazard")
}

data class BottomNavItem(
    val screen : Screen,
    val label  : String,
    val icon   : ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,     "Home",     Icons.Filled.Home),
    BottomNavItem(Screen.Map,      "Map",      Icons.Filled.Map),
    BottomNavItem(Screen.EcoStats, "Eco Stats",Icons.Filled.Eco),
    BottomNavItem(Screen.PitStop,  "Pit Stops",Icons.Filled.Build),
    BottomNavItem(Screen.Buddy,    "Buddy",    Icons.Filled.Group)
)