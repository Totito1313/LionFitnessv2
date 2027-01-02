package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.util.inLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Un gimnasio, como lo cuenta él mismo. */
@Serializable
data class Gym(
    val id: String, val name: String, val city: String? = null, val about: String? = null, val address: String? = null, val phone: String? = null, val website: String? = null, val hours: String? = null,
    val color: String? = null, @SerialName("logo_url") val logoUrl: String? = null, val verified: Boolean = false
)

/** Lo que hace alguien en el gimnasio que lleva. El nombre es el del servidor. */
enum class GymRole(val key: String, private val es: String, private val en: String) {
    Owner("owner", "Dueño", "Owner"), Desk("desk", "Recepción", "Front desk"), Coach("coach", "Entrenador", "Coach");

    val label: String get() = inLanguage(es, en)

    /** Publica y lleva a los socios. */
    val runsIt: Boolean get() = this != Coach

    /** Ve lo que los socios quieren enseñar. */
    val seesTraining: Boolean get() = this != Desk

    companion object {
        fun of(key: String?): GymRole? = entries.find { it.key == key }
    }
}

enum class MembershipState { Active, EndsSoon, Ended, Paused }

/** Cuántos días antes se avisa de que se acaba. */
const val ENDS_SOON_DAYS = 7L

@Serializable
data class Membership(
    val id: String = "", val name: String = "", val plan: String? = null, @SerialName("started_on") val startedOn: String? = null, @SerialName("expires_on") val expiresOn: String? = null, val paused: Boolean = false,
    @SerialName("user_id") val userId: String? = null, @SerialName("join_code") val joinCode: String? = null
) {
    val ends: LocalDate? get() = expiresOn?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    /** El último día todavía vale. Sin fecha no vence. */
    fun state(today: LocalDate): MembershipState {
        val ends = ends
        return when {
            paused -> MembershipState.Paused
            ends == null -> MembershipState.Active
            ends < today -> MembershipState.Ended
            ChronoUnit.DAYS.between(today, ends) <= ENDS_SOON_DAYS -> MembershipState.EndsSoon
            else -> MembershipState.Active
        }
    }

    /** Los días que quedan, contando hoy como el último si vence hoy (0). Negativo si ya venció; null si no vence. */
    fun daysLeft(today: LocalDate): Int? = ends?.let { ChronoUnit.DAYS.between(today, it).toInt() }
}

enum class GymPostKind(val key: String) { Event("event"), News("news"), Notice("notice");
    companion object { fun of(key: String): GymPostKind = entries.find { it.key == key } ?: News }
}

@Serializable
data class GymPost(
    val id: String, @SerialName("gym_id") val gymId: String = "", val kind: String = GymPostKind.News.key, val title: String, val body: String? = null, @SerialName("starts_at") val startsAt: String? = null, @SerialName("ends_at") val endsAt: String? = null,
    @SerialName("members_only") val membersOnly: Boolean = false, @SerialName("created_at") val createdAt: String? = null
) {
    val type: GymPostKind get() = GymPostKind.of(kind)
    val starts: Instant? get() = startsAt.toInstant()
    val ends: Instant? get() = endsAt.toInstant()
    val created: Instant? get() = createdAt.toInstant()

    private fun String?.toInstant(): Instant? = this?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }
}

/** Un gimnasio con lo que uno es en él y lo que ha publicado. */
@Serializable
data class MyGym(val gym: Gym, val role: String? = null, val membership: Membership? = null, val shares: Boolean = false, val posts: List<GymPost> = emptyList()) {
    val staff: GymRole? get() = GymRole.of(role)

    /** Lo que viene, de lo más cercano a lo más lejano. */
    fun events(now: Instant): List<GymPost> = posts.filter { it.type == GymPostKind.Event && (it.ends ?: it.starts)?.let { end -> end >= now } == true }.sortedBy { it.starts }

    /** Avisos y noticias, lo último primero. */
    val news: List<GymPost> get() = posts.filter { it.type != GymPostKind.Event }.sortedByDescending { it.created }
}

/** Lo que una persona le enseña a su gimnasio: cada cosa, si quiere. */
@Serializable
data class GymShare(val days: Boolean = true, val volume: Boolean = false, val records: Boolean = false) {
    val isEmpty: Boolean get() = !days && !volume && !records
}

/** El resumen que recibe el gimnasio. Lo que no se comparte no viaja: va vacío. */
@Serializable
data class GymSummary(
    /** Los días que entrenó cada una de las últimas semanas, la última al final. */
    val days: List<Int>? = null,
    /** Los kilos movidos en esas semanas. */
    val volume: List<Int>? = null,
    val records: List<GymRecord>? = null,
    @SerialName("last_day") val lastDay: String? = null
)

@Serializable
data class GymRecord(val exercise: String, val kilos: Double, val reps: Int, val day: String, @SerialName("exercise_id") val exerciseId: String? = null)

/** Lo de un socio que quiso enseñarlo. */
@Serializable
data class SharedTraining(@SerialName("user_id") val userId: String, val name: String, val summary: GymSummary = GymSummary(), @SerialName("updated_at") val updatedAt: String? = null)

fun Instant.localDate(): LocalDate = atZone(ZoneId.systemDefault()).toLocalDate()
