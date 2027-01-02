package com.schwarckstudio.lionfitness.data.repository

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo

/**
 * Salió de la cuenta, o nunca entró. No es lo mismo que no tener sesión: caduca cada hora, y sin internet no se puede renovar. Quien tiene cuenta la sigue teniendo en el sótano
 * de un gimnasio.
 */
val SessionStatus.isSignedOut: Boolean get() = this is SessionStatus.NotAuthenticated

val Auth.isSignedOut: Boolean get() = sessionStatus.value.isSignedOut

/** La cuenta de este teléfono, aunque ahora no se pueda renovar su sesión. */
suspend fun Auth.knownUser(): UserInfo? = currentUserOrNull() ?: if (isSignedOut) null else sessionManager.loadSession()?.user
