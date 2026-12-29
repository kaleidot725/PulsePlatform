# AI エージェントと作る

AI エージェントはテストの実行結果をもとに素早くコードを修正できます。PulsePlatform はアーキテクチャ規約をユニットテストとして定義することで、プロンプト任せにせず設計の一貫性を維持します。

## 開発ループの仕組み

AI エージェントが画面や機能を実装したあと、テストを実行します。規約違反があれば該当ファイル名と具体的な修正内容がエラーメッセージに出力されるため、エージェントはコンパイルエラーと同様に自動で修正できます。結果として、レビュー段階では規約に準拠したコードが揃います。

```mermaid
flowchart LR
    W["エージェントが機能を実装"] --> T["ユニットテストを実行"]
    T -- "ルール違反" --> M["ファイル名と修正方針を確認"]
    M --> W
    T -- "全テスト通過" --> R["レビュー準備完了"]
```

## 1. アーキテクチャテストを追加する

テスト依存関係に `architecture` を追加し、プロジェクトで採用するルールグループを呼び出すテストを作成します。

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

## 2. エージェント用の指示ファイルに記載する

リポジトリルートの指示ファイル（`AGENTS.md` や `CLAUDE.md` など）に、規約テストの存在と実行コマンド、パスを完了条件とする旨を明記します。

```markdown
## UI architecture

このアプリは PulsePlatform (https://kaleidot725.github.io/PulsePlatform/) に従います。
アーキテクチャ規約は `PulsePlatformConventionTest` で検証されます。
UI やモジュールを変更したら `./gradlew test` を実行し、通過するまで修正してください。
ルール違反が出た場合はテストを変更せず、エラーメッセージに従って実装を修正してください。
```

## 3. エラーメッセージの例

規約違反が発生すると、ルール名・修正方法・対象ファイル一覧が出力されます。たとえばモバイル feature のルート Composable を `…Screen` ではなく `UnboundPage` と命名した場合は次のようになります。

```text
Assert 'screens are named Screen' was violated (1 time).
Name the file `…Screen`, or move the composable into `section` or `component`.
Invalid files:
└── File UnboundPage.kt file:///…/feature/unbound/UnboundPage.kt
```

## 運用のコツ

- **早い段階でテストを導入する** — 対象コードがまだ空でもテストはパスするため、最初の画面から規約を適用できます。
- **通常のテストタスクに含める** — `./gradlew test`（または `./gradlew testDebugUnitTest`）で必ず実行されるようにしておくと、エージェントが自然に見落とさず実行します。
- **不要なルールは個別に選択する** — すべての個別アサーションが公開されているため、方針に合わないルールを外して必要なものだけ呼び出せます（[ルールを選ぶ](/ja/guide/rules/#ルールを選ぶ)）。
- **ライブラリの部品から書き始める** — `PulseContent` と純粋な Section / Component を使うだけで、規約に沿った構成になりやすくなります。
