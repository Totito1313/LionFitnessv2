package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException

/** Una llamada al servidor que no salió. [said]: lo que contestó; null si no se llegó a él. */
class ServerException(val said: String?, cause: Throwable) : Exception(said, cause)

internal suspend fun <T> serverCall(call: suspend () -> T): T = try {
    call()
} catch (e: RestException) {
    throw ServerException("${e.error} ${e.message}", e)
} catch (e: IOException) {
    throw ServerException(null, e)
} catch (e: HttpRequestException) {
    throw ServerException(null, e)
} catch (e: HttpRequestTimeoutException) {
    throw ServerException(null, e)
}
