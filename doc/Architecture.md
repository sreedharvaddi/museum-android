# Museum Android App — Architecture Overview

## 1. Project Structure

The project follows a **modular architecture** with one application module and three library modules:

```
Museum/
├── app/                        # Application module (com.sree.museum)
├── museum-collection/          # Library module (com.sree.museum.collection)
├── museum-detail/              # Library module (com.sree.museum.detail)
└── core-network/               # Library module (com.sree.museum.core)
```

### Module Responsibilities

| Module | Namespace | Role |
|--------|-----------|------|
| `app` | `com.sree.museum` | Application entry point, activity composition, navigation host |
| `museum-collection` | `com.sree.museum.collection` | Museum listing screen, paging data layer, Retrofit + Room integration |
| `museum-detail` | `com.sree.museum.detail` | Museum detail screen, image loading with Coil |
| `core-network` | `com.sree.museum.core` | Networking foundation: Retrofit clients, Gson converter, DI providers |

---

## 2. Build Configuration

All modules share the same baseline configuration via the top-level libs.versions.toml (version catalog):

```
compileSdk    = 37
minSdk        = 24
sourceCompatibility = Java 11
targetCompatibility   = Java 11
```

### Plugins & Tools

| Tool | Plugin / BOM | Purpose |
|------|-------------|---------|
| Android Library (AGP) | `alias(libs.plugins.android.library)` | Library module build |
| Kotlin Compose | `alias(libs.plugins.kotlin.compose)` | Kotlin compiler plugins for Compose |
| KSP | `alias(libs.plugins.ksp)` | Hilt annotation processing |
| Hilt Android | `alias(libs.plugins.hilt.android)` | Dependency injection |
| Kotlin Serialization | `alias(libs.plugins.kotlin.serialization)` (museum-collection only) | Sealed-class serial destinations for Navigation 3 |

### Top-level Dependencies

- **AndroidX Compose BOM** (`platform(libs.androidx.compose.bom)`) — version alignment across all Compose artifacts
- **Gson** — Retrofit JSON converter (centralized in `core-network`)
- **SquareUp Retrofit 2** — HTTP client (`api` dependency in `core-network`, transitively consumed)

---

## 3. Dependency Injection (Hilt + KSP)

Each module defines its own Hilt modules; the application module provides `@InstallIn(SingletonComponent::class)` and app-level bindings.

### DI Module Locations

```
app/src/main/.../di/          → ApplicationComponent, @Module providers
museum-collection/src/.../di→ CollectionModule (PagingSource, RemoteMediator, RepoImpl)
museum-detail/src/.../di      → DetailModule (@Provides ViewModelFactory / Repository)
core-network/src/.../di       → NetworkModule (Gson, Retrofit instances)
```

### core-network — NetworkModule.kt

Centralizes networking infrastructure:

1. **`gsonBuilderProvider()`** — Configures `GsonBuilder` with date serialization
2. **`gsonConverterFactoryProvider(gson)`** — Creates `GsonConverterFactory`
3. **Default Retrofit instance** (`@Named("baseRetrofit")`) — Standard baseUrl from config
4. **`museumBaseUrlQualifierProvider()`** → `"MuseumBaseUrl"` qualifier — Provider for the annotation class itself (Hilt allows injecting the qualifier type)
5. **`@MuseumBaseUrl` qualified Retrofit** (`@Provides @Named("museumBaseUrl")`) — Separate endpoint using the custom baseUrl + interceptor chain

Key `@Qualifier` annotations:

- `@Retention(AnnotationRetention.BINARY) @QualifiedBy(String::class)` annotation class for `@MuseumBaseUrl`, enabling type-safe injection of a Retrofit client for the museum API base URL.
- `@Named("baseRetrofit")` — Marks the default Retrofit instance.

### Module Dependency Chain (Transitive via `api`)

```
museum-collection ──(api project(":core-network"))──► core-network  (Gson, Retrofit)
museum-detail   ──(api project(":core-network"))──► core-network  (Gson, Retrofit)
app             uses both museum-collection + museum-detail directly
```

The `api` keyword exposes Retrofit/Gross interfaces transitively so consuming modules can reference types like your custom API service interfaces without redeclaring Retrofit dependencies.

---

## 4. Data Layer

### High-Level Flow

