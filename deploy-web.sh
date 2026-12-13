#!/bin/sh
# Publish the web game to GitHub Pages.
#
# Only the four files the browser needs are pushed, to a separate public repository
# (pip-and-swap). The rest of this project (native apps, notes) stays on this machine.
# Each run replaces the site repository's contents with the current web/ folder.
#
# Usage: ./deploy-web.sh
set -eu

REPO_NAME="pip-and-swap"
HERE="$(cd "$(dirname "$0")" && pwd)"

LOGIN="$(gh api user --jq .login)"
USER_ID="$(gh api user --jq .id)"
# GitHub's private address, so no personal email appears in the public history.
EMAIL="${USER_ID}+${LOGIN}@users.noreply.github.com"

node "$HERE/web/engine.test.js"

if ! gh repo view "$LOGIN/$REPO_NAME" >/dev/null 2>&1; then
  gh repo create "$REPO_NAME" --public \
    --description "Pip & Swap: a fast, friendly trading card game you play in the browser."
fi

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
cp "$HERE/web/index.html" "$HERE/web/styles.css" "$HERE/web/engine.js" "$HERE/web/app.js" "$WORK/"
touch "$WORK/.nojekyll"
cat > "$WORK/README.md" <<EOF
# Pip & Swap

A fast, friendly trading card game against three bot traders, with a gentle Kids Zone.

**Play it:** https://$(echo "$LOGIN" | tr '[:upper:]' '[:lower:]').github.io/$REPO_NAME/

Plain HTML, CSS and JavaScript. Accounts, stats and coins are saved only in your own browser.
EOF

cd "$WORK"
git init -q -b main
git add -A
git -c user.name="$LOGIN" -c user.email="$EMAIL" commit -q -m "Publish Pip & Swap web game"
git push -q --force "https://github.com/$LOGIN/$REPO_NAME.git" main

# Turn Pages on the first time; later runs just redeploy on push.
gh api "repos/$LOGIN/$REPO_NAME/pages" >/dev/null 2>&1 ||
  gh api -X POST "repos/$LOGIN/$REPO_NAME/pages" -f "source[branch]=main" -f "source[path]=/" >/dev/null

echo "Deployed. Live in a minute or two at:"
echo "https://$(echo "$LOGIN" | tr '[:upper:]' '[:lower:]').github.io/$REPO_NAME/"
