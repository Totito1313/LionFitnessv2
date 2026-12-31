package com.schwarckstudio.lionfitness.wear

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.wear.data.Heart
import com.schwarckstudio.lionfitness.wear.ui.WatchRoot
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val model: WatchViewModel by viewModels()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openRoutine(intent)
    }

    /** Desde una burbuja: la rutina, abierta. */
    private fun openRoutine(from: Intent) = from.getStringExtra(Routine)?.let(model::openRoutine) ?: Unit

    companion object { const val Routine = "routine" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) openRoutine(intent)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            val isTraining = state.workout != null
            // Sin ellos se entrena igual: solo falta verlo desde la carátula, y el pulso
            val heart = (application as WatchApp).heart
            val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { model.allowed() }
            LaunchedEffect(isTraining, state.looks.pulse) {
                if (!isTraining) return@LaunchedEffect
                val missing = listOfNotNull(
                    Manifest.permission.POST_NOTIFICATIONS.takeIf { Build.VERSION.SDK_INT >= 33 }, Heart.Permission.takeIf { state.looks.pulse && !heart.isAllowed }, Manifest.permission.ACTIVITY_RECOGNITION.takeIf { state.looks.pulse }
                ).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
                if (missing.isNotEmpty()) ask.launch(missing.toTypedArray())
            }
            // A mitad de una serie se mira la cuenta: que no se atenúe. El resto del tiempo manda el reloj
            var isFresh by remember { mutableStateOf(false) }
            // Desde que toca la serie, no desde que cuenta la primera: si se apagara antes, no se vería empezar
            LaunchedEffect(state.isListening, state.maybe) { isFresh = state.isListening; delay(WaitsForSet); isFresh = false }
            val isCounting = isTraining && (state.step == Step.Timing || state.looks.staysOn && (state.step == Step.Counting || isFresh))
            LaunchedEffect(isCounting) {
                if (isCounting) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            WatchRoot(state, model)
        }
    }
}

/** Lo que se espera con la pantalla encendida a que empiece la serie, o a la siguiente repetición. */
private const val WaitsForSet = 60_000L
