package jp.kaleidot725.pulse.architecture

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertTrue

/**
 * Checks the module layout PulsePlatform expects of a multi-module app: modules named after Now in Android's, with the
 * dependencies between them pointing the way Clean Architecture asks.
 *
 * | Module | Layer |
 * |---|---|
 * | `app` | the application, which wires everything together |
 * | `feature/<name>` | one feature's host, contents, sections, components and ViewModels |
 * | `core/domain` | the entities (`model`), the repository interfaces (`repository`) and any use cases (`usecase`) |
 * | `core/data` | the repository implementations (`repository`), their local stores (`local`), their remote API services (`service`) and what those store (`model`) |
 * | `core/ui` | the unified UI module: theme (`theme`), string tables (`strings`), and reusable components split by kind (`button`, `card`) |
 * | any other `core/<name>` | support, such as `core/common` or `core/testing` |
 *
 * The domain is the centre and depends on nothing. Unlike Now in Android, where the domain module depends on the data
 * module, the domain here owns the repository interfaces and `core/data` implements them, so a feature reaches data only
 * through the domain and `app` hands it the implementation. Inside the domain and the data layer, the package says what a
 * declaration is, so a reader finds the repository interfaces in one place and the data sources in another.
 *
 * An app on the desktop and on mobile is two products, each with its own app and features under `desktop` and `mobile`,
 * sharing the `core` modules at the root. Under [PulseModuleLayout.DesktopAndMobile] neither product imports the other,
 * the shared modules import neither, and every app and feature sits inside one of them.
 *
 * The names are a [PulseModuleLayout], which a project with names of its own replaces. Dependencies are read from
 * imports, so what is checked is the code that is actually used.
 *
 * ```kotlin
 * class PulseModuleConventionTest {
 *     @Test
 *     fun `follows the PulsePlatform module conventions`() {
 *         Konsist.scopeFromProduction().assertPulseModuleConventions()
 *     }
 * }
 * ```
 */
public fun KoScope.assertPulseModuleConventions(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertNothingDependsOnTheApp(layout)
    assertFeaturesDoNotDependOnEachOther(layout)
    assertCoreDoesNotDependOnFeatures(layout)
    assertDomainDependsOnNothing(layout)
    assertDataDependsOnlyOnTheDomain(layout)
    assertSingleUiModule(layout)
    assertUiDependsOnlyOnTheDomain(layout)
    assertFeaturesReachDataThroughTheDomain(layout)
    assertDomainIsFrameworkFree(layout)
    assertDomainIsPlatformFree(layout)
    assertDomainIsSplitIntoItsPackages(layout)
    assertDomainModelsLiveInTheirOwnFile(layout)
    assertDataIsSplitIntoItsPackages(layout)
    assertDataLocalDoesNotUseHttpClients(layout)
    assertDataLocalDoesNotUseJavaProperties(layout)
    assertDataLocalsLiveInTheirOwnFile(layout)
    assertDataServicesAreApiServices(layout)
    assertDataServicesLiveInTheirOwnFile(layout)
    assertApiServicesInjectHttpClient(layout)
    assertHttpClientsUseKtor()
    assertUiIsSplitByKind(layout)
    assertUiComponentsLiveInTheirOwnFile(layout)
    assertUiComponentsHavePreviews(layout)
    assertThemesLiveInUiThemePackage(layout)
    assertStringsLiveInUiStringsPackage(layout)
    assertAppDoesNotDeclareFeatures(layout)
    assertAppsAndFeaturesBelongToAProduct(layout)
    assertProductsDoNotDependOnEachOther(layout)
    assertSharedModulesDoNotDependOnAProduct(layout)
}

/**
 * Every app and every feature sits under a product's directory, `desktop/feature/<name>` rather than `feature/<name>`,
 * when the layout splits the project into products.
 *
 * Where a feature goes is then decided by which product it is for, and the reader finds the desktop's features in one
 * place. A feature outside both belongs to neither, and no rule knows whether to hold it to the desktop's layout or the
 * mobile one. A layout without products has nothing to check.
 */
