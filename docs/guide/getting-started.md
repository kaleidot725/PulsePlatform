# Desktop quick start

This guide walks through building a Compose Desktop counter window with a Host, a Content, a Container, and an architecture convention test. For Android and iOS, see the [Mobile quick start](/guide/getting-started-mobile).

This example uses `rememberPulseViewModel` and `rememberPulseContainer` from `navigation-desktop` to manage lifecycles. If you want to manage lifecycles manually with `mvi-desktop` alone, see [ViewModel](/guide/viewmodel#driving-the-lifecycle-yourself).

```kotlin
dependencies {
    implementation("com.github.kaleidot725.PulsePlatform:mvi-desktop:<version>")
    implementation("com.github.kaleidot725.PulsePlatform:navigation-desktop:<version>")
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## 1. Define State, Action, Event, Broadcast, and Unicast

Define the contract types for your feature. By convention:

- `State`, `Action`, and `Event` live in a `…Contracts.kt` file next to the ViewModel (for example, `content/counter/CounterContentContracts.kt`).
- `Broadcast` and `Unicast` live in a `…Contracts.kt` file next to the Container (for example, `CounterContracts.kt`).

```kotlin
// State: immutable UI state rendered by the composable
data class CounterState(val count: Int = 0) : PulseState

// Action: user intents dispatched from the UI
sealed class CounterAction : PulseAction {
    data object Increment : CounterAction()
    data object Decrement : CounterAction()
    data object Reset : CounterAction()
}

// Event: one-time side effects (navigation, snackbar, etc.)
sealed class CounterEvent : PulseEvent {
    data class ShowMessage(val message: String) : CounterEvent()
}

// Broadcast: messages sent from the Container to all ViewModels
sealed class CounterBroadcast : PulseBroadcast {
    data object Refresh : CounterBroadcast()
}

// Unicast: messages sent from a ViewModel to the Container
sealed class CounterUnicast : PulseUnicast {
    data object ResetRequested : CounterUnicast()
}
```

## 2. Create a ViewModel

Extend `PulseViewModel` to manage state, handle actions, emit one-time events, and react to broadcasts:

```kotlin
class CounterViewModel(
    private val repository: CounterRepository,
) : PulseViewModel<CounterState, CounterAction, CounterEvent, CounterBroadcast, CounterUnicast>(
    initialUiState = CounterState(),
) {
    // Runs once when PulseContent first observes this ViewModel
    override fun onSetup() {
        coroutineScope.launch {
            repository.count.collect { count ->
                update { copy(count = count) }
                if (count != 0 && count % 10 == 0) {
                    event(CounterEvent.ShowMessage("$count reached!"))
                }
            }
        }
    }

    // Handles user actions dispatched from the UI
    override fun onAction(uiAction: CounterAction) {
        coroutineScope.launch {
            when (uiAction) {
                CounterAction.Increment -> repository.increment()
                CounterAction.Decrement -> repository.decrement()
                CounterAction.Reset -> repository.reset()
            }
        }
    }

    // Handles broadcasts sent from the parent Container
    override fun onReceive(broadcast: CounterBroadcast) {
        when (broadcast) {
            CounterBroadcast.Refresh ->
                event(CounterEvent.ShowMessage("Refreshed!"))
        }
    }
}
```

## 3. Create a Container

Extend `PulseContainer` with the list of ViewModels to coordinate:

```kotlin
class CounterContainer(
    viewModels: List<PulseViewModel<*, *, *, CounterBroadcast, CounterUnicast>>,
) : PulseContainer<CounterBroadcast, CounterUnicast>(viewModels = viewModels)
```

## 4. Connect to Compose UI

### Entry point

Create the ViewModel and Container in your desktop window:

```kotlin
fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Counter") {
        MaterialTheme {
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }

            CounterHost(container = container, viewModel = viewModel)
        }
    }
}
```

### Host composable

Place the Host at the feature root in `CounterHost.kt` alongside `CounterContainer`. Wrap the layout in `PulseHost` to expose `onRefresh` and `onBroadcast`, and render your Content composables inside:

```kotlin
@Composable
fun CounterHost(container: CounterContainer, viewModel: CounterViewModel) {
    PulseHost(container = container) { onRefresh, onBroadcast ->
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.align(Alignment.TopEnd)) {
                Button(onClick = { onRefresh() }) {
                    Text("Refresh View")
                }
                Button(onClick = { onBroadcast(CounterBroadcast.Refresh) }) {
                    Text("Send Broadcast")
                }
            }
            CounterContent(
                viewModel = viewModel,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
```

### Content composable

Place the Content in `content/counter/` alongside `CounterViewModel`. Use `PulseContent` to observe state, dispatch actions, and handle one-time events:

```kotlin
@Composable
fun CounterContent(viewModel: CounterViewModel, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = modifier) {
        PulseContent(
            viewModel = viewModel,
            onEvent = { event ->
                when (event) {
                    is CounterEvent.ShowMessage ->
                        scope.launch { snackbarHostState.showSnackbar(event.message) }
                }
            },
        ) { state, onAction ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${state.count}", fontSize = 72.sp)
                Row {
                    Button(onClick = { onAction(CounterAction.Decrement) }) { Text("−") }
                    Button(onClick = { onAction(CounterAction.Increment) }) { Text("+") }
                }
                OutlinedButton(onClick = { onAction(CounterAction.Reset) }) { Text("Reset") }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
```

## 5. Scope the ViewModel to a Navigation 3 destination

In Step 4, the ViewModel and Container are scoped to the `Window`. To scope them to a Navigation 3 route instead:

1. Pass `rememberPulseNavEntryDecorators()` to `NavDisplay` so each back stack entry gets its own `ViewModelStoreOwner`.
2. Create the ViewModel and Container inside the `entry` block rather than above `NavDisplay`.

See [Navigation 3](/guide/navigation3) for details on lifecycle behavior.

```kotlin
sealed interface Route : NavKey {
    data object Counter : Route
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Counter") {
        MaterialTheme {
            val backStack = remember { mutableStateListOf<Route>(Route.Counter) }

            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                entryDecorators = rememberPulseNavEntryDecorators(),
                entryProvider =
                    entryProvider {
                        entry<Route.Counter> {
                            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
                            val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }

                            CounterHost(container = container, viewModel = viewModel)
                        }
                    },
            )
        }
    }
}
```

## 6. Check the rules

Add a unit test that runs `assertPulseMviConventions()` across your production sources and execute it with `./gradlew test`. If any file violates the conventions, the test fails with the file path and remediation steps.

This example checks only UI structure because it uses hardcoded strings for brevity. In a real app, add the [other rule groups](/guide/rules/) such as `assertPulseResourceConventions()` and `assertPulseModuleConventions()`.

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMviConventions()
    }
}
```

## Running the Demo

This repository includes a multi-module pulse grid demo app (`demo/`) structured according to the PulsePlatform module, Koin, domain, UI, and resource rules. Four grid areas share a single Container, and tapping an area broadcasts updates to its neighbors.

Clone the repository and run:

```bash
./gradlew :demo:app:run
```

## Next Steps

- [UI structure rules](/guide/rules/ui) — Detailed breakdown of UI convention checks
- [MVI](/guide/mvi) — Unidirectional data flow, Broadcast, Unicast, and Refresh
- [ViewModel](/guide/viewmodel) — Lifecycle hooks, state updates, and manual teardown
- [Host and Container](/guide/container) — Coordinating multiple ViewModels
- [Navigation 3](/guide/navigation3) — Back stack–scoped ViewModel lifecycles
