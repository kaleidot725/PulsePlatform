# UI の構成

UI の構成ルールは、feature 内のパッケージ分割と各層の責務を検証します。デスクトップでは `assertPulseMviConventions()`、モバイルでは `assertPulseMobileConventions()` を使用します。State・メッセージ・純粋な Composable・`@Preview` のルールは両プラットフォームで共通であり、feature のレイアウトのみが異なります。

## State とメッセージ

デスクトップ・モバイル共通のルールです。

| チェック | ルール | 理由 |
|---|---|---|
| State はデータ型 | `PulseState` の実装は `data class` または `data object` にする | `StateFlow` の重複排除と Compose のスキップ判定に構造的等価性（`equals`）が必要なため |
| メッセージは sealed class | `PulseAction` / `PulseEvent` / `PulseBroadcast` / `PulseUnicast` は `sealed class`（ケースは `data class` / `data object`）、または単一の `data class` / `data object` にする。インターフェースは禁止 | `when` の網羅性チェックと値ベースの比較・出力を統一するため |
| State とメッセージは Contracts に置く | State およびメッセージの宣言は、使用する ViewModel または Container と同じパッケージの `…Contracts.kt` に置く | ViewModel / Container の公開契約を 1 ファイルで一覧できるようにするため |
| 基底クラスに合わせた命名 | `PulseViewModel` サブクラスは `…ViewModel`、`PulseContainer` サブクラスは `…Container` で終わる名前にする | どちらも `ViewModel` サブクラスのため、名前から役割を即座に判別できるようにするため |
| データは State に集約 | ViewModel と Container に `var` プロパティを宣言しない | `StateFlow` 外のミュータブルな状態は Compose の再描画をトリガーしないため |

## デスクトップ

デスクトップの feature は次の 4 つの役割で構成します。

- **Host（`…Host.kt`）** — feature ルートに Container と並べて配置。ViewModel と Container を生成し、`PulseHost` で囲んで Content を配置します。
- **Content（`content/<name>/`）** — 1 つの `PulseViewModel` を `PulseContent` でバインドします。同じパッケージに ViewModel と Contracts を置きます。
- **Section（`section/`）** — State の一部とコールバックを受け取って画面の領域を描画する純粋な Composable。
- **Component（`component/`）** — 再利用可能な純粋な UI 部品（および feature 内の純粋なヘルパー）。

役割はパッケージ名で判定します。feature ルートは `content` パッケージの直上のパッケージであり、その配下に置けるサブパッケージは `content`・`section`・`component` のみです。戻り値を持つ Composable（`stringResource` ヘルパーなど）は View とみなされず、プレビューも不要です。

```text
count/
├── PulseCountHost.kt          # Host
├── PulseCountContainer.kt
├── PulseCountContracts.kt     # Container 用の Broadcast / Unicast
├── component/                 # feature 共通の純粋な Component
│   └── PulseCountHeader.kt
└── content/
    └── area/
        ├── PulseAreaContent.kt    # Content
        ├── PulseAreaViewModel.kt
        ├── PulseAreaContracts.kt  # ViewModel 用の State / Action / Event
        ├── section/               # この Content 専用の Section
        │   └── PulseAreaSection.kt
        └── component/             # この Content 専用の Component
            └── PulseAreaCell.kt
```

| チェック | ルール | 理由 |
|---|---|---|
| ViewModel は content に置く | `PulseViewModel` は `content` 配下（`section` / `component` 以外）に配置する | バインド先の Content の隣に置き、純粋な UI 層から切り離すため |
| Container は feature ルートに置く | `PulseContainer` は `content` を持つパッケージ（feature ルート）に配置する | Container を生成する Host の隣に置くため |
| Host は Content を組み合わせる | feature ルートの Composable ファイルは `…Host` と命名し、`PulseContent` を呼ばない | Host が ViewModel を直接バインドして肥大化するのを防ぐため |
| feature 内のパッケージを限定 | feature ルート配下のファイルは `content` / `section` / `component` の下に置く（`build/generated` は除外） | `util` や `text` などの場当たり的なパッケージ増加を防ぐため |
| Content は ViewModel をバインド | `content` 配下（`section` / `component` 以外）の Composable ファイルは `PulseContent` を呼ぶ | ViewModel をバインドしない純粋な UI は `section` / `component` に置くため |
| Section と Component は純粋 | `section` / `component` 配下の Composable は `…ViewModel` / `…Container` を引数に取らず、`PulseContent` / `PulseHost` を呼ばない | ステートレスで再利用・単独プレビュー可能な状態に保つため |
| Section と Component に Preview | `section` / `component` 配下の public な View Composable には対応する `@Preview` を定義する | 純粋な UI が常にプレビュー可能であることを保証し、リファクタ時の取り残しを防ぐため |

## モバイル

[`mvi-mobile`](/ja/guide/mobile) を使うアプリでは `assertPulseMobileConventions()` を使用します。モバイルは 1 画面 1 ViewModel で Container を持たないため、Host や `content` パッケージは不要です。ViewModel が置かれたパッケージが feature ルートとなり、同じパッケージに `…Screen` を配置します。配下のサブパッケージは `section` と `component` のみです。

```text
counter/
├── CounterScreen.kt       # Screen: PulseContent で CounterViewModel をバインド
├── CounterViewModel.kt
├── CounterContracts.kt    # ViewModel 用の State / Action / Event
├── section/
│   └── CounterSection.kt
└── component/
    └── CounterBadge.kt
```

| チェック | ルール | 理由 |
|---|---|---|
| 1 feature に 1 ViewModel | `PulseViewModel` は `section` / `component` / `content` の外に置き、同一パッケージに 1 つだけにする | 1 画面 1 feature パッケージの構成を守るため |
| Screen が ViewModel をバインド | モバイル feature ルートの Composable ファイルは `…Screen` と命名して `PulseContent` を呼び、すべての ViewModel に同一パッケージの Screen を用意する | ViewModel と UI の接続点を Screen に一本化するため |
| feature 内のパッケージを限定 | feature ルート配下のファイルは `section` / `component` の下に置く（`build/generated` は除外） | 場当たり的なサブパッケージを防ぐため |

## Preview の命名

`section` / `component` 配下の public Composable には、`<Name>_Preview` または `<Name>_Preview_<Condition>` という名前の `@Preview`（または `Preview` で始まるマルチプレビューアノテーション付き関数）が最低 1 つ必要です。

| Preview 関数名 | `PulseTextButton` に一致するか |
|---|---|
| `PulseTextButton_Preview` | 一致する |
| `PulseTextButton_Preview_Disabled` | 一致する |
| `PulseTextButton_Preview_Disabled_Dark` | 一致する |
| `PulseTextButtonPreview` | 一致しない |

## 次のステップ

- [ドメインとデータ](/ja/guide/rules/domain) — Repository と UseCase のルール
- [ルール API](/ja/api/rules) — 全アサーションとクエリのシグネチャ
