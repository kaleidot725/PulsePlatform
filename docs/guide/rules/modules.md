# Modules and Koin

Module and Koin rules enforce Clean Architecture dependency directions, consistent package layouts, desktop/mobile product separation, and centralized DI wiring. They inspect file `import` statements and work on both desktop and mobile projects.

## Layers

By default, `assertPulseModuleConventions()` expects a Now in Android–style module layout (`PulseModuleLayout.NowInAndroid`). Modules outside these patterns are ignored.

| Module | Layer |
|---|---|
| `app` | Application entry point and DI wiring |
| `feature/<name>` | Feature UI and ViewModels (`feature/<name>/api` and `/impl` are treated as the same feature) |
| `core/domain` | Domain entities (`model`), repository interfaces (`repository`), and optional use cases (`usecase`) |
| `core/data` | Repository implementations (`repository`), data sources (`local`), and storage models (`model`) |
| `core/designsystem` | Theme and domain-agnostic UI primitives, grouped by kind (`button`, `card`, `theme`) |
| `core/ui` | Shared composables that render domain entities across features |
| any other `core/<name>` | Support modules (e.g., `core/common`, `core/testing`) |

## Direction

`core/domain` sits at the center and depends on no other layer (except support modules). Unlike Now in Android—where `domain` depends on `data`—PulsePlatform places repository interfaces in `core/domain` and implementations in `core/data`. Features depend on `core/domain`, never on `core/data`, and `app` wires the implementations together.

`core/designsystem` also depends on nothing except support modules; its components accept plain values and callbacks. Shared composables that accept domain entities belong in `core/ui`.

```mermaid
flowchart TB
    app --> feature["feature/*"]
    app --> data["core/data"]
    feature --> domain["core/domain"]
    feature --> ui["core/ui"]
    feature --> designsystem["core/designsystem"]
    data --> domain
    ui --> domain
    ui --> designsystem
```

## Rules

| Check | Rule |
|---|---|
| Nothing depends on the app | No module imports from `app` |
| Features are independent | A feature does not import from any other feature |
| The core never depends on features | No core module imports from a feature |
| The domain depends on nothing | `core/domain` imports only from support modules |
| The data layer implements the domain | `core/data` imports only from `core/domain` and support modules |
| The design system stands alone | `core/designsystem` imports only from support modules |
| Shared UI only draws | `core/ui` imports only from `core/domain`, `core/designsystem`, itself, and support modules |
| Features reach data through the domain | Features do not import from `core/data` |
| The domain is framework-free | `core/domain` does not import from Compose, AndroidX Lifecycle, or PulsePlatform |
| The design system is split by kind | Files in `core/designsystem` reside in kind-specific packages (not the module root or catch-all packages) |

## Packages

Inside `core/domain`, `core/data`, and `core/designsystem`, package segments indicate each file's responsibility:

| Layer | Allowed packages |
|---|---|
| `core/domain` | `model` (entities), `repository` (interfaces), `usecase` (optional use cases) |
| `core/data` | `repository` (implementations), `local` (persistence data sources), `model` (storage DTOs) |
| `core/designsystem` | One package per kind (`button`, `card`, `theme`, etc.) below the module root package; catch-all names (`component`, `components`, `widget`, `widgets`, `composable`, `composables`, `common`) are disallowed |

```text
core/domain/…/domain/
├── model/          # PulseArea
├── repository/     # PulseCountRepository
└── usecase/        # ReceivePulseUseCase
core/data/…/data/
├── local/          # PulseCountLocalDataSource
├── model/          # Storage-specific models
└── repository/     # DataStorePulseCountRepository
core/designsystem/…/designsystem/
├── button/         # PulseButton, PulseTextButton
├── card/           # PulseCard
└── theme/          # PulsePlatformTheme
```

## Desktop and mobile

Projects shipping both a desktop app and a mobile (Android/iOS) app separate them into two products under `desktop/` and `mobile/` while sharing `core/` modules at the root. Android and iOS share the `mobile/` product because both use `mvi-mobile`. Product-specific core modules (such as desktop window chrome) can be placed under `desktop/core/<name>` or `mobile/core/<name>`.

Use `PulseModuleLayout.DesktopAndMobile` for this structure:

```text
desktop/
├── app/                 # Desktop window, navigation, and Koin modules
├── core/designsystem/   # Optional: desktop-only design system
└── feature/<name>/      # Host, Contents, and Container (mvi-desktop)
mobile/
├── app/                 # Android and iOS entry points and Koin modules
└── feature/<name>/      # One Screen and one ViewModel (mvi-mobile)
core/
├── domain/              # Shared across both products
├── data/
├── designsystem/
└── ui/
```

### Checks for two products

When a layout defines `desktop` or `mobile` product directories, `assertPulseModuleConventions()` enables three additional checks, and `assertPulseProductConventions()` automatically runs `assertPulseMviConventions()` on `desktop/` features and `assertPulseMobileConventions()` on `mobile/` features:

| Check | Rule |
|---|---|
| Apps and features belong to a product | Every `app` and `feature` must reside under `desktop/` or `mobile/` (root-level `feature/<name>` fails) |
| Products are independent | `desktop/` modules never import from `mobile/` modules, and vice versa |
| Shared modules belong to neither | Shared modules outside `desktop/` and `mobile/` never import from either product |

```kotlin
@Test
fun `follows the PulsePlatform conventions of each product`() {
    val scope = Konsist.scopeFromProduction()
    scope.assertPulseModuleConventions(PulseModuleLayout.DesktopAndMobile)
    scope.assertPulseKoinConventions(PulseModuleLayout.DesktopAndMobile)
    scope.assertPulseProductConventions()
}
```

## Other module names

If your project uses different directory names, pass a custom `PulseModuleLayout`. Patterns match the end of each module's directory (above `src/`), with `*` matching a single directory segment. Layers are evaluated in declaration order.

```kotlin
val layout =
    PulseModuleLayout(
        app = listOf("desktop"),
        features = listOf("features/*"),
        domain = listOf("shared/domain"),
        data = listOf("shared/data"),
        sharedUi = listOf("shared/widget"),
        support = listOf("shared/*"),
        designSystem = listOf("shared/theme"),
    )

Konsist.scopeFromProduction().assertPulseModuleConventions(layout)
```

## Koin

`assertPulseKoinConventions(layout)` ensures DI module declarations stay centralized in the `app` layer. Projects that do not use Koin pass automatically.

| Check | Rule | Rationale |
|---|---|---|
| Koin modules live in the app | Files importing `org.koin.dsl.module` or `org.koin.core.annotation.Module` must be in the `app` layer | Keeps the entire dependency graph readable in one place; resolving dependencies (`koinInject`, `getKoin`, `parametersOf`) is allowed anywhere |

## Next steps

- [Text](/guide/rules/text) — String resource and localization rules
