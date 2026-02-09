# Estructura de Datos Completa - Lion Fitness Android

Este documento es la referencia técnica completa de la estructura de datos de la aplicación.

---

## 1. ENTIDADES DE BASE DE DATOS (Room)

### 1.1 UserEntity (`users`)

| Campo         | Tipo          | Descripción               | Tags/Notas                      |
| ------------- | ------------- | ------------------------- | ------------------------------- |
| `id`          | `String` (PK) | ID único de Supabase Auth | Inmutable                       |
| `email`       | `String`      | Email del usuario         |                                 |
| `displayName` | `String?`     | Nombre mostrado           | Obtenido de Auth                |
| `photoUrl`    | `String?`     | URL de foto de perfil     | Nullable                        |
| `tier`        | `String`      | Nivel de suscripción      | Valores: `FREE`, `PRO`, `ELITE` |
| `isOnboarded` | `Boolean`     | Si completó onboarding    | Default: `false`                |
| `gender`      | `String?`     | Género                    | Nullable                        |
| `age`         | `Int?`        | Edad                      | Nullable                        |
| `weight`      | `Double?`     | Peso actual (kg)          | Nullable                        |
| `height`      | `Double?`     | Altura actual (cm)        | Nullable                        |
| `goal`        | `String?`     | Meta del usuario          | Texto libre                     |

**Uso:** Perfil de usuario, métricas fisiológicas actuales.

---

### 1.2 ProgramEntity (`programs`)

| Campo                | Tipo               | Descripción                  | Tags/Notas                                   |
| -------------------- | ------------------ | ---------------------------- | -------------------------------------------- |
| `id`                 | `String` (PK)      | UUID único                   |                                              |
| `name`               | `String`           | Nombre del programa          |                                              |
| `executionCount`     | `Int`              | Veces ejecutado              | Incrementa al completar                      |
| `isActive`           | `Boolean`          | Si está en uso               | Solo 1 activo a la vez                       |
| `isAiCreated`        | `Boolean`          | Si lo creó IA                |                                              |
| `isSynced`           | `Boolean`          | Si está sincronizado         | Con Supabase                                 |
| `userNotes`          | `String`           | Notas del usuario            |                                              |
| `description`        | `String?`          | Descripción                  | Nullable                                     |
| `iconKey`            | `String?`          | Clave del icono seleccionado | Nullable                                     |
| `aiAnalysis`         | `String`           | Análisis de IA               | JSON o texto                                 |
| `compositionQuality` | `Float`            | Score de calidad             | 0.0 - 1.0                                    |
| `lastPerformed`      | `Long?`            | Timestamp última ejecución   | Milliseconds                                 |
| `startDate`          | `Long`             | Fecha inicio                 | Milliseconds                                 |
| `endDate`            | `Long`             | Fecha fin programada         | Milliseconds                                 |
| `difficulty`         | `Difficulty`       | Nivel de dificultad          | Enum: `BEGINNER`, `INTERMEDIATE`, `ADVANCED` |
| `recordsInProgram`   | `List<String>`     | Records logrados             | JSON via converter                           |
| `weightVolume`       | `Double`           | Volumen total (kg)           | Acumulado                                    |
| `setVolume`          | `Int`              | Total de series              | Acumulado                                    |
| `weeklyCalories`     | `Map<String, Int>` | Calorías por semana          | Ej: `{"S1": 2000, "S2": 2100}`               |
| `programBpm`         | `Map<String, Int>` | BPM por semana               | Ej: `{"S1": 140}`                            |

**Relación:** -> `WeeklyRoutineEntity` via `ProgramWeeklyRoutineCrossRef`

---

### 1.3 WeeklyRoutineEntity (`weekly_routines`)

