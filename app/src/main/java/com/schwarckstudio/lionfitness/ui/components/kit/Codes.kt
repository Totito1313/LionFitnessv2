package com.schwarckstudio.lionfitness.ui.components.kit

import android.graphics.Bitmap
import android.util.Log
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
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

/**
 * Abre la cámara de Google para leer un código. No pide permiso: la app no ve la cámara, solo lo que se leyó.
 * El lector es un módulo que Google Play baja aparte. En un teléfono que aún no lo tiene se pide, se dice, y la cámara se abre sola en cuanto llega.
 */
@Composable
fun rememberCodeScanner(onRead: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val failed = stringResource(R.string.scan_failed)
    val preparing = stringResource(R.string.scan_preparing)
    val read by rememberUpdatedState(onRead)
    val scope = rememberCoroutineScope()
    return remember(context, toasts, failed, preparing) {
        val scanner = GmsBarcodeScanning.getClient(context)
        val modules = ModuleInstall.getClient(context)
        var waiting: Job? = null
        suspend fun isHere(): Boolean = modules.areModulesAvailable(scanner).await().areModulesAvailable()
        val open: () -> Unit = {
            if (waiting?.isActive != true) waiting = scope.launch {
                try {
                    if (!isHere()) {
                        toasts.show(preparing, LionTone.Neutral)
                        modules.installModules(ModuleInstallRequest.newBuilder().addApi(scanner).build()).await()
                        // Se pregunta en vez de esperar su aviso: al instalarlo, Google reinicia su servicio y el aviso se pierde
                        withTimeout(PATIENCE) { while (!isHere()) delay(LOOK_AGAIN) }
                    }
                    read(scanner.startScan().await().rawValue.orEmpty())
                } catch (e: TimeoutCancellationException) {
                    toasts.show(failed, LionTone.Warning)
                } catch (e: CancellationException) {
                    // Cerró la cámara sin leer nada
                    throw e
                } catch (e: Exception) {
                    Log.w("Codes", "Sin cámara: ${e.javaClass.simpleName}")
                    toasts.show(failed, LionTone.Warning)
                }
            }
        }
        open
    }
}

private const val PATIENCE = 120_000L
private const val LOOK_AGAIN = 2_000L