public fun KoScope.assertAppsAndFeaturesBelongToAProduct(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    if (!layout.hasProducts) return
    files
        .filter { it.layerIn(layout) == ModuleLayer.App || it.layerIn(layout) == ModuleLayer.Feature }
        .assertTrue(
            testName = "apps and features belong to a product",
            additionalMessage = "Move the module under the product it is for, such as desktop/feature/<name> or mobile/app.",
        ) { it.productIn(layout) != null }
}

/**
 * Neither product depends on the other: the desktop's modules import nothing from the mobile ones, and the mobile ones
 * nothing from the desktop's.
 *
 * The two are separate products, shaped for how each is used, so one changes without the other following. What both
 * need — the entities, the repositories, a shared theme — lives in a shared `core` module.
 */
public fun KoScope.assertProductsDoNotDependOnEachOther(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "products do not depend on each other",
        additionalMessage = "Move what both products need into a shared core module.",
        checks = { it.product != null },
        allows = { from, to -> to.product == null || to.product == from.product },
    )
}

/**
 * A module both products share depends on neither of them, so it works the same under either and does not drag one
 * product's code into the other.
 */
public fun KoScope.assertSharedModulesDoNotDependOnAProduct(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "shared modules do not depend on a product",
        additionalMessage = "Move the code into the product that needs it, or move what it uses into a shared core module.",
        checks = { it.product == null },
        allows = { _, to -> to.product == null },
    )
}

/** No module depends on the app: the application sits on top and wires everything else together. */
public fun KoScope.assertNothingDependsOnTheApp(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "nothing depends on the app module",
        additionalMessage = "Move what is needed out of the app into a core module.",
        checks = { it != ModuleLayer.App },
        allows = { it != ModuleLayer.App },
    )
}

/** A feature depends on no other feature, so each one can be built, tested and removed on its own. */
public fun KoScope.assertFeaturesDoNotDependOnEachOther(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "features do not depend on each other",
        additionalMessage = "Move what both features need into a core module, or navigate through the app.",
        checks = { it == ModuleLayer.Feature },
        allows = { it != ModuleLayer.Feature },
    )
}

/** No core module depends on a feature: features are built from the core, never the other way round. */
public fun KoScope.assertCoreDoesNotDependOnFeatures(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "core modules do not depend on features",
        additionalMessage = "Move the code the core module needs out of the feature.",
        checks = { it != ModuleLayer.App && it != ModuleLayer.Feature },
        allows = { it != ModuleLayer.Feature },
    )
}

/**
 * The domain depends on no other layer, only on support modules.
 *
 * It is the centre: the entities, the use cases and the repository interfaces live here, and the data layer implements
 * those interfaces — so a use case can be tested without a database.
 */
public fun KoScope.assertDomainDependsOnNothing(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "the domain depends on no other layer",
        additionalMessage = "Declare the interface in the domain and implement it in the data layer.",
        checks = { it == ModuleLayer.Domain },
        allows = { it == ModuleLayer.Support },
    )
}

/** The data layer depends only on the domain whose repository interfaces it implements. */
public fun KoScope.assertDataDependsOnlyOnTheDomain(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "the data layer depends only on the domain",
        additionalMessage = "Remove the dependency on the UI; a ViewModel turns the data into UI state.",
        checks = { it == ModuleLayer.Data },
        allows = { it == ModuleLayer.Domain || it == ModuleLayer.Support },
    )
}

/**
 * Shared UI and design system live in a single unified UI module per scope (`core/ui` or `core/designsystem`), rather
 * than splitting reusable UI across two separate core modules.
 */
public fun KoScope.assertSingleUiModule(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    val uiFiles = files.filter { it.layerIn(layout) == ModuleLayer.Ui }
    val modulesPerProduct =
        uiFiles
            .groupBy { it.productIn(layout) }
            .mapValues { (_, group) -> group.mapNotNull { it.pulseModule(layout) }.toSet() }
    uiFiles.assertTrue(
        testName = "UI lives in a single unified module",
        additionalMessage = "Unify `core/designsystem` and `core/ui` into a single `core/ui` module.",
    ) { file -> modulesPerProduct[file.productIn(layout)].orEmpty().size <= 1 }
}

