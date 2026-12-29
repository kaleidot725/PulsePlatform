# Building with AI agents

AI agents rely on fast feedback loops. Instead of hoping an agent remembers architectural instructions from a prompt, PulsePlatform encodes those conventions as unit tests with actionable failure messages.

## How the loop works

When an agent implements a feature, it runs the test suite. Any architectural violation fails a test, identifies the offending file or declaration, and states how to fix it. The agent resolves the failure the same way it fixes a compiler error, so reviewers receive code that already conforms to the project's structure.

```mermaid
flowchart LR
    W["Agent implements feature"] --> T["Runs unit tests"]
    T -- "Rule fails" --> M["Reads file path and fix message"]
    M --> W
    T -- "All pass" --> R["Ready for review"]
```

## 1. Add the rules test

Add the `architecture` artifact to your test dependencies and create a single test that runs the rule groups your project adopts:

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMviConventions() // or assertPulseMobileConventions() on mobile
        scope.assertPulseDomainConventions()
        scope.assertPulseModuleConventions()
        scope.assertPulseKoinConventions()
        scope.assertPulseResourceConventions()
    }
}
```

## 2. Document the test in agent instructions

In your repository's agent instructions file (`AGENTS.md`, `CLAUDE.md`, etc.), tell the agent which test enforces the architecture and require it to pass before finishing a task:

```markdown
## UI architecture

This app follows PulsePlatform (https://kaleidot725.github.io/PulsePlatform/).
Architecture rules are enforced by `PulsePlatformConventionTest`.
Run `./gradlew test` after UI or module changes and ensure it passes before finishing.
If a rule fails, fix the code according to the failure message rather than modifying the test.
```

## 3. Reading a failure

Each failure reports the rule name, remediation guidance, and the exact files or declarations involved. For example, if a mobile feature's root composable is named `UnboundPage` instead of `…Screen`:

```text
Assert 'screens are named Screen' was violated (1 time).
Name the file `…Screen`, or move the composable into `section` or `component`.
Invalid files:
└── File UnboundPage.kt file:///…/feature/unbound/UnboundPage.kt
```

## Tips

- **Add the test early.** Empty projects pass, so every feature from the very first screen is validated automatically.
- **Keep it in the default test task.** Agents routinely run `./gradlew test` (or `./gradlew testDebugUnitTest`); rules hidden in a custom Gradle task are easily missed.
- **Opt out cleanly if needed.** Every individual assertion is public, so if a rule does not fit your project, call only the assertions you want (see [Choosing the rules](/guide/rules/#choosing-the-rules)).
- **Start from library primitives.** Pointing agents at `PulseContent` and pure sections/components naturally guides them toward the expected structure.
