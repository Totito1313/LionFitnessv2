---
name: Architectural Consistency & Testing
description: Standards for error handling, ViewModel patterns, testing, logging, directory structure, and optimization.
---

# Architectural Consistency & Testing Skill

This skill governs the code quality, error handling standards, and architectural patterns required to keep LionFitness stable and robust.

## 1. Project Structure & Directories
- **Feature-First Organization**: Group code by feature, not just type.
  - *Preferred*: `ui/screens/workout/components`, `data/repository/workout`
  - *Avoid*: Dumping all ViewModels in one generic `viewmodels` folder.
- **File Naming**:
  - Classes: `PascalCase` (e.g., `RoutineRepository`).
  - Variables/Functions: `camelCase`.
  - layout XML (if used): `snake_case` (e.g., `activity_main.xml`).

## 2. Global Error Handling
- **Repository Pattern**:
  - Repositories should **NEVER** let an exception crash the app.
  - Use `runCatching` for Disk/Network operations.
  - Return `Result<T>` or a custom `Resource<T>` wrapper (Success/Error/Loading) to the ViewModel.
- **Exceptions**:
  - Log every exception with a meaningful stack trace before returning the error state.

## 3. ViewModel Patterns
- **State Management**:
  - Expose a single `StateFlow` (e.g., `uiState`).
  - State classes should be immutable `data class`.
- **Concurrency**:
  - Use `viewModelScope`. Avoid `GlobalScope`.
- **Initialization**:
  - Load data in `init {}` only if it's lightweight. For user data, use a trigger from the UI (`LaunchedEffect`).

## 4. Performance & Optimization
- **Recomposition**:
  - Use `derivedStateOf { ... }` for heavy calculations in Composables.
  - Mark immutable data classes with `@Stable` or `@Immutable` if Compose compiler struggles to infer it.
- **Lists**:
  - Always use `LazyColumn`/`LazyRow` for lists > 10 items.
  - Use `key = { item.id }` in items to prevent unnecessary redraws during sorting/filtering.
- **Images**:
  - Resize SVGs/Bitmaps if they are causing lag.

## 5. Clean Architecture
- **Layering**: UI -> ViewModel -> UseCase (Optional) -> Repository -> DataSource.
- **Dependency Injection**: Always use Hilt. Never manual instantiation.
