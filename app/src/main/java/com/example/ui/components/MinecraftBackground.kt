package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.SkyBlueBackground

@Composable
fun MinecraftBackground(
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cloudMove")
    val cloudOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloudOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4FC3F7),
                        SkyBlueBackground,
                        Color(0xFFE1F5FE)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Floating Cartoon Clouds
            val cloudColor = Color.White.copy(alpha = 0.85f)

            fun drawCloud(startX: Float, startY: Float, scale: Float) {
                val cx = (startX + cloudOffset) % (w + 300f) - 150f
                val r = 35f * scale
                drawCircle(cloudColor, r * 1.2f, androidx.compose.ui.geometry.Offset(cx, startY))
                drawCircle(cloudColor, r * 1.5f, androidx.compose.ui.geometry.Offset(cx + r, startY - r * 0.4f))
                drawCircle(cloudColor, r * 1.2f, androidx.compose.ui.geometry.Offset(cx + r * 2f, startY))
                drawCircle(cloudColor, r, androidx.compose.ui.geometry.Offset(cx - r * 0.8f, startY))
            }

            drawCloud(100f, h * 0.12f, 1.2f)
            drawCloud(500f, h * 0.22f, 0.9f)
            drawCloud(800f, h * 0.08f, 1.4f)

            // Cartoon/Minecraft Grass Hills at bottom
            val hillPath1 = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.25f, h * 0.78f, w * 0.5f, h * 0.85f, w * 0.75f, h * 0.80f)
                cubicTo(w * 0.9f, h * 0.78f, w, h * 0.82f, w, h * 0.82f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = hillPath1, color = Color(0xFF388E3C))

            val hillPath2 = Path().apply {
                moveTo(0f, h * 0.86f)
                cubicTo(w * 0.3f, h * 0.90f, w * 0.6f, h * 0.84f, w, h * 0.88f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = hillPath2, color = GrassGreen)
        }

        content()
    }
}
