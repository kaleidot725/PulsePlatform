# ルール

このページのすべての宣言は `architecture` アーティファクトの `jp.kaleidot725.pulse.architecture` パッケージに属し、`PulseModuleLayout` と `KoFileDeclaration.pulseModule` を除き Konsist の `KoScope` 拡張関数として定義されています。

概念や背景は [ルールガイド](/ja/guide/rules/) を参照してください。

## assertPulseMviConventions

```kotlin
fun KoScope.assertPulseMviConventions()
```

デスクトップ向け UI チェック 12 項目（`assertStatesAreDataTypes` 〜 `assertSectionsAndComponentsHavePreviews`）を順に実行します。`Unit` 以外の戻り値を持つ Composable は View チェックの対象外です。最初に違反が見つかった時点で例外を送出します。

## assertStatesAreDataTypes

```kotlin
fun KoScope.assertStatesAreDataTypes()
```

`PulseState` を実装するすべてのクラス・オブジェクトに `data` 修飾子が付いていることを検証します。

### 失敗メッセージ

| 宣言 | メッセージ |
|---|---|
| `class` | Add `data` so equal states compare equal and Compose can skip the recomposition. |
| `object` | Add `data` so the object prints and compares as a state rather than as an identity. |

## assertMessagesAreSealedOrDataTypes

```kotlin
fun KoScope.assertMessagesAreSealedOrDataTypes()
```

`PulseAction`、`PulseEvent`、`PulseBroadcast`、`PulseUnicast` の実装型が、`data class` / `data object` をケースに持つ `sealed class`（ネストした `sealed class` も再帰的に検査）、または単一の `data class` / `data object` であることを検証します。インターフェース（`sealed interface` 含む）は禁止です。

## assertStatesAndMessagesLiveInContracts

```kotlin
fun KoScope.assertStatesAndMessagesLiveInContracts()
```

`PulseState` / `PulseAction` / `PulseEvent` / `PulseBroadcast` / `PulseUnicast` の直接の実装が、`PulseViewModel` または `PulseContainer` サブクラスと同じパッケージ内の `…Contracts.kt` ファイルに配置されていることを検証します。

## assertViewModelsAndContainersAreNamedAfterTheirBase

```kotlin
fun KoScope.assertViewModelsAndContainersAreNamedAfterTheirBase()
```

`PulseViewModel` サブクラスの名前が `ViewModel`、`PulseContainer` サブクラスの名前が `Container` で終わることを検証します。

## assertViewModelsHoldTheirDataInTheirState

```kotlin
fun KoScope.assertViewModelsHoldTheirDataInTheirState()
```

`PulseViewModel` および `PulseContainer` サブクラスに `var` プロパティが宣言されていないことを検証します。

## assertViewModelsLiveInContents

```kotlin
fun KoScope.assertViewModelsLiveInContents()
```

すべての `PulseViewModel` サブクラスが `content` パッケージ配下（`section` / `component` 以外）に配置されていることを検証します。

## assertContainersLiveAtTheFeatureRoot

```kotlin
fun KoScope.assertContainersLiveAtTheFeatureRoot()
```

すべての `PulseContainer` サブクラスが feature ルート（`content` パッケージの直上パッケージ）に配置されていることを検証します。

## assertHostsComposeContents

```kotlin
fun KoScope.assertHostsComposeContents()
```

feature ルートにある View Composable を含むファイル名が `…Host` で終わり、`PulseContent(` を呼び出していないことを検証します。

## assertFeaturePackagesHaveARole

```kotlin
fun KoScope.assertFeaturePackagesHaveARole()
```

デスクトップ feature ルート配下のすべての非生成ファイルが `content`、`section`、`component` のいずれかのパッケージ配下にあることを検証します。`build/generated/` 配下は除外されます。

## assertViewsHaveARole

```kotlin
@Deprecated
fun KoScope.assertViewsHaveARole()
```

`assertFeaturePackagesHaveARole()` に置き換えられた非推奨関数です（`assertPulseMviConventions()` からは呼ばれません）。Composable を含むファイルのみを対象に検査します。

## assertContentsBindAViewModel

```kotlin
fun KoScope.assertContentsBindAViewModel()
```

`content` パッケージ配下（`section` / `component` 以外）で View Composable を含むファイルが `PulseContent(` を呼び出していることを検証します。

## assertSectionsAndComponentsArePure

```kotlin
fun KoScope.assertSectionsAndComponentsArePure()
```

