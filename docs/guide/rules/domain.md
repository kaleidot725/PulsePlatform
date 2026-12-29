# Domain and data

Domain and data rules standardize how repositories expose data and when to introduce use cases. Run them with `assertPulseDomainConventions()` on both desktop and mobile.

## Repositories

A repository is any class or interface whose name ends with `Repository`.

| Check | Rule | Rationale |
|---|---|---|
| Values to follow are flows | Public properties must be typed as `Flow` or `StateFlow` | Prevents exposing mutable state (`MutableStateFlow`), hot streams without replay (`SharedFlow`), or stale point-in-time values |
| One-shot calls return a result | Public functions that return a value must return `Flow`, `StateFlow`, or kotlin-result's `Result<V, E>` | Makes failure modes explicit in the return type (unlike `kotlin.Result`, which erases the error type to `Throwable`) |

### Allowed patterns

The following are exempt from the data-exposure checks:

- Functions returning `Unit` (commands)
- Public properties holding another `…Repository` or a function type
- Private `MutableStateFlow` backing fields exposed via a public read-only `StateFlow`

## Use cases

Use cases are optional—a ViewModel can call a repository directly. Introduce a `…UseCase` class only when there is meaningful domain logic (such as combining multiple repositories or enforcing business rules).

| Check | Rule | Rationale |
|---|---|---|
| Use cases have a package | Every `…UseCase` class must reside in a `usecase` package | Separates use cases from entities (`model`) and repository interfaces (`repository`) |
| Use cases do work of their own | Public functions in a `…UseCase` must have more than one non-blank line in their body | Prevents boilerplate pass-through wrappers that simply forward a single call to a repository |

## Next steps

- [Modules and Koin](/guide/rules/modules) — Module boundaries, packages, and DI wiring
