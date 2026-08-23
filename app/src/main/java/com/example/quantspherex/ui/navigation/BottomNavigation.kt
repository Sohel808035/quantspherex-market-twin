package com.example.quantspherex.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.quantspherex.ui.theme.Background
import com.example.quantspherex.ui.theme.Primary
import com.example.quantspherex.ui.theme.TextGray

@Composable
fun BottomNavigation(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val haptic = LocalHapticFeedback.current

    val items = remember {
        listOf(
            BottomNavItem(Screen.Home.route, Icons.Default.GridView, "Home"),
            BottomNavItem(Screen.MarketLens.route, Icons.Default.CameraAlt, "Lens"),
            BottomNavItem(Screen.MarketMemory.route, Icons.Default.History, "Memory"),
            BottomNavItem(Screen.DigitalTwin.route, Icons.Default.Timeline, "Twin")
        )
    }

    NavigationBar(
        containerColor = Background,
        tonalElevation = 0.dp,
        modifier = Modifier.height(72.dp) // Refined height
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.1f else 1f,
                animationSpec = spring(stiffness = 1500f, dampingRatio = 0.6f),
                label = "scale"
            )

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.route) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.scale(scale),
                        tint = if (isSelected) Primary else TextGray
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                        color = if (isSelected) Primary else TextGray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)
