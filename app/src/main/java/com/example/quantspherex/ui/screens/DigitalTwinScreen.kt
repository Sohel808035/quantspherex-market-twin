package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.GlassCard
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.theme.*
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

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
                    Text(
                        "MARKET TWIN", 
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            BottomNavigation(navController)
        },
        containerColor = Background
    ) { padding ->
        Crossfade(targetState = uiState.isLoading, label = "twin") { loading ->
            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary, strokeWidth = 2.dp)
                }
            } else {
                DigitalTwinMainContent(padding, uiState)
            }
        }
    }
}

@Composable
fun DigitalTwinMainContent(
    padding: PaddingValues, 
    state: DigitalTwinUiState
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Health Index Hero
        HealthScoreGauge(state.healthScore)

        // Metrics Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TechnicalCard("MOMENTUM", state.momentum, Icons.Default.Speed, Success, Modifier.weight(1f))
            TechnicalCard("RISK PROFILE", state.volatility, Icons.Default.WarningAmber, if(state.volatility.contains("LOW")) Success else Color.Yellow, Modifier.weight(1f))
        }

        // Recommendation
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AI RECOMMENDATION", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.recommendation, fontSize = 24.sp, fontWeight = FontWeight.Black, color = if(state.recommendation == "BUY") Success else Color.White)
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                        CircularProgressIndicator(
                            progress = { state.confidenceScore },
                            modifier = Modifier.fillMaxSize(),
                            color = Success,
                            trackColor = Outline,
                            strokeCap = StrokeCap.Round,
                            strokeWidth = 4.dp
                        )
                        Text("${(state.confidenceScore * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Expected Move: ${state.expectedMove}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Digital twin projection indicates a high-probability phase based on current liquidity markers and neural historical correlation.",
                    color = TextGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Timeline of Reasoning
        Column {
            Text("QUANT REASONING", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(16.dp))
            state.insights.forEachIndexed { index, insight ->
                TimelineItem(insight, index == state.insights.size - 1)
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun HealthScoreGauge(score: Int) {
    val animatedScore = animateIntAsState(targetValue = score, animationSpec = tween(1500), label = "health")
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("HEALTH INDEX", fontSize = 11.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(24.dp))
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    drawArc(
                        color = Outline,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if(animatedScore.value > 70) Success else if(animatedScore.value > 40) Color.Yellow else Danger,
                        startAngle = 135f,
                        sweepAngle = 270f * (animatedScore.value / 100f),
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = animatedScore.value.toString(), fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(
                        text = if(animatedScore.value > 70) "OPTIMAL" else if(animatedScore.value > 40) "STABLE" else "CAUTION", 
                        fontSize = 12.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = if(animatedScore.value > 70) Success else if(animatedScore.value > 40) Color.Yellow else Danger
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun TechnicalCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Surface, RoundedCornerShape(12.dp))
            .border(1.dp, Outline, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(12.dp))
            Text(label, fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

@Composable
fun TimelineItem(text: String, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(10.dp).background(Primary, CircleShape))
            if (!isLast) {
                Box(modifier = Modifier.width(2.dp).height(40.dp).background(Outline))
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(text, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(bottom = 24.dp))
    }
}
