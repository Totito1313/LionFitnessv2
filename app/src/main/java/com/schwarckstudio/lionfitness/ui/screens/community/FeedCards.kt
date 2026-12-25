package com.schwarckstudio.lionfitness.ui.screens.community

import android.text.format.DateUtils
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.model.FeedItem
import com.schwarckstudio.lionfitness.domain.model.Person
import com.schwarckstudio.lionfitness.domain.model.PostGym
import com.schwarckstudio.lionfitness.domain.model.PostKind
import com.schwarckstudio.lionfitness.domain.model.PostedRecord
import com.schwarckstudio.lionfitness.domain.model.PostedRoutine
import com.schwarckstudio.lionfitness.domain.model.PostedWorkout
import com.schwarckstudio.lionfitness.ui.components.exercises.PosterBodies
import com.schwarckstudio.lionfitness.ui.components.exercises.routineColor
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightWord
import java.time.Instant

/** Lo que se puede hacer con una publicación. */
internal class FeedActions(val onRoar: (FeedItem) -> Unit, val onComments: (FeedItem) -> Unit, val onMenu: (FeedItem) -> Unit, val onKeep: (PostedRoutine) -> Unit, val onGym: (id: String) -> Unit)

/** Una publicación: quién, qué cuenta y, debajo, el rugido y los comentarios. */
@Composable
internal fun FeedCard(item: FeedItem, actions: FeedActions) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
    val gym = item.gym
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (item.isFromGym && gym != null) IconCircle(UiIcons.Gym, Modifier.pressable({ actions.onGym(gym.id) }), LionTheme.colors.OnDark, LionSize.Medium, gym.tint()) else item.author?.let { Avatar(it, LionSize.Medium) }
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(if (item.isFromGym) gym?.name.orEmpty() else item.author?.name.orEmpty(), color = LionTheme.colors.TextPrimary, style = LionType.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOfNotNull(gym?.name?.takeIf { !item.isFromGym }, item.time?.let { ago(it) }).joinToString(" · "), color = LionTheme.colors.TextSecondary, style = LionType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (!item.isFromGym) LionIconButton(UiIcons.More, stringResource(R.string.content_desc_more), { actions.onMenu(item) }, size = LionSize.Medium, background = Color.Transparent, tint = LionTheme.colors.TextSecondary)
    }
    if (item.isFromGym) GymSaid(item)
    else {
        item.body?.let { Text(it, color = LionTheme.colors.TextPrimary, style = LionType.body) }
        item.workout?.let { WorkoutPoster(it) }
        item.record?.let { RecordPoster(it) }
        item.routine?.let { RoutinePoster(it) { actions.onKeep(it) } }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val haptics = rememberLionHaptics()
            FootPill(UiIcons.Roar, item.roars, stringResource(R.string.feed_roar), item.roared) { if (!item.roared) haptics.roar(); actions.onRoar(item) }
            FootPill(UiIcons.Community, item.comments, stringResource(R.string.feed_comments), false) { actions.onComments(item) }
        }
    }
}

/** Un botón del pie, con su cuenta al lado. */
@Composable
private fun FootPill(icon: ImageVector, count: Int, label: String, isOn: Boolean, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val ink by animateColorAsState(if (isOn) colors.GoldText else colors.TextSecondary, label = "foot")
    Row(
        Modifier.pressable(onClick).heightIn(min = LionSize.Medium).clip(LionShapes.Pill).background(if (isOn) colors.GoldText.copy(alpha = LionVeil.Soft) else colors.Cell).padding(horizontal = LionSpace.x14)
            .semantics(mergeDescendants = true) { contentDescription = "$label, $count" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)
    ) {
        Icon(icon, null, Modifier.size(LionIcon.Row), ink)
        if (count > 0) Text(count.toString(), Modifier.clearAndSetSemantics {}, ink, style = LionType.control.copy(fontWeight = FontWeight.Bold))
    }
}

/** Lo que publica un gimnasio: un evento con su día, una noticia o un aviso. */
@Composable
private fun GymSaid(item: FeedItem) {
    item.title?.let { Text(it, color = LionTheme.colors.TextPrimary, style = LionType.section) }
    item.starts?.takeIf { item.type == PostKind.Event }?.let { start ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            Icon(UiIcons.Calendar, null, Modifier.size(LionIcon.Row), LionTheme.colors.AccentText)
            Text(start.dayAndTime(appLocale), color = LionTheme.colors.AccentText, style = LionType.body.copy(fontWeight = FontWeight.Bold))
        }
    }
    item.body?.let { Text(it, color = LionTheme.colors.TextSecondary, style = LionType.body) }
}

