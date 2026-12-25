package com.schwarckstudio.lionfitness.data.sync

import android.database.Cursor
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.entity.SyncStateEntity
import com.schwarckstudio.lionfitness.domain.logic.SyncChoice
import com.schwarckstudio.lionfitness.domain.logic.chooseSide
import javax.inject.Inject
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/** Algo entero, tal como viaja: sus filas por tabla. Sin [data], es que se borró. */
@Serializable
data class SyncDoc(val kind: String, val id: String, val changedAt: Long, val schema: Int, val data: JsonObject? = null) {
    val deleted: Boolean get() = data == null
}

/** Lo que llega lo escribió una versión de la app más nueva que esta, o usa un ejercicio que esta aún no trae: guardarlo a medias lo perdería. */
class DocFromNewerApp : Exception()

/**
 * Lee de la base de datos lo que hay que subir y guarda en ella lo que llega. Trabaja con las columnas que tenga cada tabla, sin nombrarlas:
 * una columna nueva viaja sola, y lo que escribió una versión anterior se guarda sin pisar lo que esa no sabía.
 */
class SyncDocs @Inject constructor(private val db: LionDatabase) {

    private val version get() = db.openHelper.readableDatabase.version

    /** Lo que hay ahora de eso. [person] es quien usa la app, para dar con su perfil. */
    fun read(kind: SyncKind, id: String, changedAt: Long, person: String): SyncDoc {
        val source = db.openHelper.readableDatabase
        val rows = kind.tables.associate { table -> table.name to source.rows(kind, table, id, person) }
        val there = rows.getValue(kind.root.name).isNotEmpty()
        val used = if (!there) emptyList() else if (kind == SyncKind.MARK) listOf(id) else rows.values.flatten().mapNotNull { it["exerciseId"]?.jsonPrimitive?.content }.distinct()
        // Los nombres no los lee la app, que ya los tiene: son para quien mira la nube desde fuera (supabase/functions/mcp)
        val names = if (kind == SyncKind.WORKOUT || kind == SyncKind.ROUTINE) used.mapNotNull { source.named(it) } else emptyList()
        val data = rows.mapValues { JsonArray(it.value) } + (NEEDS to JsonArray(used.flatMap { source.outsider(it) })) + (NAMES to JsonArray(names))
        return SyncDoc(kind.key, id, changedAt, version, JsonObject(data.filterValues { it.isNotEmpty() }).takeIf { there })
    }

    /**
     * Guarda lo que llega, todo o nada, y nada de ello queda como pendiente de subir. Lo que se tocó aquí después de eso se queda como está.
     * Devuelve cuántas cosas cambiaron.
     */
    suspend fun apply(docs: List<SyncDoc>, person: String): Int {
        if (docs.any { it.schema > version }) throw DocFromNewerApp()
        // Lo que otros necesitan, primero; y al borrar, al revés
        val known = docs.mapNotNull { doc -> SyncKind.of(doc.kind)?.let { it to doc } }
        val ordered = known.filterNot { it.second.deleted }.sortedBy { it.first } + known.filter { it.second.deleted }.sortedByDescending { it.first }
        return db.withTransaction {
            val target = db.openHelper.writableDatabase
            db.syncDao().setState(SyncStateEntity(ChangeTracking.APPLYING, "1"))
            val taken = ordered.count { (kind, doc) ->
                val here = db.syncDao().getChange(kind.key, doc.id)
                if (chooseSide(here?.changedAt, doc.changedAt) == SyncChoice.Keep) return@count false
                here?.let { db.syncDao().forget(listOf(it.seq)) }
                target.write(kind, doc, person)
                true
            }
            db.syncDao().clearState(ChangeTracking.APPLYING)
            taken
        }
    }

    private fun SupportSQLiteDatabase.write(kind: SyncKind, doc: SyncDoc, person: String) {
        val key = if (kind == SyncKind.PROFILE) person else doc.id
        val data = doc.data
        if (data == null) {
            when (kind) {
                SyncKind.MARK -> execSQL("UPDATE exercises SET isFavorite = 0, user_notes = NULL, loadRule = NULL, trainingMax = NULL WHERE id = ?", arrayOf(key))
                SyncKind.PROFILE -> Unit
                else -> execSQL("DELETE FROM `${kind.root.name}` WHERE ${kind.root.key} = ?", arrayOf(key))
            }
            return
        }
        data[NEEDS]?.jsonArray?.forEach { insert("exercises", it.jsonObject, orIgnore = true) }
        val row = data.getValue(kind.root.name).jsonArray.single().jsonObject
        when (kind) {
            SyncKind.PROFILE -> save(kind.root, key, "id", JsonObject(row + mapOf("id" to JsonPrimitive(key), "email" to JsonPrimitive(""), "tier" to JsonPrimitive("FREE"))), doc.schema, keep = setOf("email", "tier"))
            else -> save(kind.root, key, kind.root.key, row, doc.schema)
        }
        kind.tables.drop(1).forEach { table ->
            execSQL("DELETE FROM `${table.name}` WHERE ${table.key} = ?", arrayOf(key))
            // Lo que apunta a algo que ya no está no se puede guardar, y tampoco sirve
            data[table.name]?.jsonArray?.map { it.jsonObject }?.filter { parentsExist(table.name, it) }?.forEach { insert(table.name, it) }
        }
    }

