# Rules

All declarations on this page belong to `jp.kaleidot725.pulse.architecture` in the `architecture` artifact and are defined as extensions on Konsist's `KoScope` (except `PulseModuleLayout` and `KoFileDeclaration.pulseModule`).

For conceptual explanations and examples, see the [Rules guide](/guide/rules/).

## assertPulseMviConventions

```kotlin
fun KoScope.assertPulseMviConventions()
```

Runs all twelve desktop UI checks in order (`assertStatesAreDataTypes` through `assertSectionsAndComponentsHavePreviews`). Composables that return a non-`Unit` value are ignored by view checks. Fails fast on the first violated rule.

## assertStatesAreDataTypes

```kotlin
fun KoScope.assertStatesAreDataTypes()
```

Requires every class and object implementing `PulseState` to have the `data` modifier.

### Failure messages

| Declaration | Message |
|---|---|
| `class` | Add `data` so equal states compare equal and Compose can skip the recomposition. |
| `object` | Add `data` so the object prints and compares as a state rather than as an identity. |

## assertMessagesAreSealedOrDataTypes

```kotlin
fun KoScope.assertMessagesAreSealedOrDataTypes()
```

Requires every type implementing `PulseAction`, `PulseEvent`, `PulseBroadcast`, or `PulseUnicast` to be a `sealed class` whose cases are `data class` or `data object` (nested `sealed class` groupings are checked recursively), or a single `data class`/`data object`. Interfaces (including `sealed interface`) are disallowed.

## assertStatesAndMessagesLiveInContracts

```kotlin
fun KoScope.assertStatesAndMessagesLiveInContracts()
```

Requires every direct implementation of `PulseState`, `PulseAction`, `PulseEvent`, `PulseBroadcast`, or `PulseUnicast` to reside in a file named `…Contracts.kt` in the same package as a `PulseViewModel` or `PulseContainer` subclass.

## assertViewModelsAndContainersAreNamedAfterTheirBase

```kotlin
fun KoScope.assertViewModelsAndContainersAreNamedAfterTheirBase()
```

Requires `PulseViewModel` subclasses to end with `ViewModel` and `PulseContainer` subclasses to end with `Container`.

## assertViewModelsHoldTheirDataInTheirState

```kotlin
fun KoScope.assertViewModelsHoldTheirDataInTheirState()
```

Requires `PulseViewModel` and `PulseContainer` subclasses to declare no `var` properties.

## assertViewModelsLiveInContents

```kotlin
fun KoScope.assertViewModelsLiveInContents()
```

Requires every `PulseViewModel` subclass to reside under a `content` package, outside `section` and `component`.

## assertContainersLiveAtTheFeatureRoot

```kotlin
fun KoScope.assertContainersLiveAtTheFeatureRoot()
```

Requires every `PulseContainer` subclass to reside at a feature root (a package directly containing a `content` package).

## assertHostsComposeContents

```kotlin
fun KoScope.assertHostsComposeContents()
```

Requires every file with a view composable at a feature root to be named `…Host` and not call `PulseContent(`.

## assertFeaturePackagesHaveARole

```kotlin
fun KoScope.assertFeaturePackagesHaveARole()
```

Requires every non-generated file below a desktop feature root to reside under `content`, `section`, or `component`. Files under `build/generated/` are skipped.

## assertViewsHaveARole

```kotlin
@Deprecated
fun KoScope.assertViewsHaveARole()
```

Deprecated in favor of `assertFeaturePackagesHaveARole()` and no longer invoked by `assertPulseMviConventions()`. Checks only files containing composables below a feature root.

## assertContentsBindAViewModel

```kotlin
fun KoScope.assertContentsBindAViewModel()
```

Requires every file with a view composable under `content` (outside `section` and `component`) to call `PulseContent(`.

## assertSectionsAndComponentsArePure

```kotlin
fun KoScope.assertSectionsAndComponentsArePure()
```

