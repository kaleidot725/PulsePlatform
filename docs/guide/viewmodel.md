# ViewModel

`PulseViewModel` is the base class that owns UI state, handles actions, and emits one-time events for a desktop content or a mobile screen. It extends `androidx.lifecycle.ViewModel`, so its lifecycle is managed by its `ViewModelStoreOwner`.

On desktop (`mvi-desktop`), `PulseViewModel` takes five type parameters to support Container communication (`Broadcast` and `Unicast`). On mobile (`mvi-mobile`), it takes three (`UiState`, `UiAction`, `Event`).

## Creating a ViewModel

```kotlin
// Desktop (mvi-desktop)
class MyViewModel : PulseViewModel<MyState, MyAction, MyEvent, MyBroadcast, MyUnicast>(
    initialUiState = MyState(),
) {
    override fun onSetup() { /* start coroutines here */ }
    override fun onAction(uiAction: MyAction) { /* handle user intents */ }
    override fun onReceive(broadcast: MyBroadcast) { /* react to broadcasts */ }
}
```

```kotlin
// Mobile (mvi-mobile)
class MyViewModel : PulseViewModel<MyState, MyAction, MyEvent>(
    initialUiState = MyState(),
) {
    override fun onSetup() { /* start coroutines here */ }
    override fun onAction(uiAction: MyAction) { /* handle user intents */ }
}
```

## Lifecycle Hooks

### `onSetup()`

Called once by `PulseContent` the first time it observes this ViewModel instance. Use it to start long-running coroutines such as collecting repository flows.

::: tip
Because the ViewModel is stored in a `ViewModelStoreOwner`, recompositions, navigation overlays, and `Container.refresh()` preserve state without re-running `onSetup()`. When the owner is cleared, `onCleared()` cancels `coroutineScope`.

See [Navigation 3](/guide/navigation3) for scoping a ViewModel to a back stack entry.
:::

```kotlin
override fun onSetup() {
    coroutineScope.launch {
        repository.data.collect { data ->
            update { copy(items = data) }
        }
    }
}
```

### `onAction(uiAction)`

Called whenever the UI dispatches an action. Keep this method non-blocking and launch asynchronous work in `coroutineScope`:

```kotlin
override fun onAction(uiAction: MyAction) {
    coroutineScope.launch {
        when (uiAction) {
            MyAction.Load -> loadData()
            is MyAction.Select -> selectItem(uiAction.id)
        }
    }
}
```

### `onReceive(broadcast)`

*Desktop only.* Called when the parent `PulseContainer` broadcasts a message:

```kotlin
override fun onReceive(broadcast: MyBroadcast) {
    when (broadcast) {
        MyBroadcast.Refresh -> update { copy(isRefreshing = true) }
        is MyBroadcast.UserChanged -> update { copy(userId = broadcast.id) }
    }
}
```

## Updating State

Call `update { }` to emit a new immutable state. The lambda receives the current state as `this`:

```kotlin
update { copy(count = count + 1, isLoading = false) }
```

## Emitting Events

Call `event()` to send a one-time side effect to the UI:

```kotlin
event(MyEvent.NavigateTo(Screen.Detail))
event(MyEvent.ShowError("Something went wrong"))
```

Events are backed by a buffered `Channel` (capacity 64, dropping the oldest on overflow), so `event()` never suspends and queues events emitted while no collector is attached.

## Accessing Current State

Read the latest state synchronously with `currentState` (shorthand for `state.value`):

```kotlin
override fun onAction(uiAction: MyAction) {
    if (currentState.isLoading) return
    coroutineScope.launch { /* ... */ }
}
```

## Driving the lifecycle yourself

`PulseContent` automatically invokes `onSetup()` regardless of how the ViewModel was created, but `close()` is only called automatically when a `ViewModelStore` clears the ViewModel via `onCleared()`.

If you instantiate a ViewModel or Container with plain `remember` instead of a `ViewModelStore`, cancel or close it manually in a `DisposableEffect`:

::: warning
A ViewModel held only in `remember` is tied to that composition and loses its state if the composition leaves the tree. Use `navigation-desktop` / `navigation-mobile` or `viewModel()` when state should survive composition restarts.
:::

```kotlin
val viewModel = remember { CounterViewModel(repository) }
DisposableEffect(viewModel) {
    onDispose { viewModel.cancel() }
}

PulseContent(viewModel = viewModel) { state, onAction ->
    // Compose UI
}
```

```kotlin
val container = remember { CounterContainer(viewModels = listOf(viewModel)) }
DisposableEffect(container) {
    onDispose { container.close() }
}
```
