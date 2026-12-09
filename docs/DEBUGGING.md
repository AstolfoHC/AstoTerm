# Debugging

## Logs

### logcat

```bash
adb logcat | grep -E "AstoTerm|Termux|AstoSession|AstoTheme|AndroidRuntime"
```

Useful tags include `TermuxActivity`, `TermuxService`, `TermuxInstaller`,
`TerminalSession`, `TerminalEmulator`, `AstoThemeRepository` and
`AstoProfileRepository`.

Clear the buffer before reproducing:

```bash
adb logcat -c
adb logcat -v time > /tmp/astoterm-logcat.txt
```

### Termux log level

Termux settings -> Debugging -> Log Level. `Normal` is the default; `Verbose`
adds escape sequence and environment logs. Revert to `Normal` afterwards:
verbose logs can include private data.

### Crash log

Uncaught exceptions are written to:

```
/data/data/com.termux/files/home/crash_log.md
```

and moved to `crash_log_backup.md` after being read. The app shows a crash
notification on the next start.

## Bootstrap problems

Symptoms: the app starts but the shell does not, or an "Unable to install
bootstrap" dialog appears.

- Check that the APK contains `libtermux-bootstrap.so` for the device ABI:
  `unzip -l app-debug.apk | grep bootstrap`
- Verify that the device is the primary Android user.
- Verify that the app is installed on internal storage.
- Check `TermuxInstaller` logs in logcat.
- If `$PREFIX` is corrupted, uninstall the app (this removes the Linux
  userland) or reset it, then reinstall.

## Package/signature problems

AstoTerm uses `applicationId = com.termux`. It cannot coexist with Termux, and
it cannot update an installation signed with another key. Uninstall the other
app first; back up `~/` beforehand if needed.

## Session or tab problems

- Confirm that `TermuxService` is running (foreground notification).
- Increase the log level and reproduce.
- Disable battery optimizations for the app.
- On Android 12+, child processes may be killed by the phantom process killer.
  Check Termux issue #2366 for the current workarounds.

## Color problems

Inside a session:

```bash
echo "TERM=$TERM COLORTERM=$COLORTERM"
tput colors
tools/color-test.sh
```

Compare with another terminal (Ptyxis, GNOME Terminal, etc.). If 16 colors work
but true color does not, check that the application emits `38;2` sequences or
relies on `COLORTERM=truecolor`.

Sixel and iTerm images can be tested with `chafa` or `img2sixel` if installed.

## Unit tests and UI smoke tests

```bash
# One test class
./gradlew :app:testDebugUnitTest --tests "dev.astolfo.astoterm.AstoThemeTest"

# All engine tests
./gradlew :terminal-emulator:testDebugUnitTest
```

Robolectric starts the AstoTerm management activities and inflates the layouts
on the JVM; a failure there usually indicates a resource or theme regression.

## Native debugging

The JNI code is small (`terminal-emulator/src/main/jni/termux.c`). For a crash
inside `libtermux.so`, keep the `.so` with symbols:

```bash
adb logcat | grep -A 30 "DEBUG   :"
```

`ndk-stack` can symbolize a tombstone:

```bash
ndk-stack -sym app/build/intermediates/merged_native_libs/debug/out/lib/arm64-v8a -dump tombstone.txt
```

## APK inspection

```bash
aapt2 dump badging app-debug.apk
unzip -l app-debug.apk
```

Check the label (`AstoTerm`), package (`com.termux`), target SDK (28) and native
libraries.
