package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.GameMode
import com.example.ui.theme.BossRed
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.GrassGreen
import com.example.ui.theme.PrankOrange

@Composable
fun GameModeSelectionDialog(
    onSelectMode: (GameMode) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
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
                    text = "SELECT GAME MODE 🎮",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = CartoonBorderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModeCard(
                    title = "CLASSIC 🥚",
                    subtitle = "20 Eggs. Highest score wins!",
                    badgeColor = EggYellowPrimary,
                    testTag = "mode_classic",
                    onClick = { onSelectMode(GameMode.CLASSIC) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ModeCard(
                    title = "TIME ATTACK ⏱️",
                    subtitle = "60 Seconds countdown! Throw fast!",
                    badgeColor = PrankOrange,
                    testTag = "mode_time_attack",
                    onClick = { onSelectMode(GameMode.TIME_ATTACK) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ModeCard(
                    title = "ENDLESS ♾️",
                    subtitle = "3 Misses & game over. Survival run!",
                    badgeColor = GrassGreen,
                    testTag = "mode_endless",
                    onClick = { onSelectMode(GameMode.ENDLESS) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ModeCard(
                    title = "BOSS MODE 😂👑",
                    subtitle = "FINAL BOSS: Friend's target is tiny & super fast!",
                    badgeColor = BossRed,
                    textColor = Color.White,
                    testTag = "mode_boss",
                    onClick = { onSelectMode(GameMode.BOSS_MODE) }
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    badgeColor: Color,
    textColor: Color = Color.Black,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(badgeColor, RoundedCornerShape(16.dp))
            .border(3.dp, CartoonBorderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (textColor == Color.White) Color.White.copy(alpha = 0.9f) else Color.DarkGray
            )
        }
    }
}
