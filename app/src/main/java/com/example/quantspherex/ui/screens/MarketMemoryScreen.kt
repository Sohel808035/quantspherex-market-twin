package com.example.quantspherex.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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
import com.example.quantspherex.ui.components.GlassCard
import com.example.quantspherex.ui.components.QuantSphereBottomBar
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketMemoryScreen(
    navController: NavController,
    viewModel: MarketMemoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "MARKET MEMORY", 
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            QuantSphereBottomBar(navController)
        },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Search Bar
            MarketSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { 
                    viewModel.onSearchQueryChange(it) 
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Filter Chips
            FilterChipRow(
                filters = uiState.filters,
                selectedFilter = uiState.selectedFilter,
                onFilterSelect = { 
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.onFilterSelect(it) 
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Timeline
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(uiState.events) { index, event ->
                    var itemVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(100L * index)
                        itemVisible = true
                    }
                    
                    AnimatedVisibility(
                        visible = itemVisible,
                        enter = fadeIn(tween(600)) + 
                                slideInVertically(initialOffsetY = { 50 }, animationSpec = QuantSphereMotion.premiumSpring())
                    ) {
                        MemoryTimelineItem(
                            event = event, 
                            isLast = index == uiState.events.size - 1
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun MarketSearchBar(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        placeholder = { Text("Search historical events...", color = Color.Gray, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Primary) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Surface,
            unfocusedContainerColor = Surface,
            disabledContainerColor = Surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun FilterChipRow(filters: List<String>, selectedFilter: String, onFilterSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters) { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelect(filter) },
                label = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Surface,
                    labelColor = Color.Gray,
                    selectedContainerColor = Primary.copy(alpha = 0.2f),
                    selectedLabelColor = Primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedFilter == filter,
                    borderColor = Color.White.copy(alpha = 0.1f),
                    selectedBorderColor = Primary
                )
            )
        }
    }
}

@Composable
fun MemoryTimelineItem(event: MemoryEventData, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline Connector
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(if (event.isPositive) Success else Danger, CircleShape)
                    .border(3.dp, Background, CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(180.dp) // Adjusted for content height
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(if (event.isPositive) Success else Danger, Color.White.copy(alpha = 0.05f))
                            )
                        )
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Event Card
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = event.year,
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = Primary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${event.similarity}% MATCH",
                                color = Primary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        lineHeight = 20.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("OUTCOME", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 10.sp)
                            Text(text = event.outcome.uppercase(), style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("MOVEMENT", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 10.sp)
                            Text(
                                text = event.movement,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (event.isPositive) Success else Danger,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
