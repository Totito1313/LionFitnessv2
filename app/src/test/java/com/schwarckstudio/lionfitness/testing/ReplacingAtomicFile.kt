package com.schwarckstudio.lionfitness.testing

import android.util.AtomicFile
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** En Android, renombrar sustituye al archivo que ya estaba. En Windows falla, y el segundo guardado se perdía en las pruebas. */
@Implements(AtomicFile::class)
class ReplacingAtomicFile {
    companion object {
        @JvmStatic
        @Implementation
        @Suppress("unused")
        fun rename(source: File, target: File) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
