# Publishing the GitHub repository

AstoTerm is published at **https://github.com/AstolfoHC/AstoTerm** under the
`AstolfoHC` account. This page documents how the publication was prepared and
how to reproduce it. Creating a public repository, pushing code or publishing
a release requires the owner's explicit authorization.

## Owner

The authenticated GitHub CLI account on the development machine is
`AstolfoHC` (GitHub user id `367123414`). Confirm whether the repository should
belong to this account or to another user/organization before creating it.

## Clean public history

The local development history is kept for reference, but it contains the
upstream Termux **test keystore** (`app/testkey_untrusted.jks`, since removed)
and the developer's personal e-mail in commit metadata. Do not push the
`main` branch as-is to a public repository.

Instead, the repository prepares an orphan `public` branch: a single snapshot
commit of the final tree with a GitHub noreply identity. This does not delete
the local history.

The local development branch is currently `master`; the public repository will
use `main` as its default branch. Regenerate the snapshot after any new commit:

```bash
git checkout master
git branch -D public        # only the snapshot branch is replaced
git checkout --orphan public
git add -A
git -c user.name="Astolfo" \
    -c user.email="367123414+AstolfoHC@users.noreply.github.com" \
    commit -m "feat: initial AstoTerm prototype"
git checkout master
```

The alternative is to rewrite the history with `git filter-repo` (requires
authorization):

```bash
git filter-repo --path app/testkey_untrusted.jks --invert-paths
git filter-repo --mailmap .mailmap
```

Never force-push over an existing public repository.

## Create the repository

After authorization:

```bash
gh repo create AstolfoHC/AstoTerm \
    --public \
    --description "A modern Android terminal powered by Termux, inspired by Ptyxis."

git remote add origin https://github.com/AstolfoHC/AstoTerm.git
git push -u origin public:main
```

Do not use `--source=. --push` from `main`: that would publish the old history.

## Configure the repository

```bash
gh repo edit AstolfoHC/AstoTerm \
    --add-topic android,terminal,termux,terminal-emulator,truecolor,ansi,java,ptyxis \
    --enable-discussions

# Labels (after the repository exists)
scripts/sync-labels.sh AstolfoHC/AstoTerm

# Private vulnerability reporting (recommended)
gh api --method PUT repos/AstolfoHC/AstoTerm/private-vulnerability-reporting
```

Recommended settings:

- default branch: `main`;
- Issues enabled, Discussions enabled;
- Actions allowed for the repository's own workflows;
- Dependabot alerts and security updates enabled;
- branch protection on `main`: require a pull request and the CI check before
  merging (for a solo maintainer, at least require the CI check);
- no GitHub Pages, wiki or projects unless needed.

## After publication

1. Verify the CI workflow succeeds.
2. Run the app on a physical device.
3. Only then follow [RELEASING.md](RELEASING.md) to create `v0.1.0`.
4. Add real screenshots to `fastlane/` and the README once they exist.

## Checklist

- [ ] Owner confirmed
- [ ] `public` branch regenerated from the latest `main`
- [ ] No keystore, token, password or personal e-mail in the pushed history
- [ ] CI green
- [ ] License and notices visible
- [ ] Repository description and topics set
- [ ] Labels created
- [ ] Security reporting enabled
- [ ] Release created only after device testing
