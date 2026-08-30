package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.quantspherex.ui.components.ShimmerItem
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIOpportunitiesScreen(
    navController: NavController,
    viewModel: AIOpportunitiesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val tabs = listOf("AI Picks", "Buy", "Hold", "Watch")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "AI OPPORTUNITIES",
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadOpportunities() }) {
                        Icon(Icons.Default.AutoGraph, null, tint = MintAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PremiumBg)
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = PremiumBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Tab Switcher ─────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { tab ->
                    val isSelected = uiState.selectedFilter == tab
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
                                viewModel.setFilter(tab)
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

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                if (uiState.isLoading) {
                    item { OpportunityShimmer() }
                } else {
                    // ── HERO CARD (Top Pick) ──────────────────────────
                    if (uiState.topPick != null && uiState.selectedFilter == "AI Picks") {
                        item {
                            var heroVisible by remember { mutableStateOf(false) }
                            LaunchedEffect(Unit) { heroVisible = true }
                            AnimatedVisibility(
                                visible = heroVisible,
                                enter = scaleIn(initialScale = 0.9f) + fadeIn()
                            ) {
                                OpportunityHero(
                                    opportunity = uiState.topPick!!,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        navController.navigate(Screen.DigitalTwin.createRoute(uiState.topPick!!.symbol, uiState.topPick!!.company))
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "TOP RANKED OPPORTUNITIES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = TextMuted,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp)
                        )
                    }

                    items(uiState.displayOpportunities) { opp ->
                        var visible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { visible = true }
                        AnimatedVisibility(
                            visible = visible,
                            enter = slideInVertically { it / 2 } + fadeIn()
                        ) {
                            OpportunityCard(
                                opportunity = opp,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    navController.navigate(Screen.DigitalTwin.createRoute(opp.symbol, opp.company))
                                }
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OpportunityHero(
    opportunity: AIOpportunity,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    0f to Color(0xFF072418),
                    0.6f to Color(0xFF0A1526),
                    1f to Color(0xFF07111F)
                )
            )
            .border(1.dp, MintGlow, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "TOP QUANT PICK",
                        fontSize = 10.sp,
                        color = MintAccent,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        opportunity.company,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
                Surface(
                    color = MintBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        opportunity.verdict,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = MintAccent,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroMetric("QUANT SCORE", "${opportunity.quantScore}", MintAccent)
                HeroMetric("CONFIDENCE", "${opportunity.confidence}%", Color.White)
                HeroMetric("EXP. MOVE", opportunity.expectedMove, if (opportunity.isPositive) MintAccent else NegativeRed)
            }
            
            Spacer(Modifier.height(20.dp))
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(0.2f))
                    .padding(12.dp)
            ) {
                opportunity.reasoning.forEach { reason ->
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text("•", color = MintAccent, modifier = Modifier.padding(end = 8.dp))
                        Text(reason, color = TextGray, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, color: Color) {
    Column {
        Text(label, fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
private fun OpportunityCard(
    opportunity: AIOpportunity,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.98f else 1f, label = "opp_scale")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(CardSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        opportunity.company,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhite
                    )
                    Text(
                        "${opportunity.symbol} · ${opportunity.price}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                Surface(
                    color = if (opportunity.verdict == "BUY") MintBg else if (opportunity.verdict == "HOLD") Color(0xFFF59E0B).copy(0.15f) else GlassSurface,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        opportunity.verdict,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = if (opportunity.verdict == "BUY") MintAccent else if (opportunity.verdict == "HOLD") Color(0xFFF59E0B) else TextGray,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SmallMetric("Score", "${opportunity.quantScore}", MintAccent)
                SmallMetric("Conf", "${opportunity.confidence}%", Color.White)
                SmallMetric("Match", "${opportunity.historicalMatch}%", Color.White)
                SmallMetric("Move", opportunity.expectedMove, if (opportunity.isPositive) MintAccent else NegativeRed)
            }

            Spacer(Modifier.height(14.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                opportunity.reasoning.take(2).forEach { reason ->
                    Row {
                        Box(modifier = Modifier.padding(top = 6.dp).size(4.dp).background(MintAccent, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(reason, color = TextGray, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallMetric(label: String, value: String, color: Color) {
    Column {
        Text(label, fontSize = 8.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
private fun OpportunityShimmer() {
    Column(modifier = Modifier.padding(16.dp)) {
        ShimmerItem(modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(24.dp)))
        Spacer(Modifier.height(24.dp))
        repeat(3) {
            ShimmerItem(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(20.dp)))
            Spacer(Modifier.height(12.dp))
        }
    }
}
