package com.example.quantspherex.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.quantspherex.ui.navigation.BottomNavigation
import com.example.quantspherex.ui.navigation.Screen
import com.example.quantspherex.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MarketLensScreen(
    navController: NavController,
    viewModel: MarketLensViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)
    
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(LifecycleCameraController.IMAGE_CAPTURE)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { 
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.processImage(it, context) 
        }
    }

    LaunchedEffect(Unit) {
        if (!permissionState.status.isGranted) {
            permissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(uiState.isAnalysisComplete) {
        if (uiState.isAnalysisComplete) {
            navController.navigate(Screen.IntelligenceHub.route)
            viewModel.clearState()
        }
    }

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            BottomNavigation(navController)
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        ) {
            if (permissionState.status.isGranted) {
                CameraPreview(cameraController)
                
                // AMOLED Overlay
                Box(modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(0.4f), Color.Transparent, Color.Black.copy(0.6f))
                    )
                ))

                ScanningFrameOverlay()
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Camera Permission Required", color = Color.White)
                }
            }

            // Minimal Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.Black.copy(0.3f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                
                Text(
                    "MARKET LENS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = Primary,
                    letterSpacing = 2.sp
                )

                IconButton(
                    onClick = { 
                        val isTorchOn = cameraController.torchState.value == TorchState.ON
                        cameraController.enableTorch(!isTorchOn)
                    },
                    modifier = Modifier.background(Color.Black.copy(0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = "Flash", tint = Color.White)
                }
            }

            if (uiState.isLoading) {
                ProcessingOverlay()
            }
            
            if (uiState.error != null) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.9f)).padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ErrorOutline, null, tint = Danger, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(uiState.error!!, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = { viewModel.clearState() }, colors = ButtonDefaults.buttonColors(containerColor = Surface)) {
                            Text("RETRY SCAN")
                        }
                    }
                }
            }

            // Minimal Bottom Controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 32.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.size(48.dp).background(Color.White.copy(0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, null, tint = Color.White)
                    }

                    // Premium Capture Button
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .border(2.dp, Color.White.copy(0.5f), CircleShape)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                captureImage(context, cameraController) { uri ->
                                    viewModel.processImage(uri, context)
                                }
                            }
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.Black, modifier = Modifier.size(32.dp))
                    }

                    IconButton(
                        onClick = { /* Help */ },
                        modifier = Modifier.size(48.dp).background(Color.White.copy(0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.QuestionMark, null, tint = Color.White)
                    }
                }
            }
        }
    }
}

private fun captureImage(
    context: Context,
    cameraController: LifecycleCameraController,
    onCaptured: (Uri) -> Unit
) {
    val photoFile = File.createTempFile("market_lens_", ".jpg", context.cacheDir)
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    cameraController.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onCaptured(Uri.fromFile(photoFile))
            }
            override fun onError(exception: ImageCaptureException) {
                Log.e("MarketLens", "Capture failed", exception)
            }
        }
    )
}

@Composable
fun CameraPreview(controller: LifecycleCameraController) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                this.controller = controller
                controller.bindToLifecycle(lifecycleOwner)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun ScanningFrameOverlay() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val infiniteTransition = rememberInfiniteTransition(label = "scanning")
        val lineOffset by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "lineOffset"
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(width = 300.dp, height = 220.dp)
                    .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(14.dp))
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val yOffset = maxHeight * lineOffset
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .offset(y = yOffset)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Primary, Color.Transparent)
                                )
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "ALIGN TEXT WITHIN FRAME",
                color = Color.White.copy(0.6f),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun ProcessingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Primary, strokeWidth = 2.dp, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "DECODING MARKET DATA...",
                color = Primary,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp
            )
        }
    }
}
