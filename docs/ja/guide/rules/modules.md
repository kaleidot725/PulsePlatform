# モジュールと Koin

モジュールと Koin のルールは、Clean Architecture に沿ったモジュール間依存、レイヤー内パッケージ構成、Desktop / Mobile のプロダクト分離、および Koin モジュール配置の一元化を検証します。依存関係は各ファイルの `import` 文から解析され、デスクトップ・モバイルの両方で利用できます。

## レイヤー構成

`assertPulseModuleConventions()` はデフォルトで Now in Android 準拠のモジュール構成（`PulseModuleLayout.NowInAndroid`）を前提とします。いずれのパターンにも一致しないモジュールは検査対象外です。

| モジュール | レイヤー |
|---|---|
| `app` | アプリケーションのエントリポイントと DI 構成 |
| `feature/<name>` | 各機能の UI と ViewModel（`feature/<name>/api` と `/impl` は同一 feature として扱う） |
| `core/domain` | ドメインエンティティ（`model`）、Repository インターフェース（`repository`）、任意の UseCase（`usecase`） |
| `core/data` | Repository 実装（`repository`）、データソース（`local`）、保存用モデル（`model`） |
| `core/designsystem` | テーマおよびドメイン非依存の UI 部品（`button`、`card`、`theme` など種類別パッケージ） |
| `core/ui` | 複数 feature で共有する、ドメインエンティティを描画する Composable |
| その他の `core/<name>` | サポートモジュール（`core/common`、`core/testing` など） |

## 依存方向

`core/domain` が中心にあり、サポートモジュール以外のどのレイヤーにも依存しません。Now in Android では `domain` が `data` に依存しますが、PulsePlatform では Repository インターフェースを `core/domain` に置き、`core/data` がそれを実装します。feature は `core/domain` 経由でのみデータにアクセスし、`app` が実装を注入します。

`core/designsystem` もサポートモジュール以外に依存せず、値とコールバックのみを受け取ります。ドメインエンティティを受け取る共有 UI は `core/ui` に配置します。

```mermaid
flowchart TB
    app --> feature["feature/*"]
    app --> data["core/data"]
    feature --> domain["core/domain"]
    feature --> ui["core/ui"]
    feature --> designsystem["core/designsystem"]
    data --> domain
    ui --> domain
    ui --> designsystem
```

## チェック項目

| チェック | ルール |
|---|---|
| app への依存禁止 | どのモジュールも `app` から import しない |
| feature 間の独立性 | feature は他の feature から import しない |
| core から feature への依存禁止 | core モジュールは feature から import しない |
| domain の独立性 | `core/domain` はサポートモジュール以外から import しない |
| data の依存制限 | `core/data` は `core/domain` とサポートモジュールのみから import する |
| designsystem の独立性 | `core/designsystem` はサポートモジュール以外から import しない |
| shared UI の依存制限 | `core/ui` は `core/domain`、`core/designsystem`、自身、サポートモジュールのみから import する |
| feature から data への直接依存禁止 | feature は `core/data` から import しない |
| domain のフレームワーク非依存 | `core/domain` は Compose、AndroidX Lifecycle、PulsePlatform を import しない |
| designsystem の種類別パッケージ分割 | `core/designsystem` のファイルは種類ごとのパッケージに配置する（ルート直下や汎用名パッケージは禁止） |

## パッケージ構成

`core/domain`、`core/data`、`core/designsystem` では、パッケージ名でファイルの役割を明示します。

| レイヤー | 許可されるパッケージ |
|---|---|
| `core/domain` | `model`（エンティティ）、`repository`（インターフェース）、`usecase`（任意の UseCase） |
| `core/data` | `repository`（実装）、`local`（永続化データソース）、`model`（保存用モデル） |
| `core/designsystem` | モジュールルートパッケージ配下の種類別パッケージ（`button`、`card`、`theme` など）。`component` / `components` / `widget` / `widgets` / `composable` / `composables` / `common` は禁止 |

