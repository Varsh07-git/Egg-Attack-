package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileOutputStream

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "egg_attack_settings")

class GamePreferences(private val context: Context) {

    companion object {
        val KEY_FRIEND_FACE_URI = stringPreferencesKey("friend_face_uri")
        val KEY_HIGH_SCORE_CLASSIC = intPreferencesKey("high_score_classic")
        val KEY_HIGH_SCORE_TIME_ATTACK = intPreferencesKey("high_score_time_attack")
        val KEY_HIGH_SCORE_ENDLESS = intPreferencesKey("high_score_endless")
        val KEY_HIGH_SCORE_BOSS = intPreferencesKey("high_score_boss")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val KEY_VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val KEY_FIRST_LAUNCH_DONE = booleanPreferencesKey("first_launch_done")
    }

    val friendFaceUriFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_FRIEND_FACE_URI]
    }

    val highScoreClassicFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HIGH_SCORE_CLASSIC] ?: 0
    }

    val highScoreTimeAttackFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HIGH_SCORE_TIME_ATTACK] ?: 0
    }

    val highScoreEndlessFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HIGH_SCORE_ENDLESS] ?: 0
    }

    val highScoreBossFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HIGH_SCORE_BOSS] ?: 0
    }

    val soundEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SOUND_ENABLED] ?: true
    }

    val musicEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_MUSIC_ENABLED] ?: true
    }

    val vibrationEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_VIBRATION_ENABLED] ?: true
    }

    val firstLaunchDoneFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_FIRST_LAUNCH_DONE] ?: false
    }

    suspend fun saveHighScore(modeName: String, score: Int) {
        context.dataStore.edit { prefs ->
            val key = when (modeName) {
                "CLASSIC" -> KEY_HIGH_SCORE_CLASSIC
                "TIME_ATTACK" -> KEY_HIGH_SCORE_TIME_ATTACK
                "ENDLESS" -> KEY_HIGH_SCORE_ENDLESS
                "BOSS_MODE" -> KEY_HIGH_SCORE_BOSS
                else -> KEY_HIGH_SCORE_CLASSIC
            }
            val currentBest = prefs[key] ?: 0
            if (score > currentBest) {
                prefs[key] = score
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setFirstLaunchDone(done: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FIRST_LAUNCH_DONE] = done
        }
    }

    suspend fun saveFriendFaceUri(uriString: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_FRIEND_FACE_URI] = uriString
        }
    }

    // Copy selected URI content to internal file storage to ensure persistent offline access
    suspend fun saveImageFromUri(selectedUri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(selectedUri) ?: return null
            val file = File(context.filesDir, "saved_friend_face.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            val localPath = file.absolutePath
            saveFriendFaceUri(localPath)
            localPath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun clearFriendFace() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_FRIEND_FACE_URI)
        }
        val file = File(context.filesDir, "saved_friend_face.jpg")
        if (file.exists()) {
            file.delete()
        }
    }

    suspend fun resetHighScores() {
        context.dataStore.edit { prefs ->
            prefs[KEY_HIGH_SCORE_CLASSIC] = 0
            prefs[KEY_HIGH_SCORE_TIME_ATTACK] = 0
            prefs[KEY_HIGH_SCORE_ENDLESS] = 0
            prefs[KEY_HIGH_SCORE_BOSS] = 0
        }
    }
}
