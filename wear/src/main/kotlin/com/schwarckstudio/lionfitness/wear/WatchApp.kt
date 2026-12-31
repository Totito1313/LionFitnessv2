package com.schwarckstudio.lionfitness.wear

import android.app.Application
import com.schwarckstudio.lionfitness.wear.data.LiveLink
import com.schwarckstudio.lionfitness.wear.data.Looks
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
    val looks by lazy { Looks(this) }
    val live by lazy { LiveLink(this, store) }
}
