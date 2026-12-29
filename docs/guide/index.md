# What is PulsePlatform?

PulsePlatform is an architecture rule set and Kotlin MVI library for building desktop (JVM) and mobile (Android and iOS) apps with Compose Multiplatform. It is designed to help both developers and AI agents write consistent, maintainable UI code as a project grows.

It consists of two parts:

1. **Architecture rules (`architecture`)** — [Konsist](https://docs.konsist.lemonappdev.com/) assertions that run in your unit test suite and fail with actionable error messages when code drifts from the conventions.
2. **MVI & Navigation libraries (`mvi-*`, `navigation-*`)** — Lightweight building blocks (`PulseViewModel`, `PulseContainer`, `PulseContent`, `PulseHost`, and Navigation 3 helpers) tailored to those conventions.

## From an idea to an app

Describe the feature you want, let an AI agent implement it using the library, and run your architecture test. If a file is placed in the wrong package, a state class is mutable, or a string is hardcoded, the test fails and tells the agent what to fix. By the time you review the pull request, the code already matches your project's architecture.

See [Building with AI agents](/guide/ai-agents) for a step-by-step setup.

## Why rules first

AI agents can quickly produce UI code that compiles and runs, but they tend to drift on architecture over time—binding a ViewModel directly inside a reusable component, storing mutable `var` fields outside UI state, or hardcoding display strings in the domain layer.

Guidelines written only in prompts or style docs are easily overlooked. Turning those guidelines into unit tests makes them enforceable: every violation fails the build, names the offending file, and explains how to fix it.

The library complements the rules by making the compliant structure the path of least resistance: one binding point per ViewModel (`PulseContent`), immutable state updates, and pure, previewable composables.

## What the rules cover

| Area | What is checked |
|---|---|
| [UI structure](/guide/rules/ui) | Feature package layout, ViewModel binding, state/message types, and `@Preview` naming |
| [Domain and data](/guide/rules/domain) | Repository return types (`Flow`, `StateFlow`, `Result<V, E>`) and use case conventions |
| [Modules and Koin](/guide/rules/modules) | Clean Architecture module dependency directions, package structure, desktop/mobile separation, and Koin module placement |
| [Text](/guide/rules/text) | Ensuring user-facing text comes from string resources and keeping the domain layer free of display strings |

## Desktop and mobile

Desktop windows and mobile screens have different interaction patterns. PulsePlatform treats them as separate UI products that share `core` modules (`domain`, `data`, `designsystem`, `ui`) rather than sharing screens. Multi-product projects organize them under `desktop/` and `mobile/` (see [Desktop and mobile](/guide/rules/modules#desktop-and-mobile)).

Both platforms share the same MVI core (`PulseViewModel` and `PulseContent`), differing only in how ViewModels are composed:

- **Desktop (`mvi-desktop`)** — A window can display multiple panes (sidebar, editor, inspector) at once. Each pane is a **content** with its own `PulseViewModel`. A **host** arranges those contents, and a `PulseContainer` coordinates them via Broadcast, Unicast, and Refresh.
- **Mobile (`mvi-mobile`)** — A phone displays one screen at a time. Each feature is a single **screen** bound to a single `PulseViewModel`, with no `PulseContainer`.

| | Desktop | Mobile |
|---|---|---|
| Artifact | `mvi-desktop` | `mvi-mobile` |
| Targets | JVM (Compose Desktop) | Android, iOS (Compose Multiplatform) |
| Feature layout | Host, Contents, and Container | One Screen and one ViewModel |
| ViewModel binding | Each Content | Screen |
| Cross-ViewModel messaging | Broadcast and Unicast via `PulseContainer` | None |
| Architecture rules | `assertPulseMviConventions()` | `assertPulseMobileConventions()` |

```text
Desktop                                  Mobile
counter/                                 counter/
├── CounterHost.kt                       ├── CounterScreen.kt
├── CounterContainer.kt                  ├── CounterViewModel.kt
├── CounterContracts.kt                  ├── CounterContracts.kt
├── content/                             ├── section/
│   └── total/                           └── component/
│       ├── TotalContent.kt
│       ├── TotalViewModel.kt
│       ├── TotalContracts.kt
│       └── section/
├── section/
└── component/
```

## Artifacts

PulsePlatform is published on JitPack as five artifacts:

| Artifact | Purpose | Platforms |
|---|---|---|
| `architecture` | Konsist architecture assertions | Runs on JVM; inspects desktop and mobile sources |
| `mvi-desktop` | `PulseViewModel`, `PulseContainer`, `PulseHost`, `PulseContent`, and 5 marker interfaces | Desktop (JVM) |
| `mvi-mobile` | `PulseViewModel`, `PulseContent`, and 3 marker interfaces | Android, iOS |
| `navigation-desktop` | Navigation 3 integration (`rememberPulseViewModel`, `rememberPulseContainer`, `rememberPulseNavEntryDecorators`) | Desktop (JVM) |
| `navigation-mobile` | Navigation 3 integration (`rememberPulseViewModel`, `rememberPulseNavEntryDecorators`) | Android, iOS |

## Installation

Add the JitPack repository to `settings.gradle.kts`, then add the artifacts for your target platform in `build.gradle.kts`. Replace `<version>` with a release tag from [GitHub Releases](https://github.com/kaleidot725/PulsePlatform/releases).

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

```kotlin
// build.gradle.kts (Desktop)
dependencies {
    implementation("com.github.kaleidot725.PulsePlatform:mvi-desktop:<version>")
    implementation("com.github.kaleidot725.PulsePlatform:navigation-desktop:<version>")
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

```kotlin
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
    // Architecture rules run in Android JVM unit tests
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

## Next steps

- [Desktop quick start](/guide/getting-started) — Build a Compose Desktop counter window with Host, Content, and Container
- [Mobile quick start](/guide/getting-started-mobile) — Build a counter screen for Android and iOS
- [Building with AI agents](/guide/ai-agents) — Wire the architecture rules into an AI-assisted workflow
- [Rules](/guide/rules/) — Explore all architecture checks
