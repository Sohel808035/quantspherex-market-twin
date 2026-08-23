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
import com.example.quantspherex.data.orchestrator.AiResult
import com.example.quantspherex.ui.components.GlassCard
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntelligenceHubScreen(
    navController: NavController,
    viewModel: DigitalTwinViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // We also need the raw AiResult for some details not in DigitalTwinUiState
    // However, DigitalTwinViewModel already maps everything we need.
    // Let's assume we want a unified experience.

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "QUANT INTELLIGENCE", 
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
        Crossfade(targetState = uiState.isLoading, label = "hub") { loading ->
            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary, strokeWidth = 2.dp)
                }
            } else {
                IntelligenceHubContent(padding, uiState)
            }
        }
    }
}

@Composable
fun IntelligenceHubContent(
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
        // 1. Digital Twin Health Gauge (Visual Hook)
        HealthScoreGauge(state.healthScore)

        // 2. Market Execution Verdict (Critical Action)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("VERDICT", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(state.recommendation, fontSize = 28.sp, fontWeight = FontWeight.Black, color = if(state.recommendation == "ACCUMULATE" || state.recommendation == "BUY") Success else Color.White)
                }
                Surface(
                    color = Primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${(state.confidenceScore * 100).toInt()}% CONFIDENCE",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // 3. Performance Metrics
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HubMetricCard("MOMENTUM", state.momentum, Icons.Default.Speed, Success, Modifier.weight(1f))
            HubMetricCard("RISK", state.volatility, Icons.Default.WarningAmber, if(state.volatility.contains("LOW")) Success else Color.Yellow, Modifier.weight(1f))
        }

        // 4. Quant Reasoning (The "Intelligence" part)
        Column {
            Text("AI REASONING CORE", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(16.dp))
            state.insights.forEachIndexed { index, insight ->
                HubTimelineItem(insight, index == state.insights.size - 1)
            }
        }

        // 5. Expected Move
        GlassCard(modifier = Modifier.fillMaxWidth().background(Primary.copy(0.05f), RoundedCornerShape(12.dp))) {
            Column {
                Text("PROJECTION", fontSize = 10.sp, color = Primary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = state.expectedMove,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun HubMetricCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Outline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(12.dp))
            Text(label, fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
        }
    }
}

@Composable
fun HubTimelineItem(text: String, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(10.dp).background(Primary, CircleShape))
            if (!isLast) {
                Box(modifier = Modifier.width(2.dp).height(48.dp).background(Outline))
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = text, 
            color = Color.White.copy(0.9f), 
            fontSize = 14.sp, 
            lineHeight = 20.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}
