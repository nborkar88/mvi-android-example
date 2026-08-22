# MVI + Clean Architecture — To-Do Sample

A reference Android application demonstrating **Model-View-Intent (MVI)** combined with
**Clean Architecture**, using a To-Do list as the example domain.

The app supports listing, adding, toggling, deleting (with undo), filtering, and editing
tasks — all backed by a local Room database as the single source of truth.

## Tech Stack

| Concern        | Technology                                    |
|----------------|-----------------------------------------------|
| UI             | Jetpack Compose + Material 3 (dynamic color)  |
| Architecture   | MVI + Clean Architecture (data / domain / presentation) |
| Reactive       | Kotlin Coroutines + Flow                      |
| DI             | Hilt (KSP)                                    |
| Persistence    | Room (KSP)                                    |
| Navigation     | Navigation Compose                            |
| Testing        | JUnit 4, Turbine, MockK, kotlinx-coroutines-test |

## Architecture

```
┌────────────────────── PRESENTATION ──────────────────────┐
│  Composable ──Intent──▶ ViewModel ──State/Effect──▶ Composable │
│                               │                               │
├────────────────────── DOMAIN ────────────────────────────┤
│                            UseCases                          │
│                               │                              │
│                        TaskRepository (interface)            │
├────────────────────── DATA ──────────────────────────────┤
│          TaskRepositoryImpl ── TaskMapper                    │
│                │                │                            │
│                ▼                ▼                            │
│           Room DAO ◀───── TaskEntity (source of truth)       │
└──────────────────────────────────────────────────────────────┘
```

**Dependency rule:** `presentation → domain ← data`. The `domain` layer is pure Kotlin
(no Android imports); `data` implements the domain interfaces; `presentation` depends only
on domain abstractions.

## Unidirectional Data Flow

```
UI action
  → TaskListIntent (sealed interface)
  → TaskListViewModel.onIntent()
  → UseCase
  → TaskRepository
  → Room DAO
  → Flow<List<TaskEntity>>
  → ViewModel combine/stateIn
  → StateFlow<TaskListState>
  → Compose collectAsStateWithLifecycle()
```

One-shot side effects (snackbars, navigation) flow through a `Channel` as
`TaskListEffect`/`TaskEditEffect`. The ViewModel never caches the task list in memory —
Room's `Flow` is the single source of truth, so every mutation is reflected automatically.

## Package Structure

```
app/src/main/java/com/example/todo/
├── TodoApplication.kt            # @HiltAndroidApp
├── MainActivity.kt               # @AndroidEntryPoint, setContent { TodoTheme { TodoApp() } }
│
├── data/
│   ├── local/                    # TaskEntity, TaskDao, TodoDatabase (Room)
│   ├── mapper/                   # TaskMapper (entity <-> domain)
│   ├── repository/               # TaskRepositoryImpl
│   └── di/                       # DatabaseModule, RepositoryModule (Hilt)
│
├── domain/
│   ├── model/                    # Task, TaskFilter, TaskCounts (pure Kotlin)
│   ├── repository/               # TaskRepository (interface)
│   └── usecase/                  # one class per action
│
└── presentation/
    ├── contract/                 # State + Intent + Effect (MVI contract)
    ├── viewmodel/                # TaskListViewModel, TaskEditViewModel
    ├── screen/                   # TaskListScreen, TaskEditScreen
    ├── components/               # TaskItem, AddTaskBar, FilterChipsRow, ...
    ├── navigation/               # TodoNavHost, TodoRoutes
    └── theme/                    # Color, Theme, Type, Shape
```

## Build & Run

Requirements: JDK 17 and the Android SDK (API 35).

```bash
# assemble debug APK
./gradlew :app:assembleDebug

# run unit tests
./gradlew :app:test
```

Or open the project in Android Studio and run the `app` configuration.

## Tests

| Test                                      | Scope                                          |
|-------------------------------------------|------------------------------------------------|
| `AddTaskUseCaseTest`                      | input trimming / blank-title rejection         |
| `TaskMapperTest`                          | entity <-> domain round trip                    |
| `TaskListViewModelTest`                   | MVI intents → state/effects (Turbine + MockK)  |
