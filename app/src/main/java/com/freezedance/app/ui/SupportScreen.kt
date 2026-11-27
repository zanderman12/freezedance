package com.freezedance.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.freezedance.app.billing.TipJar
import com.freezedance.app.billing.TipJarState
import kotlin.random.Random

@Composable
fun SupportScreen(onBack: () -> Unit) {
    // Google Play's Families policy: purchases in a kids' app must sit behind an adult check.
    var passedGate by rememberSaveable { mutableStateOf(false) }
    if (!passedGate) {
        ParentalGate(onPass = { passedGate = true }, onCancel = onBack)
        return
    }

    val context = LocalContext.current
    val tipJar = remember { TipJar(context) }
    DisposableEffect(tipJar) {
        tipJar.connect()
        onDispose { tipJar.disconnect() }
    }
    val state by tipJar.state.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Support the developer", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Freeze Dance is free with no ads. If your family enjoys it, a tip helps keep it that way. Thank you!")

            when (val s = state) {
                TipJarState.Loading -> CircularProgressIndicator()
                TipJarState.Unavailable -> Text(
                    "Tips aren't available on this copy of the app. They only work when it's installed from Google Play.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                is TipJarState.Ready -> {
                    if (s.thanked) {
                        Text("💜 Thank you so much!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    s.tips.forEach { tip ->
                        Button(
                            onClick = { context.findActivity()?.let { tipJar.buy(it, tip) } },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("${tip.title}  ·  ${tip.price}") }
                    }
                }
            }
            TextButton(onClick = onBack) { Text("Back") }
        }
    }
}

@Composable
private fun ParentalGate(onPass: () -> Unit, onCancel: () -> Unit) {
    val (a, b) = rememberSaveable { listOf(Random.nextInt(6, 10), Random.nextInt(3, 10)) }
    var answer by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Grown-ups only") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("To continue, answer: what is $a × $b?")
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it.filter(Char::isDigit).take(3); wrong = false },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = wrong,
                    supportingText = { if (wrong) Text("That's not right.") },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (answer.toIntOrNull() == a * b) onPass() else wrong = true }) { Text("Continue") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
