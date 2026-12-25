package com.schwarckstudio.lionfitness.data.pack

import com.schwarckstudio.lionfitness.domain.logic.PackPlan
import com.schwarckstudio.lionfitness.domain.logic.PackRoar
import com.schwarckstudio.lionfitness.domain.logic.PackStatus
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.serialization.Serializable

/** Lo que se dicen los teléfonos de una sala. */
sealed interface PackMessage {
    data class Status(val status: PackStatus) : PackMessage

    /** Alguien acaba de entrar: que cada quien vuelva a contar por dónde va. */
    data object Hello : PackMessage

    /** El entreno de quien abrió la sala, para hacer lo mismo. */
    data class Plan(val plan: PackPlan) : PackMessage

    /** Alguien ruge para animar a los demás. */
    data class Roar(val roar: PackRoar) : PackMessage
}

/** Por dónde se hablan. Hoy, por internet; por Bluetooth sería otra de estas. */
interface PackChannel {
    val messages: Flow<PackMessage>

    /** Si ahora mismo se oye a los demás. Al perder la señal pasa a no, y vuelve sola. */
    val isOpen: Flow<Boolean>
    suspend fun open()
    suspend fun say(message: PackMessage)
    suspend fun close()
}

interface PackChannels {
    fun room(code: String): PackChannel
}

/** Una sala en el servidor de la cuenta. No guarda nada: lo que se dice pasa de largo. Quien no sabe el código no puede entrar. */
@Singleton
class SupabasePackChannels @Inject constructor(private val client: SupabaseClient) : PackChannels {
    override fun room(code: String): PackChannel = Room(client, client.channel("pack:$code") { broadcast { receiveOwnBroadcasts = false } })

    private class Room(private val client: SupabaseClient, private val channel: RealtimeChannel) : PackChannel {
        override val messages: Flow<PackMessage> = merge(
            channel.broadcastFlow<PackStatus>(STATUS).map { PackMessage.Status(it) }, channel.broadcastFlow<Greeting>(HELLO).map { PackMessage.Hello }, channel.broadcastFlow<PackRoar>(ROAR).map { PackMessage.Roar(it) }, channel.broadcastFlow<PackPlan>(PLAN).map { PackMessage.Plan(it) }
        )

        override val isOpen: Flow<Boolean> = channel.status.map { it == RealtimeChannel.Status.SUBSCRIBED }.distinctUntilChanged()

        override suspend fun open() = channel.subscribe()

        override suspend fun say(message: PackMessage) = when (message) {
            is PackMessage.Status -> channel.broadcast(STATUS, message.status)
            PackMessage.Hello -> channel.broadcast(HELLO, Greeting(1))
            is PackMessage.Plan -> channel.broadcast(PLAN, message.plan)
            is PackMessage.Roar -> channel.broadcast(ROAR, message.roar)
        }

        /** Sin sala no se deja ninguna conexión abierta: gastaría batería por nada. */
        override suspend fun close() {
            client.realtime.removeChannel(channel)
            if (client.realtime.subscriptions.isEmpty()) client.realtime.disconnect()
        }
    }

    @Serializable
    private data class Greeting(val v: Int)

    private companion object {
        const val STATUS = "status"
        const val HELLO = "hello"
        const val PLAN = "plan"
        const val ROAR = "roar"
    }
}
