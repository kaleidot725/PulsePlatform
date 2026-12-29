# API Overview

PulsePlatform organizes its public API into three packages:

- `jp.kaleidot725.pulse.architecture` (`architecture`) — Konsist architecture assertions and queries
- `jp.kaleidot725.pulse.mvi` (`mvi-desktop`, `mvi-mobile`) — MVI base classes, composables, and marker interfaces
- `jp.kaleidot725.pulse.navigation` (`navigation-desktop`, `navigation-mobile`) — Optional Navigation 3 integration

## Rules

All assertions and queries in the [Rules API](/api/rules) run on the JVM and inspect both desktop and mobile Kotlin sources.

| Assertion | Description |
|---|---|
| [`assertPulseMviConventions`](/api/rules#assertpulsemviconventions) | Runs all twelve desktop MVI and UI structure checks in order |
| [`assertStatesAreDataTypes`](/api/rules#assertstatesaredatatypes) | Requires `PulseState` implementations to be `data class` or `data object` |
| [`assertMessagesAreSealedOrDataTypes`](/api/rules#assertmessagesaresealedordatatypes) | Requires messages to be `sealed class` with `data` cases, or a single `data` type |
| [`assertStatesAndMessagesLiveInContracts`](/api/rules#assertstatesandmessagesliveincontracts) | Requires states and messages to live in `…Contracts.kt` beside their ViewModel or Container |
| [`assertViewModelsAndContainersAreNamedAfterTheirBase`](/api/rules#assertviewmodelsandcontainersarenamedaftertheirbase) | Requires `…ViewModel` and `…Container` naming |
| [`assertViewModelsHoldTheirDataInTheirState`](/api/rules#assertviewmodelsholdtheirdataintheirstate) | Disallows `var` properties on ViewModels and Containers |
| [`assertViewModelsLiveInContents`](/api/rules#assertviewmodelsliveincontents) | Requires desktop ViewModels to live under `content` |
| [`assertContainersLiveAtTheFeatureRoot`](/api/rules#assertcontainersliveatthefeatureroot) | Requires Containers to live at the feature root |
| [`assertHostsComposeContents`](/api/rules#asserthostscomposecontents) | Requires feature root composables to be named `…Host` and not call `PulseContent` |
| [`assertFeaturePackagesHaveARole`](/api/rules#assertfeaturepackageshavearole) | Restricts desktop feature subpackages to `content`, `section`, and `component` |
| [`assertContentsBindAViewModel`](/api/rules#assertcontentsbindaviewmodel) | Requires composables under `content` to call `PulseContent` |
| [`assertSectionsAndComponentsArePure`](/api/rules#assertsectionsandcomponentsarepure) | Ensures sections and components take only data and callbacks |
| [`assertSectionsAndComponentsHavePreviews`](/api/rules#assertsectionsandcomponentshavepreviews) | Requires every public section and component to have a `<Name>_Preview` |
| [`assertPulseMobileConventions`](/api/rules#assertpulsemobileconventions) | Runs all mobile MVI and UI structure checks in order |
| [`assertMobileFeaturesHaveOneViewModel`](/api/rules#assertmobilefeatureshaveoneviewmodel) | Requires one ViewModel at the root of each mobile feature |
| [`assertScreensBindTheirViewModel`](/api/rules#assertscreensbindtheirviewmodel) | Requires mobile root composables to be named `…Screen` and call `PulseContent` |
| [`assertMobileFeaturePackagesHaveARole`](/api/rules#assertmobilefeaturepackageshavearole) | Restricts mobile feature subpackages to `section` and `component` |
| [`assertPulseProductConventions`](/api/rules#assertpulseproductconventions) | Runs desktop UI rules on `desktop/` features and mobile UI rules on `mobile/` features |
| [`assertPulseDomainConventions`](/api/rules#assertpulsedomainconventions) | Checks repository return types (`Flow`, `StateFlow`, `Result<V, E>`) and use cases |
| [`assertPulseModuleConventions`](/api/rules#assertpulsemoduleconventions) | Enforces Clean Architecture module dependency directions, layer packages, and product isolation |
| [`assertPulseKoinConventions`](/api/rules#assertpulsekoinconventions) | Requires Koin modules to be declared only in the `app` layer |
| [`assertPulseResourceConventions`](/api/rules#assertpulseresourceconventions) | Disallows display strings in `domain` and hardcoded text literals in composables |
| [`PulseModuleLayout`](/api/rules#pulsemodulelayout) | Maps module directory patterns to layers and products |

## Library

Available in both `mvi-desktop` and `mvi-mobile`. On mobile, `PulseViewModel` takes three type parameters instead of five.

| Declaration | Description |
|---|---|
| [`PulseViewModel`](/api/pulse-viewmodel) | Abstract base class holding UI state, handling actions, and emitting events |
| [`PulseContent`](/api/composables#pulsecontent) | Composable that observes a ViewModel and exposes state and action dispatch |
| [`PulseState`](/api/interfaces#pulsestate) | Marker interface for UI state |
| [`PulseAction`](/api/interfaces#pulseaction) | Marker interface for user actions |
| [`PulseEvent`](/api/interfaces#pulseevent) | Marker interface for one-time UI events |

## Desktop

Available in `mvi-desktop` only.

| Declaration | Description |
|---|---|
| [`PulseContainer`](/api/pulse-container) | Coordinates multiple ViewModels via broadcast, unicast, and refresh |
| [`PulseHost`](/api/composables#pulsehost) | Scopes a Container to a Compose subtree and exposes `onRefresh` / `onBroadcast` |
| [`PulseBroadcast`](/api/interfaces#pulsebroadcast) | Marker interface for Container-to-ViewModel broadcast messages |
| [`PulseUnicast`](/api/interfaces#pulseunicast) | Marker interface for ViewModel-to-Container unicast messages |

## Extension

Optional Navigation 3 helpers in `navigation-desktop` and `navigation-mobile`. `rememberPulseContainer` is available in `navigation-desktop` only.

| Declaration | Description |
|---|---|
| [`rememberPulseViewModel`](/api/navigation3#rememberpulseviewmodel) | Creates or retrieves a `PulseViewModel` scoped to the current `ViewModelStoreOwner` |
| [`rememberPulseNavEntryDecorators`](/api/navigation3#rememberpulsenaventrydecorators) | Returns `NavDisplay` entry decorators for saveable state and per-entry ViewModel scoping |
| [`rememberPulseContainer`](/api/navigation3#rememberpulsecontainer) | Creates or retrieves a `PulseContainer` scoped to the current `ViewModelStoreOwner` (desktop only) |
