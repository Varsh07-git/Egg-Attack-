package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GamePreferences
import com.example.ui.components.CartoonButton
import com.example.ui.components.MinecraftBackground
import com.example.ui.components.TargetFaceView
import com.example.ui.theme.CartoonBorderColor
import com.example.ui.theme.EggYellowPrimary
import com.example.ui.theme.PrankOrange
import kotlinx.coroutines.launch

@Composable
fun ChangeFaceScreen(
    currentFacePath: String?,
    gamePreferences: GamePreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedPath by remember(currentFacePath) { mutableStateOf(currentFacePath) }
    var statusMessage by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = gamePreferences.saveImageFromUri(uri)
                if (savedPath != null) {
                    selectedPath = savedPath
                    statusMessage = "Friend's face updated successfully! 😂"
                } else {
                    statusMessage = "Failed to load photo. Try another image."
                }
            }
        }
    }

    MinecraftBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(4.dp, CartoonBorderColor, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WHO ARE WE ATTACKING? 😂",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = CartoonBorderColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Circular Portrait Target Preview
                    TargetFaceView(
                        friendFacePath = selectedPath,
                        targetSizeDp = 160.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (statusMessage.isNotEmpty()) {
                        Text(
                            text = statusMessage,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrankOrange,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = "🔒 PRIVACY GUARANTEE: Your friend's photo remains 100% private on your device. It is never uploaded to any server.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    CartoonButton(
                        text = "SELECT FRIEND'S FACE 📸",
                        onClick = {
                            photoPickerLauncher.launch("image/*")
                        },
                        backgroundColor = EggYellowPrimary,
                        testTag = "select_friend_face_button"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!selectedPath.isNullOrEmpty()) {
                        CartoonButton(
                            text = "RESET TO DEFAULT FACE 🔄",
                            onClick = {
                                scope.launch {
                                    gamePreferences.clearFriendFace()
                                    selectedPath = null
                                    statusMessage = "Reset to default target face."
                                }
                            },
                            backgroundColor = Color.LightGray,
                            testTag = "reset_face_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    CartoonButton(
                        text = "DONE & BACK 🏠",
                        onClick = onBack,
                        backgroundColor = PrankOrange,
                        textColor = Color.White,
                        testTag = "back_from_face_screen"
                    )
                }
            }
        }
    }
}
