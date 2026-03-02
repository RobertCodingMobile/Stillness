package com.example.stillness.stillness.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.ui.SoundCard
import com.example.stillness.ui.theme.BackgroundDark
import com.example.stillness.ui.theme.CardOcean
import com.example.stillness.util.soundItems

@Composable
fun StillnessExpandedListDetailLayout(
    onCardClick: (SoundItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            // Generous padding for tablet/desktop form factors
            .padding(48.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // LEFT PANE: The List (Takes up exactly 40% of the screen)
        Column(
            modifier = Modifier.weight(0.4f)
        ) {
            HeaderContent()
            Spacer(modifier = Modifier.height(32.dp))

            // Keep the grid tight in the side pane
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(soundItems) { sound ->
                    SoundCard(sound) { onCardClick(it) }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            FooterContent()
        }

        // RIGHT PANE: The Detail (Takes up the remaining 60%)
        Box(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight()
                .background(CardOcean, RoundedCornerShape(32.dp))
                // Prevent content from touching the edges of the box
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Select a sound from the list to begin",
                color = Color.Gray,
                fontSize = 20.sp
            )
        }
    }
}