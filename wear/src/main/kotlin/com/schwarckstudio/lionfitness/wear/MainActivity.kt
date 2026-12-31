package com.schwarckstudio.lionfitness.wear

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.wear.ui.WatchRoot

class MainActivity : ComponentActivity() {
    private val model: WatchViewModel by viewModels()

    /** Sin él se entrena igual; solo falta verlo desde la carátula. */
    private val askToNotify = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            val isTraining = state.workout != null
            LaunchedEffect(isTraining) { if (isTraining && Build.VERSION.SDK_INT >= 33) askToNotify.launch(Manifest.permission.POST_NOTIFICATIONS) }
            WatchRoot(state, model)
        }
    }
}
