package com.example.stillness.stillness.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stillness.ui.theme.CardOcean
import com.example.stillness.ui.theme.CardWind

@Composable
fun AskForExitComponent(onExit: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = {
            onDismiss.invoke()
        },
        title = {
            Text(
                text = "Exit silent flow",
                style = TextStyle(
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Text(
                text = "Are you going back to doom-scroll?",
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onExit.invoke()
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                ), modifier = Modifier.padding(6.dp)
            ) {
                Text(text = "Yes")
            }
        },
        dismissButton = {
            Button(
                onClick = {
                    onDismiss.invoke()
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = CardWind
                ), modifier = Modifier.padding(6.dp)
            ) {
                Text(text = "No")
            }
        },
        icon = {
            Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                modifier = Modifier.padding(12.dp),
                tint = Color(0xFF4DB6AC)
            )
        },
        shape = RoundedCornerShape(CornerSize(25.dp)),
        containerColor = CardOcean
    )
}

@Preview
@Composable
private fun AskForExitComponentPreview() {
    AskForExitComponent(onExit = {}, onDismiss = {})
}