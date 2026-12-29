# Unicast

*デスクトップ専用。* Unicast は、子の `PulseViewModel` から親の `PulseContainer` へ型付きメッセージを送信する仕組みです。

子 ViewModel がローカルなユーザー操作を処理したあと、その結果を兄弟 ViewModel に展開したり画面をリフレッシュしたりするなど、親 Container 側で後続の連携を行いたいときに使います。

## Unicast の定義

`PulseUnicast` を実装した `sealed class`（ケースは `data class` または `data object`）を定義します。Container と登録される ViewModel は同じ `Broadcast` / `Unicast` 型パラメータを共有するため、型の不一致はコンパイル時に検出されます。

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

## Unicast の送信

ViewModel 内から `unicast()` を呼び出します。`PulseContainer` は初期化時に登録済み ViewModel の `unicast` Flow を自動で購読します。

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

## Unicast の受信

Container で `onReceived()` をオーバーライドします。次の例では、受け取った Unicast を `broadcast()` で全 ViewModel に配信しています。

```kotlin
override fun onReceived(unicast: CounterUnicast) {
    when (unicast) {
        is CounterUnicast.CounterUpdated ->
            broadcast(CounterBroadcast.CounterUpdated(unicast.count))
    }
}
```

## Unicast・Broadcast・Event の比較

| | Unicast | Broadcast | Event |
|---|---|---|---|
| 方向 | ViewModel → Container | Container → 全 ViewModel | ViewModel → UI |
| 配信形態 | 多対 1 | 1 対多 | 1 対 1 |
| 用途 | 子操作後の親による連携処理 | 複数 ViewModel への通知 | 単発の UI 副作用 |
| マーカーインターフェース | `PulseUnicast` | `PulseBroadcast` | `PulseEvent` |

## 例: カウンター更新の共有

別々のローカル Repository を持つ 2 つのカウンター ViewModel が、親 Container を介して値を同期する例です。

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

### データフロー

```mermaid
flowchart TB
    A["Counter A の Action"]
    A --> B["CounterViewModel.unicast(CounterUpdated(count))"]
    B --> C["CounterContainer.onReceived(CounterUpdated(count))"]
    C --> D["CounterContainer.broadcast(CounterBroadcast.CounterUpdated(count))"]
    D --> E["Counter A と Counter B が同じ count を受信"]
```
