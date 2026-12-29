# Broadcast

*デスクトップ専用。* Broadcast は、`PulseContainer` から登録済みのすべての `PulseViewModel` へ型付きメッセージを一斉配信する仕組みです。

## Broadcast の定義

`PulseBroadcast` を実装した `sealed class`（ケースは `data class` または `data object`）を定義します。

```kotlin
sealed class AppBroadcast : PulseBroadcast {
    data object Sync : AppBroadcast()
    data object UserLoggedOut : AppBroadcast()
    data class ThemeChanged(val isDark: Boolean) : AppBroadcast()
}
```

## Broadcast の送信

Container の `broadcast()`（または `PulseHost` が提供する `onBroadcast`）を呼び出します。

```kotlin
container.broadcast(AppBroadcast.ThemeChanged(isDark = true))
```

## Broadcast の受信

反応が必要な各 ViewModel で `onReceive()` をオーバーライドします。

```kotlin
override fun onReceive(broadcast: AppBroadcast) {
    when (broadcast) {
        AppBroadcast.Sync -> syncData()
        AppBroadcast.UserLoggedOut -> update { AppState() }
        is AppBroadcast.ThemeChanged -> update { copy(isDark = broadcast.isDark) }
    }
}
```

## Broadcast と Event の比較

| | Broadcast | Event |
|---|---|---|
| 方向 | Container → 全 ViewModel | ViewModel → UI |
| 配信形態 | 1 対多 | 1 対 1 |
| 用途 | 複数 ViewModel 間の連携 | 単発の UI 副作用 |
| マーカーインターフェース | `PulseBroadcast` | `PulseEvent` |

## 例: 複数 ViewModel の同期

```kotlin
// 同じ Broadcast / Unicast 型を共有する 2 つの ViewModel
class HeaderViewModel : PulseViewModel<HeaderState, HeaderAction, HeaderEvent, AppBroadcast, AppUnicast>(...) {
    override fun onReceive(broadcast: AppBroadcast) {
        if (broadcast is AppBroadcast.UserLoggedOut) update { HeaderState() }
    }
}

class SidebarViewModel : PulseViewModel<SidebarState, SidebarAction, SidebarEvent, AppBroadcast, AppUnicast>(...) {
    override fun onReceive(broadcast: AppBroadcast) {
        if (broadcast is AppBroadcast.UserLoggedOut) update { SidebarState() }
    }
}

// 1 回の呼び出しで両方の ViewModel をリセット
container.broadcast(AppBroadcast.UserLoggedOut)
```
