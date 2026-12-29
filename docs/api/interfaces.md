# Marker Interfaces

PulsePlatform defines marker interfaces with no members to constrain `PulseViewModel` and `PulseContainer` type parameters and enable architecture rule checks.

## PulseState

```kotlin
interface PulseState
```

Marks a ViewModel's immutable UI state. Implement with a `data class` or `data object`.

```kotlin
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false,
) : PulseState
```

---

## PulseAction

```kotlin
interface PulseAction
```

Marks user intents dispatched from the UI to a `PulseViewModel`. Implement with a `sealed class` whose cases are `data class` or `data object` (or a single `data class`/`data object`).

```kotlin
sealed class CounterAction : PulseAction {
    data object Increment : CounterAction()
    data object Decrement : CounterAction()
    data class SetValue(val value: Int) : CounterAction()
}
```

---

## PulseEvent

```kotlin
interface PulseEvent
```

Marks one-time side effects emitted from a `PulseViewModel` to the UI. Implement with a `sealed class` (or a single `data` type).

```kotlin
sealed class CounterEvent : PulseEvent {
    data class ShowMessage(val message: String) : CounterEvent()
    data object NavigateBack : CounterEvent()
}
```

---

## PulseBroadcast

```kotlin
interface PulseBroadcast
```

*Desktop only.* Marks messages broadcast from a `PulseContainer` to all registered `PulseViewModel` instances. Implement with a `sealed class` (or a single `data` type).

```kotlin
sealed class AppBroadcast : PulseBroadcast {
    data object UserLoggedOut : AppBroadcast()
    data class ThemeChanged(val isDark: Boolean) : AppBroadcast()
}
```

---

## PulseUnicast

```kotlin
interface PulseUnicast
```

*Desktop only.* Marks messages sent from a child `PulseViewModel` up to its parent `PulseContainer`. Implement with a `sealed class` (or a single `data` type).

```kotlin
sealed class AppUnicast : PulseUnicast {
    data object SaveRequested : AppUnicast()
    data class ItemSelected(val id: String) : AppUnicast()
}
```
