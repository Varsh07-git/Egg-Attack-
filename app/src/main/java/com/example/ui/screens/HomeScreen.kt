package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.ui.components.CartoonButton
import com.example.ui.components.MinecraftBackground
import com.example.ui.components.TargetFaceView
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.PrankOrange

@Composable
fun HomeScreen(
    friendFacePath: String?,
    onPlayClicked: () -> Unit,
    onHowToPlayClicked: () -> Unit,
    onChangeFaceClicked: () -> Unit,
    onSettingsClicked: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "titleBounce")
    val titleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "titleScale"
    )

    MinecraftBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title Header Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(titleScale)
                    .padding(top = 16.dp)
            ) {
                Box {
                    // Shadow
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = 4.dp)
                            .background(CartoonBorderColor, RoundedCornerShape(20.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(text = "EGG ATTACK 🥚😂", fontSize = 28.sp, color = Color.Transparent)
                    }
                    Box(
                        modifier = Modifier
                            .background(EggYellowPrimary, RoundedCornerShape(20.dp))
                            .border(3.5.dp, CartoonBorderColor, RoundedCornerShape(20.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "EGG ATTACK 🥚😂",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = CartoonBorderColor,
                            modifier = Modifier.testTag("app_title_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .border(1.5.dp, CartoonBorderColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "THE ULTIMATE FRIEND PRANK GAME!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = CartoonBorderColor
                    )
                }
            }

            // Target Friend Face Preview Card
            Box {
                // Shadow Box
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = 4.dp)
                        .background(CartoonBorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "YOUR TARGET 🎯", fontSize = 14.sp, color = Color.Transparent)
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.size(130.dp))
                    }
                }

                // Main Card
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(24.dp))
                        .border(3.5.dp, CartoonBorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "YOUR TARGET 🎯",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = PrankOrange
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        TargetFaceView(
                            friendFacePath = friendFacePath,
                            targetSizeDp = 130.dp
                        )
                    }
                }
            }

            // Navigation Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CartoonButton(
                    text = "PLAY 🎮",
                    onClick = onPlayClicked,
                    backgroundColor = GrassGreen,
                    textColor = Color.White,
                    testTag = "home_play_button",
                    height = 60.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonButton(
                    text = "HOW TO PLAY ❓",
                    onClick = onHowToPlayClicked,
                    backgroundColor = EggYellowPrimary,
                    testTag = "home_how_to_play_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonButton(
                    text = "CHANGE FRIEND FACE 📸",
                    onClick = onChangeFaceClicked,
                    backgroundColor = PrankOrange,
                    textColor = Color.White,
                    testTag = "home_change_face_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonButton(
                    text = "SETTINGS ⚙️",
                    onClick = onSettingsClicked,
                    backgroundColor = Color.White,
                    testTag = "home_settings_button"
                )
            }
        }
    }
}