Requires composables under `section` or `component` to accept no parameter whose type name ends with `ViewModel` or `Container`, and their files to call neither `PulseContent(` nor `PulseHost(`.

## assertSectionsAndComponentsHavePreviews

```kotlin
fun KoScope.assertSectionsAndComponentsHavePreviews()
```

Requires every public, non-preview view composable under `section` or `component` to have a matching preview function annotated with `@Preview` (or any annotation whose simple name starts with `Preview`) named `<Name>_Preview` or `<Name>_Preview_<Condition>`. Previews are searched across the entire scope.

## assertPulseMobileConventions

```kotlin
fun KoScope.assertPulseMobileConventions()
```

Runs the mobile UI conventions in order: `assertStatesAreDataTypes`, `assertMessagesAreSealedOrDataTypes`, `assertStatesAndMessagesLiveInContracts`, `assertViewModelsAndContainersAreNamedAfterTheirBase`, `assertViewModelsHoldTheirDataInTheirState`, `assertMobileFeaturesHaveOneViewModel`, `assertScreensBindTheirViewModel`, `assertMobileFeaturePackagesHaveARole`, `assertSectionsAndComponentsArePure`, and `assertSectionsAndComponentsHavePreviews`.

## assertMobileFeaturesHaveOneViewModel

```kotlin
fun KoScope.assertMobileFeaturesHaveOneViewModel()
```

Requires every `PulseViewModel` subclass to reside outside `section`, `component`, and `content`, with at most one ViewModel per package.

## assertScreensBindTheirViewModel

```kotlin
fun KoScope.assertScreensBindTheirViewModel()
```

Requires every file with a view composable at a mobile feature root to be named `…Screen` and call `PulseContent(`, and requires every `PulseViewModel` to have such a screen in its package.

## assertMobileFeaturePackagesHaveARole

```kotlin
fun KoScope.assertMobileFeaturePackagesHaveARole()
```

Requires every non-generated file below a mobile feature root to reside under `section` or `component`. Files under `build/generated/` are skipped.

## assertPulseProductConventions

```kotlin
fun KoScope.assertPulseProductConventions(layout: PulseModuleLayout = PulseModuleLayout.DesktopAndMobile)
```

Runs `assertPulseMviConventions()` on `desktop` features and `assertPulseMobileConventions()` on `mobile` features as classified by `layout`. Pair with `assertPulseModuleConventions(layout)` to catch misplaced features outside both products.

## assertPulseDomainConventions

```kotlin
fun KoScope.assertPulseDomainConventions()
```

Runs all four repository and use case checks below. Targets classes/interfaces whose names end with `Repository` and classes whose names end with `UseCase`.

## assertRepositoriesExposeFlowsOrStateFlows

```kotlin
fun KoScope.assertRepositoriesExposeFlowsOrStateFlows()
```

Requires every public property of a repository to be explicitly typed as `Flow` or `StateFlow`. Properties typed as another `…Repository` or as a function type are exempt.

## assertRepositoriesReturnResultsFromOneShotCalls

```kotlin
fun KoScope.assertRepositoriesReturnResultsFromOneShotCalls()
```

Requires every value-returning public function of a repository to return `Flow`, `StateFlow`, or `com.github.michaelbull.result.Result`. Functions returning `Unit` (or block-body functions with no return type) are treated as commands and skipped. Expression-body functions without an explicit return type fail.

## assertUseCasesLiveInTheUseCasePackage

```kotlin
fun KoScope.assertUseCasesLiveInTheUseCasePackage()
```

Requires every `…UseCase` class to reside in a package containing a `usecase` segment.

## assertUseCasesDoMoreThanOneLine

```kotlin
fun KoScope.assertUseCasesDoMoreThanOneLine()
```

Requires every public function of a `…UseCase` class to have more than one non-blank line in its body. Private functions are ignored.

## assertPulseModuleConventions

