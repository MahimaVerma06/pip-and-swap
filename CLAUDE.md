# Pip & Swap — project context and progress log

This file is the persistent record of the project: what exists, what is done, what is in
progress, and what is next. Claude reads it at the start of every session.

**Standing rule for Claude:** update this file whenever work is finished, started, or a
decision is made. Move items between the sections below, add a dated line to the Session
log, and keep "Current state" true. Never leave it stale at the end of a session.

Last updated: 2026-12-16

## Progress summary (as of 2026-12-16)

Read this first; details are in the sections below.

1. **Start of day:** project was "Giggie", two native apps (Android, iOS) fully written but
   never compiled. No toolchains on this Mac, no git, no playable build.
2. **Web version built.** Stores were not ready, so the whole game was ported to a plain
   web app in `web/` (engine, bots, every screen, Kids Zone). It is the only playable version.
3. **Renamed to Pip & Swap.** Giggie was one letter from Figgie, whose rules the game uses.
   Pip became the lead mascot; icons redrawn.
4. **Made easier to understand.** User found it confusing, so the player is now a market
   stall trader, trading jargon was replaced with plain words, and a guided practice round
   teaches the game in seven steps.
5. **Version 1.0 kept.** Git started; tag `v1.0.0` is the first version the user approved.
6. **Coins added (v1.1.0).** Winning pays play coins, redeemable in the game's prize stall
   for hats for Pip and stall colours.
7. **Game made public.** Live for anyone at https://pip-and-swap.github.io/ (GitHub Pages,
   moved there 2026-12-16, see item 13; updated by `./deploy-web.sh`). A private
   copy is also a Claude artifact: https://claude.ai/artifact/XS5bDa6mPBVwKByb2MuWxG
8. **Privacy policy added.** `web/privacy.html`, written from what the code does, linked from
   welcome, sign in, sign up and profile.
9. **Whole project made public.** https://github.com/pip-and-swap/pip-and-swap , branch
   `main`, with tags `v1.0.0` and `v1.1.0`. Commits use GitHub's no-reply email.
10. **Licence added.** MIT for source code; name, characters, icons and Kids Zone stories
    reserved.
11. **Fonts hosted on the site.** Google Fonts removed; the page now loads nothing from any
    third-party host.
12. **Coins, prize stall and practice round ported to Android and iOS.** Both native apps now
    have the stall-trader wording, the seven-step practice round, play coins, the prize stall
    (hats for Pip, stall colours) and a privacy policy link. Still never built.
13. **Site moved to its own address (2026-12-16).** The user did not want their GitHub
    username in the address, so they created the free GitHub organization `pip-and-swap` and
    the game is now at https://pip-and-swap.github.io/ . The old address forwards there.
    `robots.txt` and `sitemap.xml` added for search engines.
14. **Source code moved into the organization (2026-12-16).** At the user's request the
    repository was transferred to https://github.com/pip-and-swap/pip-and-swap . GitHub
    forwards the old repository link. The old site address
    (mahimaverma06.github.io/pip-and-swap/) no longer forwards and shows "not found".
15. **Copyright line changed (2026-12-16).** `LICENSE` now names "Pip & Swap" instead of the
    user's GitHub handle.

**Where things stand**
- Game: https://pip-and-swap.github.io/ . Code: https://github.com/pip-and-swap/pip-and-swap .
  Local `main`, GitHub `main`, the live site and the artifact all match.
- Nothing is in progress. No request from the user is unanswered.
- The user's GitHub username no longer appears in the game address, the repository address,
  the privacy page or `LICENSE`. It remains only as commit author in the git history, which
  is deliberately not rewritten.
- Not listed on Google yet: a new site with no links to it. `robots.txt` and `sitemap.xml`
  are in place; the next step is Google Search Console (see Waiting on the user).

