# Notices and third-party components

AstoTerm is a fork of [Termux](https://github.com/termux/termux-app) and reuses
several Termux components. This file summarizes the copyright and license
notices that must be preserved when redistributing AstoTerm.

## AstoTerm

Copyright (c) 2026 AstoTerm contributors.

AstoTerm is distributed under the GNU General Public License, version 3 only.
See [LICENSE](../LICENSE).

## Termux

Copyright (c) Termux contributors.

- `termux-app` (the Android application) is licensed under **GPLv3 only**.
- `terminal-emulator` and `terminal-view` are licensed under **Apache 2.0**.
  They are derived from
  [Android Terminal Emulator](https://github.com/jackpal/Android-Terminal-Emulator)
  by Jack Palevich and other contributors.
- `termux-shared` is licensed under the **MIT license**, with exceptions:
  - `com.termux.shared.termux.*` is **GPLv3 only**, except
    `TermuxConstants.java` and `TermuxPropertyConstants.java` which are MIT;
  - files under `com.termux.shared.file.filesystem` are **GPLv2 only with
    the Classpath exception**;
  - `StreamGobbler.java` is **Apache 2.0**.

The original Termux license statement is preserved in
[Termux-LICENSE.md](Termux-LICENSE.md). The `termux-shared` module keeps its
own notice in [`termux-shared/LICENSE.md`](../termux-shared/LICENSE.md).

## Termux bootstrap and packages

The Termux bootstrap archive and the packages installed with APT are built by
the [Termux packages project](https://github.com/termux/termux-packages) and
contain software under many different licenses (GPL, LGPL, MIT, BSD, Apache,
MPL, and others). Their license files are installed inside `$PREFIX/share/doc`
and are preserved in the bootstrap.

If AstoTerm is redistributed as an APK containing a bootstrap, the notices and
source-availability obligations of those packages still apply. The Termux
packages sources are available at
https://github.com/termux/termux-packages. Any modifications made by AstoTerm
to those packages must also be published.

## Design inspiration

AstoTerm's interface is inspired by
[Ptyxis](https://gitlab.gnome.org/chergert/ptyxis) and by VTE-based terminals.
No Ptyxis or VTE source code, artwork, or other asset is copied into this
project.

## License texts

Full license texts are available in this directory:

- [GPL-3.0](../LICENSE) (project license)
- [Apache-2.0.txt](Apache-2.0.txt)
- [MIT.txt](MIT.txt)
