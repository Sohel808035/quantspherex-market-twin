package com.example.quantspherex.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
fun DigitalTwinScreen(
    navController: NavController,
    viewModel: DigitalTwinViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("DIGITAL TWIN F&O", fontWeight = FontWeight.Black, color = Color.White)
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
        Crossfade(targetState = uiState.isLoading, label = "twin") { loading ->
            if (loading) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GrowwGreen, strokeWidth = 3.dp)
                        Spacer(Modifier.height(14.dp))
                        Text("Awaiting OCR scan data...", color = TextGray, fontSize = 13.sp)
                        Text("Use AI Lens to scan a chart or news.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // ── Market Health Score ─────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("MARKET HEALTH INDEX", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.height(16.dp))
                        DigitalTwinGauge(score = uiState.healthScore)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            uiState.recommendation,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = if (uiState.recommendation.contains("BUY", ignoreCase = true)
                                || uiState.recommendation.contains("ACCUMULATE", ignoreCase = true)) GrowwGreen
                            else Color.White
                        )
                        Text("Quant Execution Signal", fontSize = 11.sp, color = TextMuted)
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── Technical Metrics ───────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text("TECHNICAL METRICS", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.height(12.dp))

                        TwinMetricRow("Momentum", uiState.momentum,
                            if (uiState.momentum == "ACCELERATING") GrowwGreen
                            else if (uiState.momentum == "DECLINING") GrowwRed else Color.White)
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        TwinMetricRow("Volatility / Risk", uiState.volatility,
                            if (uiState.volatility.contains("LOW")) GrowwGreen
                            else if (uiState.volatility.contains("HIGH")) GrowwRed else Color(0xFFF59E0B))
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        TwinMetricRow("Liquidity", uiState.liquidity, GrowwGreen)
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        TwinMetricRow("Expected Move", uiState.expectedMove, Color.White)
                        HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))

                        TwinMetricRow(
                            "Confidence Score",
                            "${(uiState.confidenceScore * 100).toInt()}%",
                            GrowwGreen
                        )
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── Risk Level Bar ──────────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text("RISK EXPOSURE LEVEL", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("LOW RISK", fontSize = 10.sp, color = GrowwGreen, fontWeight = FontWeight.Bold)
                            Text("HIGH RISK", fontSize = 10.sp, color = GrowwRed, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SurfaceBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(uiState.riskLevel)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            uiState.riskLevel < 0.4f -> GrowwGreen
                                            uiState.riskLevel < 0.7f -> Color(0xFFF59E0B)
                                            else -> GrowwRed
                                        }
                                    )
                            )
                        }
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    // ── AI Insights ─────────────────────────────────────────
                    if (uiState.insights.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Surface)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("AI TWIN INSIGHTS", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Spacer(Modifier.height(12.dp))
                            uiState.insights.forEachIndexed { index, insight ->
                                Row(
                                    modifier = Modifier.padding(bottom = if (index < uiState.insights.size - 1) 12.dp else 0.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 5.dp)
                                            .size(5.dp)
                                            .background(GrowwGreen, CircleShape)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(insight, color = Color.White.copy(0.88f), fontSize = 13.sp, lineHeight = 19.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
private fun DigitalTwinGauge(score: Int) {
    val scoreF = (score / 100f).coerceIn(0f, 1f)
    val color = when {
        scoreF >= 0.7f -> GrowwGreen
        scoreF >= 0.4f -> Color(0xFFF59E0B)
        else -> GrowwRed
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(color = SurfaceBorder, startAngle = 135f, sweepAngle = 270f, useCenter = false,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round))
            drawArc(color = color, startAngle = 135f, sweepAngle = 270f * scoreF, useCenter = false,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(score.toString(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text("/100", fontSize = 11.sp, color = TextMuted)
        }
    }
}

@Composable
private fun TwinMetricRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = TextGray, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = valueColor)
    }
}
