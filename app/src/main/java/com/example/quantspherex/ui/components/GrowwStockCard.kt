package com.example.quantspherex.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantspherex.ui.screens.WatchlistData
import com.example.quantspherex.ui.theme.*
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

@Composable
fun GrowwStockCard(
    stock: WatchlistData,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val accentColor = if (stock.isPositive) MintAccent else NegativeRed

    val sparklineModel = remember(stock.symbol, stock.isPositive) {
        if (stock.isPositive) entryModelOf(1f, 1.2f, 1.1f, 1.5f, 1.3f, 1.7f)
        else entryModelOf(1.7f, 1.5f, 1.6f, 1.2f, 1.3f, 1f)
    }

    val avatarColor = remember(stock.symbol) {
        val hash = stock.symbol.hashCode()
        when (kotlin.math.abs(hash) % 6) {
            0 -> Color(0xFF19E6B3)
            1 -> Color(0xFF3B82F6)
            2 -> Color(0xFFA855F7)
            3 -> Color(0xFFF59E0B)
            4 -> Color(0xFFEC4899)
            else -> Color(0xFF22D3EE)
        }
    }

    // Volume display (deterministic mock based on symbol)
    val volume = remember(stock.symbol) {
        val hash = kotlin.math.abs(stock.symbol.hashCode())
        val vol = (hash % 9_000_000L) + 1_000_000L
        when {
            vol >= 1_000_000 -> "${vol / 1_000_000}.${(vol % 1_000_000) / 100_000}M"
            else -> "${vol / 1_000}K"
        }
    }

    // Press scale feedback
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = 600f, dampingRatio = 0.7f),
        label = "stock_scale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .background(CardSurface)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ) else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Company initial avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(avatarColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stock.symbol.take(1),
                color = avatarColor,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        // Ticker + name + NSE + volume
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stock.symbol,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(5.dp))
                Surface(color = GlassSurface, shape = RoundedCornerShape(3.dp)) {
                    Text(
                        text = "NSE",
                        fontSize = 8.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = stock.name,
                color = TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Vol: $volume",
                fontSize = 9.sp,
                color = TextMuted.copy(alpha = 0.5f)
            )
        }

        // Mini sparkline
        Chart(
            chart = lineChart(),
            model = sparklineModel,
            modifier = Modifier.width(40.dp).height(22.dp)
        )

        Spacer(Modifier.width(12.dp))

        // Price + change
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stock.price,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = stock.change,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
