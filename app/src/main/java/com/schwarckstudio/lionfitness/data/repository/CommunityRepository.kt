package com.schwarckstudio.lionfitness.data.repository

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import com.schwarckstudio.lionfitness.domain.logic.goesTo
import com.schwarckstudio.lionfitness.domain.logic.roared
import com.schwarckstudio.lionfitness.domain.logic.withMine
import com.schwarckstudio.lionfitness.domain.logic.withOlder
import com.schwarckstudio.lionfitness.domain.model.CommunityMe
import com.schwarckstudio.lionfitness.domain.model.CommunityNews
import com.schwarckstudio.lionfitness.domain.model.FeedItem
import com.schwarckstudio.lionfitness.domain.model.FriendWeek
import com.schwarckstudio.lionfitness.domain.model.GroupChallenge
import com.schwarckstudio.lionfitness.domain.model.GroupMetric
import com.schwarckstudio.lionfitness.domain.model.PostComment
import com.schwarckstudio.lionfitness.domain.model.PostKind
import com.schwarckstudio.lionfitness.domain.model.ReportReason
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.rpc
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Lo que no salió, en lo que la app sabe explicar. */
enum class CommunityProblem { Offline, NoAccount, NotIn, UnknownCode, Yourself, TooMuchTalk, Failed }

class CommunityException(val problem: CommunityProblem, cause: Throwable? = null) : Exception(problem.name, cause)

/** Lo último que se supo de Comunidad. [me]: null si aún no se ha entrado. */
@Serializable
data class CommunityState(
    val me: CommunityMe? = null, val feed: List<FeedItem> = emptyList(), val hasMore: Boolean = false, val week: List<FriendWeek> = emptyList(), val challenges: List<GroupChallenge> = emptyList(),
    /** Si se avisa de lo que otros hacen con lo mío, y hasta cuándo se ha avisado ya. */
    val alerts: Boolean = true, val told: String? = null
)

/**
 * Lo que cuenta la gente de uno. Se lee siempre lo guardado en el teléfono, y el servidor lo pone al día. Publicar, contestar y rugir sí piden conexión: son cosas que se le dicen a otros.
 */
@Singleton
class CommunityRepository @Inject constructor(@ApplicationContext private val context: Context, private val postgrest: Postgrest, private val auth: Auth) {
    private val file = AtomicFile(File(context.filesDir, "community.json"))
    private val lock = Mutex()
    private val saved = MutableStateFlow<CommunityState?>(null)

    val state: Flow<CommunityState> = saved.onStart { load() }.filterNotNull()

    private fun me(): String = auth.currentUserOrNull()?.id ?: throw CommunityException(if (auth.isSignedOut) CommunityProblem.NoAccount else CommunityProblem.Offline)

    private suspend fun load() = lock.withLock {
        if (saved.value != null) return@withLock
        saved.value = withContext(Dispatchers.IO) {
            try {
                json.decodeFromString<CommunityState>(file.readFully().decodeToString())
            } catch (e: FileNotFoundException) {
                CommunityState()
            } catch (e: Exception) {
                // Es una copia de lo del servidor: si no se entiende, se vuelve a pedir
                Log.w(TAG, "No se pudo leer lo guardado: ${e.javaClass.simpleName}")
                CommunityState()
            }
        }
    }

    private suspend fun keep(change: (CommunityState) -> CommunityState) {
        load()
        lock.withLock {
            val new = change(saved.value ?: CommunityState())
            saved.value = new
            withContext(Dispatchers.IO) {
                val out = file.startWrite()
                try {
                    out.write(json.encodeToString(CommunityState.serializer(), new.copy(feed = new.feed.take(PAGE))).toByteArray())
                    file.finishWrite(out)
                } catch (e: IOException) {
                    file.failWrite(out)
                    Log.w(TAG, "No se pudo guardar: ${e.javaClass.simpleName}")
                }
            }
        }
    }

    /** Al salir de la cuenta no queda nada de nadie en el teléfono. */
    suspend fun forget() = keep { CommunityState() }

    suspend fun refresh() {
        if (auth.isSignedOut) return forget()
        val who = whoAmI()
        val feed = page(null)
        val week = if (who == null) emptyList() else asking { json.decodeFromString<List<FriendWeek>>(postgrest.rpc("community_week", buildJsonObject { put("since", LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay(ZoneId.systemDefault()).toInstant().toString()) }).data) }
        val challenges = if (who == null) emptyList() else challenges()
        // Quien acaba de entrar no necesita que le avisen de lo de antes
        keep { it.copy(me = who, feed = feed, hasMore = feed.size >= PAGE, week = week, challenges = challenges, told = if (who == null) null else it.told ?: Instant.now().toString()) }
    }

    private suspend fun whoAmI(): CommunityMe? = asking { postgrest.rpc("my_community").data }.let { if (it.isBlank() || it == "null") null else json.decodeFromString<CommunityMe>(it) }

