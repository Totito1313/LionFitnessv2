package com.schwarckstudio.lionfitness.data.backup

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteStatement
import com.schwarckstudio.lionfitness.BuildConfig
import com.schwarckstudio.lionfitness.data.local.DatabaseMigrations
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.repository.ProgressPhotos
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsSnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Lo que hay en una copia, o en el teléfono, para decidir cuál se queda. */
data class BackupContents(val createdAt: Long, val workouts: Int, val routines: Int)

/** Una copia ya abierta, comprobada y puesta al día, lista para usarse. */
class OpenedBackup internal constructor(internal val folder: File, val contents: BackupContents)

/** El archivo no es una copia de LionFitness, o está dañado. */
class UnreadableBackup(cause: Throwable? = null) : Exception(cause)

/** La copia se hizo con una versión de la app más nueva que esta. */
class BackupFromNewerApp : Exception()

/**
 * Todo lo de la persona en un solo archivo: entrenamientos, rutinas, medidas, ejercicios propios, todas sus fotos y
 * ajustes. Es un ZIP con la base de datos entera, así que una copia vieja se pone al día con las mismas
 * migraciones que la app.
 */
@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: LionDatabase,
    private val settings: SettingsRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()
    private val photos = File(context.filesDir, "custom_exercises")
    private val progress = File(context.filesDir, ProgressPhotos.FOLDER)

    /** Lo que había justo antes de recuperar la última copia, por si no era lo que se quería. */
    private val previous = File(context.filesDir, "backups/previous.zip")
    val previousDate: Long? get() = previous.takeIf { it.exists() }?.lastModified()

    suspend fun current(): BackupContents = withContext(Dispatchers.IO) { contents(System.currentTimeMillis()) { db.query(it, null) } }

    suspend fun write(out: OutputStream) = withContext(Dispatchers.IO) { lock.withLock { zip(out) } }

    /** Saca la copia a una carpeta temporal y la deja como si la hubiera hecho esta versión. Aún no cambia nada. */
    suspend fun open(input: InputStream): OpenedBackup = withContext(Dispatchers.IO) {
        lock.withLock {
            val folder = File(context.cacheDir, "backup").apply { deleteRecursively(); mkdirs() }
            try {
                unzip(input, folder)
                val info = json.decodeFromString<Info>(File(folder, INFO).readText())
                val file = File(folder, DATA)
                if (info.database > db.openHelper.readableDatabase.version) throw BackupFromNewerApp()
                checkIntact(file, info.database)
                // Room la migra y comprueba que sus tablas sean las de la app
                val opened = Room.databaseBuilder(context, LionDatabase::class.java, file.absolutePath)
                    .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS).setJournalMode(RoomDatabase.JournalMode.TRUNCATE).build()
                try {
                    OpenedBackup(folder, contents(info.createdAt) { opened.query(it, null) })
                } finally {
                    opened.close()
                }
            } catch (e: Exception) {
                folder.deleteRecursively()
                throw if (e is CancellationException || e is BackupFromNewerApp) e else UnreadableBackup(e)
            }
        }
    }

    /**
     * Cambia lo del teléfono por lo de la copia, todo o nada, y guarda antes lo que había. [personId] es quien usa la
     * app ahora: si la copia es de cuando tenía otra cuenta, o ninguna, el perfil pasa a ser suyo.
     */
    suspend fun restore(backup: OpenedBackup, personId: String) = withContext(Dispatchers.IO) {
        lock.withLock {
            // Se lee todo antes de tocar nada
            val savedSettings = File(backup.folder, SETTINGS).takeIf { it.exists() }?.let { json.decodeFromString<SettingsSnapshot>(it.readText()) }
            // Entera antes de sustituir a la anterior: si se queda a medias, la de antes sigue ahí
            val safety = File(previous.path + ".tmp").apply { parentFile?.mkdirs() }
            safety.outputStream().use { zip(it) }
            Files.move(safety.toPath(), previous.toPath(), StandardCopyOption.REPLACE_EXISTING)

            listOf(PHOTOS to photos, PROGRESS to progress).forEach { (saved, here) ->
                File(backup.folder, saved).listFiles()?.forEach { it.copyTo(File(here.apply { mkdirs() }, it.name), overwrite = true) }
            }
            SQLiteDatabase.openDatabase(File(backup.folder, DATA).path, null, SQLiteDatabase.OPEN_READWRITE).use { source ->
                db.withTransaction {
                    val person = db.userDao().getUserSync(personId)
                    replaceAll(source, db.openHelper.writableDatabase)
                    keepProfile(person, personId)
                    relocateImages(db.openHelper.writableDatabase)
                }
            }
            // Las fotos que ya no son de nadie no se quedan escondidas: están en la copia de lo que había
            val kept = db.journalDao().getPhotos().first().map { it.fileName }.toSet()
            progress.listFiles()?.filter { it.name !in kept }?.forEach(File::delete)
            savedSettings?.let { settings.restore(it) }
            backup.folder.deleteRecursively()
        }
    }

    /** Ante un archivo dañado, Android lo borra y sigue con una base de datos vacía: hay que mirarlo antes de que la abra Room. */
    private fun checkIntact(file: File, version: Int) {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE) { throw UnreadableBackup() }.use { data ->
            check(data.version == version)
            data.rawQuery("PRAGMA quick_check", null).use { check(it.moveToFirst() && it.getString(0) == "ok") }
        }
    }

    suspend fun openPrevious(): OpenedBackup = previous.inputStream().use { open(it) }

    private suspend fun zip(out: OutputStream) {
        val copy = File.createTempFile("backup", ".db", context.cacheDir).apply { delete() }
        try {
            // Una foto fija de la base de datos, aunque se esté usando
            db.openHelper.writableDatabase.execSQL("VACUUM INTO '${copy.path.replace("'", "''")}'")
            val info = Info(System.currentTimeMillis(), db.openHelper.readableDatabase.version, BuildConfig.VERSION_NAME)
            ZipOutputStream(out.buffered()).use { zip ->
                zip.add(INFO, json.encodeToString(info).byteInputStream())
                zip.add(SETTINGS, json.encodeToString(settings.snapshot()).byteInputStream())
                zip.add(DATA, copy.inputStream())
                photos.listFiles()?.filter { it.isFile }?.forEach { zip.add("$PHOTOS/${it.name}", it.inputStream()) }
                progress.listFiles()?.filter { it.extension == "jpg" }?.forEach { zip.add("$PROGRESS/${it.name}", it.inputStream()) }
            }
        } finally {
            copy.delete()
        }
    }

    private fun ZipOutputStream.add(name: String, content: InputStream) {
        putNextEntry(ZipEntry(name))
        content.use { it.copyTo(this) }
        closeEntry()
    }

    /** Solo saca los archivos que pone la app: un nombre raro no puede escribir fuera de [folder]. */
    private fun unzip(input: InputStream, folder: File) {
        ZipInputStream(input.buffered()).use { zip ->
            generateSequence { zip.nextEntry }.forEach { entry ->
                if (entry.name in listOf(INFO, SETTINGS, DATA) || PHOTO_NAME.matches(entry.name)) {
                    File(folder, entry.name).apply { parentFile?.mkdirs() }.outputStream().use { zip.copyTo(it) }
                }
            }
        }
    }

    private fun contents(createdAt: Long, query: (String) -> Cursor): BackupContents {
        fun count(table: String) = query("SELECT COUNT(*) FROM $table").use { it.moveToFirst(); it.getInt(0) }
        return BackupContents(createdAt, count("workout_sessions"), count("routines"))
    }

    private fun replaceAll(source: SQLiteDatabase, target: SupportSQLiteDatabase) {
        // Las relaciones entre tablas se comprueban al final, con todo puesto
        target.execSQL("PRAGMA defer_foreign_keys = TRUE")
        val tables = target.query("SELECT name FROM sqlite_master WHERE type = 'table'").use { cursor ->
            generateSequence { if (cursor.moveToNext()) cursor.getString(0) else null }.toList()
        // Lo pendiente de subir es de este teléfono: la copia no trae el suyo, y lo que cambia al recuperarla se apunta solo
        }.filter { !it.startsWith("sqlite_") && !it.startsWith("room_") && !it.startsWith("sync_") && it != "android_metadata" }
        tables.forEach { target.execSQL("DELETE FROM `$it`") }
        tables.forEach { table ->
            source.rawQuery("SELECT * FROM `$table`", null).use { rows ->
                val columns = rows.columnNames
                target.compileStatement(
                    "INSERT INTO `$table` (${columns.joinToString { "`$it`" }}) VALUES (${columns.joinToString { "?" }})"
                ).use { insert ->
                    while (rows.moveToNext()) {
                        columns.indices.forEach { insert.bind(it, rows) }
                        insert.executeInsert()
                    }
                }
            }
        }
    }

    private fun SupportSQLiteStatement.bind(column: Int, row: Cursor) = when (row.getType(column)) {
        Cursor.FIELD_TYPE_NULL -> bindNull(column + 1)
        Cursor.FIELD_TYPE_INTEGER -> bindLong(column + 1, row.getLong(column))
        Cursor.FIELD_TYPE_FLOAT -> bindDouble(column + 1, row.getDouble(column))
        Cursor.FIELD_TYPE_BLOB -> bindBlob(column + 1, row.getBlob(column))
        else -> bindString(column + 1, row.getString(column))
    }

    private suspend fun keepProfile(before: UserEntity?, personId: String) {
        if (db.userDao().getUserSync(personId) != null) return
        val saved = db.userDao().getOnboardedUser()
        val mine = saved?.copy(id = personId, email = before?.email.orEmpty(), tier = before?.tier ?: "FREE") ?: before ?: return
        db.userDao().insertUser(mine)
    }

    /** La carpeta de la app cambia de un teléfono a otro: se apunta a la de este, y lo que no esté se vuelve a bajar. */
    private fun relocateImages(target: SupportSQLiteDatabase) {
        val paths = target.query("SELECT DISTINCT localMediaPath FROM exercises WHERE localMediaPath IS NOT NULL").use { cursor ->
            generateSequence { if (cursor.moveToNext()) cursor.getString(0) else null }.toList()
        }
        paths.forEach { path ->
            val old = File(path)
            val here = File(context.filesDir, "${old.parentFile?.name}/${old.name}").takeIf { it.exists() }?.path
            if (here != path) target.execSQL("UPDATE exercises SET localMediaPath = ? WHERE localMediaPath = ?", arrayOf(here, path))
        }
    }

    @Serializable
    private data class Info(val createdAt: Long, val database: Int, val app: String)

    private companion object {
        const val INFO = "backup.json"
        const val SETTINGS = "settings.json"
        const val DATA = "data.db"
        const val PHOTOS = "photos"
        const val PROGRESS = "progress"
        val PHOTO_NAME = Regex("$PHOTOS/[A-Za-z0-9_-]+|$PROGRESS/[A-Za-z0-9_-]+\\.jpg")
    }
}
