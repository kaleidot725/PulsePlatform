# Composable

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

*デスクトップ専用。* `PulseContainer` を Compose サブツリーにスコープします。自身の UI は描画せず、Container のリフレッシュキーを `CompositionLocalProvider` で配下の `PulseContent` に伝播するとともに、`onRefresh` と `onBroadcast` コールバックを `content` へ提供します。

1 つのアプリ内に複数の `PulseHost` を配置できます（例: ナビゲーション先ごとに 1 つ）。

### パラメータ

| パラメータ | 型 | 説明 |
|---|---|---|
| `container` | `PulseContainer<Broadcast, Unicast>` | 監視対象の Container |
| `content` | `@Composable (onRefresh: () -> Unit, onBroadcast: (Broadcast) -> Unit) -> Unit` | `onRefresh` と `onBroadcast` を受け取るコンテンツブロック |

### 使用例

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

`PulseViewModel` を Compose にバインドし、`state` の購読、`event` の `onEvent` への転送、および `content` への `(state, onAction)` 受け渡しを行います。

`event` は単一コンシューマのチャネルのため、1 つの ViewModel インスタンスは同時に 1 つの `PulseContent` からのみ監視してください。

### パラメータ

| パラメータ | 型 | 説明 |
|---|---|---|
| `viewModel` | `PulseViewModel<...>` | 監視対象の ViewModel |
| `onEvent` | `(Event) -> Unit` | 単発 `Event` 受信時のコールバック（`rememberUpdatedState` により常に最新ラムダを使用） |
| `content` | `@Composable (State, (Action) -> Unit) -> Unit` | 現在状態と Action ディスパッチャを受け取る UI ブロック |

### ライフサイクルの挙動

- `LaunchedEffect(viewModel)` 内で `viewModel.setupOnce()` を呼び出し、初回監視時のみ `onSetup()` を実行します。
- `PulseContent` 自体は ViewModel のキャンセル・クローズを行いません（終了処理は `ViewModelStoreOwner` または手動呼び出しの責務）。
- コンポジションからの離脱・再入では `onSetup()` は再実行されません。
- デスクトップ（`mvi-desktop`）では `content` が `key(containerKey)` でラップされており、`PulseContainer.refresh()` 時に ViewModel の状態を維持したまま Compose サブツリーを再生成します。

### 使用例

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
