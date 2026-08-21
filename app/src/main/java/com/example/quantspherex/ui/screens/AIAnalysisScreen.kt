package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.GlassCard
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
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            contentVisible = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "QUANT INTELLIGENCE", 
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
                actions = {
                    IconButton(onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.saveToWatchlist() 
                    }) {
                        Icon(
                            imageVector = if (uiState.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (uiState.isSaved) Primary else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { padding ->
        Crossfade(
            targetState = uiState.isLoading, 
            label = "loadingCrossfade",
            animationSpec = tween(QuantSphereMotion.MediumDuration)
        ) { loading ->
            if (loading) {
                ProcessingState()
            } else if (uiState.extractedText.isBlank()) {
                ErrorState("Extraction Failed", onBack = { navController.popBackStack() })
            } else {
                AnalysisContent(
                    padding = padding,
                    uiState = uiState,
                    visible = contentVisible,
                    onViewTwin = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.DigitalTwin.route) 
                    }
                )
            }
        }
    }
}

@Composable
fun ProcessingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = Primary,
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            val infiniteTransition = rememberInfiniteTransition(label = "loading")
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "alpha"
            )
            
            Text(
                text = "NEURAL ANALYSIS IN PROGRESS...",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

@Composable
fun ErrorState(message: String, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Danger, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                text = "ANALYSIS FAILED",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = Surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("RE-SCAN", color = Color.White)
            }
        }
    }
}

@Composable
fun AnalysisContent(
    padding: PaddingValues,
    uiState: AIAnalysisUiState,
    visible: Boolean,
    onViewTwin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // 1. SCANNED TEXT SECTION
        SectionHeader("SCANNED TEXT", Primary)
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 20 }, animationSpec = QuantSphereMotion.premiumSpring())
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = uiState.extractedText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 22.sp,
                    maxLines = 12
                )
            }
        }

        if (uiState.analysisResult != null) {
            val data = uiState.analysisResult

            // 2. DETECTED COMPANIES SECTION
            SectionHeader("DETECTED COMPANIES", Color.Gray)
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(delayMillis = 100)) + slideInVertically(initialOffsetY = { 20 })
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(data.companies) { company ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(company, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Primary.copy(alpha = 0.1f),
                                labelColor = Primary
                            ),
                            border = null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // 3 & 4. AI CONFIDENCE & MARKET IMPACT
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // 3. AI CONFIDENCE SCORE
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader("AI CONFIDENCE", Success, fontSize = 10.sp)
                    Spacer(Modifier.height(12.dp))
                    ConfidenceGaugeCard(score = data.confidenceScore, visible = visible)
                }

                // 4. MARKET IMPACT
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader("MARKET IMPACT", if(data.isBullish) Success else Danger, fontSize = 10.sp)
                    Spacer(Modifier.height(12.dp))
                    MarketImpactCard(sentiment = data.sentiment, isBullish = data.isBullish, visible = visible)
                }
            }

            // EXPLAINABLE INSIGHTS
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SectionHeader("NEURAL INSIGHTS", Color.Gray)
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(1000, delayMillis = 400)) + expandVertically(animationSpec = QuantSphereMotion.premiumSpring())
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            data.insights.forEach { insight ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Adjust, contentDescription = null, tint = Primary, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = insight,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. OPEN DIGITAL TWIN BUTTON
            Button(
                onClick = onViewTwin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("OPEN DIGITAL TWIN", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Spacer(Modifier.width(16.dp))
                    Icon(Icons.Default.AutoGraph, contentDescription = null)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SectionHeader(title: String, color: Color, fontSize: androidx.compose.ui.unit.TextUnit = 12.sp) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        fontSize = fontSize
    )
}

@Composable
fun ConfidenceGaugeCard(score: Float, visible: Boolean) {
    val animatedScore = animateFloatAsState(
        targetValue = if (visible) score else 0f,
        animationSpec = tween(2000, easing = QuantSphereMotion.StandardEasing),
        label = "gauge"
    )

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.05f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Success,
                        startAngle = 135f,
                        sweepAngle = 270f * animatedScore.value,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(animatedScore.value * 100).toInt()}%",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun MarketImpactCard(sentiment: String, isBullish: Boolean, visible: Boolean) {
    AnimatedContent(
        targetState = visible,
        transitionSpec = { fadeIn(tween(1000, delayMillis = 200)) togetherWith fadeOut() },
        label = "impact"
    ) { isVisible ->
        if (isVisible) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isBullish) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = if (isBullish) Success else Danger,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = sentiment,
                        color = if (isBullish) Success else Danger,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}
