# Dependencies and licenses

## Project license

AstoTerm is distributed under **GPL-3.0-only** because it is a fork of
`termux-app`, whose application module is GPLv3 only. GPLv3 is compatible with
the Apache-2.0 and MIT components included in the project.

## In-tree modules

| Module | License |
|---|---|
| `app` | GPL-3.0-only (inherited from Termux) |
| `terminal-emulator` | Apache-2.0 (Termux exception, derived from Android Terminal Emulator) |
| `terminal-view` | Apache-2.0 (same) |
| `termux-shared` | MIT, except `com.termux.shared.termux.*` (GPLv3), `filesystem` files (GPLv2 + Classpath exception), `StreamGobbler` (Apache-2.0) |

See [LICENSES/NOTICE.md](../LICENSES/NOTICE.md) and
[termux-shared/LICENSE.md](../termux-shared/LICENSE.md).

## External Gradle dependencies

### Shipped in the APK

| Dependency | Version | License |
|---|---|---|
| AndroidX Annotation | 1.9.0 | Apache-2.0 |
| AndroidX Core | 1.13.1 | Apache-2.0 |
| AndroidX DrawerLayout | 1.2.0 | Apache-2.0 |
| AndroidX Preference | 1.2.1 | Apache-2.0 |
| AndroidX ViewPager | 1.0.0 | Apache-2.0 |
| AndroidX Window | 1.1.0 | Apache-2.0 |
| AndroidX AppCompat | 1.6.1 | Apache-2.0 |
| Material Components | 1.12.0 | Apache-2.0 |
| Guava | 24.1-jre | Apache-2.0 |
| Markwon (core, strikethrough, linkify, recycler) | 4.6.2 | Apache-2.0 |
| HiddenApiBypass | 6.1 | Apache-2.0 |
| Commons IO | 2.5 | Apache-2.0 |
| termux-am-library | 2.0.0 | Apache-2.0 |

### Build/test only

| Dependency | Version | License |
|---|---|---|
| JUnit | 4.13.2 | EPL-1.0 |
| Robolectric | 4.10 | MIT |
| AndroidX Test Ext JUnit | 1.1.5 | Apache-2.0 |
| Desugar JDK libs | 1.1.5 | Apache-2.0 |

Test dependencies are not redistributed in the application APK.

## Termux bootstrap and packages

The bootstrap archive contains the Termux base system and is redistributed in
the APK. It includes software under many licenses. The Termux packages project
stores license files under `$PREFIX/share/doc` inside the bootstrap, and the
package sources are at https://github.com/termux/termux-packages.

If you redistribute a modified bootstrap or modified packages, you must comply
with their licenses (including GPL source obligations).

## Design inspiration

Ptyxis and VTE inspired the interface. No code or asset from those projects is
included. Ptyxis is a GNOME project and VTE is licensed under LGPL-3.0-or-later
(not used by AstoTerm).

## Compliance checklist

When publishing a release:

- keep `LICENSE`, `LICENSES/` and the upstream notices;
- publish the corresponding source for the GPL components;
- do not add a proprietary component that links to GPL code;
- keep the bootstrap license files intact;
- do not remove copyright headers from Termux files;
- verify that no keystore or signing secret is in the repository.