/**
 * The unified UI module depends only on the domain, itself and support modules: it draws the values or entities it is
 * given and fetches nothing from the data layer.
 */
public fun KoScope.assertUiDependsOnlyOnTheDomain(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "the UI module depends only on the domain",
        additionalMessage = "Take the data as a parameter; fetching it belongs to a feature's ViewModel.",
        checks = { it == ModuleLayer.Ui },
        allows = { it == ModuleLayer.Domain || it == ModuleLayer.Ui || it == ModuleLayer.Support },
    )
}

/** A feature depends on the domain, never on the data layer: it reaches data through a repository interface or a use case. */
public fun KoScope.assertFeaturesReachDataThroughTheDomain(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertModuleDependencies(
        layout = layout,
        testName = "features reach data through the domain",
        additionalMessage = "Depend on a use case or repository interface in the domain; the app provides the implementation.",
        checks = { it == ModuleLayer.Feature },
        allows = { it != ModuleLayer.Data },
    )
}

/**
 * The domain imports nothing from Compose, AndroidX Lifecycle or PulsePlatform.
 *
 * The centre is plain Kotlin. A use case that needs Compose can only run where Compose runs, and the reason to have a
 * domain is that it does not care.
 */
public fun KoScope.assertDomainIsFrameworkFree(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Domain }
        .assertTrue(
            testName = "the domain is framework-free",
            additionalMessage = "Move the framework code to a feature or to the shared UI.",
        ) { file -> file.imports.none { import -> frameworkPackages.any { import.name.startsWith(it) } } }
}

/**
 * The domain imports nothing from JVM or Android platform packages (`java.*`, `javax.*`, `android.*`).
 *
 * Keeping the domain in pure Kotlin ensures models and repository contracts remain portable across all multiplatform
 * targets without leaking platform-specific types such as `java.io.File`.
 */
public fun KoScope.assertDomainIsPlatformFree(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Domain }
        .assertTrue(
            testName = "the domain is platform-free",
            additionalMessage = "Avoid `java.*`, `javax.*` and `android.*` imports in the domain; use Kotlin or domain types instead.",
        ) { file -> file.imports.none { import -> platformPackages.any { import.name.startsWith(it) } } }
}

/**
 * Each file in the domain's `model` package declares at most one public top-level type and is named after it.
 *
 * Keeping one model per file makes domain entities easy to locate and avoids unrelated edits colliding in a single
 * catch-all `Models.kt`.
 */
public fun KoScope.assertDomainModelsLiveInTheirOwnFile(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Domain && it.hasPackage("..model..") }
        .assertTrue(
            testName = "domain models live in their own file",
            additionalMessage = "Keep one public top-level model per file and name the file `<Name>.kt` after it.",
        ) { file -> file.declaresSinglePublicTopLevelTypeNamedAfterFile() }
}

/**
 * Each file in the data layer's `local` package declares at most one public top-level type and is named after it.
 *
 * Keeping each local store or DataStore wrapper in its own file separates persistence concerns and keeps names
 * predictable.
 */
public fun KoScope.assertDataLocalsLiveInTheirOwnFile(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..local..") }
        .assertTrue(
            testName = "local data sources live in their own file",
            additionalMessage = "Keep one public top-level local store per file and name the file `<Name>.kt` after it.",
        ) { file -> file.declaresSinglePublicTopLevelTypeNamedAfterFile() }
}

/**
 * Each file in the data layer's `service` package declares one `*ApiService` class and is named after it.
 *
 * Grouping multiple API services into one file mixes unrelated remote endpoints together; give each `*ApiService` its
 * own `<Name>.kt` file.
 */
public fun KoScope.assertDataServicesLiveInTheirOwnFile(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..service..") }
        .assertTrue(
            testName = "ApiService classes live in their own file",
            additionalMessage = "Keep one `*ApiService` class per file and name the file `<Name>.kt` after it.",
        ) { file ->
            val services = file.classes(includeNested = false).filter { it.name.endsWith("ApiService") }
            services.size == 1 && services.single().name == file.name
        }
}

