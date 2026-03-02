package com.example.stillness.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.stillness.R
import com.example.stillness.stillness.model.SoundItem

fun convertIconIdToIcon(iconId: Int): ImageVector =
    when (iconId) {
        0 -> Icons.Rounded.Waves
        1 -> Icons.Rounded.Umbrella
        2 -> Icons.Rounded.Park
        3 -> Icons.Rounded.LocalFireDepartment
        4 -> Icons.Rounded.Air
        else -> Icons.Rounded.Waves
    }

val soundItems = listOf(
    SoundItem(
        "Ocean Waves",
        "Gentle waves on a quiet shore",
        iconId = 0,
        color = 0xFF162C39,
        mediaContent = R.raw.waves
    ),
    SoundItem(
        "Rainfall",
        "Soft rain on leaves and glass",
        iconId = 1,
        color = 0xFF1C2229,
        mediaContent = R.raw.rain
    ),
    SoundItem(
        "Forest",
        "Birds and rustling leaves",
        iconId = 2,
        color = 0xFF1A2A1E,
        mediaContent = R.raw.forest
    ),
    SoundItem(
        "Campfire",
        "Warm crackling flames",
        iconId = 3,
        color = 0xFF381E16,
        mediaContent = R.raw.campfire
    ),
    SoundItem(
        "Wind",
        "Gentle breeze through open fields",
        4,
        0xFF1C2229,
        isFullWidth = true,
        R.raw.wind
    )
)