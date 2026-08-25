package com.example.quantspherex.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.data.sector.Sector
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*

// AMOLED Black
private val AmoledBg = Color(0xFF000000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectorHeatmapScreen(
    navController: NavController,
    viewModel: SectorHeatmapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // Pulsing live indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_heatmap")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "SECTOR HEATMAP",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = MintBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .scale(pulseScale)
                                        .size(5.dp)
                                        .background(MintAccent, CircleShape)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "LIVE",
                                    color = MintAccent,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, null, tint = MintAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AmoledBg)
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = AmoledBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Market Mood Header Banner ───────────────────────────
            MarketMoodBanner(
                mood = uiState.marketMood,
                avgChange = uiState.averageChangePercent
            )

            Spacer(Modifier.height(16.dp))

            // ── 2-Column Responsive Heatmap Grid ─────────────────────
            if (uiState.isLoading && uiState.sectors.isEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(8) {
                        ShimmerItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            } else if (uiState.error != null && uiState.sectors.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.CloudOff, null, tint = TextMuted, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        uiState.error!!,
                        color = TextGray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.refresh() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintBg,
                            contentColor = MintAccent
                        )
                    ) {
                        Text("Retry Connection", fontWeight = FontWeight.Black)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.sectors, key = { it.symbol }) { sector ->
                        SectorTile(
                            sector = sector,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                navController.navigate(Screen.AIAnalysis.route)
                            }
                        )
                    }
                }
            }
        }
    }
}

// ── Market Mood Banner ────────────────────────────────────────────────────────
@Composable
private fun MarketMoodBanner(
    mood: String,
    avgChange: Double
) {
    val isBullish = mood == "Bullish"
    val isBearish = mood == "Bearish"

    val moodColor = when {
        isBullish -> MintAccent
        isBearish -> NegativeRed
        else -> TextGray
    }

    val bannerBg = when {
        isBullish -> Brush.horizontalGradient(listOf(Color(0xFF072418), Color(0xFF0A1526)))
        isBearish -> Brush.horizontalGradient(listOf(Color(0xFF2E0909), Color(0xFF0A1526)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF162032), Color(0xFF0A1526)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bannerBg)
            .border(1.dp, moodColor.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "MARKET MOOD",
                    fontSize = 10.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mood.uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = moodColor,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = String.format("%+.2f%% avg", avgChange),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(moodColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isBullish -> Icons.AutoMirrored.Filled.TrendingUp
                        isBearish -> Icons.AutoMirrored.Filled.TrendingDown
                        else -> Icons.Default.Remove
                    },
                    contentDescription = null,
                    tint = moodColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// ── Sector Heatmap Tile ───────────────────────────────────────────────────────
@Composable
private fun SectorTile(
    sector: Sector,
    onClick: () -> Unit
) {
    val pct = sector.changePercent

    // Intensity color map
    val targetBgColor = remember(pct) {
        when {
            pct >= 2.0 -> Color(0xFF10B981)      // Bright Green
            pct >= 1.0 -> Color(0xFF0F522E)      // Medium Green
            pct > 0.0  -> Color(0xFF0B3820)      // Dark Green
            pct <= -2.0 -> Color(0xFFEF4444)     // Bright Red
            pct <= -1.0 -> Color(0xFF6B1111)     // Medium Red
            pct < 0.0  -> Color(0xFF380B0B)      // Dark Red
            else       -> Color(0xFF1E293B)      // Dark Gray
        }
    }

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "tile_bg_${sector.symbol}"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.7f),
        label = "tile_scale_${sector.symbol}"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(animatedBgColor)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Sector Name + Stock Ticker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sector.sectorName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = sector.companyName,
                        fontSize = 8.sp,
                        color = TextWhite.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            // Live Price + Live % Change
            Column {
                Text(
                    text = if (sector.price > 0) String.format("₹%.2f", sector.price) else "--",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    letterSpacing = (-0.3).sp
                )
                Spacer(Modifier.height(2.dp))
                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = String.format("%+.2f%%", sector.changePercent),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (pct >= 0) MintAccent else Color(0xFFFF7A7A),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
