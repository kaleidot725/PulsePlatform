# Composables

## PulseHost

```kotlin
@Composable
fun <Broadcast : PulseBroadcast, Unicast : PulseUnicast> PulseHost(
    container: PulseContainer<Broadcast, Unicast>,
    content: @Composable (
        onRefresh: () -> Unit,
        onBroadcast: (Broadcast) -> Unit,
    ) -> Unit = { _, _ -> },
)
```

*Desktop only.* Scopes a `PulseContainer` to a Compose subtree. It emits no UI of its own; it provides the container's refresh key via `CompositionLocalProvider` so nested `PulseContent` blocks recreate on `refresh()`, and supplies `onRefresh` and `onBroadcast` callbacks to `content`.

Multiple `PulseHost` composables can coexist in the same app (for example, one per navigation destination).

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `container` | `PulseContainer<Broadcast, Unicast>` | Container to observe |
| `content` | `@Composable (onRefresh: () -> Unit, onBroadcast: (Broadcast) -> Unit) -> Unit` | Composable body receiving refresh and broadcast callbacks |

### Example

```kotlin
PulseHost(container = appContainer) { onRefresh, onBroadcast ->
    Column {
        Button(onClick = { onBroadcast(AppBroadcast.Sync) }) {
            Text("Sync All")
        }
        Button(onClick = { onRefresh() }) {
            Text("Refresh View")
        }
        MyContent(viewModel = myViewModel)
    }
}
```

---

## PulseContent

```kotlin
// mvi-desktop
@Composable
fun <
    State : PulseState,
    Action : PulseAction,
    Event : PulseEvent,
    Broadcast : PulseBroadcast,
    Unicast : PulseUnicast,
> PulseContent(
    viewModel: PulseViewModel<State, Action, Event, Broadcast, Unicast>,
    onEvent: (Event) -> Unit = {},
    content: @Composable (State, (Action) -> Unit) -> Unit = { _, _ -> },
)
```

```kotlin
// mvi-mobile
@Composable
fun <State : PulseState, Action : PulseAction, Event : PulseEvent> PulseContent(
    viewModel: PulseViewModel<State, Action, Event>,
    onEvent: (Event) -> Unit = {},
    content: @Composable (State, (Action) -> Unit) -> Unit = { _, _ -> },
)
```

Binds a `PulseViewModel` to Compose, collecting `state`, forwarding `event` emissions to `onEvent`, and passing `(state, onAction)` to `content`.

Observe each ViewModel instance from only one `PulseContent` at a time because `event` is a single-consumer channel.

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `viewModel` | `PulseViewModel<...>` | ViewModel instance to observe |
| `onEvent` | `(Event) -> Unit` | Callback invoked for each emitted `Event` (always uses the latest lambda via `rememberUpdatedState`) |
| `content` | `@Composable (State, (Action) -> Unit) -> Unit` | UI lambda receiving the current state and action dispatcher |

### Lifecycle behavior

- Invokes `viewModel.setupOnce()` inside `LaunchedEffect(viewModel)`, running `onSetup()` once on first observation.
- Never cancels or closes the ViewModel; teardown is handled by the `ViewModelStoreOwner` (or manually via `cancel()`/`close()`).
- Leaving and re-entering composition does not re-run `onSetup()`.
- On desktop (`mvi-desktop`), wraps `content` in `key(containerKey)` so `PulseContainer.refresh()` recreates the Compose subtree while preserving ViewModel state.

### Example

```kotlin
PulseContent(
    viewModel = counterViewModel,
    onEvent = { event ->
        when (event) {
            is CounterEvent.ShowMessage ->
                scope.launch { snackbarHostState.showSnackbar(event.message) }
        }
    },
) { state, onAction ->
    Column {
        Text("Count: ${state.count}")
        Button(onClick = { onAction(CounterAction.Increment) }) {
            Text("+")
        }
    }
}
```