    /** Cambia la fila si está y, si no, la pone. Nunca la quita para volver a ponerla: se llevaría lo que cuelga de ella. */
    private fun SupportSQLiteDatabase.save(table: SyncTable, key: String, where: String, row: JsonObject, schema: Int, keep: Set<String> = emptySet()) {
        val here = query("SELECT COUNT(*) FROM `${table.name}` WHERE $where = ?", arrayOf(key)).use { it.moveToFirst(); it.getInt(0) > 0 }
        // De un ejercicio del catálogo solo viaja lo que se apuntó en él: sin el ejercicio no hay dónde guardarlo
        if (!here && table === SyncKind.MARK.root) throw DocFromNewerApp()
        if (!here) return insert(table.name, row)
        val columns = if (table === SyncKind.MARK.root) ChangeTracking.MARK_COLUMNS else columnsOf(table.name) - table.skip - keep
        // Lo vacío no viaja: si falta es que está vacío, salvo que quien lo escribió no conociera esa columna
        val known = columns.filter { it in row || schema == version && table.only?.startsWith(it) != true }
        execSQL("UPDATE `${table.name}` SET ${known.joinToString { "`$it` = ?" }} WHERE $where = ?", (known.map { row[it].value() } + key).toTypedArray())
    }

    private fun SupportSQLiteDatabase.insert(table: String, row: JsonObject, orIgnore: Boolean = false) {
        val columns = defaults(table).filterKeys { it !in row } + columnsOf(table).filter { it in row }.associateWith { row[it].value() }
        execSQL(
            "INSERT ${if (orIgnore) "OR IGNORE " else ""}INTO `$table` (${columns.keys.joinToString { "`$it`" }}) VALUES (${columns.keys.joinToString { "?" }})",
            columns.values.toTypedArray()
        )
    }

    /** Lo que no viaja y la tabla no deja vacío. */
    private fun defaults(table: String): Map<String, Any?> = when (table) {
        "routines", "weekly_routines", "programs" -> mapOf("isSynced" to 0L)
        "workout_sessions" -> mapOf("isSynced" to 0L, "updatedAt" to System.currentTimeMillis())
        else -> emptyMap()
    }

    private fun SupportSQLiteDatabase.parentsExist(table: String, row: JsonObject): Boolean =
        query("PRAGMA foreign_key_list(`$table`)").use { keys -> generateSequence { if (keys.moveToNext()) Triple(keys.getString(2), keys.getString(3), keys.getString(4)) else null }.toList() }
            .all { (parent, from, to) ->
                val value = row[from].value() ?: return@all true
                val there = query("SELECT 1 FROM `$parent` WHERE `$to` = ?", arrayOf(value)).use { it.moveToFirst() }
                if (!there && parent == "exercises") throw DocFromNewerApp()
                there
            }

    private fun SupportSQLiteDatabase.rows(kind: SyncKind, table: SyncTable, id: String, person: String): List<JsonObject> {
        val columns = when (kind) {
            SyncKind.MARK -> listOf("id") + ChangeTracking.MARK_COLUMNS
            else -> columnsOf(table.name) - table.skip
        }
        val profile = kind == SyncKind.PROFILE
        val where = listOfNotNull(if (profile) "id = ?" else "${table.key} = ?", table.only, ChangeTracking.MARKED.takeIf { kind == SyncKind.MARK })
        return query("SELECT ${columns.joinToString { "`$it`" }} FROM `${table.name}` WHERE ${where.joinToString(" AND ")} ORDER BY rowid", arrayOf(if (profile) person else id)).use { it.objects() }
    }

    /** Un ejercicio que otro teléfono puede no tener: los que vienen con la app están en todos, y el catálogo del servidor puede no haber bajado. */
    private fun SupportSQLiteDatabase.named(id: String): JsonObject? =
        query("SELECT id, name FROM exercises WHERE id = ?", arrayOf(id)).use { it.objects() }.firstOrNull()

    private fun SupportSQLiteDatabase.outsider(id: String): List<JsonObject> {
        if (id.startsWith("lf_")) return emptyList()
        val columns = columnsOf("exercises") - ChangeTracking.MARK_COLUMNS.toSet() - "localMediaPath"
        return query("SELECT ${columns.joinToString { "`$it`" }} FROM exercises WHERE id = ?", arrayOf(id)).use { it.objects() }
    }

    private fun Cursor.objects(): List<JsonObject> = generateSequence { if (moveToNext()) this else null }.map { row ->
        JsonObject(
            columnNames.indices.filter { !row.isNull(it) }.associate { column ->
                columnNames[column] to when (row.getType(column)) {
                    Cursor.FIELD_TYPE_INTEGER -> JsonPrimitive(row.getLong(column))
                    Cursor.FIELD_TYPE_FLOAT -> JsonPrimitive(row.getDouble(column))
                    else -> JsonPrimitive(row.getString(column))
                }
            }
        )
    }.toList()

    private fun kotlinx.serialization.json.JsonElement?.value(): Any? {
        val one = this as? JsonPrimitive ?: return null
        return if (one is JsonNull) null else if (one.isString) one.content else one.longOrNull ?: one.doubleOrNull
    }

    private fun SupportSQLiteDatabase.columnsOf(table: String): List<String> =
        query("PRAGMA table_info(`$table`)").use { rows -> generateSequence { if (rows.moveToNext()) rows.getString(1) else null }.toList() }

    private companion object {
        const val NEEDS = "needs"
        const val NAMES = "names"
    }
}