    /** Los amigos que se han añadido desde la última vez, por su nombre. Una sola pregunta y pequeña: es para mientras se enseña el código. */
    suspend fun newFriends(): List<String> {
        val before = state.first().me ?: return emptyList()
        val now = whoAmI() ?: return emptyList()
        val new = now.friends.filter { one -> before.friends.none { it.id == one.id } }
        // Ya se ha dicho aquí: que no llegue después también como aviso
        if (new.isNotEmpty()) keep { it.copy(me = now, told = Instant.now().toString()) }
        return new.map { it.name }
    }

    /** Lo que otros han hecho con lo mío y aún no se ha avisado. Al pedirlo se da por avisado. */
    suspend fun news(): List<CommunityNews> {
        val now = state.first()
        if (auth.isSignedOut || now.me == null || !now.alerts) return emptyList()
        val since = now.told ?: Instant.now().toString()
        val all = asking { json.decodeFromString<List<CommunityNews>>(postgrest.rpc("community_news", buildJsonObject { put("since", since) }).data) }
        all.maxOfOrNull { it.at }?.let { last -> keep { it.copy(told = last) } }
        return all
    }

    /** Con la pantalla delante ya se está viendo: no hace falta avisar de ello después. */
    suspend fun seen() = keep { if (it.me == null) it else it.copy(told = Instant.now().toString()) }

    suspend fun setAlerts(on: Boolean) = keep { it.copy(alerts = on, told = Instant.now().toString()) }

    /** Lo que sigue hacia atrás. */
    suspend fun more() {
        val last = state.first().feed.lastOrNull() ?: return
        val older = page(last.at)
        keep { it.copy(feed = it.feed.withOlder(older), hasMore = older.size >= PAGE) }
    }

    private suspend fun page(before: String?): List<FeedItem> = asking {
        val answer = if (before == null) postgrest.rpc("community_feed", buildJsonObject { put("how_many", PAGE) }) else postgrest.rpc("community_feed", buildJsonObject { put("before", before); put("how_many", PAGE) })
        json.decodeFromString<List<FeedItem>>(answer.data)
    }

    // Uno mismo

    /** Entrar, o cambiar cómo se me ve. */
    suspend fun enter(name: String, color: String?) {
        val id = me()
        val isIn = state.first().me != null
        asking {
            if (isIn) postgrest.from("people").update(buildJsonObject { put("name", name.trim()); put("color", color) }) { filter { eq("user_id", id) } }
            else postgrest.from("people").insert(buildJsonObject { put("user_id", id); put("name", name.trim()); put("color", color) })
        }
        refresh()
    }

    /** Se va todo lo que contó, sus comentarios y sus amistades. La cuenta sigue. */
    suspend fun leave() {
        val id = me()
        asking { postgrest.from("people").delete { filter { eq("user_id", id) } } }
        refresh()
    }

    suspend fun newCode() {
        asking { postgrest.rpc("new_friend_code") }
        refresh()
    }

    // La gente

    /** Devuelve cómo se llama. */
    suspend fun addFriend(code: String): String {
        val name = asking { postgrest.rpc("add_friend", buildJsonObject { put("code", code) }).decodeAs<String>() }
        refresh()
        // Lo acaba de hacer uno mismo: no hace falta avisarle
        seen()
        return name
    }

    suspend fun removeFriend(id: String, block: Boolean) {
        asking { postgrest.rpc("remove_friend", buildJsonObject { put("who", id); put("block", block) }) }
        refresh()
    }

    suspend fun unblock(id: String) {
        asking { postgrest.rpc("unblock", buildJsonObject { put("who", id) }) }
        refresh()
    }

    // Lo que se cuenta

    /** [gymId]: para la gente de ese gimnasio; sin él, para los amigos. */
    suspend fun publish(kind: PostKind, body: String?, data: JsonObject?, gymId: String?) {
        val id = me()
        asking {
            postgrest.from("posts").insert(buildJsonObject {
                put("author", id); put("kind", kind.key); put("body", body?.trim()?.ifEmpty { null }); put("data", data ?: JsonNull)
                if (gymId != null) put("gym_id", gymId)
            })
        }
        refresh()
    }

    /** Se ve al momento; si el servidor no lo acepta, se deshace. */
    suspend fun roar(postId: String, on: Boolean) {
        val id = me()
        keep { it.copy(feed = it.feed.roared(postId, on)) }
        try {
            asking {
                if (on) postgrest.from("post_roars").insert(buildJsonObject { put("post_id", postId); put("user_id", id) })
                else postgrest.from("post_roars").delete { filter { eq("post_id", postId); eq("user_id", id) } }
            }
        } catch (e: CommunityException) {
            keep { it.copy(feed = it.feed.roared(postId, !on)) }
            throw e
        }
    }

