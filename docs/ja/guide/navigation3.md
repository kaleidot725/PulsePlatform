# Navigation 3

PulsePlatform は Navigation 3 向けのオプションアーティファクトとして、デスクトップ用の `navigation-desktop` と Android・iOS 用の `navigation-mobile` を提供しています。どちらも `jp.kaleidot725.pulse.navigation` パッケージに属し、`rememberPulseContainer` がデスクトップ専用である点以外は共通の API です。

`PulseViewModel` は `androidx.lifecycle.ViewModel` のサブクラスであるため、生存期間は保持先の `ViewModelStore` によって決まります。本アーティファクトは、バックスタックエントリごとに `ViewModelStoreOwner` を割り当てるデコレータと、そこに ViewModel / Container を保持するヘルパーを提供します。

具体的なコード例は [デスクトップのクイックスタート 手順 5](/ja/guide/getting-started#_5-viewmodel-を-navigation-3-のルートにスコープする) および [Screen](/ja/guide/mobile#navigation-3-との連携) を参照してください。

## 提供される Composable

| Composable | 役割 |
|---|---|
| `rememberPulseViewModel` | 現在の `ViewModelStoreOwner` にスコープされた `PulseViewModel` を生成または取得 |
| `rememberPulseContainer` | 現在の `ViewModelStoreOwner` にスコープされた `PulseContainer` を生成または取得（デスクトップ専用） |
| `rememberPulseNavEntryDecorators` | `NavDisplay` の各エントリを `ViewModelStoreOwner` にするためのデコレータ一覧を返す |

## オーナーの解決ルール

`rememberPulseViewModel` は `LocalViewModelStoreOwner.current` を参照し、その `ViewModelStore` にインスタンスを保存します。呼び出し位置によって生存期間が変わります。

- **`Window` または `Activity` の直下** — ウィンドウ・Activity と同じ期間生存します。
- **`NavDisplay` の `entry` ブロック内**（`rememberPulseNavEntryDecorators()` 指定時） — そのバックスタックエントリと同じ期間生存します。

ルート固有の ViewModel は必ず `entry` ブロック内で生成してください。`NavDisplay` より外側で生成するとウィンドウや Activity のストアに保持され、ルートを閉じても破棄されません。

```mermaid
flowchart TB
    ND["NavDisplay<br/><i>entryDecorators = rememberPulseNavEntryDecorators()</i>"]
    subgraph E1["バックスタックエントリ: Counter"]
        direction TB
        O1["ViewModelStoreOwner"] --> S1["ViewModelStore"]
        S1 --> V1["CounterViewModel"]
        S1 --> C1["CounterContainer"]
    end
    subgraph E2["バックスタックエントリ: CounterDetails"]
        direction TB
        O2["ViewModelStoreOwner"] --> S2["ViewModelStore"]
        S2 --> V2["CounterDetailViewModel"]
    end
    ND --> E1
    ND --> E2
```

## 2 つのデコレータをまとめて返す理由

`NavDisplay` のデフォルトの `entryDecorators` には、`rememberSaveable` の状態を保持するための `rememberSaveableStateHolderNavEntryDecorator()` のみが設定されています。`rememberViewModelStoreNavEntryDecorator()` だけを渡すとデフォルトが上書きされ、`rememberSaveable` の状態が失われてしまいます。

`rememberPulseNavEntryDecorators()` は両方のデコレータを適切な順序で返すため、状態保存と ViewModel スコープを安全に併用できます。

## バックスタック操作とライフサイクル

| バックスタックの状態 | ViewModel の挙動 |
|---|---|
| ルートがプッシュされた | 生成され、`PulseContent` が `onSetup()` を 1 度だけ実行 |
| 別ルートが上に積まれた | Composable は破棄されるがエントリは残るため、状態とコルーチンを維持 |
| 元のルートに戻った | 既存インスタンスを再利用（`onSetup()` は再実行しない） |
| ルートがポップされた | エントリの `ViewModelStore` がクリアされ、`onCleared()` でスコープをキャンセル・Container をクローズ |
| オーナーが生存したまま再コンポジション | 既存インスタンスを再利用し状態を維持 |

## キーの指定

デフォルトのキーはクラスの完全修飾名です。キーは `ViewModelStoreOwner` 内で一意である必要があるため、同じ型の ViewModel を 1 つのオーナー配下で複数生成する場合は明示的に `key` を指定してください。

```kotlin
val left = rememberPulseViewModel(key = "left") { CounterViewModel(leftRepository) }
val right = rememberPulseViewModel(key = "right") { CounterViewModel(rightRepository) }
```

## Navigation 3 を使わない場合

本アーティファクトの利用は必須ではありません。`PulseViewModel` は `androidx.lifecycle.ViewModel` なので、標準の `viewModel()` や `koinViewModel()` でも生成でき、`PulseContent` による `onSetup()` も同様に動作します。

`ViewModelStore` を使わずに保持する場合は [ライフサイクルを手動で管理する](/ja/guide/viewmodel#ライフサイクルを手動で管理する) を参照してください。

## 次のステップ

- [デスクトップのクイックスタート](/ja/guide/getting-started#_5-viewmodel-を-navigation-3-のルートにスコープする) — 実装手順
- [Navigation 3 API](/ja/api/navigation3) — シグネチャとオーナー解決の詳細
- [ViewModel](/ja/guide/viewmodel) — ライフサイクルフックと状態管理