```text
core/domain/…/domain/
├── model/          # PulseArea
├── repository/     # PulseCountRepository
└── usecase/        # ReceivePulseUseCase
core/data/…/data/
├── local/          # PulseCountLocalDataSource
├── model/          # 永続化用のモデル
└── repository/     # DataStorePulseCountRepository
core/designsystem/…/designsystem/
├── button/         # PulseButton, PulseTextButton
├── card/           # PulseCard
└── theme/          # PulsePlatformTheme
```

## デスクトップとモバイル

デスクトップアプリとモバイル（Android・iOS）アプリを 1 つのリポジトリで開発する場合、それぞれを `desktop/` と `mobile/` の 2 プロダクトに分離し、ルートの `core/` を共有します。Android と iOS は同じ `mvi-mobile` を利用するため 1 つの `mobile/` プロダクトとして扱います。片方のプロダクト専用の core モジュールは `desktop/core/<name>` や `mobile/core/<name>` に配置できます。

この構成には `PulseModuleLayout.DesktopAndMobile` を使用します。

```text
desktop/
├── app/                 # デスクトップウィンドウ、Navigation、Koin モジュール
├── core/designsystem/   # 任意: デスクトップ専用デザインシステム
└── feature/<name>/      # Host・Content・Container 構成（mvi-desktop）
mobile/
├── app/                 # Android・iOS エントリポイント、Koin モジュール
└── feature/<name>/      # 1 Screen + 1 ViewModel 構成（mvi-mobile）
core/
├── domain/              # 両プロダクト共通
├── data/
├── designsystem/
└── ui/
```

### 2 プロダクト構成時の追加チェック

レイアウトに `desktop` または `mobile` が設定されている場合、`assertPulseModuleConventions()` に次の 3 つのチェックが追加されます。さらに `assertPulseProductConventions()` を使うと、`desktop/` 配下の feature には `assertPulseMviConventions()`、`mobile/` 配下の feature には `assertPulseMobileConventions()` が自動適用されます。

| チェック | ルール |
|---|---|
| app / feature のプロダクト所属 | すべての `app` と `feature` は `desktop/` または `mobile/` 配下に置く（ルート直下の `feature/<name>` はエラー） |
| プロダクト間の独立性 | `desktop/` と `mobile/` は互いに import しない |
| 共有モジュールの独立性 | どちらのプロダクトにも属さない共有モジュールは `desktop/` / `mobile/` から import しない |

```kotlin
@Test
fun `follows the PulsePlatform conventions of each product`() {
    val scope = Konsist.scopeFromProduction()
    scope.assertPulseModuleConventions(PulseModuleLayout.DesktopAndMobile)
    scope.assertPulseKoinConventions(PulseModuleLayout.DesktopAndMobile)
    scope.assertPulseProductConventions()
}
```

## カスタムモジュール名

プロジェクト独自のディレクトリ構成を使う場合は、カスタムの `PulseModuleLayout` を渡します。各パターンは `src/` より上のモジュールディレクトリ末尾にマッチし、`*` は 1 階層のディレクトリに一致します。レイヤーは宣言順に評価されます。

```kotlin
val layout =
    PulseModuleLayout(
        app = listOf("desktop"),
        features = listOf("features/*"),
        domain = listOf("shared/domain"),
        data = listOf("shared/data"),
        sharedUi = listOf("shared/widget"),
        support = listOf("shared/*"),
        designSystem = listOf("shared/theme"),
    )

Konsist.scopeFromProduction().assertPulseModuleConventions(layout)
```

## Koin

`assertPulseKoinConventions(layout)` は、DI モジュール定義を `app` レイヤーに集約します。Koin を使っていないプロジェクトではそのままパスします。

| チェック | ルール | 理由 |
|---|---|---|
| Koin モジュールは app に集約 | `org.koin.dsl.module` または `org.koin.core.annotation.Module` を import するファイルは `app` レイヤーのみに配置する | 依存グラフ全体を 1 箇所で把握できるようにするため（`koinInject` や `getKoin` による解決はどこでも許可） |

## 次のステップ

- [文言](/ja/guide/rules/text) — 文字列リソースと多言語対応のルール
