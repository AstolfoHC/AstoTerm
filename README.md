<p align="center">
  <img src="docs/assets/astoterm-icon.png" width="128" height="128" alt="AstoTerm logo">
</p>

<h1 align="center">AstoTerm</h1>

<p align="center">
  <strong>Your Linux terminal, reimagined for Android.</strong><br>
  A modern Android terminal powered by Termux, inspired by Ptyxis.
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue.svg"></a>
  <a href="https://developer.android.com"><img alt="Platform: Android 7+" src="https://img.shields.io/badge/platform-Android%207%2B-green.svg"></a>
  <img alt="Status: prototype" src="https://img.shields.io/badge/status-prototype-orange.svg">
  <a href="https://github.com/AstolfoHC/AstoTerm/actions/workflows/android.yml"><img alt="Android CI" src="https://github.com/AstolfoHC/AstoTerm/actions/workflows/android.yml/badge.svg"></a>
</p>

AstoTerm is an Android terminal application built on the Termux terminal
engine. It keeps Termux's real Linux environment (PTY, `fork`/`exec`,
`$PREFIX`, APT packages) and replaces the original interface with a modern,
minimal terminal experience: tabs, profiles, per-session color themes and full
ANSI 16/256/true-color rendering.

🇫🇷 [Version française](README.fr.md)

> **Project status:** early prototype (`0.1.0`). The terminal, profiles,
> themes and tabs are implemented and the project builds, but the app has not
> yet been validated on a physical Android device. Do not consider it stable.

## Goals

- Keep the power and package compatibility of Termux.
- Offer a polished, modern Android terminal UI inspired by Ptyxis.
- Make colors, themes, fonts and profiles first-class features.
- Stay maintainable: reuse the terminal engine instead of rewriting it.

## Features

### Available

- Real interactive Linux shell with PTY-backed sessions.
- Multiple terminal tabs: create, switch and close sessions.
- ANSI 16-color, 256-color and 24-bit true-color output.
- Per-session color palettes: each terminal can use a different theme.
- Seven built-in themes: AstoTerm Dark, Catppuccin Mocha, Dracula, Nord,
  Tokyo Night, Gruvbox Dark and One Dark.
- Theme import/export (AstoTerm JSON or Termux `colors.properties`).
- Profiles with shell, working directory, theme, font, font size, cursor and
  background overrides, environment variables and startup command.
- Virtual keyboard, extra-keys row, hardware keyboard, mouse and text
  selection/copy/paste.
- Dark UI with an original AstoTerm icon.

### Planned

- Individual ANSI color editor and more import formats.
- Font picker and terminal margin/spacing controls in the AstoTerm UI.
- Transparent terminal background.
- Dedicated session overview.
- Dirty-row rendering and further performance work.
- Optional independent package identity with an AstoTerm bootstrap.

## Screenshots

No screenshots are published yet: they must come from a real device, not from
mockups. They will be added after device testing.

## Architecture

```
AstoTerm UI (tabs, profiles, themes, settings)
        │
TerminalView (terminal-view, Canvas renderer)
        │
TerminalEmulator (terminal-emulator, VT/ANSI, buffer, styles)
        │
TerminalSession + JNI (PTY, fork/exec)
        │
TermuxService / TermuxSession
        │
Termux bootstrap ($PREFIX) and APT packages
```

Gradle modules:

| Module | Responsibility |
|---|---|
| `:terminal-emulator` | VT/ANSI emulation, screen buffer, styles, PTY session |
| `:terminal-view` | Canvas rendering, gestures, keyboard/IME, selection |
| `:termux-shared` | Shell environment, service, sessions, Termux constants |
| `:app` | Android host and AstoTerm UI |

AstoTerm-specific code lives in
`app/src/main/java/dev/astolfo/astoterm/`:

- `theme/` - theme model, repository and Termux conversion;
- `profile/` - profiles and JSON persistence;
- `session/` - session metadata (profile/theme association);
- `ui/` - theme and profile management screens.

More technical documentation is in [`docs/`](docs/).

## Technologies

- Java and the Android SDK
- Termux terminal engine (`terminal-emulator`, `terminal-view`,
  `termux-shared`)
- Android Views and Material Components
- JNI (C) for the pseudo-terminal
- Gradle, AGP and the Android NDK

## Build

### Requirements

- JDK 17
- Android SDK 36 with build-tools
- Android NDK `29.0.14206865` (declared in `gradle.properties`)
- Internet access on the first build (the Termux bootstrap archives are
  downloaded automatically)

### Commands

```bash
# Point Gradle to your Android SDK
echo "sdk.dir=/path/to/android-sdk" > local.properties

# Debug build (all ABIs + universal APK)
./gradlew assembleDebug

# Unit tests
./gradlew :terminal-emulator:testDebugUnitTest :app:testDebugUnitTest
```

Debug APKs are written to `app/build/outputs/apk/debug/`.
The `arm64-v8a` APK is the recommended build for modern phones.

### Install

```bash
adb install -r app/build/outputs/apk/debug/astoterm_apt-android-7-debug_arm64-v8a.apk
```

## Android compatibility

- Declared minimum: Android 5.0 (API 21), inherited from the terminal engine.
- Recommended and supported: **Android 7.0+**, because Termux packages target
  Android 7+.
- Target SDK: **28**. This is deliberate. Android 10+ forbids executing files
  written to the app's private data directory for apps targeting API 29+, and
  Termux binaries live under `$PREFIX`. AstoTerm is therefore distributed
  outside Google Play (GitHub Releases, F-Droid or sideloading).

## Package compatibility

AstoTerm currently keeps `applicationId = com.termux` and
`$PREFIX = /data/data/com.termux/files/usr`, because Termux binaries have this
prefix compiled in. This preserves compatibility with the official Termux
bootstrap and APT repository.

Consequences:

- AstoTerm cannot coexist with the Termux app on the same device.
- Termux plugins signed with another key are not compatible.
- An independent application id (for example `dev.astolfo.astoterm`) would
  require rebuilding the bootstrap and all packages with a new `$PREFIX`, and
  maintaining an AstoTerm package repository.

## Status

Implemented and building: terminal sessions, colors, themes, profiles, tabs,
keyboard handling and the AstoTerm UI. Verified by 163 JVM tests (terminal
engine, themes, profiles, Robolectric activity smoke tests). Not yet verified on
a physical device.

## Roadmap

| Version | Content |
|---|---|
| `0.1.0` | Public prototype: real terminal, themes, profiles, tabs, dark UI |
| `0.2.0` | Device validation, transparency, color editor, font picker, UI polish |
| `1.0.0` | Stable release after broad device testing |

See [CHANGELOG.md](CHANGELOG.md) for details.

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) first. Bug reports and feature requests
should use the GitHub issue templates.

## Security

Please read [SECURITY.md](SECURITY.md) before reporting a vulnerability.
Do not open a public issue for security problems.

## License

AstoTerm is distributed under the **GNU General Public License, version 3
only**. See [LICENSE](LICENSE).

It is a fork of Termux and includes components under Apache 2.0 and MIT (with
exceptions). See [LICENSES/NOTICE.md](LICENSES/NOTICE.md) for the full
attribution.

Ptyxis and VTE are design inspirations only: no code or assets were copied.

## Acknowledgements

- [Termux](https://github.com/termux/termux-app) for the terminal engine and
  the Linux environment.
- [Ptyxis](https://gitlab.gnome.org/chergert/ptyxis) for the UX inspiration.
- The Android terminal emulator lineage started by Jack Palevich.
