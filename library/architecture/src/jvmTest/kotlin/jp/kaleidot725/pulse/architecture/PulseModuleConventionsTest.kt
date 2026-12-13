package jp.kaleidot725.pulse.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.core.exception.KoAssertionFailedException
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * The module assertions this artifact publishes, run over a counter app split into modules and over the same app with
 * one dependency added that breaks each rule.
 */
class PulseModuleConventionsTest {
    /**
     * Every module the layout names is present, so the pass cannot come from a path the layout failed to recognise.
     */
    @Test
    fun `passes on an app that follows the conventions`() {
        assertEquals(
            setOf(
                "app",
                "feature/counter",
                "feature/settings",
                "feature/history",
                "core/common",
                "core/domain",
                "core/data",
                "core/ui",
            ),
            conforming.files.mapNotNull { it.pulseModule() }.toSet(),
        )

        conforming.assertPulseModuleConventions()
    }

    /**
     * The demo is split the way the default layout expects — an app, a feature, and a domain, data and design system
     * under `core` — so the rules are known to hold on a real build, not only on fixtures. The layout matches the end of
     * each directory, which is why the `demo` above them does not get in the way.
     */
    @Test
    fun `passes on the demo application`() {
        val demo = Konsist.scopeFromDirectory("demo")

        assertEquals(
            setOf("app", "feature/count", "core/domain", "core/data", "core/designsystem"),
            demo.files.mapNotNull { it.pulseModule() }.toSet(),
        )
        demo.assertPulseModuleConventions()
    }

    /**
     * `feature/history/api` and `feature/history/impl` are one feature, so the implementation may use its own API without
     * counting as one feature depending on another.
     */
    @Test
    fun `reads an api and impl split as one feature`() {
        val modules = conforming.files.filter { it.name in setOf("HistoryRoute", "HistoryScreen") }.map { it.pulseModule() }

        assertEquals(listOf("feature/history", "feature/history"), modules)
        conforming.assertFeaturesDoNotDependOnEachOther()
    }

    /**
     * A project with names of its own is not recognised under the default names, and so is not checked at all — which
     * is why the names can be replaced.
     */
    @Test
    fun `leaves a project with other module names alone under the default layout`() {
        assertEquals(emptySet(), custom.files.mapNotNull { it.pulseModule() }.toSet())
    }

    /** The same rules hold under a layout that maps each layer to the project's own names. */
    @Test
    fun `checks a project with its own module names under a custom layout`() {
        assertEquals(
            setOf("desktop", "features/catalog", "shared/domain", "shared/data"),
            custom.files.mapNotNull { it.pulseModule(shopLayout) }.toSet(),
        )

        custom.assertPulseModuleConventions(shopLayout)
    }

    /** A violation is found under the custom names exactly as it is under the default ones. */
    @Test
    fun `reports a violation under a custom layout`() {
        val violating = custom + Konsist.scopeFromDirectory(fixture("custom-violating"))

        assertReports("DomainKnowsTheTable", violating) { assertDomainDependsOnNothing(shopLayout) }
    }

    /** A core module that reaches into the app can no longer be built without the whole application. */
    @Test
    fun `reports a module that depends on the app`() {
        assertReports("CommonKnowsTheApp") { assertNothingDependsOnTheApp() }
    }

    /** A feature that reaches into another cannot be built, tested or removed on its own. */
    @Test
    fun `reports a feature that depends on another feature`() {
        assertReports("CounterOpensSettings") { assertFeaturesDoNotDependOnEachOther() }
    }

    /** A core module that knows a feature turns the direction of the whole graph around. */
    @Test
    fun `reports a core module that depends on a feature`() {
        assertReports("CommonKnowsAFeature") { assertCoreDoesNotDependOnFeatures() }
    }

    /** A domain that imports the data layer cannot test a use case without the storage behind it. */
    @Test
    fun `reports a domain that depends on the data layer`() {
        assertReports("DomainKnowsTheData") { assertDomainDependsOnNothing() }
    }

    /** A data layer that draws UI ties the data to one way of showing it. */
    @Test
    fun `reports a data layer that depends on the UI`() {
        assertReports("DataKnowsTheUi") { assertDataDependsOnlyOnTheDomain() }
    }

    /** Splitting shared UI across both `core/designsystem` and `core/ui` is rejected in favor of a single UI module. */
    @Test
    fun `reports split designsystem and ui modules`() {
        assertReports("CatchAllChip") { assertSingleUiModule() }
    }

    /** UI that holds a repository fetches its own data, which every feature using it then inherits. */
    @Test
    fun `reports UI that depends on the data layer`() {
        assertReports("UiKnowsTheData") { assertUiDependsOnlyOnTheDomain() }
    }

    /** The unified UI module may depend on the domain (e.g. `CounterCard` drawing `Counter`). */
    @Test
    fun `lets the UI module depend on the domain`() {
        conforming.assertUiDependsOnlyOnTheDomain()
    }

    /** An entity left at the root of the domain is mixed in with the repository interfaces and the use cases. */
    @Test
    fun `reports a domain file outside the model, repository and usecase packages`() {
        assertReports("UnsortedEntity") { assertDomainIsSplitIntoItsPackages() }
    }

    /** A class left at the root of the data layer cannot be told apart from a repository or a data source. */
    @Test
    fun `reports a data file outside the repository, local, service and model packages`() {
        assertReports("UnsortedCache") { assertDataIsSplitIntoItsPackages() }
    }

