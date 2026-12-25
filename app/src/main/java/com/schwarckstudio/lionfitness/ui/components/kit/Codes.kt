package com.schwarckstudio.lionfitness.ui.components.kit

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Un código para que lo lea otro teléfono y, debajo, en letras, por si la cámara no puede. */
@Composable
fun QrCard(content: String, spoken: String, description: String, modifier: Modifier = Modifier, draw: suspend (String) -> Bitmap?) = Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    val picture by produceState<Bitmap?>(null, content) { value = draw(content) }
    // En blanco también de noche: muchas cámaras no leen un código al revés
    // El código ya trae su margen blanco
    Box(Modifier.widthIn(max = LionSize.Tile * 3).fillMaxWidth().aspectRatio(1f).clip(LionShapes.Card).background(LionTheme.colors.Paper), Alignment.Center) {
        picture?.let { Image(it.asImageBitmap(), description, Modifier.fillMaxSize()) } ?: LionSpinner(color = LionTheme.colors.Ink, size = LionSize.Loader)
    }
    Text(spoken, Modifier.padding(top = LionSpace.x10), LionTheme.colors.TextPrimary, style = LionType.section, textAlign = TextAlign.Center)
}

/** Abre la cámara de Google para leer un código. No pide permiso: la app no ve la cámara, solo lo que se leyó. */
@Composable
fun rememberCodeScanner(onRead: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val failed = stringResource(R.string.plans_scan_failed)
    val read by rememberUpdatedState(onRead)
    return remember(context, toasts, failed) {
        {
            GmsBarcodeScanning.getClient(context).startScan().addOnSuccessListener { read(it.rawValue.orEmpty()) }.addOnFailureListener { toasts.show(failed, LionTone.Warning) }
            Unit
        }
    }
}
