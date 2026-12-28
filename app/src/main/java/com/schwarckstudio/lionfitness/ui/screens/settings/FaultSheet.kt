package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.open
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Ofrece enviar el informe de un fallo, por correo y con lo que lleva a la vista. */
@Composable
fun FaultSheet(report: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val subject = stringResource(R.string.fault_subject)
    val noMail = stringResource(R.string.license_error_no_email_app)
    var shows by rememberSaveable { mutableStateOf(false) }
    LionSheet(onDone, title = stringResource(R.string.fault_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Text(stringResource(R.string.fault_text), Modifier.padding(bottom = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.body)
            if (shows) SelectionContainer(Modifier.fillMaxWidth().clip(LionShapes.Cell).background(LionTheme.colors.Cell).heightIn(max = ReportHeight).fadingVerticalScroll().padding(LionSpace.x14)) {
                Text(report, color = LionTheme.colors.TextSecondary, style = LionType.caption)
            }
            LionButton(stringResource(R.string.fault_send), {
                context.open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")).putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, report)) { toasts.show(noMail, LionTone.Warning) }
                onDone()
            }, Modifier.fillMaxWidth())
            LionButton(stringResource(if (shows) R.string.fault_hide else R.string.fault_see), { shows = !shows }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
        }
    }
}

private val ReportHeight = 240.dp
