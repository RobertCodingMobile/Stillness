package com.example.stillness.stillness.ui

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.ui.components.AskForExitComponent
import com.example.stillness.stillness.ui.components.CircularTimer
import com.example.stillness.stillness.viewModel.StillnessPlayerSideEffect
import com.example.stillness.stillness.viewModel.StillnessPlayerViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun StillnessPlayerScreen(
    modifier: Modifier = Modifier,
    soundItem: SoundItem,
    viewModel: StillnessPlayerViewModel = koinViewModel(parameters = { parametersOf(soundItem) }),
    displayExitPopup: Boolean,
    onExit: () -> Unit = {},
    onDismiss: () -> Unit = {},
    updatePlayingStatus: (Boolean) -> Unit = {},
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val lifecycle: LifecycleOwner = rememberLifecycleOwner()
    val scrollState = rememberScrollState()

    LaunchedEffect(playerState.isPlaying) {
        updatePlayingStatus(playerState.isPlaying)
    }

    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.sideEffect.collect { effect ->
                when (effect) {
                    is StillnessPlayerSideEffect.SessionStarted -> {
                        Log.d("StillnessPlayerScreen", "SessionStarted")
                    }

                    is StillnessPlayerSideEffect.SessionCompleted -> {
                        Log.d("StillnessPlayerScreen", "SessionCompleted")
                    }
                }
            }
        }

    }

    AnimatedVisibility(displayExitPopup) {
        AskForExitComponent(onExit = onExit, onDismiss = onDismiss)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(soundItem.color))
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(soundItem.color))
                .verticalScroll(scrollState)
                .heightIn(min = maxHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                Text(
                    text = soundItem.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(120.dp))
                CircularTimer(
                    isPlaying = playerState.isPlaying,
                    time = playerState.time,
                    progress = playerState.progress
                )
                Spacer(modifier = Modifier.height(40.dp))
                Text(
                    text = if (playerState.isPlaying) "Playing" else "Ready when you are",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 60.dp)
            ) {
                FloatingActionButton(
                    onClick = { viewModel.onPlayPauseClick() },
                    containerColor = Color(0xFF4DB6AC),
                    contentColor = Color.Black,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.onSetTime(5) },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (playerState.selectedTime == 5) Color(0xFF4DB6AC) else Color(
                                0xFF162C39
                            )
                        )
                    ) {
                        Text(text = "5 min")
                    }
                    Button(
                        onClick = { viewModel.onSetTime(10) },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (playerState.selectedTime == 10) Color(0xFF4DB6AC) else Color(
                                0xFF162C39
                            )
                        )
                    ) {
                        Text(text = "10 min")
                    }
                }
            }
        }
    }

}