# Host と Container

*デスクトップ専用。* デスクトップのウィンドウでは複数ペインを同時表示することが多く、それぞれが独自の `PulseViewModel` を持ちます。`PulseContainer` はそれらを束ね、**Broadcast**・**Unicast 処理**・**View Refresh** の 3 つの連携機能を提供します。feature の Host Composable が Container を生成し、配下を `PulseHost` で囲みます。

## Container の作成

連携させる ViewModel のリストを受け取る `PulseContainer` サブクラスを定義し、ViewModel と同じスコープで生成します。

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

`broadcast()` を呼ぶと、登録済みの全 ViewModel の `onReceive()` に型付きメッセージが一斉配信されます。

```kotlin
container.broadcast(AppBroadcast.UserLoggedOut)
```

### 主な用途

- 複数ペイン間の状態同期（テーマ変更、ロケール変更など）
- グローバルイベントの通知（セッション切れ、ネットワーク再接続など）
- 複数 ViewModel が参照する更新データの共有

## View Refresh

`refresh()` を呼ぶと、`PulseHost` 配下のすべての `PulseContent` ツリーが再生成されます。

::: tip リセットされるもの・維持されるもの
- **Compose の状態**（Composable 内の `remember { }` など）は **リセット** されます。
- **ViewModel の状態**（`PulseViewModel.state`）は **維持** され、`onSetup()` も再実行されません。
:::

```kotlin
container.refresh()
```

### 主な用途

- レイアウト全体に影響するテーマ・ロケール変更の即時反映
- 複数ペインの一時的な UI 状態の一括リセット
- 状態変化だけでは再初期化されない Composable の再生成

## PulseHost での利用

`PulseHost` は Container の内部キーを `CompositionLocalProvider` で伝播させ、配下の `PulseContent` が `refresh()` に追従できるようにします。また、コンテンツラムダに `onRefresh` と `onBroadcast` を渡します。

```kotlin
PulseHost(container = appContainer) { onRefresh, onBroadcast ->
    // onRefresh() は container.refresh() を呼ぶ
    // onBroadcast(b) は container.broadcast(b) を呼ぶ

    Button(onClick = { onBroadcast(AppBroadcast.Sync) }) {
        Text("Sync All")
    }
    Button(onClick = { onRefresh() }) {
        Text("Refresh View")
    }
}
```
