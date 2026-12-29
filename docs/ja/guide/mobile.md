# Screen

`mvi-mobile` は Android・iOS（Compose Multiplatform）向けの MVI アーティファクトです。スマートフォンは 1 度に 1 画面を表示するため、モバイルの feature は 1 つの **Screen** と 1 つの `PulseViewModel` で構成し、`PulseContainer` は持ちません。この構成は [`assertPulseMobileConventions()`](/ja/guide/rules/ui#モバイル) で検証できます。

## 含まれる API

パッケージ名（`jp.kaleidot725.pulse.mvi`）と基本動作（初回監視時の `onSetup()`、`cancel()` / `close()` によるキャンセル、Event のバッファリング）は `mvi-desktop` と同じです。`PulseViewModel` の型パラメータは 3 つ（`UiState`、`UiAction`、`Event`）になり、Container 関連の API は除外されています。

| 含まれるもの | 含まれないもの |
|---|---|
| `PulseState`、`PulseAction`、`PulseEvent` | `PulseBroadcast`、`PulseUnicast` |
| `PulseViewModel<UiState, UiAction, Event>` | `PulseContainer` |
| `PulseContent` | `PulseHost` |

## Screen の役割

Screen はルートのエントリポイントであり、ViewModel と UI を接続する唯一の場所です。`viewModel()`、`koinViewModel()`、または `navigation-mobile` の `rememberPulseViewModel()` で ViewModel を取得して `PulseContent` に渡し、純粋な Section へ状態とコールバックを引き渡します。画面遷移などのイベントは Screen のコールバック引数へ委譲します。

```kotlin
@Composable
fun CounterScreen(onBack: () -> Unit) {
    val viewModel = viewModel { CounterViewModel() }
    PulseContent(
        viewModel = viewModel,
        onEvent = { event ->
            when (event) {
                CounterEvent.Back -> onBack()
            }
        },
    ) { state, onAction ->
        CounterSection(count = state.count, onIncrement = { onAction(CounterAction.Increment) })
    }
}
```

## ViewModel のライフサイクル

`PulseViewModel` は `androidx.lifecycle.ViewModel` を継承しているため、Android の `Activity`、iOS の Compose ホスト、または Navigation 3 のバックスタックエントリといった `ViewModelStoreOwner` の寿命に従います。Android で画面回転などの構成変更が起きても同じインスタンスが再利用され、`onSetup()` は再実行されません。オーナーがクリアされると `onCleared()` が `coroutineScope` をキャンセルします。

## Navigation 3 との連携

`navigation-mobile` を追加すると、画面ごとの ViewModel を Navigation 3 のバックスタックエントリにスコープできます。`NavDisplay` に `rememberPulseNavEntryDecorators()` を渡し、ルート内で `rememberPulseViewModel`（または `viewModel()`）を呼んでください。別画面が上に積まれている間は状態とコルーチンが維持され、ポップされると破棄されます。詳細は [Navigation 3](/ja/guide/navigation3) を参照してください。

```kotlin
// build.gradle.kts（commonMain）
implementation("com.github.kaleidot725.PulsePlatform:navigation-mobile:<version>")
```

```kotlin
@Composable
fun App() {
    val backStack = remember { mutableStateListOf<Route>(Route.Counter) }
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = rememberPulseNavEntryDecorators(),
        entryProvider =
            entryProvider {
                entry<Route.Counter> {
                    CounterScreen(onBack = { backStack.removeLastOrNull() })
                }
            },
    )
}

@Composable
fun CounterScreen(onBack: () -> Unit) {
    val viewModel = rememberPulseViewModel { CounterViewModel() }
    PulseContent(viewModel = viewModel, onEvent = { onBack() }) { state, onAction ->
        CounterSection(count = state.count, onIncrement = { onAction(CounterAction.Increment) })
    }
}
```

## 次のステップ

- [モバイルのクイックスタート](/ja/guide/getting-started-mobile) — カウンター画面の作成とルール検証
- [UI の構成ルール](/ja/guide/rules/ui#モバイル) — モバイル feature の規約一覧
- [Navigation 3](/ja/guide/navigation3) — バックスタックエントリ単位のスコープ管理
- [ViewModel](/ja/guide/viewmodel) — ライフサイクルフックと状態更新