`section` または `component` パッケージ配下の Composable が `…ViewModel` / `…Container` 型の引数を持たず、ファイル内で `PulseContent(` や `PulseHost(` を呼び出していないことを検証します。

## assertSectionsAndComponentsHavePreviews

```kotlin
fun KoScope.assertSectionsAndComponentsHavePreviews()
```

`section` または `component` パッケージ配下の public かつ非プレビューな View Composable に対し、`@Preview`（または単純名が `Preview` で始まるアノテーション）が付いた `<Name>_Preview` または `<Name>_Preview_<Condition>` 関数がスコープ内に存在することを検証します。

## assertPulseMobileConventions

```kotlin
fun KoScope.assertPulseMobileConventions()
```

モバイル（`mvi-mobile`）向け規約を順に実行します：`assertStatesAreDataTypes`、`assertMessagesAreSealedOrDataTypes`、`assertStatesAndMessagesLiveInContracts`、`assertViewModelsAndContainersAreNamedAfterTheirBase`、`assertViewModelsHoldTheirDataInTheirState`、`assertMobileFeaturesHaveOneViewModel`、`assertScreensBindTheirViewModel`、`assertMobileFeaturePackagesHaveARole`、`assertSectionsAndComponentsArePure`、`assertSectionsAndComponentsHavePreviews`。

## assertMobileFeaturesHaveOneViewModel

```kotlin
fun KoScope.assertMobileFeaturesHaveOneViewModel()
```

すべての `PulseViewModel` サブクラスが `section`・`component`・`content` の外に配置され、同一パッケージ内に 1 つしか存在しないことを検証します。

## assertScreensBindTheirViewModel

```kotlin
fun KoScope.assertScreensBindTheirViewModel()
```

モバイル feature ルートにある View Composable を含むファイル名が `…Screen` で終わり `PulseContent(` を呼び出していること、およびすべての `PulseViewModel` に同一パッケージの Screen が存在することを検証します。

## assertMobileFeaturePackagesHaveARole

```kotlin
fun KoScope.assertMobileFeaturePackagesHaveARole()
```

モバイル feature ルート配下のすべての非生成ファイルが `section` または `component` パッケージ配下にあることを検証します。`build/generated/` 配下は除外されます。

## assertPulseProductConventions

```kotlin
fun KoScope.assertPulseProductConventions(layout: PulseModuleLayout = PulseModuleLayout.DesktopAndMobile)
```

`layout` で分類された `desktop` 配下の feature に `assertPulseMviConventions()`、`mobile` 配下の feature に `assertPulseMobileConventions()` を適用します。どちらにも属さない feature の検出には `assertPulseModuleConventions(layout)` を併用してください。

## assertPulseDomainConventions

```kotlin
fun KoScope.assertPulseDomainConventions()
```

以下の Repository チェック 2 項目と UseCase チェック 2 項目を実行します。対象は名前が `Repository` で終わるクラス・インターフェースと、名前が `UseCase` で終わるクラスです。

## assertRepositoriesExposeFlowsOrStateFlows

```kotlin
fun KoScope.assertRepositoriesExposeFlowsOrStateFlows()
```

Repository のすべての public プロパティに `Flow` または `StateFlow` の明示的な型が付いていることを検証します。別の `…Repository` や関数型のプロパティは除外されます。

## assertRepositoriesReturnResultsFromOneShotCalls

```kotlin
fun KoScope.assertRepositoriesReturnResultsFromOneShotCalls()
```

値を返す Repository の public 関数が `Flow`、`StateFlow`、または `com.github.michaelbull.result.Result` を返すことを検証します。`Unit` を返す関数（戻り値型省略のブロック本体関数含む）はコマンドとして除外されます。戻り値型を省略した式本体関数はエラーになります。

## assertUseCasesLiveInTheUseCasePackage

```kotlin
fun KoScope.assertUseCasesLiveInTheUseCasePackage()
```

すべての `…UseCase` クラスが `usecase` セグメントを含むパッケージにあることを検証します。

## assertUseCasesDoMoreThanOneLine

```kotlin
fun KoScope.assertUseCasesDoMoreThanOneLine()
```

`…UseCase` クラスのすべての public 関数の本体が空行を除いて 2 行以上あることを検証します。private 関数は対象外です。

## assertPulseModuleConventions

