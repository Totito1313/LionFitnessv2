package com.schwarckstudio.lionfitness.ui.components.dialogs

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSpinner
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/** El código para llevar un plan a otro teléfono. El fondo es blanco siempre: así lo leen todas las cámaras. */
@Composable
fun QrCodeDialog(qrBitmap: Bitmap?, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.share_qr_title), subtitle = stringResource(R.string.share_qr_subtitle)) {
        Box(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f).background(LionTheme.colors.Paper, LionShapes.Card).padding(LionSpace.x20),
            contentAlignment = Alignment.Center
        ) {
            if (qrBitmap != null) Image(qrBitmap.asImageBitmap(), stringResource(R.string.share_qr_description), Modifier.fillMaxSize())
            else LionSpinner(color = LionTheme.colors.Ink, size = LionSize.Loader)
        }
    }
}
