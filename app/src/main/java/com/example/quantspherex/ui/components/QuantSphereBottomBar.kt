package com.example.quantspherex.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.Background
import com.example.quantspherex.ui.theme.Primary

@Composable
fun QuantSphereBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Background,
        tonalElevation = 0.dp,
        modifier = Modifier.height(84.dp)
    ) {
        BottomNavItem(
            selected = currentRoute == Screen.Home.route,
            onClick = {
                if (currentRoute != Screen.Home.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = Icons.Default.GridView,
            label = "Home"
        )
        BottomNavItem(
            selected = currentRoute == Screen.MarketLens.route,
            onClick = {
                if (currentRoute != Screen.MarketLens.route) {
                    navController.navigate(Screen.MarketLens.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = Icons.Default.CameraAlt,
            label = "Lens"
        )
        BottomNavItem(
            selected = currentRoute == Screen.MarketMemory.route,
            onClick = {
                if (currentRoute != Screen.MarketMemory.route) {
                    navController.navigate(Screen.MarketMemory.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = Icons.Default.History,
            label = "Memory"
        )
        BottomNavItem(
            selected = currentRoute == Screen.DigitalTwin.route,
            onClick = {
                if (currentRoute != Screen.DigitalTwin.route) {
                    navController.navigate(Screen.DigitalTwin.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            icon = Icons.Default.Timeline,
            label = "Twin"
        )
    }
}

@Composable
fun RowScope.BottomNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tabScale"
    )

    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.scale(scale)
            )
        },
        label = {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Primary,
            selectedTextColor = Primary,
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray,
            indicatorColor = Color.Transparent
        )
    )
}
