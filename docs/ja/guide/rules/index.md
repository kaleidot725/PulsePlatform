# ルール

PulsePlatform のアーキテクチャルールは、`architecture` アーティファクトとして公開されている [Konsist](https://docs.konsist.lemonappdev.com/) アサーション群です。JVM 上で実行され、デスクトップ・モバイル（Android / iOS）双方の Kotlin ソースコードを検査します。PulsePlatform の型を完全修飾名で判定するため、`architecture` は `mvi-desktop` にも `mvi-mobile` にも依存しません。

型の整合性（`onAction` の実装や Broadcast / Unicast の一致など）は Kotlin コンパイラが保証しますが、パッケージ構成や設計規約はコンパイラでは防げません。ルールはその領域をユニットテストとして自動検証し、違反時には対象ファイルと修正方針を出力します。

各ルールグループは独立して呼び出せます。

| アサーション | 検証内容 | ガイド |
|---|---|---|
| `assertPulseMviConventions()` | デスクトップ feature の構成（Host / Content / Section / Component）、State・メッセージ、`@Preview` | [UI の構成](/ja/guide/rules/ui) |
| `assertPulseMobileConventions()` | モバイル feature の構成（1 Screen + 1 ViewModel）、State・メッセージ、`@Preview` | [UI の構成](/ja/guide/rules/ui#モバイル) |
| `assertPulseProductConventions()` | `desktop/` にデスクトップ規約、`mobile/` にモバイル規約を自動適用 | [モジュールと Koin](/ja/guide/rules/modules#デスクトップとモバイル) |
| `assertPulseDomainConventions()` | Repository の公開型（`Flow` / `StateFlow` / `Result<V, E>`）と UseCase の粒度 | [ドメインとデータ](/ja/guide/rules/domain) |
| `assertPulseModuleConventions()` | Clean Architecture のモジュール依存方向、レイヤー内パッケージ、プロダクト分離 | [モジュールと Koin](/ja/guide/rules/modules) |
| `assertPulseKoinConventions()` | Koin モジュールの定義を `app` レイヤーに限定 | [モジュールと Koin](/ja/guide/rules/modules#koin) |
| `assertPulseResourceConventions()` | ユーザー向け文言の文字列リソース化、domain 層の自然言語リテラル禁止 | [文言](/ja/guide/rules/text) |

## セットアップ

テスト依存関係に `architecture` を追加します（Konsist は推移的に含まれます）。`Konsist.scopeFromProduction()` はテストコードを除くすべてのプロダクションソースセット（`jvmMain`、`commonMain`、`androidMain`、`iosMain` など）をスキャンします。

```kotlin
// build.gradle.kts
dependencies {
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMviConventions() // モバイルでは assertPulseMobileConventions()
        scope.assertPulseDomainConventions()
        scope.assertPulseModuleConventions()
        scope.assertPulseKoinConventions()
        scope.assertPulseResourceConventions()
    }
}
```

## ルールを選ぶ

すべての個別チェック関数が公開されているため、グループ内の一部だけを採用することもできます。

```kotlin
@Test
fun `follows the conventions we agreed on`() {
    val scope = Konsist.scopeFromProduction()
    scope.assertStatesAreDataTypes()
    scope.assertMessagesAreSealedOrDataTypes()
    scope.assertViewModelsHoldTheirDataInTheirState()
}
```

## 独自のルールを書く

内部で使用している Konsist クエリもすべて公開されています（`pulseViewModels()`、`pulseContainers()`、`pulseStateClasses()`、`pulseFeatureRoots()`、`pulseHosts()`、`pulseContents()`、`pulseSections()`、`pulseComponents()`、`pulseScreens()`、`pulseRepositories()`、`pulseUseCases()`、`pulseKoinModuleFiles()`、`pulseModule(layout)` など）。一覧は [ルール API](/ja/api/rules#クエリ) を参照してください。

```kotlin
@Test
fun `every ViewModel lives in a feature package`() {
    Konsist
        .scopeFromProduction()
        .pulseViewModels()
        .assertTrue { it.resideInPackage("..feature..") }
}
```

## 制約事項

- **Gradle プラグイン方式ではない** — Konsist は linter プラグインではなくテストとして動作するため、テストクラスから明示的に呼び出す必要があります。
- **ソースコードベースの解析** — バイトコードではなく Kotlin ソースを解析します。外部ライブラリの基底クラスを経由して間接的に `PulseViewModel` を継承している場合は検出されません。
- **import ベースのモジュール依存判定** — Gradle のビルドスクリプトではなくソース内の `import` 文から依存を読み取ります。宣言されているが未使用の依存関係は検出されません。
- **対象が空の場合はパス** — 対象の宣言がまだ存在しない段階でもエラーにならないため、プロジェクト初期からテストを配置できます。

## 次のステップ

- [UI の構成](/ja/guide/rules/ui) — PulsePlatform の中核となる UI / MVI ルール
- [AI エージェントと作る](/ja/guide/ai-agents) — AI 開発フローでのルール運用
- [ルール API](/ja/api/rules) — 全アサーションとクエリのリファレンス
