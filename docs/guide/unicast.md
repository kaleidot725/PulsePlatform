# Unicast

*Desktop only.* Unicast sends a typed message from a child `PulseViewModel` up to its parent `PulseContainer`.

Use Unicast when a ViewModel handles a local user action and the Container should coordinate the follow-up across sibling ViewModels (for example, broadcasting the change or triggering a refresh).

## Defining a Unicast

Implement `PulseUnicast` as a `sealed class` with `data class` or `data object` cases. The Container and every ViewModel registered in it share the same `Broadcast` and `Unicast` type parameters, ensuring compile-time type safety:

```kotlin
sealed class CounterUnicast : PulseUnicast {
    data class CounterUpdated(val count: Int) : CounterUnicast()
}
```

```kotlin
class CounterViewModel : PulseViewModel<
    CounterState,
    CounterAction,
    CounterEvent,
    CounterBroadcast,
    CounterUnicast,
>(initialUiState = CounterState())
```

```kotlin
class CounterContainer(
    viewModels: List<PulseViewModel<*, *, *, CounterBroadcast, CounterUnicast>>,
) : PulseContainer<CounterBroadcast, CounterUnicast>(viewModels = viewModels)
```

## Sending a Unicast

Call `unicast()` inside a ViewModel. `PulseContainer` automatically collects each registered ViewModel's `unicast` flow upon initialization:

```kotlin
override fun onAction(uiAction: CounterAction) {
    when (uiAction) {
        CounterAction.Increment -> {
            repository.increment()
            unicast(CounterUnicast.CounterUpdated(repository.count.value))
        }
        CounterAction.Decrement -> {
            repository.decrement()
            unicast(CounterUnicast.CounterUpdated(repository.count.value))
        }
        CounterAction.Reset -> {
            repository.reset()
            unicast(CounterUnicast.CounterUpdated(repository.count.value))
        }
    }
}
```

## Receiving a Unicast

Override `onReceived()` in the Container. In the example below, the Container fans the update out to all registered ViewModels via `broadcast()`:

```kotlin
override fun onReceived(unicast: CounterUnicast) {
    when (unicast) {
        is CounterUnicast.CounterUpdated ->
            broadcast(CounterBroadcast.CounterUpdated(unicast.count))
    }
}
```

## Unicast vs Broadcast vs Event

| | Unicast | Broadcast | Event |
|---|---|---|---|
| Direction | ViewModel → Container | Container → all ViewModels | ViewModel → UI |
| Cardinality | Many-to-one | One-to-many | One-to-one |
| Purpose | Parent coordination after a child action | Cross-ViewModel notification | One-time UI side effects |
| Marker interface | `PulseUnicast` | `PulseBroadcast` | `PulseEvent` |

## Example: Sharing Counter Updates

Two counter ViewModels with separate local repositories stay synchronized through their parent Container:

```kotlin
sealed class CounterBroadcast : PulseBroadcast {
    data class CounterUpdated(val count: Int) : CounterBroadcast()
}

sealed class CounterUnicast : PulseUnicast {
    data class CounterUpdated(val count: Int) : CounterUnicast()
}
```

```kotlin
class CounterContainer(
    viewModels: List<PulseViewModel<*, *, *, CounterBroadcast, CounterUnicast>>,
) : PulseContainer<CounterBroadcast, CounterUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: CounterUnicast) {
        when (unicast) {
            is CounterUnicast.CounterUpdated ->
                broadcast(CounterBroadcast.CounterUpdated(unicast.count))
        }
    }
}
```

```kotlin
class CounterViewModel(
    private val repository: CounterRepository,
) : PulseViewModel<CounterState, CounterAction, CounterEvent, CounterBroadcast, CounterUnicast>(
    initialUiState = CounterState(),
) {
    override fun onAction(uiAction: CounterAction) {
        when (uiAction) {
            CounterAction.Increment -> {
                repository.increment()
                unicast(CounterUnicast.CounterUpdated(repository.count.value))
            }
            CounterAction.Decrement -> {
                repository.decrement()
                unicast(CounterUnicast.CounterUpdated(repository.count.value))
            }
            CounterAction.Reset -> {
                repository.reset()
                unicast(CounterUnicast.CounterUpdated(repository.count.value))
            }
        }
    }

    override fun onReceive(broadcast: CounterBroadcast) {
        when (broadcast) {
            is CounterBroadcast.CounterUpdated -> repository.set(broadcast.count)
        }
    }
}
```

### Data flow

```mermaid
flowchart TB
    A["Counter A action"]
    A --> B["CounterViewModel.unicast(CounterUpdated(count))"]
    B --> C["CounterContainer.onReceived(CounterUpdated(count))"]
    C --> D["CounterContainer.broadcast(CounterBroadcast.CounterUpdated(count))"]
    D --> E["Counter A and Counter B receive the same count"]
```
