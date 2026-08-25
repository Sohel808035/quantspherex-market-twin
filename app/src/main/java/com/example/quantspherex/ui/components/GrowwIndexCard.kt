package com.example.quantspherex.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantspherex.ui.theme.*
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.entryModelOf

@Composable
fun GrowwIndexCard(
    title: String,
    price: String,
    change: String,
    isPositive: Boolean,
    chartData: List<Float> = emptyList(),
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val accentColor = if (isPositive) MintAccent else NegativeRed
    val accentBg    = if (isPositive) MintBg    else NegativeBg

    val chartModel = remember(chartData, isPositive) {
        when {
            chartData.isNotEmpty() -> entryModelOf(*chartData.toTypedArray())
            isPositive -> entryModelOf(1f, 1.2f, 1.1f, 1.4f, 1.3f, 1.6f, 1.8f)
            else       -> entryModelOf(1.8f, 1.6f, 1.5f, 1.3f, 1.4f, 1.1f, 1f)
        }
    }

    // Press-scale feedback
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.7f),
        label = "index_scale"
    )

    Box(
        modifier = modifier
            .width(170.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CardSurface, Color(0xFF07111F))
                )
            )
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ) else Modifier
            )
    ) {
        // Top accent glow line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.1f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Title + Exchange tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    color = TextWhite,
                    fontSize = 12.sp,
                    letterSpacing = 0.5.sp
                )
                Surface(color = GlassSurface, shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = if (title.contains("SENSEX")) "BSE" else "NSE",
                        fontSize = 8.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Large Price
            Text(
                text = price,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                letterSpacing = (-0.5).sp
            )

            Spacer(Modifier.height(5.dp))

            // Change pill (shows point move and % move)
            Surface(color = accentBg, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = change,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Mini sparkline trend chart
            Chart(
                chart = lineChart(),
                model = chartModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )
        }
    }
}
