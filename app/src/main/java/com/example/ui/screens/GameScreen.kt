package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.GameMode
import com.example.ui.GameViewModel
import com.example.ui.components.CartoonButton
import com.example.ui.components.MinecraftBackground
import com.example.ui.components.TargetFaceView
import com.example.ui.theme.BossRed
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.PrankOrange

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onChangeTarget: () -> Unit,
    onHome: () -> Unit
) {
    val mode by viewModel.gameMode.collectAsState()
    val score by viewModel.score.collectAsState()
    val highScore by viewModel.highScore.collectAsState()
    val combo by viewModel.combo.collectAsState()
    val level by viewModel.level.collectAsState()
    val remainingEggs by viewModel.remainingEggs.collectAsState()
    val remainingTimeSeconds by viewModel.remainingTimeSeconds.collectAsState()
    val lives by viewModel.lives.collectAsState()
    val isPaused by viewModel.isPaused.collectAsState()
    val isGameOver by viewModel.isGameOver.collectAsState()
    val isBossShowing by viewModel.isBossAnnouncementShowing.collectAsState()
    val friendFacePath by viewModel.friendFacePath.collectAsState()

    val targetX by viewModel.targetX.collectAsState()
    val targetY by viewModel.targetY.collectAsState()
    val targetSizeDp by viewModel.targetSizeDp.collectAsState()
    val targetScaleX by viewModel.targetScaleX.collectAsState()
    val targetScaleY by viewModel.targetScaleY.collectAsState()
    val shakeOffset by viewModel.shakeOffset.collectAsState()

    val flyingEggs by viewModel.flyingEggs.collectAsState()
    val splats by viewModel.splats.collectAsState()
    val particles by viewModel.particles.collectAsState()
    val floatingMessages by viewModel.floatingMessages.collectAsState()

    val interactionSource = remember { MutableInteractionSource() }

    MinecraftBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shakeOffset.first.dp, y = shakeOffset.second.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        // Tap screen anywhere to throw egg toward target
                        viewModel.throwEgg()
                    }
                )
        ) {
            val screenW = maxWidth
            val screenH = maxHeight

            // 0. Target Rail (Dashed Line)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.Center)
            ) {
                drawRect(
                    color = CartoonBorderColor.copy(alpha = 0.25f)
                )
            }

            // 1. Moving Target Face
            Box(
                modifier = Modifier
                    .offset(
                        x = screenW * targetX - (targetSizeDp.dp / 2),
                        y = screenH * targetY - (targetSizeDp.dp / 2)
                    )
            ) {
                TargetFaceView(
                    friendFacePath = friendFacePath,
                    targetSizeDp = targetSizeDp.dp,
                    scaleX = targetScaleX,
                    scaleY = targetScaleY,
                    splats = splats
                )
            }

            // 2. Flying Eggs
            flyingEggs.forEach { egg ->
                Box(
                    modifier = Modifier
                        .offset(
                            x = screenW * egg.currentX - 18.dp,
                            y = screenH * egg.currentY - 24.dp
                        )
                        .size(36.dp, 48.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Egg shape
                        val path = Path().apply {
                            moveTo(w * 0.5f, 0f)
                            cubicTo(w * 0.95f, h * 0.35f, w * 0.95f, h * 0.85f, w * 0.5f, h)
                            cubicTo(w * 0.05f, h * 0.85f, w * 0.05f, h * 0.35f, w * 0.5f, 0f)
                            close()
                        }
                        drawPath(path = path, color = Color(0xFFFFF9C4))
                        drawPath(
                            path = path,
                            color = CartoonBorderColor,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                        )
                    }
                }
            }

            // 3. Particles Burst
            particles.forEach { p ->
                Box(
                    modifier = Modifier
                        .offset(
                            x = screenW * p.x - (p.sizeDp.dp / 2),
                            y = screenH * p.y - (p.sizeDp.dp / 2)
                        )
                        .size(p.sizeDp.dp)
                        .rotate(p.rotation)
                        .background(p.color.copy(alpha = p.alpha), CircleShape)
                )
            }

            // 4. Floating Messages Popups (Brutalist Badge Style)
            floatingMessages.forEach { msg ->
                Box(
                    modifier = Modifier
                        .offset(
                            x = screenW * msg.x - 110.dp,
                            y = screenH * msg.y - 24.dp
                        )
                        .rotate(-6f)
                ) {
                    // Brutalist Badge Drop Shadow
                    Box(
                        modifier = Modifier
                            .offset(x = 3.dp, y = 3.dp)
                            .background(CartoonBorderColor, RoundedCornerShape(12.dp))
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFDE047), RoundedCornerShape(12.dp))
                            .border(2.dp, CartoonBorderColor, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CartoonBorderColor
                        )
                    }
                }
            }

            // 5. Brutalist Top HUD Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp)
            ) {
                // Shadow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .offset(x = 4.dp, y = 4.dp)
                        .background(CartoonBorderColor, RoundedCornerShape(20.dp))
                )

                // Face Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(3.dp, CartoonBorderColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Score
                    Column {
                        Text(
                            text = "SCORE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = com.example.ui.theme.EmeraldDark
                        )
                        Text(
                            text = "$score",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = CartoonBorderColor,
                            modifier = Modifier.testTag("game_score_text")
                        )
                    }

                    // Combo Badge
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = 2.dp, y = 2.dp)
                                .background(CartoonBorderColor, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .background(com.example.ui.theme.AmberAccent, CircleShape)
                                .border(2.dp, CartoonBorderColor, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "COMBO x${if (combo < 3) 1 else if (combo < 5) 2 else if (combo < 10) 3 else 5} 🔥",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CartoonBorderColor
                            )
                        }
                    }

                    // Mode Specific Stat
                    Column(horizontalAlignment = Alignment.End) {
                        when (mode) {
                            GameMode.CLASSIC -> {
                                Text(
                                    text = "EGGS LEFT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "🥚 $remainingEggs",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CartoonBorderColor
                                )
                            }
                            GameMode.TIME_ATTACK -> {
                                Text(
                                    text = "TIME LEFT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BossRed
                                )
                                Text(
                                    text = "⏱️ ${remainingTimeSeconds}s",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BossRed
                                )
                            }
                            GameMode.ENDLESS -> {
                                Text(
                                    text = "LIVES",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BossRed
                                )
                                Text(
                                    text = "❤️".repeat(lives.coerceAtLeast(0)),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            GameMode.BOSS_MODE -> {
                                Text(
                                    text = "TIME LEFT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BossRed
                                )
                                Text(
                                    text = "⏱️ ${remainingTimeSeconds}s",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BossRed
                                )
                            }
                        }
                    }

                    // Pause Button
                    IconButton(
                        onClick = { viewModel.togglePause() },
                        modifier = Modifier.testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Pause",
                            tint = CartoonBorderColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // 6. Bottom Control Deck (Brutalist Deck)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.White,
                            RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
                        )
                        .border(
                            3.dp,
                            CartoonBorderColor,
                            RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // MASSIVE THROW BUTTON (Brutalist Emerald Green)
                        CartoonButton(
                            text = "🥚  THROW EGG!  🥚",
                            onClick = { viewModel.throwEgg() },
                            backgroundColor = com.example.ui.theme.EmeraldGreen,
                            textColor = Color.White,
                            testTag = "throw_egg_button",
                            height = 64.dp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mode Indicator Badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                .border(1.5.dp, CartoonBorderColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "MODE: ${mode.name.replace("_", " ")} 😂",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = com.example.ui.theme.IndigoPrimary
                            )
                        }
                    }
                }
            }

            // 7. Boss Mode Entrance Announcement Overlay
            if (isBossShowing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .padding(24.dp)
                            .border(4.dp, BossRed, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = BossRed)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "FINAL BOSS: YOUR FRIEND 😂👑",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Target is tiny, fast & unpredictable!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Yellow
                            )
                        }
                    }
                }
            }

            // 8. Pause Overlay Dialog
            if (isPaused) {
                Dialog(onDismissRequest = { viewModel.togglePause() }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(4.dp, CartoonBorderColor, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "GAME PAUSED ⏸️",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = CartoonBorderColor
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            CartoonButton(
                                text = "RESUME ▶️",
                                onClick = { viewModel.togglePause() },
                                backgroundColor = EggYellowPrimary,
                                testTag = "resume_button"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            CartoonButton(
                                text = "RESTART 🔄",
                                onClick = { viewModel.startGame(mode) },
                                backgroundColor = PrankOrange,
                                textColor = Color.White,
                                testTag = "restart_button"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            CartoonButton(
                                text = "QUIT TO HOME 🏠",
                                onClick = onHome,
                                backgroundColor = Color.LightGray,
                                testTag = "quit_button"
                            )
                        }
                    }
                }
            }

            // 9. Game Over Dialog Overlay
            if (isGameOver) {
                GameOverDialog(
                    score = score,
                    highScore = highScore,
                    friendFacePath = friendFacePath,
                    splats = splats,
                    onPlayAgain = { viewModel.startGame(mode) },
                    onChangeTarget = onChangeTarget,
                    onHome = onHome
                )
            }
        }
    }
}
