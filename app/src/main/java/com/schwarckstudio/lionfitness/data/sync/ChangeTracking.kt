package com.schwarckstudio.lionfitness.data.sync

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Hace que la base de datos apunte en `sync_changes` todo lo que cambia, con disparadores. Van aquí y no en cada pantalla porque lo
 * que depende de acordarse, algún día se olvida, y eso sería un entrenamiento sin copia.
 *
 * Al abrirla comprueba que estén los que tocan y, si falta alguno, lo pone y apunta lo que ya había: vale igual para una instalación
 * nueva, para quien actualiza y para cuando una tabla gane una columna.
 */
object ChangeTracking : RoomDatabase.Callback() {

    /** Mientras se guarda lo que llega de la nube no se apunta nada: ya lo sabe. */
    const val APPLYING = "applying"

    override fun onOpen(db: SupportSQLiteDatabase) {
        if (!db.isReadOnly) ensure(db)
    }

    internal fun ensure(db: SupportSQLiteDatabase) {
        val wanted = SyncKind.entries.flatMap { kind -> kind.tables.flatMap { triggers(db, kind, it) } }.toMap()
        val present = db.query("SELECT name, sql FROM sqlite_master WHERE type = 'trigger' AND name LIKE 'sync\\_%' ESCAPE '\\'").use { rows ->
            generateSequence { if (rows.moveToNext()) rows.getString(0) to rows.getString(1) else null }.toMap()
        }
        if (present == wanted) return
        db.beginTransaction()
        try {
            present.keys.forEach { db.execSQL("DROP TRIGGER `$it`") }
            wanted.values.forEach(db::execSQL)
            SyncKind.entries.filter { kind -> present.keys.none { it.startsWith("sync_${kind.key}__") } }.forEach { noteAll(db, it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Apunta como pendiente todo lo que hay. */
    fun noteEverything(db: SupportSQLiteDatabase) = SyncKind.entries.forEach { noteAll(db, it) }

    /** Apunta como pendiente todo lo que ya hay de una clase. */
    private fun noteAll(db: SupportSQLiteDatabase, kind: SyncKind) {
        val table = kind.root
        val worth = listOfNotNull(table.only, MARKED.takeIf { kind == SyncKind.MARK }, "NOT EXISTS (SELECT 1 FROM sync_changes WHERE kind = '${kind.key}' AND itemId = ${table.key})")
        db.execSQL("INSERT INTO sync_changes (kind, itemId, changedAt) SELECT '${kind.key}', ${table.key}, $NOW FROM `${table.name}` WHERE ${worth.joinToString(" AND ")} GROUP BY ${table.key}")
    }

    private fun triggers(db: SupportSQLiteDatabase, kind: SyncKind, table: SyncTable): List<Pair<String, String>> {
        val columns = db.query("PRAGMA table_info(`${table.name}`)").use { rows -> generateSequence { if (rows.moveToNext()) rows.getString(1) else null }.toList() }
        val watched = if (kind == SyncKind.MARK) MARK_COLUMNS else columns - table.skip
        // Guardar lo mismo que había no es un cambio: activar un plan escribe en todos los demás
        val different = watched.joinToString(" OR ", "(", ")") { "OLD.`$it` IS NOT NEW.`$it`" }
        return listOf("INSERT" to "NEW", "UPDATE" to "NEW", "DELETE" to "OLD").map { (event, row) ->
            val conditions = listOfNotNull(
                "NOT EXISTS (SELECT 1 FROM sync_state WHERE name = '$APPLYING')",
                table.only?.let { "$row.$it" },
                different.takeIf { event == "UPDATE" },
                MARKED.onRow(row).takeIf { kind == SyncKind.MARK && event != "UPDATE" }
            )
            val id = if (table.key.startsWith("'")) table.key else columns.filter { Regex("\\b$it\\b") in table.key }.fold(table.key) { key, column -> key.replace(Regex("\\b$column\\b"), "$row.$column") }
            val name = "sync_${kind.key}__${table.name}_${event.lowercase()}"
            // Borrar y volver a poner, y no «OR REPLACE»: dentro de un disparador manda la regla de conflictos de quien lo despierta, y Room escribe con «OR ABORT»
            name to "CREATE TRIGGER `$name` AFTER $event ON `${table.name}` WHEN ${conditions.joinToString(" AND ")} BEGIN " +
                "DELETE FROM sync_changes WHERE kind = '${kind.key}' AND itemId = $id; " +
                "INSERT INTO sync_changes (kind, itemId, changedAt) VALUES ('${kind.key}', $id, $NOW); END"
        }
    }

    private fun String.onRow(row: String) = MARK_COLUMNS.fold(this) { text, column -> text.replace(Regex("\\b$column\\b"), "$row.$column") }

    /** Lo de la persona en un ejercicio del catálogo. */
    val MARK_COLUMNS = listOf("isFavorite", "user_notes", "loadRule", "trainingMax")
    const val MARKED = "(isFavorite = 1 OR user_notes IS NOT NULL OR loadRule IS NOT NULL OR trainingMax IS NOT NULL)"
    private const val NOW = "CAST((julianday('now') - 2440587.5) * 86400000 AS INTEGER)"
}
