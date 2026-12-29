# Mobile quick start

This guide walks through building a counter screen for Android and iOS using `mvi-mobile` and validating it with PulsePlatform's architecture rules. It assumes a Compose Multiplatform project with Android and iOS targets.

## 1. Add the artifacts

Add `mvi-mobile` and `lifecycle-viewmodel-compose` to `commonMain`. Add `architecture` to Android JVM unit tests (`testImplementation`), where Konsist scans your Kotlin sources across all source sets.

```kotlin
// build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.kaleidot725.PulsePlatform:mvi-mobile:<version>")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
        }
    }
}

dependencies {
    testImplementation("com.github.kaleidot725.PulsePlatform:architecture:<version>")
}
```

## 2. Lay out the feature

A mobile feature consists of one Screen and one ViewModel in the feature's root package, with pure composables under `section/` and `component/`:

```text
counter/
├── CounterScreen.kt        # Binds CounterViewModel with PulseContent
├── CounterViewModel.kt
├── CounterContracts.kt     # State, Action, and Event definitions
└── section/
    └── CounterSection.kt   # Pure composable taking data and callbacks
```

## 3. Define the contracts

Define `State` as a `data class` and `Action`/`Event` as `sealed class` hierarchies with `data` cases in `CounterContracts.kt`:

```kotlin
data class CounterState(val count: Int = 0) : PulseState

sealed class CounterAction : PulseAction {
    data object Increment : CounterAction()
    data object Back : CounterAction()
}

sealed class CounterEvent : PulseEvent {
    data object Back : CounterEvent()
}
```

## 4. Write the ViewModel

On mobile, `PulseViewModel` takes three type parameters (`State`, `Action`, `Event`). Override `onAction` to update state with `update { }` or emit one-time side effects with `event()`. Use `onSetup()` when you need to start collecting repository flows.

```kotlin
class CounterViewModel : PulseViewModel<CounterState, CounterAction, CounterEvent>(
    initialUiState = CounterState(),
) {
    override fun onAction(uiAction: CounterAction) {
        when (uiAction) {
            CounterAction.Increment -> update { copy(count = count + 1) }
            CounterAction.Back -> event(CounterEvent.Back)
        }
    }
}
```

## 5. Write the section and the screen

Keep `CounterSection` pure—pass only plain data and callbacks, read display text from string resources, and provide a matching `@Preview`:

```kotlin
@Composable
fun CounterSection(count: Int, onIncrement: () -> Unit, onBack: () -> Unit) {
    Column {
        Text(text = "$count")
        Button(onClick = onIncrement) { Text(text = stringResource(Res.string.increment)) }
        TextButton(onClick = onBack) { Text(text = stringResource(Res.string.back)) }
    }
}

@Preview
@Composable
private fun CounterSection_Preview() {
    CounterSection(count = 3, onIncrement = {}, onBack = {})
}
```

In `CounterScreen`, obtain the ViewModel, bind it with `PulseContent`, pass state and action callbacks to `CounterSection`, and forward navigation events to the screen's own callbacks:

```kotlin
@Composable
fun CounterScreen(onBack: () -> Unit) {
    val viewModel = viewModel { CounterViewModel() }
    PulseContent(
        viewModel = viewModel,
        onEvent = { event ->
            when (event) {
                CounterEvent.Back -> onBack()
            }
        },
    ) { state, onAction ->
        CounterSection(
            count = state.count,
            onIncrement = { onAction(CounterAction.Increment) },
            onBack = { onAction(CounterAction.Back) },
        )
    }
}
```

## 6. Check the rules

Add a unit test in your Android unit test source set. `Konsist.scopeFromProduction()` scans `commonMain`, `androidMain`, and `iosMain` together. Run it with `./gradlew testDebugUnitTest`.

```kotlin
class PulsePlatformConventionTest {
    @Test
    fun `follows the PulsePlatform conventions`() {
        val scope = Konsist.scopeFromProduction()
        scope.assertPulseMobileConventions()
        scope.assertPulseResourceConventions()
    }
}
```

## Next steps

- [Mobile screens](/guide/mobile) — ViewModel lifetimes and Navigation 3 integration on Android and iOS
- [UI structure rules](/guide/rules/ui#mobile) — Full list of mobile UI conventions
- [Building with AI agents](/guide/ai-agents) — Using the test suite in an AI agent workflow
