# Contributing to AstoTerm

Thanks for your interest in improving AstoTerm. This project is a fork of
Termux and follows the same spirit: a real Linux terminal on Android, with a
more modern interface.

## Code of Conduct

By participating, you agree to respect the
[Code of Conduct](CODE_OF_CONDUCT.md).

## Before you start

- Open an issue or a discussion before starting a large change, so that the
  design can be agreed on.
- Small fixes (typos, crashes, documentation) can go directly to a pull
  request.
- Never include secrets, tokens, keystores or personal data in a commit.

## Development setup

Requirements:

- JDK 17
- Android SDK 36 with build-tools
- Android NDK `29.0.14206865`
- A device or emulator with Android 7+

```bash
git clone <repository-url>
cd AstoTerm
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew assembleDebug
```

The first build downloads the Termux bootstrap archives. They are ignored by
Git and must not be committed.

## Useful commands

```bash
# Compile and package the debug APK
./gradlew assembleDebug

# Unit tests (terminal engine + app)
./gradlew :terminal-emulator:testDebugUnitTest :app:testDebugUnitTest

# Static checks
./gradlew :app:lintDebug
```

Please run the unit tests and lint before opening a pull request. Device
testing is strongly recommended for changes touching the terminal view, the
keyboard, sessions or the bootstrap.

## Where to put code

- New AstoTerm code goes in `app/src/main/java/dev/astolfo/astoterm/`.
- Changes to the terminal engine belong in `terminal-emulator/` and must stay
  minimal and well tested.
- Changes to rendering and input belong in `terminal-view/`.
- Termux host integration goes in `termux-shared/` or `app/` depending on its
  scope.

Do not hardcode `com.termux` paths outside the constants that already exist in
`TermuxConstants`. AstoTerm keeps the Termux prefix for package compatibility;
see the README.

## Style

- Java 8 compatible source, 4 spaces, no tabs.
- Keep the surrounding Termux code style when editing existing files.
- Prefer small, focused changes over large refactors.
- Add a test for every behavioral fix in the terminal engine, themes or
  profiles.
- Resource names for AstoTerm-specific assets use the `astoterm_` prefix.

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org/):

```
feat(ui): add session tab bar
fix(colors): keep per-session palette on tab switch
docs: describe the Termux bootstrap
```

## Pull requests

A pull request should:

- be focused on one change;
- describe the problem and the solution;
- list the tests that were run;
- mention the Android versions/devices tested;
- not contain generated APKs, bootstrap archives or keystores.

Fill in the pull request template. Maintainers may ask for changes before
merging.

## Licensing of contributions

By submitting a contribution, you agree that it is distributed under the same
license as the part of the project it modifies: GPL-3.0 for the application,
Apache-2.0 for the terminal libraries where applicable, and the existing
licenses of `termux-shared`. Only contribute code you have the right to submit.

## Translations

AstoTerm's base strings are English. French is the maintainer's language and a
`values-fr` translation is welcome. Keep the existing Termux resources intact
unless the change is clearly AstoTerm-specific.
