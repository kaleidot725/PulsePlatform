# PulseViewModel

```kotlin
// mvi-desktop
abstract class PulseViewModel<
    UiState : PulseState,
    UiAction : PulseAction,
    Event : PulseEvent,
    Broadcast : PulseBroadcast,
    Unicast : PulseUnicast,
>(
    initialUiState: UiState,
    coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel()
```

```kotlin
// mvi-mobile
abstract class PulseViewModel<
    UiState : PulseState,
    UiAction : PulseAction,
    Event : PulseEvent,
>(
    initialUiState: UiState,
    coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel()
```

Abstract base class extending `androidx.lifecycle.ViewModel` that manages immutable UI state, handles user actions, and emits one-time events. On desktop (`mvi-desktop`), it also supports `Broadcast` and `Unicast` messaging with a parent `PulseContainer`.

## Properties

### `state`

```kotlin
val state: StateFlow<UiState>
```

Read-only `StateFlow` emitting the current UI state.

---

### `currentState`

```kotlin
val currentState: UiState
```

Synchronous snapshot of the latest state (`state.value`).

---

### `event`

```kotlin
val event: Flow<Event>
```

Cold `Flow` backed by a buffered `Channel` (capacity 64, `BufferOverflow.DROP_OLDEST`) for one-time side effects emitted via `event()`. Collected by `PulseContent`. Each event is delivered to a single collector and consumed.

---

### `unicast`

```kotlin
val unicast: SharedFlow<Unicast>
```

*Desktop only.* Hot `SharedFlow` (extra buffer capacity 64) of messages emitted via `unicast()` and collected by `PulseContainer`.

---

### `coroutineScope`

```kotlin
var coroutineScope: CoroutineScope
    private set
```

`CoroutineScope` backed by `SupervisorJob() + coroutineDispatcher` (defaulting to `Dispatchers.Default`). Replaced with a new scope on `cancel()`, and permanently cancelled on `close()` / `onCleared()`.

## Methods

### `onSetup()`

```kotlin
open fun onSetup()
```

Called once by `PulseContent` the first time it observes this ViewModel instance. Re-entering composition does not invoke it again unless `cancel()` was called. Override to launch long-running collection coroutines in `coroutineScope`.

Observe each ViewModel instance from only one `PulseContent` at a time because `event` is single-consumer.

---

### `onAction(uiAction)`

```kotlin
abstract fun onAction(uiAction: UiAction)
```

Called when the UI dispatches an action. Keep non-blocking and launch asynchronous work in `coroutineScope`.

---

### `onReceive(broadcast)`

```kotlin
open fun onReceive(broadcast: Broadcast)
```

*Desktop only.* Called when the parent `PulseContainer` broadcasts a message. Default implementation is a no-op.

---

### `update(block)`

```kotlin
fun update(block: UiState.() -> UiState)
```

Atomically updates `state` using the current state as receiver:

```kotlin
update { copy(count = count + 1) }
```

---

### `event(effect)`

```kotlin
fun event(effect: Event)
```

Non-suspending method that enqueues a one-time side effect into `event` (`trySend`). Events emitted while no `PulseContent` is collecting are queued up to 64 items (oldest dropped on overflow) and delivered once collection resumes.

---

### `unicast(unicast)`

```kotlin
fun unicast(unicast: Unicast)
```

*Desktop only.* Non-suspending method that emits a message to the parent `PulseContainer` (`tryEmit`), which receives it in `onReceived()`.

---

### `cancel()`

```kotlin
fun cancel()
```

Cancels `coroutineScope`, replaces it with a fresh scope, and resets the setup flag while preserving `state`. The next `PulseContent` observation will call `onSetup()` again.

---

### `close()`

```kotlin
fun close()
```

Permanently cancels `coroutineScope` without creating a replacement scope. Invoked automatically by `onCleared()` when the owning `ViewModelStore` is cleared.

## Example

```kotlin
class CounterViewModel(
    private val repository: CounterRepository,
) : PulseViewModel<CounterState, CounterAction, CounterEvent, CounterBroadcast, CounterUnicast>(
    initialUiState = CounterState(),
) {
    override fun onSetup() {
        coroutineScope.launch {
            repository.count.collect { count ->
                update { copy(count = count) }
            }
        }
    }

    override fun onAction(uiAction: CounterAction) {
        coroutineScope.launch {
            when (uiAction) {
                CounterAction.Increment -> repository.increment()
                CounterAction.Decrement -> repository.decrement()
                CounterAction.Reset -> {
                    repository.reset()
                    unicast(CounterUnicast.ResetRequested)
                }
            }
        }
    }

    override fun onReceive(broadcast: CounterBroadcast) {
        when (broadcast) {
            CounterBroadcast.Reset -> update { CounterState() }
        }
    }
}
```
