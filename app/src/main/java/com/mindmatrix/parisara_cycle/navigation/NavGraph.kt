package com.mindmatrix.parisara_cycle.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mindmatrix.parisara_cycle.ParisaraApp
import com.mindmatrix.parisara_cycle.ui.buddy.BuddyScreen
import com.mindmatrix.parisara_cycle.ui.ecostats.EcoStatsScreen
import com.mindmatrix.parisara_cycle.ui.home.HomeScreen
import com.mindmatrix.parisara_cycle.ui.map.MapScreen
import com.mindmatrix.parisara_cycle.ui.pitstop.PitStopScreen
import com.mindmatrix.parisara_cycle.ui.splash.SplashScreen

@Composable
fun NavGraph(
    navController : NavHostController,
    app           : ParisaraApp
) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Home.route) {
            HomeScreen(
                rideRepository  = app.rideRepository,
                onNavigateMap   = { navController.navigate(Screen.Map.route) },
                onNavigateEco   = { navController.navigate(Screen.EcoStats.route) },
                onNavigatePit   = { navController.navigate(Screen.PitStop.route) },
                onNavigateBuddy = { navController.navigate(Screen.Buddy.route) }
            )
        }

        composable(Screen.Map.route) {
            MapScreen(repository = app.hazardRepository)
        }

        composable(Screen.EcoStats.route) {
            EcoStatsScreen(repository = app.rideRepository)
        }

        composable(Screen.PitStop.route) {
            PitStopScreen(repository = app.pitStopRepository)
        }

        composable(Screen.Buddy.route) {
            BuddyScreen(repository = app.buddyRepository)
        }
    }
}