package com.example.stillness.stillness.model

import kotlinx.serialization.Serializable

@Serializable
data class SoundItem(
    val title: String,
    val description: String = "",
    val iconId: Int = 0,
    val color: Long = 0xFF162C39,
    val isFullWidth: Boolean = false,
    val mediaContent: Int
)