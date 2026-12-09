#!/usr/bin/env bash
# Create or update the GitHub labels used by AstoTerm.
# Usage: scripts/sync-labels.sh <owner/repo>
# Requires an authenticated GitHub CLI (gh auth login).
set -euo pipefail

REPO="${1:-${GH_REPO:-}}"
if [ -z "$REPO" ]; then
    echo "Usage: $0 <owner/repo>" >&2
    exit 1
fi

create_label() {
    local name="$1" color="$2" description="$3"
    gh label create "$name" --color "$color" --description "$description" --repo "$REPO" --force
}

create_label bug                 d73a4a "Something isn't working"
create_label enhancement         a2eeef "New feature or request"
create_label documentation       0075ca "Improvements or additions to documentation"
create_label android             3DDC84 "Android application, build or platform"
create_label terminal-engine     5319E7 "VT/ANSI engine, PTY, screen buffer"
create_label ui                  fbca04 "Interface, tabs, themes, profiles"
create_label "good first issue"  7057ff "Good for newcomers"
create_label "help wanted"       008672 "Extra attention is needed"
create_label dependencies        0366d6 "Dependency updates"
create_label security            b60205 "Security related"

echo "Labels synchronized on $REPO."