```kotlin
fun KoScope.assertPulseModuleConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

Runs all module dependency, package, and product isolation checks below using `layout`. Dependencies are inferred from `import` statements. Modules unmatched by `layout` are ignored.

| Assertion | Requirement |
|---|---|
| `assertNothingDependsOnTheApp(layout)` | No module imports from `app` |
| `assertFeaturesDoNotDependOnEachOther(layout)` | Features do not import from other features |
| `assertCoreDoesNotDependOnFeatures(layout)` | Core modules do not import from features |
| `assertDomainDependsOnNothing(layout)` | `domain` imports only from `support` |
| `assertDataDependsOnlyOnTheDomain(layout)` | `data` imports only from `domain` and `support` |
| `assertDesignSystemDependsOnNothing(layout)` | `designSystem` imports only from `support` |
| `assertSharedUiDependsOnlyOnTheDomain(layout)` | `sharedUi` imports only from `domain`, `designSystem`, itself, and `support` |
| `assertFeaturesReachDataThroughTheDomain(layout)` | Features do not import from `data` |
| `assertDomainIsFrameworkFree(layout)` | `domain` does not import from `androidx.compose.`, `androidx.lifecycle.`, `jp.kaleidot725.pulse.mvi.`, `jp.kaleidot725.pulse.navigation.`, or `jp.kaleidot725.pulse.architecture.` |
| `assertDomainIsSplitIntoItsPackages(layout)` | Every `domain` file resides in a `model`, `repository`, or `usecase` package |
| `assertDataIsSplitIntoItsPackages(layout)` | Every `data` file resides in a `repository`, `local`, or `model` package |
| `assertDesignSystemIsSplitByKind(layout)` | Every `designSystem` file resides below the module root package and outside catch-all packages (`component`, `components`, `widget`, `widgets`, `composable`, `composables`, `common`) |
| `assertAppsAndFeaturesBelongToAProduct(layout)` | When `layout` defines products, every `app` and `feature` resides under `desktop` or `mobile` |
| `assertProductsDoNotDependOnEachOther(layout)` | `desktop` modules do not import from `mobile` modules, and vice versa |
| `assertSharedModulesDoNotDependOnAProduct(layout)` | Shared modules outside both products do not import from either product |

## PulseModuleLayout

```kotlin
data class PulseModuleLayout(
    val app: List<String> = listOf("app"),
    val features: List<String> = listOf("feature/*", "feature/*/api", "feature/*/impl"),
    val domain: List<String> = listOf("core/domain"),
    val data: List<String> = listOf("core/data"),
    val sharedUi: List<String> = listOf("core/ui"),
    val support: List<String> = listOf("core/*"),
    val designSystem: List<String> = listOf("core/designsystem"),
    val desktop: List<String> = emptyList(),
    val mobile: List<String> = emptyList(),
) {
    companion object {
        val NowInAndroid: PulseModuleLayout
        val DesktopAndMobile: PulseModuleLayout
    }
}
```

Maps module directories (the path segment above `src/`) to architectural layers and products. Patterns match the end of the directory path, with `*` matching a single directory segment. Layers are evaluated in declaration order (first match wins). Trailing `/api` and `/impl` directories are grouped into the parent feature.

`desktop` and `mobile` specify product directory prefixes directly above a matched layer (for example, `desktop` above `feature/music` in `desktop/feature/music`). Modules matching neither are treated as shared. `DesktopAndMobile` sets `desktop = listOf("desktop")` and `mobile = listOf("mobile")`.

## pulseModule

```kotlin
fun KoFileDeclaration.pulseModule(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid): String?
```

Returns the matched module name (e.g., `core/data`, `feature/counter`, or `desktop/feature/counter`), or `null` if no layer matches.

## assertPulseKoinConventions

```kotlin
fun KoScope.assertPulseKoinConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

Runs `assertKoinModulesLiveInTheApp(layout)`. Passes automatically in projects without Koin.

