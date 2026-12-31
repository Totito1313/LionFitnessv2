package com.schwarckstudio.lionfitness.wear

import android.app.Application
import com.schwarckstudio.lionfitness.wear.data.PhoneLink
import com.schwarckstudio.lionfitness.wear.data.Sounds
import com.schwarckstudio.lionfitness.wear.data.WatchStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class WatchApp : Application() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val store by lazy { WatchStore(filesDir) }
    val phone by lazy { PhoneLink(this, store) }
    val sounds by lazy { Sounds(this) }
}
