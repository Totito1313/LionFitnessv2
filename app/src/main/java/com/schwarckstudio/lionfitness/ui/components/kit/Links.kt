package com.schwarckstudio.lionfitness.ui.components.kit

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LegalPage
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

/** Abre otra app, y si no hay ninguna que sepa, lo dice. */
internal fun Context.open(intent: Intent, onNoApp: () -> Unit) = try {
    startActivity(intent)
} catch (e: ActivityNotFoundException) {
    onNoApp()
}

/** Abre una página en el navegador. */
@Composable
fun rememberPageOpener(): (String) -> Unit {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val noBrowser = stringResource(R.string.license_error_link)
    return { url -> context.open(Intent(Intent.ACTION_VIEW, Uri.parse(url))) { toasts.show(noBrowser, LionTone.Warning) } }
}

@get:StringRes
val LegalPage.title: Int
    get() = when (this) {
        LegalPage.Terms -> R.string.legal_terms
        LegalPage.Privacy -> R.string.legal_privacy
    }

/** Lo que se acepta, con las condiciones y la privacidad para tocar. [sentence] las lleva en ese orden: %1$s y %2$s. */
@Composable
fun LegalNote(@StringRes sentence: Int, modifier: Modifier = Modifier, style: TextStyle = LionType.caption, align: TextAlign = TextAlign.Start) {
    val open = rememberPageOpener()
    val names = LegalPage.entries.associateWith { stringResource(it.title) }
    val said = stringResource(sentence, names.getValue(LegalPage.Terms), names.getValue(LegalPage.Privacy))
    val look = TextLinkStyles(SpanStyle(color = LionTheme.colors.TextPrimary, fontWeight = FontWeight.Bold))
    Text(
        buildAnnotatedString {
            append(said)
            names.forEach { (page, name) ->
                val at = said.indexOf(name)
                if (at >= 0) addLink(LinkAnnotation.Clickable(page.name, look) { open(page.url) }, at, at + name.length)
            }
        }, modifier.fillMaxWidth(), color = LionTheme.colors.TextSecondary, style = style, textAlign = align
    )
}
