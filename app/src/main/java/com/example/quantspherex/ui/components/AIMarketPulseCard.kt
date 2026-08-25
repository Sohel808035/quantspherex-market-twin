package com.example.quantspherex.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quantspherex.ui.theme.*

/**
 * AI Market Pulse Hero Card — gradient background, animated confidence ring,
 * institutional market insight, and CTA to Digital Twin.
 */
@Composable
fun AIMarketPulseCard(
    confidence: Int = 78,
    insight: String = "Institutional inflows accelerating. Banking & IT sectors showing strong momentum with FII net buying.",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animated confidence ring: 0 → target over 1.2s
    var started by remember { mutableStateOf(false) }
    val animatedConf by animateFloatAsState(
        targetValue = if (started) confidence / 100f else 0f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 400, easing = FastOutSlowInEasing),
        label = "conf_ring"
    )
    LaunchedEffect(Unit) { started = true }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    0f to Color(0xFF0A2040),
                    0.6f to Color(0xFF071A2E),
                    1f to Color(0xFF07111F)
                )
            )
            .border(1.dp, MintGlow, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            // ── Confidence Ring ─────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(76.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = GlassSurface,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx())
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(MintAccent.copy(alpha = 0.5f), MintAccent)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedConf.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(animatedConf * 100).toInt()}%",
                        fontWeight = FontWeight.Black,
                        color = TextWhite,
                        fontSize = 15.sp
                    )
                    Text("AI", fontSize = 8.sp, color = MintAccent, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }

            Spacer(Modifier.width(16.dp))

            // ── Insight content ─────────────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoGraph, null, tint = MintAccent, modifier = Modifier.size(11.dp))
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        "AI MARKET PULSE",
                        fontSize = 10.sp,
                        color = MintAccent,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.height(7.dp))

                Text(
                    text = insight,
                    fontSize = 12.sp,
                    color = TextGray,
                    lineHeight = 17.sp
                )

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Open Digital Twin",
                        fontSize = 12.sp,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        Icons.Default.ChevronRight,
                        null,
                        tint = MintAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
