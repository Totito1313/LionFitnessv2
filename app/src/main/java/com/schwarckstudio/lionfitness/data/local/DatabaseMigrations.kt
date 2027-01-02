package com.schwarckstudio.lionfitness.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Contiene todas las migraciones de la base de datos. */
object DatabaseMigrations {

    /** Migration from version 11 to 12: Add daysPerWeek column to weekly_routines */
    val MIGRATION_11_12: Migration =
            object : Migration(11, 12) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                            "ALTER TABLE weekly_routines ADD COLUMN daysPerWeek INTEGER NOT NULL DEFAULT 0"
                    )
                }
            }

    /**
     * Migration from version 12 to 13: Add imageUrl column to routines, weekly_routines, and
     * programs
     */
    val MIGRATION_12_13 =
            object : Migration(12, 13) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // RoutineEntity
                    db.execSQL("ALTER TABLE routine ADD COLUMN imageUrl TEXT")
                    // WeeklyRoutineEntity
                    db.execSQL("ALTER TABLE weekly_routine ADD COLUMN imageUrl TEXT")
                    // ProgramEntity
                    db.execSQL("ALTER TABLE program ADD COLUMN imageUrl TEXT")
                }
            }

    val MIGRATION_13_14 =
            object : Migration(13, 14) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                            "ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseDescription TEXT"
                    )
                    db.execSQL(
                            "ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseCalories INTEGER"
                    )
                    db.execSQL(
                            "ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseDietType TEXT"
                    )
                    db.execSQL(
                            "ALTER TABLE program_weekly_routine_cross_ref ADD COLUMN phaseSupplements TEXT"
                    )
                }
            }
    val MIGRATION_14_15 =
            object : Migration(14, 15) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // Create WorkoutSessionEntity table
                    db.execSQL(
                            """
                CREATE TABLE IF NOT EXISTS `workout_sessions` (
                    `id` TEXT NOT NULL,
                    `routineId` TEXT,
                    `name` TEXT NOT NULL,
                    `startTime` INTEGER NOT NULL,
                    `endTime` INTEGER,
                    `note` TEXT,
                    `source` TEXT NOT NULL,
                    `totalCalories` INTEGER NOT NULL,
                    `avgHeartRate` INTEGER NOT NULL,
                    `maxHeartRate` INTEGER NOT NULL,
                    `totalVolumeKg` REAL NOT NULL,
                    `durationSeconds` INTEGER NOT NULL,
                    `isSynced` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
            """
                    )

                    // Create WorkoutSetEntity table
                    db.execSQL(
                            """
                CREATE TABLE IF NOT EXISTS `workout_sets` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `sessionId` TEXT NOT NULL,
                    `exerciseId` TEXT NOT NULL,
                    `setNumber` INTEGER NOT NULL,
                    `type` TEXT NOT NULL,
                    `weight` REAL NOT NULL,
                    `reps` INTEGER NOT NULL,
                    `rpe` REAL,
                    `heartRateAtCompletion` INTEGER,
                    `completedAt` INTEGER NOT NULL,
                    FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON DELETE CASCADE,
                    FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON DELETE NO ACTION
                )
            """
                    )
                    db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_workout_sets_sessionId` ON `workout_sets` (`sessionId`)"
                    )
                    db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_workout_sets_exerciseId` ON `workout_sets` (`exerciseId`)"
                    )

                    // Create RoutineSetEntity table
                    db.execSQL(
                            """
                CREATE TABLE IF NOT EXISTS `routine_sets` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `routineId` TEXT NOT NULL,
                    `exerciseId` TEXT NOT NULL,
                    `setNumber` INTEGER NOT NULL,
                    `type` TEXT NOT NULL,
                    `repsType` TEXT NOT NULL,
                    `repsMin` INTEGER NOT NULL,
                    `repsMax` INTEGER,
                    `targetWeight` REAL,
                    `targetRpe` REAL,
                    `restTimeSeconds` INTEGER,
                    FOREIGN KEY(`routineId`) REFERENCES `routines`(`id`) ON DELETE CASCADE,
                    FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON DELETE CASCADE
                )
            """
                    )
                    db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_routine_sets_routineId` ON `routine_sets` (`routineId`)"
                    )
                    db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_routine_sets_exerciseId` ON `routine_sets` (`exerciseId`)"
                    )

                    // Index for workout_sessions
                    db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_workout_sessions_routineId` ON `workout_sessions` (`routineId`)"
                    )
                }
            }

    val MIGRATION_15_16 =
            object : Migration(15, 16) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                            "ALTER TABLE workout_sets ADD COLUMN isPersonalRecord INTEGER NOT NULL DEFAULT 0"
                    )
                }
            }

    val MIGRATION_16_17 =
            object : Migration(16, 17) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE exercises ADD COLUMN user_notes TEXT DEFAULT NULL")
                }
            }

    /** Migration from version 17 to 18: Add iconKey column to routines and programs */
    val MIGRATION_17_18 =
            object : Migration(17, 18) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE routines ADD COLUMN iconKey TEXT DEFAULT NULL")
                    db.execSQL("ALTER TABLE programs ADD COLUMN iconKey TEXT DEFAULT NULL")
                }
            }

    /** Migration from version 18 to 19: Add iconKey column to weekly_routines */
    val MIGRATION_18_19 =
            object : Migration(18, 19) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE weekly_routines ADD COLUMN iconKey TEXT DEFAULT NULL")
                }
            }

    /** Migration from version 19 to 20: Add DailyRoutineCompletionEntity table and new columns for progress tracking */
    val MIGRATION_19_20 =
            object : Migration(19, 20) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // Create new table for daily routine completions
                    db.execSQL("""
                        CREATE TABLE IF NOT EXISTS `daily_routine_completions` (
                            `id` TEXT NOT NULL PRIMARY KEY,
                            `executionId` TEXT NOT NULL,
                            `dayOfWeek` TEXT NOT NULL,
                            `routineId` TEXT NOT NULL,
                            `workoutSessionId` TEXT,
                            `completedAt` INTEGER NOT NULL,
                            `orderInDay` INTEGER NOT NULL,
                            FOREIGN KEY (`executionId`) REFERENCES `weekly_routine_executions`(`executionId`) ON DELETE CASCADE
                        )
                    """)
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_daily_routine_completions_executionId` ON `daily_routine_completions` (`executionId`)")
                    
                    // Add new columns to program_executions
                    db.execSQL("ALTER TABLE program_executions ADD COLUMN currentDayOfWeek TEXT DEFAULT NULL")
                    db.execSQL("ALTER TABLE program_executions ADD COLUMN totalRoutinesCompleted INTEGER NOT NULL DEFAULT 0")
                }
            }

    /** Migration from version 20 to 21: Add isFavorite, isDeleted, deletedAt columns for soft-delete and favorites */
    val MIGRATION_20_21 =
            object : Migration(20, 21) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // RoutineEntity - Favorites & Soft-Delete
                    db.execSQL("ALTER TABLE routines ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE routines ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE routines ADD COLUMN deletedAt INTEGER DEFAULT NULL")
                    
                    // WeeklyRoutineEntity - Favorites & Soft-Delete
                    db.execSQL("ALTER TABLE weekly_routines ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE weekly_routines ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE weekly_routines ADD COLUMN deletedAt INTEGER DEFAULT NULL")
                    
                    // ProgramEntity - Favorites & Soft-Delete
                    db.execSQL("ALTER TABLE programs ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE programs ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE programs ADD COLUMN deletedAt INTEGER DEFAULT NULL")
                }
            }

    /** Migration from version 21 to 22: Add Timer/Cardio support and supersets */
    val MIGRATION_21_22 =
            object : Migration(21, 22) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // RoutineSetEntity - Timer/Cardio support
                    db.execSQL("ALTER TABLE routine_sets ADD COLUMN timeDuration INTEGER DEFAULT NULL")
                    db.execSQL("ALTER TABLE routine_sets ADD COLUMN distance REAL DEFAULT NULL")
                    
                    // WorkoutSetEntity - Timer/Cardio support
                    db.execSQL("ALTER TABLE workout_sets ADD COLUMN timeDuration INTEGER DEFAULT NULL")
                    db.execSQL("ALTER TABLE workout_sets ADD COLUMN distance REAL DEFAULT NULL")
                    
                    // RoutineExerciseCrossRef - Superset support
                    db.execSQL("ALTER TABLE routine_exercise_cross_ref ADD COLUMN supersetGroupId TEXT DEFAULT NULL")
                }
            }

    /** Migration from version 22 to 23: Add body measurements */
    val MIGRATION_22_23 =
            object : Migration(22, 23) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `body_measurements` (`metric` TEXT NOT NULL, `day` INTEGER NOT NULL, `value` REAL NOT NULL, PRIMARY KEY(`metric`, `day`))")
                }
            }

    /** De la 23 a la 24: en qué se miden las series de cada ejercicio (kilos, repeticiones, tiempo o distancia) */
    val MIGRATION_23_24 =
            object : Migration(23, 24) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE exercises ADD COLUMN measure TEXT")
                }
            }

    /** De la 24 a la 25: qué partes de cada músculo trabaja cada ejercicio. Las de los que vienen con la app llegan al abrirla */
    val MIGRATION_24_25 =
            object : Migration(24, 25) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE exercises ADD COLUMN parts TEXT")
                }
            }

    /** De la 25 a la 26: qué ejercicios son compuestos, repetidos o favoritos, de dónde sale cada medida, y las tablas del diario y de las fotos */
    val MIGRATION_25_26 =
            object : Migration(25, 26) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE exercises ADD COLUMN compound INTEGER")
                    db.execSQL("ALTER TABLE exercises ADD COLUMN sameAs TEXT")
                    db.execSQL("ALTER TABLE exercises ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE body_measurements ADD COLUMN source TEXT")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `journal_entries` (`id` TEXT NOT NULL, `day` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `sessionId` TEXT, `exerciseId` TEXT, `muscle` TEXT, `feeling` INTEGER, `energy` INTEGER, `pain` INTEGER, `painArea` TEXT, `look` INTEGER, `note` TEXT, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `progress_photos` (`id` TEXT NOT NULL, `day` INTEGER NOT NULL, `pose` TEXT NOT NULL, `muscle` TEXT, `fileName` TEXT NOT NULL, `note` TEXT, PRIMARY KEY(`id`))")
                }
            }

    /** De la 26 a la 27: el color que se le pone a una rutina */
    val MIGRATION_26_27 =
            object : Migration(26, 27) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE routines ADD COLUMN color TEXT")
                }
            }

    /** De la 27 a la 28: lo que hay pendiente de subir y por dónde va la sincronización. Lo que ya había lo apunta `ChangeTracking` al abrirla */
    val MIGRATION_27_28 =
            object : Migration(27, 28) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `sync_changes` (`seq` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `kind` TEXT NOT NULL, `itemId` TEXT NOT NULL, `changedAt` INTEGER NOT NULL)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sync_changes_kind_itemId` ON `sync_changes` (`kind`, `itemId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `sync_state` (`name` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`name`))")
                }
            }

    /** De la 28 a la 29: cómo se cuentan los kilos de un ejercicio, si la persona lo cambia, y en qué superserie se hizo cada serie */
    val MIGRATION_28_29 =
            object : Migration(28, 29) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE exercises ADD COLUMN loadRule TEXT")
                    db.execSQL("ALTER TABLE workout_sets ADD COLUMN supersetId TEXT")
                }
            }

    /** De la 29 a la 30: las carpetas de las rutinas, los pesos por porcentaje con su máximo de entrenamiento y los trabajos por tiempo. */
    val MIGRATION_29_30 =
            object : Migration(29, 30) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE routines ADD COLUMN folder TEXT")
                    db.execSQL("ALTER TABLE routine_sets ADD COLUMN percent INTEGER")
                    db.execSQL("ALTER TABLE routine_exercise_cross_ref ADD COLUMN timing TEXT")
                    db.execSQL("ALTER TABLE exercises ADD COLUMN trainingMax REAL")
                }
            }

    /** De la 30 a la 31: cuándo se entra y se sale del gimnasio. */
    val MIGRATION_30_31 =
            object : Migration(30, 31) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `gym_visits` (`arrivedAt` INTEGER NOT NULL, `leftAt` INTEGER, PRIMARY KEY(`arrivedAt`))")
                }
            }

    /** De la 31 a la 32: qué repeticiones contó el reloj. */
    val MIGRATION_31_32 =
            object : Migration(31, 32) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE workout_sets ADD COLUMN countedByWatch INTEGER NOT NULL DEFAULT 0")
                }
            }

    /** De la 32 a la 33: cuánto se estuvo en cada zona de pulso. */
    val MIGRATION_32_33 =
            object : Migration(32, 33) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE workout_sessions ADD COLUMN pulseZones TEXT")
                }
            }

    /** De la 33 a la 34: lo que mide el reloj solo, como lo dormido. */
    val MIGRATION_33_34 =
            object : Migration(33, 34) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `vitals` (`vital` TEXT NOT NULL, `day` INTEGER NOT NULL, `value` REAL NOT NULL, `source` TEXT NOT NULL, PRIMARY KEY(`vital`, `day`))")
                }
            }

    /** De la 34 a la 35: la curva del pulso de cada entreno. */
    val MIGRATION_34_35 =
            object : Migration(34, 35) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE workout_sessions ADD COLUMN pulseLine TEXT")
                }
            }

    /** De la 35 a la 36: lo que se toma y las tomas hechas. */
    val MIGRATION_35_36 =
            object : Migration(35, 36) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `supplement_plans` (`id` TEXT NOT NULL, `substanceId` TEXT, `name` TEXT NOT NULL, `amount` REAL NOT NULL, `unit` TEXT NOT NULL, `times` TEXT NOT NULL, `days` INTEGER NOT NULL, `remind` INTEGER NOT NULL, `startedOn` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `supplement_intakes` (`id` TEXT NOT NULL, `planId` TEXT, `substanceId` TEXT, `name` TEXT NOT NULL, `amount` REAL NOT NULL, `unit` TEXT NOT NULL, `day` INTEGER NOT NULL, `minute` INTEGER NOT NULL, `takenAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_supplement_intakes_day` ON `supplement_intakes` (`day`)")
                }
            }

    /** Lista de todas las migraciones disponibles */
    val ALL_MIGRATIONS =
            arrayOf(
                    MIGRATION_11_12,
                    MIGRATION_12_13,
                    MIGRATION_13_14,
                    MIGRATION_14_15,
                    MIGRATION_15_16,
                    MIGRATION_16_17,
                    MIGRATION_17_18,
                    MIGRATION_18_19,
                    MIGRATION_19_20,
                    MIGRATION_20_21,
                    MIGRATION_21_22,
                    MIGRATION_22_23,
                    MIGRATION_23_24,
                    MIGRATION_24_25,
                    MIGRATION_25_26,
                    MIGRATION_26_27,
                    MIGRATION_27_28,
                    MIGRATION_28_29,
                    MIGRATION_29_30,
                    MIGRATION_30_31,
                    MIGRATION_31_32,
                    MIGRATION_32_33,
                    MIGRATION_33_34,
                    MIGRATION_34_35,
                    MIGRATION_35_36
            )
}
