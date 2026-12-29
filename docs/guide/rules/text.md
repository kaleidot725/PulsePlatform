# Text

`assertPulseResourceConventions()` keeps user-facing text externalized in string resources so apps remain localizable. Each UI module (`feature/*`, `core/ui`, `core/designsystem`) stores its strings in Compose Multiplatform's `composeResources` (`stringResource(Res.string.…)`) or Android resources (`stringResource(R.string.…)`). The check inspects string literals directly and accepts the same `PulseModuleLayout` as module checks.

| Check | Rule | Rationale |
|---|---|---|
| The domain holds no text | No string literal in `core/domain` may contain a letter (after stripping `$var` / `${expr}` templates) | Keeps domain entities language-agnostic; UI modules map domain types to localized string resources |
| Composables read text from resources | Non-`@Preview` composables must not pass string literals containing letters to `Text("…")` or `text`, `title`, `label`, `placeholder`, or `contentDescription` parameters | Prevents hardcoded display text while allowing formatting-only templates like `"$count"` and sample data inside `@Preview` |

```kotlin
// feature/count — map a domain enum to a localized StringResource in the UI module
internal val PulseAreaPosition.label: StringResource
    get() =
        when (this) {
            PulseAreaPosition.TopLeft -> Res.string.position_top_left
            PulseAreaPosition.TopRight -> Res.string.position_top_right
            PulseAreaPosition.BottomLeft -> Res.string.position_bottom_left
            PulseAreaPosition.BottomRight -> Res.string.position_bottom_right
        }
```

## Next steps

- [Rules](/guide/rules/) — Setting up and customizing the rule suite
