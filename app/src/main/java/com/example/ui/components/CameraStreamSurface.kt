package com.example.ui.components

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.model.CameraMode

@Composable
fun CameraStreamSurface(
    cameraMode: CameraMode,
    isCameraFront: Boolean,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraError by remember { mutableStateOf(false) }

    when {
        cameraMode == CameraMode.CAMERA_OFF -> {
            CameraOffPlaceholder(modifier = modifier)
        }
        cameraMode == CameraMode.VIRTUAL_STUDIO || hasCameraError -> {
            VirtualStudioBackground(modifier = modifier)
        }
        else -> {
            // CameraX Live Preview with fallback to Virtual Studio on permission denial or emulator without camera
            Box(modifier = modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        try {
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    val cameraSelector = if (isCameraFront) {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    }
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview
                                    )
                                } catch (e: Exception) {
                                    hasCameraError = true
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                        } catch (e: Exception) {
                            hasCameraError = true
                        }
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle studio vignette overlay for broadcast atmosphere
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.75f)
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun VirtualStudioBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "studioLights")
    val glowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2B1758),
                        Color(0xFF140C2E),
                        Color(0xFF090616)
                    ),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Ambient neon studio light beams
        Box(
            modifier = Modifier
                .size(340.dp)
                .blur(80.dp)
                .background(
                    Brush.sweepGradient(
                        listOf(
                            Color(0xFFFF2A85).copy(alpha = 0.25f),
                            Color(0xFF00E5FF).copy(alpha = 0.25f),
                            Color(0xFF7C4DFF).copy(alpha = 0.35f),
                            Color(0xFFFF2A85).copy(alpha = 0.25f)
                        )
                    ),
                    CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(Color(0xFF22174A), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🎙️",
                    fontSize = 46.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Virtual Studio Mode",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 17.sp
            )
            Text(
                text = "AI audience is listening to your broadcast",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun CameraOffPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0A1C)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.VideocamOff,
                contentDescription = "Camera Off",
                tint = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Camera is Turned Off",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 15.sp
            )
            Text(
                text = "Audio & Simulated chat remain active",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 12.sp
            )
        }
    }
}
