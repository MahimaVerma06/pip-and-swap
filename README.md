# Pip & Swap

A fast trading card game for grown-ups, with a gentle Kids Zone. One web app and two native apps:

| Folder | Platform | Stack |
|---|---|---|
| `web/` | Any modern browser, phone or desktop | Plain HTML, CSS, JavaScript (no build step) |
| `android/` | Android 8.0+ | Kotlin, Jetpack Compose |
| `ios/` | iOS 16+ (iPhone) | Swift, SwiftUI |

All three have the same screens and the same rules engine, written once per platform.
The web app is the one that runs today; the native apps have not been compiled yet.

## What is in version 0.1

**Grown-up game**
- Welcome, create account, sign in, guest play, sign out, delete account
- 4-player round against three bot traders (Nova, Rex, Juno), 4-minute or 2-minute games
- Live markets in four suits (🔥 Ember, ☀️ Sun, 🌊 Wave, 🍃 Leaf): bid, offer, buy, sell, cancel
- Results screen with the goal suit, deck counts and payouts; stats saved to your profile
- How-to-play screen

**Kids Zone** (no account, no data collected, parent gate to leave)
- Fruit Swap: a money-free swapping game with clues about the secret "Giggle Fruit"
- Story time ("The Giggle Market") and "The Swap Song", read aloud by the phone's voice
- Stars and a sticker book
- Four original characters drawn in code: Giggi, Momo, Pip and Bubbles

## The rules (grown-up game)

40 cards, four suits. One suit has 12 cards, one has 8, two have 10; nobody knows which.
Ember/Sun are the warm pair, Wave/Leaf the cool pair. The **goal suit** is the partner of the
12-card suit. Four players ante 50 chips (pot 200) and get 10 cards each. Trade while the clock
runs. At the end each goal card pays 10 from the pot and the holder of the most goal cards takes
the rest of the pot.

## Status: what has and has not been tested

- Tested: the rules engine and bots (2,000 simulated games: chips and cards always add up,
  no rejected bot actions). The same test ships in `android/app/src/test`.
- Tested: the web app. Its engine passes the same simulation under Node, and every screen was
  walked through in headless Chrome (guest play, a full round, sign up, sign in, stats, delete
  account, Kids Zone, parent gate).
- NOT yet compiled: the Android and iOS screens. They were written without an Android SDK or
  Xcode available, so expect a few compile fixes on the first build. Paste any error back to
  Claude and it can be fixed quickly.
- The native apps now have the same practice round, plain wording, play coins and prize stall
  as the web app. The Swift code was type-checked with the command-line Swift compiler (only
  the phone-only keyboard settings could not be checked); the Kotlin code has not been checked
  by any compiler.

## Run it

### Web
- **Play online:** https://mahimaverma06.github.io/pip-and-swap/
- Publish changes to that site: `./deploy-web.sh`
- Winning a round earns play coins, spent at the in-game prize stall on hats for Pip and stall
  colours. Coins have no cash value and are saved in the player's browser.
- New players: Home > "Practice round" is a one-minute guided round with no clock.
- Play locally: `cd web && python3 -m http.server 8080`, then open http://localhost:8080
  (VS Code task "Web: play locally").
- Test the rules engine: `node web/engine.test.js` (2,000 simulated games).
- Put it online: `web/` is a static site. Upload `index.html`, `styles.css`, `engine.js` and
  `app.js` to any static host (Netlify, Vercel, Cloudflare Pages, GitHub Pages). It must be
  served over https, because account passwords are hashed with the browser's Web Crypto.
- Accounts, stats, stars and stickers are saved in the player's own browser only.

### Android
1. Install Android Studio (it brings the Android SDK and a JDK). VS Code alone cannot build Android apps.
2. In VS Code: Terminal > Run Task > "Android: build debug APK"
   (or `cd android && chmod +x gradlew && ./gradlew assembleDebug`).
   If the terminal build cannot find the SDK, open the `android` folder in Android Studio once;
   it writes `local.properties` for you.
3. Run on an emulator or phone: task "Android: install on connected phone/emulator".

If Gradle sync complains about plugin versions, accept Android Studio's upgrade suggestion.

### iOS
1. Install Xcode 16 or newer from the Mac App Store (required; iOS apps cannot be built without it).
2. VS Code task "iOS: open in Xcode", pick an iPhone simulator, press Run.
3. For a real phone or the App Store: Xcode > target PipAndSwap > Signing & Capabilities > pick your Team,
   and change the bundle id `com.pipandswap.app` to one you own.

If Xcode refuses to open the project file, run `brew install xcodegen && xcodegen generate` in `ios/`.

## Needed from you before the stores

- [ ] Xcode and Android Studio installed (neither was found on this Mac)
- [ ] Google Play developer account (one-time US$25) and Apple Developer Program (US$99/year)
- [ ] Your own app id / bundle id (replace `com.pipandswap.app` in `android/app/build.gradle.kts` and in Xcode)
- [ ] Android upload keystore for signing the release bundle
- [x] A privacy policy web page: https://mahimaverma06.github.io/pip-and-swap/privacy.html
      (plain-language draft; have it reviewed before the store submissions)
- [ ] Store listing: screenshots, description, age rating answers. Because the app has a kids area,
      both stores apply their families / kids rules: no ads or tracking in Kids Zone (there are none)
- [ ] A check that the name "Pip & Swap" is free to use as a trademark in your markets. The game's
      mechanics follow a well-known public card game, but all names, art, text and code here are
      original. This is not legal advice; a short consult is worth it before launch.
- [ ] If you want real cloud accounts or online multiplayer: a Firebase project
      (`google-services.json` for Android, `GoogleService-Info.plist` for iOS)

## Known limits of v0.1 / next steps

- Accounts live only on the device (salted PBKDF2 hash, no server). Swap `ProfileStore` for Firebase Auth later.
- Bots only; no online multiplayer.
- Kids visuals are code-drawn characters and emoji with simple animation, plus the phone's
  text-to-speech voice. Studio-quality animation, music and recorded voices need an artist/animator
  (or licensed assets) and can be dropped in later.
- English only; iPhone portrait only; no tablet layout.

## Where things are

```
android/app/src/main/java/com/pipandswap/app/
  engine/   Engine.kt, Bot.kt, FruitSwap.kt     rules, bot traders, kids game (pure Kotlin)
  data/     ProfileStore.kt                      local accounts and stats
  ui/       Auth, Home, Game screens, Mascot, Theme
  kids/     KidsScreens.kt, Speaker.kt
ios/PipAndSwap/
  Engine/   Engine.swift, Bot.swift, FruitSwap.swift
  Data/     ProfileStore.swift
  UI/       AuthViews, HomeViews, GameView, Mascot, Theme
  Kids/     KidsViews.swift, Speaker.swift
web/
  index.html, styles.css                         page shell and look
  engine.js                                      rules, bots, kids game (port of the Kotlin engine)
  app.js                                         storage, screens, game loop
  engine.test.js                                 Node simulation test
```

## Licence

The source code is under the MIT License: reuse it, change it, sell it, with credit.
The name Pip & Swap, the characters (Pip, Giggi, Momo, Bubbles), the icons and the Kids Zone
stories and song are not included; a version you publish needs its own name and its own
characters and art. Full terms in [LICENSE](LICENSE).
