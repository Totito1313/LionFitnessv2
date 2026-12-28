package com.schwarckstudio.lionfitness.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionRowGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.open
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Con qué permiso se usa algo. [file]: su texto, que viaja con la app; null si no pone condiciones o se lee en su página. */
enum class License(val label: String, val file: String?) {
    Apache("Apache 2.0", "apache"), Mit("MIT", "mit"), Bsd("BSD 3", "bsd"), Ofl("SIL Open Font 1.1", "ofl"), PublicDomain("Dominio público", null), Google("Google", null)
}

/** Algo hecho por otros que lleva la app. [by]: de quién es, como pide su licencia. */
class Credit(val name: String, val by: String, val license: License, val url: String)

enum class CreditGroup(@StringRes val title: Int, val credits: List<Credit>) {
    Data(
        R.string.credits_data, listOf(
            Credit("Free Exercise DB", "yuhonas, wrkout/exercises.json", License.PublicDomain, "https://github.com/yuhonas/free-exercise-db"),
            Credit("OpenPowerlifting", "The OpenPowerlifting Project", License.PublicDomain, "https://www.openpowerlifting.org")
        )
    ),
    Fonts(
        R.string.credits_fonts, listOf(
            Credit("Anton", "© 2020 The Anton Project Authors", License.Ofl, "https://github.com/googlefonts/AntonFont"),
            Credit("Quicksand", "© 2019 The Quicksand Project Authors", License.Ofl, "https://github.com/andrew-paglinawan/QuicksandFamily"),
            Credit("Bebas Neue", "© 2019 The Bebas Neue Project Authors", License.Ofl, "https://github.com/dharmatype/Bebas-Neue"),
            Credit("Barlow", "© 2017 The Barlow Project Authors", License.Ofl, "https://github.com/jpt/barlow")
        )
    ),
    Libraries(
        R.string.credits_libraries, listOf(
            Credit("AndroidX, Jetpack Compose", "The Android Open Source Project", License.Apache, "https://developer.android.com/jetpack/androidx"),
            Credit("Kotlin, coroutines, serialization", "JetBrains", License.Apache, "https://kotlinlang.org"),
            Credit("Dagger, Hilt", "The Dagger Authors", License.Apache, "https://dagger.dev"),
            Credit("Haze", "Chris Banes", License.Apache, "https://github.com/chrisbanes/haze"),
            Credit("Reorderable", "Calvin Liang", License.Apache, "https://github.com/Calvin-LL/Reorderable"),
            Credit("Coil", "Coil Contributors", License.Apache, "https://github.com/coil-kt/coil"),
            Credit("supabase-kt", "© 2025 Jan Tennert", License.Mit, "https://github.com/supabase-community/supabase-kt"),
            Credit("Ktor", "JetBrains", License.Apache, "https://ktor.io"),
            Credit("OkHttp, Okio", "Square, Inc.", License.Apache, "https://square.github.io/okhttp"),
            Credit("ZXing", "ZXing authors", License.Apache, "https://github.com/zxing/zxing"),
            Credit("Accompanist, Guava, Material", "Google LLC", License.Apache, "https://github.com/google"),
            Credit("Multiplatform Settings", "Russell Wolf", License.Apache, "https://github.com/russhwolf/multiplatform-settings"),
            Credit("Kermit, Stately", "Touchlab", License.Apache, "https://github.com/touchlab"),
            Credit("cryptography-kotlin", "Oleg Yukhnevich", License.Apache, "https://github.com/whyoleg/cryptography-kotlin"),
            Credit("kaml, SnakeYAML Engine KMP", "Charles Korn, Krzeminski", License.Apache, "https://github.com/charleskorn/kaml"),
            Credit("urlencoder", "Erik C. Thauvin", License.Apache, "https://github.com/ethauvin/urlencoder"),
            Credit("SLF4J", "© 2004-2022 QOS.ch Sarl", License.Mit, "https://www.slf4j.org"),
            Credit("Checker Framework", "© The Checker Framework developers", License.Mit, "https://checkerframework.org"),
            Credit("Protocol Buffers", "© 2008 Google Inc.", License.Bsd, "https://github.com/protocolbuffers/protobuf"),
            Credit("Google Play services, ML Kit", "Google LLC", License.Google, "https://developers.google.com/ml-kit/terms")
        )
    )
}

/** Lo que han hecho otros y lleva la app, con su licencia. Los textos viajan con ella: se leen sin conexión. */
@Composable
fun CreditsScreen() {
    val navigator = LocalNavigator.current
    ConfigureTopBar(stringResource(R.string.credits_title), onBackClick = { navigator.back() })
    var opened by remember { mutableStateOf<Credit?>(null) }
    opened?.let { CreditSheet(it) { opened = null } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x22)) {
        Text(stringResource(R.string.credits_note), Modifier.padding(horizontal = LionSpace.x4), LionTheme.colors.TextSecondary, style = LionType.body)
        CreditGroup.entries.forEach { group ->
            LionRowGroup(stringResource(group.title)) {
                group.credits.forEachIndexed { index, credit ->
                    if (index > 0) RowDivider()
                    LionRow(credit.name, subtitle = "${credit.by} · ${credit.license.shown()}", onClick = { opened = credit })
                }
            }
        }
    }
}

@Composable
private fun License.shown(): String = if (this == License.PublicDomain) stringResource(R.string.credits_public) else if (this == License.Google) stringResource(R.string.credits_google) else label

@Composable
private fun CreditSheet(credit: Credit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val toasts = LocalToasts.current
    val noBrowser = stringResource(R.string.license_error_link)
    val text by produceState<String?>(null, credit) { value = credit.license.file?.let { withContext(Dispatchers.IO) { context.licenseText(it) } } }
    LionSheet(onDismiss, title = credit.name, subtitle = "${credit.by} · ${credit.license.shown()}", scrolls = false) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            SelectionContainer(Modifier.weight(1f, fill = false).fillMaxWidth().fadingVerticalScroll()) {
                Text(text ?: stringResource(if (credit.license == License.Google) R.string.credits_google_note else R.string.credits_public_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            }
            LionButton(stringResource(R.string.credits_open), {
                context.open(Intent(Intent.ACTION_VIEW, Uri.parse(credit.url))) { toasts.show(noBrowser, LionTone.Warning) }
            }, Modifier.fillMaxWidth(), LionButtonStyle.Secondary)
        }
    }
}

private fun Context.licenseText(file: String): String = assets.open("licenses/$file.txt").bufferedReader().use { it.readText() }
