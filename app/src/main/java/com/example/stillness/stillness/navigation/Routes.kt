package com.example.stillness.stillness.navigation

import androidx.navigation3.runtime.NavKey
import com.example.stillness.stillness.model.SoundItem
import kotlinx.serialization.Serializable

@Serializable
data object MainScene : NavKey

@Serializable
data class StillnessScene(val soundItem: SoundItem) : NavKey