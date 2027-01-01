package com.schwarckstudio.lionfitness.ui.screens.onboarding

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTone
import com.schwarckstudio.lionfitness.ui.components.kit.LocalToasts
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.navigation.LightStatusIcons
import com.schwarckstudio.lionfitness.ui.screens.bring.rememberBringHistory
import com.schwarckstudio.lionfitness.ui.screens.settings.BackupTask
import com.schwarckstudio.lionfitness.ui.screens.settings.BackupViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Lo primero que se ve: a qué se viene. Empezar no pide cuenta; quien ya la usaba trae lo suyo. */
@Composable
fun GetStartedScreen(onStart: () -> Unit, onAccount: () -> Unit, onRestored: () -> Unit, viewModel: GetStartedViewModel = hiltViewModel()) {
    val color = LionTheme.colors.RoutinePush.asGround()
    val ink = LionTheme.colors.OnDark
    var asks by rememberSaveable { mutableStateOf(false) }
    LightStatusIcons(true)
    Box(Modifier.fillMaxSize().background(color)) {
        BodyPoster(Whole, PosterBody, Modifier.fillMaxSize(), RoutineKind.Push, focusY = 0.34f)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.46f to color.copy(alpha = 0f), 0.7f to color)))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = LionSpace.x16, vertical = LionSpace.x14)) {
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.start_title), Modifier.padding(horizontal = LionSpace.x8).semantics { heading() }, ink, style = LionType.hero)
            Text(stringResource(R.string.start_subtitle), Modifier.padding(horizontal = LionSpace.x8).padding(top = LionSpace.x8, bottom = LionSpace.x24), ink, style = LionType.body.copy(fontWeight = FontWeight.Medium))
            LionButton(stringResource(R.string.onboarding_get_started), { viewModel.begin(asGuest = true, isDone = false, onStart) }, Modifier.fillMaxWidth(), style = LionButtonStyle.OnHero)
            LionButton(stringResource(R.string.start_used), { asks = true }, Modifier.fillMaxWidth().padding(top = LionSpace.x8), LionButtonStyle.OnHeroSoft)
            Text(stringResource(R.string.start_private), Modifier.fillMaxWidth().padding(top = LionSpace.x14), ink, style = LionType.secondary, textAlign = TextAlign.Center)
        }
    }
    if (asks) OriginSheet({ asks = false }, onAccount = { viewModel.begin(asGuest = false, isDone = true, onAccount) }, onBrought = { viewModel.begin(asGuest = true, isDone = false, onStart) }, onRestored = { viewModel.begin(asGuest = true, isDone = true, onRestored) })
}

private val PosterBody = 1180.dp
private val Whole = BodyWork.ofMuscles(
    mapOf(Muscle.CHEST to 1f, Muscle.ABDOMINALS to 1f, Muscle.DELTS to 0.5f, Muscle.BICEPS to 0.5f, Muscle.FOREARMS to 0.5f, Muscle.OBLIQUES to 0.5f, Muscle.QUADS to 0.5f)
)

/** De dónde se viene, para no empezar de cero. */
@Composable
private fun OriginSheet(onClose: () -> Unit, onAccount: () -> Unit, onBrought: () -> Unit, onRestored: () -> Unit, backups: BackupViewModel = hiltViewModel()) {
    val state by backups.uiState.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val open = rememberLauncherForActivityResult(OpenDocument()) { uri -> uri?.let(backups::open) }
    val noFiles = stringResource(R.string.backup_no_file_app)
    // Aquí no hay nada que sustituir: en cuanto se sabe que la copia vale, se recupera
    LaunchedEffect(state.offer) { if (state.offer != null) backups.restore() }
    val message = state.message
    val said = message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message == null || said == null) return@LaunchedEffect
        val isDone = message == R.string.backup_restored
        toasts.show(said, if (isDone) LionTone.Success else LionTone.Warning)
        backups.messageShown()
        if (isDone) onRestored()
    }
    LionSheet(onClose, title = stringResource(R.string.start_origin_title), subtitle = stringResource(R.string.start_origin_note)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Origin(UiIcons.ArrowDown, LionTheme.colors.RoutineCore, stringResource(R.string.start_origin_copy), stringResource(if (state.running == BackupTask.Restore) R.string.backup_working else R.string.start_origin_copy_note)) {
                try { open.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) } catch (e: ActivityNotFoundException) { toasts.show(noFiles, LionTone.Warning) }
            }
            // Con el historial puesto faltan aún las preguntas: el plan sale mejor sabiendo lo que se levanta
            val bring = rememberBringHistory(onDone = onBrought)
            Origin(UiIcons.History, LionTheme.colors.RoutineLegs, stringResource(R.string.start_origin_apps), stringResource(if (bring.isWorking) R.string.backup_working else R.string.start_origin_apps_note)) { if (!bring.isWorking) bring.start() }
            Origin(UiIcons.User, LionTheme.colors.RoutinePush, stringResource(R.string.start_origin_account), stringResource(R.string.start_origin_account_note), onAccount)
        }
    }
}

@Composable
private fun Origin(icon: ImageVector, color: Color, title: String, note: String, onClick: () -> Unit) = LionPill(onClick = onClick) {
    PillHeader(title, note, trailing = { Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Row), LionTheme.colors.TextTertiary) }) { IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color) }
}
