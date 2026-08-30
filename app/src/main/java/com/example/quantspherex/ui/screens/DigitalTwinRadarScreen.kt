package com.example.quantspherex.ui.screens

import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.data.radar.RadarHistoricalEvent
import com.example.quantspherex.data.radar.RadarMetrics
import com.example.quantspherex.data.radar.RadarPoint
import com.example.quantspherex.data.radar.SectorImpact
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

// Pure AMOLED Black Theme
private val AmoledBlack = Color(0xFF000000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalTwinRadarScreen(
    navController: NavController,
    viewModel: DigitalTwinRadarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "QUANT IMPACT RADAR",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFFF59E0B).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "AI SIMULATION",
                                color = Color(0xFFF59E0B),
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadDigitalTwinRadar() }) {
                        Icon(Icons.Default.Refresh, null, tint = MintAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AmoledBlack)
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = AmoledBlack
    ) { padding ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShimmerItem(modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(18.dp)))
                ShimmerItem(modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(18.dp)))
                ShimmerItem(modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(18.dp)))
            }
        } else if (uiState.error != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CloudOff, null, tint = TextMuted, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text(uiState.error!!, color = TextGray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.loadDigitalTwinRadar() },
                    colors = ButtonDefaults.buttonColors(containerColor = MintBg, contentColor = MintAccent)
                ) {
                    Text("Retry Radar", fontWeight = FontWeight.Black)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // ── SECTION 1 — HERO CARD ────────────────────────────
                item {
                    HeroCardSection(uiState = uiState)
                    Spacer(Modifier.height(16.dp))
                }

                // ── SECTION 2 — QUANT IMPACT RADAR (CANVAS) ─────────
                item {
                    RadarChartSection(radarPoints = uiState.radarPoints)
                    Spacer(Modifier.height(20.dp))
                }

                // ── SECTION 3 — SECTOR IMPACT CARDS ──────────────────
                item {
                    SectionHeader("SECTOR IMPACT BREAKDOWN")
                    Spacer(Modifier.height(10.dp))
                }
                items(uiState.sectorImpacts) { impact ->
                    SectorImpactRow(impact = impact)
                    Spacer(Modifier.height(8.dp))
                }

                // ── SECTION 4 — HISTORICAL SIMILARITY ─────────────────
                item {
                    Spacer(Modifier.height(12.dp))
                    SectionHeader("HISTORICAL SIMILARITY (MARKET MEMORY)")
                    Spacer(Modifier.height(10.dp))
                }
                items(uiState.similarEvents) { event ->
                    HistoricalEventRow(event = event)
                    Spacer(Modifier.height(8.dp))
                }

                // ── SECTION 5 — AI REASONING BULLETS ────────────────
                item {
                    Spacer(Modifier.height(12.dp))
                    SectionHeader("QUANT AI REASONING")
                    Spacer(Modifier.height(10.dp))
                    AiReasoningSection(bullets = uiState.reasoning)
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

// ── SECTION 1: HERO CARD ──────────────────────────────────────────────────────
@Composable
private fun HeroCardSection(uiState: com.example.quantspherex.data.radar.DigitalTwinRadarUiState) {
    val isPos = uiState.expectedImpact >= 0
    val accentColor = if (isPos) MintAccent else NegativeRed

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0D0D0D))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(18.dp)
    ) {
        Column {
            // Header Row: Company & Confidence Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = uiState.companyName.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = TextWhite,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.currentPrice,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = uiState.changePercent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isPositive) MintAccent else NegativeRed
                        )
                    }
                }

                Surface(
                    color = MintBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Confidence ${uiState.confidence}%",
                        color = MintAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = GlassBorder, thickness = 0.5.dp)
            Spacer(Modifier.height(14.dp))

            // Impact Row: Expected 1-Day Impact
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Expected 1-Day Impact",
                    fontSize = 12.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format("%+.2f%%", uiState.expectedImpact),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor,
                    letterSpacing = (-0.5).sp
                )
            }
        }
    }
}

