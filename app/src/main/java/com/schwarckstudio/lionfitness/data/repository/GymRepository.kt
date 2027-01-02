package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import com.schwarckstudio.lionfitness.domain.logic.gymSummary
import com.schwarckstudio.lionfitness.domain.model.Gym
import com.schwarckstudio.lionfitness.domain.model.GymPost
import com.schwarckstudio.lionfitness.domain.model.GymPostKind
import com.schwarckstudio.lionfitness.domain.model.GymRole
import com.schwarckstudio.lionfitness.domain.model.GymShare
import com.schwarckstudio.lionfitness.domain.model.Membership
import com.schwarckstudio.lionfitness.domain.model.MyGym
import com.schwarckstudio.lionfitness.domain.model.SharedTraining
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put

/** Lo que no salió al hablar con el gimnasio, en lo que la app sabe explicar. */
enum class GymProblem { Offline, NoAccount, UnknownCode, TooManyNotices, TooManyGyms, NoMemberAccount, Failed }

class GymException(val problem: GymProblem, cause: Throwable? = null) : Exception(problem.name, cause)

/**
 * Los gimnasios de la persona. La pantalla lee siempre lo guardado en el teléfono; el servidor solo lo pone al día. Lo que cambia un gimnasio sí necesita conexión: es de todos los
 * que lo llevan.
 */
