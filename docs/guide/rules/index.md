# Rules

PulsePlatform's architecture rules are [Konsist](https://docs.konsist.lemonappdev.com/) assertions published in the `architecture` artifact. They run on the JVM and inspect Kotlin sources for both desktop and mobile (Android/iOS) projects. Because they match PulsePlatform types by fully qualified name, `architecture` depends on neither `mvi-desktop` nor `mvi-mobile`.

While the Kotlin compiler enforces type signatures (such as implementing `onAction` and matching Broadcast/Unicast types), the rules enforce structural conventions that types cannot express. Every failure names the offending file or declaration and provides concrete fix instructions.

Each rule group is exposed as a standalone assertion and can be adopted independently:

| Assertion | What it checks | Guide |
|---|---|---|
| `assertPulseMviConventions()` | Desktop feature structure (Host, Content, Section, Component), states, messages, and `@Preview` | [UI structure](/guide/rules/ui) |
| `assertPulseMobileConventions()` | Mobile feature structure (one Screen and one ViewModel), states, messages, and `@Preview` | [UI structure](/guide/rules/ui#mobile) |
| `assertPulseProductConventions()` | Applies desktop rules to `desktop/` features and mobile rules to `mobile/` features | [Modules and Koin](/guide/rules/modules#desktop-and-mobile) |
| `assertPulseDomainConventions()` | Repository return types (`Flow`, `StateFlow`, `Result<V, E>`) and use case rules | [Domain and data](/guide/rules/domain) |
| `assertPulseModuleConventions()` | Clean Architecture module dependency directions, layer packages, and product isolation | [Modules and Koin](/guide/rules/modules) |
| `assertPulseKoinConventions()` | Ensures Koin modules are declared only in the app layer | [Modules and Koin](/guide/rules/modules#koin) |
| `assertPulseResourceConventions()` | Keeps user-facing text in string resources and out of the domain layer | [Text](/guide/rules/text) |

## Setup

Add `architecture` to your test dependencies (Konsist is included transitively) and invoke the rule groups you want in a unit test. `Konsist.scopeFromProduction()` scans all production source sets (`jvmMain`, `commonMain`, `androidMain`, `iosMain`, etc.) while excluding test sources.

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
        scope.assertPulseMviConventions() // or assertPulseMobileConventions() on mobile
        scope.assertPulseDomainConventions()
        scope.assertPulseModuleConventions()
        scope.assertPulseKoinConventions()
        scope.assertPulseResourceConventions()
    }
}
```

## Choosing the rules

Every individual check is public. If a rule group includes a check you do not want, call the individual assertions you prefer:

```kotlin
@Test
fun `follows the conventions we agreed on`() {
    val scope = Konsist.scopeFromProduction()
    scope.assertStatesAreDataTypes()
    scope.assertMessagesAreSealedOrDataTypes()
    scope.assertViewModelsHoldTheirDataInTheirState()
}
```

## Writing your own rules

The underlying Konsist queries are also public, so you can build custom project rules on top of them—for example, `pulseViewModels()`, `pulseContainers()`, `pulseStateClasses()`, `pulseFeatureRoots()`, `pulseHosts()`, `pulseContents()`, `pulseSections()`, `pulseComponents()`, `pulseScreens()`, `pulseRepositories()`, `pulseUseCases()`, `pulseKoinModuleFiles()`, and `pulseModule(layout)`. See [Rules API](/api/rules#queries) for the full list.

```kotlin
@Test
fun `every ViewModel lives in a feature package`() {
    Konsist
        .scopeFromProduction()
        .pulseViewModels()
        .assertTrue { it.resideInPackage("..feature..") }
}
```

## Limitations

- **No Gradle plugin hook.** Konsist runs inside your test suite rather than as a linter plugin, so you invoke the assertions from a test class.
- **Source-level inspection only.** Konsist reads Kotlin source files rather than compiled bytecode. A ViewModel inheriting from `PulseViewModel` indirectly through an external library's base class will not be matched.
- **Import-based module dependencies.** Module checks determine dependencies from `import` statements, not Gradle build scripts. Declared but unused Gradle dependencies are not reported.
- **Empty scopes pass.** If a project has no matching declarations yet, the assertions pass—so you can add the test before writing feature code.

## Next steps

- [UI structure](/guide/rules/ui) — Core UI and MVI rules
- [Building with AI agents](/guide/ai-agents) — Running the rules in an AI-assisted workflow
- [Rules API](/api/rules) — Complete reference of assertions and queries
