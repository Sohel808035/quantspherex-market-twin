package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Hello, Investor",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextGray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "QuantSphereX",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                actions = {
                    Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                navController.navigate(Screen.Profile.route) 
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Surface)
                        ) {
                            Icon(
                                Icons.Default.Person, 
                                contentDescription = "Profile", 
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Primary, CircleShape)
                                .border(2.dp, Background, CircleShape)
                        )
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
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                FlagshipHeroCard(uiState)
            }

            item {
                MarketOverviewRow(uiState)
            }

            item {
                MarketLensQuickAction(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.MarketLens.route) 
                    }
                )
            }

            item {
                Text(
                    "AI Intelligence Watchlist",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (!uiState.loading || uiState.watchlist.isNotEmpty()) {
                items(uiState.watchlist) { item ->
                    WatchlistItem(item)
                }
            } else {
                items(3) {
                    ShimmerItem(Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(16.dp)))
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun FlagshipHeroCard(uiState: HomeUiState) {
    val chartEntryModel = remember(uiState.niftyChartData) {
        if (uiState.niftyChartData.isNotEmpty()) {
            entryModelOf(*uiState.niftyChartData.toTypedArray())
        } else {
            entryModelOf(24100, 24250, 24180, 24400, 24350, 24567)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Surface, Color(0xFF0F172A))
                )
            )
            .border(1.dp, Outline, RoundedCornerShape(18.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Success.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.dp).background(Success, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "LIVE MARKET",
                            fontSize = 10.sp,
                            color = Success,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
                if (uiState.loading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Primary)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Column {
                Text("NIFTY 50", style = MaterialTheme.typography.labelLarge, color = TextGray, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        uiState.niftyPrice, 
                        fontSize = 38.sp, 
                        fontWeight = FontWeight.Black, 
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        val tint = if (uiState.niftyIsPositive) Success else Danger
                        val icon = if (uiState.niftyIsPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = uiState.niftyChange,
                                color = tint,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Chart(
                chart = lineChart(),
                model = chartEntryModel,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricItem("VOL", "12.4M")
                MetricItem("P/E", "22.4")
                MetricItem("SENTIMENT", "BULLISH", Success)
            }
        }
    }
}

@Composable
fun MarketOverviewRow(uiState: HomeUiState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompactOverviewCard("SENSEX", uiState.sensexPrice, uiState.sensexChange, uiState.sensexIsPositive, Modifier.weight(1f))
        CompactOverviewCard("USD/INR", uiState.usdInr, uiState.usdChange, uiState.usdIsPositive, Modifier.weight(1f))
    }
}

@Composable
fun CompactOverviewCard(label: String, value: String, change: String, isPositive: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Outline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(text = label, color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(text = value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
            Text(
                text = change.take(8),
                color = if (isPositive) Success else Danger,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MarketLensQuickAction(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Outline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Primary.copy(alpha = 0.12f), CircleShape)
                    .border(1.dp, Primary.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Primary, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Scan Financial News", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Camera → OCR → Digital Twin", color = TextGray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun WatchlistItem(item: WatchlistData) {
    val mockConfidence = remember(item.symbol) { (88..98).random() }
    val mockRecommendation = if (item.isPositive) "BUY" else "HOLD"
    val mockSparkline = remember(item.symbol) { entryModelOf(1.2f, 1.4f, 1.1f, 1.5f, 1.3f, 1.6f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(16.dp))
            .border(1.dp, Outline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Primary.copy(alpha = 0.1f), CircleShape)
                    .border(1.dp, Primary.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.symbol.take(1),
                    color = Primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }
            
            Spacer(Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.symbol, fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AI: $mockConfidence%", fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = (if (mockRecommendation == "BUY") Success else Color(0xFFFACC15)).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = mockRecommendation,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 9.sp,
                            color = if (mockRecommendation == "BUY") Success else Color(0xFFFACC15),
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Chart(
                chart = lineChart(),
                model = mockSparkline,
                modifier = Modifier.width(54.dp).height(28.dp)
            )
            
            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(text = item.price, fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                Text(
                    text = item.change, 
                    color = if (item.isPositive) Success else Danger, 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, color: Color = Color.White) {
    Column {
        Text(text = label, fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(text = value, fontSize = 14.sp, color = color, fontWeight = FontWeight.Black)
    }
}
