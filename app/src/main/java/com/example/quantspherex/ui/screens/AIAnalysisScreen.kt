package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.compose.animation.Crossfade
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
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
                        "STOCK ANALYSIS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.saveToWatchlist()
                    }) {
                        Icon(Icons.Default.BookmarkBorder, null, tint = GrowwGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { padding ->
        Crossfade(targetState = uiState.isLoading, label = "analysis") { loading ->
            when {
                loading -> AnalysisShimmer(padding)
                uiState.error != null -> BrokerErrorState(uiState.error!!) { navController.popBackStack() }
                uiState.company == "Unknown Company" && uiState.symbol == "--" ->
                    BrokerErrorState("No intelligence data available") { navController.popBackStack() }
                else -> {
                    Log.d("QuantSphereX", "ANALYSIS_READY | ${uiState.company}")
                    BrokerAnalysisContent(padding, uiState, navController)
                }
            }
        }
    }
}

@Composable
fun BrokerAnalysisContent(
    padding: PaddingValues,
    state: AIAnalysisUiState,
    navController: NavController
) {
    val haptic = LocalHapticFeedback.current
    val isPositiveChange = state.priceChange.contains("+")
    val changeColor = if (isPositiveChange) GrowwGreen else GrowwRed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {

        // ── Stock Hero Header ───────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.company,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.symbol, fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Surface(color = SurfaceBorder, shape = RoundedCornerShape(3.dp)) {
                            Text("NSE", fontSize = 8.sp, color = TextGray, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(color = GrowwGreenBg, shape = RoundedCornerShape(3.dp)) {
                            Text(state.sector, fontSize = 8.sp, color = GrowwGreen, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }
                }
                Surface(
                    color = if (isPositiveChange) GrowwGreenBg else GrowwRedBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        state.verdict,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = changeColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Price row
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "₹${state.currentPrice}",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = state.priceChange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = changeColor
                )
            }
            Text("Today's change (NSE)", fontSize = 10.sp, color = TextMuted)
        }

        HorizontalDivider(color = SurfaceBorder)

        // ── Key Metrics Row ─────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BrokerMetricCell("RISK", state.risk.uppercase())
            VerticalDivider(color = SurfaceBorder, modifier = Modifier.height(54.dp))
            BrokerMetricCell("SENTIMENT", state.sentiment)
            VerticalDivider(color = SurfaceBorder, modifier = Modifier.height(54.dp))
            BrokerMetricCell("MOVE", state.expectedMove)
        }

        HorizontalDivider(color = SurfaceBorder)

        // ── AI Signal Gauge ─────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(16.dp)
        ) {
            Text("AI CONFIDENCE SIGNAL", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HealthCircularGauge(if (state.confidence <= 1f) state.confidence else state.confidence / 100f)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "${(if (state.confidence <= 1f) state.confidence * 100f else state.confidence).toInt()}% Confidence",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text("Based on scanned market data + Gemini AI reasoning", fontSize = 11.sp, color = TextGray)
                }
            }
        }

        HorizontalDivider(color = SurfaceBorder)

        // ── Detected Entities ───────────────────────────────────────
        if (state.detectedCompanies.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("DETECTED ENTITIES", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.detectedCompanies) { symbol ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(symbol, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = GrowwGreenBg,
                                labelColor = GrowwGreen
                            ),
                            border = null
                        )
                    }
                }
            }
            HorizontalDivider(color = SurfaceBorder)
        }

        // ── Quant Reasoning ─────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text("QUANT REASONING CORE", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))
            state.reasoning.forEachIndexed { index, reason ->
                Row(
                    modifier = Modifier.padding(bottom = if (index < state.reasoning.size - 1) 12.dp else 0.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(6.dp)
                            .background(GrowwGreen, CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(reason, color = Color.White.copy(0.9f), fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }

        HorizontalDivider(color = SurfaceBorder)

        // ── Historical Correlated Events ────────────────────────────
        if (state.similarEvents.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("CORRELATED EVENTS", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(12.dp))
                state.similarEvents.forEachIndexed { index, event ->
                    val isGain = event.gain.isNotEmpty() && event.gain != "0.0%"
                    val evColor = if (isGain) GrowwGreen else GrowwRed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (index < state.similarEvents.size - 1) 12.dp else 0.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(modifier = Modifier.size(5.dp).background(evColor, CircleShape))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${event.title} (${event.year})",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isGain) event.gain else "-${event.loss}",
                            color = evColor,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            HorizontalDivider(color = SurfaceBorder)
        }

        // ── OCR Source Text ─────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceVariant)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("OCR SOURCE TEXT", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(state.extractedText, color = TextGray, fontSize = 11.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
        }

        // ── CTA Button ──────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    navController.navigate(Screen.DigitalTwin.route)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GrowwGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Analytics, null, tint = Background, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "SIMULATE WITH DIGITAL TWIN",
                    fontWeight = FontWeight.Black,
                    color = Background,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun BrokerMetricCell(label: String, value: String) {
    Column(
        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1)
    }
}

@Composable
fun AnalysisShimmer(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        ShimmerItem(Modifier.fillMaxWidth().height(110.dp))
        ShimmerItem(Modifier.fillMaxWidth().height(56.dp))
        ShimmerItem(Modifier.fillMaxWidth().height(80.dp))
        ShimmerItem(Modifier.fillMaxWidth().height(180.dp))
        ShimmerItem(Modifier.fillMaxWidth().height(52.dp))
    }
}

@Composable
fun HealthCircularGauge(score: Float) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(66.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = SurfaceBorder,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 5.dp.toPx())
            )
            drawArc(
                color = GrowwGreen,
                startAngle = -90f,
                sweepAngle = 360f * score.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text("${(score * 100).toInt()}%", fontWeight = FontWeight.Black, color = Color.White, fontSize = 15.sp)
    }
}

@Composable
fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.5.sp
    )
}

@Composable
fun BrokerErrorState(message: String, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.ErrorOutline, null, tint = GrowwRed, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(14.dp))
            Text(message, color = Color.White, textAlign = TextAlign.Center, fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = onBack,
                border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                colors = ButtonColors(containerColor = Color.Transparent, contentColor = GrowwGreen,
                    disabledContainerColor = Color.Transparent, disabledContentColor = TextMuted)
            ) {
                Text("GO BACK", fontWeight = FontWeight.Black, color = GrowwGreen)
            }
        }
    }
}

// Keep ErrorState for compatibility
@Composable
fun ErrorState(message: String, onBack: () -> Unit) = BrokerErrorState(message, onBack)
