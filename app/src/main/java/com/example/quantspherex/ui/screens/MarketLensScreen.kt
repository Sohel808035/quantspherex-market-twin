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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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

    // Pass data to destination via Singleton Repository (The bridge is handled in ViewModel)
    LaunchedEffect(uiState.extractedText) {
        if (uiState.extractedText.isNotBlank()) {
            navController.navigate(Screen.AIAnalysis.route)
            viewModel.clearState()
        }
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(navController)
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Color.Black)
        ) {
            if (permissionState.status.isGranted) {
                CameraPreview(cameraController)
                ScanningFrameOverlay()
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Camera Permission Required", color = Color.White)
                }
            }

            TopLensBar(
                onBack = { navController.popBackStack() },
                onFlash = { 
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val isTorchOn = cameraController.torchState.value == TorchState.ON
                    cameraController.enableTorch(!isTorchOn)
                },
                onGallery = { galleryLauncher.launch("image/*") }
            )

            if (uiState.isLoading) {
                ProcessingOverlay()
            }

            BottomLensControls(
                onCapture = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    captureImage(context, cameraController) { uri ->
                        viewModel.processImage(uri, context)
                    }
                },
                onGallery = { galleryLauncher.launch("image/*") }
            )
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
fun TopLensBar(onBack: () -> Unit, onFlash: () -> Unit, onGallery: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        Surface(
            color = Primary.copy(alpha = 0.2f),
            shape = CircleShape,
            modifier = Modifier.border(1.dp, Primary.copy(alpha = 0.4f), CircleShape)
        ) {
            Text(
                "INTELLIGENCE LENS",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Primary,
                letterSpacing = 2.sp
            )
        }

        Row {
            IconButton(
                onClick = onFlash,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.FlashOn, contentDescription = "Flash", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onGallery,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Collections, contentDescription = "Gallery", tint = Color.White)
            }
        }
    }
}

@Composable
fun ScanningFrameOverlay() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val infiniteTransition = rememberInfiniteTransition(label = "scanning")
        val lineOffset by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "lineOffset"
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(width = 280.dp, height = 200.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val yOffset = maxHeight * lineOffset
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .offset(y = yOffset)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Primary, Color.Transparent)
                                )
                            )
                            .border(1.dp, Primary.copy(alpha = 0.5f))
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "FRAME FINANCIAL DATA",
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun BottomLensControls(onCapture: () -> Unit, onGallery: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 40.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 60.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onGallery,
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(4.dp, Color.White, CircleShape)
                    .padding(6.dp)
            ) {
                Button(
                    onClick = onCapture,
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Capture", tint = Color.Black, modifier = Modifier.size(32.dp))
                }
            }

            IconButton(
                onClick = { /* Help */ },
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.QuestionMark, contentDescription = "Help", tint = Color.White)
            }
        }
    }
}

@Composable
fun ProcessingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Primary, strokeWidth = 4.dp, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(24.dp))
            val infiniteTransition = rememberInfiniteTransition(label = "processing")
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "alpha"
            )
            Text(
                "RETRIEVING MARKET MEMORY...",
                color = Primary,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 2.sp,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}