```kotlin
fun KoScope.assertPulseModuleConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

指定された `layout` にもとづき、以下のモジュール依存・パッケージ構成・プロダクト分離チェックをすべて実行します。依存関係は `import` 文から判定され、どのレイヤーにも該当しないモジュールは対象外です。

| アサーション | 検証内容 |
|---|---|
| `assertNothingDependsOnTheApp(layout)` | どのモジュールも `app` から import しない |
| `assertFeaturesDoNotDependOnEachOther(layout)` | feature は他の feature から import しない |
| `assertCoreDoesNotDependOnFeatures(layout)` | core モジュールは feature から import しない |
| `assertDomainDependsOnNothing(layout)` | `domain` は `support` のみから import する |
| `assertDataDependsOnlyOnTheDomain(layout)` | `data` は `domain` と `support` のみから import する |
| `assertDesignSystemDependsOnNothing(layout)` | `designSystem` は `support` のみから import する |
| `assertSharedUiDependsOnlyOnTheDomain(layout)` | `sharedUi` は `domain`、`designSystem`、自身、`support` のみから import する |
| `assertFeaturesReachDataThroughTheDomain(layout)` | feature は `data` から import しない |
| `assertDomainIsFrameworkFree(layout)` | `domain` は `androidx.compose.`、`androidx.lifecycle.`、`jp.kaleidot725.pulse.mvi.`、`jp.kaleidot725.pulse.navigation.`、`jp.kaleidot725.pulse.architecture.` を import しない |
| `assertDomainIsSplitIntoItsPackages(layout)` | `domain` の全ファイルが `model`、`repository`、`usecase` パッケージのいずれかに属する |
| `assertDataIsSplitIntoItsPackages(layout)` | `data` の全ファイルが `repository`、`local`、`model` パッケージのいずれかに属する |
| `assertDesignSystemIsSplitByKind(layout)` | `designSystem` の全ファイルがモジュールルート配下の種類別パッケージにあり、`component` / `components` / `widget` / `widgets` / `composable` / `composables` / `common` を使わない |
| `assertAppsAndFeaturesBelongToAProduct(layout)` | `layout` にプロダクト設定がある場合、すべての `app` と `feature` が `desktop` または `mobile` 配下にある |
| `assertProductsDoNotDependOnEachOther(layout)` | `desktop` モジュールと `mobile` モジュールが互いに import しない |
| `assertSharedModulesDoNotDependOnAProduct(layout)` | どちらのプロダクトにも属さない共有モジュールが `desktop` / `mobile` から import しない |

## PulseModuleLayout

```kotlin
data class PulseModuleLayout(
    val app: List<String> = listOf("app"),
    val features: List<String> = listOf("feature/*", "feature/*/api", "feature/*/impl"),
    val domain: List<String> = listOf("core/domain"),
    val data: List<String> = listOf("core/data"),
    val sharedUi: List<String> = listOf("core/ui"),
    val support: List<String> = listOf("core/*"),
    val designSystem: List<String> = listOf("core/designsystem"),
    val desktop: List<String> = emptyList(),
    val mobile: List<String> = emptyList(),
) {
    companion object {
        val NowInAndroid: PulseModuleLayout
        val DesktopAndMobile: PulseModuleLayout
    }
}
```

モジュールディレクトリ（`src/` の直上パス）とレイヤー・プロダクトの対応を定義します。各パターンはディレクトリパスの末尾にマッチし、`*` は 1 階層のディレクトリに一致します。レイヤーは宣言順に評価され、最初に一致したものが採用されます。末尾の `/api` や `/impl` は親 feature に統合されます。

`desktop` と `mobile` は、レイヤーに一致した部分の直上にあるプロダクトディレクトリを指定します（例: `desktop/feature/music` における `desktop`）。どちらにも一致しないモジュールは共有モジュールとして扱われます。`DesktopAndMobile` は `desktop = listOf("desktop")`、`mobile = listOf("mobile")` を設定したプリセットです。

## pulseModule

```kotlin
fun KoFileDeclaration.pulseModule(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid): String?
```

ファイルが属するモジュール名（例: `core/data`、`feature/counter`、`desktop/feature/counter`）を返します。いずれのレイヤーにも一致しない場合は `null` を返します。

## assertPulseKoinConventions

```kotlin
fun KoScope.assertPulseKoinConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

`assertKoinModulesLiveInTheApp(layout)` を実行します。Koin を使用していないプロジェクトではそのままパスします。

## assertKoinModulesLiveInTheApp

