package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.EggSplat
import com.example.ui.components.CartoonButton
import com.example.ui.components.TargetFaceView
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.PrankOrange

@Composable
fun GameOverDialog(
    score: Int,
    highScore: Int,
    friendFacePath: String?,
    splats: List<EggSplat>,
    onPlayAgain: () -> Unit,
    onChangeTarget: () -> Unit,
    onHome: () -> Unit
) {
    val isNewBest = score > 0 && score >= highScore

    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, CartoonBorderColor, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GAME OVER 😂🥚",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = CartoonBorderColor
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Friend Face Target with Splats
                TargetFaceView(
                    friendFacePath = friendFacePath,
                    targetSizeDp = 120.dp,
                    splats = splats
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scores Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF8E1), RoundedCornerShape(16.dp))
                        .border(2.dp, CartoonBorderColor, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "FINAL SCORE: $score",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = PrankOrange
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isNewBest) "🎉 NEW BEST SCORE! $score 🎉" else "BEST SCORE: $highScore",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNewBest) GrassGreen else Color.DarkGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CartoonButton(
                    text = "PLAY AGAIN 🔄",
                    onClick = onPlayAgain,
                    backgroundColor = GrassGreen,
                    textColor = Color.White,
                    testTag = "game_over_play_again"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CartoonButton(
                    text = "CHANGE TARGET 📸",
                    onClick = onChangeTarget,
                    backgroundColor = EggYellowPrimary,
                    testTag = "game_over_change_target"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CartoonButton(
                    text = "HOME 🏠",
                    onClick = onHome,
                    backgroundColor = Color.LightGray,
                    testTag = "game_over_home"
                )
            }
        }
    }
}
