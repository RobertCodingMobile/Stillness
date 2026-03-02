package com.example.stillness.stillness.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.ui.SoundCard
import com.example.stillness.ui.theme.BackgroundDark
import com.example.stillness.util.soundItems

@Composable
fun StillnessMediumLayout(
    onCardClick: (SoundItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            // Add extra padding so the content doesn't stretch too wide
            .padding(horizontal = 64.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HeaderContent() // Your extracted header

        Spacer(modifier = Modifier.height(40.dp))

        // Let the grid expand to 3 or 4 columns gracefully
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp), // Larger minimum size for Medium screens
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(soundItems) { sound ->
                SoundCard(sound) { onCardClick(it) }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        FooterContent() // Your extracted footer
    }
}