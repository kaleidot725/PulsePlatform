# PulsePlatform とは

PulsePlatform は、Compose Multiplatform を使ってデスクトップ（JVM）およびモバイル（Android・iOS）アプリを開発するためのアーキテクチャルールセットと Kotlin MVI ライブラリです。人間と AI エージェントのどちらが実装しても、プロジェクトが大きくなってもコードの一貫性を保てるように設計されています。

PulsePlatform は次の 2 つの要素で構成されます。

1. **アーキテクチャルール（`architecture`）** — ユニットテストとして実行する [Konsist](https://docs.konsist.lemonappdev.com/) アサーションです。規約違反があると対象ファイルと修正方法をエラーメッセージで出力します。
2. **MVI・Navigation ライブラリ（`mvi-*` / `navigation-*`）** — ルールに沿った構造を自然に実装するための軽量なコンポーネント群（`PulseViewModel`、`PulseContainer`、`PulseContent`、`PulseHost`、Navigation 3 ヘルパー）です。

## アイデアからアプリへ

実装したい機能を AI エージェントに指示し、PulsePlatform のライブラリを使ってコードを生成させ、最後にアーキテクチャテストを実行します。ファイルの配置ミスやミュータブルな状態、ハードコードされた文言などがあればテストが失敗し、修正すべき箇所が明示されます。レビュー時にはすでに規約に沿ったコードになっているため、規模が大きくなっても設計が崩れません。

具体的な導入手順は [AI エージェントと作る](/ja/guide/ai-agents) を参照してください。

## なぜルールを先に置くのか

AI エージェントはコンパイルが通り動作する画面を素早く書けますが、構造面では徐々にばらつきが生じます。たとえば再利用コンポーネントの中で直接 ViewModel を参照したり、State の外に `var` プロパティを持ったり、domain 層に画面表示用の文字列を埋め込んだりします。

プロンプトやドキュメントに書いた規約は見落とされがちですが、失敗するユニットテストであれば必ず検出されます。PulsePlatform のルールは違反ファイル名と修正方針を返すため、AI エージェントはコンパイルエラーと同じループで修正できます。

ライブラリ側も、1 つの ViewModel につき 1 箇所でバインドする `PulseContent` や不変 State 更新など、ルールに沿った書き方がもっともシンプルになるよう設計されています。

## ルールが検証する範囲

| カテゴリ | 検証内容 |
|---|---|
| [UI の構成](/ja/guide/rules/ui) | feature 内のパッケージ構成、ViewModel のバインド箇所、State・メッセージの型定義、`@Preview` の命名 |
| [ドメインとデータ](/ja/guide/rules/domain) | Repository の公開型（`Flow` / `StateFlow` / `Result<V, E>`）と UseCase の粒度 |
| [モジュールと Koin](/ja/guide/rules/modules) | Clean Architecture のモジュール依存方向、レイヤー内パッケージ、Desktop/Mobile 分離、Koin モジュール配置 |
| [文言](/ja/guide/rules/text) | ユーザー向け文言を文字列リソースから取得していること、domain 層に自然言語リテラルがないこと |

## デスクトップとモバイル

デスクトップのウィンドウとスマートフォンの画面では操作体系が異なります。PulsePlatform では両者を別々の UI プロダクトとして扱い、画面ではなく `core` モジュール（`domain`、`data`、`designsystem`、`ui`）を共有します。両プラットフォームを 1 リポジトリで開発する場合は `desktop/` と `mobile/` にディレクトリを分けます（詳しくは [デスクトップとモバイル](/ja/guide/rules/modules#デスクトップとモバイル) を参照）。

MVI のコア（`PulseViewModel` と `PulseContent`）は共通ですが、1 画面あたりの ViewModel の扱い方が異なります。

- **デスクトップ（`mvi-desktop`）** — サイドバー・エディタ・インスペクタなど複数ペインを同時表示できます。各ペインが独自の `PulseViewModel` を持つ **Content** となり、**Host** がそれらを配置し、`PulseContainer` が Broadcast・Unicast・Refresh で連携させます。
- **モバイル（`mvi-mobile`）** — 1 度に 1 画面を表示するため、1 つの **Screen** が 1 つの `PulseViewModel` をバインドします。`PulseContainer` はありません。

| | デスクトップ | モバイル |
|---|---|---|
| アーティファクト | `mvi-desktop` | `mvi-mobile` |
| ターゲット | JVM（Compose Desktop） | Android、iOS（Compose Multiplatform） |
| feature の構成 | Host、複数の Content、Container | 1 つの Screen と 1 つの ViewModel |
| ViewModel のバインド箇所 | 各 Content | Screen |
| ViewModel 間の通信 | `PulseContainer` 経由の Broadcast / Unicast | なし |
| アーキテクチャルール | `assertPulseMviConventions()` | `assertPulseMobileConventions()` |

```text
デスクトップ                             モバイル
counter/                                 counter/
├── CounterHost.kt                       ├── CounterScreen.kt
├── CounterContainer.kt                  ├── CounterViewModel.kt
├── CounterContracts.kt                  ├── CounterContracts.kt
├── content/                             ├── section/
│   └── total/                           └── component/
│       ├── TotalContent.kt
│       ├── TotalViewModel.kt
│       ├── TotalContracts.kt
│       └── section/
├── section/
└── component/
```

## アーティファクト

PulsePlatform は JitPack で 5 つのアーティファクトとして公開されています。

| アーティファクト | 役割 | 対象プラットフォーム |
|---|---|---|
| `architecture` | Konsist ベースのアーキテクチャルール | JVM で実行（Desktop / Mobile のソースを検査） |
| `mvi-desktop` | `PulseViewModel`、`PulseContainer`、`PulseHost`、`PulseContent`、5 つのマーカーインターフェース | デスクトップ（JVM） |
| `mvi-mobile` | `PulseViewModel`、`PulseContent`、3 つのマーカーインターフェース | Android、iOS |
| `navigation-desktop` | Navigation 3 連携（`rememberPulseViewModel`、`rememberPulseContainer`、`rememberPulseNavEntryDecorators`） | デスクトップ（JVM） |
| `navigation-mobile` | Navigation 3 連携（`rememberPulseViewModel`、`rememberPulseNavEntryDecorators`） | Android、iOS |

## インストール

`settings.gradle.kts` に JitPack リポジトリを追加し、`build.gradle.kts` に対象プラットフォーム用のアーティファクトを追加します。`<version>` には [GitHub Releases](https://github.com/kaleidot725/PulsePlatform/releases) のタグを指定してください。

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

```kotlin
// build.gradle.kts（デスクトップ）
dependencies {
    implementation("com.github.kaleidot725.PulsePlatform:mvi-desktop:<version>")
    implementation("com.github.kaleidot725.PulsePlatform:navigation-desktop:<version>")
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

```kotlin
// build.gradle.kts（モバイル — Compose Multiplatform）
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.kaleidot725.PulsePlatform:mvi-mobile:<version>")
            implementation("com.github.kaleidot725.PulsePlatform:navigation-mobile:<version>")
        }
    }
}

dependencies {
    // アーキテクチャルールは Android の JVM ユニットテストで実行します
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## 動作要件

| 要件 | バージョン |
|---|---|
| Java | 17+ |
| Kotlin | 2.0+ |
| Compose Multiplatform | 1.6+ |
| Android | `minSdk` 26 |

## 次のステップ

- [デスクトップのクイックスタート](/ja/guide/getting-started) — Host・Content・Container を使ったカウンターアプリを作成
- [モバイルのクイックスタート](/ja/guide/getting-started-mobile) — Android / iOS 向けのカウンター画面を作成
- [AI エージェントと作る](/ja/guide/ai-agents) — AI 開発フローにアーキテクチャテストを組み込む
- [ルール](/ja/guide/rules/) — 各ルールセットの詳細を確認
