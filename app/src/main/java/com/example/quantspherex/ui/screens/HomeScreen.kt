package com.example.quantspherex.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.components.*
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Watchlist", "Gainers", "Losers")

    // ── LIVE pulse animation ─────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    // ── Screen entrance animation ────────────────────────────────────
    var contentVisible by remember { mutableStateOf(false) }
    val contentAlpha by animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "content_alpha"
    )
    val contentSlide by animateFloatAsState(
        targetValue = if (contentVisible) 0f else 28f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "content_slide"
    )
    LaunchedEffect(Unit) { contentVisible = true }

    Scaffold(
        topBar = {
            PremiumTopBar(
                pulseScale = pulseScale,
                pulseAlpha = pulseAlpha,
                isLoading = uiState.loading,
                onProfileClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    navController.navigate(Screen.Profile.route)
                }
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = PremiumBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .alpha(contentAlpha)
                .offset(y = contentSlide.dp),
            state = rememberLazyListState(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {

            // ── Glass Search Bar ─────────────────────────────────────
            item {
                Spacer(Modifier.height(4.dp))
                GlassSearchBar(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onCameraClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.MarketLens.route)
                    }
                )
                Spacer(Modifier.height(20.dp))
            }

            // ── Market Snapshot Section Header ───────────────────────
            item {
                SectionLabel(
                    label = "MARKET SNAPSHOT",
                    trailing = {
                        if (uiState.loading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(9.dp),
                                    strokeWidth = 1.5.dp,
                                    color = MintAccent
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("Live", fontSize = 10.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text("Realtime Feed ·", fontSize = 10.sp, color = TextMuted)
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .scale(pulseScale)
                                    .size(5.dp)
                                    .background(MintAccent, CircleShape)
                            )
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
            }

            // ── Horizontal Market Indices Carousel ───────────────────
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GrowwIndexCard(
                            title = "NIFTY 50",
                            price = uiState.niftyPrice,
                            change = uiState.niftyChange,
                            isPositive = uiState.niftyIsPositive,
                            chartData = uiState.niftyChartData
                        )
                    }
                    item {
                        GrowwIndexCard(
                            title = "SENSEX",
                            price = uiState.sensexPrice,
                            change = uiState.sensexChange,
                            isPositive = uiState.sensexIsPositive
                        )
                    }
                    item {
                        GrowwIndexCard(
                            title = "BANK NIFTY",
                            price = uiState.bankNiftyPrice,
                            change = uiState.bankNiftyChange,
                            isPositive = uiState.bankNiftyIsPositive
                        )
                    }
                    item {
                        GrowwIndexCard(
                            title = "FIN NIFTY",
                            price = uiState.finNiftyPrice,
                            change = uiState.finNiftyChange,
                            isPositive = uiState.finNiftyIsPositive
                        )
                    }
                    item {
                        GrowwIndexCard(
                            title = "INDIA VIX",
                            price = uiState.vixPrice,
                            change = uiState.vixChange,
                            isPositive = uiState.vixIsPositive
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── AI Market Pulse Card ──────────────────────────────────
            if (uiState.aiPulseInsight != "N/A") {
                item {
                    AIMarketPulseCard(
                        confidence = uiState.aiPulseConfidence,
                        insight = uiState.aiPulseInsight,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            navController.navigate(Screen.DigitalTwin.route)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }

            // ── AI Tools Grid ─────────────────────────────────────────
            item {
                SectionLabel(label = "AI PRODUCTS")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PremiumToolCard(
                        icon = Icons.Default.CameraAlt,
                        label = "AI Lens",
                        sublabel = "OCR Scan",
                        accentColor = MintAccent,
                        modifier = Modifier.weight(1f)
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.MarketLens.route)
                    }
                    PremiumToolCard(
                        icon = Icons.Default.Analytics,
                        label = "Market Twin",
                        sublabel = "F&O Sim",
                        accentColor = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f)
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.DigitalTwin.route)
                    }
                    PremiumToolCard(
                        icon = Icons.Default.History,
                        label = "Memory AI",
                        sublabel = "Crisis Match",
                        accentColor = Color(0xFFA855F7),
                        modifier = Modifier.weight(1f)
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.MarketMemory.route)
                    }
                    PremiumToolCard(
                        icon = Icons.Default.AutoGraph,
                        label = "Quant Radar",
                        sublabel = "AI Signals",
                        accentColor = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate(Screen.IntelligenceHub.route)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── AI Conviction Engine Entry ───────────────────────────
            item {
                SectionLabel(
                    label = "AI CONVICTION ENGINE",
                    trailing = {
                        Text(
                            "See All",
                            color = MintAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.AIOpportunities.route)
                            }
                        )
                    }
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                        .clickable { navController.navigate(Screen.AIOpportunities.route) }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MintBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoGraph, null, tint = MintAccent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Today's AI Opportunities", fontWeight = FontWeight.Black, color = TextWhite, fontSize = 14.sp)
                            Text("Discover 5 high-conviction quant signals", color = TextMuted, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = TextMuted)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Smart Watchlist Header ────────────────────────────────
            item {
                SectionLabel(
                    label = "SMART WATCHLIST",
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .scale(pulseScale)
                                    .size(5.dp)
                                    .background(MintAccent.copy(alpha = pulseAlpha), CircleShape)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Live · Realtime Feed", fontSize = 10.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
            }

            // ── Tab Bar with spring indicator ────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardSurface)
                        .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEach { tab ->
                        val isSelected = uiState.selectedTab == tab
                        val tabBg by animateColorAsState(
                            targetValue = if (isSelected) MintGlow else Color.Transparent,
                            animationSpec = spring(stiffness = 400f, dampingRatio = 0.7f),
                            label = "tab_bg_$tab"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) MintAccent else TextGray,
                            animationSpec = tween(200),
                            label = "tab_text_$tab"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tabBg)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.selectTab(tab)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            // ── Column Header ─────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "COMPANY",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        "LTP / VOL / CHNG",
                        fontSize = 9.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            // ── Stock rows ────────────────────────────────────────────
            if (uiState.loading && uiState.displayWatchlist.isEmpty()) {
                items(5) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        ShimmerItem(modifier = Modifier.fillMaxWidth().height(68.dp))
                        Spacer(Modifier.height(2.dp))
                    }
                }
            } else if (uiState.displayWatchlist.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No stocks found for '${uiState.selectedTab}'", color = TextMuted, fontSize = 12.sp)
                    }
                }
            } else {
                itemsIndexed(uiState.displayWatchlist) { index, stock ->
                    GrowwStockCard(
                        stock = stock,
                        modifier = if (index == 0) Modifier.padding(horizontal = 16.dp).clip(
                            RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                        )
                        else if (index == uiState.displayWatchlist.size - 1) Modifier.padding(horizontal = 16.dp).clip(
                            RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
                        )
                        else Modifier.padding(horizontal = 16.dp),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            navController.navigate(Screen.AIAnalysis.route)
                        }
                    )
                    if (index < uiState.displayWatchlist.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 84.dp, end = 16.dp),
                            color = GlassBorder,
                            thickness = 0.5.dp
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ── Premium Top App Bar ───────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PremiumTopBar(
    pulseScale: Float,
    pulseAlpha: Float,
    isLoading: Boolean,
    onProfileClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // QuantSphere glow logo
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(MintGlow, Color.Transparent)
                            )
                        )
                        .border(1.dp, MintAccent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Q", color = MintAccent, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "Welcome back",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        "QuantSphere",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )
                }
            }
        },
        actions = {
            // LIVE pill with animated dot
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MintBg)
                    .border(1.dp, MintAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .scale(pulseScale)
                        .size(5.dp)
                        .background(MintAccent.copy(alpha = pulseAlpha), CircleShape)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "LIVE",
                    fontSize = 10.sp,
                    color = MintAccent,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            // Profile avatar button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .border(1.dp, GlassBorder, CircleShape)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    null,
                    tint = TextGray,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(16.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = PremiumBg)
    )
}

