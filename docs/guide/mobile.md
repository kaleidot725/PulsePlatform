# Mobile screens

`mvi-mobile` is PulsePlatform's MVI artifact for Compose Multiplatform on Android and iOS. Because a phone displays one screen at a time, each mobile feature consists of one **Screen** bound to one `PulseViewModel`, without `PulseContainer`. You can enforce this structure with [`assertPulseMobileConventions()`](/guide/rules/ui#mobile).

## What the artifact holds

`mvi-mobile` uses the same `jp.kaleidot725.pulse.mvi` package and runtime semantics as `mvi-desktop` (`onSetup()` runs once on first observation, `cancel()`/`close()` cancel `coroutineScope`, and events are buffered). `PulseViewModel` takes three type parameters (`UiState`, `UiAction`, `Event`) and omits Container-related APIs:

| Included | Omitted |
|---|---|
| `PulseState`, `PulseAction`, `PulseEvent` | `PulseBroadcast`, `PulseUnicast` |
| `PulseViewModel<UiState, UiAction, Event>` | `PulseContainer` |
| `PulseContent` | `PulseHost` |

## A screen

The Screen composable is the entry point for a route and the only place where the ViewModel connects to the UI. Obtain the ViewModel using `viewModel()`, `koinViewModel()`, or `rememberPulseViewModel()` (from `navigation-mobile`), bind it with `PulseContent`, pass state and callbacks to pure sections, and delegate navigation events via screen callbacks:

```kotlin
@Composable
fun CounterScreen(onBack: () -> Unit) {
    val viewModel = viewModel { CounterViewModel() }
    PulseContent(
        viewModel = viewModel,
        onEvent = { event ->
            when (event) {
                CounterEvent.Back -> onBack()
            }
        },
    ) { state, onAction ->
        CounterSection(count = state.count, onIncrement = { onAction(CounterAction.Increment) })
    }
}
```

## How long a ViewModel lives

`PulseViewModel` extends `androidx.lifecycle.ViewModel`, so its lifetime is tied to the `ViewModelStoreOwner` in scope—an Android `Activity`, the Compose host on iOS, or a Navigation 3 back stack entry. On Android, configuration changes retain the ViewModel instance without re-running `onSetup()`. When the owner is cleared, `onCleared()` cancels `coroutineScope`.

## With Navigation 3

Add `navigation-mobile` to scope each screen's ViewModel to its Navigation 3 back stack entry. Pass `rememberPulseNavEntryDecorators()` to `NavDisplay` and create the ViewModel inside the destination with `rememberPulseViewModel` (or `viewModel()`). State and coroutines stay alive while another screen covers the route, and are cleared when the route is popped. See [Navigation 3](/guide/navigation3) for details.

```kotlin
// build.gradle.kts (commonMain)
implementation("com.github.kaleidot725.PulsePlatform:navigation-mobile:<version>")
```

```kotlin
@Composable
fun App() {
    val backStack = remember { mutableStateListOf<Route>(Route.Counter) }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = rememberPulseNavEntryDecorators(),
        entryProvider =
            entryProvider {
                entry<Route.Counter> {
                    CounterScreen(onBack = { backStack.removeLastOrNull() })
                }
            },
    )
}

@Composable
fun CounterScreen(onBack: () -> Unit) {
    val viewModel = rememberPulseViewModel { CounterViewModel() }
    PulseContent(viewModel = viewModel, onEvent = { onBack() }) { state, onAction ->
        CounterSection(count = state.count, onIncrement = { onAction(CounterAction.Increment) })
    }
}
```

## Next steps

- [Mobile quick start](/guide/getting-started-mobile) — Build and test a counter screen
- [UI structure rules](/guide/rules/ui#mobile) — Mobile feature layout rules
- [Navigation 3](/guide/navigation3) — Back stack–scoped ViewModel lifetimes
- [ViewModel](/guide/viewmodel) — Lifecycle hooks, state updates, and events
