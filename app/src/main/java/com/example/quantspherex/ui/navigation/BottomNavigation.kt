package com.example.quantspherex.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.quantspherex.ui.theme.*

@Composable
fun BottomNavigation(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val haptic = LocalHapticFeedback.current

    val items = remember {
        listOf(
            BottomNavItem(Screen.Home.route,          Icons.Default.GridView,  "Explore"),
            BottomNavItem(Screen.SectorHeatmap.route, Icons.Default.PieChart,  "Heatmap"),
            BottomNavItem(Screen.MarketLens.route,    Icons.Default.CameraAlt, "AI Lens"),
            BottomNavItem(Screen.MarketMemory.route,   Icons.Default.History,   "Memory"),
            BottomNavItem(Screen.DigitalTwin.route,   Icons.Default.Timeline,  "Twin")
        )
    }

    // Floating pill container — sits on PremiumBg, giving the floating effect
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(PremiumBg)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(CardSurface)
                .border(1.dp, GlassBorder, RoundedCornerShape(30.dp)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route

                // Active tab glow pill bg — spring animated
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MintGlow else Color.Transparent,
                    animationSpec = spring(stiffness = 400f, dampingRatio = 0.75f),
                    label = "navBg_${item.label}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) MintAccent else TextGray,
                    animationSpec = tween(200),
                    label = "navTint_${item.label}"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(bgColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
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
                        }
                        .padding(
                            horizontal = if (isSelected) 16.dp else 14.dp,
                            vertical = 9.dp
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        if (isSelected) {
                            Text(
                                text = item.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = MintAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)
