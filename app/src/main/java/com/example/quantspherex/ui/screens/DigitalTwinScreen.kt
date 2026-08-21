package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import com.example.quantspherex.ui.components.QuantSphereBottomBar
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
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "DIGITAL TWIN PROJECTION", 
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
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
        Crossfade(
            targetState = uiState.isLoading, 
            label = "loadingTwin",
            animationSpec = tween(QuantSphereMotion.MediumDuration)
        ) { loading ->
            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Primary, strokeWidth = 4.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "GENERATING MARKET TWIN...", 
                            color = Primary, 
                            style = MaterialTheme.typography.labelMedium,
                            letterSpacing = 2.sp
                        )
                    }
                }
            } else {
                DigitalTwinMainContent(padding, uiState) { 
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showBottomSheet = true 
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Surface,
                dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
            ) {
                TwinFactorDetails(uiState)
            }
        }
    }
}

@Composable
fun DigitalTwinMainContent(
    padding: PaddingValues, 
    state: DigitalTwinUiState,
    onShowFactors: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Flagship Health Gauge
        HealthScoreGauge(state.healthScore)

        // 2. Intelligence Metrics Grid
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TechnicalCard("MOMENTUM", state.momentum, Icons.Default.Speed, Success, Modifier.weight(1f))
                TechnicalCard("VOLATILITY", state.volatility, Icons.Default.MonitorHeart, Color.Yellow, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TechnicalCard("LIQUIDITY", state.liquidity, Icons.Default.WaterDrop, Primary, Modifier.weight(1f))
                RiskMeterCard(state.riskLevel, Modifier.weight(1f))
            }
        }

        // 3. 24H Forecast Chart
        ProjectionChartCard(state.projectionData)

        // 4. AI Confidence & Verdict
        RecommendationCard(state)

        // 5. Deep Analysis CTA
        Button(
            onClick = onShowFactors,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Text("DECODE MARKET FACTORS", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.width(12.dp))
            Icon(Icons.Default.Insights, contentDescription = null, tint = Primary)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun HealthScoreGauge(score: Int) {
    val animatedScore = animateIntAsState(
        targetValue = score,
        animationSpec = QuantSphereMotion.premiumSpring(),
        label = "scoreAnim"
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("MARKET HEALTH INDEX", style = MaterialTheme.typography.labelMedium, color = Color.Gray, letterSpacing = 2.sp)
            Spacer(Modifier.height(24.dp))
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.05f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Danger, Color.Yellow, Success, Success)),
                        startAngle = 135f,
                        sweepAngle = 270f * (animatedScore.value / 100f),
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = animatedScore.value.toString(),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(text = "STABLE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Success)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("OPTIMIZED BY QUANT SPHERE AI", color = Primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun TechnicalCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(12.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 9.sp)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

@Composable
fun RiskMeterCard(level: Float, modifier: Modifier = Modifier) {
    val animatedLevel = animateFloatAsState(targetValue = level, label = "risk")
    val riskColor = if (level < 0.3f) Success else if (level < 0.7f) Color.Yellow else Danger
    
    GlassCard(modifier = modifier) {
        Column {
            Text("RISK EXPOSURE", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 9.sp)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animatedLevel.value },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = riskColor,
                trackColor = Color.White.copy(alpha = 0.05f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (level < 0.3f) "LOW" else "MODERATE", 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Black, 
                color = riskColor
            )
        }
    }
}

@Composable
fun ProjectionChartCard(data: List<Number>) {
    val model = entryModelOf(*data.toTypedArray())
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("24H TWIN FORECAST", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Icon(Icons.Default.AutoGraph, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(20.dp))
            Chart(
                chart = lineChart(),
                model = model,
                modifier = Modifier.height(160.dp).fillMaxWidth()
            )
        }
    }
}

@Composable
fun RecommendationCard(state: DigitalTwinUiState) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("AI VERDICT", style = MaterialTheme.typography.labelMedium, color = Primary)
                    Text(
                        text = state.recommendation, 
                        style = MaterialTheme.typography.headlineMedium, 
                        fontWeight = FontWeight.Black, 
                        color = Success
                    )
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                    CircularProgressIndicator(
                        progress = { state.confidenceScore },
                        modifier = Modifier.fillMaxSize(),
                        color = Success,
                        trackColor = Color.White.copy(alpha = 0.05f),
                        strokeCap = StrokeCap.Round,
                        strokeWidth = 4.dp
                    )
                    Text("${(state.confidenceScore * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            Spacer(Modifier.height(16.dp))
            Text(
                text = "The digital twin projects a strong accumulation phase based on historical correlation and current liquidity peaks. Risk is contained within the first sigma.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun TwinFactorDetails(state: DigitalTwinUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("MARKET FACTOR DECODING", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Black)
        
        state.insights.forEach { insight ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(16.dp))
                Text(text = insight, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("GENERATE FULL TWIN REPORT", fontWeight = FontWeight.Black)
        }
    }
}