/**
 * Each non-theme, non-strings composable file in the UI module declares one public composable and is named after it.
 *
 * Putting several shared components into one file hides where each building block lives; keep one public composable per
 * file alongside its private helpers and `@Preview` functions.
 */
public fun KoScope.assertUiComponentsLiveInTheirOwnFile(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    uiViewFiles(layout).assertTrue(
        testName = "UI module components live in their own file",
        additionalMessage = "Keep one public composable per file and name the file `<Name>.kt` after it.",
    ) { file ->
        val publicViews = file.views().filter { !it.isPreview && !it.hasPrivateModifier }
        publicViews.size <= 1 && publicViews.all { it.name == file.name }
    }
}

/**
 * Every public composable in the UI module (outside `theme` and `strings`) has a matching `@Preview`.
 *
 * Shared building blocks are designed to be rendered in isolation; a `<Name>_Preview` or `<Name>_Preview_<Condition>`
 * preview keeps them inspectable and prevents regressions.
 */
public fun KoScope.assertUiComponentsHavePreviews(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    val previews = functions().filter { it.isPreview }.map { it.name }
    uiViewFiles(layout)
        .flatMap { file -> file.views() }
        .filter { !it.isPreview && !it.hasPrivateModifier }
        .assertTrue(
            testName = "UI module components have previews",
            additionalMessage = "Add a @Preview named `<Name>_Preview`, or `<Name>_Preview_<Condition>`.",
        ) { view -> previews.any { it.isPreviewNameOf(view.name) } }
}

/**
 * Theme composables (`*Theme`) and theme token types (`*Theme`, `*Colors`, `*Typography`, `*Palette`) live in the UI
 * module's `theme` package.
 *
 * Centralizing theme definitions under `core/ui/.../theme` keeps colors, typography and theme wrappers consistent
 * across all features and prevents ad-hoc styling from drifting into features or the app module.
 */
public fun KoScope.assertThemesLiveInUiThemePackage(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    val themeComposables =
        files
            .filter { it.layerIn(layout) != null }
            .flatMap { it.views() }
            .filter { !it.isPreview && !it.hasPrivateModifier && it.name.endsWith("Theme") }
    themeComposables.assertTrue(
        testName = "Theme composables live in the UI module's theme package",
        additionalMessage = "Move `*Theme` composables into the `theme` package of the unified UI module (`core/ui`).",
    ) { fn ->
        fn.containingFile.layerIn(layout) == ModuleLayer.Ui && fn.containingFile.hasPackage("..theme..")
    }

    val themeTypeFiles =
        files
            .filter { it.layerIn(layout) != null }
            .filter { file ->
                val publicTypeNames =
                    file.classes(includeNested = false).filter { !it.hasPrivateModifier }.map { it.name } +
                        file.objects(includeNested = false).filter { !it.hasPrivateModifier }.map { it.name } +
                        file.interfaces(includeNested = false).filter { !it.hasPrivateModifier }.map { it.name }
                publicTypeNames.any { name -> themeTypeSuffixes.any { name.endsWith(it) } }
            }
    themeTypeFiles.assertTrue(
        testName = "Theme token types live in the UI module's theme package",
        additionalMessage = "Move `*Theme`, `*Colors`, `*Typography` and `*Palette` types into `core/ui/.../theme`.",
    ) { file ->
        file.layerIn(layout) == ModuleLayer.Ui && file.hasPackage("..theme..")
    }
}

/**
 * String tables (`*Strings`) and string CompositionLocals (`Local*Strings`) live in the UI module's `strings` package.
 *
 * Putting `AppStrings` and locale implementations under `core/ui/.../strings` gives every feature a single predictable
 * place for localized copy instead of scattering string tables across `i18n`, features, or the domain.
 */
