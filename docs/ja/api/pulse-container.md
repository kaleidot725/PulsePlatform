# PulseContainer

```kotlin
abstract class PulseContainer<Broadcast : PulseBroadcast, Unicast : PulseUnicast>(
    viewModels: List<PulseViewModel<*, *, *, Broadcast, Unicast>>,
    coroutineDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel()
```

*デスクトップ専用。* `androidx.lifecycle.ViewModel` を継承し、複数の `PulseViewModel` 間で Broadcast 配信・Unicast 収集・View Refresh を行う基底クラスです。

初期化時に `SupervisorJob() + coroutineDispatcher` 上で `CoroutineStart.UNDISPATCHED` を用いて各 ViewModel の `unicast` Flow を購読します。

## メソッド

### `broadcast(broadcast)`

```kotlin
fun broadcast(broadcast: Broadcast)
```

コンストラクタに渡されたすべての `PulseViewModel` に対して `onReceive(broadcast)` を呼び出します。

```kotlin
container.broadcast(AppBroadcast.UserLoggedOut)
```

---

### `onReceived(unicast)`

```kotlin
open fun onReceived(unicast: Unicast)
```

登録済みの `PulseViewModel` が Unicast を発行したときに呼び出されます。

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

内部キーをインクリメントし、`PulseHost` 配下のすべての `PulseContent` ツリーを再生成させます。ViewModel の状態は維持され、Compose 側の `remember` 状態のみリセットされます。

```kotlin
container.refresh()
```

---

### `close()`

```kotlin
fun close()
```

Container の内部 `CoroutineScope` をキャンセルし、Unicast の購読を停止します。`rememberPulseContainer` で生成した場合は `ViewModelStore` クリア時に `onCleared()` から自動呼び出しされます。

```kotlin
container.close()
```

## 使用例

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
