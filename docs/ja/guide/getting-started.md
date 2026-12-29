# デスクトップのクイックスタート

このガイドでは、Compose Desktop で Host・Content・Container を備えたカウンターウィンドウを作成し、アーキテクチャルールで検証する手順を説明します。Android / iOS 向けの手順は [モバイルのクイックスタート](/ja/guide/getting-started-mobile) を参照してください。

ここではライフサイクル管理に `navigation-desktop` の `rememberPulseViewModel` と `rememberPulseContainer` を使用します。`mvi-desktop` 単体で手動管理したい場合は [ViewModel](/ja/guide/viewmodel#ライフサイクルを手動で管理する) を参照してください。

```kotlin
dependencies {
    implementation("com.github.kaleidot725.PulsePlatform:mvi-desktop:<version>")
    implementation("com.github.kaleidot725.PulsePlatform:navigation-desktop:<version>")
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## 1. State・Action・Event・Broadcast・Unicast を定義する

feature で使う 5 種類の契約型を定義します。規約上の配置場所は次の通りです。

- `State` / `Action` / `Event`: ViewModel と同じパッケージの `…Contracts.kt`（例: `content/counter/CounterContentContracts.kt`）
- `Broadcast` / `Unicast`: Container と同じパッケージの `…Contracts.kt`（例: `CounterContracts.kt`）

```kotlin
// State: UI が描画する不変な状態
data class CounterState(val count: Int = 0) : PulseState

// Action: UI から発行されるユーザー操作
sealed class CounterAction : PulseAction {
    data object Increment : CounterAction()
    data object Decrement : CounterAction()
    data object Reset : CounterAction()
}

// Event: 一度だけ処理する副作用（画面遷移、Snackbar など）
sealed class CounterEvent : PulseEvent {
    data class ShowMessage(val message: String) : CounterEvent()
}

// Broadcast: Container から全 ViewModel へ送るメッセージ
sealed class CounterBroadcast : PulseBroadcast {
    data object Refresh : CounterBroadcast()
}

// Unicast: ViewModel から親 Container へ送るメッセージ
sealed class CounterUnicast : PulseUnicast {
    data object ResetRequested : CounterUnicast()
}
```

## 2. ViewModel を作成する

`PulseViewModel` を継承し、初期化処理・Action 処理・Broadcast 受信を実装します。

```kotlin
class CounterViewModel(
    private val repository: CounterRepository,
) : PulseViewModel<CounterState, CounterAction, CounterEvent, CounterBroadcast, CounterUnicast>(
    initialUiState = CounterState(),
) {
    // PulseContent が初めて監視したときに 1 度だけ呼ばれる
    override fun onSetup() {
        coroutineScope.launch {
            repository.count.collect { count ->
                update { copy(count = count) }
                if (count != 0 && count % 10 == 0) {
                    event(CounterEvent.ShowMessage("$count reached!"))
                }
            }
        }
    }

    // UI から Action が送られたときに呼ばれる
    override fun onAction(uiAction: CounterAction) {
        coroutineScope.launch {
            when (uiAction) {
                CounterAction.Increment -> repository.increment()
                CounterAction.Decrement -> repository.decrement()
                CounterAction.Reset -> repository.reset()
            }
        }
    }

    // 親 Container から Broadcast を受け取ったときに呼ばれる
    override fun onReceive(broadcast: CounterBroadcast) {
        when (broadcast) {
            CounterBroadcast.Refresh ->
                event(CounterEvent.ShowMessage("Refreshed!"))
        }
    }
}
```

## 3. Container を作成する

連携させる ViewModel のリストを受け取る `PulseContainer` サブクラスを定義します。

```kotlin
class CounterContainer(
    viewModels: List<PulseViewModel<*, *, *, CounterBroadcast, CounterUnicast>>,
) : PulseContainer<CounterBroadcast, CounterUnicast>(viewModels = viewModels)
```

## 4. Compose UI と接続する

### エントリポイント

ウィンドウ内で ViewModel と Container を生成し、Host に渡します。

```kotlin
fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Counter") {
        MaterialTheme {
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }

            CounterHost(container = container, viewModel = viewModel)
        }
    }
}
```

### Host Composable

Host は feature ルートの `CounterHost.kt` に配置します。`PulseHost` で囲むことで `onRefresh` と `onBroadcast` が利用可能になり、配下に Content をレイアウトします。

```kotlin
@Composable
fun CounterHost(container: CounterContainer, viewModel: CounterViewModel) {
    PulseHost(container = container) { onRefresh, onBroadcast ->
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.align(Alignment.TopEnd)) {
                Button(onClick = { onRefresh() }) {
                    Text("Refresh View")
                }
                Button(onClick = { onBroadcast(CounterBroadcast.Refresh) }) {
                    Text("Send Broadcast")
                }
            }
            CounterContent(
                viewModel = viewModel,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
```

### Content Composable

Content は `content/counter/` に `CounterViewModel` と並べて配置します。`PulseContent` で State の購読、Action の送出、Event の処理を行います。

```kotlin
@Composable
fun CounterContent(viewModel: CounterViewModel, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = modifier) {
        PulseContent(
            viewModel = viewModel,
            onEvent = { event ->
                when (event) {
                    is CounterEvent.ShowMessage ->
                        scope.launch { snackbarHostState.showSnackbar(event.message) }
                }
            },
        ) { state, onAction ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "${state.count}", fontSize = 72.sp)
                Row {
                    Button(onClick = { onAction(CounterAction.Decrement) }) { Text("−") }
                    Button(onClick = { onAction(CounterAction.Increment) }) { Text("+") }
                }
                OutlinedButton(onClick = { onAction(CounterAction.Reset) }) { Text("Reset") }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
```

## 5. ViewModel を Navigation 3 のルートにスコープする

手順 4 では ViewModel と Container が `Window` にスコープされています。Navigation 3 のバックスタックエントリ単位にライフサイクルを紐づけるには、次の 2 点を行います。

1. `NavDisplay` の `entryDecorators` に `rememberPulseNavEntryDecorators()` を渡し、エントリごとに `ViewModelStoreOwner` を用意する。
2. `NavDisplay` の外側ではなく、`entry<Route.Counter>` ブロックの中で ViewModel と Container を生成する。

詳しい仕組みは [Navigation 3](/ja/guide/navigation3) を参照してください。

```kotlin
sealed interface Route : NavKey {
    data object Counter : Route
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Counter") {
        MaterialTheme {
            val backStack = remember { mutableStateListOf<Route>(Route.Counter) }

            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                entryDecorators = rememberPulseNavEntryDecorators(),
                entryProvider =
                    entryProvider {
                        entry<Route.Counter> {
                            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
                            val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }

                            CounterHost(container = container, viewModel = viewModel)
                        }
                    },
            )
        }
    }
}
```

## 6. ルールを実行する

プロダクションコード全体に対して `assertPulseMviConventions()` を実行するテストを追加し、`./gradlew test` を実行します。規約違反があれば該当ファイルと修正方法がエラーとして報告されます。

このサンプルでは簡潔さのため文字列リテラルを直接書いていますが、実際のアプリでは `assertPulseResourceConventions()` や `assertPulseModuleConventions()` などの [他ルールグループ](/ja/guide/rules/) もあわせて追加してください。

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMviConventions()
    }
}
```

## デモアプリの実行

本リポジトリの `demo/` には、PulsePlatform の全ルールに準拠したマルチモジュール構成のデモアプリ（Pulse Grid）が含まれています。4 つのエリアが 1 つの Container を共有し、タップしたエリアから隣接エリアへ Broadcast で更新を伝播させます。

```bash
./gradlew :demo:app:run
```

## 次のステップ

- [UI の構成ルール](/ja/guide/rules/ui) — UI 規約の全チェック項目
- [MVI](/ja/guide/mvi) — 単方向データフロー、Broadcast、Unicast、Refresh の仕組み
- [ViewModel](/ja/guide/viewmodel) — ライフサイクルフックと手動終了処理
- [Host と Container](/ja/guide/container) — 複数 ViewModel の連携パターン
- [Navigation 3](/ja/guide/navigation3) — バックスタック単位のライフサイクル管理
