# ViewModel

`PulseViewModel` は、デスクトップの Content またはモバイルの Screen の状態管理・Action 処理・Event 発行を担う抽象基底クラスです。`androidx.lifecycle.ViewModel` を継承しているため、ライフサイクルは `ViewModelStoreOwner` が管理します。

デスクトップ（`mvi-desktop`）では Container 連携のため 5 つの型パラメータを持ち、モバイル（`mvi-mobile`）では 3 つ（`UiState`、`UiAction`、`Event`）を持ちます。

## ViewModel の作成

```kotlin
// デスクトップ（mvi-desktop）
class MyViewModel : PulseViewModel<MyState, MyAction, MyEvent, MyBroadcast, MyUnicast>(
    initialUiState = MyState(),
) {
    override fun onSetup() { /* コルーチンを開始 */ }
    override fun onAction(uiAction: MyAction) { /* Action を処理 */ }
    override fun onReceive(broadcast: MyBroadcast) { /* Broadcast を処理 */ }
}
```

```kotlin
// モバイル（mvi-mobile）
class MyViewModel : PulseViewModel<MyState, MyAction, MyEvent>(
    initialUiState = MyState(),
) {
    override fun onSetup() { /* コルーチンを開始 */ }
    override fun onAction(uiAction: MyAction) { /* Action を処理 */ }
}
```

## ライフサイクルフック

### `onSetup()`

`PulseContent` がこの ViewModel を初めて監視したときに 1 度だけ呼ばれます。Repository の `Flow` 購読などの初期処理を記述します。

::: tip
ViewModel は `ViewModelStoreOwner` に保持されるため、再コンポジション・別画面の一時的な上書き・`Container.refresh()` が起きても状態は維持され、`onSetup()` は再実行されません。オーナーがクリアされると `onCleared()` から `coroutineScope` がキャンセルされます。

バックスタックエントリ単位でスコープする方法は [Navigation 3](/ja/guide/navigation3) を参照してください。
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

UI から Action が送られるたびに呼ばれます。ブロッキング処理は行わず、非同期処理は `coroutineScope.launch` で実行してください。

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

*デスクトップ専用。* 親の `PulseContainer` から Broadcast を受け取ったときに呼ばれます。

```kotlin
override fun onReceive(broadcast: MyBroadcast) {
    when (broadcast) {
        MyBroadcast.Refresh -> update { copy(isRefreshing = true) }
        is MyBroadcast.UserChanged -> update { copy(userId = broadcast.id) }
    }
}
```

## 状態の更新

`update { }` で不変な新しい State を返します。ラムダのレシーバ `this` が現在の State です。

```kotlin
update { copy(count = count + 1, isLoading = false) }
```

## イベントの発行

`event()` で UI へ単発の副作用を通知します。

```kotlin
event(MyEvent.NavigateTo(Screen.Detail))
event(MyEvent.ShowError("Something went wrong"))
```

内部的にバッファ付き `Channel`（容量 64、溢れた場合は古いものから破棄）を使用しているため、`event()` はサスペンドせず、コレクタ不在時に発行されたイベントもキューに保持されます。

## 現在状態の取得

同期的に最新の State を参照したい場合は `currentState`（`state.value` のショートハンド）を使用します。

```kotlin
override fun onAction(uiAction: MyAction) {
    if (currentState.isLoading) return
    coroutineScope.launch { /* ... */ }
}
```

## ライフサイクルを手動で管理する

`onSetup()` は生成方法に関係なく `PulseContent` が呼び出しますが、終了時の `close()` は `ViewModelStore` からの `onCleared()` でのみ自動実行されます。

`ViewModelStore` を使わずに通常の `remember` で ViewModel や Container を保持する場合は、`DisposableEffect` で明示的にキャンセル・クローズしてください。

::: warning
`remember` のみで保持した ViewModel はコンポジションと同じ寿命になり、画面を離れて再生成されると状態が失われます。状態を維持したい場合は `navigation-desktop` / `navigation-mobile` または `viewModel()` を使用してください。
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
