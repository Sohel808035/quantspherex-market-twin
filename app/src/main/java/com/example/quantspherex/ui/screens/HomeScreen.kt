package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.GlassCard
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(800) // Simulating network load
        isLoaded = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Primary, RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "QuantSphereX",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.Profile.route) 
                    }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White)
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
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                AnimatedVisibility(
                    visible = isLoaded,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top)
                ) {
                    MarketMarquee()
                }
                if (!isLoaded) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ShimmerItem(Modifier.weight(1f).height(48.dp).clip(MaterialTheme.shapes.small))
                        ShimmerItem(Modifier.weight(1f).height(48.dp).clip(MaterialTheme.shapes.small))
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = isLoaded,
                    transitionSpec = {
                        fadeIn(tween(QuantSphereMotion.MediumDuration)) togetherWith
                        fadeOut(tween(QuantSphereMotion.ShortDuration))
                    },
                    label = "chartContent"
                ) { loaded ->
                    if (loaded) {
                        FeaturedNiftyCard()
                    } else {
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column {
                                ShimmerItem(Modifier.width(100.dp).height(24.dp).clip(CircleShape))
                                Spacer(Modifier.height(16.dp))
                                ShimmerItem(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(8.dp)))
                            }
                        }
                    }
                }
            }

            item {
                SectionTitle("AI Intelligence Watchlist")
            }

            if (isLoaded) {
                itemsIndexed(dummyWatchlist.take(3)) { index, item ->
                    var itemVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(100L * index)
                        itemVisible = true
                    }
                    AnimatedVisibility(
                        visible = itemVisible,
                        enter = fadeIn(tween(QuantSphereMotion.MediumDuration)) + 
                                slideInVertically(
                                    initialOffsetY = { 50 }, 
                                    animationSpec = QuantSphereMotion.premiumSpring()
                                )
                    ) {
                        BloombergWatchlistItem(item)
                    }
                }
            } else {
                items(3) {
                    ShimmerItem(Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(24.dp)))
                    Spacer(Modifier.height(12.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun MarketMarquee() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        MarqueeItem("SENSEX", "74,248.22", "+0.45%", true, Modifier.weight(1f))
        MarqueeItem("USD/INR", "83.42", "-0.12%", false, Modifier.weight(1f))
    }
}

@Composable
fun MarqueeItem(label: String, value: String, change: String, isPositive: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Surface, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column {
            Text(text = label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = change,
                    color = if (isPositive) Success else Color.Red,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FeaturedNiftyCard() {
    val chartEntryModel = entryModelOf(24100, 24250, 24180, 24400, 24350, 24567)
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "NIFTY 50", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Black)
                    Text(text = "LIVE • MARKET OPEN", fontSize = 11.sp, color = Success, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "24,567.80", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Success, modifier = Modifier.size(16.dp))
                        Text(text = " +1.24%", color = Success, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Chart(
                chart = lineChart(),
                model = chartEntryModel,
                modifier = Modifier.fillMaxWidth().height(120.dp)
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MarketIndicator("VOL", "12.4M")
                MarketIndicator("P/E", "22.4")
                MarketIndicator("SENTIMENT", "BULLISH", Success)
            }
        }
    }
}

@Composable
fun MarketIndicator(label: String, value: String, color: Color = Color.White) {
    Column {
        Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 14.sp, color = color, fontWeight = FontWeight.Black)
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        TextButton(onClick = {}) {
            Text(text = "SEE ALL", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BloombergWatchlistItem(item: WatchlistData) {
    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(4.dp).height(40.dp).background(if (item.isPositive) Success else Color.Red, CircleShape))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.symbol, fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                Text(text = item.name, fontSize = 11.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = item.price, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text(text = item.change, color = if (item.isPositive) Success else Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

data class WatchlistData(val symbol: String, val name: String, val price: String, val change: String, val isPositive: Boolean)

val dummyWatchlist = listOf(
    WatchlistData("RELIANCE", "RELIANCE INDUSTRIES LTD", "₹2,980.50", "+0.85%", true),
    WatchlistData("TCS", "TATA CONSULTANCY SERVICES", "₹4,210.20", "-1.20%", false),
    WatchlistData("HDFC BANK", "HDFC BANK LIMITED", "₹1,650.00", "+2.15%", true)
)
