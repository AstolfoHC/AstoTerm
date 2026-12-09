# Terminal engine

The engine lives in `terminal-emulator/`. It is derived from Android Terminal
Emulator (Apache 2.0) and has been extended by Termux.

## Main classes

| Class | Role |
|---|---|
| `TerminalEmulator` | VT/ANSI state machine: CSI, OSC, DCS, SGR, screen, cursor, modes |
| `TerminalBuffer` | Screen and transcript storage, rows, selection, sixel bitmaps |
| `TerminalRow` | One line of text and 64-bit style entries |
| `TextStyle` | Encodes effects and foreground/background colors in a `long` |
| `TerminalSession` | PTY process, input/output queues, emulator lifecycle |
| `TerminalColors` | Per-instance current palette (259 entries) |
| `TerminalColorScheme` | Default palette, loadable from `colors.properties` |
| `JNI` / `termux.c` | Native PTY creation, `fork`, `exec`, window size |
| `KeyHandler` | Translates Android key events to terminal sequences |
| `WcWidth` | Unicode column width |

## Screen model

The screen is a circular buffer of `TerminalRow` objects. Inactive rows form
the transcript (scrollback). Each cell stores:

- a UTF-16 `char` (or surrogate pair) in `TerminalRow.mText`;
- a `long` style in `TerminalRow.mStyle`.

`TextStyle` uses:

- the low bits for effects (bold, dim, italic, underline, blink, inverse,
  invisible, strikethrough, protected);
- 24 bits for the foreground and 24 bits for the background;
- flag bits indicating whether a color is a 24-bit RGB value or an indexed
  color.

This is why true color is stored without a separate buffer and why indexed and
RGB colors can coexist in the same line.

## Parsing

`TerminalEmulator.append()` consumes UTF-8 code points and runs the escape
state machine. Handled sequences include:

- CSI: cursor movement, erase, insert/delete, scroll regions, modes, SGR,
  device status reports;
- OSC: title (0/2), palette (4), foreground/background/cursor (10/11/12),
  clipboard (52), palette reset (104), special color reset (110-112), iTerm
  images (1337);
- DCS: sixel graphics;
- APC: ignored or image-related.

Unknown sequences are logged when escape logging is enabled and otherwise
ignored, which keeps applications running.

## SGR colors

- `30-37`, `40-47`, `90-97`, `100-107`: indexed colors.
- `38;5;n`, `48;5;n`, `58;5;n`: 256-color palette.
- `38;2;r;g;b`, `48;2;r;g;b`, `58;2;r;g;b`: 24-bit true color.
- `39`, `49`, `59`: reset to the default foreground/background/underline.
- `1` bold also brightens the first 8 foreground colors at render time.

See [COLORS.md](COLORS.md).

## PTY and process lifecycle

`terminal-emulator/src/main/jni/termux.c`:

1. `open("/dev/ptmx")`, `grantpt`, `unlockpt`, `ptsname_r`;
2. set UTF-8 mode and disable IXON/IXOFF;
3. set the initial `winsize` (rows, columns, pixels);
4. `fork()`;
5. in the child: `setsid()`, open the slave, `dup2` to stdin/stdout/stderr,
   close other descriptors, `clearenv`, restore the environment, `chdir`,
   `execvp`;
6. in the parent: return the master fd and pid.

`TerminalSession` then starts three threads: PTY reader, PTY writer and process
waiter. A process exit posts a message back to the main thread.

## Tests

`terminal-emulator/src/test` contains JVM tests for CSI, OSC, DCS, APC,
history, resize, scroll regions, rectangular areas, Unicode input, width,
key handling, style encoding and the per-session palette
(`TerminalColorsTest`). Run them with:

```bash
./gradlew :terminal-emulator:testDebugUnitTest
```
