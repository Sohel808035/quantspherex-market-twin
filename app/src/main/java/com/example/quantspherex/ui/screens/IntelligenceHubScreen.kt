package com.example.quantspherex.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntelligenceHubScreen(
    navController: NavController,
    viewModel: DigitalTwinViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("QUANT INTELLIGENCE HUB", fontWeight = FontWeight.Black, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = Background
    ) { padding ->
        Crossfade(targetState = uiState.isLoading, label = "hub") { loading ->
            if (loading) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GrowwGreen, strokeWidth = 3.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("Awaiting AI analysis...", color = TextGray, fontSize = 13.sp)
                        Text("Scan a document first with AI Lens.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {

                    // ── Quant Verdict Header ────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface)
                            .padding(16.dp)
                    ) {
                        Text("QUANT EXECUTION VERDICT", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                uiState.recommendation,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (uiState.recommendation.contains("BUY", ignoreCase = true)
                                    || uiState.recommendation.contains("ACCUMULATE", ignoreCase = true)) GrowwGreen
                                else Color.White
                            )
                            Surface(
                                color = GrowwGreenBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "${(uiState.confidenceScore * 100).toInt()}% CONFIDENCE",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = GrowwGreen,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Market Health: ${uiState.healthScore}/100", fontSize = 12.sp, color = TextGray)
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── Performance Metrics Flat List ───────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text("PERFORMANCE SIGNALS", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.height(12.dp))

                        HubSignalRow(
                            icon = Icons.Default.Speed,
                            label = "Momentum",
                            value = uiState.momentum,
                            color = if (uiState.momentum == "ACCELERATING") GrowwGreen
                            else if (uiState.momentum == "DECLINING") GrowwRed else Color(0xFFF59E0B)
                        )
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))

                        HubSignalRow(
                            icon = Icons.Default.WarningAmber,
                            label = "Volatility",
                            value = uiState.volatility,
                            color = if (uiState.volatility.contains("LOW")) GrowwGreen
                            else if (uiState.volatility.contains("HIGH")) GrowwRed else Color(0xFFF59E0B)
                        )
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))

                        HubSignalRow(
                            icon = Icons.Default.TrendingUp,
                            label = "Expected Move",
                            value = uiState.expectedMove,
                            color = Color.White
                        )
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── AI Reasoning Timeline ───────────────────────────────
                    if (uiState.insights.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Surface)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("AI REASONING CORE", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Spacer(Modifier.height(14.dp))
                            uiState.insights.forEachIndexed { index, insight ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    // Timeline dot + line
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(GrowwGreen, CircleShape)
                                        )
                                        if (index < uiState.insights.size - 1) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(38.dp)
                                                    .background(SurfaceBorder)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = insight,
                                        color = Color.White.copy(0.9f),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        modifier = Modifier.padding(bottom = if (index < uiState.insights.size - 1) 12.dp else 0.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── Market Projection Footer ────────────────────────────
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MARKET PROJECTION", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(uiState.expectedMove, fontSize = 16.sp, fontWeight = FontWeight.Black, color = GrowwGreen)
                        }
                        Icon(Icons.Default.AutoGraph, null, tint = GrowwGreen, modifier = Modifier.size(28.dp))
                    }

                    Spacer(Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun HubSignalRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 13.sp, color = TextGray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = color)
    }
}
