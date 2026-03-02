package com.example.stillness.stillness.ui.adaptive

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices.PIXEL_9_PRO_XL
import androidx.compose.ui.tooling.preview.Devices.PIXEL_FOLD
import androidx.compose.ui.tooling.preview.Devices.PIXEL_TABLET
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import com.example.stillness.stillness.model.SoundItem
import com.example.stillness.stillness.ui.SoundCard
import com.example.stillness.ui.theme.BackgroundDark
import com.example.stillness.util.soundItems

@Composable
fun StillnessAdaptiveScreen(
    windowSizeClass: WindowSizeClass, // Ensure you import from androidx.window.core.layout
    onNavigateToDetail: (SoundItem) -> Unit
) {

    // Use the modern breakpoint evaluation instead of deprecated enums
    // Note: Order matters! Always check the largest breakpoints first.
    when {
        // EXPANDED: Tablets, Foldables unfolded, Desktop
        // You can use 800, or the official WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND (840f)
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> {
            StillnessExpandedListDetailLayout(
                onCardClick = { sound ->
                    onNavigateToDetail(sound)
                }
            )
        }

        // MEDIUM: Foldables in portrait, large phones in landscape
        // Standard Android medium breakpoint is usually 600f
        windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> {
            StillnessMediumLayout(
                onCardClick = { sound ->
                    onNavigateToDetail(sound)
                }
            )
        }

        // COMPACT: Standard phones (Fallback)
        else -> {
            StillnessCompactLayout( // (Your original portrait layout)
                onCardClick = { sound ->
                    onNavigateToDetail(sound)
                }
            )
        }
    }
}

// --- Extracted UI Components for Reusability ---

@Composable
fun HeaderContent() {
    Surface(
        modifier = Modifier.size(48.dp),
        color = Color(0xFF162C39),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Eco,
            contentDescription = null,
            modifier = Modifier.padding(12.dp),
            tint = Color(0xFF4DB6AC)
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = "Stillness",
        color = Color.White,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = "Your escape from the noise",
        color = Color.Gray,
        fontSize = 16.sp
    )
}

@Composable
fun FooterContent() {
    Text(
        text = "Choose a sound · Set a timer · Breathe",
        color = Color.Gray,
        fontSize = 14.sp,
    )
}

@Composable
fun SoundGrid(
    modifier: Modifier = Modifier,
    onCardClick: (SoundItem) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 140.dp), // More flexible than Fixed(2)
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        items(
            items = soundItems,
            // You can keep your custom span logic if needed, but Adaptive usually handles
            // filling the space well dynamically.
            span = { item -> GridItemSpan(if (item.isFullWidth) maxLineSpan else 1) }
        ) { sound ->
            SoundCard(sound) {
                onCardClick(it)
            }
        }
    }
}

@Preview(device = PIXEL_9_PRO_XL)
@Composable
private fun StillnessCompactLayoutPreview() {
    StillnessCompactLayout {

    }
}

@Preview(device = PIXEL_FOLD)
@Composable
private fun StillnessMediumLayoutPreview() {
    StillnessMediumLayout {

    }
}

@Preview(device = PIXEL_TABLET)
@Composable
private fun StillnessExpandedListDetailLayoutPreview() {
    StillnessExpandedListDetailLayout {

    }
}