public fun KoScope.assertStringsLiveInUiStringsPackage(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    val stringFiles =
        files
            .filter { it.layerIn(layout) != null }
            .filter { file ->
                val hasStringsType =
                    (
                        file.classes(includeNested = false).map { it.name } +
                            file.interfaces(includeNested = false).map { it.name } +
                            file.objects(includeNested = false).map { it.name }
                    ).any { it.endsWith("Strings") }
                val hasLocalStrings =
                    file.properties(includeNested = false).any {
                        it.name.startsWith("Local") && it.name.endsWith("Strings")
                    }
                hasStringsType || hasLocalStrings
            }
    stringFiles.assertTrue(
        testName = "AppStrings definitions live in the UI module's strings package",
        additionalMessage = "Move `*Strings` types and `Local*Strings` into the `strings` package of `core/ui`.",
    ) { file ->
        file.layerIn(layout) == ModuleLayer.Ui && file.hasPackage("..strings..")
    }
}

/**
 * The app module wires startup, DI and navigation rather than declaring feature screens, sections or ViewModels.
 *
 * Keeping ViewModels, Containers, screens and sections inside `feature/<name>` prevents the app module from growing
 * into a monolith.
 */
public fun KoScope.assertAppDoesNotDeclareFeatures(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    val appFiles = files.filter { it.layerIn(layout) == ModuleLayer.App }
    val appVmAndContainerFiles = (pulseViewModels() + pulseContainers()).map { it.containingFile.path }.toSet()
    appFiles.assertTrue(
        testName = "the app module does not declare feature screens, sections or ViewModels",
        additionalMessage = "Move screens, sections, ViewModels and Containers into a `feature/<name>` module.",
    ) { file ->
        file.path !in appVmAndContainerFiles &&
            !file.name.endsWith("Screen") &&
            !file.name.endsWith("Section")
    }
}

/**
 * Every file in the domain sits in a `model`, `repository` or `usecase` package.
 *
 * The entities, the repository interfaces and the use cases are read for different reasons, so each kind has a package
 * of its own. `usecase` is there only for a project that has use cases; a domain without them uses the other two.
 */
public fun KoScope.assertDomainIsSplitIntoItsPackages(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertLayerPackages(
        layout = layout,
        layer = ModuleLayer.Domain,
        packages = domainPackages,
        testName = "the domain is split into model, repository and usecase packages",
    )
}

/**
 * Every file in the data layer sits in a `repository`, `local`, `service` or `model` package.
 *
 * `repository` holds the implementations of the domain's interfaces, `local` the local persistence stores such as
 * DataStore or SharedPreferences, `service` the remote `*ApiService` classes, and `model` the shapes those sources
 * store, which stay out of the domain. A data source only persists or transfers — it reads, writes and removes — and
 * the repository decides how a value changes.
 */
public fun KoScope.assertDataIsSplitIntoItsPackages(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    assertLayerPackages(
        layout = layout,
        layer = ModuleLayer.Data,
        packages = dataPackages,
        testName = "the data layer is split into repository, local, service and model packages",
    )
}

/**
 * Files in the data layer's `local` package do not import HTTP clients.
 *
 * `local` is for on-device storage such as DataStore or SharedPreferences; remote HTTP calls belong in `service`.
 */
public fun KoScope.assertDataLocalDoesNotUseHttpClients(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..local..") }
        .assertTrue(
            testName = "local data sources do not import HTTP clients",
            additionalMessage = "Move HTTP communication into a `*ApiService` class under the `service` package.",
        ) { file -> file.imports.none { import -> httpClientPackages.any { import.name.startsWith(it) } } }
}

/**
 * Files in the data layer's `local` package do not use `java.util.Properties`.
 *
 * Mixing `java.util.Properties` with DataStore splits local persistence across two incompatible mechanisms and ties
 * storage to the JVM. Use DataStore consistently for local preferences and caches.
 */
public fun KoScope.assertDataLocalDoesNotUseJavaProperties(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..local..") }
        .assertTrue(
            testName = "local data sources do not use java.util.Properties",
            additionalMessage = "Use DataStore instead of `java.util.Properties` for local persistence.",
        ) { file -> file.imports.none { it.name == "java.util.Properties" || it.name == "java.util.*" } }
}

