package com.schwarckstudio.lionfitness.wear

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
            // Durante el entreno se mira de reojo entre serie y serie: encendida, y suelta al terminar
            val isTraining = state.workout != null && state.workout?.isPaused == false
            LaunchedEffect(isTraining) {
                if (isTraining) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            WatchRoot(state, model)
        }
    }
}
