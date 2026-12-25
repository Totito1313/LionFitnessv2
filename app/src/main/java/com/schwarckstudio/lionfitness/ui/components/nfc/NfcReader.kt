package com.schwarckstudio.lionfitness.ui.components.nfc

import android.content.Context
import android.nfc.FormatException
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.schwarckstudio.lionfitness.domain.logic.DOOR_LINK
import com.schwarckstudio.lionfitness.domain.logic.exerciseOf
import java.io.IOException

/** Una etiqueta que se acaba de acercar: el enlace que trae, si trae uno, y su número. */
class NfcTag(private val tag: Tag) {
    val uid: ByteArray get() = tag.id
    val number: String get() = uid.joinToString("") { "%02x".format(it) }
    val link: String? get() = try { Ndef.get(tag)?.cachedNdefMessage?.records?.firstNotNullOfOrNull { it.toUri() }?.toString() } catch (e: RuntimeException) { null }

    /** Si se puede escribir en ella sin borrar lo de otro: está vacía o es de las nuestras. */
    val isFree: Boolean
        get() {
            val content = Ndef.get(tag) ?: return NdefFormatable.get(tag) != null
            val message = content.cachedNdefMessage
            return content.isWritable && (message == null || message.records.all { it.tnf == NdefRecord.TNF_EMPTY } || exerciseOf(link) != null || link == DOOR_LINK)
        }

    /** Graba [link]. Falso si se separó antes de tiempo o no cabe. */
    fun write(link: String): Boolean = try {
        val message = NdefMessage(NdefRecord.createUri(link))
        val content = Ndef.get(tag)
        if (content != null) content.use {
            it.connect()
            if (it.maxSize < message.byteArrayLength) false else { it.writeNdefMessage(message); true }
        } else NdefFormatable.get(tag)?.use { it.connect(); it.format(message); true } == true
    } catch (e: TagLostException) {
        false
    } catch (e: IOException) {
        false
    } catch (e: FormatException) {
        false
    }
}

/** Si el teléfono lee etiquetas, y si está encendido. */
enum class NfcState { None, Off, On }

fun nfcState(context: Context): NfcState = NfcAdapter.getDefaultAdapter(context).let { if (it == null) NfcState.None else if (it.isEnabled) NfcState.On else NfcState.Off }

/** Mientras esté en pantalla, las etiquetas que se acerquen llegan aquí y no a otra app. [onTag] se llama fuera del hilo de la pantalla. */
@Composable
fun NfcReader(onTag: (NfcTag) -> Unit) {
    val activity = LocalActivity.current ?: return
    val adapter = NfcAdapter.getDefaultAdapter(LocalContext.current) ?: return
    val read by rememberUpdatedState(onTag)
    LifecycleResumeEffect(activity) {
        adapter.enableReaderMode(activity, { read(NfcTag(it)) }, NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V, null)
        onPauseOrDispose { adapter.disableReaderMode(activity) }
    }
}
