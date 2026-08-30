package com.example.quantspherex.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

// AMOLED Black Theme
private val AmoledBg = Color(0xFF000000)

// Heatmap Intensity Colors
private val DeepGreen = Color(0xFF064E3B)
private val SoftGreen = Color(0xFF065F46)
private val NeutralNavy = Color(0xFF1E293B)
private val SoftRed = Color(0xFF7F1D1D)
private val DeepRed = Color(0xFF991B1B)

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

            if (uiState.isLoading && uiState.sectors.isEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(6) {
                        ShimmerItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            } else if (uiState.error != null && uiState.sectors.isEmpty()) {
                ErrorView(uiState.error!!, onRetry = { viewModel.refresh() })
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.sectors, key = { it.sectorName }) { sector ->
                        SectorHeatCard(
                            sector = sector,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketMoodBanner(mood: String, avgChange: Double) {
    val moodColor = when (mood) {
        "Bullish" -> MintAccent
        "Bearish" -> NegativeRed
        else -> TextGray
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("OVERALL MARKET MOOD", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(mood.uppercase(), fontSize = 22.sp, fontWeight = FontWeight.Black, color = moodColor)
                    Spacer(Modifier.width(10.dp))
                    Text(String.format("%+.2f%%", avgChange), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                }
            }
            Icon(
                imageVector = if (avgChange >= 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                contentDescription = null,
                tint = moodColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun SectorHeatCard(sector: Sector, onClick: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    val pct = sector.changePercent

    val (bgColor, _) = when {
        pct >= 2.0 -> DeepGreen to MintAccent
        pct >= 0.5 -> SoftGreen to MintAccent
        pct <= -2.0 -> DeepRed to Color(0xFFFF7A7A)
        pct <= -0.5 -> SoftRed to Color(0xFFFF7A7A)
        else -> NeutralNavy to TextGray
    }

    val animatedBg by animateColorAsState(targetValue = bgColor, animationSpec = tween(500), label = "heat_bg")
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.98f else 1f, label = "card_scale")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .background(animatedBg)
            .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null) {
                isExpanded = !isExpanded
                onClick()
            }
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = sector.sectorName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${sector.stockCount} Stocks",
                    fontSize = 11.sp,
                    color = TextWhite.copy(0.6f),
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = String.format("%+.2f%%", pct),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                Spacer(Modifier.height(16.dp))
                Text(
                    "TOP CONTRIBUTORS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite.copy(0.5f),
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sector.topContributors.forEach { contributor ->
                        ContributorChip(contributor)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContributorChip(contributor: com.example.quantspherex.data.sector.Contributor) {
    val chipColor = if (contributor.changePercent >= 0) MintAccent else Color(0xFFFF7A7A)
    Surface(
        color = Color.Black.copy(0.3f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, chipColor.copy(0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = contributor.symbol,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = String.format("%+.1f%%", contributor.changePercent),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = chipColor
            )
        }
    }
}

@Composable
private fun ErrorView(error: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CloudOff, null, tint = TextMuted, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(error, color = TextGray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = MintBg, contentColor = MintAccent)) {
            Text("Retry Connection", fontWeight = FontWeight.Black)
        }
    }
}