| Campo                   | Tipo                 | Descripción                          | Tags/Notas                        |
| ----------------------- | -------------------- | ------------------------------------ | --------------------------------- |
| `id`                    | `String` (PK)        | UUID único                           |                                   |
| `name`                  | `String`             | Nombre de la rutina semanal          |                                   |
| `isProgramExecution`    | `Boolean`            | Si es parte de un programa           |                                   |
| `isIndividualExecution` | `Boolean`            | Si es rutina suelta                  |                                   |
| `isSynced`              | `Boolean`            | Sincronizado con nube                |                                   |
| `isAiCreated`           | `Boolean`            | Creada por IA                        |                                   |
| `aiAnalysis`            | `String`             | Análisis IA                          |                                   |
| `executionCount`        | `Int`                | Ejecuciones totales                  |                                   |
| `userNotes`             | `String`             | Notas                                |                                   |
| `description`           | `String?`            | Descripción                          |                                   |
| `iconKey`               | `String?`            | Clave del icono seleccionado         | Nullable                          |
| `isActive`              | `Boolean`            | **Si está activa actualmente**       | Para dashboard                    |
| `startDate`             | `Long`               | Inicio de semana                     |                                   |
| `endDate`               | `Long`               | Fin de semana                        |                                   |
| `lastPerformed`         | `Long?`              | Última ejecución                     |                                   |
| `difficulty`            | `Difficulty`         | Dificultad                           | Enum                              |
| `recordsInRoutine`      | `List<String>`       | Records                              | JSON                              |
| `muscleFocusStats`      | `Map<String, Float>` | **Distribución muscular para Radar** | Ej: `{"chest": 0.3, "back": 0.2}` |
| `compositionQuality`    | `Float`              | Calidad                              | 0.0 - 1.0                         |
| `weightVolume`          | `Double`             | Volumen total                        |                                   |
| `totalTime`             | `Long`               | Tiempo total estimado                | Milliseconds                      |
| `setVolume`             | `Int`                | Series totales                       |                                   |
| `dailyCalories`         | `Map<String, Int>`   | Calorías por día                     | Ej: `{"L": 500, "M": 450}`        |
| `weeklyBpm`             | `Map<String, Int>`   | BPM por día                          |                                   |
| `avgRir`                | `Float`              | RIR promedio                         | Repeticiones en reserva           |

**Relación:** -> `RoutineEntity` via `WeeklyRoutineRoutineCrossRef`

---

### 1.4 RoutineEntity (`routines`)

| Campo               | Tipo                | Descripción                  | Tags/Notas             |
| ------------------- | ------------------- | ---------------------------- | ---------------------- |
| `id`                | `String` (PK)       | UUID único                   |                        |
| `name`              | `String`            | Nombre de sesión             | Ej: "Pecho y Bíceps"   |
| `isAiCreated`       | `Boolean`           | Creada por IA                |                        |
| `isSynced`          | `Boolean`           | Sincronizada                 |                        |
| `executionCount`    | `Int`               | Veces ejecutada              |                        |
| `userNotes`         | `String`            | Notas                        |                        |
| `description`       | `String?`           | Descripción                  | Generada de ejercicios |
| `iconKey`           | `String?`           | Clave del icono seleccionado | Nullable               |
| `muscleGroups`      | `List<MuscleGroup>` | **Músculos trabajados**      | Enum via converter     |
| `equipmentUsed`     | `List<String>`      | Equipamiento                 | JSON via converter     |
| `lastPerformed`     | `Long?`             | Última ejecución             |                        |
| `difficulty`        | `Difficulty`        | Dificultad                   | Enum                   |
| `recordsInRoutine`  | `List<String>`      | Records                      |                        |
| `weightVolume`      | `Double`            | Volumen (kg)                 |                        |
| `setVolume`         | `Int`               | Series totales               |                        |
| `achievedRecords`   | `List<String>`      | Records logrados             |                        |
| `caloriesBurned`    | `Int`               | Calorías quemadas            | Estimado               |
| `userBpm`           | `Int`               | BPM del usuario              |                        |
| `avgRir`            | `Float`             | RIR promedio                 |                        |
| `activeDuration`    | `Long`              | Duración real (ms)           | Tiempo activo          |
| `userDuration`      | `Long`              | Duración usuario (ms)        | Tiempo total sesión    |
| `suggestedDuration` | `Long`              | Duración sugerida (ms)       | Para UI                |

**Relación:** -> `ExerciseEntity` via `RoutineExerciseCrossRef`

---

### 1.5 ExerciseEntity (`exercises`)

