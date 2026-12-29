# API 概要

PulsePlatform の公開 API は役割ごとに 3 つのパッケージに分かれています。

- `jp.kaleidot725.pulse.architecture`（`architecture`）— Konsist ベースのアーキテクチャアサーションとクエリ
- `jp.kaleidot725.pulse.mvi`（`mvi-desktop` / `mvi-mobile`）— MVI の基底クラス、Composable、マーカーインターフェース
- `jp.kaleidot725.pulse.navigation`（`navigation-desktop` / `navigation-mobile`）— オプションの Navigation 3 連携

## ルール

[ルール API](/ja/api/rules) のアサーションとクエリは JVM 上で実行され、デスクトップ・モバイル双方の Kotlin ソースを検査します。

| アサーション | 説明 |
|---|---|
| [`assertPulseMviConventions`](/ja/api/rules#assertpulsemviconventions) | デスクトップ向けの UI・MVI チェック 12 項目を順に実行 |
| [`assertStatesAreDataTypes`](/ja/api/rules#assertstatesaredatatypes) | `PulseState` の実装を `data class` / `data object` に限定 |
| [`assertMessagesAreSealedOrDataTypes`](/ja/api/rules#assertmessagesaresealedordatatypes) | メッセージ型を `sealed class`（`data` ケース）または単一 `data` 型に限定 |
| [`assertStatesAndMessagesLiveInContracts`](/ja/api/rules#assertstatesandmessagesliveincontracts) | State・メッセージを ViewModel / Container と同じパッケージの `…Contracts.kt` に配置 |
| [`assertViewModelsAndContainersAreNamedAfterTheirBase`](/ja/api/rules#assertviewmodelsandcontainersarenamedaftertheirbase) | `…ViewModel` / `…Container` の命名規則を強制 |
| [`assertViewModelsHoldTheirDataInTheirState`](/ja/api/rules#assertviewmodelsholdtheirdataintheirstate) | ViewModel / Container の `var` プロパティを禁止 |
| [`assertViewModelsLiveInContents`](/ja/api/rules#assertviewmodelsliveincontents) | デスクトップ ViewModel を `content` パッケージ配下に限定 |
| [`assertContainersLiveAtTheFeatureRoot`](/ja/api/rules#assertcontainersliveatthefeatureroot) | Container を feature ルートに限定 |
| [`assertHostsComposeContents`](/ja/api/rules#asserthostscomposecontents) | feature ルートの Composable を `…Host` とし、`PulseContent` 呼び出しを禁止 |
| [`assertFeaturePackagesHaveARole`](/ja/api/rules#assertfeaturepackageshavearole) | デスクトップ feature 配下のサブパッケージを `content` / `section` / `component` に限定 |
| [`assertContentsBindAViewModel`](/ja/api/rules#assertcontentsbindaviewmodel) | `content` 配下の Composable に `PulseContent` 呼び出しを要求 |
| [`assertSectionsAndComponentsArePure`](/ja/api/rules#assertsectionsandcomponentsarepure) | Section / Component が値とコールバックのみを受け取ることを検証 |
| [`assertSectionsAndComponentsHavePreviews`](/ja/api/rules#assertsectionsandcomponentshavepreviews) | public な Section / Component に `<Name>_Preview` を要求 |
| [`assertPulseMobileConventions`](/ja/api/rules#assertpulsemobileconventions) | モバイル（`mvi-mobile`）向けの UI・MVI チェックを順に実行 |
| [`assertMobileFeaturesHaveOneViewModel`](/ja/api/rules#assertmobilefeatureshaveoneviewmodel) | モバイル feature のルートに ViewModel を 1 つだけ配置 |
| [`assertScreensBindTheirViewModel`](/ja/api/rules#assertscreensbindtheirviewmodel) | モバイル feature ルートの Composable を `…Screen` とし、`PulseContent` 呼び出しを要求 |
| [`assertMobileFeaturePackagesHaveARole`](/ja/api/rules#assertmobilefeaturepackageshavearole) | モバイル feature 配下のサブパッケージを `section` / `component` に限定 |
| [`assertPulseProductConventions`](/ja/api/rules#assertpulseproductconventions) | `desktop/` にデスクトップ UI 規約、`mobile/` にモバイル UI 規約を自動適用 |
| [`assertPulseDomainConventions`](/ja/api/rules#assertpulsedomainconventions) | Repository の公開型（`Flow` / `StateFlow` / `Result<V, E>`）と UseCase を検証 |
| [`assertPulseModuleConventions`](/ja/api/rules#assertpulsemoduleconventions) | Clean Architecture のモジュール依存方向、レイヤー内パッケージ、プロダクト分離を検証 |
| [`assertPulseKoinConventions`](/ja/api/rules#assertpulsekoinconventions) | Koin モジュール定義を `app` レイヤーのみに限定 |
| [`assertPulseResourceConventions`](/ja/api/rules#assertpulseresourceconventions) | domain 層の文言と Composable 内のハードコード文字列を禁止 |
| [`PulseModuleLayout`](/ja/api/rules#pulsemodulelayout) | モジュールディレクトリとレイヤー・プロダクトの対応定義 |

## ライブラリ

`mvi-desktop` と `mvi-mobile` の両方に含まれます。モバイルでは `PulseViewModel` の型パラメータが 3 つになります。

| 宣言 | 説明 |
|---|---|
| [`PulseViewModel`](/ja/api/pulse-viewmodel) | UI 状態管理・Action 処理・Event 発行を行う抽象基底クラス |
| [`PulseContent`](/ja/api/composables#pulsecontent) | ViewModel を監視し、State と Action ディスパッチャを提供する Composable |
| [`PulseState`](/ja/api/interfaces#pulsestate) | UI 状態を表すマーカーインターフェース |
| [`PulseAction`](/ja/api/interfaces#pulseaction) | ユーザー操作を表すマーカーインターフェース |
| [`PulseEvent`](/ja/api/interfaces#pulseevent) | 単発の UI 副作用を表すマーカーインターフェース |

## デスクトップ

`mvi-desktop` 専用です。

| 宣言 | 説明 |
|---|---|
| [`PulseContainer`](/ja/api/pulse-container) | Broadcast・Unicast・Refresh で複数 ViewModel を連携させる基底クラス |
| [`PulseHost`](/ja/api/composables#pulsehost) | Container をサブツリーにスコープし、`onRefresh` / `onBroadcast` を提供 |
| [`PulseBroadcast`](/ja/api/interfaces#pulsebroadcast) | Container → ViewModel 間の Broadcast メッセージ用マーカーインターフェース |
| [`PulseUnicast`](/ja/api/interfaces#pulseunicast) | ViewModel → Container 間の Unicast メッセージ用マーカーインターフェース |

## 拡張

`navigation-desktop` と `navigation-mobile` で提供される Navigation 3 向けヘルパーです。`rememberPulseContainer` は `navigation-desktop` 専用です。

| 宣言 | 説明 |
|---|---|
| [`rememberPulseViewModel`](/ja/api/navigation3#rememberpulseviewmodel) | 現在の `ViewModelStoreOwner` にスコープされた `PulseViewModel` を生成・取得 |
| [`rememberPulseNavEntryDecorators`](/ja/api/navigation3#rememberpulsenaventrydecorators) | 状態保存とエントリ単位の ViewModel スコープを提供する `NavDisplay` デコレータ一覧 |
| [`rememberPulseContainer`](/ja/api/navigation3#rememberpulsecontainer) | 現在の `ViewModelStoreOwner` にスコープされた `PulseContainer` を生成・取得（デスクトップ専用） |
