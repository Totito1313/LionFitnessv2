package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.LegalPage
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.open
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberPageOpener
import com.schwarckstudio.lionfitness.ui.components.kit.title
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.navigation.Screen
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import java.time.LocalDate
import kotlinx.coroutines.delay

/** Acerca de: la versión, quién la hace y cómo escribirle. */
@Composable
fun LicenseScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val openPage = rememberPageOpener()
    ConfigureTopBar(stringResource(R.string.settings_about_app), onBackClick = { navigator.back() })

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AboutHeader(onAdmin = { navigator.navigate(Screen.Admin()) })
        Spacer(Modifier.height(LionSpace.x28))
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x22)) {
            LionGroup(stringResource(R.string.license_developed_by)) {
                LionRow("Schwarck Studio", icon = UiIcons.Sparkle, subtitle = "Alan Schwarck")
            }
            LionGroup(stringResource(R.string.credits_made)) {
                LionRow(stringResource(R.string.credits_title), icon = UiIcons.Link, subtitle = stringResource(R.string.credits_row), onClick = { navigator.navigate(Screen.Credits) })
            }
            LionGroup(stringResource(R.string.legal_title)) {
                LegalPage.entries.forEachIndexed { index, page ->
                    if (index > 0) RowDivider()
                    LionRow(stringResource(page.title), icon = if (page == LegalPage.Privacy) UiIcons.Lock else UiIcons.Note, onClick = { openPage(page.url) })
                }
            }
            LionGroup(stringResource(R.string.license_contact)) {
                val subject = stringResource(R.string.license_contact_subject)
                val noMail = stringResource(R.string.license_error_no_email_app)
                val noBrowser = stringResource(R.string.license_error_link)
                LionRow(stringResource(R.string.license_email), icon = UiIcons.Mail, onClick = {
                    context.open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")).putExtra(Intent.EXTRA_SUBJECT, subject)) { toasts.show(noMail, LionTone.Warning) }
                })
                RowDivider()
                LionRow(stringResource(R.string.license_telegram), icon = UiIcons.Users, onClick = { context.open(Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM))) { toasts.show(noBrowser, LionTone.Warning) } })
            }
        }
        Spacer(Modifier.height(LionSpace.x22))
        Text(stringResource(R.string.legal_not_medical), Modifier.fillMaxWidth().padding(horizontal = LionSpace.x4), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Spacer(Modifier.height(LionSpace.x22))
        Text(
            stringResource(R.string.license_rights, LocalDate.now().year), Modifier.fillMaxWidth(),
            style = LionType.caption, color = LionTheme.colors.TextSecondary, textAlign = TextAlign.Center
        )
    }
}

/** El nombre y la versión. Varios toques seguidos, o mantenerlo pulsado, abren Administración. */
@Composable
private fun AboutHeader(onAdmin: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        delay(TAP_PAUSE)
        taps = 0
    }
    Column(
        Modifier.pressable(
            { if (++taps >= ADMIN_TAPS) { taps = 0; onAdmin() } }, role = null,
            onLongClickLabel = stringResource(R.string.settings_admin), onLongClick = onAdmin
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(painterResource(R.drawable.ic_launcher_logo), null, Modifier.padding(top = LionSpace.x12).size(190.dp), tint = LionTheme.colors.TextPrimary)
        Spacer(Modifier.height(LionSpace.x16))
        Text(stringResource(R.string.app_name), style = LionType.display, color = LionTheme.colors.TextPrimary)
        Text(stringResource(R.string.license_version_format, BuildConfig.VERSION_NAME), style = LionType.body, color = LionTheme.colors.TextSecondary)
    }
}

private const val ADMIN_TAPS = 5
private const val TAP_PAUSE = 800L
internal const val CONTACT_EMAIL = "soporte@schwarckdev.com"
private const val TELEGRAM = "https://t.me/+gEx5B3jPHu4zM2Ux"