    suspend fun go(postId: String, on: Boolean) {
        val id = me()
        keep { it.copy(feed = it.feed.goesTo(postId, on)) }
        try {
            asking {
                if (on) postgrest.from("gym_event_goers").insert(buildJsonObject { put("post_id", postId); put("user_id", id) })
                else postgrest.from("gym_event_goers").delete { filter { eq("post_id", postId); eq("user_id", id) } }
            }
        } catch (e: CommunityException) {
            keep { it.copy(feed = it.feed.goesTo(postId, !on)) }
            throw e
        }
    }

    // Los retos en grupo

    private suspend fun challenges(): List<GroupChallenge> = asking { json.decodeFromString<List<GroupChallenge>>(postgrest.rpc("my_challenges").data) }.filter { it.measures != null }

    /** [goal]: lo que hay que juntar entre todos; sin él, gana quien más. [gymId]: para la gente de ese gimnasio, y solo quien lo lleva. */
    suspend fun createChallenge(title: String, metric: GroupMetric, goal: Int?, starts: LocalDate, ends: LocalDate, gymId: String?) {
        asking {
            postgrest.rpc("create_challenge", buildJsonObject {
                put("title", title.trim()); put("metric", metric.key); put("goal", goal); put("starts", starts.toString()); put("ends", ends.toString()); put("gym", gymId)
            })
        }
        reloadChallenges()
    }

    suspend fun joinChallenge(id: String, on: Boolean) {
        asking { postgrest.rpc("join_challenge", buildJsonObject { put("challenge", id); put("joining", on) }) }
        reloadChallenges()
    }

    /** Lo que llevo en un reto. Se ve al momento, y el servidor se lo cuenta a los demás. */
    suspend fun tellChallenge(id: String, value: Int) {
        asking { postgrest.rpc("tell_challenge", buildJsonObject { put("challenge", id); put("reached", value) }) }
        keep { state -> state.copy(challenges = state.challenges.map { if (it.id == id) it.withMine(value) else it }) }
    }

    suspend fun deleteChallenge(id: String) {
        asking { postgrest.rpc("delete_challenge", buildJsonObject { put("challenge", id) }) }
        keep { state -> state.copy(challenges = state.challenges.filter { it.id != id }) }
    }

    suspend fun reportChallenge(id: String, reason: ReportReason) {
        asking { postgrest.rpc("report_challenge", buildJsonObject { put("challenge", id); put("why", reason.key) }) }
        keep { state -> state.copy(challenges = state.challenges.filter { it.id != id }) }
    }

    private suspend fun reloadChallenges() {
        val all = challenges()
        keep { it.copy(challenges = all) }
    }

    suspend fun delete(postId: String) {
        asking { postgrest.from("posts").delete { filter { eq("id", postId) } } }
        keep { state -> state.copy(feed = state.feed.filter { it.id != postId }) }
    }

    suspend fun comments(postId: String): List<PostComment> = asking { json.decodeFromString(postgrest.rpc("post_talk", buildJsonObject { put("post", postId) }).data) }

    suspend fun comment(postId: String, body: String): List<PostComment> {
        val id = me()
        asking { postgrest.from("post_comments").insert(buildJsonObject { put("post_id", postId); put("author", id); put("body", body.trim()) }) }
        return comments(postId).also { all -> counted(postId, all.size) }
    }

    suspend fun deleteComment(postId: String, commentId: String): List<PostComment> {
        asking { postgrest.from("post_comments").delete { filter { eq("id", commentId) } } }
        return comments(postId).also { all -> counted(postId, all.size) }
    }

    private suspend fun counted(postId: String, comments: Int) = keep { state -> state.copy(feed = state.feed.map { if (it.id == postId) it.copy(comments = comments) else it }) }

    /** Lo denunciado deja de verse aquí en el acto. */
    suspend fun report(postId: String, commentId: String?, reason: ReportReason) {
        val id = me()
        asking { postgrest.from("reports").insert(buildJsonObject { put("reporter", id); if (commentId != null) put("comment_id", commentId) else put("post_id", postId); put("reason", reason.key) }) }
        if (commentId == null) keep { state -> state.copy(feed = state.feed.filter { it.id != postId }) }
    }

    private suspend fun <T> asking(call: suspend () -> T): T {
        me()
        return try {
            serverCall(call)
        } catch (e: ServerException) {
            val said = e.said ?: throw CommunityException(CommunityProblem.Offline, e)
            throw CommunityException(
                when {
                    "unknown_code" in said -> CommunityProblem.UnknownCode
                    "yourself" in said -> CommunityProblem.Yourself
                    "too_much_talk" in said -> CommunityProblem.TooMuchTalk
                    "not_in_community" in said -> CommunityProblem.NotIn
                    else -> CommunityProblem.Failed
                }, e
            )
        }
    }

    private companion object {
        const val TAG = "Community"
        const val PAGE = 30
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    }
}
