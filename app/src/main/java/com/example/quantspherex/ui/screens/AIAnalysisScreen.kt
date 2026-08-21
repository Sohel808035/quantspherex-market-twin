package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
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
                        "AI ANALYSIS", 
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
            } else {
                uiState.analysisResult?.let { data ->
                    AnalysisContent(
                        padding = padding,
                        data = data,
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
                text = "RETRIEVING MARKET MEMORY...",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

@Composable
fun AnalysisContent(
    padding: PaddingValues,
    data: AnalysisData,
    visible: Boolean,
    onViewTwin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Scanned Headline Card
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically(
                initialOffsetY = { 20 }, 
                animationSpec = spring<IntOffset>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
            )
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("SCANNED HEADLINE", style = MaterialTheme.typography.labelMedium, color = Primary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = data.headline,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Detected Companies
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(delayMillis = 100)) + slideInVertically(initialOffsetY = { 20 })
        ) {
            Column {
                Text("DETECTED COMPANIES", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.companies.forEach { company ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(company, fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Primary.copy(alpha = 0.1f),
                                labelColor = Primary
                            ),
                            border = null,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        // 3. Confidence Gauge & Market Impact
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ConfidenceGaugeCard(
                score = data.confidenceScore,
                modifier = Modifier.weight(1f),
                visible = visible
            )
            MarketImpactCard(
                sentiment = data.sentiment,
                isBullish = data.isBullish,
                modifier = Modifier.weight(1f),
                visible = visible
            )
        }

        // 4. Explainable AI Insights
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(1000, delayMillis = 400)) + expandVertically(animationSpec = QuantSphereMotion.premiumSpring())
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("EXPLAINABLE AI INSIGHTS", style = MaterialTheme.typography.labelMedium, color = Primary)
                    Spacer(Modifier.height(16.dp))
                    data.insights.take(4).forEach { insight ->
                        Row(modifier = Modifier.padding(vertical = 6.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = insight,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Similar Historical Events
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(1000, delayMillis = 600))
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HISTORICAL CORRELATION", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Spacer(Modifier.height(4.dp))
                        Text("3 Similar Events Found", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "${(data.similarityScore * 100).toInt()}%",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Primary
                    )
                }
            }
        }

        // 6. Primary Action
        Button(
            onClick = onViewTwin,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
        ) {
            Text("OPEN DIGITAL TWIN", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.width(12.dp))
            Icon(Icons.Default.AutoGraph, contentDescription = null)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ConfidenceGaugeCard(score: Float, modifier: Modifier = Modifier, visible: Boolean) {
    val animatedScore = animateFloatAsState(
        targetValue = if (visible) score else 0f,
        animationSpec = tween(1500, easing = QuantSphereMotion.StandardEasing),
        label = "gauge"
    )

    GlassCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CONFIDENCE", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 10.sp)
            Spacer(Modifier.height(16.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(70.dp)) {
                Canvas(modifier = Modifier.size(70.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.05f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Success,
                        startAngle = 135f,
                        sweepAngle = 270f * animatedScore.value,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(animatedScore.value * 100).toInt()}%",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun MarketImpactCard(sentiment: String, isBullish: Boolean, modifier: Modifier = Modifier, visible: Boolean) {
    AnimatedContent(
        targetState = visible,
        transitionSpec = { fadeIn(tween(1000, delayMillis = 200)) togetherWith fadeOut() },
        label = "impact"
    ) { isVisible ->
        if (isVisible) {
            GlassCard(modifier = modifier) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MARKET IMPACT", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 10.sp)
                    Spacer(Modifier.height(12.dp))
                    Icon(
                        imageVector = if (isBullish) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint = if (isBullish) Success else Danger,
                        modifier = Modifier.size(40.dp)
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
            GlassCard(modifier = modifier) {
                Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}