/**
 * Every file in the data layer's `service` package declares an `*ApiService` class.
 *
 * Keeping remote API clients in `service` with a consistent `*ApiService` suffix separates transport concerns from
 * repository orchestration and local persistence.
 */
public fun KoScope.assertDataServicesAreApiServices(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..service..") }
        .assertTrue(
            testName = "service files in the data layer declare an ApiService",
            additionalMessage = "Name remote service classes `*ApiService` under the `service` package.",
        ) { file -> file.classes().any { it.name.endsWith("ApiService") } }
}

/**
 * `*ApiService` classes receive their Ktor `HttpClient` through constructor injection rather than constructing one.
 *
 * Creating a new `HttpClient(...)` inside each service duplicates connection pools, bypasses shared timeouts and
 * logging configuration, and leaks resources when the app closes. Provide a shared `HttpClient` from DI instead.
 */
public fun KoScope.assertApiServicesInjectHttpClient(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Data && it.hasPackage("..service..") }
        .assertTrue(
            testName = "ApiService classes inject HttpClient rather than constructing it",
            additionalMessage = "Inject a shared `HttpClient` from DI instead of calling `HttpClient(...)` inside the service.",
        ) { file -> !file.text.contains("HttpClient(") }
}

/**
 * Every file in the unified UI module sits in a package named after the kind of building block it holds — `theme`,
 * `strings`, `button`, `card` — not at the module's root or under a catch-all such as `component`.
 */
public fun KoScope.assertUiIsSplitByKind(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid) {
    files
        .filter { it.layerIn(layout) == ModuleLayer.Ui }
        .assertTrue(
            testName = "the UI module is split into a package per kind",
            additionalMessage = "Move the file into a package named after what it is, such as `theme`, `strings`, `button` or `card`.",
        ) { file ->
            val kinds = file.packagesBelowModuleRoot()
            kinds.isNotEmpty() && kinds.none { it in catchAllPackages }
        }
}

/**
 * The module a file belongs to under [layout], as the part of its directory a pattern matched — `core/data` or
 * `feature/counter` — or null when no layer claims it.
 */
public fun KoFileDeclaration.pulseModule(layout: PulseModuleLayout = PulseModuleLayout.NowInAndroid): String? =
    layout.moduleOf(moduleDirectory)

internal enum class ModuleLayer { App, Feature, Domain, Data, Ui, Support }

/** A module as the layout reads it: its name, its layer, and the product it belongs to, if any. */
private data class LaidOutModule(
    val name: String,
    val layer: ModuleLayer,
    val product: ModuleProduct?,
)

private fun KoScope.uiViewFiles(layout: PulseModuleLayout): List<KoFileDeclaration> =
    viewFiles().filter { file ->
        file.layerIn(layout) == ModuleLayer.Ui &&
            !file.hasPackage("..theme..") &&
            !file.hasPackage("..strings..")
    }

private fun KoFileDeclaration.declaresSinglePublicTopLevelTypeNamedAfterFile(): Boolean {
    val publicNames =
        classes(includeNested = false).filter { !it.hasPrivateModifier && !it.hasInternalModifier }.map { it.name } +
            interfaces(includeNested = false).filter { !it.hasPrivateModifier && !it.hasInternalModifier }.map { it.name } +
            objects(includeNested = false).filter { !it.hasPrivateModifier && !it.hasInternalModifier }.map { it.name }
    return publicNames.size <= 1 && publicNames.all { it == name }
}

private val platformPackages = listOf("java.", "javax.", "android.")

private val themeTypeSuffixes = listOf("Theme", "Colors", "Typography", "Palette")

private val domainPackages = listOf("model", "repository", "usecase")

private val dataPackages = listOf("repository", "local", "service", "model")

/** Package names that say a declaration is a building block, which everything in a design system is, and not which. */
private val catchAllPackages = listOf("component", "components", "widget", "widgets", "composable", "composables", "common")

/**
 * The packages below the one named after the module's directory, so `button` for `counter.core.designsystem.button` in
 * `core/designsystem`. When no package is named after the directory, every package counts.
 */
