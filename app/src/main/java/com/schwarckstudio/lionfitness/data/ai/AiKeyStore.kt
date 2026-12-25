package com.schwarckstudio.lionfitness.data.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import com.schwarckstudio.lionfitness.domain.logic.AiProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * La clave de cada IA, cifrada con otra que no puede salir de este teléfono. Va donde Android no hace copia, y la copia de la app tampoco la lleva: en otro teléfono hay que ponerla otra vez.
 */
@Singleton
class AiKeyStore @Inject constructor(@ApplicationContext private val context: Context) {
    private fun fileOf(provider: AiProvider) = File(context.noBackupFilesDir, "ai_${provider.name}")

    suspend fun read(provider: AiProvider): String? = withContext(Dispatchers.IO) {
        val saved = fileOf(provider).takeIf { it.exists() }?.readBytes() ?: return@withContext null
        try {
            Cipher.getInstance(HOW).run {
                init(Cipher.DECRYPT_MODE, secret(), GCMParameterSpec(TAG_BITS, saved, 0, IV_BYTES))
                String(doFinal(saved, IV_BYTES, saved.size - IV_BYTES))
            }
        } catch (e: GeneralSecurityException) {
            // Android puede tirar la llave, por ejemplo al restaurar el teléfono: se vuelve a pedir
            Log.w("Ai", "No se pudo leer la clave: ${e.javaClass.simpleName}")
            null
        }
    }

    /** Vacía, se borra. */
    suspend fun save(provider: AiProvider, key: String): Unit = withContext(Dispatchers.IO) {
        if (key.isBlank()) {
            fileOf(provider).delete()
            return@withContext
        }
        Cipher.getInstance(HOW).run {
            init(Cipher.ENCRYPT_MODE, secret())
            fileOf(provider).writeBytes(iv + doFinal(key.trim().toByteArray()))
        }
    }

    private fun secret(): SecretKey {
        val store = KeyStore.getInstance(STORE).apply { load(null) }
        (store.getKey(NAME, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE).run {
            init(KeyGenParameterSpec.Builder(NAME, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    private companion object {
        const val STORE = "AndroidKeyStore"
        const val NAME = "lion_ai"
        const val HOW = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}