/** El entreno, en su cartel: el nombre, sus cifras y el cuerpo con lo que trabajó. */
@Composable
internal fun WorkoutPoster(post: PostedWorkout) {
    val work = remember(post) { post.work.toWork() }
    val color = routineColor(post.color, remember(work) { kindOf(listOf(work to 1)) })
    val ink = LionTheme.colors.OnDark
    Box(Modifier.fillMaxWidth().clip(LionShapes.Card).background(color)) {
        Row(Modifier.fillMaxWidth().padding(LionSpace.x16), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(post.name, color = ink, style = LionType.section, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val isLifted = post.kilos > 0
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    Text(if (isLifted) post.kilos.toDouble().localWeight(0) else post.sets.toString(), color = ink, style = LionType.figure, maxLines = 1)
                    Text(if (isLifted) weightWord() else pluralStringResource(R.plurals.train_sets_word, post.sets), Modifier.padding(bottom = LionSpace.x4), ink, style = LionType.body.copy(fontWeight = FontWeight.Bold))
                }
                Text(
                    listOfNotNull(pluralStringResource(R.plurals.feed_sets, post.sets, post.sets).takeIf { isLifted }, durationText(post.minutes * 60L)).joinToString(" · "), color = ink,
                    style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold)
                )
                if (post.records > 0) Row(Modifier.padding(top = LionSpace.x4), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    Icon(UiIcons.Trophy, null, Modifier.size(LionIcon.Row), ink)
                    Text(pluralStringResource(R.plurals.profile_records, post.records, post.records), color = ink, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
                }
            }
            if (!work.isEmpty) PosterBodies(work, Modifier.height(LionSize.Tile * 1.8f))
        }
    }
}

@Composable
internal fun RecordPoster(post: PostedRecord) = Row(
    Modifier.fillMaxWidth().clip(LionShapes.Card).background(LionTheme.colors.GoldText.copy(alpha = LionVeil.Soft)).padding(LionSpace.x16), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)
) {
    Icon(UiIcons.Trophy, null, Modifier.size(LionSize.Medium), LionTheme.colors.GoldText)
    Column {
        Text("${post.kilos.weighed()} × ${post.reps}", color = LionTheme.colors.TextPrimary, style = LionType.headline)
        Text(stringResource(R.string.feed_record, post.exercise), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
    }
}

/** Una rutina que alguien pasa. Con [onKeep], se puede guardar. */
@Composable
internal fun RoutinePoster(post: PostedRoutine, onKeep: (() -> Unit)?) {
    val work = remember(post) { post.work.toWork() }
    val ink = LionTheme.colors.OnDark
    val color = routineColor(post.routine.color, remember(work) { kindOf(listOf(work to 1)) })
    Column(Modifier.fillMaxWidth().clip(LionShapes.Card).background(color).padding(LionSpace.x16), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(post.routine.name, color = ink, style = LionType.section, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val exercises = post.routine.exercises
                Text(pluralStringResource(R.plurals.feed_exercises, exercises.size, exercises.size), color = ink, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
                Text(exercises.sortedBy { it.orderIndex }.take(3).joinToString(", ") { it.exerciseName }, color = ink, style = LionType.secondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (!work.isEmpty) PosterBodies(work, Modifier.height(LionSize.Tile * 1.6f))
        }
        if (onKeep != null) PosterPill(onKeep, Modifier.fillMaxWidth(), filled = true) { on ->
            Icon(UiIcons.Save, null, Modifier.size(LionIcon.Row), on)
            Text(stringResource(R.string.feed_keep), color = on, style = LionType.body.copy(fontWeight = FontWeight.Bold))
        }
    }
}

/** Su inicial, sobre su color. */
@Composable
internal fun Avatar(person: Person, size: Dp = LionSize.Thumb) = Box(Modifier.size(size).background(person.color?.let(::parseHexColor) ?: LionTheme.colors.RoutinePush, CircleShape).clearAndSetSemantics {}, Alignment.Center) {
    Text(person.name.trim().take(1).uppercase(), color = LionTheme.colors.OnDark, style = (if (size < LionSize.Thumb) LionType.title else LionType.section).copy(fontWeight = FontWeight.Bold))
}

@Composable
internal fun PostGym.tint(): Color = color?.let(::parseHexColor) ?: LionTheme.colors.RoutinePush

/** «hace 5 minutos», «ayer». */
@Composable
internal fun ago(time: Instant): String {
    val context = LocalContext.current
    if (System.currentTimeMillis() - time.toEpochMilli() < DateUtils.MINUTE_IN_MILLIS) return stringResource(R.string.feed_now)
    return remember(time) { DateUtils.getRelativeDateTimeString(context, time.toEpochMilli().coerceAtMost(System.currentTimeMillis()), DateUtils.MINUTE_IN_MILLIS, DateUtils.WEEK_IN_MILLIS, 0).toString().substringBeforeLast(",").trim() }
}
