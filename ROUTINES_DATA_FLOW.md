# Flujo de Datos: Módulo de Rutinas y Creación

Este documento explica en detalle cómo fluyen los datos en el módulo de rutinas, desde la vista hasta la base de datos, incluyendo la lógica de creación y las estructuras intermedias.

## 1. Visualización de Rutinas (`RoutinesScreen`)

La pantalla principal de rutinas actúa como un "Hub" que agrega tres tipos de datos principales.

### **Fuentes de Datos**
El `RoutinesViewModel` combina flujos del `RoutinesRepository` para exponer un `RoutinesUiState`.

1.  **Rutinas Individuales (`RoutineEntity`)**
    *   **Origen:** `GetAllRoutinesUseCase` -> DB (`routines` table).
    *   **Mapeo:** Se convierten a objetos UI simples. Si no tienen descripción, se genera una basada en los primeros 3 ejercicios.
    *   **Uso:** Pestaña "Mis Rutinas". Permite iniciar una sesión de entrenamiento individual.

2.  **Rutinas Semanales (`WeeklyRoutineEntity`)**
    *   **Origen:** `GetAllWeeklyRoutinesUseCase` -> DB (`weekly_routines` table).
    *   **Relaciones:** Utiliza `WeeklyRoutineWithRoutines` para traer las rutinas asignadas a cada día.
    *   **Lógica Visual:**
        *   Se calcula el progreso semanal (días completados vs total).
        *   Se asignan colores de gradiente basados en el ID (hash) para consistencia visual.
    *   **Interacción:** El "Switch" de activar/desactivar actualiza el campo `isActive` en la base de datos, asegurando que solo una rutina sea la "actual" para el Dashboard.

3.  **Programas (`ProgramEntity`)**
    *   **Origen:** `GetAllProgramsUseCase` -> DB (`programs` table).
    *   **Estado:** Muestra si está `Activo`, `Completado` o `Nuevo`.
    *   **Cálculo de Progreso:** Basado en `executionCount` vs duración estimada.

---

## 2. Creación de Rutina Individual (`CreateRoutineScreen`)

Este flujo permite crear una sesión de entrenamiento "desde cero" (ej. "Pecho y Bíceps").

### **Estado en Memoria (`CreateRoutineViewModel`)**
Antes de guardar, los datos viven en variables temporales (`MutableStateFlow`):
*   `_routineName`: String.
*   `_exercises`: Lista de objetos temporales `RoutineExercise` (ID único, nombre, músculo).
*   `_duration` & `_level`: Selectores de UI.

### **Proceso de Guardado**
Al pulsar "Guardar", se transforma el estado en memoria a una entidad persistente:

1.  **Generación de ID:** UUID aleatorio.
2.  **Cálculo de Metadatos:**
    *   **MuscleGroups:** Se infieren de los objetivos de los ejercicios añadidos (ej. si añades Press Banca -> CHEST). Si falla, usa fallback (`CHEST`).
    *   **Calorías Estimadas:** Fórmula simple basada en la duración seleccionada (5 cal/min).
    *   **Volumen:** Suma de series (`setVolume`).
3.  **Inserción:**
    *   Se crea `RoutineEntity`.
    *   Se insertan `RoutineExerciseCrossRef` para vincular los ejercicios seleccionados con sus series y repeticiones.

---

## 3. Creación de Rutina Semanal (`CreateWeeklyRoutineScreen`)

Este flujo permite organizar rutinas individuales en un calendario semanal (Lunes a Domingo).

### **Estado en Memoria (`CreateWeeklyRoutineViewModel`)**
*   `_weeklySchedule`: Un `Map<Int, List<Routine>>` donde la clave es el índice del día (0=Lunes, 6=Domingo).
*   `_isRestDay`: Mapa booleano para marcar días de descanso explícitos.

### **Selección de Rutinas**
*   Usa un diálogo (`RoutineSelectionDialog`) que lista las rutinas individuales existentes (`RoutineEntity`) filtradas por dificultad o nombre.
*   Al seleccionar una rutina para el "Lunes", se añade a la lista correspondiente en `_weeklySchedule` (Modelo de BOQUES: Mañana/Tarde o Calentamiento/Fuerza).

### **Radar Chart (Gráfico de Araña)**
*   **Actual:** Implementación precisa agregando datos reales.
*   **Lógica:** Itera sobre todos los bloques (Rutinas) asignados a la semana. Suma los valores de enfoque muscular normalizados (0-1) que provienen de `Routine.muscleFocus` (calculado desde los ejercicios de la rutina).

### **Proceso de Guardado**
1.  **Entidad Padre:** Crea `WeeklyRoutineEntity`.
2.  **Relaciones (CrossRef):** Itera sobre el mapa `_weeklySchedule`. Para cada día con rutina asignada:
    *   Crea `WeeklyRoutineRoutineCrossRef`.
    *   Asigna `dayOfWeek` (ej. "L", "M") basado en el índice.
    *   Si hay múltiples sesiones en un día, incrementa `orderInDay`.

---

## 4. Creación de Programas (`CreateProgramScreen`)

Este flujo (aún en desarrollo activo) organiza semanas en fases a largo plazo.

### **Brecha de Implementación Actual**
*   Gestiona `phases` (`List<ProgramPhase>`) en memoria.
*   **Limitación:** Actualmente, al "Añadir Semana a Fase", usa una rutina semanal *falsa/placeholder* (`WeeklyRoutineUi(id="mock"...)`).
*   **Objetivo:** Necesita conectarse al selector de `WeeklyRoutineEntity` reales para vincular IDs existentes.

### **Estructura de Datos Esperada**
*   **Entidad:** `ProgramEntity`.
*   **Relación:** `ProgramWeeklyRoutineCrossRef` que vincula el Programa con las Semanas, añadiendo el campo `weekNumber` (Semana 1, Semana 2, etc.).

---

## Resumen de Flujo Crítico
1.  **Usuario** crea Rutinas Individuales (`RoutineEntity`).
2.  **Usuario** usa esas rutinas para armar una Semana (`WeeklyRoutineEntity + CrossRef`).
3.  **Usuario** usa esas semanas para armar un Programa (`ProgramEntity + CrossRef`).
4.  **Dashboard** lee la `WeeklyRoutine` activa y muestra los ejercicios del día actual.
