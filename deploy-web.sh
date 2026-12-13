#!/bin/sh
# Publish the web game to GitHub Pages.
#
# The public repository (pip-and-swap) keeps the full project on its `main` branch.
# The live site is served from its `gh-pages` branch, which holds only the files the
# browser needs. Each run replaces that branch with the current web/ folder.
# Pushing `main` does not change the live site; run this script to do that.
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
cp "$HERE/web/index.html" "$HERE/web/privacy.html" "$HERE/web/styles.css" "$HERE/web/engine.js" "$HERE/web/app.js" "$WORK/"
cp -R "$HERE/web/fonts" "$WORK/fonts"
touch "$WORK/.nojekyll"

cd "$WORK"
git init -q -b gh-pages
git add -A
git -c user.name="$LOGIN" -c user.email="$EMAIL" commit -q -m "Publish Pip & Swap web game"
git push -q --force "https://github.com/$LOGIN/$REPO_NAME.git" gh-pages

# Serve the site from gh-pages: turn Pages on the first time, otherwise point it there.
if gh api "repos/$LOGIN/$REPO_NAME/pages" >/dev/null 2>&1; then
  gh api -X PUT "repos/$LOGIN/$REPO_NAME/pages" -f "source[branch]=gh-pages" -f "source[path]=/" >/dev/null
else
  gh api -X POST "repos/$LOGIN/$REPO_NAME/pages" -f "source[branch]=gh-pages" -f "source[path]=/" >/dev/null
fi

echo "Deployed. Live in a minute or two at:"
echo "https://$(echo "$LOGIN" | tr '[:upper:]' '[:lower:]').github.io/$REPO_NAME/"
