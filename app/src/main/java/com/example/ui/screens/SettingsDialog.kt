package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.CartoonButton
import com.example.ui.theme.BossRed
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.PrankOrange

@Composable
fun SettingsDialog(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    vibrationEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onChangeFace: () -> Unit,
    onResetScores: () -> Unit,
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
                    text = "SETTINGS ⚙️",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = CartoonBorderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Setting Item: Sound
                SettingToggleRow(
                    label = "Sound Effects 🔊",
                    checked = soundEnabled,
                    onCheckedChange = onToggleSound
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Setting Item: Music
                SettingToggleRow(
                    label = "Background Music 🎵",
                    checked = musicEnabled,
                    onCheckedChange = onToggleMusic
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Setting Item: Vibration
                SettingToggleRow(
                    label = "Vibration 📳",
                    checked = vibrationEnabled,
                    onCheckedChange = onToggleVibration
                )

                Spacer(modifier = Modifier.height(16.dp))

                CartoonButton(
                    text = "CHANGE FRIEND FACE 📸",
                    onClick = {
                        onDismiss()
                        onChangeFace()
                    },
                    backgroundColor = EggYellowPrimary,
                    testTag = "settings_change_face"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CartoonButton(
                    text = "RESET HIGH SCORES 💥",
                    onClick = onResetScores,
                    backgroundColor = BossRed,
                    textColor = Color.White,
                    testTag = "settings_reset_scores"
                )

                Spacer(modifier = Modifier.height(10.dp))

                CartoonButton(
                    text = "CLOSE ✖️",
                    onClick = onDismiss,
                    backgroundColor = Color.LightGray,
                    testTag = "settings_close"
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = CartoonBorderColor
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrankOrange,
                uncheckedThumbColor = Color.DarkGray,
                uncheckedTrackColor = Color.LightGray
            )
        )
    }
}
