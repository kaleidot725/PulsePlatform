# Host and Container

*Desktop only.* A desktop window often displays multiple panes at once, each backed by its own `PulseViewModel`. `PulseContainer` coordinates those ViewModels by providing **broadcast**, **unicast handling**, and **view refresh**. The feature's Host composable creates the Container and wraps its contents in `PulseHost`.

## Creating a Container

Subclass `PulseContainer` and pass the list of ViewModels it coordinates. Instantiate the Container in the same scope as those ViewModels:

```kotlin
class AppContainer(
    viewModels: List<PulseViewModel<*, *, *, AppBroadcast, AppUnicast>>,
) : PulseContainer<AppBroadcast, AppUnicast>(viewModels = viewModels)
```

```kotlin
val sidebarViewModel = rememberPulseViewModel { SidebarViewModel() }
val contentViewModel = rememberPulseViewModel { ContentViewModel() }
val container = rememberPulseContainer {
    AppContainer(viewModels = listOf(sidebarViewModel, contentViewModel))
}
```

## Broadcast

Call `broadcast()` to send a typed message to every registered ViewModel simultaneously. Each ViewModel receives the message in `onReceive()` and reacts independently:

```kotlin
container.broadcast(AppBroadcast.UserLoggedOut)
```

### When to use Broadcast

- Synchronizing cross-pane state (such as theme or locale changes)
- Propagating global events (such as session expiration or network reconnection)
- Sharing updated data that multiple ViewModels need

## View Refresh

Call `refresh()` to force every `PulseContent` under `PulseHost` to reconstruct its Compose subtree:

::: tip What gets reset?
- **Compose state** (such as `remember { }` inside composables) is **reset**.
- **ViewModel state** (`PulseViewModel.state`) is **preserved**, and `onSetup()` does not re-run.
:::

```kotlin
container.refresh()
```

### When to use Refresh

- Applying layout-wide theme or locale changes
- Resetting transient UI state across multiple panes at once
- Re-initializing composables that do not react to state updates

## Using inside PulseHost

`PulseHost` observes the Container's internal key and exposes it through a `CompositionLocalProvider` so nested `PulseContent` blocks react to `refresh()`. It also passes `onRefresh` and `onBroadcast` callbacks to its content lambda:

```kotlin
PulseHost(container = appContainer) { onRefresh, onBroadcast ->
    // onRefresh() invokes container.refresh()
    // onBroadcast(b) invokes container.broadcast(b)

    Button(onClick = { onBroadcast(AppBroadcast.Sync) }) {
        Text("Sync All")
    }
    Button(onClick = { onRefresh() }) {
        Text("Refresh View")
    }
}
```