## assertKoinModulesLiveInTheApp

```kotlin
fun KoScope.assertKoinModulesLiveInTheApp(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

Requires every file importing `org.koin.dsl.module`, `org.koin.dsl.*`, `org.koin.core.annotation.Module`, or `org.koin.core.annotation.*` (within a matched layer) to belong to the `app` layer.

## assertPulseResourceConventions

```kotlin
fun KoScope.assertPulseResourceConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

Runs `assertDomainHoldsNoText(layout)` and `assertComposablesTakeTextFromResources()`.

## assertDomainHoldsNoText

```kotlin
fun KoScope.assertDomainHoldsNoText(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid)
```

Requires that no string literal in a `domain` file contains a letter after stripping `$var` and `${expr}` templates (comments are ignored).

## assertComposablesTakeTextFromResources

```kotlin
fun KoScope.assertComposablesTakeTextFromResources()
```

Requires that no non-`@Preview` composable passes a string literal containing letters to `Text(…)` or to a `text`, `title`, `label`, `placeholder`, or `contentDescription` argument.

## Queries

All underlying Konsist queries are public for writing custom project rules:

| Query | Returns |
|---|---|
| `pulseViewModels()` | `List<KoClassDeclaration>` — direct subclasses of `PulseViewModel` |
| `pulseContainers()` | `List<KoClassDeclaration>` — direct subclasses of `PulseContainer` |
| `pulseStateClasses()` | `List<KoClassDeclaration>` — classes implementing `PulseState` |
| `pulseStateObjects()` | `List<KoObjectDeclaration>` — objects implementing `PulseState` |
| `pulseMessageInterfaces()` | `List<KoInterfaceDeclaration>` — interfaces implementing a message marker |
| `pulseMessageClasses()` | `List<KoClassDeclaration>` — classes implementing a message marker |
| `pulseMessageObjects()` | `List<KoObjectDeclaration>` — objects implementing a message marker |
| `pulseFeatureRoots()` | `Set<String>` — packages containing a `content` subpackage |
| `pulseHosts()` | `List<KoFileDeclaration>` — files with view composables at a desktop feature root |
| `pulseContents()` | `List<KoFileDeclaration>` — files with view composables under `content` (excluding `section`/`component`) |
| `pulseSections()` | `List<KoFileDeclaration>` — files with view composables under `section` (excluding nested `component`) |
| `pulseComponents()` | `List<KoFileDeclaration>` — files with view composables under `component` |
| `pulseMobileFeatureRoots()` | `Set<String>` — packages containing a `PulseViewModel` outside `section`/`component` |
| `pulseScreens()` | `List<KoFileDeclaration>` — files with view composables at a mobile feature root |
| `pulseRepositoryClasses()` | `List<KoClassDeclaration>` — classes ending with `Repository` |
| `pulseRepositoryInterfaces()` | `List<KoInterfaceDeclaration>` — interfaces ending with `Repository` |
| `pulseRepositories()` | `List<KoBaseDeclaration>` — all repository classes and interfaces |
| `pulseUseCases()` | `List<KoClassDeclaration>` — classes ending with `UseCase` |
| `pulseKoinModuleFiles()` | `List<KoFileDeclaration>` — files declaring a Koin module |

## Scopes

All assertions extend `KoScope`, so you can control what gets scanned:

| Scope | What it scans |
|---|---|
| `Konsist.scopeFromProduction()` | All production source sets (excludes tests) |
| `Konsist.scopeFromProject()` | All source sets including tests |
| `Konsist.scopeFromProject(moduleName = "app")` | A single Gradle module |
| `Konsist.scopeFromPackage("com.example.counter..")` | A package and its subpackages |

## Next steps

- [Rules guide](/guide/rules/) — Setup instructions and design rationale
- [Marker Interfaces](/api/interfaces) — Marker interfaces checked by the rules
