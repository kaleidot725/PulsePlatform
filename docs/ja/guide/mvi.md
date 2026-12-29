# MVI

PulsePlatform はデスクトップ・モバイル共通で単方向データフローの MVI（Model-View-Intent）を採用しています。デスクトップではさらに `PulseContainer` による複数 ViewModel 連携（**Broadcast**・**Unicast**・**View Refresh**）を提供します。

## データフロー

```mermaid
flowchart TB
    subgraph UI["Compose UI"]
        A["ユーザー操作"]
    end
    subgraph VM["PulseViewModel"]
        OA["onAction()"]
        U["update { }"]
        S["StateFlow&lt;State&gt;"]
        EV["event(effect)"]
    end
    subgraph OUT["Compose UI"]
        R["PulseContent が再描画"]
        E["単発イベントを処理"]
    end
    A -- "onAction(action)" --> OA
    OA --> U --> S --> R
    OA --> EV -- "onEvent" --> E
```

## Broadcast フロー

*デスクトップ専用。* `PulseContainer.broadcast()` で、登録されたすべての ViewModel に型付きメッセージを一斉配信します。

```mermaid
flowchart LR
    C["Container.broadcast(Sync)"]
    C --> A["ViewModelA.onReceive(Sync)"] --> AU["update { }"] --> AR["UI が再描画"]
    C --> B["ViewModelB.onReceive(Sync)"] --> BU["update { }"] --> BR["UI が再描画"]
```

## Unicast フロー

*デスクトップ専用。* `PulseViewModel.unicast()` で、子 ViewModel から親の `PulseContainer` へ型付きメッセージを送信します。

```mermaid
flowchart LR
    A["ViewModelA.unicast(SaveRequested)"] --> C["Container.onReceived(SaveRequested)"]
    C --> B["broadcast(...)"]
    C --> R["refresh()"]
```

## View Refresh フロー

*デスクトップ専用。* `PulseContainer.refresh()` は `PulseHost` 配下の Compose ツリーを強制的に再構築します。ViewModel の状態は保持され、Compose 側の状態（`remember` など）だけがリセットされます。

```mermaid
flowchart TB
    R["Container.refresh()"] --> H["PulseHost が新しい key を配信"]
    H --> P["PulseContent 配下を key() で再生成"]
    P --> V["ViewModel は維持<br/>onSetup() は再実行されない"]
```

## 各コンポーネントの責務

| コンポーネント | 責務 |
|---|---|
| `PulseState` | UI 状態の不変スナップショット |
| `PulseAction` | UI から発行されるユーザー操作（Intent） |
| `PulseEvent` | 画面遷移・ダイアログ・Snackbar などの単発副作用 |
| `PulseBroadcast` | Container から全 ViewModel へ送るメッセージ（デスクトップ） |
| `PulseUnicast` | ViewModel から親 Container へ送るメッセージ（デスクトップ） |
| `PulseViewModel` | 状態管理、Action / Broadcast 処理、Event / Unicast 発行 |
| `PulseContainer` | 複数 ViewModel の Broadcast・Unicast・Refresh を統括（デスクトップ） |
| `PulseHost` | Container をサブツリーにスコープし、Refresh キーを伝播（デスクトップ） |
| `PulseContent` | ViewModel を Compose に接続し、State 購読と Event 収集を行う |

## ライフサイクル

::: tip
`onSetup()` は `PulseContent` が初めて ViewModel を監視したときに 1 度だけ実行されます。再コンポジションや `refresh()` では再実行されません。

ViewModel の生存期間は `ViewModelStoreOwner` によって決まります。
- ウィンドウや Activity 直下ではホストと同じ期間生存します。
- Navigation 3 のルート内ではそのバックスタックエントリが生存している間だけ維持され、ポップ時に破棄されます（詳しくは [Navigation 3](/ja/guide/navigation3)）。
:::

```mermaid
flowchart TB
    subgraph create["生成"]
        direction TB
        A["rememberPulseViewModel が ViewModel を生成"]
        A --> B["オーナーの ViewModelStore に保持"]
        B --> C["PulseContent が監視を開始"]
        C --> D["onSetup() が 1 度だけ実行"]
        D --> E["coroutineScope が稼働"]
    end
```

```mermaid
flowchart TB
    subgraph clear["破棄"]
        direction TB
        F["ViewModelStoreOwner がクリア"]
        F --> G["ViewModel.onCleared()"]
        G --> H["coroutineScope をキャンセル"]
    end
```
