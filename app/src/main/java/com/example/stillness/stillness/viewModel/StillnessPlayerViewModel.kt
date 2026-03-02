package com.example.stillness.stillness.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.sound.AudioPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

data class PlayerState(
    val soundTitle: String = "",
    val time: String = "5:00",
    val isPlaying: Boolean = false,
    val progress: Float = 0F,
    val selectedTime: Int = 1
)

interface SideEffect

sealed class StillnessPlayerSideEffect : SideEffect {
    data object SessionStarted : StillnessPlayerSideEffect()
    data class SessionCompleted(val soundTitle: String) : StillnessPlayerSideEffect()
}

class StillnessPlayerViewModel(
    private val musicPlayer: AudioPlayer,
    private val soundItem: SoundItem
) : ViewModel() {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState = _playerState.asStateFlow()

    private val _sideEffect: Channel<StillnessPlayerSideEffect> = Channel()
    val sideEffect = _sideEffect.receiveAsFlow()


    private var timerJob: Job? = null
    private var totalTimeInMillis: Long = 0L
    private var timeRemainingInMillis: Long = 0L

    private fun sendSideEffect(sideEffect: StillnessPlayerSideEffect) {
        _sideEffect.trySend(sideEffect)
    }

    init {
        setSound()
    }

    fun setSound() {
        _playerState.update {
            it.copy(soundTitle = soundItem.title)
        }
        musicPlayer.setMediaContent(soundItem.mediaContent)
        onSetTime(5) // Default to 5 minutes
    }

    fun onPlayPauseClick() {
        _playerState.update { it.copy(isPlaying = !it.isPlaying) }
        if (_playerState.value.isPlaying) {
            startTimer()
            musicPlayer.play()
        } else {
            pauseTimer()
            musicPlayer.pause()
        }
    }

    fun onSetTime(minutes: Int) {
        if (_playerState.value.isPlaying) return
        timerJob?.cancel()

        _playerState.update { it.copy(selectedTime = minutes) }
        totalTimeInMillis = minutes * 60 * 1000L
        timeRemainingInMillis = totalTimeInMillis

        updateTimerText(timeRemainingInMillis)
        _playerState.update { it.copy(progress = 0F) }
        musicPlayer.release()
    }

    private fun startTimer() {
        if (timeRemainingInMillis == totalTimeInMillis)
            sendSideEffect(StillnessPlayerSideEffect.SessionStarted)

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && timeRemainingInMillis > 0) {
                delay(1000)
                timeRemainingInMillis -= 1000
                updateTimerText(timeRemainingInMillis)
                _playerState.update {
                    it.copy(progress = (totalTimeInMillis - timeRemainingInMillis).toFloat() / totalTimeInMillis)
                }
            }
            // Loop finished: Timer reached 0
            if (timeRemainingInMillis <= 0) {
                handleTimerFinished()
            }
        }
    }

    fun handleTimerFinished() {
        sendSideEffect(StillnessPlayerSideEffect.SessionCompleted(_playerState.value.soundTitle))
        _playerState.update { it.copy(isPlaying = false, progress = 1F) }
        timeRemainingInMillis = 0
        updateTimerText(0)
        // Reset to original selected time
        onSetTime(_playerState.value.selectedTime)
        musicPlayer.stop()
    }

    private fun pauseTimer() {
        timerJob?.cancel()
    }

    private fun updateTimerText(millis: Long) {
        val minutes = (millis / 1000) / 60
        val seconds = (millis / 1000) % 60
        _playerState.update {
            it.copy(
                time = String.format(
                    Locale.US,
                    "%d:%02d",
                    minutes,
                    seconds
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicPlayer.release()
    }
}
