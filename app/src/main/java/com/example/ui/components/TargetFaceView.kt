package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.EggSplat
import com.example.ui.theme.BossRed
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.PrankOrange
import java.io.File

@Composable
fun TargetFaceView(
    friendFacePath: String?,
    targetSizeDp: Dp,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    splats: List<EggSplat> = emptyList(),
    modifier: Modifier = Modifier
) {
    val animatedScaleX by animateFloatAsState(targetValue = scaleX, label = "scaleX")
    val animatedScaleY by animateFloatAsState(targetValue = scaleY, label = "scaleY")

    Box(
        modifier = modifier
            .size(targetSizeDp)
            .scale(animatedScaleX, animatedScaleY),
        contentAlignment = Alignment.Center
    ) {
        // Outer Cartoon Target Ring Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.minDimension / 2f

            // Red Outer Bullseye Ring
            drawCircle(
                color = BossRed,
                radius = radius,
                center = center
            )
            drawCircle(
                color = CartoonBorderColor,
                radius = radius,
                center = center,
                style = Stroke(width = 8f)
            )

            // Yellow Middle Ring
            drawCircle(
                color = Color(0xFFFFD54F),
                radius = radius * 0.85f,
                center = center
            )

            // White Inner Target Base
            drawCircle(
                color = Color.White,
                radius = radius * 0.72f,
                center = center
            )

            // Crosshair Lines
            val lineStroke = Stroke(width = 6f)
            drawLine(
                color = CartoonBorderColor,
                start = androidx.compose.ui.geometry.Offset(center.x, 0f),
                end = androidx.compose.ui.geometry.Offset(center.x, size.height),
                strokeWidth = 6f
            )
            drawLine(
                color = CartoonBorderColor,
                start = androidx.compose.ui.geometry.Offset(0f, center.y),
                end = androidx.compose.ui.geometry.Offset(size.width, center.y),
                strokeWidth = 6f
            )
        }

        // Friend Face Inner Circle Portrait
        Box(
            modifier = Modifier
                .size(targetSizeDp * 0.68f)
                .clip(CircleShape)
                .background(Color.LightGray)
                .border(3.dp, CartoonBorderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val context = LocalContext.current
            if (!friendFacePath.isNullOrEmpty() && File(friendFacePath).exists()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(friendFacePath))
                        .crossfade(true)
                        .build(),
                    contentDescription = "Target Friend Face",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Default friend face asset generated for the app
                Image(
                    painter = painterResource(id = R.drawable.default_friend_face),
                    contentDescription = "Default Target Friend Face",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Egg Splats overlay on the face
        splats.forEach { splat ->
            val offsetX = (splat.relX * targetSizeDp.value).dp
            val offsetY = (splat.relY * targetSizeDp.value).dp

            Box(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(splat.sizeDp.dp)
                    .rotate(splat.rotation),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Cartoon Yolk Splat Splash Path
                    val path = Path().apply {
                        moveTo(w * 0.5f, h * 0.1f)
                        cubicTo(w * 0.8f, h * 0.05f, w * 0.95f, h * 0.3f, w * 0.85f, h * 0.5f)
                        cubicTo(w * 1.0f, h * 0.7f, w * 0.75f, h * 0.95f, w * 0.5f, h * 0.85f)
                        cubicTo(w * 0.25f, h * 0.95f, w * 0.05f, h * 0.7f, w * 0.15f, h * 0.5f)
                        cubicTo(w * 0.05f, h * 0.3f, w * 0.2f, h * 0.05f, w * 0.5f, h * 0.1f)
                        close()
                    }

                    // Yolk outer splat
                    drawPath(path = path, color = Color(0xFFFFC107))

                    // Yolk glossy center
                    drawCircle(
                        color = Color(0xFFFF9800),
                        radius = w * 0.22f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.45f, h * 0.45f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.8f),
                        radius = w * 0.08f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.38f)
                    )
                }
            }
        }
    }
}