| Campo              | Tipo           | Descripción                | Tags/Notas             |
| ------------------ | -------------- | -------------------------- | ---------------------- |
| `id`               | `String` (PK)  | ID del catálogo            | Externo (API)          |
| `name`             | `String`       | Nombre del ejercicio       |                        |
| `bodyPart`         | `String`       | Parte del cuerpo           | Ej: "chest", "back"    |
| `equipment`        | `String`       | Equipamiento               | Ej: "barbell"          |
| `target`           | `String`       | Músculo objetivo           | Ej: "pectorals"        |
| `gifUrl`           | `String?`      | URL del GIF                | Para demostración      |
| `secondaryMuscles` | `List<String>` | Músculos secundarios       |                        |
| `instructions`     | `List<String>` | Pasos de ejecución         |                        |
| `category`         | `String`       | Categoría                  | Ej: "strength"         |
| `description`      | `String?`      | Descripción                |                        |
| `difficulty`       | `String`       | Dificultad                 | Texto                  |
| `language`         | `String`       | Idioma                     | `"en"` o `"es"`        |
| `isCustom`         | `Boolean`      | Es ejercicio personalizado | Default: `false`       |
| `userId`           | `String?`      | ID del creador             | Null si es del sistema |
| `localMediaPath`   | `String?`      | URI local foto/video       | Para custom exercises  |

**Uso:** Catálogo de ejercicios (sistema + personalizados).

---

### 1.6 ExerciseStatsEntity (`exercise_stats`)

| Campo                  | Tipo           | Descripción                     | Tags/Notas                                |
| ---------------------- | -------------- | ------------------------------- | ----------------------------------------- |
| `exerciseId`           | `String` (PK)  | FK a `ExerciseEntity`           |                                           |
| `totalReps`            | `Int`          | Repeticiones totales históricas |                                           |
| `executionHistory`     | `List<String>` | Timestamps de ejecución         | JSON                                      |
| `totalWeightVolume`    | `Double`       | Volumen total (kg)              |                                           |
| `userNotes`            | `String`       | Notas                           |                                           |
| `averageRpe`           | `Float`        | RPE promedio                    |                                           |
| `averageRir`           | `Float`        | RIR promedio                    |                                           |
| `containingRoutineIds` | `List<String>` | IDs de rutinas que lo usan      |                                           |
| `ghostData`            | `String`       | Historial detallado             | JSON: `{weight, reps, rpe}[]`             |
| `personalRecords`      | `String`       | Records personales              | JSON: `{oneRepMax, maxWeight, maxVolume}` |

---

## 2. TABLAS DE RELACIÓN (CrossRef)

### 2.1 ProgramWeeklyRoutineCrossRef

| Campo             | Tipo          | Descripción                                   |
| ----------------- | ------------- | --------------------------------------------- |
| `programId`       | `String` (PK) | FK a `ProgramEntity`                          |
| `weeklyRoutineId` | `String` (PK) | FK a `WeeklyRoutineEntity`                    |
| `weekNumber`      | `Int` (PK)    | Número de semana (1, 2, 3...)                 |
| `phaseNumber`     | `Int`         | Número de fase a la que pertenece esta semana |
| `phaseName`       | `String`      | Nombre de la fase (ej: "Volumen")             |
| `phaseFocus`      | `String`      | Enfoque de la fase (ej: "Hipertrofia")        |

### 2.2 WeeklyRoutineRoutineCrossRef

| Campo             | Tipo          | Descripción                                          |
| ----------------- | ------------- | ---------------------------------------------------- |
| `weeklyRoutineId` | `String` (PK) | FK a `WeeklyRoutineEntity`                           |
| `routineId`       | `String` (PK) | FK a `RoutineEntity`                                 |
| `dayOfWeek`       | `String` (PK) | Día: `"L"`, `"M"`, `"X"`, `"J"`, `"V"`, `"S"`, `"D"` |
| `orderInDay`      | `Int`         | Orden/Bloque (0 = Bloque 1, 1 = Bloque 2)            |

### 2.3 RoutineExerciseCrossRef

| Campo        | Tipo          | Descripción                                  |
| ------------ | ------------- | -------------------------------------------- |
| `routineId`  | `String` (PK) | FK a `RoutineEntity`                         |
| `exerciseId` | `String` (PK) | FK a `ExerciseEntity`                        |
| `orderIndex` | `Int`         | Posición en la lista (1, 2, 3...)            |
| `sets`       | `Int`         | Número de series objetivo                    |
| `reps`       | `String`      | Repeticiones objetivo. Ej: `"10-12"` o `"8"` |
| `supersetGroupId` | `String?` | UUID para agrupar ejercicios en superseries |

---

## 3. GHOST DATA (Historial Pesado)

