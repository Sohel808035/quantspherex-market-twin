package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.GlassCard
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAnalysisScreen(
    navController: NavController,
    viewModel: AIAnalysisViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "QUANT ANALYSIS", 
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
                actions = {
                    IconButton(onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.saveToWatchlist() 
                    }) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "Save",
                            tint = TextGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { padding ->
        if (uiState.isLoading) {
            AnalysisShimmer(padding)
        } else if (uiState.error != null) {
            ErrorState(uiState.error!!, onBack = { navController.popBackStack() })
        } else if (uiState.company == "Unknown Company" && uiState.symbol == "--") {
            ErrorState("No intelligence data available", onBack = { navController.popBackStack() })
        } else {
            Log.d("QuantSphereX", "UI_STATE_READY | ${uiState.company}")
            AnalysisContent(padding, uiState, navController)
        }
    }
}

@Composable
fun AnalysisContent(
    padding: PaddingValues,
    state: AIAnalysisUiState,
    navController: NavController
) {
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Company Hero
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            state.company, 
                            fontSize = 22.sp, 
                            fontWeight = FontWeight.Black, 
                            color = Color.White
                        )
                        Text(state.sector, fontSize = 12.sp, color = TextGray)
                    }
                    Badge(
                        containerColor = if (state.sentiment.contains("Bullish", true)) Success.copy(0.1f) else Danger.copy(0.1f),
                        contentColor = if (state.sentiment.contains("Bullish", true)) Success else Danger,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            state.verdict,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "₹${state.currentPrice}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = state.priceChange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.priceChange.contains("+")) Success else Danger,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        // Metrics Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CONFIDENCE", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    HealthCircularGauge(if (state.confidence <= 1f) state.confidence else state.confidence / 100f)
                }
            }
            
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text("RISK & MOVE", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(state.risk.uppercase(), fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                    Text(state.expectedMove, fontSize = 11.sp, color = TextGray)
                    Spacer(Modifier.height(8.dp))
                    Text(state.sentiment, color = if(state.sentiment.contains("Bullish", true)) Success else Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Detected Companies
        if (state.detectedCompanies.isNotEmpty()) {
            SectionHeader("DETECTED ENTITIES", TextGray)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.detectedCompanies.forEach { symbol ->
                    SuggestionChip(
                        onClick = {},
                        label = { Text(symbol, fontWeight = FontWeight.Bold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Primary.copy(0.1f), labelColor = Primary),
                        border = null
                    )
                }
            }
        }

        // AI Reasoning
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("QUANT REASONING", fontSize = 11.sp, color = Primary, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(12.dp))
                state.reasoning.forEach { reason ->
                    Row(modifier = Modifier.padding(bottom = 8.dp)) {
                        Icon(Icons.Default.Adjust, null, tint = Success, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(reason, color = Color.White.copy(0.8f), fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        // Historical Events
        if (state.similarEvents.isNotEmpty()) {
            SectionHeader("CORRELATED EVENTS", TextGray)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.similarEvents.forEach { event ->
                    val isGain = event.gain.isNotEmpty() && event.gain != "0.0%"
                    HistoricalEventItem(
                        title = "${event.title} (${event.year})",
                        change = if (isGain) event.gain else "-${event.loss}",
                        isPositive = isGain
                    )
                }
            }
        }

        // Twin CTA
        Button(
            onClick = { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                navController.navigate(Screen.DigitalTwin.route) 
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("EXPLORE DIGITAL TWIN", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }

        // Scanned Data
        SectionHeader("SOURCE DATA", TextGray)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(state.extractedText, color = TextGray, fontSize = 11.sp, maxLines = 4, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun AnalysisShimmer(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ShimmerItem(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerItem(Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(14.dp)))
            ShimmerItem(Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(14.dp)))
        }
        ShimmerItem(Modifier.width(150.dp).height(24.dp).clip(CircleShape))
        ShimmerItem(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)))
        ShimmerItem(Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(12.dp)))
    }
}

@Composable
fun HealthCircularGauge(score: Float) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Outline,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx())
            )
            drawArc(
                color = Success,
                startAngle = -90f,
                sweepAngle = 360f * score,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text("${(score * 100).toInt()}", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
    }
}

@Composable
fun HistoricalEventItem(title: String, change: String, isPositive: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(12.dp))
            .border(1.dp, Outline, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(if (isPositive) Success else Danger, CircleShape))
            Spacer(Modifier.width(12.dp))
            Text(title, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(change, color = if (isPositive) Success else Danger, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    )
}

@Composable
fun ErrorState(message: String, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.ErrorOutline, null, tint = Danger, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(message, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Surface)) {
                Text("RETRY SCAN")
            }
        }
    }
}
