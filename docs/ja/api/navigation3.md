# Navigation 3

このページの宣言は `navigation-desktop`（デスクトップ）および `navigation-mobile`（Android・iOS）の `jp.kaleidot725.pulse.navigation` パッケージに属します。モバイルでは `rememberPulseViewModel` の型制約が `PulseViewModel<*, *, *>` になり、`rememberPulseContainer` は含まれません。

使い方の全体像は [Navigation 3 ガイド](/ja/guide/navigation3) を参照してください。

## rememberPulseViewModel

```kotlin
// navigation-desktop
@Composable
inline fun <reified VM : PulseViewModel<*, *, *, *, *>> rememberPulseViewModel(
    key: String? = null,
    noinline factory: () -> VM,
): VM
```

```kotlin
// navigation-mobile
@Composable
inline fun <reified VM : PulseViewModel<*, *, *>> rememberPulseViewModel(
    key: String? = null,
    noinline factory: () -> VM,
): VM
```

現在の `LocalViewModelStoreOwner` に紐づけて `PulseViewModel` を生成または取得します。

### パラメータ

| パラメータ | 型 | 説明 |
|---|---|---|
| `key` | `String?` | 同一 `ViewModelStoreOwner` 内で一意なキー。省略時は `VM::class.qualifiedName`（取得できない場合は `simpleName` または `"PulseViewModel"`） |
| `factory` | `() -> VM` | オーナー・キーごとに初回のみ呼ばれる生成ファクトリ |

### ライフサイクルの挙動

- 初回コンポジションで生成され、同一オーナー配下の再コンポジションや再構築でも再利用されます。
- `onSetup()` は `PulseContent` の初回監視時に 1 度だけ実行されます。
- オーナーの `ViewModelStore` がクリアされると `onCleared()` が呼ばれ、`coroutineScope` がキャンセルされます。
- 状態はメモリ上のみ保持されます（プロセス終了後の復元は行いません）。

### オーナーの解決ルール

内部では `LocalViewModelStoreOwner.current` を参照します。

| スコープ内のオーナー | ViewModel の生存期間 |
|---|---|
| Compose Desktop の `Window`、Android の `Activity`、iOS の Compose ホスト | ホストと同じ期間生存 |
| Navigation 3 のバックスタックエントリ（`rememberPulseNavEntryDecorators()` 指定時） | ルートがバックスタックにある間生存し、ポップ時にクリア |
| `CompositionLocalProvider(LocalViewModelStoreOwner provides owner)` で明示的に提供したオーナー | `owner` の寿命に従う |
| 未提供（`null`） | `IllegalStateException` を送出 |

#### キーとスコープに関する注意点

- **キーはオーナー単位で一意です。** 同一オーナー配下で同じ型の ViewModel を複数使う場合は明示的に異なる `key` を指定してください。
- **オーナーがクリアされるまでインスタンスは解放されません。** 画面固有の ViewModel はトップレベルの Window / Activity ではなく、Navigation 3 のエントリ内にスコープしてください。

::: tip
テストでは `CompositionLocalProvider(LocalViewModelStoreOwner provides owner)` で独自のオーナーを渡すことで、再コンポジションの再現（オーナー維持）や画面破棄の再現（`owner.viewModelStore.clear()`）を行えます。
:::

### 使用例

```kotlin
val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }

// 同じ型の ViewModel を複数使う場合は明示的にキーを分ける
val left = rememberPulseViewModel(key = "left") { CounterViewModel(leftRepository) }
val right = rememberPulseViewModel(key = "right") { CounterViewModel(rightRepository) }

// Navigation 3 のルートにスコープする
NavDisplay(
    backStack = backStack,
    entryDecorators = rememberPulseNavEntryDecorators(),
    entryProvider = entryProvider {
        entry<Route.Counter> {
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            // ...
        }
    },
)
```

## rememberPulseContainer

```kotlin
@Composable
inline fun <reified Container : PulseContainer<*, *>> rememberPulseContainer(
    key: String? = null,
    noinline factory: () -> Container,
): Container
```

*デスクトップ専用。* 現在の `LocalViewModelStoreOwner` に紐づけて `PulseContainer` を生成または取得します。再コンポジションをまたいで Unicast 購読が維持され、オーナーの `ViewModelStore` クリア時に `close()` が自動呼び出しされます。

### パラメータ

| パラメータ | 型 | 説明 |
|---|---|---|
| `key` | `String?` | 同一 `ViewModelStoreOwner` 内で一意なキー。省略時は `Container::class.qualifiedName`（取得できない場合は `simpleName` または `"PulseContainer"`） |
| `factory` | `() -> Container` | オーナー・キーごとに初回のみ呼ばれる生成ファクトリ |

### 使用例

```kotlin
val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }
```

## rememberPulseNavEntryDecorators

```kotlin
@Composable
fun <T : Any> rememberPulseNavEntryDecorators(): List<NavEntryDecorator<T>>
```

`NavDisplay` の `entryDecorators` に渡すデコレータ一覧を返します。

1. `rememberSaveableStateHolderNavEntryDecorator()`
2. `rememberViewModelStoreNavEntryDecorator()`

`NavDisplay` のデフォルトには状態保存デコレータのみが含まれるため、`rememberViewModelStoreNavEntryDecorator()` だけを渡すと `rememberSaveable` の状態が失われます。このヘルパーを使うことで両方を同時に有効化できます。

```kotlin
NavDisplay(
    backStack = backStack,
    entryDecorators = rememberPulseNavEntryDecorators(),
    entryProvider = entryProvider {
        entry<Route.Counter> {
            // このエントリにスコープされ、ポップ時にキャンセルされる
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            // ...
        }
    },
)
```
