# Navigation 3

All declarations on this page belong to `jp.kaleidot725.pulse.navigation` in `navigation-desktop` (desktop) and `navigation-mobile` (Android and iOS). On mobile, `rememberPulseViewModel` accepts `PulseViewModel<*, *, *>` and `rememberPulseContainer` is omitted.

For conceptual details, see the [Navigation 3 guide](/guide/navigation3).

## rememberPulseViewModel

```kotlin
// navigation-desktop
@Composable
inline fun <reified VM : PulseViewModel<*, *, *, *, *>> rememberPulseViewModel(
    key: String? = null,
    noinline factory: () -> VM,
): VM
```

```kotlin
// navigation-mobile
@Composable
inline fun <reified VM : PulseViewModel<*, *, *>> rememberPulseViewModel(
    key: String? = null,
    noinline factory: () -> VM,
): VM
```

Creates or retrieves a `PulseViewModel` stored in the current `LocalViewModelStoreOwner`.

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `key` | `String?` | Unique key within the current `ViewModelStoreOwner`. Defaults to `VM::class.qualifiedName` (falling back to `simpleName` or `"PulseViewModel"`) |
| `factory` | `() -> VM` | Factory invoked once per owner/key pair |

### Lifecycle behavior

- Created on first composition and reused across recompositions and composition restarts under the same owner.
- `onSetup()` runs once when first observed by `PulseContent`.
- `onCleared()` cancels `coroutineScope` when the owning `ViewModelStore` is cleared.
- State is retained in memory only (not across process death).

### Owner resolution

`rememberPulseViewModel` reads `LocalViewModelStoreOwner.current`:

| Owner in scope | ViewModel lifetime |
|---|---|
| Compose Desktop `Window`, Android `Activity`, or iOS Compose host | Lives for the lifetime of the host |
| Navigation 3 back stack entry (with `rememberPulseNavEntryDecorators()`) | Lives while the route stays on the back stack; cleared when popped |
| Custom `CompositionLocalProvider(LocalViewModelStoreOwner provides owner)` | Controlled by `owner` |
| None (`null`) | Throws `IllegalStateException` |

#### Keying and scoping notes

- **Keys are scoped per owner.** If you create multiple instances of the same ViewModel type under one owner, pass distinct `key` values.
- **Instances remain until the owner is cleared.** Scope route-specific ViewModels to a Navigation 3 entry rather than the top-level window or activity.

::: tip
In tests, provide a custom `ViewModelStoreOwner` via `CompositionLocalProvider(LocalViewModelStoreOwner provides owner)` to simulate composition restarts (keep the owner) or teardown (call `owner.viewModelStore.clear()`).
:::

### Example

```kotlin
val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }

// Multiple instances of the same type require distinct keys
val left = rememberPulseViewModel(key = "left") { CounterViewModel(leftRepository) }
val right = rememberPulseViewModel(key = "right") { CounterViewModel(rightRepository) }

// Scoped to a Navigation 3 destination
NavDisplay(
    backStack = backStack,
    entryDecorators = rememberPulseNavEntryDecorators(),
    entryProvider = entryProvider {
        entry<Route.Counter> {
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            // ...
        }
    },
)
```

## rememberPulseContainer

```kotlin
@Composable
inline fun <reified Container : PulseContainer<*, *>> rememberPulseContainer(
    key: String? = null,
    noinline factory: () -> Container,
): Container
```

*Desktop only.* Creates or retrieves a `PulseContainer` stored in the current `LocalViewModelStoreOwner`. Unicast subscriptions stay active across composition restarts, and `close()` is called automatically when the owner's `ViewModelStore` is cleared.

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `key` | `String?` | Unique key within the current `ViewModelStoreOwner`. Defaults to `Container::class.qualifiedName` (falling back to `simpleName` or `"PulseContainer"`) |
| `factory` | `() -> Container` | Factory invoked once per owner/key pair |

### Example

```kotlin
val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
val container = rememberPulseContainer { CounterContainer(viewModels = listOf(viewModel)) }
```

## rememberPulseNavEntryDecorators

```kotlin
@Composable
fun <T : Any> rememberPulseNavEntryDecorators(): List<NavEntryDecorator<T>>
```

Returns the `NavEntryDecorator` list to pass to `NavDisplay`'s `entryDecorators` parameter:

1. `rememberSaveableStateHolderNavEntryDecorator()`
2. `rememberViewModelStoreNavEntryDecorator()`

Because `NavDisplay` defaults to only the saveable state holder decorator, passing the ViewModel decorator alone would drop `rememberSaveable` state. This helper preserves both.

```kotlin
NavDisplay(
    backStack = backStack,
    entryDecorators = rememberPulseNavEntryDecorators(),
    entryProvider = entryProvider {
        entry<Route.Counter> {
            val viewModel = rememberPulseViewModel { CounterViewModel(CounterRepository()) }
            // ...
        }
    },
)
```
