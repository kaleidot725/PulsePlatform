# MVI

PulsePlatform implements the unidirectional MVI (Model-View-Intent) pattern on both desktop and mobile. On desktop, `PulseContainer` adds three multi-ViewModel coordination mechanisms: **Broadcast**, **Unicast**, and **View Refresh**.

## Data Flow

```mermaid
flowchart TB
    subgraph UI["Compose UI"]
        A["User interaction"]
    end
    subgraph VM["PulseViewModel"]
        OA["onAction()"]
        U["update { }"]
        S["StateFlow&lt;State&gt;"]
        EV["event(effect)"]
    end
    subgraph OUT["Compose UI"]
        R["PulseContent re-renders"]
        E["Side effect handled"]
    end
    A -- "onAction(action)" --> OA
    OA --> U --> S --> R
    OA --> EV -- "onEvent" --> E
```

## Broadcast Flow

*Desktop only.* Use `PulseContainer.broadcast()` to deliver a typed message to every registered ViewModel at once:

```mermaid
flowchart LR
    C["Container.broadcast(Sync)"]
    C --> A["ViewModelA.onReceive(Sync)"] --> AU["update { }"] --> AR["UI re-renders"]
    C --> B["ViewModelB.onReceive(Sync)"] --> BU["update { }"] --> BR["UI re-renders"]
```

## Unicast Flow

*Desktop only.* Use `PulseViewModel.unicast()` to send a typed message up to the parent `PulseContainer`:

```mermaid
flowchart LR
    A["ViewModelA.unicast(SaveRequested)"] --> C["Container.onReceived(SaveRequested)"]
    C --> B["broadcast(...)"]
    C --> R["refresh()"]
```

## View Refresh Flow

*Desktop only.* `PulseContainer.refresh()` forces the Compose subtree inside `PulseHost` to reconstruct. ViewModel state is preserved; only Compose-level state (`remember`) is reset:

```mermaid
flowchart TB
    R["Container.refresh()"] --> H["PulseHost publishes a new key"]
    H --> P["PulseContent subtree re-created via key()"]
    P --> V["ViewModel preserved<br/>onSetup() is not repeated"]
```

## Component Responsibilities

| Component | Responsibility |
|---|---|
| `PulseState` | Immutable snapshot of UI state |
| `PulseAction` | User intent dispatched from the UI |
| `PulseEvent` | One-time UI side effect (navigation, dialog, snackbar) |
| `PulseBroadcast` | Cross-ViewModel notification sent from a Container (desktop) |
| `PulseUnicast` | Child-to-parent notification sent from a ViewModel to its Container (desktop) |
| `PulseViewModel` | Owns state, handles actions and broadcasts, emits events and unicasts |
| `PulseContainer` | Coordinates ViewModels via broadcast, unicast handling, and view refresh (desktop) |
| `PulseHost` | Scopes a Container to a Compose subtree and propagates its refresh key (desktop) |
| `PulseContent` | Binds a ViewModel to Compose, observing state and collecting events |

## Lifecycle

::: tip
`onSetup()` runs once when `PulseContent` first observes a ViewModel. Neither recomposition nor `refresh()` repeats `onSetup()`.

The owning `ViewModelStoreOwner` controls the ViewModel's lifetime:
- Under a window or activity owner, it lives for the lifetime of that host.
- Under a Navigation 3 destination, it lives while that route stays on the back stack and is cleared when popped (see [Navigation 3](/guide/navigation3)).
:::

```mermaid
flowchart TB
    subgraph create["Creation"]
        direction TB
        A["rememberPulseViewModel creates the ViewModel"]
        A --> B["Stored in the owner's ViewModelStore"]
        B --> C["PulseContent observes it"]
        C --> D["onSetup() runs once"]
        D --> E["coroutineScope active"]
    end
```

```mermaid
flowchart TB
    subgraph clear["Teardown"]
        direction TB
        F["ViewModelStoreOwner cleared"]
        F --> G["ViewModel.onCleared()"]
        G --> H["coroutineScope cancelled"]
    end
```
