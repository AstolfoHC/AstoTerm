# Changelog

All notable changes to AstoTerm are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and the project follows [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- AstoTerm branding: application name, original adaptive icon and dark
  anthracite/red theme.
- Tab bar for multiple terminal sessions, with creation, switching and
  closing.
- Per-session terminal color schemes instead of a single global palette.
- Theme system with seven built-in palettes: AstoTerm Dark, Catppuccin Mocha,
  Dracula, Nord, Tokyo Night, Gruvbox Dark and One Dark.
- Theme manager: preview, apply to the current terminal, set as default,
  import from JSON or Termux `colors.properties`, export to the clipboard and
  delete user themes.
- Profile system: shell, working directory, theme, font, font size, cursor and
  background overrides, environment variables, startup command and transcript
  rows. Create, edit, duplicate, select and delete profiles.
- AstoTerm management screens for themes and profiles.
- Unit tests for per-session palettes, theme serialization, profile
  serialization and Robolectric smoke tests for the new activities.

### Changed

- Session limit raised from 8 to 16.
- Terminal screen invalidation is coalesced with
  `postInvalidateOnAnimation`.
- The app defaults to dark mode.
- Repository prepared for open-source publication: GPL-3.0 license text,
  notices, documentation, CI, issue templates and security policy.
- The upstream Termux test keystore was removed from the repository. Debug
  builds now use the standard local Android debug key.

### Removed

- Termux marketing site, artwork, upstream JitPack configuration and obsolete
  Termux-specific GitHub workflows from the fork.

## [0.1.0] - Unreleased

First planned public prototype. See the Unreleased section above; the version
will be tagged once the app has been validated on a physical Android device.
