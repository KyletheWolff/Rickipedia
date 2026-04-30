# Rickipedia

A Rick and Morty character browser built with Jetpack Compose, consuming the [Rick and Morty API](https://rickandmortyapi.com/).

## Features

- Search characters by name
- Paginated grid with smooth infinite scroll
- Character detail view with shared element transition (image + name)
- Status indicator (green / red / gray dot)
- Graceful error states with retry support

## Architecture

### MVI
Each feature follows a strict MVI pattern via a shared `BaseViewModel<S, A>`:
- State — immutable `data class`, enforced at runtime
- Action — sealed class dispatched from the UI
- ViewModel — reduces actions into state via `updateState`

`actionSet` is also exposed for one-shot side effects (navigation, etc.) without polluting state.

### Package Structure
The package structure is intentionally designed for a **multi-module project**. 
Due to time constraints the app ships as a single Gradle module, but the boundaries are real and enforced via access modifiers:
