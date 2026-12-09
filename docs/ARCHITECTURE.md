# Architecture

## Overview

AstoTerm is an Android application made of four Gradle modules inherited from
Termux, plus AstoTerm-specific code inside the `:app` module.

```
┌───────────────────────────────────────────────────────────────┐
│ :app                                                          │
│  AstoTerm UI (tabs, profiles, themes, settings)                │
│  TermuxActivity · TermuxService · TermuxInstaller              │
├───────────────────────────────────────────────────────────────┤
│ :termux-shared                                                │
│  shell environment · ExecutionCommand · TermuxSession         │
│  TermuxConstants · preferences · extra-keys                   │
├───────────────────────────────────────────────────────────────┤
│ :terminal-view                                                │
│  TerminalView · TerminalRenderer · text selection · IME       │
├───────────────────────────────────────────────────────────────┤
│ :terminal-emulator                                            │
│  TerminalEmulator · TerminalBuffer · TerminalRow · TextStyle  │
│  TerminalSession · TerminalColors · JNI PTY                   │
└───────────────────────────────────────────────────────────────┘
```

## Data flow

1. `TermuxActivity` binds to `TermuxService`.
2. `TermuxService` creates a `TermuxSession` from an `ExecutionCommand`.
3. `TermuxSession` builds the shell environment and creates a
   `TerminalSession`.
4. `TerminalSession` opens a PTY through JNI (`termux.c`), forks, and execs the
   shell.
5. A reader thread copies PTY output into a `ByteQueue`; the main thread feeds
   it to `TerminalEmulator`.
6. `TerminalView` renders the emulator's screen with `TerminalRenderer`.

## AstoTerm-specific code

Located in `app/src/main/java/dev/astolfo/astoterm/`:

| Package | Responsibility |
|---|---|
| `theme/` | `AstoTheme` model, `AstoThemeRepository`, Termux `colors.properties` conversion |
| `profile/` | `AstoProfile` model and JSON repository |
| `session/` | `AstoSessionRegistry`, which associates a session handle with its profile and theme |
| `ui/` | Theme list, profile list, profile editor, theme preview view |

The Gradle namespace of the app module remains `com.termux` for compatibility
with the Termux code base, but new AstoTerm classes use the
`dev.astolfo.astoterm` Java package.

## Why keep the Termux modules?

The terminal engine and view already implement a large, tested subset of VT100
/ xterm, including 256 colors, true color, mouse reporting, bracketed paste,
sixel graphics, text selection and an Android IME bridge. Rewriting them would
add risk without improving the user experience. AstoTerm therefore changes:

- the color scheme ownership (per session instead of global);
- the UI shell (tabs, themes, profiles);
- session creation (profile-driven);
- branding and documentation.

The Termux modules are kept close to upstream so that future Termux fixes can
be merged.

## Package identity

`applicationId` is `com.termux`, because the Linux prefix is
`/data/data/com.termux/files/usr` and Termux binaries contain that path
compiled in. See [TERMUX-INTEGRATION.md](TERMUX-INTEGRATION.md).

## Threading

- Terminal emulation and rendering happen on the Android main thread, as in
  Termux.
- PTY reads and writes happen on dedicated threads inside `TerminalSession`.
- `TermuxService` is a foreground service that keeps sessions alive while the
  activity is in the background.
- Repository objects (`AstoThemeRepository`, `AstoProfileRepository`) are
  synchronized and do small file I/O.

## Persistence

| Data | Location |
|---|---|
| Profiles | `filesDir/profiles/profiles.json` |
| User themes | `filesDir/themes/*.json` |
| Selected profile, pending theme | `SharedPreferences` `astoterm` |
| Termux settings | Termux shared preferences and `~/.termux/termux.properties` |
| Linux userland | `$PREFIX` and `$HOME` |

## UI stack

The terminal surface is the original `TerminalView` (a classic Android View).
The surrounding screens use Android Views and Material Components, matching the
existing Termux code base. This avoids an IME/focus bridge between Jetpack
Compose and the custom terminal view. A future migration can host
`TerminalView` in Compose with `AndroidView` once the input path is validated
on devices.
