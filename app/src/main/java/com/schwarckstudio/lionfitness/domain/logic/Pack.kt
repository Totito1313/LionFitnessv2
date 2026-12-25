package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.dto.export.RoutineExportDto
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.Mark
import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Qué está haciendo alguien de la manada. [Waiting]: está en la sala y aún no entrena. [Gone]: se va. */
@Serializable
enum class PackMood { @SerialName("set") Set, @SerialName("rest") Rest, @SerialName("paused") Paused, @SerialName("done") Done, @SerialName("waiting") Waiting, @SerialName("gone") Gone }

/**
 * Lo que cada teléfono cuenta de sí mismo. Va entero cada vez, así que perderse uno no importa: el siguiente lo arregla. El descanso viaja como los segundos que quedaban al mandarlo: los
 * relojes de dos teléfonos nunca van iguales.
 */
@Serializable
data class PackStatus(
    val id: String, val name: String, val mood: PackMood, val exerciseId: String? = null, val exercise: String? = null, val set: Int = 0, val sets: Int = 0, val done: Int = 0, val total: Int = 0,
    @SerialName("rest") val restLeft: Int = 0,
    /** Lo último que levantó, solo si quiere enseñarlo. */
    val weight: Double? = null, val reps: Int? = null,
    /** Va subiendo: uno que llega tarde no pisa al más nuevo. */
    val seq: Long = 0
)

/** Un rugido, y de quién. */
@Serializable
data class PackRoar(val id: String, val name: String)

/** El entreno de quien abrió la sala, para hacer lo mismo. [from]: quién es en la sala. */
@Serializable
data class PackPlan(val from: String, val name: String, val routine: RoutineExportDto)

/** Un compañero, visto desde aquí. */
data class PackMate(val status: PackStatus, val heardAt: Long) {
    /** Lo que le queda de descanso ahora mismo. */
    fun restLeft(now: Long): Int = if (status.mood != PackMood.Rest) 0 else (status.restLeft - ((now - heardAt) / 1000).toInt()).coerceAtLeast(0)

    /** Hace rato que no se sabe nada de él: se le fue la señal o cerró la app. */
    fun isSilent(now: Long): Boolean = status.mood != PackMood.Done && now - heardAt > SILENT_MILLIS

    companion object {
        const val SILENT_MILLIS = 90_000L
    }
}

object Pack {
    /** Más no caben alrededor de una máquina, ni en la franja. */
    const val MOST = 8

    /** Lo que lleva el QR de una sala. */
    const val LINK = "lionfitness://pack/"
    private val Room = Regex("[A-Z2-9]{8}")
    private const val LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun newRoom(random: kotlin.random.Random = kotlin.random.Random(java.security.SecureRandom().nextLong())): String = String(CharArray(8) { LETTERS[random.nextInt(LETTERS.length)] })

    /** La sala de un código leído o escrito; null si no es uno. */
    fun roomOf(text: String): String? = text.trim().removePrefix(LINK).uppercase().filter { it.isLetterOrDigit() }.takeIf(Room::matches)

    /** Lo que se cuenta de un entreno. [showsWeight]: enseñar también lo que se levanta. */
    fun statusOf(state: ActiveWorkoutState, id: String, name: String, showsWeight: Boolean, seq: Long): PackStatus {
        if (state.isFinished || !state.isActive) return PackStatus(id, name, if (state.isFinished) PackMood.Done else PackMood.Waiting, done = state.completedSets, total = state.completedSets, seq = seq)
        val next = state.next
        val last = state.lastDone?.takeIf { showsWeight }?.let { it.exercise.sets[it.index].toLog(it.exercise.measure) }
        return PackStatus(
            id, name, if (state.isPaused) PackMood.Paused else if (state.isRestTimerRunning) PackMood.Rest else if (next == null && state.completedSets > 0) PackMood.Done else PackMood.Set,
            next?.exercise?.exerciseId, next?.exercise?.exerciseName, (next?.index ?: -1) + 1, next?.exercise?.sets?.size ?: 0, state.completedSets, state.completedSets + state.pendingSets,
            if (state.isRestTimerRunning) state.restTimeRemaining else 0, last?.weight?.takeIf { it > 0 }, last?.reps?.takeIf { it > 0 }, seq
        )
    }

