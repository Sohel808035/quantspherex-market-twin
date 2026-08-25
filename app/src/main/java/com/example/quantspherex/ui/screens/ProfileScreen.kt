package com.example.quantspherex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("ACCOUNT & SETTINGS", fontWeight = FontWeight.Black, color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = { BottomNavigation(navController) },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // ── Profile Hero ────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(GrowwGreenBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Q", color = GrowwGreen, fontWeight = FontWeight.Black, fontSize = 26.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quant Investor", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Spacer(Modifier.height(2.dp))
                    Text("PRO Quantitative Plan", color = GrowwGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Surface(
                    color = GrowwGreenBg,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "ACTIVE",
                        color = GrowwGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = SurfaceBorder)

            // ── API & System Status ─────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text("SYSTEM & API STATUS", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Spacer(Modifier.height(14.dp))

                StatusRow("Market Data Feed API", "Connected · Live Ticker", true)
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))
                StatusRow("Google Gemini 2.5 Flash", "Active · API Configured", true)
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))
                StatusRow("ML Kit Text Recognition", "On-Device · Ready", true)
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 10.dp))
                StatusRow("CameraX OCR Engine", "Active · Camera Granted", true)
            }

            HorizontalDivider(color = SurfaceBorder)

            // ── Settings List ───────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
            ) {
                Text(
                    "PREFERENCES",
                    fontSize = 11.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )

                SettingsRow(Icons.Default.Notifications, "Alerts & Push Notifications")
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp)
                SettingsRow(Icons.Default.Lock, "Security & App Lock")
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp)
                SettingsRow(Icons.Default.Settings, "AI Model Preferences")
                HorizontalDivider(color = SurfaceBorder, thickness = 0.5.dp)
                SettingsRow(Icons.Default.Info, "About QuantSphereX v1.0")
                HorizontalDivider(color = SurfaceBorder)
                SettingsRow(Icons.AutoMirrored.Filled.ExitToApp, "Sign Out", GrowwRed)
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun StatusRow(label: String, status: String, isActive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(5.dp).background(if (isActive) GrowwGreen else GrowwRed, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(status, color = if (isActive) GrowwGreen else GrowwRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsRow(icon: ImageVector, title: String, textColor: Color = Color.White) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (textColor == GrowwRed) GrowwRed else GrowwGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, color = textColor, fontWeight = FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextMuted, modifier = Modifier.size(20.dp))
    }
}

// Keep SettingsItem for compatibility
@Composable
fun SettingsItem(icon: ImageVector, title: String, textColor: Color = Color.White) = SettingsRow(icon, title, textColor)
