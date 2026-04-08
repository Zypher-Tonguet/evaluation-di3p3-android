# Rick & Morty — Locations (KMP)

Application Kotlin Multiplatform ciblant **Android** et **Desktop (JVM)**.
Elle affiche la liste des locations de l'univers Rick & Morty et permet de consulter le détail de chacune.

---

## Lancer l'application

### Android
```shell
.\gradlew.bat :composeApp:assembleDebug
```

### Desktop (JVM)
```shell
.\gradlew.bat :composeApp:run
```

---

## Architecture

Le projet suit une **Clean Architecture** stricte en trois couches isolées :

```
Presentation  ──►  Domain  ◄──  Data
```

- **Domain** : coeur de l'application. Contient uniquement les modèles métier (`Location`) et les contrats (`LocationRepository`). Zéro dépendance externe.
- **Data** : implémente les contrats du Domain. Deux sources de données : API distante (Ktor) et cache local (Room).
- **Presentation** : composables Compose + ViewModels. Suit le pattern UDF/MVI (état immutable, actions, events one-shot).

---

## Structure des modules

```
composeApp/src/
├── commonMain/
│   └── kotlin/com/example/evaluation_di3p3_kmp/
│       ├── common/                  # Utilitaires partagés (Flows, Anys)
│       ├── domain/
│       │   └── location/
│       │       ├── Location.kt              # Modèle métier
│       │       └── LocationRepository.kt   # Contrat (interface)
│       ├── data/
│       │   ├── remote/              # Ktor : LocationApi, HttpClient (expect)
│       │   │   └── responses/       # DTOs (LocationResponse, PaginatedResponse)
│       │   ├── local/               # Room : LocationDatabase, LocationDao
│       │   │   └── entities/        # LocationEntity + fonctions de mapping
│       │   ├── repositories/        # LocationRepositoryImpl
│       │   └── DataModule.kt        # Modules Koin communs + expect vals
│       ├── sound/
│       │   └── SoundManager.kt      # expect class — contrat audio cross-platform
│       ├── ui/
│       │   ├── core/
│       │   │   ├── ViewModel.kt     # Base ViewModel (UDF : state + events)
│       │   │   ├── Navigation.kt    # sealed Destination + extensions NavController
│       │   │   └── composables/
│       │   │       └── Screen.kt    # Wrapper générique Screen<State, VM>
│       │   ├── screens/
│       │   │   ├── locationlist/    # LocationListScreen + LocationListViewModel
│       │   │   └── locationdetail/  # LocationDetailScreen + LocationDetailViewModel
│       │   └── desktop/
│       │       └── DesktopApp.kt    # Layout master-detail Desktop
│       ├── App.kt                   # Racine Compose (branche mobile / desktop)
│       └── KoinInit.kt              # Initialisation Koin
│
├── androidMain/
│   └── kotlin/com/example/evaluation_di3p3_kmp/
│       ├── MainApplication.kt               # Application — initKoin(androidContext)
│       ├── MainActivity.kt                  # App(isDesktop = false)
│       ├── extensions/
│       │   └── ContextExtensions.kt         # fun Context.createSoundManager()
│       ├── sound/
│       │   └── SoundManager.android.kt      # actual — AudioTrack (sine 440 Hz)
│       └── data/
│           ├── DataModule.android.kt        # actual databaseBuilderModule + dataStoreModule
│           ├── local/DataStoreImpl.kt       # Jetpack DataStore Preferences
│           └── remote/HttpClient.android.kt # actual httpEngine = CIO
│
└── jvmMain/
    └── kotlin/com/example/evaluation_di3p3_kmp/
        ├── main.kt                           # initKoin() + App(isDesktop = true)
        ├── sound/
        │   └── SoundManager.jvm.kt           # actual — javax.sound.sampled Clip
        └── data/
            ├── DataModule.jvm.kt             # actual databaseBuilderModule + dataStoreModule
            ├── local/DataStoreImpl.kt        # java.util.prefs.Preferences
            └── remote/HttpClient.jvm.kt      # actual httpEngine = Java HttpClient
```

---

## Choix techniques

| Librairie | Rôle | Justification |
|---|---|---|
| **Ktor** | Client HTTP | Multiplatform, coroutines-native, ContentNegotiation propre |
| **Room** | Cache local SQLite | Requêtes typées, Flow réactif, KSP pour la génération de code |
| **Koin** | Injection de dépendances | Léger, multiplatform, pas de réflexion au runtime |
| **kotlinx.serialization** | Désérialisation JSON | Solution officielle Kotlin, compatible multiplatform |
| **Navigation Compose** | Navigation mobile | Centralisée, type-safe via sealed Destination |
| **BundledSQLiteDriver** | SQLite sur Desktop | Évite la dépendance à l'OS SQLite |

---

## Mécanismes cross-platform (expect / actual)

### `httpEngine` — moteur HTTP
- `androidMain` → CIO (Coroutines I/O)
- `jvmMain` → Java HttpClient (Java 11+)

### `databaseBuilderModule` / `dataStoreModule` — modules Koin plateforme
- `androidMain` → Room avec chemin Android, DataStore Preferences, SoundManager(Context)
- `jvmMain` → Room avec fichier tmp, java.util.prefs, SoundManager sans Context

### `SoundManager` — gestionnaire audio
- `expect class SoundManager` dans commonMain
- `androidMain` → AudioTrack PCM 16-bit (sine 440 Hz, 200 ms)
- `jvmMain` → javax.sound.sampled Clip (même signal synthétisé)
- Déclenché automatiquement à chaque ouverture de détail d'une location

### Fonction d'extension `Context`
`fun Context.createSoundManager(): SoundManager` — définie dans `androidMain/extensions/ContextExtensions.kt`.
Utilisée dans `DataModule.android.kt` pour injecter le SoundManager sans faire remonter Context dans les couches internes.

---

## Parcours utilisateur

### Mobile (Android)
```
LocationListScreen  →  (tap)  →  LocationDetailScreen
       ↑                                   ↑
 LocationListViewModel           LocationDetailViewModel
       └────────── LocationRepository ─────┘
                  (Remote API + Room cache)
```

### Desktop (JVM)
```
┌─────────────────────┬──────────────────────────────┐
│  Liste (1/3)        │  Détail (2/3)                │
│  LocationListContent│  LocationDetailContent        │
│  ← tap → detailVM.loadLocation(id)                 │
└─────────────────────┴──────────────────────────────┘
```

---

## Stratégie de fetch (2 sources de données)

1. **Premier appel** : Room est vide → `LocationRepositoryImpl` appelle l'API et persiste la première page.
2. **Pagination** : chaque défilement en fin de liste déclenche `loadNextPage()` → API → Room.
3. **Détail** : `getLocationById(id)` lit Room en premier ; si absent, appelle l'API et persiste avant de retourner.
4. **Épuisement** : le numéro de la prochaine page est stocké dans DataStore ; `-1` indique qu'il n'y a plus de page.
