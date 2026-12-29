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

`androidx.lifecycle.ViewModel` を継承し、不変な UI 状態の管理、ユーザー Action の処理、単発 Event の発行を担う抽象基底クラスです。デスクトップ（`mvi-desktop`）では親の `PulseContainer` との `Broadcast` / `Unicast` 通信もサポートします。

## プロパティ

### `state`

```kotlin
val state: StateFlow<UiState>
```

現在の UI 状態を提供する読み取り専用の `StateFlow`。

---

### `currentState`

```kotlin
val currentState: UiState
```

最新状態の同期スナップショット（`state.value` と同値）。

---

### `event`

```kotlin
val event: Flow<Event>
```

`event()` で発行された単発副作用を流すコールド `Flow`（内部は容量 64、`BufferOverflow.DROP_OLDEST` の `Channel`）。`PulseContent` が購読し、各イベントは 1 つのコレクタにのみ消費されます。

---

### `unicast`

```kotlin
val unicast: SharedFlow<Unicast>
```

*デスクトップ専用。* `unicast()` で発行され、`PulseContainer` が購読するホット `SharedFlow`（`extraBufferCapacity = 64`）。

---

### `coroutineScope`

```kotlin
var coroutineScope: CoroutineScope
    private set
```

`SupervisorJob() + coroutineDispatcher`（デフォルトは `Dispatchers.Default`）で構成される `CoroutineScope`。`cancel()` で新しいスコープに差し替えられ、`close()` / `onCleared()` で恒久的にキャンセルされます。

## メソッド

### `onSetup()`

```kotlin
open fun onSetup()
```

`PulseContent` がこのインスタンスを初めて監視したときに 1 度だけ呼ばれます。`cancel()` されない限り再コンポジションでは再実行されません。Repository の Flow 購読などを `coroutineScope` 上で開始する用途に使います。

`event` は単一コンシューマのため、1 つの ViewModel インスタンスは同時に 1 つの `PulseContent` からのみ監視してください。

---

### `onAction(uiAction)`

```kotlin
abstract fun onAction(uiAction: UiAction)
```

UI から Action が送出されるたびに呼ばれます。ブロッキング処理は避け、非同期処理は `coroutineScope` 上で起動してください。

---

### `onReceive(broadcast)`

```kotlin
open fun onReceive(broadcast: Broadcast)
```

*デスクトップ専用。* 親 `PulseContainer` から Broadcast を受け取ったときに呼ばれます。デフォルト実装は何もしません。

---

### `update(block)`

```kotlin
fun update(block: UiState.() -> UiState)
```

現在の状態をレシーバとして受け取り、`state` をアトミックに更新します。

```kotlin
update { copy(count = count + 1) }
```

---

### `event(effect)`

```kotlin
fun event(effect: Event)
```

`event` に単発副作用を非サスペンドで追加します（`trySend`）。コレクタが接続されていない間に発行されたイベントは最大 64 件までバッファリングされ（超過時は古いものから破棄）、購読再開時に配信されます。

---

### `unicast(unicast)`

```kotlin
fun unicast(unicast: Unicast)
```

*デスクトップ専用。* 親 `PulseContainer` へメッセージを非サスペンドで送信します（`tryEmit`）。親 Container は `onReceived()` で受信します。

---

### `cancel()`

```kotlin
fun cancel()
```

`coroutineScope` をキャンセルして新しいスコープに差し替え、セットアップ済みフラグをリセットします（`state` は維持されます）。次回 `PulseContent` に監視された際、再度 `onSetup()` が実行されます。

---

### `close()`

```kotlin
fun close()
```

`coroutineScope` を恒久的にキャンセルします（新しいスコープは作成しません）。`ViewModelStore` がクリアされた際に `onCleared()` から自動的に呼び出されます。

## 使用例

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
