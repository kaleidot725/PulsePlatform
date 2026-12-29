# 文言

`assertPulseResourceConventions()` は、ユーザー向けテキストを文字列リソースに外出しし、多言語対応しやすい状態を保つためのルールです。UI を描画する各モジュール（`feature/*`、`core/ui`、`core/designsystem`）は Compose Multiplatform の `composeResources`（`stringResource(Res.string.…)`）または Android リソース（`stringResource(R.string.…)`）を使用します。モジュールチェックと同じ `PulseModuleLayout` を受け取り、デスクトップ・モバイル共通で動作します。

| チェック | ルール | 理由 |
|---|---|---|
| domain に文言を持たない | `core/domain` 内の文字列リテラルに文字（レター）を含めない（`$var` / `${expr}` テンプレート除去後） | ドメイン層を特定言語に依存させないため。表示ラベルへのマッピングは UI モジュール側で行う |
| Composable はリソースから文言を取得 | `@Preview` 以外の Composable で、`Text("…")` または `text` / `title` / `label` / `placeholder` / `contentDescription` 引数に文字を含む文字列リテラルを渡さない | ハードコードされた文言を防ぐため。`"$count"` のような値展開のみのリテラルや `@Preview` 内のサンプル文字列は許可 |

```kotlin
// feature/count — domain の enum を UI モジュール側で StringResource にマッピングする例
internal val PulseAreaPosition.label: StringResource
    get() =
        when (this) {
            PulseAreaPosition.TopLeft -> Res.string.position_top_left
            PulseAreaPosition.TopRight -> Res.string.position_top_right
            PulseAreaPosition.BottomLeft -> Res.string.position_bottom_left
            PulseAreaPosition.BottomRight -> Res.string.position_bottom_right
        }
```

## 次のステップ

- [ルール](/ja/guide/rules/) — ルールスイートの導入とカスタマイズ方法
