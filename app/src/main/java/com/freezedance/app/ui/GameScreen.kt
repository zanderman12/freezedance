package com.freezedance.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.freezedance.app.GameViewModel
import com.freezedance.app.game.Phase

private val DanceColor = Color(0xFF2E7D32)
private val FreezeColor = Color(0xFF0277BD)
private val CountdownColor = Color(0xFF6A1B9A)
private val DoneColor = Color(0xFF37474F)

@Composable
fun GameScreen(vm: GameViewModel, onDone: () -> Unit) {
    val state by vm.session.collectAsStateWithLifecycle()
    val phase = state.phase

    // Keep the screen on while the game screen is showing.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    // Leaving the app (home button, screen off) ends the session so music isn't toggled unseen.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.stop() }

    val background by animateColorAsState(
        targetValue = when (phase) {
            Phase.Dancing -> DanceColor
            Phase.Frozen -> FreezeColor
            is Phase.Countdown -> CountdownColor
            Phase.Finished, Phase.Idle -> DoneColor
        },
        animationSpec = tween(150),
        label = "background",
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(background)
            .safeDrawingPadding()
            .padding(20.dp),
    ) {
        if (phase == Phase.Dancing || phase == Phase.Frozen) {
            Text(
                "Freezes: ${state.freezesCompleted}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val (big, small) = when (phase) {
                is Phase.Countdown -> "${phase.secondsLeft}" to "Get ready…"
                Phase.Dancing -> "DANCE!" to "🕺 💃"
                Phase.Frozen -> "FREEZE!" to "🧊 Don't move!"
                Phase.Finished -> "Game over!" to "${state.freezesCompleted} freezes"
                Phase.Idle -> "" to ""
            }
            Text(big, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text(small, color = Color.White, fontSize = 28.sp, textAlign = TextAlign.Center)
            if (vm.musicNotDetected) {
                Text(
                    "No music detected. Open your music app, press play, then come back and start again.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(12.dp),
                )
            }
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (phase) {
                Phase.Dancing, Phase.Frozen -> {
                    Button(
                        onClick = vm::toggle,
                        modifier = Modifier.fillMaxWidth().height(72.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = background),
                    ) {
                        Text(if (phase == Phase.Dancing) "Freeze now" else "Dance now", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                        Text("Stop", color = Color.White)
                    }
                }
                is Phase.Countdown -> OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = Color.White)
                }
                Phase.Finished, Phase.Idle -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f).height(64.dp)) {
                        Text("Done", color = Color.White, fontSize = 18.sp)
                    }
                    Button(
                        onClick = vm::start,
                        modifier = Modifier.weight(1f).height(64.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DoneColor),
                    ) { Text("Play again", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
