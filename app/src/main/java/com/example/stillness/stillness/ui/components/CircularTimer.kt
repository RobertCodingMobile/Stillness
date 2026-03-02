package com.example.stillness.stillness.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CircularTimer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    time: String,
    progress: Float
) {
    val infiniteTransition = rememberInfiniteTransition("pulsating_transition")
    val pulsatingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsating_alpha"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "progress_animation"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(200.dp)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.1f),
                    radius = size.minDimension / 2f,
                    style = Stroke(width = 4.dp.toPx())
                )

                if (isPlaying) {
                    drawArc(
                        color = Color(0xFF4DB6AC),
                        startAngle = -90f,
                        sweepAngle = 360 * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx())
                    )
                } else {
                    drawCircle(
                        color = Color(0xFF4DB6AC).copy(alpha = pulsatingAlpha),
                        radius = size.minDimension / 2f,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
            }
    ) {
        Text(
            text = time,
            color = Color.White,
            fontSize = 60.sp,
            fontWeight = FontWeight.Bold
        )
    }
}