```
API / RemoteMediator ──► Retrofit ──► Gson Deserialization ──►
    MuseumRepoImpl (PagingSource + Room Cache)
          │
     [Room Database: MuseumDao, MuseumEntity]
          │
    PagingData<domainModel>
          │
       ViewModel ──► Compose UI (collectAsLazyPagingItems)
```

### museum-collection — Data Layer

**`MuseumRepoImpl`** is a `paging3.PagingSource<PK, T>` that combines remote API calls with local Room caching:
- Implements `load()` to fetch from the API endpoint or return cached data when offline.
- Uses **`RemoteMediator`** (Room + Paging 3 integration) for page-based remote loading keyed by room keys.

**Data classes / models:**
- `ApiResponse<T>` sealed interface (`core-network`) with `safeApiCall()` suspend helper — wraps raw Retrofit responses into a type-safe result contract for upstream consumption.

### Room Persistence

- **`MuseumDao`** – Data Access Object for museum entities, providing CRUD and paging queries.
- **`MuseumEntity`** – `@Entity` class mapped from API response JSON (Gson field mapping).
- **Room database instance** typically created via Hilt `@Provides @Singleton` with an in-memory or disk-backed `RoomDatabase`.

### museum-detail — Domain Layer

```
museum-detail/…/domain/MuseumRepository.kt   → domain interface
museum-detail/…/di/DetailModule.kt          → provides the repository impl
museum-detail/…/ui/MuseumDetailViewModel.kt → ViewModel with sealed UI state
```

---

## 5. Domain Models & API Interfaces

### API Service Interfaces (core-network)

Defined in `core-network/src/main/java/com/sree/museum/core/network/api/` – these are the Retrofit interfaces consumed transitively:

| Interface | Key Endpoint(s) | Description |
|-----------|-----------------|-------------|
| `MuseumApi` | `GET /museum-list` | Returns paginated museum list (the paging source delegates to this) |
| `DetailApi` | `GET /detail/{id}` | Returns detailed info for a single museum by ID |

### Domain Models

```
museum-collection/…/domain/model/MuseumModel.kt
  └── data class representing parsed Museum API response (Gson-mapped fields: name, description, image, location, etc.)

museum-detail/…/domain/model/MuseumDetailResponse.kt
  └── data class for detailed museum info from /detail/{id} endpoint
```

---

## 6. UI Layer & Navigation

### museum-collection — Museum List Screen

**Screen:** `MuseumListScreen` (`com.sree.museum.collection.ui.view`)
- **Layout:** Responsive grid — `LazyVerticalGrid(< 1280dp → 2 cols, else → 3 cols)` for gallery view; fallback `LazyColumn` with top filter bar for smaller screens.
- **Empty state loading:** Shows a "loading" progress bar (animated `CircularProgressIndicator`) when the paging list is empty or initial load in progress.
- **Network state awareness:** Displays a snackbar via `Scaffold`'s `snackbarHost` adapter when a network error page occurs (`errorLoadingSnackbarHost`).

**Screens & Components:**
```
MuseumListScreen.kt                  → Main composable entry (Scaffold wrapping list)
GridCellImageCard.kt                 → Reusable grid item with image loading
MuseumGalleryScreen.kt               → Full-screen gallery mode when user taps a card
FilterBarComposables.kt              → Top filter/search bar components
```

### museum-detail — Museum Detail Screen

**ViewModel:** `MuseumDetailViewModel` (`com.sree.museum.detail.ui.view`)

UI state is modelled as a sealed hierarchy:
- `Loading / Success(MuseumDetailResponse) / Error` (or similar domain-specific variants)

The composable screen collects this sealed UI state and renders the appropriate layout:
- **Success:** Museum title, description, and image (loaded via Coil).
- **Error:** Snackbar-style error display from the state.
- **Loading:** Indeterminate progress indicator.

### app — Entry Point & Navigation 3

**`MainActivity.kt`** (`com.sree.museum.ui`) is the application's sole Activity:

1. **Entry point function:** A top-level `@Composable fun entryProvider(composeNavigator: ComposeNavigator)` that delegates to the Navigation composable.
2. **Screen router:** The `rememberNavScreen` lambda reads the current NavBackStackEntry and matches against a sealed class `@Serializable object` — used as typed keys for AndroidX Navigation 3.
3. **Destination types (Navigation 3):** The destinations are defined in `MuseumDestinations.kt`:
   ```kotlin
   // museum-collection/…/ui/nav/MuseumDestinations.kt
   @Serializable object MuseumList       // Home — the list screen key
   @Serializable data class MuseumDetail(val id: String, val fromGallery: Boolean) // Detail with gallery context
   ```

   Navigation 3 convention: **destination types are `@Serializable` sealed classes / objects** (not strings). The activity's NavHost maps type → composable.

