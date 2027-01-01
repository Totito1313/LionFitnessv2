package com.schwarckstudio.lionfitness.wear

import android.app.Application
import com.schwarckstudio.lionfitness.wear.data.Faces
import com.schwarckstudio.lionfitness.wear.data.Heart
import com.schwarckstudio.lionfitness.wear.data.LiveLink
import com.schwarckstudio.lionfitness.wear.data.Looks
import com.schwarckstudio.lionfitness.wear.data.PhoneLink
import com.schwarckstudio.lionfitness.wear.data.Sounds
import com.schwarckstudio.lionfitness.wear.data.Tours
import com.schwarckstudio.lionfitness.wear.data.WatchStore
import com.schwarckstudio.lionfitness.wear.surfaces.Surfaces
import com.schwarckstudio.lionfitness.wear.ui.Weigh
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WatchApp : Application() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val store by lazy { WatchStore(filesDir) }
    val phone by lazy { PhoneLink(this, store) }
    val heart by lazy { Heart(this) }
    val looks by lazy { Looks(this, scope) }
    val sounds by lazy { Sounds(this, looks) }
    val faces by lazy { Faces(this) }
    val tours by lazy { Tours(this) }
    val live by lazy { LiveLink(this, store) }

    override fun onCreate() {
        super.onCreate()
        scope.launch { store.plan.collect { Weigh.inPounds = it?.isPounds == true } }
        scope.launch { Surfaces(this@WatchApp).follow() }
        scope.launch { faces.refresh() }
    }
}