@Singleton
class GymRepository @Inject constructor(
    @ApplicationContext private val context: Context, private val postgrest: Postgrest, private val auth: Auth, private val settings: SettingsRepository, private val getReports: GetWorkoutReportsUseCase
) {
    private val file = AtomicFile(File(context.filesDir, "gyms.json"))
    private val lock = Mutex()
    private val saved = MutableStateFlow<List<MyGym>?>(null)

    /** Los míos, con lo último que se supo de ellos. */
    val gyms: Flow<List<MyGym>> = saved.onStart { load() }.filterNotNull()

    private suspend fun load() = lock.withLock {
        if (saved.value != null) return@withLock
        saved.value = withContext(Dispatchers.IO) {
            try {
                json.decodeFromString(ListSerializer(MyGym.serializer()), file.readFully().decodeToString())
            } catch (e: FileNotFoundException) {
                emptyList()
            } catch (e: Exception) {
                // Es una copia de lo del servidor: si no se entiende, se vuelve a pedir
                Log.w("Gyms", "No se pudo leer lo guardado", e)
                emptyList()
            }
        }
    }

    private suspend fun keep(gyms: List<MyGym>): Unit = lock.withLock {
        saved.value = gyms
        withContext(Dispatchers.IO) {
            val out = file.startWrite()
            try {
                out.write(json.encodeToString(ListSerializer(MyGym.serializer()), gyms).toByteArray())
                file.finishWrite(out)
            } catch (e: IOException) {
                file.failWrite(out)
                Log.w("Gyms", "No se pudo guardar", e)
            }
        }
        Unit
    }

    /** Al salir de la cuenta no queda nada de sus gimnasios en el teléfono. */
    suspend fun forget() = keep(emptyList())

    suspend fun refresh() {
        if (auth.isSignedOut) return forget()
        keep(asking { postgrest.rpc("my_gyms").decodeAs<List<MyGym>>() })
    }

    // Quien va

    /** Une la membresía de ese código con la cuenta. */
    suspend fun join(code: String): String {
        val gym = asking { postgrest.rpc("join_gym", buildJsonObject { put("code", code) }).decodeAs<String>() }
        refresh()
        return gym
    }

    suspend fun leave(gymId: String) {
        asking { postgrest.rpc("leave_gym", buildJsonObject { put("gym", gymId) }) }
        settings.setGymShare(gymId, null)
        refresh()
    }

    /** Elige qué se le enseña y lo manda. Vacío, deja de enseñarse y se borra de allí. */
    suspend fun share(gymId: String, share: GymShare) {
        if (share.isEmpty) {
            asking { postgrest.from("gym_shares").delete { filter { eq("gym_id", gymId); eq("user_id", me()) } } }
            settings.setGymShare(gymId, null)
        } else {
            send(gymId, share)
            settings.setGymShare(gymId, share)
        }
        refresh()
    }

    /** Pone al día lo que ya se quiso enseñar. Se llama tras entrenar y una vez al día. */
    suspend fun sendShares() {
        if (auth.isSignedOut) return
        val mine = gyms.first().mapNotNull { it.takeIf { one -> one.membership != null }?.gym?.id }.toSet()
        settings.gymShares.first().filterKeys { it in mine }.forEach { (gymId, share) -> send(gymId, share) }
    }

    private suspend fun send(gymId: String, share: GymShare) {
        val summary = gymSummary(getReports().first(), share, LocalDate.now())
        val name = gyms.first().find { it.gym.id == gymId }?.membership?.name ?: throw GymException(GymProblem.Failed)
        asking {
            postgrest.from("gym_shares").upsert(buildJsonObject { put("gym_id", gymId); put("user_id", me()); put("name", name); put("summary", json.encodeToJsonElement(summary)) }) { onConflict = "gym_id,user_id" }
        }
    }

    // Quien lo lleva

    suspend fun myRole(gymId: String): GymRole? = gyms.first().find { it.gym.id == gymId }?.staff

    suspend fun create(name: String, city: String): String {
        val id = asking { postgrest.rpc("create_gym", buildJsonObject { put("gym_name", name); put("gym_city", city) }).decodeAs<String>() }
        refresh()
        return id
    }

    suspend fun saveGym(gym: Gym) {
        asking {
            postgrest.from("gyms").update(buildJsonObject {
                put("name", gym.name.trim()); put("city", gym.city.clean()); put("about", gym.about.clean()); put("address", gym.address.clean()); put("phone", gym.phone.clean())
                put("website", gym.website.clean()?.let { if ("://" in it) it.replaceFirst("http://", "https://") else "https://$it" }); put("hours", gym.hours.clean()); put("color", gym.color)
            }) { filter { eq("id", gym.id) } }
        }
        refresh()
    }

    /** Con id vacío es nuevo. */
    suspend fun savePost(post: GymPost) {
        val body = buildJsonObject {
            put("kind", post.kind); put("title", post.title.trim()); put("body", post.body.clean()); put("members_only", post.membersOnly)
            if (post.type == GymPostKind.Event) { put("starts_at", post.startsAt); put("ends_at", post.endsAt) } else { put("starts_at", JsonNull); put("ends_at", JsonNull) }
            if (post.id.isEmpty()) put("gym_id", post.gymId)
        }
        asking { if (post.id.isEmpty()) postgrest.from("gym_posts").insert(body) else postgrest.from("gym_posts").update(body) { filter { eq("id", post.id) } } }
        refresh()
    }

    suspend fun deletePost(id: String) {
        asking { postgrest.from("gym_posts").delete { filter { eq("id", id) } } }
        refresh()
    }

    /** Cuántos van a cada evento, para quien lleva el gimnasio. Quiénes son no lo dice el servidor. */
    suspend fun goers(gymId: String): Map<String, Int> = asking { postgrest.rpc("gym_event_counts", buildJsonObject { put("gym", gymId) }).decodeAs<Map<String, Int>>() }

    /** Los socios no se guardan en el teléfono: son datos de otras personas. */
    suspend fun members(gymId: String): List<Membership> =
        asking { postgrest.from("gym_members").select { filter { eq("gym_id", gymId) }; order("expires_on", Order.ASCENDING, nullsFirst = false) }.decodeList<Membership>() }

    /** Si ya se leyó el código de esa ficha: la cuenta que entró, o null. Una pregunta pequeña, para mientras se enseña. */
    suspend fun hasJoined(memberId: String): Boolean = asking { postgrest.from("gym_members").select(Columns.list("id", "user_id")) { filter { eq("id", memberId) } }.decodeSingleOrNull<Membership>() }?.userId != null

    suspend fun saveMember(gymId: String, member: Membership) {
        val body = buildJsonObject {
            put("name", member.name.trim()); put("plan", member.plan.clean()); put("expires_on", member.expiresOn); put("paused", member.paused)
            if (member.id.isEmpty()) put("gym_id", gymId)
        }
        asking { if (member.id.isEmpty()) postgrest.from("gym_members").insert(body) else postgrest.from("gym_members").update(body) { filter { eq("id", member.id) } } }
    }

    suspend fun deleteMember(id: String) = asking { postgrest.from("gym_members").delete { filter { eq("id", id) } } }.let { }

    /** Null lo saca del equipo. */
    suspend fun setRole(memberId: String, role: GymRole?) = asking { postgrest.rpc("set_gym_role", buildJsonObject { put("member", memberId); put("new_role", role?.key) }) }.let { }

    @Serializable
    private data class Staff(val user_id: String, val role: String)

    /** Quién es del equipo, por su cuenta. */
    suspend fun staff(gymId: String): Map<String, GymRole> =
        asking { postgrest.from("gym_staff").select(Columns.list("user_id", "role")) { filter { eq("gym_id", gymId) } }.decodeList<Staff>() }.mapNotNull { one -> GymRole.of(one.role)?.let { one.user_id to it } }.toMap()

    suspend fun training(gymId: String): List<SharedTraining> =
        asking { postgrest.from("gym_shares").select(Columns.list("user_id", "name", "summary", "updated_at")) { filter { eq("gym_id", gymId) }; order("name", Order.ASCENDING) }.decodeList<SharedTraining>() }

    private fun me(): String = auth.currentUserOrNull()?.id ?: throw GymException(if (auth.isSignedOut) GymProblem.NoAccount else GymProblem.Offline)

    private fun String?.clean(): String? = this?.trim()?.ifEmpty { null }

    /** Lo que falla, dicho en lo que la app sabe explicar. */
    private suspend fun <T> asking(call: suspend () -> T): T {
        me()
        return try {
            serverCall(call)
        } catch (e: ServerException) {
            val said = e.said ?: throw GymException(GymProblem.Offline, e)
            throw GymException(
                when {
                    "unknown_code" in said -> GymProblem.UnknownCode
                    "too_many_notices" in said -> GymProblem.TooManyNotices
                    "too_many_gyms" in said -> GymProblem.TooManyGyms
                    "no_account" in said -> GymProblem.NoMemberAccount
                    else -> GymProblem.Failed
                }, e
            )
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    }
}
