package com.example.stillness.stillness.ui.adaptive

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stillness.stillness.model.SoundItem

@Composable
fun StillnessCompactLayout(
    modifier: Modifier = Modifier,
    onCardClick: (SoundItem) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(36.dp))
        HeaderContent()
        Spacer(modifier = Modifier.height(40.dp))

        SoundGrid(
            modifier = Modifier.weight(1f),
            onCardClick = onCardClick
        )

        Spacer(modifier = Modifier.height(32.dp))
        FooterContent()
    }
}