```kotlin
fun KoScope.assertKoinModulesLiveInTheApp(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

`org.koin.dsl.module`、`org.koin.dsl.*`、`org.koin.core.annotation.Module`、`org.koin.core.annotation.*` を import するファイル（レイアウトに一致するレイヤー内）が `app` レイヤーに属していることを検証します。

## assertPulseResourceConventions

```kotlin
fun KoScope.assertPulseResourceConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

`assertDomainHoldsNoText(layout)` と `assertComposablesTakeTextFromResources()` を実行します。

## assertDomainHoldsNoText

```kotlin
fun KoScope.assertDomainHoldsNoText(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

`domain` レイヤー内の文字列リテラルから `$var` や `${expr}` テンプレートを除去した後に文字（レター）が含まれないことを検証します（コメントは除外）。

## assertComposablesTakeTextFromResources

```kotlin
fun KoScope.assertComposablesTakeTextFromResources()
```

`@Preview` 以外の Composable で、`Text(…)` または `text` / `title` / `label` / `placeholder` / `contentDescription` 引数に文字を含む文字列リテラルが渡されていないことを検証します。

## クエリ

カスタムルールを作成するために、内部クエリもすべて公開されています。

| クエリ | 戻り値 |
|---|---|
| `pulseViewModels()` | `List<KoClassDeclaration>` — `PulseViewModel` の直接サブクラス |
| `pulseContainers()` | `List<KoClassDeclaration>` — `PulseContainer` の直接サブクラス |
| `pulseStateClasses()` | `List<KoClassDeclaration>` — `PulseState` を実装するクラス |
| `pulseStateObjects()` | `List<KoObjectDeclaration>` — `PulseState` を実装するオブジェクト |
| `pulseMessageInterfaces()` | `List<KoInterfaceDeclaration>` — 4 つのメッセージマーカーを実装するインターフェース |
| `pulseMessageClasses()` | `List<KoClassDeclaration>` — 4 つのメッセージマーカーを実装するクラス |
| `pulseMessageObjects()` | `List<KoObjectDeclaration>` — 4 つのメッセージマーカーを実装するオブジェクト |
| `pulseFeatureRoots()` | `Set<String>` — `content` サブパッケージを持つパッケージ集合 |
| `pulseHosts()` | `List<KoFileDeclaration>` — デスクトップ feature ルートの View Composable を含むファイル |
| `pulseContents()` | `List<KoFileDeclaration>` — `content` 配下（`section` / `component` 除外）の View Composable を含むファイル |
| `pulseSections()` | `List<KoFileDeclaration>` — `section` 配下（ネストした `component` 除外）の View Composable を含むファイル |
| `pulseComponents()` | `List<KoFileDeclaration>` — `component` 配下の View Composable を含むファイル |
| `pulseMobileFeatureRoots()` | `Set<String>` — `section` / `component` 外に `PulseViewModel` を持つパッケージ集合 |
| `pulseScreens()` | `List<KoFileDeclaration>` — モバイル feature ルートの View Composable を含むファイル |
| `pulseRepositoryClasses()` | `List<KoClassDeclaration>` — 名前が `Repository` で終わるクラス |
| `pulseRepositoryInterfaces()` | `List<KoInterfaceDeclaration>` — 名前が `Repository` で終わるインターフェース |
| `pulseRepositories()` | `List<KoBaseDeclaration>` — すべての Repository クラスおよびインターフェース |
| `pulseUseCases()` | `List<KoClassDeclaration>` — 名前が `UseCase` で終わるクラス |
| `pulseKoinModuleFiles()` | `List<KoFileDeclaration>` — Koin モジュールを宣言しているファイル |

## スコープ

すべてのアサーションは `KoScope` の拡張関数のため、検査対象を柔軟に指定できます。

| スコープ | 検査対象 |
|---|---|
| `Konsist.scopeFromProduction()` | テストを除く全プロダクションソースセット |
| `Konsist.scopeFromProject()` | テストを含む全ソースセット |
| `Konsist.scopeFromProject(moduleName = "app")` | 指定した Gradle モジュールのみ |
| `Konsist.scopeFromPackage("com.example.counter..")` | 指定パッケージとその配下 |

## 次のステップ

- [ルールガイド](/ja/guide/rules/) — 導入手順と各ルールの背景
- [マーカーインターフェース](/ja/api/interfaces) — ルールが検査対象とするマーカーインターフェース
