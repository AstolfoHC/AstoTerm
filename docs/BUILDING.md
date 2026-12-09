# Building AstoTerm

## Requirements

- Linux, macOS or Windows with a Unix-like shell
- JDK 17
- Android SDK with:
  - platform 36
  - build-tools (36.x)
  - platform-tools
  - NDK `29.0.14206865`
- Internet access for the first build

The NDK version is declared in `gradle.properties` and `app/build.gradle`.
Gradle itself is provided by the wrapper (9.2.1).

## SDK configuration

Create `local.properties` at the repository root:

```properties
sdk.dir=/path/to/android-sdk
```

Alternatively export `ANDROID_HOME` or `ANDROID_SDK_ROOT`.

If the NDK is not installed:

```bash
sdkmanager "ndk;29.0.14206865" "platforms;android-36" "build-tools;36.0.0"
```

## Build

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew assembleDebug
```

The build downloads the Termux bootstrap archives for the four ABIs into
`app/src/main/cpp/` (they are ignored by Git). Output:

```
app/build/outputs/apk/debug/
├── astoterm_apt-android-7-debug_arm64-v8a.apk
├── astoterm_apt-android-7-debug_armeabi-v7a.apk
├── astoterm_apt-android-7-debug_x86.apk
├── astoterm_apt-android-7-debug_x86_64.apk
└── astoterm_apt-android-7-debug_universal.apk
```

Build a single ABI to save time:

```bash
./gradlew assembleDebug -Pandroid.injected.build.abi=arm64-v8a
```

## Version overrides

The version is defined in `app/build.gradle`. Environment variables can override
it without editing the file:

```bash
ASTOTERM_VERSION_NAME=0.1.0 ASTOTERM_VERSION_CODE=1 ./gradlew assembleDebug
```

## Tests and static checks

```bash
# Terminal engine
./gradlew :terminal-emulator:testDebugUnitTest

# App (themes, profiles, Robolectric activity smoke tests)
./gradlew :app:testDebugUnitTest

# Lint
./gradlew :app:lintDebug
```

## Release build

A release APK is signed only if the following environment variables are set:

| Variable | Content |
|---|---|
| `ASTOTERM_KEYSTORE_FILE` | Absolute path to a local keystore |
| `ASTOTERM_KEYSTORE_PASSWORD` | Keystore password |
| `ASTOTERM_KEY_ALIAS` | Key alias |
| `ASTOTERM_KEY_PASSWORD` | Key password |

```bash
ASTOTERM_KEYSTORE_FILE=~/.astoterm-release.jks \
ASTOTERM_KEYSTORE_PASSWORD=... \
ASTOTERM_KEY_ALIAS=astoterm \
ASTOTERM_KEY_PASSWORD=... \
./gradlew assembleRelease
```

Never commit a keystore or a password. See [RELEASING.md](RELEASING.md).

## Troubleshooting

**`SDK location not found`**: create `local.properties` or export
`ANDROID_HOME`.

**NDK not found**: install the exact NDK version declared by the project.

**Bootstrap download fails**: check network access to
`github.com/termux/termux-packages/releases` and remove any partial
`app/src/main/cpp/bootstrap-*.zip`.

**`App not installed` / signature mismatch**: an existing Termux or AstoTerm
build signed with another key is installed. Uninstall it first (back up
`~/` if needed).

**Robolectric SDK error**: the project targets SDK 28 and Robolectric 4.10;
run tests with the Gradle command above rather than a mismatched IDE runner.
