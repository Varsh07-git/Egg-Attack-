package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.GamePreferences
import com.example.model.EggSplat
import com.example.model.FlyingEgg
import com.example.model.FloatingMessage
import com.example.model.GameMode
import com.example.model.Particle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    val soundManager = SoundManager(application)
    val gamePreferences = GamePreferences(application)

    // State flows
    private val _gameMode = MutableStateFlow(GameMode.CLASSIC)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _highScore = MutableStateFlow(0)
    val highScore: StateFlow<Int> = _highScore.asStateFlow()

    private val _combo = MutableStateFlow(0)
    val combo: StateFlow<Int> = _combo.asStateFlow()

    private val _level = MutableStateFlow(1)
    val level: StateFlow<Int> = _level.asStateFlow()

    private val _remainingEggs = MutableStateFlow(20)
    val remainingEggs: StateFlow<Int> = _remainingEggs.asStateFlow()

    private val _remainingTimeSeconds = MutableStateFlow(60)
    val remainingTimeSeconds: StateFlow<Int> = _remainingTimeSeconds.asStateFlow()

    private val _lives = MutableStateFlow(3)
    val lives: StateFlow<Int> = _lives.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()

    private val _isBossAnnouncementShowing = MutableStateFlow(false)
    val isBossAnnouncementShowing: StateFlow<Boolean> = _isBossAnnouncementShowing.asStateFlow()

    private val _friendFacePath = MutableStateFlow<String?>(null)
    val friendFacePath: StateFlow<String?> = _friendFacePath.asStateFlow()

    // Settings
    val soundEnabled = gamePreferences.soundEnabledFlow
    val musicEnabled = gamePreferences.musicEnabledFlow
    val vibrationEnabled = gamePreferences.vibrationEnabledFlow
    val firstLaunchDone = gamePreferences.firstLaunchDoneFlow

    // Target Physics & Visuals
    private val _targetX = MutableStateFlow(0.5f) // Normalized 0f..1f
    val targetX: StateFlow<Float> = _targetX.asStateFlow()

    private val _targetY = MutableStateFlow(0.28f) // Normalized 0f..1f
    val targetY: StateFlow<Float> = _targetY.asStateFlow()

    private val _targetSizeDp = MutableStateFlow(140f)
    val targetSizeDp: StateFlow<Float> = _targetSizeDp.asStateFlow()

    private val _targetScaleX = MutableStateFlow(1f)
    val targetScaleX: StateFlow<Float> = _targetScaleX.asStateFlow()

    private val _targetScaleY = MutableStateFlow(1f)
    val targetScaleY: StateFlow<Float> = _targetScaleY.asStateFlow()

    private val _shakeOffset = MutableStateFlow(Pair(0f, 0f))
    val shakeOffset: StateFlow<Pair<Float, Float>> = _shakeOffset.asStateFlow()

    // Game Elements
    private val _flyingEggs = MutableStateFlow<List<FlyingEgg>>(emptyList())
    val flyingEggs: StateFlow<List<FlyingEgg>> = _flyingEggs.asStateFlow()

    private val _splats = MutableStateFlow<List<EggSplat>>(emptyList())
    val splats: StateFlow<List<EggSplat>> = _splats.asStateFlow()

    private val _particles = MutableStateFlow<List<Particle>>(emptyList())
    val particles: StateFlow<List<Particle>> = _particles.asStateFlow()

    private val _floatingMessages = MutableStateFlow<List<FloatingMessage>>(emptyList())
    val floatingMessages: StateFlow<List<FloatingMessage>> = _floatingMessages.asStateFlow()

    // Private physics state
    private var targetVx = 0.008f
    private var baseTargetY = 0.28f
    private var animTime = 0f
    private var nextEggId = 1L
    private var gameLoopJob: Job? = null
    private var timerJob: Job? = null
    private var shakeTicks = 0

    private val hitMessages = listOf(
        "DIRECT HIT 😂",
        "BRO GOT EGGTED 💀",
        "NAILED IT!",
        "THAT HAD TO HURT… emotionally 😂",
        "EGG-CELLENT AIM 🥚",
        "YOUR FRIEND IS NOT SAFE 😂",
        "HEADSHOT… OF THE TARGET 😂",
        "HAHAHAHA 😂"
    )

    private val missMessages = listOf(
        "BRO MISSED 💀",
        "Aim better 😂",
        "That was embarrassing",
        "THE EGG SAID NOPE"
    )

    init {
        // Collect preferences
        viewModelScope.launch {
            gamePreferences.friendFaceUriFlow.collectLatest { path ->
                _friendFacePath.value = path
            }
        }
        viewModelScope.launch {
            soundEnabled.collectLatest { soundManager.soundEnabled = it }
        }
        viewModelScope.launch {
            musicEnabled.collectLatest { enabled ->
                soundManager.updateMusicState(enabled)
            }
        }
        viewModelScope.launch {
            vibrationEnabled.collectLatest { soundManager.vibrationEnabled = it }
        }
    }

    fun startGame(mode: GameMode) {
        _gameMode.value = mode
        _score.value = 0
        _combo.value = 0
        _level.value = 1
        _isPaused.value = false
        _isGameOver.value = false
        _splats.value = emptyList()
        _particles.value = emptyList()
        _floatingMessages.value = emptyList()
        _flyingEggs.value = emptyList()
        _shakeOffset.value = Pair(0f, 0f)

        when (mode) {
            GameMode.CLASSIC -> {
                _remainingEggs.value = 20
                _remainingTimeSeconds.value = 0
                _lives.value = 3
                _targetSizeDp.value = 140f
                targetVx = 0.008f
            }
            GameMode.TIME_ATTACK -> {
                _remainingEggs.value = 999
                _remainingTimeSeconds.value = 60
                _lives.value = 3
                _targetSizeDp.value = 130f
                targetVx = 0.012f
            }
            GameMode.ENDLESS -> {
                _remainingEggs.value = 999
                _remainingTimeSeconds.value = 0
                _lives.value = 3
                _targetSizeDp.value = 135f
                targetVx = 0.010f
            }
            GameMode.BOSS_MODE -> {
                _remainingEggs.value = 25
                _remainingTimeSeconds.value = 45
                _lives.value = 3
                _targetSizeDp.value = 100f
                targetVx = 0.022f
                _isBossAnnouncementShowing.value = true
                viewModelScope.launch {
                    soundManager.playCombo()
                    delay(2000)
                    _isBossAnnouncementShowing.value = false
                }
            }
        }

        // Load mode high score
        viewModelScope.launch {
            val flow = when (mode) {
                GameMode.CLASSIC -> gamePreferences.highScoreClassicFlow
                GameMode.TIME_ATTACK -> gamePreferences.highScoreTimeAttackFlow
                GameMode.ENDLESS -> gamePreferences.highScoreEndlessFlow
                GameMode.BOSS_MODE -> gamePreferences.highScoreBossFlow
            }
            flow.collectLatest { hs -> _highScore.value = hs }
        }

        startLoop()
        startTimeAttackTimerIfNeeded()
    }

    private fun startTimeAttackTimerIfNeeded() {
        timerJob?.cancel()
        if (_gameMode.value == GameMode.TIME_ATTACK || _gameMode.value == GameMode.BOSS_MODE) {
            timerJob = viewModelScope.launch {
                while (_remainingTimeSeconds.value > 0 && !_isGameOver.value) {
                    delay(1000)
                    if (!_isPaused.value) {
                        _remainingTimeSeconds.value -= 1
                    }
                }
                if (_remainingTimeSeconds.value <= 0 && !_isGameOver.value) {
                    endGame()
                }
            }
        }
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (!_isGameOver.value) {
                delay(16) // ~60 FPS update
                if (!_isPaused.value) {
                    updatePhysics()
                }
            }
        }
    }

    private fun updatePhysics() {
        animTime += 0.016f

        // 1. Target Movement
        val mode = _gameMode.value
        val currentLevel = _level.value

        var speed = targetVx
        if (mode == GameMode.BOSS_MODE) {
            speed *= 1.3f
        } else {
            speed *= (1f + (currentLevel - 1) * 0.25f)
        }

        var newX = _targetX.value + speed
        // Boundary bounce
        if (newX < 0.15f) {
            newX = 0.15f
            targetVx = abs(targetVx)
        } else if (newX > 0.85f) {
            newX = 0.85f
            targetVx = -abs(targetVx)
        }

        // Fake movement / direction flip in level 4 or Boss mode
        if ((currentLevel >= 4 || mode == GameMode.BOSS_MODE) && Random.nextFloat() < 0.015f) {
            targetVx = -targetVx
        }

        _targetX.value = newX

        // Vertical sine wave oscillation
        val vertAmp = if (mode == GameMode.BOSS_MODE) 0.08f else 0.04f
        _targetY.value = baseTargetY + sin(animTime * 3f) * vertAmp

        // Target bounce spring recovery
        _targetScaleX.value += (1f - _targetScaleX.value) * 0.15f
        _targetScaleY.value += (1f - _targetScaleY.value) * 0.15f

        // Screen Shake decay
        if (shakeTicks > 0) {
            shakeTicks--
            val intensity = shakeTicks * 1.5f
            val rx = (Random.nextFloat() - 0.5f) * intensity
            val ry = (Random.nextFloat() - 0.5f) * intensity
            _shakeOffset.value = Pair(rx, ry)
        } else {
            _shakeOffset.value = Pair(0f, 0f)
        }

        // 2. Flying Eggs update
        val updatedEggs = _flyingEggs.value.map { egg ->
            if (egg.isDone) return@map egg

            egg.progress += 0.055f
            // Lerp position
            val curX = egg.startX + (egg.targetX - egg.startX) * egg.progress
            val linearY = egg.startY + (egg.targetY - egg.startY) * egg.progress
            val arcY = linearY - sin(egg.progress * PI.toFloat()) * 0.12f

            egg.currentX = curX
            egg.currentY = arcY

            // Collision Check
            if (!egg.isHit && egg.progress >= 0.75f && egg.progress <= 0.98f) {
                val dx = egg.currentX - _targetX.value
                val dy = egg.currentY - _targetY.value
                val dist = sqrt(dx * dx + dy * dy)
                val hitThreshold = (_targetSizeDp.value / 1200f) // Normalized hit radius

                if (dist <= hitThreshold) {
                    egg.isHit = true
                    egg.isDone = true
                    handleHit(egg.currentX, egg.currentY)
                }
            }

            if (!egg.isHit && egg.progress >= 0.98f) {
                egg.isDone = true
                handleMiss()
            }

            egg
        }.filter { !it.isDone }

        _flyingEggs.value = updatedEggs

        // 3. Particles update
        val updatedParticles = _particles.value.map { p ->
            p.x += p.vx
            p.y += p.vy
            p.alpha -= 0.03f
            p.rotation += 5f
            p
        }.filter { it.alpha > 0f }
        _particles.value = updatedParticles

        // 4. Floating Messages update
        val updatedMessages = _floatingMessages.value.map { m ->
            m.y -= 0.003f
            m.alpha -= 0.02f
            m.scale += 0.01f
            m
        }.filter { it.alpha > 0f }
        _floatingMessages.value = updatedMessages

        // Check End Condition
        if (mode == GameMode.CLASSIC && _remainingEggs.value <= 0 && _flyingEggs.value.isEmpty()) {
            endGame()
        }
    }

    fun throwEgg(targetTapX: Float = _targetX.value, targetTapY: Float = _targetY.value) {
        if (_isPaused.value || _isGameOver.value) return

        if (_gameMode.value == GameMode.CLASSIC && _remainingEggs.value <= 0) return

        soundManager.playThrow()
        soundManager.vibrateClick()

        if (_gameMode.value == GameMode.CLASSIC) {
            _remainingEggs.value -= 1
        }

        val newEgg = FlyingEgg(
            id = nextEggId++,
            startX = 0.5f,
            startY = 0.88f,
            targetX = targetTapX,
            targetY = targetTapY
        )

        _flyingEggs.value = _flyingEggs.value + newEgg
    }

    private fun handleHit(hitX: Float, hitY: Float) {
        soundManager.playHit()
        soundManager.playLaugh()
        soundManager.vibrateHit()

        // Score & Combo
        val currentCombo = _combo.value + 1
        _combo.value = currentCombo

        val comboMultiplier = when {
            currentCombo >= 10 -> 5
            currentCombo >= 5 -> 3
            currentCombo >= 3 -> 2
            else -> 1
        }

        if (currentCombo % 3 == 0) {
            soundManager.playCombo()
            soundManager.vibrateCombo()
        }

        val points = 100 * comboMultiplier
        val newScore = _score.value + points
        _score.value = newScore

        // Save High Score
        viewModelScope.launch {
            gamePreferences.saveHighScore(_gameMode.value.name, newScore)
            if (newScore > _highScore.value) {
                _highScore.value = newScore
            }
        }

        // Level Up Logic
        val newLevel = (newScore / 500) + 1
        if (newLevel > _level.value && newLevel <= 5) {
            _level.value = newLevel
            // Adjust difficulty
            _targetSizeDp.value = (140f - (newLevel - 1) * 10f).coerceAtLeast(90f)
            targetVx = (0.008f + (newLevel - 1) * 0.003f) * (if (targetVx < 0) -1 else 1)
            spawnFloatingMessage("LEVEL $newLevel! 🔥", _targetX.value, _targetY.value - 0.1f, Color(0xFFFF9800))
        }

        // Target Squeeze/Bounce Animation
        _targetScaleX.value = 1.35f
        _targetScaleY.value = 0.65f
        shakeTicks = 12

        // Splat on target face
        val relX = (hitX - _targetX.value).coerceIn(-0.35f, 0.35f)
        val relY = (hitY - _targetY.value).coerceIn(-0.35f, 0.35f)
        val splat = EggSplat(
            id = Random.nextLong(),
            relX = relX,
            relY = relY,
            sizeDp = Random.nextFloat() * 25f + 35f,
            rotation = Random.nextFloat() * 360f,
            color = Color(0xFFFFD54F)
        )
        // Keep up to 6 splats max on target
        _splats.value = (_splats.value + splat).takeLast(6)

        // Spawn Burst Particles
        val newParticles = mutableListOf<Particle>()
        for (i in 0..18) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val speed = Random.nextFloat() * 0.02f + 0.005f
            newParticles.add(
                Particle(
                    id = Random.nextLong(),
                    x = hitX,
                    y = hitY,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    color = if (i % 2 == 0) Color(0xFFFFEB3B) else Color.White,
                    sizeDp = Random.nextFloat() * 10f + 8f
                )
            )
        }
        _particles.value = _particles.value + newParticles

        // Funny Hit Message
        val msg = hitMessages.random()
        spawnFloatingMessage(msg, _targetX.value, _targetY.value - 0.08f, Color(0xFFFFC107))
    }

    private fun handleMiss() {
        soundManager.playMiss()
        _combo.value = 0

        val msg = missMessages.random()
        spawnFloatingMessage(msg, _targetX.value, _targetY.value + 0.08f, Color(0xFFEF5350))

        if (_gameMode.value == GameMode.ENDLESS) {
            val remainingLives = _lives.value - 1
            _lives.value = remainingLives
            if (remainingLives <= 0) {
                endGame()
            }
        }
    }

    private fun spawnFloatingMessage(text: String, x: Float, y: Float, color: Color) {
        val message = FloatingMessage(
            id = Random.nextLong(),
            text = text,
            x = x,
            y = y,
            color = color
        )
        _floatingMessages.value = _floatingMessages.value + message
    }

    private fun cos(angle: Float): Float = kotlin.math.cos(angle.toDouble()).toFloat()

    fun togglePause() {
        _isPaused.value = !_isPaused.value
        soundManager.playButtonClick()
    }

    fun endGame() {
        _isGameOver.value = true
        gameLoopJob?.cancel()
        timerJob?.cancel()
        soundManager.playGameOver()
        soundManager.vibrateGameOver()

        viewModelScope.launch {
            gamePreferences.saveHighScore(_gameMode.value.name, _score.value)
        }
    }

    fun saveFriendFace(uriString: String) {
        viewModelScope.launch {
            gamePreferences.saveFriendFaceUri(uriString)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { gamePreferences.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { gamePreferences.setMusicEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { gamePreferences.setVibrationEnabled(enabled) }
    }

    fun setFirstLaunchDone() {
        viewModelScope.launch { gamePreferences.setFirstLaunchDone(true) }
    }

    fun resetHighScores() {
        viewModelScope.launch {
            gamePreferences.resetHighScores()
            _highScore.value = 0
            soundManager.playButtonClick()
        }
    }
}