---

## 7. Tech Stack Summary

| Category | Technology | Version / Reference |
|----------|------------|---------------------|
| Language | Kotlin | per version catalog |
| UI | Jetpack Compose + Material 3 | AndroidX Compose BOM |
| Navigation | **AndroidX Navigation 3** (Compose) | Sealed-class `@Serializable` destinations, `ComposeNavigator`, `entryProvider`, `rememberNavScreen` |
| Dependency Injection | Hilt + KSP | Hilt Android plugin, KSP compiler plugin |
| Local DB | Room | Data persistence + paging integration |
| Paging | Paging 3 | `PagingSource` with `RemoteMediator` |
| Image Loading | Coil (`io.coil.kt`) | Async image loading in Compose |
| Networking | Retrofit 2 (SquareUp) | `api` exposed transitively from `core-network` |
| JSON | Gson | Custom `GsonBuilder` via Hilt, GsonConverterFactory |
| Build | KSP (Kotlin Symbol Processing) | Hilt annotation processor replacement |
| Kotlin Serialization | kotlinx-serialization | Sealed-class destinations for Navigation 3 routing |

---

## 8. Key API Endpoints

| Endpoint | Module | Method | Notes |
|----------|--------|--------|-------|
| `/museum-list` | `museum-collection` | GET | Paginated museum list; paging source delegates to this |
| `/detail/{id}` | `museum-detail` | GET | Detail for a single museum by identifier |

Both endpoints share the same Retrofit infrastructure (`core-network`) but may hit different base URLs (default vs. `@MuseumBaseUrl` qualified client). Gson handles all JSON deserialization, mapping into `data class` models consumed by the domain layer.

---

## 9. Module Diagram

```
                      ┌──────────────┐
                      │     app      │
                      │ MainActivity│
                      │ entryProvider│
                      │rememberNavScreen│
                      └──────┬───────┘
                             │
              ┌──────────────┴──────────────┐
              │                             │
   ┌──────────▼──────────┐       ┌─────────▼────────■
   │  museum-collection  │       │     museum-detail    │
   │ ├── di/             │       │  └── di/              │
   │ ├── data/           │       │  └── domain/          │
   │ │   ├── RemoteMediator│     │  └── ui/             │
   │ │   ├── MuseumDao       │   │     ├── view/         │
   │ │   ├── MuseumRepoImpl│   │     └─────────┘        │
   │ ├── domain/          │   │                        │
   │ │   └── model/         │   │                    │  ┌────────────┐ │
   │ ├── ui/              │   │       api  ─────  ├──│  core-network│ │
   │ │   ├── nav/MuseumDestinations.kt│  │           └────────────┘ │
   │ │   ├── view/MuseumListScreen.kt │──►| (Retrofit + Gson)      │
   │ │   ├── GridCellImageCard.kt     │   |                         │
   │ │   └── ...                        │                          │
   └───────────────────────────────┘  └───────────────────┘
```

---

## Appendix: A Complete API Endpoint

For reference, a typical Retrofit endpoint from `core-network` looks like:

```kotlin
interface MuseumApi {
    @GET("/museum-list")
    suspend fun getMuseumList(): Response<ApiResponse<List<MuseumModel>>>
}
```

The response is wrapped in **`ApiResponse<T>`** (a sealed interface in `core-network`) and processed by the `safeApiCall()` helper on the consuming side before mapping to local Room entities or domain models.

### Architecture Diagram - Complete Module Dependencies

```
┌───────────────── app ───────────────┐
│                                     │
│  MainActivity.kt                    │
│   entryProvider / rememberNavScreen │
│         │              │             │
│ MuseumListScreen        MuseumDetail│
│ (museum-collection)     (museum-detail)│
│       │                          │   │
│   MuseumApi            DetailApi    │
│       │                          │   │
│  ────────────────────────────────── │
          │                         │
┌─────────▼────────────────────────▼─┐ │
│           core-network              │ │
│                                     │ │
│ @MuseumBaseUrl ────────────────► Retrofit Instances │
│ GsonBuilder / GsonConverterFactory   │ │
│  ApiResponse<T> + safeApiCall      │ │
└────────────────────────────────────────┘
```
