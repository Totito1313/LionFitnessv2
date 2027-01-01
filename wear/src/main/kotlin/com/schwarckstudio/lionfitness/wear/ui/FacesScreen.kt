package com.schwarckstudio.lionfitness.wear.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.data.Face
import com.schwarckstudio.lionfitness.wear.data.FaceDone
import com.schwarckstudio.lionfitness.wear.data.Faces
import kotlinx.coroutines.launch

private val Face.title: Int
    get() = when (this) {
        Face.Body -> R.string.face_body; Face.Board -> R.string.face_board; Face.Iron -> R.string.face_iron; Face.Depth -> R.string.face_depth
        Face.Figure -> R.string.face_figure; Face.Rings -> R.string.face_rings; Face.Week -> R.string.face_week; Face.Month -> R.string.face_month; Face.Orbit -> R.string.face_orbit
    }
private val Face.picture: Int
    get() = when (this) {
        Face.Body -> R.drawable.face_body; Face.Board -> R.drawable.face_board; Face.Iron -> R.drawable.face_iron; Face.Depth -> R.drawable.face_depth
        Face.Figure -> R.drawable.face_figure; Face.Rings -> R.drawable.face_rings; Face.Week -> R.drawable.face_week; Face.Month -> R.drawable.face_month; Face.Orbit -> R.drawable.face_orbit
    }

/** Las carátulas de la app. Tocar una la pone. */
@Composable
fun FacesScreen(look: Look) = Dial(look, Color.Black) {
    val faces = (LocalContext.current.applicationContext as WatchApp).faces
    val scope = rememberCoroutineScope()
    val feel = LocalFeel.current
    val list = rememberLazyListState()
    var worn by remember { mutableStateOf<Face?>(null) }
    var working by remember { mutableStateOf<Face?>(null) }
    var said by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { worn = faces.worn() }
    fun wear(face: Face) {
        if (working != null) return
        working = face
        said = R.string.face_working
        scope.launch {
            val done = faces.wear(face)
            if (done == FaceDone.Worn) { worn = face; feel?.done() } else feel?.limit()
            said = when (done) { FaceDone.Worn -> R.string.face_worn; FaceDone.Kept -> R.string.face_kept; FaceDone.Failed -> R.string.face_failed }
            working = null
        }
    }
    var asked by remember { mutableStateOf<Face?>(null) }
    // Con permiso se pone sola; sin él queda guardada, y se elige a mano
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { asked?.let(::wear); asked = null }
    Rolling(list, top = 70) {
        item { Say(stringResource(R.string.faces), 30, Modifier.rolls()) }
        item { Say(stringResource(said ?: R.string.faces_note), 25, Modifier.rolls().width(px(350)).semantics { liveRegion = LiveRegionMode.Polite }, look.pale, lines = 4) }
        Face.entries.forEach { face ->
            item(key = face) {
                Column(
                    Modifier.rolls().clickable(role = Role.Button) { feel?.tap(); if (faces.isAllowed) wear(face) else { asked = face; ask.launch(Faces.Permission) } }.padding(vertical = px(8)),
                    Arrangement.spacedBy(px(8)), Alignment.CenterHorizontally
                ) {
                    Image(painterResource(face.picture), null, Modifier.size(px(270)).clip(CircleShape).border(px(if (worn == face) 7 else 3), if (worn == face) Color.White else Color.White.copy(alpha = 0.26f), CircleShape))
                    Say(stringResource(face.title), 30)
                }
            }
        }
    }
    Clock(with = list)
}
