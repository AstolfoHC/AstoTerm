# Sessions

A session is a Linux process attached to a pseudo-terminal, plus the emulator
state that renders it.

## Lifecycle

1. `TermuxService` receives a creation request.
2. `TermuxService.createTermuxSessionForProfile()` builds an
   `ExecutionCommand` from the profile and calls
   `createTermuxSession(executionCommand, environment, colorScheme)`.
3. `TermuxSession.execute()` resolves the shell, builds the environment array
   and creates a `TerminalSession`.
4. On first layout, `TerminalView.updateSize()` calls
   `TerminalSession.updateSize()`, which initializes the emulator and the PTY.
5. `TerminalSession` starts the reader, writer and waiter threads.
6. On process exit, the client is notified; the session may be removed or kept
   for inspection.

`TermuxService` is a foreground service. It holds a wake lock and a Wi-Fi lock
while sessions are running so that Android is less likely to kill them.

## Session metadata

The engine knows nothing about AstoTerm profiles. `AstoSessionRegistry`
associates a session handle (UUID) with:

- the profile id it was created from;
- the theme id currently displayed (which can be overridden per session).

Entries are removed when a session finishes. The registry is in memory only:
after the Android process dies, sessions are gone anyway (the PTY master is
owned by the process).

## Tabs

`TermuxActivity` keeps a single `TerminalView` and switches its attached
session. `rebuildTabs()` reads the `TermuxSession` list from the service and
builds the tab strip (one view per session). This avoids one renderer and one
IME connection per tab.

The maximum number of sessions is 16 (`MAX_SESSIONS` in
`TermuxTerminalSessionActivityClient`). Each session has its own emulator,
screen and transcript, so memory grows with the number of sessions and the
configured transcript size.

## Persistence

Sessions survive the activity going to the background as long as the
`TermuxService` process lives. They do not survive process death: Android may
kill the app under memory pressure, and Android 12+ has a "phantom process"
killer for child processes.

For long-running work, set a profile startup command such as:

```
tmux new -A -s main
```

`tmux`/`zellij` keep the actual shell inside a server process and allow
reattaching after the terminal session is recreated.

## Transcript

`TerminalBuffer` keeps scrollback rows according to the transcript size
(global Termux setting or profile override). Larger values increase memory use.
The transcript can be shared from the terminal context menu.
