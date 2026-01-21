package com.schwarckstudio.lionfitness.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Contiene todas las migraciones de la base de datos.
 */
object DatabaseMigrations {
    
    /**
     * Migration from version 11 to 12: Add daysPerWeek column to weekly_routines
     */
    val MIGRATION_11_12: Migration = object : Migration(11, 12) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE weekly_routines ADD COLUMN daysPerWeek INTEGER NOT NULL DEFAULT 0")
        }
    }
    
    /**
     * Lista de todas las migraciones disponibles
     */
    /**
     * Migration from version 12 to 13: Add imageUrl column to routines, weekly_routines, and programs
     */
    val MIGRATION_12_13: Migration = object : Migration(12, 13) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add imageUrl to routines
            database.execSQL("ALTER TABLE routines ADD COLUMN imageUrl TEXT")
            // Add imageUrl to weekly_routines
            database.execSQL("ALTER TABLE weekly_routines ADD COLUMN imageUrl TEXT")
            // Add imageUrl to programs
            database.execSQL("ALTER TABLE programs ADD COLUMN imageUrl TEXT")
        }
    }

    /**
     * Lista de todas las migraciones disponibles
     */
    val ALL_MIGRATIONS = arrayOf(
        MIGRATION_11_12,
        MIGRATION_12_13
    )
}
