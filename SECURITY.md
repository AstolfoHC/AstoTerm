# Security Policy

## Supported versions

AstoTerm is at an early prototype stage. Security fixes are applied to the
latest development version only.

| Version | Supported |
|---|---|
| `main` branch / latest `0.1.x` | Yes |
| Older builds | No |

## Reporting a vulnerability

**Do not open a public issue for a security problem.**

Use GitHub's private vulnerability reporting on the repository
("Security" tab -> "Report a vulnerability") if it is enabled. Otherwise,
contact the maintainers privately on GitHub at
[@AstolfoHC](https://github.com/AstolfoHC).

Please include:

- the AstoTerm version and Android version;
- a description of the issue and its impact;
- steps to reproduce, or a proof of concept if possible;
- any suggested fix.

You can expect an acknowledgement as soon as possible and a status update
after the report has been triaged. Please allow reasonable time for a fix
before public disclosure.

## Scope

AstoTerm runs a full Linux userland with the same privileges as the Android
application. Vulnerabilities in the following areas are in scope:

- the terminal engine and escape sequence parsing;
- the JNI PTY code;
- session and profile handling;
- theme/profile import (untrusted JSON or `colors.properties`);
- the Android components (activities, services, providers, receivers);
- the bootstrap and package integration.

Vulnerabilities in Termux packages installed inside the environment should be
reported to the upstream Termux or package project, unless AstoTerm's
integration makes them worse.

## Security model and known constraints

- AstoTerm targets **SDK 28** to keep Termux's ability to execute binaries from
  its private data directory. It is distributed outside Google Play.
- AstoTerm keeps `applicationId = com.termux` for package compatibility, so it
  replaces Termux and cannot coexist with it.
- The Termux `RUN_COMMAND` service is protected by a permission, but the
  environment is powerful: only run trusted commands and scripts.
- Debug APKs use the standard Android debug key. Release APKs must be signed
  with a private key that is never committed to the repository.
- The repository must never contain keystores, tokens, API keys or personal
  configuration files.

## Dependency security

Dependencies are declared in the Gradle files. Dependabot is configured for
GitHub Actions and Gradle dependencies. Please report suspicious dependencies
in the same private way as other vulnerabilities.