// ── SECTION 2: QUANT IMPACT RADAR (COMPOSE CANVAS) ────────────────────────────
@Composable
private fun RadarChartSection(radarPoints: List<RadarPoint>) {
    // Growth animation for radar polygon
    val progressAnimation = remember { Animatable(0f) }
    LaunchedEffect(radarPoints) {
        progressAnimation.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF080808))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "QUANT SECTOR IMPACT RADAR",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = TextMuted,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = (size.minDimension / 2f) - 45.dp.toPx()
                val numAxes = 5
                val animProgress = progressAnimation.value

                // 1. Draw 5 Concentric Rings
                for (ring in 1..5) {
                    val ringRadius = maxRadius * (ring / 5f)
                    val ringPath = Path()
                    for (i in 0 until numAxes) {
                        val angleRad = Math.toRadians((-90 + i * 72).toDouble())
                        val x = center.x + ringRadius * cos(angleRad).toFloat()
                        val y = center.y + ringRadius * sin(angleRad).toFloat()
                        if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                    }
                    ringPath.close()
                    drawPath(
                        path = ringPath,
                        color = Color(0xFF1E293B),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // 2. Draw 5 Axis Lines & Sector Text Labels
                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 10.dp.toPx()
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }

                val targetSectors = listOf("Banking", "IT", "Auto", "Energy", "FMCG")
                for (i in 0 until numAxes) {
                    val angleRad = Math.toRadians((-90 + i * 72).toDouble())
                    val endX = center.x + maxRadius * cos(angleRad).toFloat()
                    val endY = center.y + maxRadius * sin(angleRad).toFloat()

                    // Axis line
                    drawLine(
                        color = Color(0xFF334155),
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Sector Label outside axis
                    val labelRadius = maxRadius + 22.dp.toPx()
                    val labelX = center.x + labelRadius * cos(angleRad).toFloat()
                    val labelY = center.y + labelRadius * sin(angleRad).toFloat() + 4.dp.toPx()

                    drawContext.canvas.nativeCanvas.drawText(
                        targetSectors[i].uppercase(),
                        labelX,
                        labelY,
                        textPaint
                    )
                }

                // 3. Calculate Radar Polygon Vertices (0-100)
                val polygonPoints = mutableListOf<Offset>()
                val pointColors = mutableListOf<Color>()

                targetSectors.forEachIndexed { i, sectorName ->
                    val point = radarPoints.firstOrNull { it.label.equals(sectorName, ignoreCase = true) }
                    val score = point?.value ?: 50.0 // 0 to 100
                    
                    val radiusRatio = (score / 100f).toFloat().coerceIn(0.1f, 1f) * animProgress
                    val radius = maxRadius * radiusRatio

                    val angleRad = Math.toRadians((-90 + i * 72).toDouble())
                    val px = center.x + radius * cos(angleRad).toFloat()
                    val py = center.y + radius * sin(angleRad).toFloat()

                    polygonPoints.add(Offset(px, py))
                    pointColors.add(if (score >= 60) MintAccent else if (score >= 40) Color(0xFFF59E0B) else NegativeRed)
                }

                // 4. Draw Animated Polygon
                if (polygonPoints.isNotEmpty()) {
                    val polygonPath = Path()
                    polygonPoints.forEachIndexed { index, offset ->
                        if (index == 0) polygonPath.moveTo(offset.x, offset.y)
                        else polygonPath.lineTo(offset.x, offset.y)
                    }
                    polygonPath.close()

                    // Filled translucent polygon
                    drawPath(
                        path = polygonPath,
                        color = MintAccent.copy(alpha = 0.25f)
                    )

                    // 2dp Stroke border
                    drawPath(
                        path = polygonPath,
                        color = MintAccent,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // 5. Glowing Data Points at vertices
                    polygonPoints.forEachIndexed { index, offset ->
                        drawCircle(
                            color = pointColors[index],
                            radius = 4.dp.toPx(),
                            center = offset
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.dp.toPx(),
                            center = offset
                        )
                    }
                }
            }
        }
    }
}

// ── SECTION 3: SECTOR IMPACT CARDS ────────────────────────────────────────────
@Composable
private fun SectorImpactRow(impact: SectorImpact) {
    val isPos = impact.impact >= 0
    val impactColor = if (isPos) MintAccent else NegativeRed
    val bgColor = if (isPos) Color(0xFF0A2218) else Color(0xFF260A0A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, impactColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(impactColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = impact.sector.take(1).uppercase(),
                    fontWeight = FontWeight.Black,
                    color = impactColor,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = impact.sector.uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite
                )
                Text(
                    text = if (isPos) "Positive Spillover" else "Negative Pressure",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = impactColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = impact.sentiment.uppercase(),
                    fontSize = 9.sp,
                    color = impactColor,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = String.format("%+.1f%%", impact.impact),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = impactColor
            )
        }
    }
}

// ── SECTION 4: HISTORICAL SIMILARITY ──────────────────────────────────────────
@Composable
private fun HistoricalEventRow(event: RadarHistoricalEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0D0D0D))
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = event.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = TextWhite
                )
                Spacer(Modifier.width(6.dp))
                Surface(color = GlassSurface, shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = event.year,
                        fontSize = 9.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = event.impactDescription,
                fontSize = 11.sp,
                color = TextMuted
            )
        }
        Spacer(Modifier.width(10.dp))
        Surface(color = MintBg, shape = RoundedCornerShape(8.dp)) {
            Text(
                text = "${event.similarity}% Match",
                fontSize = 10.sp,
                color = MintAccent,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

// ── SECTION 5: AI REASONING BULLETS ───────────────────────────────────────────
@Composable
private fun AiReasoningSection(bullets: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0B0B0B))
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        bullets.take(3).forEach { bullet ->
            Row(verticalAlignment = Alignment.Top) {
                Text("•", color = MintAccent, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = bullet,
                    color = TextGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
        color = TextMuted,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
