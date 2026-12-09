# Releasing

AstoTerm follows [Semantic Versioning](https://semver.org/):

- `0.1.0`: first public prototype;
- `0.2.0`: new features;
- `1.0.0`: first stable release.

While the major version is `0`, minor versions may contain breaking changes.
No stable release will be announced before broad device testing.

## Version location

`app/build.gradle`:

```groovy
versionCode appVersionCode ? appVersionCode.toInteger() : 1
versionName "0.1.0"
```

The version can be overridden with `ASTOTERM_VERSION_CODE` and
`ASTOTERM_VERSION_NAME` (used by CI).

## Release signing

Generate a keystore **outside the repository**:

```bash
keytool -genkeypair -v \
  -keystore ~/.astoterm-release.jks \
  -alias astoterm \
  -keyalg RSA -keysize 4096 -validity 10000
```

Back it up securely. If it is lost, existing installations can never be
updated.

Add these GitHub Actions secrets (Settings -> Secrets and variables ->
Actions):

| Secret | Content |
|---|---|
| `ASTOTERM_KEYSTORE_BASE64` | `base64 -w0 ~/.astoterm-release.jks` |
| `ASTOTERM_KEYSTORE_PASSWORD` | Keystore password |
| `ASTOTERM_KEY_ALIAS` | `astoterm` |
| `ASTOTERM_KEY_PASSWORD` | Key password |

The keystore is decoded into a temporary file inside the runner and is never
committed.

## Release procedure

1. Update `CHANGELOG.md` (move `Unreleased` entries to the new version).
2. Update `versionCode` and `versionName` in `app/build.gradle`.
3. Run:
   ```bash
   ./gradlew assembleDebug :terminal-emulator:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug
   ```
4. Commit:
   ```bash
   git add -A
   git commit -m "chore(release): prepare v0.1.0"
   ```
5. Create an annotated tag:
   ```bash
   git tag -a v0.1.0 -m "AstoTerm v0.1.0"
   git push origin main --tags
   ```
6. The `release.yml` workflow builds the signed release APKs and creates a
   **draft** GitHub release.
7. Download and test the APKs on a device.
8. Publish the draft manually on GitHub.

The workflow never publishes a release automatically: it only creates a draft.

## Release artifacts

- `astoterm_...-release_arm64-v8a.apk`
- `astoterm_...-release_armeabi-v7a.apk`
- `astoterm_...-release_x86.apk`
- `astoterm_...-release_x86_64.apk`
- `astoterm_...-release_universal.apk`
- `SHA256SUMS`

## Checklist before publishing

- [ ] Build succeeds from a clean checkout.
- [ ] All unit tests pass.
- [ ] Lint has no errors.
- [ ] App installed and tested on a physical device.
- [ ] Terminal sessions, colors, tabs and profiles tested.
- [ ] `README.md`, `CHANGELOG.md` and `SECURITY.md` up to date.
- [ ] No keystore, token, password or personal file is tracked.
- [ ] License and third-party notices are present.
- [ ] APK version and tag match.
- [ ] Draft release reviewed manually.