**Waiting on the user**
- Confirm that in-game-only coins are what was meant by "redeemable".
- Install Xcode and Android Studio so the native apps can be built.
- To get listed on Google: register https://pip-and-swap.github.io/ in Google Search Console
  (needs the user's Google login), choose "HTML tag" verification and give Claude the tag to
  add to `web/index.html`; then request indexing there.
- Optional choices offered and not yet taken: a contact email for the privacy policy,
  removing this file from the public repository, buying a domain such as pipandswap.com
  (looked unregistered on 2026-12-14).

**Biggest open risks now that it is public**
- Rules are Figgie's; "Pip & Swap" trademark unchecked; no legal review.
- Privacy policy and licence wording are plain-language drafts, not reviewed by a lawyer.
- Never tried on a real phone.
- Android and iOS have never been built. They now match the web app's features, but the
  Kotlin code is unchecked by any compiler and neither app has run on a device.
- "Pip & Swap" in `LICENSE` is not a registered company; the user personally remains the
  legal owner.

**Checklist after any change to `web/`**
1. `node web/engine.test.js`
2. `./deploy-web.sh` (public site; a new page also needs adding to the `cp` line in that
   script and to `web/sitemap.xml`)
3. Republish the changed files to the artifact
4. Commit and `git push` (`main`)
5. If the change affects what data is stored or sent, update `web/privacy.html` first
6. Update this file

**How it was tested:** `node web/engine.test.js` (2,000 simulated games) plus a headless
Chrome walkthrough of every screen (67 checks, all passing, last run after the privacy page
was added). The walkthrough script was a temporary file and is not in the repository; rebuild
it if needed. The live site was checked after each deploy (files return 200, pages render).

## What Pip & Swap is

Formerly named Giggie (renamed 2026-12-13). The project folder on disk is still
`~/Downloads/Giggie`; that folder name is the only place the old name should remain, apart
from the `giggie` localStorage fallback key in `web/app.js`.

A fast trading card game for grown-ups with a gentle Kids Zone. One web app and two native
apps with the same screens and the same rules engine, written once per platform:

| Folder | Platform | Stack |
|---|---|---|
| `web/` | Any modern browser | Plain HTML, CSS, JavaScript; no build step, no dependencies |
| `android/` | Android 8.0+ (minSdk 26, target/compile 36) | Kotlin, Jetpack Compose, Material 3 |
| `ios/` | iOS 16+, iPhone portrait only | Swift 5, SwiftUI |

App id / bundle id: `com.pipandswap.app` (placeholder, must be replaced before publishing).
Web version: 1.1.0. Native version: 0.1.0 (versionCode / build 1). `README.md` holds the
user-facing overview and rules.

### Rules (grown-up game)

40 cards, four suits (Ember, Sun, Wave, Leaf). One suit has 12 cards, one has 8, two have 10;
nobody knows which. Ember/Sun are the warm pair, Wave/Leaf the cool pair. The goal suit is
the partner of the 12-card suit. Four players ante 50 chips (pot 200) and get 10 cards each.
Trade while the clock runs. At the end each goal card pays 10 from the pot, and the holder of
the most goal cards takes the rest.

## Code map

```
android/app/src/main/java/com/pipandswap/app/
  MainActivity.kt                          navigation / app shell
  engine/  Engine.kt, Bot.kt, FruitSwap.kt rules, bot traders, kids game (pure Kotlin)
  data/    ProfileStore.kt                 local accounts and stats
  ui/      AuthScreens, HomeScreens, GameScreen (also the practice round), Mascot, Theme
           (stall palettes, `Look`), Prizes (coins, prize list, prize stall screen)
  kids/    KidsScreens.kt, Speaker.kt      Kids Zone, text-to-speech
android/app/src/test/.../engine/EngineTest.kt   2,000-game simulation test

ios/PipAndSwap/
  PipAndSwapApp.swift                          navigation / app shell
  Engine/  Engine.swift, Bot.swift, FruitSwap.swift
  Data/    ProfileStore.swift
  UI/      AuthViews, HomeViews, GameView (also the practice round), Mascot, Theme
           (stall palettes), Prizes (coins, prize list, prize stall screen)
  Kids/    KidsViews.swift, Speaker.swift
web/
  index.html, styles.css                   page shell and look
  fonts/                                   Nunito and Lilita One (woff2, latin + latin-ext) with
                                           their OFL licence texts; served from the site itself
  privacy.html                             privacy policy; must be updated before any change
                                           to what data the game stores or sends
  robots.txt, sitemap.xml                  for search engines; list the site's two pages
  engine.js                                rules, bots, Fruit Swap; port of the Kotlin engine,
                                           loads in the browser and under Node
  app.js                                   storage (localStorage + PBKDF2), screens, game loop
  engine.test.js                           Node simulation test, 2,000 seeded games

ios/project.yml                            XcodeGen fallback if the .xcodeproj will not open

LICENSE                                    MIT for code; name, characters, icons, stories reserved
deploy-web.sh                              publishes web/ to pip-and-swap/pip-and-swap.github.io
                                           (the live site)
.vscode/tasks.json                         build / test / install tasks for both platforms
store-icon-512.png                         store listing icon
```

Any rules or screen change must be made on all three platforms. The Kotlin engine is the
reference; `web/engine.js` follows it line for line. Since 2026-12-13 the native apps have
the same wording, practice round, coins and prize stall as the web app; only the web app
has been run.

## Commands

- Web, play locally: `cd web && python3 -m http.server 8080`, open http://localhost:8080
- Web engine tests: `node web/engine.test.js`
- Web, publish to the public site: `./deploy-web.sh` (runs the engine test, then pushes)
- Android engine tests: `cd android && ./gradlew test`
- Android debug APK: `cd android && ./gradlew assembleDebug`
- Android install: `cd android && ./gradlew installDebug`
- Android release bundle: `cd android && ./gradlew bundleRelease`
- iOS simulator build: `cd ios && xcodebuild -project PipAndSwap.xcodeproj -scheme PipAndSwap -sdk iphonesimulator -configuration Debug build`
- iOS regenerate project: `cd ios && xcodegen generate`

## Current state (verified 2026-12-16)

- **The web app works and is the only playable version.**
  - Public repository: https://github.com/pip-and-swap/pip-and-swap . Branch `main` is this
    whole project (pushed 2026-12-13 at the user's request, including this file). Branch
    `gh-pages` now holds only pages that forward the old address
    (https://mahimaverma06.github.io/pip-and-swap/) to the new one; nothing writes to it.
  - Public site: https://pip-and-swap.github.io/ served by GitHub Pages from branch `main`
    of the repository `pip-and-swap/pip-and-swap.github.io` (organization `pip-and-swap`,
    owned by the user's account). That repository holds only the site files and is written
    by `./deploy-web.sh`. The browser keeps saves per address, so anything saved under the
    old address (accounts, coins) did not move.
    `git push` does not update the site; run `./deploy-web.sh` after any change
    to `web/`.
  - Private Claude artifact: https://claude.ai/artifact/XS5bDa6mPBVwKByb2MuWxG
    (slug `f672952c-05ff-4d9f-9247-23537ab22b19`; republish the changed `web/` files, fonts
    included, after changes).
  - After a web change, update both, or the two copies drift.
- All native code is written for both platforms, including the practice round, coins and
  prize stall. **Neither native app has ever been built or run.**
- Partial check available without Xcode: `xcrun swiftc -typecheck -target arm64-apple-macos14
  $(find ios/PipAndSwap -name '*.swift')`. On 2026-12-13 the only errors were the six
  iPhone-only keyboard lines in `UI/AuthViews.swift` (`UIKeyboardType`, `.keyboardType`),
  which the Mac SDK cannot check and which were there before the port. The Swift engine was
  also compiled and run: the practice script ends with the player at +83, and 2,000 random
  deals give every player 10 cards. Nothing can check the Kotlin code on this Mac.
- This Mac has no Xcode (only Command Line Tools), no Android Studio, no Android SDK and
  no Java runtime, so no build or test can run here yet. `android/local.properties` does
  not exist.
- Git: branch `main`, tags `v1.0.0`, `v1.1.0`, remote `origin` =
  https://github.com/pip-and-swap/pip-and-swap.git (the public repository).
  Commits use GitHub's no-reply address (set in this repository's git config) so the user's
  personal email is not published. Everything in this repository is public: never commit
  secrets, keystores, personal details or anything the user would not want read by strangers.
- No TODO / FIXME markers in the source.

## Versions

- **v1.0.0** (git tag, 2026-12-13): first version, as the user asked to keep it. Web app with
  practice round and stall-trader wording; no coins.
- **v1.1.0** (git tag, 2026-12-13): adds play coins and the prize stall. This is what the
  published artifact serves.
- Native `versionName` / `MARKETING_VERSION` are still 0.1.0 because those apps are unbuilt.

## Done

- [x] Grown-up game: welcome, create account, sign in, guest play, sign out, delete account
- [x] 4-player round against three bots (Nova, Rex, Juno), 4-minute and 2-minute games
- [x] Live markets in four suits: bid, offer, buy, sell, cancel
- [x] Results screen (goal suit, deck counts, payouts); stats saved to profile
- [x] How-to-play screen
- [x] Kids Zone: no account, no data collected, parent gate to leave
- [x] Fruit Swap (money-free swapping game with clues about the secret "Giggle Fruit")
- [x] Story time ("The Giggle Market") and "The Swap Song", read by device text-to-speech
- [x] Stars and sticker book
- [x] Four original code-drawn characters: Giggi, Momo, Pip, Bubbles
- [x] Local accounts with salted PBKDF2 hash (`ProfileStore`, no server)
- [x] Rules engine and bots tested by simulation: 2,000 games, chips and cards always add
      up, no rejected bot actions (test ships in `android/app/src/test`)
- [x] Android Gradle project, iOS Xcode project plus XcodeGen spec, VS Code tasks
- [x] App icon assets and `store-icon-512.png`
- [x] README with rules, run instructions and store checklist
- [x] Web app in `web/` (2026-12-13): full port of every screen, engine, bots and Kids Zone
- [x] Web engine test passes: 2,000 bot games, chips and cards conserved, 0 rejected bot
      actions; 2,000 Fruit Swap games
- [x] Web screens walked through in headless Chrome: guest play, full round, results, sign up,
      sign in, stats, delete account, Fruit Swap, stickers, story, song, parent gate
- [x] Web app published as a private Claude artifact
- [x] Web: stall-trader framing and plainer wording (2026-12-13). "Prize suit" instead of
      "goal suit"; "I'll pay N" / "I'll sell for N" instead of Bid / Offer; "Buy · N, Juno is
      selling" on quote buttons; results explain why the prize suit was the prize
- [x] Web: play coins and prize stall (2026-12-13, v1.1.0). Winning a real round pays
      10 coins + 1 per 10 chips of profit; first finished practice round pays 5. Coins are
      spent at the prize stall on hats for Pip (15 / 40 / 80) and stall colours (25 each).
      Wallet is per account, or per browser for guests. `PRIZES` and `store.redeem` in `web/app.js`
- [x] Web: public launch on GitHub Pages (2026-12-13), verified loading in Chrome over https
- [x] Web: privacy policy page `web/privacy.html` (2026-12-13), linked from welcome, sign in,
      sign up and profile; live at https://pip-and-swap.github.io/privacy.html
- [x] `LICENSE` added and pushed (2026-12-13): MIT for code, brand reserved
- [x] Web: fonts hosted on the site itself (2026-12-13); no request leaves for Google Fonts
- [x] Web: guided practice round (`TUT` and `startTutorial` in `web/app.js`). Scripted hands
      on the real engine, no clock, Pip coaches seven steps: who you are, reading your hand,
      buy, sell, name a price, hold, closing. Player ends +83. Not counted in stats

- [x] Android and iOS: coins, prize stall, practice round, stall-trader wording and privacy
      link ported from the web app (2026-12-13). How it is built:
      - Engine: `Game` takes an optional fixed `Deal` (big suit, small suit, four hands) for
        the practice round; ordinary rounds and `EngineTest` are unchanged.
      - Storage: a wallet (coins, owned prizes, stall colour, hat, one-off reward flags) per
        account, or per phone for guests. Android: fields on the user's JSON object, or the
        `guest` preference. iOS: optional `wallet` on `StoredUser` (old saves still load), or
        the `guest` key in UserDefaults.
      - Look: Android `Look` (Compose state) drives `GColors`; iOS `G.stall` drives the `G`
        colours and `RootView` rebuilds the screen when `AppModel.stall` changes. Always go
        through `syncWallet()` after earning, spending or changing account.
      - Hats are drawn inside the mascot canvas (tip at 2% from the top, not above it as on
        the web) because the native canvases clip.
      - Practice script and all prices match `TUT` in `web/app.js`.

## In progress

- [ ] Nothing active.

## To do

### Web
- [ ] If coins should ever be redeemable for anything real (vouchers, goods, money): needs a
      server-side ledger and accounts, plus legal review (prize/gambling rules, children).
      Today coins live in the browser and can be edited by the player
- [ ] Optional: own domain (for example pipandswap.com), connected to the GitHub Pages site
- [ ] Google Search Console: verify the site and request indexing (needs the user's login)
- [ ] Try it on real phones (iOS Safari, Android Chrome); not yet tested on a physical device
- [ ] Privacy policy: legal review, and a contact email (today the only contact is the public
      GitHub issues page; the user's email was deliberately not published)
- [ ] Optional: installable PWA (manifest, offline cache)

### First build of the native apps (blocked until Xcode and Android Studio are installed)
- [ ] Install Xcode 16+ and Android Studio (user)
- [ ] First Android build; fix compile errors in the Compose screens (the Kotlin port of
      coins and practice has never been seen by a compiler)
- [ ] Run `./gradlew test` on this machine and confirm the engine test passes
- [ ] First iOS build; fix compile errors in the SwiftUI screens
- [ ] Run both apps on simulator / emulator and play through every screen
- [ ] Port the engine simulation test to iOS (only Android has a test target)

### Before the stores (user actions)
- [ ] Google Play developer account (US$25 one-time) and Apple Developer Program (US$99/year)
- [ ] Own app id / bundle id replacing `com.pipandswap.app` (in `android/app/build.gradle.kts`,
      `ios/project.yml` and Xcode)
- [ ] Android upload keystore and release `signingConfig`
- [x] Privacy policy web page: https://pip-and-swap.github.io/privacy.html
- [ ] Store listing: screenshots, description, age rating answers (families / kids rules
      apply because of Kids Zone; no ads or tracking there)
- [ ] Trademark check for the name "Pip & Swap"; short legal consult before launch

### Later / known limits of v0.1
- [ ] Cloud accounts: replace `ProfileStore` with Firebase Auth (needs a Firebase project,
      `google-services.json` and `GoogleService-Info.plist`)
- [ ] Online multiplayer (bots only today)
- [ ] Studio-quality kids art, animation, music and recorded voices
- [ ] Languages other than English
- [ ] Tablet layout and landscape

## Decisions and constraints

- Licence (chosen by the user 2026-12-13): MIT for source code, brand reserved. `LICENSE`
  carves out the name, the four characters and their drawing code, icons, and Kids Zone
  stories and song. Copyright holder is written as "Pip & Swap" with a link to the
  organization (changed from the handle `MahimaVerma06` at the user's request, 2026-12-16).
  "Pip & Swap" is not a registered company, so the person behind it remains the legal owner. The MIT grant cannot be withdrawn from copies
  already taken. Custom wording, not reviewed by a lawyer.

- Coins (user request 2026-12-13: "digital coins that are redeemable"): built as play coins
  redeemable only inside the game for looks. Claude's choice, not confirmed by the user:
  no cash value, no purchase with real money, no coins in Kids Zone. Reason: no server, and
  real-value prizes in a staking game with a kids area raise gambling and child-safety rules.
- Git: repository started 2026-12-13 at the user's request to keep a first version. Later the
  same day the user asked for the whole repository to be public on GitHub, so it was pushed,
  notes included. History was rewritten once before the first push to replace the personal
  email with GitHub's no-reply address; do not rewrite pushed history again.
- Player-facing language (user feedback 2026-12-13: the game was confusing, "who was I, how
  was I trading?"): the player is a market stall trader; avoid trading jargon such as bid,
  offer, quote, goal suit in the interface. Engine code and its messages keep the old terms.
- Name: **Pip & Swap**, chosen by the user on 2026-12-13 to replace Giggie, which was one
  letter from Figgie (Jane Street's card game, whose rules this game follows almost exactly).
  Identifier form is `PipAndSwap` / `pipandswap`; app id `com.pipandswap.app`. Trademark
  availability of the new name has not been checked.
- Pip (blue, pointy ears) is the lead mascot: logo, home screen, app icons, favicon. Giggi
  still gives the clues in Kids Zone, and "Giggle Market" / "Giggle Fruit" keep their names.
- The rules are Figgie's rules with original names, art, text and code. Game mechanics are
  generally not protected by copyright, but this is not legal advice; credit or a legal
  check before a public launch is still open.
- Two native codebases plus a dependency-free web app, no cross-platform framework. Keep the
  three engines behaviourally identical.
- Web was added on 2026-12-13 because the Play Store and App Store are not ready (no
  toolchains, no developer accounts). Web is the launch channel for now.
- Web accounts are device-local like the native ones: stored in the browser's localStorage,
  password kept only as a salted PBKDF2 hash, nothing sent to a server. Needs https.
- The live round redraws only the page regions whose markup changed (`data-region` in
  `app.js`), so a click that lands during the once-a-second tick is not lost. Keep buttons
  out of regions that change every second.
- Engine code stays pure (no UI or platform imports) so it can be simulated and tested.
- Kids Zone must stay free of accounts, data collection, ads and tracking.
- The privacy policy states: no server, no analytics, no ads, no cookies, everything in the
  browser; third parties are GitHub Pages and the browser's speech voice only. The page must
  load nothing from another host (no CDN scripts, font services, embeds or remote images). Any
  feature that breaks one of those statements (analytics, cloud accounts, real prizes) needs
  the policy changed first.
- Game mechanics follow a well-known public card game; all names, art, text and code are
  original and must stay that way.

## Session log

- 2026-12-13: Created this file from the existing README and source tree. Confirmed that
  Xcode, Android Studio, the Android SDK and Java are all absent on this Mac. No code changes.
- 2026-12-13: User asked to launch on the web since the stores are not ready. Built `web/`
  (engine port, all screens, Kids Zone), tested it, published it as a private Claude artifact,
  added VS Code tasks and README section. Public hosting not yet chosen.
- 2026-12-13: Renamed Giggie to Pip & Swap everywhere: display names, Android package
  (`com.pipandswap.app`, source folders moved), iOS project and folder (`ios/PipAndSwap`,
  `PipAndSwap.xcodeproj`), web app, docs, VS Code tasks. Pip made lead mascot; app icons,
  launcher vector and favicon redrawn as Pip. Web engine test and browser walkthrough pass
  after the rename. Artifact republished under the new title. Native projects still uncompiled,
  so the rename there is unverified by a build.
- 2026-12-13: User found the game confusing. Added stall-trader framing, plainer labels and a
  guided practice round to the web app; walkthrough test extended to cover it (55 checks pass);
  artifact republished. Native apps not updated.
- 2026-12-13: User asked to keep the game as the first version, make it public, and add
  redeemable coins. Started git and tagged v1.0.0; added coins and prize stall (v1.1.0);
  walkthrough test now 67 checks, all pass; artifact republished. Making it public is left
  to the user: Claude cannot change who can see the artifact.
- 2026-12-13: User asked for the progress so far to be recorded here. Added the Progress
  summary section at the top and tidied stale lines.
- 2026-12-13: User approved a GitHub deploy. Added `deploy-web.sh`, created public repository
  `MahimaVerma06/pip-and-swap`, turned on GitHub Pages. Site verified live (all four files
  return 200, welcome screen renders in headless Chrome). Changes committed locally the same day.
- 2026-12-13: User asked for a privacy policy page. Wrote `web/privacy.html` from what the
  code actually does, linked it in the game, added it to `deploy-web.sh`, redeployed the
  public site and the artifact.
- 2026-12-13: User asked to push the whole repository to GitHub as public. Committed pending
  work, switched commit email to GitHub's no-reply address, moved the site to the `gh-pages`
  branch, pushed `main` and both tags to `MahimaVerma06/pip-and-swap`.
- 2026-12-13: User asked for a licence and chose "MIT, brand reserved". Added `LICENSE` and a
  README section, committed and pushed to `main`.
- 2026-12-13: User asked to host the fonts on the site. Downloaded Nunito and Lilita One
  (woff2) with their OFL texts into `web/fonts`, replaced the Google Fonts links with local
  `@font-face` rules, updated the privacy policy and `LICENSE`, redeployed, committed, pushed.
- 2026-12-13: User asked for the progress to be recorded again. Refreshed the Progress summary
  (steps 8 to 11, current standing, open choices, post-change checklist).
- 2026-12-13: User asked to port the coins and practice round to Android and iOS. Done on
  both, together with the stall-trader wording, prize stall and privacy link they depend on.
  New files `ui/Prizes.kt` and `UI/Prizes.swift`; game, home, profile, welcome, theme, mascot,
  storage, engine and app shell edited on both. Swift type-checks apart from iPhone-only
  keyboard lines; Swift engine runs the practice script to +83. Kotlin unchecked. Web engine
  test still passes. Committed and pushed to `main` after the user approved.
- 2026-12-16: User asked why their GitHub id was in the game's address and wanted a clean one.
  They chose the free route and created the organization `pip-and-swap`. Site published to
  `pip-and-swap/pip-and-swap.github.io`, old address replaced by forwarding pages,
  `deploy-web.sh` repointed, privacy link updated in Android, iOS and README, `web/robots.txt`
  and `web/sitemap.xml` added. Source code stays at `MahimaVerma06/pip-and-swap`. Not yet
  submitted to Google Search Console (needs the user's Google login). Buying a domain such
  as pipandswap.com was offered and not taken.
- 2026-12-16: User asked to move the code into the organization too. Repository transferred
  to `pip-and-swap/pip-and-swap` (tags and branches kept), local `origin` repointed, links in
  `web/privacy.html`, README and this file updated, site redeployed. The username still
  appears as commit author in the history (not rewritten, by the standing rule) and as
  copyright holder in `LICENSE` (the user's earlier choice). The moved repository still has
  Pages on for its `gh-pages` branch (GitHub refused to turn it off); it only serves the
  forwarding pages at https://pip-and-swap.github.io/pip-and-swap/ and is harmless.
- 2026-12-16: User asked for the copyright line in `LICENSE` to read "Pip & Swap" instead of
  their GitHub handle. Changed, committed, pushed.
- 2026-12-16: User asked for the progress to be recorded. Refreshed the Progress summary
  (item 15, current standing, Google listing steps, open choices) and Current state.
