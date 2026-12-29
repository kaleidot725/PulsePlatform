# PulseContainer

```kotlin
abstract class PulseContainer<Broadcast : PulseBroadcast, Unicast : PulseUnicast>(
    viewModels: List<PulseViewModel<*, *, *, Broadcast, Unicast>>,
    coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel()
```

*Desktop only.* Extends `androidx.lifecycle.ViewModel` to coordinate multiple `PulseViewModel` instances via broadcast delivery, unicast collection, and view refresh.

On initialization, `PulseContainer` subscribes to each registered ViewModel's `unicast` flow using `CoroutineStart.UNDISPATCHED` on `SupervisorJob() + coroutineDispatcher`.

## Methods

### `broadcast(broadcast)`

```kotlin
fun broadcast(broadcast: Broadcast)
```

Calls `onReceive(broadcast)` on every `PulseViewModel` passed to the constructor:

```kotlin
container.broadcast(AppBroadcast.UserLoggedOut)
```

---

### `onReceived(unicast)`

```kotlin
open fun onReceived(unicast: Unicast)
```

Invoked whenever a registered `PulseViewModel` emits a unicast message:

```kotlin
override fun onReceived(unicast: AppUnicast) {
    when (unicast) {
        AppUnicast.SaveRequested -> broadcast(AppBroadcast.SaveStarted)
    }
}
```

---

### `refresh()`

```kotlin
fun refresh()
```

Increments the container's internal key, causing every `PulseContent` under `PulseHost` to recreate its Compose subtree. ViewModel state is preserved; Compose-level `remember` state is reset.

```kotlin
container.refresh()
```

---

### `close()`

```kotlin
fun close()
```

Cancels the Container's internal `CoroutineScope` and stops collecting unicast flows. Invoked automatically by `onCleared()` when the owning `ViewModelStore` is cleared (for example, when created via `rememberPulseContainer`).

```kotlin
container.close()
```

## Example

```kotlin
class AppContainer(
    viewModels: List<PulseViewModel<*, *, *, AppBroadcast, AppUnicast>>,
) : PulseContainer<AppBroadcast, AppUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: AppUnicast) {
        when (unicast) {
            AppUnicast.SaveRequested -> broadcast(AppBroadcast.SaveStarted)
        }
    }
}

val container = rememberPulseContainer {
    AppContainer(viewModels = listOf(sidebarViewModel, contentViewModel))
}

container.broadcast(AppBroadcast.Sync)
container.refresh()
```
