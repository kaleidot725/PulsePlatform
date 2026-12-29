# マーカーインターフェース

PulsePlatform では `PulseViewModel` や `PulseContainer` の型パラメータを制約し、アーキテクチャルールによる検査を可能にするため、メンバーを持たないマーカーインターフェースを定義しています。

## PulseState

```kotlin
interface PulseState
```

ViewModel が管理する不変な UI 状態を表します。`data class` または `data object` で実装してください。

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

UI から `PulseViewModel` へ送出されるユーザー操作を表します。`data class` / `data object` をケースに持つ `sealed class`（または単一の `data` 型）で実装してください。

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

`PulseViewModel` から UI へ発行される単発の副作用を表します。`sealed class`（または単一の `data` 型）で実装してください。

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

*デスクトップ専用。* `PulseContainer` から登録済みの全 `PulseViewModel` へ配信されるメッセージを表します。`sealed class`（または単一の `data` 型）で実装してください。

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

*デスクトップ専用。* 子の `PulseViewModel` から親の `PulseContainer` へ送るメッセージを表します。`sealed class`（または単一の `data` 型）で実装してください。

```kotlin
sealed class AppUnicast : PulseUnicast {
    data object SaveRequested : AppUnicast()
    data class ItemSelected(val id: String) : AppUnicast()
}
```