    /** Local data sources persist to the device; importing an HTTP client there mixes remote transport into local storage. */
    @Test
    fun `reports a local data source that imports an HTTP client`() {
        assertReports("HttpLocalSource") { assertDataLocalDoesNotUseHttpClients() }
    }

    /** Mixing `java.util.Properties` with DataStore splits local persistence across two mechanisms. */
    @Test
    fun `reports a local data source that uses java util Properties`() {
        assertReports("PropertiesLocalSource") { assertDataLocalDoesNotUseJavaProperties() }
    }

    /** Every file under the data layer's `service` package exposes an `*ApiService` so remote clients are easy to find. */
    @Test
    fun `reports a service file in the data layer that does not declare an ApiService`() {
        assertReports("MisnamedClient") { assertDataServicesAreApiServices() }
    }

    /** Constructing `HttpClient(...)` inside an `*ApiService` duplicates pools and bypasses shared DI lifecycle. */
    @Test
    fun `reports an ApiService that constructs HttpClient instead of injecting it`() {
        assertReports("SelfConstructingApiService") { assertApiServicesInjectHttpClient() }
    }

    /** `java.net.http` is JVM-only; remote services use Ktor so HTTP handling stays consistent across targets. */
    @Test
    fun `reports a file that imports java net http`() {
        assertReports("JavaHttpApiService") { assertHttpClientsUseKtor() }
    }

    /**
     * A `component` package in the UI module holds every building block it has, so it says nothing about which one
     * a reader is looking for; [assertUiIsSplitByKind] asks for a package named after the kind instead.
     */
    @Test
    fun `reports a UI module file in a catch-all component package`() {
        assertReports("CatchAllChip") { assertUiIsSplitByKind() }
    }

    /** A building block left at the root of the UI module is not sorted into any kind. */
    @Test
    fun `reports a UI module file at the root of the module`() {
        assertReports("UnsortedDivider") { assertUiIsSplitByKind() }
    }

    /** A feature that holds a repository implementation skips the use cases, and the domain rules with them. */
    @Test
    fun `reports a feature that reaches the data layer`() {
        assertReports("SettingsReadsTheData") { assertFeaturesReachDataThroughTheDomain() }
    }

    /** An entity annotated for Compose can only be used where Compose runs. */
    @Test
    fun `reports a domain that imports Compose`() {
        assertReports("ComposeCounter") { assertDomainIsFrameworkFree() }
    }

    /** Importing `java.io.File` or other platform packages in the domain ties models and contracts to one target. */
    @Test
    fun `reports a domain that imports platform packages`() {
        assertReports("JavaFileModel") { assertDomainIsPlatformFree() }
    }

    /** Grouping several models into one file hides where each domain entity lives. */
    @Test
    fun `reports a domain model file that declares multiple public types`() {
        assertReports("BundledModels") { assertDomainModelsLiveInTheirOwnFile() }
    }

    /** Grouping several local stores into one file mixes unrelated persistence boundaries together. */
    @Test
    fun `reports a local data source file that declares multiple public types`() {
        assertReports("BundledLocals") { assertDataLocalsLiveInTheirOwnFile() }
    }

    /** Grouping several `*ApiService` classes into one file mixes unrelated remote endpoints together. */
    @Test
    fun `reports a service file that declares multiple ApiService classes`() {
        assertReports("BundledApiServices") { assertDataServicesLiveInTheirOwnFile() }
    }

    /** Shared UI components belong in their own file so each building block is easy to locate. */
    @Test
    fun `reports a UI module file with multiple public composables`() {
        assertReports("BundledBadges") { assertUiComponentsLiveInTheirOwnFile() }
    }

    /** Shared UI components need a `@Preview` so they can be inspected in isolation. */
    @Test
    fun `reports a UI module component without a matching preview`() {
        assertReports("UnpreviewedBanner") { assertUiComponentsHavePreviews() }
    }

    /** Themes and theme token types belong in the unified UI module's `theme` package. */
    @Test
    fun `reports a Theme declared outside the UI module's theme package`() {
        assertReports("MisplacedTheme") { assertThemesLiveInUiThemePackage() }
    }

    /** AppStrings tables belong in the unified UI module's `strings` package. */
    @Test
    fun `reports a Strings table declared outside the UI module's strings package`() {
        assertReports("MisplacedStrings") { assertStringsLiveInUiStringsPackage() }
    }

    /** Screens and ViewModels belong in `feature/<name>` rather than growing inside the `app` module. */
    @Test
    fun `reports a screen declared inside the app module`() {
        assertReports("AppSettingsScreen") { assertAppDoesNotDeclareFeatures() }
    }

    private fun assertReports(
        name: String,
        scope: KoScope = violating,
        assertion: KoScope.() -> Unit,
    ) {
        val failure = assertFailsWith<KoAssertionFailedException> { scope.assertion() }
        val message = failure.message ?: ""
        check(message.contains(name)) { "Expected the failure to name $name, but it said: $message" }
    }

    private fun fixture(path: String) = "library/architecture/src/jvmTest/resources/fixture/modules/$path"

    private val conforming get() = Konsist.scopeFromDirectory(fixture("conforming"))

    private val violating get() = conforming + Konsist.scopeFromDirectory(fixture("violating"))

    private val custom get() = Konsist.scopeFromDirectory(fixture("custom"))

    private val shopLayout =
        PulseModuleLayout(
            app = listOf("desktop"),
            features = listOf("features/*"),
            domain = listOf("shared/domain"),
            data = listOf("shared/data"),
            ui = listOf("shared/widget"),
            support = listOf("shared/*"),
        )
}
