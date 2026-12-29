# モバイルのクイックスタート

このガイドでは、`mvi-mobile` を使って Android・iOS 向けのカウンター画面を作成し、アーキテクチャルールで検証する手順を説明します。Android と iOS ターゲットを持つ Compose Multiplatform プロジェクトを前提としています。

## 1. アーティファクトを追加する

`commonMain` に `mvi-mobile` と `lifecycle-viewmodel-compose` を追加します。`architecture` は JVM 上で動作するため Android のユニットテスト（`testImplementation`）に追加します。

```kotlin
// build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.kaleidot725.PulsePlatform:mvi-mobile:<version>")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
        }
    }
}

dependencies {
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## 2. feature のディレクトリ構成を作る

モバイルの feature は、ルートパッケージに 1 つの Screen と 1 つの ViewModel を置き、配下に `section/` と `component/` を設けます。

```text
counter/
├── CounterScreen.kt        # PulseContent で CounterViewModel をバインド
├── CounterViewModel.kt
├── CounterContracts.kt     # State・Action・Event の定義
└── section/
    └── CounterSection.kt   # データとコールバックのみを受け取る純粋な Composable
```

## 3. 契約型（Contracts）を定義する

`CounterContracts.kt` に `State`（`data class`）と `Action` / `Event`（`sealed class` + `data` ケース）を定義します。

```kotlin
data class CounterState(val count: Int = 0) : PulseState

sealed class CounterAction : PulseAction {
    data object Increment : CounterAction()
    data object Back : CounterAction()
}

sealed class CounterEvent : PulseEvent {
    data object Back : CounterEvent()
}
```

## 4. ViewModel を実装する

モバイル版の `PulseViewModel` は型パラメータが 3 つ（`State`、`Action`、`Event`）です。`onAction` で `update { }` による状態更新や `event()` による単発イベント発行を行います。Repository の Flow を購読する場合は `onSetup()` をオーバーライドします。

```kotlin
class CounterViewModel : PulseViewModel<CounterState, CounterAction, CounterEvent>(
    initialUiState = CounterState(),
) {
    override fun onAction(uiAction: CounterAction) {
        when (uiAction) {
            CounterAction.Increment -> update { copy(count = count + 1) }
            CounterAction.Back -> event(CounterEvent.Back)
        }
    }
}
```

## 5. Section と Screen を実装する

`CounterSection` は値とコールバックのみを受け取る純粋な Composable とし、文言は文字列リソースから取得し、対応する `@Preview` を定義します。

```kotlin
@Composable
fun CounterSection(count: Int, onIncrement: () -> Unit, onBack: () -> Unit) {
    Column {
        Text(text = "$count")
        Button(onClick = onIncrement) { Text(text = stringResource(Res.string.increment)) }
        TextButton(onClick = onBack) { Text(text = stringResource(Res.string.back)) }
    }
}

@Preview
@Composable
private fun CounterSection_Preview() {
    CounterSection(count = 3, onIncrement = {}, onBack = {})
}
```

`CounterScreen` で ViewModel を取得して `PulseContent` に渡し、`CounterSection` へ状態とアクションを接続します。画面遷移などのイベントは Screen のコールバックへ委譲します。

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
        CounterSection(
            count = state.count,
            onIncrement = { onAction(CounterAction.Increment) },
            onBack = { onAction(CounterAction.Back) },
        )
    }
}
```

## 6. ルールを実行する

Android のユニットテストに規約チェックテストを追加します。`Konsist.scopeFromProduction()` は `commonMain`・`androidMain`・`iosMain` をまとめて検査します。`./gradlew testDebugUnitTest` で実行してください。

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMobileConventions()
        scope.assertPulseResourceConventions()
    }
}
```

## 次のステップ

- [Screen](/ja/guide/mobile) — Android / iOS でのライフサイクルと Navigation 3 連携
- [UI の構成ルール](/ja/guide/rules/ui#モバイル) — モバイル向け UI ルールの詳細
- [AI エージェントと作る](/ja/guide/ai-agents) — AI 開発フローへの組み込み方法