private fun KoFileDeclaration.packagesBelowModuleRoot(): List<String> {
    val packages = packagee?.name?.split('.').orEmpty()
    val root = moduleDirectory.substringAfterLast('/').filter { it.isLetterOrDigit() }.lowercase()
    return packages.drop(packages.indexOfLast { it.lowercase() == root } + 1)
}

private fun KoScope.assertLayerPackages(
    layout: PulseModuleLayout,
    layer: ModuleLayer,
    packages: List<String>,
    testName: String,
) {
    files
        .filter { it.layerIn(layout) == layer }
        .assertTrue(
            testName = testName,
            additionalMessage = "Move the file into a package named ${packages.joinToString { "`$it`" }}.",
        ) { file ->
            file.packagee
                ?.name
                ?.split('.')
                .orEmpty()
                .any { it in packages }
        }
}

private fun KoScope.assertModuleDependencies(
    layout: PulseModuleLayout,
    testName: String,
    additionalMessage: String,
    checks: (ModuleLayer) -> Boolean,
    allows: (ModuleLayer) -> Boolean,
) {
    assertModuleDependencies(
        layout = layout,
        testName = testName,
        additionalMessage = additionalMessage,
        checks = { checks(it.layer) },
        allows = { _, to -> allows(to.layer) },
    )
}

@JvmName("assertLaidOutModuleDependencies")
private fun KoScope.assertModuleDependencies(
    layout: PulseModuleLayout,
    testName: String,
    additionalMessage: String,
    checks: (LaidOutModule) -> Boolean,
    allows: (from: LaidOutModule, to: LaidOutModule) -> Boolean,
) {
    val packages = packageIndex(layout)
    files
        .mapNotNull { file -> file.laidOutIn(layout)?.let { file to it } }
        .filter { (_, module) -> checks(module) }
        .map { (file, _) -> file }
        .assertTrue(testName = testName, additionalMessage = additionalMessage) { file ->
            val own = file.laidOutIn(layout) ?: return@assertTrue true
            file.moduleDependencies(packages, own = own.name).all { allows(own, it) }
        }
}

/** Every package in the scope, mapped to the module that declares it. */
private fun KoScope.packageIndex(layout: PulseModuleLayout): Map<String, LaidOutModule> =
    files
        .mapNotNull { file ->
            val module = file.laidOutIn(layout) ?: return@mapNotNull null
            file.packagee?.name?.let { it to module }
        }.toMap()

/** The other modules this file imports from, found by the longest package that prefixes each import. */
private fun KoFileDeclaration.moduleDependencies(
    packages: Map<String, LaidOutModule>,
    own: String,
): Set<LaidOutModule> =
    imports
        .mapNotNull { import ->
            generateSequence(import.name) { it.substringBeforeLast('.', "").ifEmpty { null } }
                .firstNotNullOfOrNull(packages::get)
        }.filter { it.name != own }
        .toSet()

private fun KoFileDeclaration.laidOutIn(layout: PulseModuleLayout): LaidOutModule? {
    val name = pulseModule(layout) ?: return null
    val layer = layerIn(layout) ?: return null
    return LaidOutModule(name, layer, productIn(layout))
}

/** The layer is read from the directory, so it holds even for a feature named after a trimmed `api` or `impl`. */
internal fun KoFileDeclaration.layerIn(layout: PulseModuleLayout): ModuleLayer? = layout.layerOf(moduleDirectory)

/** The product whose directory the module sits under, or null for a module both products share. */
internal fun KoFileDeclaration.productIn(layout: PulseModuleLayout): ModuleProduct? = layout.productOf(moduleDirectory)

/** The directory above the last `src`, where Gradle keeps a module's sources. */
private val KoFileDeclaration.moduleDirectory: String
    get() = path.replace('\\', '/').substringBeforeLast("/src/")

private val frameworkPackages =
    listOf(
        "androidx.compose.",
        "androidx.lifecycle.",
        "jp.kaleidot725.pulse.mvi.",
        "jp.kaleidot725.pulse.navigation.",
        "jp.kaleidot725.pulse.architecture.",
    )
