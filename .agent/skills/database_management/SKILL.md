---
name: Database Management
description: Standards for modifying the Room database, Enums, and data flow.
---

# Database Management Skill

This skill governs all modifications to the data layer, including Room database entities, DAOs, Repositories, and Data Documentation.

## 1. Documentation First
- **Golden Rule**: Before making ANY change to the database schema, read `DATA_STRUCTURE.md`.
- **Update Rule**: If you modify, add, or delete a field/entity, you **MUST** update `DATA_STRUCTURE.md` immediately.
- **Data Flow**: Refer to `ROUTINES_DATA_FLOW.md` for understanding complex flows like Routine -> WeeklyRoutine -> Program.

## 2. Room Database Architecture
- **Entities**: Keep entities flat. Use `CrossRef` tables for relationships (Many-to-Many).
  - Example: `RoutineExerciseCrossRef` instead of storing a list of exercises inside `RoutineEntity`.
- **Enums**: Use Enums for categorical data (e.g., `Difficulty`, `MuscleGroup`).
  - Ensure TypeConverters exist and are registered in the Database class.
- **Ghost Data**:
  - Heavy JSON data (like detailed movement history or massive logs) should **NOT** be in the main Entity if it's not needed for the list view.
  - Use the "Ghost Data" pattern: separate tables (e.g., `ProgramGhostDataEntity`) loaded lazily/on-demand.

## 3. Data Integrity & Logic
- **Validation**: Validate data in the `ViewModel` or `UseCase` before sending it to the Repository.
- **UUIDs**: Use String UUIDs for flexible IDs, generated on creation.
- **Sync**: Keep `isSynced` flags to track what needs to be pushed to Supabase.

## 4. Supabase Integration
- Map local entities to DTOs for Supabase.
- Ensure field naming conventions are respected (camelCase vs snake_case).
