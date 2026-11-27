@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.freezedance.app.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freezedance.app.GameViewModel
import com.freezedance.app.game.IntervalRange
import com.freezedance.app.game.Preset
import com.freezedance.app.game.SessionLimit
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val SPOTIFY_PACKAGE = "com.spotify.music"

@Composable
fun HomeScreen(vm: GameViewModel, onStart: () -> Unit, onSupport: () -> Unit, onAbout: () -> Unit) {
    val config = vm.config
    val context = LocalContext.current

    var musicPlaying by remember { mutableStateOf(vm.music.isMusicActive()) }
    LaunchedEffect(Unit) {
        while (true) {
            musicPlaying = vm.music.isMusicActive()
            delay(1000)
        }
    }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Freeze Dance", fontSize = 34.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

            // Step 1: music
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Start your music", fontWeight = FontWeight.Bold)
                    Text("Play a playlist or podcast in Spotify (or any music app), then come back here.")
                    Text(
                        if (musicPlaying) "🎵 Music is playing" else "No music playing yet",
                        fontWeight = FontWeight.SemiBold,
                    )
                    FilledTonalButton(onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage(SPOTIFY_PACKAGE)
                        if (intent != null) {
                            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } else {
                            Toast.makeText(context, "Spotify isn't installed. Any music app works.", Toast.LENGTH_SHORT).show()
                        }
                    }) { Text("Open Spotify") }
                }
            }

            // Step 2: difficulty
            Text("2. Pick a difficulty", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Preset.entries.forEach { preset ->
                    FilterChip(
                        selected = config.preset == preset,
                        onClick = { vm.updateConfig(config.copy(preset = preset)) },
                        label = { Text(preset.label) },
                    )
                }
            }
            Text(
                "Dance ${config.dance} · Freeze ${config.freeze}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (config.preset == Preset.CUSTOM) {
                RangeSetting("Dance time", config.customDance, 2f..60f) {
                    vm.updateConfig(config.copy(customDance = it))
                }
                RangeSetting("Freeze time", config.customFreeze, 1f..30f) {
                    vm.updateConfig(config.copy(customFreeze = it))
                }
            }

            // Step 3: session length
            Text("3. How long?", fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = config.limit is SessionLimit.None,
                    onClick = { vm.updateConfig(config.copy(limit = SessionLimit.None)) },
                    label = { Text("Until I stop") },
                )
                FilterChip(
                    selected = config.limit is SessionLimit.Minutes,
                    onClick = { vm.updateConfig(config.copy(limit = SessionLimit.Minutes(5))) },
                    label = { Text("Minutes") },
                )
                FilterChip(
                    selected = config.limit is SessionLimit.Freezes,
                    onClick = { vm.updateConfig(config.copy(limit = SessionLimit.Freezes(10))) },
                    label = { Text("Freezes") },
                )
            }
            when (val limit = config.limit) {
                is SessionLimit.Minutes -> Stepper("${limit.minutes} min", limit.minutes, 1..60) {
                    vm.updateConfig(config.copy(limit = SessionLimit.Minutes(it)))
                }
                is SessionLimit.Freezes -> Stepper("${limit.count} freezes", limit.count, 1..100) {
                    vm.updateConfig(config.copy(limit = SessionLimit.Freezes(it)))
                }
                SessionLimit.None -> Unit
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("3-2-1 countdown before starting", Modifier.weight(1f))
                Switch(checked = config.countdown, onCheckedChange = { vm.updateConfig(config.copy(countdown = it)) })
            }

            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) { Text("Start", fontSize = 22.sp, fontWeight = FontWeight.Bold) }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onAbout) { Text("About & privacy") }
                TextButton(onClick = onSupport) { Text("Support the developer") }
            }
        }
    }
}

@Composable
private fun RangeSetting(
    label: String,
    range: IntervalRange,
    bounds: ClosedFloatingPointRange<Float>,
    onChange: (IntervalRange) -> Unit,
) {
    Column {
        Text("$label: $range")
        RangeSlider(
            value = range.minSec.toFloat()..range.maxSec.toFloat(),
            onValueChange = { v ->
                val min = v.start.roundToInt().coerceAtLeast(1)
                val max = v.endInclusive.roundToInt().coerceAtLeast(min)
                onChange(IntervalRange(min, max))
            },
            valueRange = bounds,
            steps = (bounds.endInclusive - bounds.start).toInt() - 1,
        )
    }
}

@Composable
private fun Stepper(label: String, value: Int, bounds: IntRange, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { onChange((value - 1).coerceIn(bounds)) }) { Text("−") }
        Spacer(Modifier.width(16.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(16.dp))
        OutlinedButton(onClick = { onChange((value + 1).coerceIn(bounds)) }) { Text("+") }
    }
}
