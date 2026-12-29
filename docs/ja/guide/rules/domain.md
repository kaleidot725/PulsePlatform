# ドメインとデータ

ドメインとデータのルールは、Repository がデータを公開する際の型と、UseCase を作成する基準を統一します。デスクトップ・モバイル共通で `assertPulseDomainConventions()` を実行します。

## Repository

名前が `Repository` で終わるクラスおよびインターフェースが対象です。

| チェック | ルール | 理由 |
|---|---|---|
| 監視する値は Flow / StateFlow | public プロパティの型は `Flow` または `StateFlow` にする | `MutableStateFlow` による外部からの書き換え、`SharedFlow` による初期値欠落、生値による古いスナップショット参照を防ぐため |
| 単発取得は Result を返す | 値を返す public 関数は `Flow`、`StateFlow`、または kotlin-result の `Result<V, E>` を返す | 失敗ケースを型で明示するため（エラー型が `Throwable` に固定される `kotlin.Result` は不可） |

### 許可されるパターン

以下はデータ公開チェックの対象外です。

- `Unit` を返すコマンド関数
- 別の `…Repository` や関数型を保持する public プロパティ
- 内部の `private MutableStateFlow` を `public StateFlow` として公開する構成

## UseCase

UseCase は必須ではありません。ViewModel から直接 Repository を呼ぶことは許容されており、複数 Repository の結合やドメイン固有の判定ロジックがある場合にのみ `…UseCase` を作成します。

| チェック | ルール | 理由 |
|---|---|---|
| `usecase` パッケージに配置 | `…UseCase` クラスは `usecase` パッケージ配下に置く | エンティティ（`model`）や Repository インターフェース（`repository`）と役割を分けるため |
| 1 行だけの関数を禁止 | `…UseCase` の public 関数は本体が 2 行以上（空行除く）であること | Repository に処理をそのまま委譲するだけの不要なラッパークラスを防ぐため |

## 次のステップ

- [モジュールと Koin](/ja/guide/rules/modules) — モジュール境界、パッケージ構成、DI の配置ルール
