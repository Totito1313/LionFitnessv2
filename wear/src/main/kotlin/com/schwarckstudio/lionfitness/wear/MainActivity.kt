package com.schwarckstudio.lionfitness.wear

import android.Manifest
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.wear.ui.WatchRoot

class MainActivity : ComponentActivity() {
    private val model: WatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            val isTraining = state.workout != null
            // Sin él se entrena igual; solo falta verlo desde la carátula
            val askToNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            LaunchedEffect(isTraining) { if (isTraining && Build.VERSION.SDK_INT >= 33) askToNotify.launch(Manifest.permission.POST_NOTIFICATIONS) }
            // A mitad de una serie se mira la cuenta: que no se atenúe. El resto del tiempo manda el reloj
            val isCounting = isTraining && (state.step == Step.Counting || state.step == Step.Timing)
            LaunchedEffect(isCounting) {
                if (isCounting) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            WatchRoot(state, model)
        }
    }
}