// ── Glass Search Bar ──────────────────────────────────────────────────────────
@Composable
private fun GlassSearchBar(
    modifier: Modifier = Modifier,
    onCameraClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(GlassSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            "Search stocks, news, AI insights...",
            color = TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        // Glowing camera button
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.radialGradient(colors = listOf(MintGlow, MintBg))
                )
                .border(1.dp, MintAccent.copy(0.5f), RoundedCornerShape(8.dp))
                .clickable(onClick = onCameraClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CameraAlt, null, tint = MintAccent, modifier = Modifier.size(16.dp))
        }
    }
}

// ── Section Label Helper ──────────────────────────────────────────────────────
@Composable
private fun SectionLabel(
    label: String,
    trailing: @Composable (RowScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMuted, letterSpacing = 1.sp)
        if (trailing != null) Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

// ── Premium Tool Card ─────────────────────────────────────────────────────────
@Composable
fun PremiumToolCard(
    icon: ImageVector,
    label: String,
    sublabel: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "tool_scale"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glowing icon circle
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentColor.copy(0.3f), accentColor.copy(0.08f))
                    )
                )
                .border(1.dp, accentColor.copy(0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Black, color = TextWhite, maxLines = 1)
        Text(sublabel, fontSize = 9.sp, color = TextMuted, maxLines = 1)
    }
}

// Keep BrokerToolItem for backward compatibility if referenced elsewhere
@Composable
fun BrokerToolItem(
    icon: ImageVector,
    label: String,
    sublabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) = PremiumToolCard(icon, label, sublabel, MintAccent, modifier, onClick)