Tablas separadas para optimización. Almacenan JSON pesado, cargado bajo demanda.

| Entidad                        | FK                | Campo           |
| ------------------------------ | ----------------- | --------------- |
| `ProgramGhostDataEntity`       | `programId`       | `ghostDataJson` |
| `WeeklyRoutineGhostDataEntity` | `weeklyRoutineId` | `ghostDataJson` |
| `RoutineGhostDataEntity`       | `routineId`       | `ghostDataJson` |

---

## 4. ENUMS

### Difficulty

| Valor          | Label          | Uso               |
| -------------- | -------------- | ----------------- |
| `BEGINNER`     | "Principiante" | Rutinas/Programas |
| `INTERMEDIATE` | "Intermedio"   | Rutinas/Programas |
| `ADVANCED`     | "Avanzado"     | Rutinas/Programas |

### MuscleGroup

| Valor       | Label             | Método Parse                 |
| ----------- | ----------------- | ---------------------------- |
| `CHEST`     | "Pecho"           | `MuscleGroup.parse("chest")` |
| `BACK`      | "Espalda"         |                              |
| `LEGS`      | "Piernas"         |                              |
| `SHOULDERS` | "Hombros"         |                              |
| `BICEPS`    | "Bíceps"          |                              |
| `TRICEPS`   | "Tríceps"         |                              |
| `ABS`       | "Abdomen"         |                              |
| `CARDIO`    | "Cardio"          |                              |
| `FULL_BODY` | "Cuerpo Completo" |                              |
| `OTHER`     | "Otro"            | Fallback                     |

### UserTier

| Valor   | Descripción       |
| ------- | ----------------- |
| `FREE`  | Usuario gratis    |
| `PRO`   | Suscripción Pro   |
| `ELITE` | Suscripción Elite |

---

## 5. MAPEO UI (ViewModels)

### 5.1 RoutinesViewModel

**Fuente:** `RoutinesRepository`
**Mapeos:**

- `RoutineWithExercises` -> `Routine` (UI)
  - `accentColor`: Hash del ID % 4 colores
  - `muscleFocus`: Calculado de `exercises.groupBy(bodyPart)`
- `WeeklyRoutineWithRoutines` -> `WeeklyRoutineData`
  - `tag`: "EN USO" si `isActive`, "Inactivo" si no
  - `workouts`: Lista de `WeeklyRoutineWorkout` mapeada de `routines`
- `ProgramWithWeeklyRoutines` -> `ProgramCardData`
  - `progress`: Calculado de `(now - startDate) / (endDate - startDate)`

### 5.2 CreateWeeklyRoutineViewModel

**Estado en memoria:**

- `_weeklySchedule`: `Map<Int, List<Routine>>` (Día -> Lista de Bloques)
- `_isRestDay`: `Map<Int, Boolean>`
- `_radarData`: Calculado de `muscleFocus` de todas las rutinas activas

**Guardado:**

1. Crea `WeeklyRoutineEntity`
2. Por cada día en `_weeklySchedule`:
   - Crea `WeeklyRoutineRoutineCrossRef` con `dayOfWeek` y `orderInDay`

### 5.3 CreateRoutineViewModel

**Estado en memoria:**

- `_exercises`: `List<RoutineExercise>` (Modelo temporal UI)
- `_radarData`: Mock hasta implementar cálculo real

**Guardado:**

1. Crea `RoutineEntity`
   - `muscleGroups`: Derivado de `exercises.map { MuscleGroup.valueOf(it.muscleGroup) }`
   - `description`: Primeros 3 nombres de ejercicios
2. Crea `RoutineExerciseCrossRef` por cada ejercicio

---

## 6. PREFERENCIAS (DataStore)

| Repositorio            | Claves                                                                                                                                   | Uso                                      |
| ---------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------- |
| `SettingsRepository`   | `language`, `themeMode`, `unitSystem`, `keepScreenOn`, `notificationsEnabled`, `soundEffects`, `hapticFeedback`, `titleFont`, `bodyFont` | Configuración global                     |
| `BodyScreenRepository` | `bodyMeasurementsOrder`                                                                                                                  | Orden de tarjetas en pantalla de medidas |

---

## 7. SINCRONIZACIÓN REMOTA

**SupabaseSource:**

- Tabla `profiles` -> `UserProfileDto`
- Campos snake_case mapeados a camelCase
