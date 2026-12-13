<p align="center">
  <img src="docs/assets/route-logo.svg" alt="Route Up" width="160" />
</p>

<h1 align="center">Sizzle: the Route recipe finder</h1>

<p align="center">
  One Kotlin codebase, two native apps (Android and iOS), with more than 95% of the code shared.<br/>
  The companion project for the <b>Kotlin Multiplatform crash course</b> by John Safwat at Route.
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="Compose Multiplatform" src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4" />
  <img alt="Ktor" src="https://img.shields.io/badge/Ktor-3.6.2-087CFA" />
  <img alt="Koin" src="https://img.shields.io/badge/Koin-4.2.2-F88909" />
  <img alt="Room" src="https://img.shields.io/badge/Room-2.8.4-3DDC84" />
  <img alt="Platforms" src="https://img.shields.io/badge/platforms-Android%20%7C%20iOS-0C247A" />
</p>

---

## Project overview

Sizzle is a recipe finder built on [TheMealDB](https://www.themealdb.com/api.php). It uses Compose Multiplatform, so the UI lives in `commonMain` together with the networking, the database and the ViewModels.

### Features

- **Home:** a Route header, category chips with photos, and a 2-column meal grid ("Popular picks" until you choose a category). Tapping the active chip again deselects it.
- **Recipe details:** a hero photo, tags, a meta line, ingredient rows with measures, and a "Watch on YouTube" button.
- **Saved:** favourite meals, saved with Room on both platforms. The list updates live through `Flow`.
- **States:** skeleton loaders while loading, and separate empty and error states with a retry button.

### Tech stack

| Concern | Library |
|---|---|
| Shared code | Kotlin Multiplatform (Android + iOS targets) |
| UI | Compose Multiplatform, Material 3, `composeResources` (fonts and vector drawables) |
| Networking | Ktor client + kotlinx.serialization (`ignoreUnknownKeys = true`) |
| Dependency injection | Koin (`koin-core`, `koin-compose-viewmodel`) |
| Navigation | Navigation Compose with type-safe `@Serializable` routes |
| Persistence | Room KMP + bundled SQLite driver (KSP) |
| Images | Coil 3 |

### Architecture

The app uses **Clean Architecture** with an **MVI** presentation layer. Dependencies point inward, so the domain layer depends on nothing.

```
Presentation  ──▶  Domain  ◀──  Data
(Views, ViewModels,   (entities, repo      (Ktor API client, DTOs,
 State, Events)        interface, use cases) mappers, Room DAO, repo impl)
```

- **State:** each screen exposes a `StateFlow<State>`. Async data is wrapped in `Resources<T>` (`INIT`, `LOADING`, `SUCCESS`, `FAIL`).
- **Events:** the UI sends a sealed `Events` type to `viewModel.doAction(event)`.
- **Results:** the repository catches failures and returns `Results.Success` or `Results.Fail`. It always rethrows `CancellationException`.

### Project structure

```
Sizzle-KMP-RouteUp/
├── androidApp/                     # Android entry point (MainActivity, SizzleApplication → initKoin)
├── iosApp/                         # iOS entry point (SwiftUI host for ComposeUIViewController)
├── gradle/libs.versions.toml       # version catalog
└── shared/src/
    ├── commonMain/
    │   ├── composeResources/       # fonts (Space Grotesk, Plus Jakarta Sans) + vector icons
    │   └── kotlin/com/route/sizzle/
    │       ├── core/
    │       │   ├── databae/        # Room AppDatabase + expect AppDatabaseConstructor
    │       │   ├── di/             # Koin modules + initKoin(), expect platformModule
    │       │   ├── network/        # ApiClientFactory (Ktor), Results, Resources/Status
    │       │   ├── routes/         # HomeRoute, DetailsRoute
    │       │   └── theme/          # AppColors, AppType, AppTheme
    │       └── features/meals/
    │           ├── data/           # api, models (DTOs + Room entity), mapper, database (DAO), repo impl
    │           ├── domain/         # entities, MealsRepo, use cases
    │           └── presentation/   # home (Home + Saved tabs), details, shared composables
    ├── androidMain/                # actual platformModule: Room builder with Android context
    ├── iosMain/                    # actual platformModule: Room builder in NSDocumentDirectory, MainViewController
    ├── commonTest/ · androidHostTest/ · iosTest/
```

### API endpoints used

Base URL: `https://www.themealdb.com/api/json/v1/1/`

| Endpoint | Used for |
|---|---|
| `categories.php` | Category chips |
| `filter.php?c={category}` | Meal grid (summaries only; an empty category returns `{"meals": null}`) |
| `lookup.php?i={idMeal}` | Recipe details (ingredients, instructions, YouTube link) |

---

## Course content overview

**Kotlin Multiplatform: build Sizzle for Android and iOS from one Kotlin codebase, with Clean Architecture and MVI.**

| | |
|---|---|
| **Instructor** | John Safwat |
| **Format** | Recorded crash course, 12 videos |
| **Length** | 2h 30m core + 15m bonus (about 3h with buffer) |
| **Prerequisites** | Required: Kotlin basics. Nice to have: mobile experience (Android, iOS, Flutter or React Native) |
| **Tools** | Android Studio, Xcode on macOS (for iOS), `kdoctor` to check your setup |

Every episode ends with a checkpoint that runs on both platforms.

### Roadmap: four acts and a bonus

| Act | Episodes | Time |
|---|---|---|
| **1. Foundations** | What is KMP? · Clean Architecture + MVI · Create the project | 32 min |
| **2. Building blocks** | Compose MP & design system · State & MVI base · Ktor & networking | 48 min |
| **3. First feature** | Home feature · Koin as DI · Navigation | 44 min |
| **4. Ship it** | Detail & Saved · Side-by-side demo | 26 min |
| **Bonus** | Room database | 15 min |

### Episodes

| # | Episode | Time | What you learn |
|---|---|---|---|
| 1 | **What is KMP?** | 10 min | KMP vs Compose Multiplatform, the sharing spectrum, how KMP compares with native, Flutter and React Native, and who the course is for |
| 2 | **Clean Architecture + MVI** | 12 min | The Presentation, Domain and Data layers, why dependencies point inward, State / Intent / Effect, and the folder structure (theory, no code) |
| 3 | **Create the project** | 10 min | The KMP wizard, project anatomy, source sets and dependencies, and `expect` / `actual` |
| 4 | **Compose MP & design system** | 15 min | How CMP renders on Android and iOS, `composeResources`, the Route v2 color, type and shape tokens, and `SizzleTheme` |
| 5 | **State, recomposition & MVI base** | 15 min | UI = f(State), the broken counter trap, state hoisting, StateFlow vs SharedFlow, and the base classes |
| 6 | **Ktor, serialization & inspector** | 18 min | TheMealDB API and its 4 gotchas, Ktor `HttpClient`, mapping DTOs to the domain, safe API calls, and a network inspector |
| 7 | **Build the Home feature** | 20 min | Data, domain and presentation layers. At the end it compiles but doesn't run yet. |
| 8 | **Koin as DI** | 12 min | One module per layer, platform modules with `expect` / `actual`, starting Koin, and `koinViewModel()`. Now the app runs. |
| 9 | **Navigation** | 12 min | Type-safe routes, bottom tabs, the detail screen, and navigation as an MVI effect |
| 10 | **Detail & Saved** | 20 min | The recipe detail sheet, save toggle, Saved tab, toasts and badge, reusing the same MVI pattern |
| 11 | **Room database** *(bonus)* | 15 min | Room KMP setup, entity, DAO, database, database builders per platform, and swapping the in-memory map for the DAO |
| 12 | **Final side-by-side demo** | 6 min | A checklist run on Android and iOS side by side, plus take-home challenges |

### What you'll be able to do

- Explain what KMP and CMP compile to on each platform
- Structure an app with Clean Architecture + MVI
- Build a themed Compose Multiplatform UI
- Use Ktor + serialization with a native engine on each platform
- Wire Koin, type-safe navigation and Room
- Ship one app to Android and iOS

### Take-home challenges

1. **Test:** unit-test a use case in `commonTest`.
2. **Filter:** filter the saved recipes locally on the Saved tab.
3. **Persist:** if you skipped the Room episode, persist the saved recipes with Room, DataStore or Multiplatform Settings.
4. **Accessibility:** check color contrast and add `liveRegion = Polite` to the toast.

---

## Getting started

### Requirements

- Android Studio (latest stable) with the Kotlin Multiplatform plugin
- Xcode on macOS, for the iOS app
- Optional: run `kdoctor` to verify your environment

### Running the apps

- **Android:** use the `androidApp` run configuration, or `./gradlew :androidApp:assembleDebug`
- **iOS:** open [`/iosApp`](./iosApp) in Xcode and run it

> **Tip:** switch Android Studio to *Project* view. Otherwise `iosApp` and `iosMain` can look hidden.

### Running tests

- Android host tests: `./gradlew :shared:testAndroidHostTest`
- iOS simulator tests: `./gradlew :shared:iosSimulatorArm64Test`

---

<p align="center">
  Made for <b>Route</b> by <b>John Safwat</b><br/>
  Learn more about <a href="https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html">Kotlin Multiplatform</a>
</p>
