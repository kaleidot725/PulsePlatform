<p align="center">
  <img src="docs/public/logo.svg" width="96" alt="PulsePlatform" />
</p>

# PulsePlatform

[![Kotlin](https://img.shields.io/badge/kotlin-2.3.10-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.10.1-blue)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![](https://jitpack.io/v/kaleidot725/PulsePlatform.svg)](https://jitpack.io/#kaleidot725/PulsePlatform)

PulsePlatform is an executable architecture rule set and Kotlin MVI library for building desktop (JVM) and mobile (Android and iOS) apps with Compose Multiplatform.

- **Architecture rules (`architecture`)** — [Konsist](https://docs.konsist.lemonappdev.com/) assertions that run in your unit tests to validate feature structure, state/message types, repository APIs, Clean Architecture module dependencies, Koin wiring, and string resources. Every violation fails with the exact file and fix instructions, allowing both developers and AI agents to resolve issues like compiler errors.
- **MVI & Navigation libraries (`mvi-*`, `navigation-*`)** — Lightweight MVI building blocks (`PulseViewModel`, `PulseContainer`, `PulseContent`, `PulseHost`) and optional Navigation 3 helpers designed around those conventions.

Read [What is PulsePlatform?](https://kaleidot725.github.io/PulsePlatform/guide/) for a full overview.

![demo](docs/demo.png)

## Artifacts

PulsePlatform treats desktop and mobile as separate UI products that share `core` modules (`domain`, `data`, `designsystem`, `ui`):

- **Desktop (`mvi-desktop`)** — Multi-pane windows composed of a **Host**, **Contents** (each bound to its own `PulseViewModel`), and a `PulseContainer` for Broadcast, Unicast, and Refresh.
- **Mobile (`mvi-mobile`)** — Single-screen navigation with one **Screen** bound to one `PulseViewModel` per feature.
- **Shared UI model** — Pure, previewable **Sections** and **Components** that take only plain data and callbacks.

| Artifact | Purpose | Platforms |
|---|---|---|
| `architecture` | Konsist architecture assertions | Runs on JVM; inspects desktop and mobile sources |
| `mvi-desktop` | `PulseViewModel`, `PulseContainer`, `PulseHost`, `PulseContent`, and 5 marker interfaces | Desktop (JVM) |
| `mvi-mobile` | `PulseViewModel`, `PulseContent`, and 3 marker interfaces | Android, iOS |
| `navigation-desktop` | Navigation 3 integration (`rememberPulseViewModel`, `rememberPulseContainer`, `rememberPulseNavEntryDecorators`) | Desktop (JVM) |
| `navigation-mobile` | Navigation 3 integration (`rememberPulseViewModel`, `rememberPulseNavEntryDecorators`) | Android, iOS |

## Installation

Add JitPack to `settings.gradle.kts`, then add the artifacts for your target platform. Replace `<version>` with a tag from [Releases](https://github.com/kaleidot725/PulsePlatform/releases).

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}

// build.gradle.kts (Desktop)
dependencies {
    implementation("com.github.kaleidot725.PulsePlatform:mvi-desktop:<version>")
    implementation("com.github.kaleidot725.PulsePlatform:navigation-desktop:<version>")
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}

// build.gradle.kts (Mobile — Compose Multiplatform)
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.kaleidot725.PulsePlatform:mvi-mobile:<version>")
            implementation("com.github.kaleidot725.PulsePlatform:navigation-mobile:<version>")
        }
    }
}

dependencies {
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## Requirements

| Requirement | Version |
|---|---|
| Java | 17+ |
| Kotlin | 2.0+ |
| Compose Multiplatform | 1.6+ |
| Android | `minSdk` 26 |

## Architecture rules

Run the rules from a single unit test. Use `assertPulseMviConventions()` on desktop, `assertPulseMobileConventions()` on mobile, or `PulseModuleLayout.DesktopAndMobile` with `assertPulseProductConventions()` for multi-product projects (see [Desktop and mobile](https://kaleidot725.github.io/PulsePlatform/guide/rules/modules#desktop-and-mobile)). Reference this test in `AGENTS.md` or `CLAUDE.md` so AI agents verify their changes automatically (see [Building with AI agents](https://kaleidot725.github.io/PulsePlatform/guide/ai-agents)).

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

## Quick example

On mobile, a Screen binds its `PulseViewModel` with `PulseContent` and delegates rendering to a pure Section. On desktop, each Content does the same under a Host. See the [Desktop quick start](https://kaleidot725.github.io/PulsePlatform/guide/getting-started) and [Mobile quick start](https://kaleidot725.github.io/PulsePlatform/guide/getting-started-mobile) for complete walkthroughs.

```kotlin
class CounterViewModel : PulseViewModel<CounterState, CounterAction, CounterEvent>(
    initialUiState = CounterState(),
) {
    override fun onAction(uiAction: CounterAction) {
        when (uiAction) {
            CounterAction.Increment -> update { copy(count = count + 1) }
        }
    }
}

// counter/CounterScreen.kt
@Composable
fun CounterScreen() {
    val viewModel = viewModel { CounterViewModel() }
    PulseContent(viewModel = viewModel) { state, onAction ->
        CounterSection(count = state.count, onIncrement = { onAction(CounterAction.Increment) })
    }
}
```

## Documentation

Full documentation is available at **[kaleidot725.github.io/PulsePlatform](https://kaleidot725.github.io/PulsePlatform/)** (English and Japanese).

| Topic | Page |
|---|---|
| Overview | [What is PulsePlatform?](https://kaleidot725.github.io/PulsePlatform/guide/) |
| Rules | [Rules](https://kaleidot725.github.io/PulsePlatform/guide/rules/) |
| AI agents | [Building with AI agents](https://kaleidot725.github.io/PulsePlatform/guide/ai-agents) |
| Desktop | [Host and Container](https://kaleidot725.github.io/PulsePlatform/guide/container) |
| Mobile | [Mobile screens](https://kaleidot725.github.io/PulsePlatform/guide/mobile) |
| Navigation | [Navigation 3](https://kaleidot725.github.io/PulsePlatform/guide/navigation3) |

## Demo

The `demo/` directory contains a multi-module Compose Desktop app that conforms to all PulsePlatform architecture rules. Four grid areas share a single `PulseContainer`, and tapping an area broadcasts updates to its neighbors while persisting counts with DataStore.

| Module | Contents |
|---|---|
| `demo/app` | Desktop window, Navigation 3 back stack, and all Koin modules |
| `demo/feature/count` | Host, Content, Section, Components, ViewModel, and English/Japanese string resources |
| `demo/core/domain` | Entities and neighbor rules (`model`), repository interface (`repository`), and use case (`usecase`) |
| `demo/core/data` | DataStore-backed repository (`repository`) and local data source (`local`) |
| `demo/core/designsystem` | Theme, cards, and buttons organized into one package per kind |

```bash
./gradlew :demo:app:run
```

## License

```text
Copyright 2026 kaleidot725

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
