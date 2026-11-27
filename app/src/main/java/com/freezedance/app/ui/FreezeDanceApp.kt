package com.freezedance.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.freezedance.app.GameViewModel

private enum class Screen { Home, Game, Support, About }

private val LightColors = lightColorScheme(
    primary = Color(0xFF6A1B9A),
    secondary = Color(0xFF00897B),
    tertiary = Color(0xFF0277BD),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFCE93D8),
    secondary = Color(0xFF80CBC4),
    tertiary = Color(0xFF81D4FA),
)

@Composable
fun FreezeDanceApp(vm: GameViewModel = viewModel()) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
        var screen by rememberSaveable { mutableStateOf(Screen.Home) }
        val goHome = {
            if (screen == Screen.Game) vm.stop()
            screen = Screen.Home
        }
        BackHandler(enabled = screen != Screen.Home, onBack = goHome)

        when (screen) {
            Screen.Home -> HomeScreen(
                vm = vm,
                onStart = {
                    vm.start()
                    screen = Screen.Game
                },
                onSupport = { screen = Screen.Support },
                onAbout = { screen = Screen.About },
            )
            Screen.Game -> GameScreen(vm = vm, onDone = goHome)
            Screen.Support -> SupportScreen(onBack = goHome)
            Screen.About -> AboutScreen(onBack = goHome)
        }
    }
}
