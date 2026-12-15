#!/bin/sh
# Publish the web game to GitHub Pages.
#
# The live site is https://pip-and-swap.github.io/ . It is served from the `main` branch of
# the repository pip-and-swap/pip-and-swap.github.io, which holds only the files the browser
# needs. Each run replaces that branch with the current web/ folder.
#
# The source code lives in a different repository (this one). Pushing it does not change
# the live site; run this script to do that.
#
# Usage: ./deploy-web.sh
set -eu

ORG="pip-and-swap"
SITE_REPO="pip-and-swap.github.io"
HERE="$(cd "$(dirname "$0")" && pwd)"

LOGIN="$(gh api user --jq .login)"
USER_ID="$(gh api user --jq .id)"
# GitHub's private address, so no personal email appears in the public history.
EMAIL="${USER_ID}+${LOGIN}@users.noreply.github.com"

node "$HERE/web/engine.test.js"

if ! gh repo view "$ORG/$SITE_REPO" >/dev/null 2>&1; then
  gh repo create "$ORG/$SITE_REPO" --public \
    --description "Pip & Swap: a fast, friendly trading card game you play in the browser."
fi

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
cp "$HERE/web/index.html" "$HERE/web/privacy.html" "$HERE/web/styles.css" "$HERE/web/engine.js" \
  "$HERE/web/app.js" "$HERE/web/robots.txt" "$HERE/web/sitemap.xml" "$WORK/"
cp -R "$HERE/web/fonts" "$WORK/fonts"
touch "$WORK/.nojekyll"

cd "$WORK"
git init -q -b main
git add -A
git -c user.name="$LOGIN" -c user.email="$EMAIL" commit -q -m "Publish Pip & Swap web game"
git push -q --force "https://github.com/$ORG/$SITE_REPO.git" main

# Serve the site from main. GitHub turns Pages on by itself for a repository with this
# name; ask for it only if it is somehow off.
if ! gh api "repos/$ORG/$SITE_REPO/pages" >/dev/null 2>&1; then
  gh api -X POST "repos/$ORG/$SITE_REPO/pages" -f "source[branch]=main" -f "source[path]=/" >/dev/null 2>&1 || true
fi

echo "Deployed. Live in a minute or two at:"
echo "https://$SITE_REPO/"
