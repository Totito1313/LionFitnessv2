package com.schwarckstudio.lionfitness.domain.model

import com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Alguien en Comunidad: el nombre y el color que eligió enseñar, y nada más de lo suyo. */
@Serializable
data class Person(val id: String, val name: String, val color: String? = null)

/** Quién soy aquí. [code]: con él, otra persona se hace amiga mía. */
@Serializable
data class CommunityMe(val id: String, val name: String, val color: String? = null, val code: String = "", val friends: List<Person> = emptyList(), val blocked: List<Person> = emptyList()) {
    val person: Person get() = Person(id, name, color)
}

@Serializable
data class PostGym(val id: String, val name: String, val color: String? = null)

/** De qué va una publicación. Los tres últimos son de un gimnasio. El nombre es el del servidor. */
enum class PostKind(val key: String) {
    Text("text"), Workout("workout"), Record("record"), Routine("routine"), Badge("badge"), Event("event"), News("news"), Notice("notice");

    companion object {
        /** Lo que publique una versión más nueva se enseña como texto. */
        fun of(key: String): PostKind = entries.find { it.key == key } ?: Text
    }
}

@Serializable
data class FeedItem(
    val id: String, val from: String, val at: String, val kind: String, val title: String? = null, val body: String? = null, val data: JsonObject? = null, @SerialName("starts_at") val startsAt: String? = null,
    val author: Person? = null, val gym: PostGym? = null, val roars: Int = 0, val roared: Boolean = false, val comments: Int = 0, val mine: Boolean = false, val removable: Boolean = false,
    /** De un evento: cuántos van y si voy yo. */
    val going: Int = 0, val goes: Boolean = false
) {
    val type: PostKind get() = PostKind.of(kind)
    val isFromGym: Boolean get() = from == "gym"
    val time: Instant? get() = at.toInstant()
    val starts: Instant? get() = startsAt?.toInstant()

    /** Null si no se entiende: lo manda otro teléfono, y puede ser de otra versión. */
    val workout: PostedWorkout? get() = read(PostKind.Workout, PostedWorkout.serializer())
    val routine: PostedRoutine? get() = read(PostKind.Routine, PostedRoutine.serializer())
    val record: PostedRecord? get() = read(PostKind.Record, PostedRecord.serializer())
    val badge: PostedBadge? get() = read(PostKind.Badge, PostedBadge.serializer())

    private fun <T> read(kind: PostKind, shape: kotlinx.serialization.KSerializer<T>): T? = if (type != kind) null else data?.let { runCatching { Lenient.decodeFromJsonElement(shape, it) }.getOrNull() }
}

private val Lenient = Json { ignoreUnknownKeys = true }
private fun String.toInstant(): Instant? = runCatching { OffsetDateTime.parse(this).toInstant() }.getOrNull()

@Serializable
data class PostComment(val id: String, val at: String, val body: String, val author: Person, val mine: Boolean = false, val removable: Boolean = false) {
    val time: Instant? get() = at.toInstant()
}

/** Los músculos de un entreno, para dibujar el cuerpo en el teléfono de otro. Por su nombre: así una versión distinta entiende los que conozca. */
@Serializable
data class PostedWork(val parts: Map<String, Float> = emptyMap(), val muscles: Map<String, Float> = emptyMap()) {
    fun toWork(): BodyWork {
        val known = parts.mapNotNull { (name, share) -> MusclePart.entries.find { it.name == name }?.let { it to share.coerceIn(0f, MOST) } }.toMap()
        val whole = muscles.mapNotNull { (name, share) -> Muscle.entries.find { it.name == name }?.let { it to share.coerceIn(0f, MOST) } }.toMap()
        return BodyWork(whole, known, whole - known.keys.map { it.muscle }.toSet())
    }

    companion object {
        private const val MOST = 100f
        fun of(work: BodyWork) = PostedWork(work.parts.filterValues { it > 0 }.mapKeys { it.key.name }, work.muscles.filterValues { it > 0 }.mapKeys { it.key.name })
    }
}

/** Un entreno contado: lo que cabe de un vistazo. Las notas, las molestias y cada serie se quedan en casa. [kind]: de qué va, para que lleve el mismo color que en el teléfono de su dueño. */
@Serializable
data class PostedWorkout(val name: String, val minutes: Int, val sets: Int, val kilos: Int = 0, val records: Int = 0, val color: String? = null, val work: PostedWork = PostedWork(), val kind: String? = null)

@Serializable
data class PostedRoutine(val routine: RoutineExportDto, val work: PostedWork = PostedWork(), val kind: String? = null)

@Serializable
data class PostedRecord(@SerialName("exercise_id") val exerciseId: String, val exercise: String, val kilos: Double, val reps: Int)

/** Una insignia ganada: cuál, su nivel y lo que se llevaba. */
@Serializable
data class PostedBadge(val badge: String, val level: Int, val value: Int)

/** Lo que alguien contó esta semana. Lo que no publicó no cuenta ni se sabe. */
@Serializable
data class FriendWeek(val id: String, val name: String, val color: String? = null, val workouts: Int = 0, val minutes: Int = 0, val kilos: Int = 0, val mine: Boolean = false) {
    val person: Person get() = Person(id, name, color)
}

/** Lo que se mide en un reto. El nombre es el del servidor. */
enum class GroupMetric(val key: String) { Days("days"), Kilos("kilos"), Minutes("minutes") }

/** Lo que lleva alguien en un reto: [value], en días, kilos o minutos. */
@Serializable
data class ChallengePerson(val id: String, val name: String, val color: String? = null, val value: Int = 0, val place: Int = 0, val mine: Boolean = false) {
    val person: Person get() = Person(id, name, color)
}

/** Un reto con otros. Con [goal] se junta entre todos; sin él, gana quien más lejos llegue. [top]: los primeros y, siempre, uno mismo. */
@Serializable
data class GroupChallenge(
    val id: String, val title: String, val metric: String, val goal: Int? = null, val starts: String, val ends: String, val author: Person? = null, val gym: PostGym? = null, val joined: Boolean = false, val mine: Boolean = false,
    val removable: Boolean = false, val people: Int = 0, val total: Long = 0, val top: List<ChallengePerson> = emptyList()
) {
    /** Null si lo creó una versión más nueva con algo que esta no sabe contar. */
    val measures: GroupMetric? get() = GroupMetric.entries.find { it.key == metric }
    val first: LocalDate get() = LocalDate.parse(starts)
    val last: LocalDate get() = LocalDate.parse(ends)
    val me: ChallengePerson? get() = top.find { it.mine }
}

/** Lo que otro ha hecho con lo de uno. */
enum class NewsKind(val key: String) { Comment("comment"), Roar("roar"), Friend("friend"), Joined("joined"), Over("over") }

@Serializable
data class CommunityNews(val kind: String, val at: String, val post: String? = null, val title: String? = null, val who: String, val text: String? = null, val many: Int = 1) {
    val type: NewsKind? get() = NewsKind.entries.find { it.key == kind }
}

/** Por qué se denuncia algo. El nombre es el del servidor. */
enum class ReportReason(val key: String) { Spam("spam"), Abuse("abuse"), Nudity("nudity"), Danger("danger"), Other("other") }
