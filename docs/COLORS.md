# Colors and true color

AstoTerm keeps the Termux color engine and adds per-session themes.

## Color model

The palette has 259 entries (`TextStyle.NUM_INDEXED_COLORS`):

| Index | Meaning |
|---|---|
| `0-15` | ANSI colors (8 normal + 8 bright) |
| `16-231` | 6x6x6 color cube |
| `232-255` | Grayscale ramp |
| `256` | Default foreground |
| `257` | Default background |
| `258` | Cursor |

Each cell stores either an index or a 24-bit RGB value, plus flags in
`TextStyle`.

## Supported escape sequences

- SGR `30-37`, `40-47`, `90-97`, `100-107`: indexed colors.
- SGR `38;5;n`, `48;5;n`: 256-color palette.
- SGR `38;2;r;g;b`, `48;2;r;g;b`: true color.
- SGR `39`, `49`: default foreground/background.
- SGR `1`, `2`, `3`, `4`, `5`, `7`, `8`, `9` and their resets: text effects.
- OSC `4;index;color`: change an indexed palette entry for this session.
- OSC `10`, `11`, `12`: foreground, background, cursor.
- OSC `104`: reset palette entries.
- OSC `110`, `111`, `112`: reset foreground/background/cursor.

## Per-session palette

Historically, `TerminalColors.COLOR_SCHEME` was a global static palette.
AstoTerm refactored the ownership:

- `TerminalColors` now holds a reference to its own `TerminalColorScheme`;
- `TerminalEmulator` and `TerminalSession` accept an optional scheme;
- `TermuxSession.execute(...)` forwards the scheme to the session;
- `TermuxService.createTermuxSessionForProfile(...)` builds the scheme from the
  profile's theme.

As a result, two sessions can display Catppuccin and Nord at the same time,
and OSC palette changes remain local to a session.

`TerminalColors.setDefaultScheme()` only resets the current colors when the
new scheme actually differs, so switching tabs does not discard dynamic OSC
overrides.

## Theme files

Themes are JSON files in `app/src/main/assets/themes/` (built-in) or in the
app's `filesDir/themes/` (user themes):

```json
{
  "schema": 1,
  "id": "astoterm-dark",
  "name": "AstoTerm Dark",
  "dark": true,
  "foreground": "#E8E8EA",
  "background": "#0B0B0D",
  "cursor": "#E5484D",
  "selection": "#2A1215",
  "ansi": ["#17171B", "..."],
  "extended": { "16": "#123456" }
}
```

`ansi` must contain exactly 16 colors. `extended` is optional and can override
any indexed color from 16 to 255.

The theme is converted to a `TerminalColorScheme` through Termux's existing
`updateWith(Properties)` API, which reuses the `colors.properties` format.

## Import and export

- Import: JSON theme or Termux `colors.properties` content.
- Export: the theme JSON is copied to the clipboard.
- Applying a theme to the current terminal stores it in the session registry;
  it does not modify the profile unless "Use for new terminals" is selected.

## Environment

Termux sets:

```
TERM=xterm-256color
COLORTERM=truecolor
```

Applications that check `COLORTERM` (or terminfo capabilities) will emit
24-bit colors even though `TERM` is the conservative `xterm-256color`.

## Known limitations

- Underline color (SGR `58`) is parsed but not stored per cell, so it is not
  rendered.
- Underline styles are collapsed to a boolean.
- Hyperlinks (OSC 8) are not implemented.
- Bold and italic are synthesized (fake bold, skewed text) rather than using
  dedicated font faces.
- Ligatures are not supported.
- The selection color from the theme is stored but not yet used; selection is
  rendered by inverting colors.

Run `tools/color-test.sh` inside a session to check the 16, 256 and true-color
output manually.
