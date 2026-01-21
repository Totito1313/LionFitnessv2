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
    val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // RoutineEntity
            database.execSQL("ALTER TABLE routine ADD COLUMN imageUrl TEXT")
            // WeeklyRoutineEntity
            database.execSQL("ALTER TABLE weekly_routine ADD COLUMN imageUrl TEXT")
            // ProgramEntity
            database.execSQL("ALTER TABLE program ADD COLUMN imageUrl TEXT")
        }
    }

    val MIGRATION_13_14 = object : Migration(13, 14) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseDescription TEXT")
            database.execSQL("ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseCalories INTEGER")
            database.execSQL("ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseDietType TEXT")
            database.execSQL("ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseSupplements TEXT")
        }
    }
    /**
     * Lista de todas las migraciones disponibles
     */
    val ALL_MIGRATIONS = arrayOf(
        MIGRATION_11_12,
        MIGRATION_12_13,
        MIGRATION_13_14
    )
}
