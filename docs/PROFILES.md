# Profiles

A profile describes how a terminal session starts and looks. It is implemented
by `dev.astolfo.astoterm.profile.AstoProfile`.

## Fields

| Field | JSON key | Meaning |
|---|---|---|
| `id` | `id` | Stable UUID |
| `name` | `name` | Display name |
| `shell` | `shell` | Absolute shell path; empty = Termux default login shell |
| `workingDirectory` | `workingDirectory` | Starting directory; empty = current session directory or home |
| `themeId` | `themeId` | Theme used for the session palette |
| `fontPath` | `fontPath` | Monospace font file; empty = default |
| `fontSize` | `fontSize` | Terminal text size in pixels; 0 = global Termux setting |
| `cursorColor` | `cursorColor` | ARGB override; 0 = theme cursor |
| `backgroundColor` | `backgroundColor` | ARGB override; 0 = theme background |
| `environment` | `environment` | Extra environment variables |
| `startupCommand` | `startupCommand` | Optional command run by the shell |
| `transcriptRows` | `transcriptRows` | Scrollback rows; 0 = global setting |

`~` and `$PREFIX` are expanded for `shell`, `workingDirectory` and `fontPath`
by `AstoProfile.expandPath()`.

## Storage

Profiles are stored in:

```
filesDir/profiles/profiles.json
```

as a JSON array. The repository (`AstoProfileRepository`) is a synchronized
singleton with create, update, delete and duplicate operations. The selected
profile id is stored in the `astoterm` shared preferences file.

If the file is missing or invalid, a default profile named `AstoTerm` is
created with the AstoTerm Dark theme.

## Session creation

`TermuxService.createTermuxSessionForProfile()`:

1. resolves the theme and creates a `TerminalColorScheme`;
2. applies the cursor/background overrides;
3. resolves the working directory and shell;
4. builds `ExecutionCommand` arguments:
   - no shell: let Termux choose the login shell;
   - shell only: `<shell> -l`;
   - startup command: `<shell or sh> -l -c "<command>"`;
5. passes the profile environment as additional environment variables;
6. registers the new session in `AstoSessionRegistry`.

## UI

- `ProfilesActivity` lists profiles and offers select, edit, duplicate and
  delete.
- `ProfileEditActivity` edits every field except colors visually: colors are
  entered as `#RRGGBB` text, and the theme is chosen from a dialog.

Deleting the last profile is refused.

## Example JSON

```json
[
  {
    "id": "0b0c...",
    "name": "Dev",
    "shell": "$PREFIX/bin/zsh",
    "workingDirectory": "~/src",
    "themeId": "catppuccin-mocha",
    "fontPath": "",
    "fontSize": 0,
    "cursorColor": 0,
    "backgroundColor": 0,
    "environment": { "EDITOR": "nvim" },
    "startupCommand": "tmux new -A -s dev",
    "transcriptRows": 0
  }
]
```
