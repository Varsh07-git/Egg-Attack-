package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameMode(val title: String, val description: String) {
    CLASSIC("Classic", "20 Eggs. Aim for maximum score!"),
    TIME_ATTACK("Time Attack", "60 Seconds! Unlimited eggs, throw fast!"),
    ENDLESS("Endless", "3 Misses & Game Over. How long can you survive?"),
    BOSS_MODE("Boss Mode", "Your friend is fast and unpredictable!")
}

data class FlyingEgg(
    val id: Long,
    val startX: Float, // Normalized 0f..1f relative to screen width
    val startY: Float, // Normalized 0f..1f relative to screen height
    val targetX: Float,
    val targetY: Float,
    var currentX: Float = startX,
    var currentY: Float = startY,
    var progress: Float = 0f, // 0f to 1f
    var isHit: Boolean = false,
    var isDone: Boolean = false
)

data class Particle(
    val id: Long,
    var x: Float, // Normalized screen X
    var y: Float, // Normalized screen Y
    val vx: Float, // Velocity X
    val vy: Float, // Velocity Y
    val color: Color,
    val sizeDp: Float,
    var alpha: Float = 1f,
    var rotation: Float = 0f
)

data class EggSplat(
    val id: Long,
    val relX: Float, // -0.4f..0.4f relative to target center
    val relY: Float, // -0.4f..0.4f relative to target center
    val sizeDp: Float,
    val rotation: Float,
    val color: Color
)

data class FloatingMessage(
    val id: Long,
    val text: String,
    var x: Float,
    var y: Float,
    val color: Color,
    var scale: Float = 1.2f,
    var alpha: Float = 1f
)
