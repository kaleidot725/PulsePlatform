# UI structure

UI structure rules define how features are organized into packages and what responsibilities each layer can hold. Use `assertPulseMviConventions()` for desktop apps and `assertPulseMobileConventions()` for mobile apps. Both share the same rules for states, messages, pure composables, and previews, differing only in feature layout.

## States and messages

These rules apply identically to desktop and mobile:

| Check | Rule | Rationale |
|---|---|---|
| States are data types | Every `PulseState` must be a `data class` or `data object` | `StateFlow` conflates equal emissions and Compose skips recomposition for equal inputs; structural equality is required |
| Messages are sealed classes | Every `PulseAction`, `PulseEvent`, `PulseBroadcast`, or `PulseUnicast` must be a `sealed class` with `data class`/`data object` cases (or a single `data class`/`data object`). Interfaces are disallowed | Enables exhaustive `when` checks and value-based equality/printing with a consistent style |
| States and messages live in Contracts | State and message declarations must live in a `…Contracts.kt` file in the same package as their `PulseViewModel` or `PulseContainer` | Keeps each ViewModel's or Container's public contract in one predictable file |
| Names follow the base class | `PulseViewModel` subclasses must end with `ViewModel`; `PulseContainer` subclasses must end with `Container` | Makes the role of each `ViewModel` subclass immediately clear |
| Data lives in the state | `PulseViewModel` and `PulseContainer` subclasses must not declare `var` properties | Mutable fields outside `StateFlow` bypass Compose observation and cause stale UI |

## Desktop

Desktop features are organized into four roles:

- **Host (`…Host.kt`)** — Sits at the feature root alongside the Container. Creates ViewModels and the Container, wraps the layout in `PulseHost`, and arranges Contents.
- **Content (`content/<name>/`)** — Binds a single `PulseViewModel` using `PulseContent`. Sits alongside its ViewModel and Contracts file.
- **Section (`section/`)** — Pure composable that renders a screen region from state and callbacks.
- **Component (`component/`)** — Pure, reusable UI building block (or pure feature helper).

Package names determine each file's role. The feature root is the package containing `content`. Only `content`, `section`, and `component` are allowed as subpackages under a feature root. Composables that return a value (such as a `stringResource` helper) are not treated as UI views and do not require previews.

```text
count/
├── PulseCountHost.kt          # Host
├── PulseCountContainer.kt
├── PulseCountContracts.kt     # Container Broadcast and Unicast
├── component/                 # Feature-wide pure components
│   └── PulseCountHeader.kt
└── content/
    └── area/
        ├── PulseAreaContent.kt    # Content
        ├── PulseAreaViewModel.kt
        ├── PulseAreaContracts.kt  # ViewModel State, Action, and Event
        ├── section/               # Content-scoped sections
        │   └── PulseAreaSection.kt
        └── component/             # Content-scoped components
            └── PulseAreaCell.kt
```

| Check | Rule | Rationale |
|---|---|---|
| ViewModels live in contents | Every `PulseViewModel` sits under `content`, outside `section` and `component` | Keeps each ViewModel next to its binding Content and hidden from pure UI |
| Containers live at the feature root | Every `PulseContainer` sits in the package containing `content` | Places the Container beside the Host that creates it |
| Hosts compose contents | Composable files at the feature root must be named `…Host` and must not call `PulseContent` | Prevents the Host from turning into a god composable that binds ViewModels directly |
| Features have only their packages | Files below the feature root must be under `content`, `section`, or `component` (`build/generated` is ignored) | Avoids ad-hoc subpackages (e.g., `util`, `text`) with unclear ownership |
| Contents bind a ViewModel | Composable files under `content` (outside `section`/`component`) must call `PulseContent` | Ensures only ViewModel-binding composables live in `content`; pure UI belongs in `section`/`component` |
| Sections and components are pure | Composables under `section` or `component` must not accept `…ViewModel`/`…Container` parameters or call `PulseContent`/`PulseHost` | Keeps UI stateless, reusable, and previewable in isolation |
| Sections and components have previews | Every public composable under `section` or `component` must have a matching `@Preview` | Guarantees pure UI remains previewable and catches broken previews on refactors |

## Mobile

Apps using [`mvi-mobile`](/guide/mobile) run `assertPulseMobileConventions()`. Because a phone shows one screen at a time without a Container, each feature has a single **Screen** and a single **ViewModel** at the feature root (the package containing the ViewModel). Only `section` and `component` are allowed under the root.

```text
counter/
├── CounterScreen.kt       # Screen: binds CounterViewModel with PulseContent
├── CounterViewModel.kt
├── CounterContracts.kt    # ViewModel State, Action, and Event
├── section/
│   └── CounterSection.kt
└── component/
    └── CounterBadge.kt
```

| Check | Rule | Rationale |
|---|---|---|
| Features have one ViewModel | Every `PulseViewModel` must be outside `section`, `component`, and `content`, and be the only ViewModel in its package | Enforces one screen per feature package |
| Screens bind their ViewModel | Composable files at the mobile feature root must be named `…Screen` and call `PulseContent`; every ViewModel must have such a screen in its package | Keeps ViewModel binding at the single route entry point |
| Features have only their packages | Files below the feature root must be under `section` or `component` (`build/generated` is ignored) | Prevents ad-hoc subpackages |

## Previews

Every public composable under `section` or `component` must have at least one `@Preview` (or multipreview annotation starting with `Preview`) named `<Name>_Preview` or `<Name>_Preview_<Condition>`:

| Preview function name | Matches `PulseTextButton` |
|---|---|
| `PulseTextButton_Preview` | Yes |
| `PulseTextButton_Preview_Disabled` | Yes |
| `PulseTextButton_Preview_Disabled_Dark` | Yes |
| `PulseTextButtonPreview` | No |

## Next steps

- [Domain and data](/guide/rules/domain) — Repository and use case conventions
- [Rules API](/api/rules) — Full signatures for all assertions and queries
