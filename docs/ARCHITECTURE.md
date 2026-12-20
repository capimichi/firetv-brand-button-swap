# Architecture

Small Android app, single Gradle module, packages by layer. The goal is that
**each class has one clear job** and that business rules are testable without a
device.

## Packages

```
dev.capimichi.firetvbuttonswap/
├── domain/     pure Kotlin: model, repository contract, use case (SwapEngine)
├── data/       Android implementations of domain contracts (prefs, PackageManager)
├── service/    Android framework adapters (AccessibilityService, launcher, killer)
└── ui/         Activity, presenter, custom views, dialogs (MVP)
```

Android resources live in `app/src/main/res/` with the framework's fixed
categories: `layout/` (view templates), `values/` (strings, colors, themes),
`drawable/` (icons), `xml/` (accessibility config).

## Responsibilities

| Package | Knows about | Never knows about |
|---|---|---|
| `domain` | Kotlin only | `android.*`, UI, storage |
| `data` | `android.*`, `domain` | `ui`, `service` |
| `service` | `android.*`, `domain`, `data` | `ui` |
| `ui` | `android.*`, `domain`, `data` | `service` internals |

Dependency direction: `ui`/`service` → `data` → `domain`.

### domain

- `BrandButton` — the four branded buttons, each mapped to the stock app they launch.
- `ButtonMapping` — immutable user configuration (`enabled`, `targetPackage`).
- `MappingRepository` — storage contract.
- `InstalledAppProvider` / `AppInfo` — contract to list launchable apps.
- `SwapEngine` — the use case: given a foreground package, decide whether to
  replace it, launch the target and reclaim the source. Its collaborators
  (`AppLauncher`, `ProcessKiller`, `Clock`) are interfaces, so tests use fakes.

### data

- `PrefsMappingRepository` — `MappingRepository` on SharedPreferences.
- `PackageManagerAppProvider` — `InstalledAppProvider` on PackageManager.

### service

- `SwapAccessibilityService` — framework entry point; forwards window events to
  `SwapEngine`. No decisions.
- `AndroidAppLauncher` — `AppLauncher` on `startActivity` (leanback intent first).
- `AndroidProcessKiller` — `ProcessKiller` on `killBackgroundProcesses`, delayed
  so the source app is already in the background.

### ui

MVP, manual dependency injection, no AndroidX:

- `MainActivity` — passive view: renders, forwards input, checks accessibility status.
- `MainView` — the view contract implemented by the Activity.
- `MainPresenter` — presentation logic (calls `MappingService`-equivalent:
  `MappingRepository` and `InstalledAppProvider`, then tells the view to render).
- `MappingRowView` — custom `LinearLayout` encapsulating one row.
- `AppPickerDialog` — D-pad friendly app picker.

## Why the watchdog

Fire OS handles the branded buttons inside the stock launcher; third-party apps
cannot intercept the key press (see README). So the app observes which app comes
to the foreground: if it is one of the four stock apps and the user mapped it,
it opens the replacement and kills the source.

## Conventions

- Packages lowercase, no underscores; classes `PascalCase`; resources `snake_case`.
- Layouts: `<type>_<context>.xml`; ids: `<context>_<element>`.
- Preferences keys: `mapping.<button>.enabled` / `mapping.<button>.target`.
- No business logic in `MainActivity`; no Android imports in `domain`.
- New behaviour goes into `SwapEngine` (with a test) or the presenter, not the
  Activity.

## Tests

```sh
./gradlew test
```

`SwapEngineTest` covers: active mapping, disabled mapping, target == source,
unrelated packages, debounce, failed launch.