    /** Con lo que acaba de llegar. Lo propio, lo viejo y lo que ya no cabe se deja pasar. */
    fun hear(mates: Map<String, PackMate>, status: PackStatus, me: String, now: Long): Map<String, PackMate> {
        if (status.id == me || status.id.isBlank() || !status.isSane) return mates
        val known = mates[status.id]
        if (known != null && known.status.seq >= status.seq) return mates
        if (status.mood == PackMood.Gone) return mates - status.id
        return if (known == null && mates.size >= MOST - 1) mates else mates + (status.id to PackMate(status, now))
    }

    /**
     * En la misma máquina, a quién le toca: quien descansa menos de los que están en ese ejercicio. Null si nadie más está en él. Yo mismo si voy antes.
     */
    fun turnAt(exercise: ActiveWorkoutExercise?, myRest: Int, isResting: Boolean, mates: Collection<PackMate>, now: Long): PackMate? {
        val sharing = mates.filter { it.status.exerciseId == exercise?.exerciseId && exercise != null && !it.isSilent(now) && (it.status.mood == PackMood.Set || it.status.mood == PackMood.Rest) }
        val next = sharing.minWithOrNull(compareBy({ it.restLeft(now) }, { it.status.done })) ?: return null
        return next.takeIf { isResting && next.restLeft(now) < myRest }
    }

    fun markOf(status: PackStatus): Mark? = if (status.weight == null && status.reps == null) null else Mark(status.weight ?: 0.0, status.reps ?: 0)

    const val LONGEST_NAME = 40
    private const val LONGEST_TEXT = 120
    private const val MOST_SETS = 500
    private const val LONGEST_REST = 3600
    private const val MOST_EXERCISES = 40

    /** Lo que llega lo escribe otro teléfono: si no cabe en la pantalla o no tiene sentido, no se usa. */
    private val PackStatus.isSane get() =
        id.length <= LONGEST_NAME && name.length <= LONGEST_NAME && (exercise?.length ?: 0) <= LONGEST_TEXT && restLeft in 0..LONGEST_REST && listOf(set, sets, done, total).all { it in 0..MOST_SETS }

    /** Lo que se pasa de una rutina para hacer lo mismo: ni los pesos de su dueño ni lo que se apuntó. */
    fun bare(routine: RoutineExportDto): RoutineExportDto = routine.copy(notes = "", exercises = routine.exercises.map { exercise -> exercise.copy(setsDetails = exercise.setsDetails.map { it.copy(targetWeight = null) }) })

    fun accepts(plan: PackPlan): Boolean = plan.name.length <= LONGEST_NAME && plan.routine.name.length <= LONGEST_TEXT && plan.routine.exercises.size in 1..MOST_EXERCISES

    /** El id con el que se guarda la rutina de otro. Sale de lo que lleva dentro: hacer lo mismo dos veces no la guarda dos. */
    fun copyId(routine: RoutineExportDto): String = UUID.nameUUIDFromBytes(Json.encodeToString(routine).toByteArray()).toString()

    /** Se acabó hace rato, o nunca llegó a empezar: quedarse en la sala solo gastaría batería. */
    fun isOver(mood: PackMood, millis: Long): Boolean = when (mood) { PackMood.Done -> millis > LINGER_MILLIS; PackMood.Waiting -> millis > PATIENCE_MILLIS; else -> false }

    private const val LINGER_MILLIS = 15 * 60_000L
    private const val PATIENCE_MILLIS = 2 * 60 * 60_000L
}
