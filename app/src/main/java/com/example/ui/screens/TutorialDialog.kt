package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.CartoonButton
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.PrankOrange

data class TutorialStep(
    val title: String,
    val description: String,
    val iconEmoji: String
)

@Composable
fun TutorialDialog(
    onDismiss: () -> Unit
) {
    val steps = listOf(
        TutorialStep(
            title = "1. Pick your victim 😂",
            description = "Select a funny picture of your friend from your gallery to make them the target!",
            iconEmoji = "📸"
        ),
        TutorialStep(
            title = "2. Tap to throw 🥚",
            description = "Timing is key! Tap anywhere or press the giant THROW button to launch cartoon eggs at the target.",
            iconEmoji = "🎯"
        ),
        TutorialStep(
            title = "3. Make them laugh 😂",
            description = "Score direct hits to trigger hilarious cartoon laughter, screen shake, and mega combo multipliers!",
            iconEmoji = "🤣"
        )
    )

    var currentStepIndex by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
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
                    text = "HOW TO PLAY 🥚😂",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = CartoonBorderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Current Card Content
                val step = steps[currentStepIndex]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(2.dp, CartoonBorderColor, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = step.iconEmoji, fontSize = 52.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = step.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrankOrange,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = step.description,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dots & Arrow Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (currentStepIndex > 0) currentStepIndex-- },
                        enabled = currentStepIndex > 0
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous",
                            tint = if (currentStepIndex > 0) CartoonBorderColor else Color.LightGray
                        )
                    }

                    Row(horizontalArrangement = Arrangement.Center) {
                        steps.indices.forEach { index ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (index == currentStepIndex) 12.dp else 8.dp)
                                    .background(
                                        color = if (index == currentStepIndex) PrankOrange else Color.LightGray,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    IconButton(
                        onClick = { if (currentStepIndex < steps.size - 1) currentStepIndex++ },
                        enabled = currentStepIndex < steps.size - 1
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next",
                            tint = if (currentStepIndex < steps.size - 1) CartoonBorderColor else Color.LightGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CartoonButton(
                    text = if (currentStepIndex == steps.size - 1) "READY? LET'S THROW EGGS! 🥚" else "NEXT CARD",
                    onClick = {
                        if (currentStepIndex < steps.size - 1) {
                            currentStepIndex++
                        } else {
                            onDismiss()
                        }
                    },
                    backgroundColor = EggYellowPrimary,
                    testTag = "tutorial_action_button"
                )
            }
        }
    }
}
