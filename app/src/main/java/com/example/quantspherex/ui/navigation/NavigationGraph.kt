package com.example.quantspherex.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.quantspherex.ui.screens.*
import com.example.quantspherex.ui.theme.QuantSphereMotion

@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            fadeIn(animationSpec = tween(QuantSphereMotion.MediumDuration)) + scaleIn(
                initialScale = 0.95f,
                animationSpec = QuantSphereMotion.premiumSpring()
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(QuantSphereMotion.ShortDuration)) + scaleOut(
                targetScale = 0.95f,
                animationSpec = QuantSphereMotion.fastSpring()
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(QuantSphereMotion.MediumDuration)) + scaleIn(
                initialScale = 1.05f,
                animationSpec = QuantSphereMotion.premiumSpring()
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(QuantSphereMotion.ShortDuration)) + scaleOut(
                targetScale = 1.05f,
                animationSpec = QuantSphereMotion.fastSpring()
            )
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.MarketLens.route) {
            MarketLensScreen(navController)
        }
        composable(Screen.MarketMemory.route) {
            MarketMemoryScreen(navController)
        }
        composable(
            route = Screen.DigitalTwin.route,
            arguments = listOf(
                navArgument("symbol") {
                    type = NavType.StringType
                    defaultValue = "HDFCBANK.NS"
                },
                navArgument("company") {
                    type = NavType.StringType
                    defaultValue = "HDFC Bank"
                }
            )
        ) {
            DigitalTwinRadarScreen(navController)
        }
        composable(Screen.IntelligenceHub.route) {
            IntelligenceHubScreen(navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        composable(Screen.SectorHeatmap.route) {
            SectorHeatmapScreen(navController)
        }
        composable(Screen.AIOpportunities.route) {
            AIOpportunitiesScreen(navController)
        }
    }
}
