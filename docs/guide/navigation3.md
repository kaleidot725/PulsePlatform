# Navigation 3

PulsePlatform provides two optional Navigation 3 artifacts: `navigation-desktop` (alongside `mvi-desktop`) and `navigation-mobile` (alongside `mvi-mobile`). Both share the `jp.kaleidot725.pulse.navigation` package and API, except that `rememberPulseContainer` is available on desktop only.

Because `PulseViewModel` extends `androidx.lifecycle.ViewModel`, its lifetime is determined by whichever `ViewModelStore` holds it. The navigation artifacts provide a `ViewModelStoreOwner` per back stack entry and helpers to store ViewModels and Containers in it.

For full setup examples, see [Desktop quick start, step 5](/guide/getting-started#_5-scope-the-viewmodel-to-a-navigation-3-destination) and [Mobile screens](/guide/mobile#with-navigation-3).

## What the artifact adds

| Composable | Role |
|---|---|
| `rememberPulseViewModel` | Creates or retrieves a `PulseViewModel` from the current `ViewModelStoreOwner` |
| `rememberPulseContainer` | Creates or retrieves a `PulseContainer` from the current `ViewModelStoreOwner` (desktop only) |
| `rememberPulseNavEntryDecorators` | Returns the `NavEntryDecorator` list required to scope ViewModels to each `NavDisplay` entry |

## How an owner is found

`rememberPulseViewModel` reads `LocalViewModelStoreOwner.current` and stores the instance in that owner's `ViewModelStore`. Where you call it determines the ViewModel's lifetime:

- **Directly under `Window` or an `Activity`** — Scoped to the window or activity.
- **Inside a `NavDisplay` destination** (with `rememberPulseNavEntryDecorators()`) — Scoped to that back stack entry.

Always create route-scoped ViewModels inside the `entry` block rather than above `NavDisplay`; creating them above `NavDisplay` scopes them to the host window or activity instead.

```mermaid
flowchart TB
    ND["NavDisplay<br/><i>entryDecorators = rememberPulseNavEntryDecorators()</i>"]
    subgraph E1["Back stack entry: Counter"]
        direction TB
        O1["ViewModelStoreOwner"] --> S1["ViewModelStore"]
        S1 --> V1["CounterViewModel"]
        S1 --> C1["CounterContainer"]
    end
    subgraph E2["Back stack entry: CounterDetails"]
        direction TB
        O2["ViewModelStoreOwner"] --> S2["ViewModelStore"]
        S2 --> V2["CounterDetailViewModel"]
    end
    ND --> E1
    ND --> E2
```

## Why both decorators

By default, `NavDisplay` uses only `rememberSaveableStateHolderNavEntryDecorator()` to preserve `rememberSaveable` state across the back stack. Passing `rememberViewModelStoreNavEntryDecorator()` alone would replace that default and silently drop saveable state.

`rememberPulseNavEntryDecorators()` returns both decorators in the required order so both `rememberSaveable` state and ViewModel scoping work together.

## Lifetime along the back stack

| Back stack event | ViewModel behavior |
|---|---|
| Route pushed | ViewModel created; `PulseContent` invokes `onSetup()` once |
| Covered by another route | Composable leaves composition, but entry stays on stack; state and coroutines continue running |
| Returned to | Existing instance reused; `onSetup()` is not repeated |
| Route popped | Entry's `ViewModelStore` is cleared; `onCleared()` cancels `coroutineScope` and closes the Container |
| Composition restarted under surviving owner | Existing instance reused; state preserved |

## Keys

By default, the storage key is the ViewModel's qualified class name. Keys are unique per `ViewModelStoreOwner`, so if you create multiple instances of the same ViewModel type under one owner, pass explicit keys:

```kotlin
val left = rememberPulseViewModel(key = "left") { CounterViewModel(leftRepository) }
val right = rememberPulseViewModel(key = "right") { CounterViewModel(rightRepository) }
```

## Without Navigation 3

The navigation artifacts are optional. Because `PulseViewModel` is an `androidx.lifecycle.ViewModel`, you can also create it with `viewModel()` or `koinViewModel()`. `PulseContent` still runs `onSetup()` automatically.

If you hold a ViewModel without any `ViewModelStore`, see [Driving the lifecycle yourself](/guide/viewmodel#driving-the-lifecycle-yourself) for manual cleanup.

## Next Steps

- [Desktop quick start](/guide/getting-started#_5-scope-the-viewmodel-to-a-navigation-3-destination) — Step-by-step Navigation 3 setup
- [Navigation 3 API](/api/navigation3) — Full signatures and owner resolution details
- [ViewModel](/guide/viewmodel) — Lifecycle hooks and state management
