package com.freezedance.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("About Freeze Dance", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("How it works", fontWeight = FontWeight.Bold)
            Text(
                "Start music in Spotify or any other music app, then start a game here. Freeze Dance " +
                    "pauses and resumes your music at random times, just like pressing pause on a " +
                    "headphone button. It doesn't need your Spotify account."
            )
            Text("Tips", fontWeight = FontWeight.Bold)
            Text(
                "• If the music doesn't respond, open your music app, press play once, and come back.\n" +
                    "• Keep the app open during the game. Leaving it ends the game.\n" +
                    "• On Spotify Free, ads may play between songs."
            )
            Text("Privacy", fontWeight = FontWeight.Bold)
            Text(
                "Freeze Dance doesn't collect, store or share any personal information. There are no " +
                    "accounts, ads or analytics. Your game settings stay on this device. Optional tips " +
                    "are handled entirely by Google Play."
            )
            TextButton(onClick = onBack) { Text("Back") }
        }
    }
}
