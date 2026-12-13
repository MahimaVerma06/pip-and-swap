import SwiftUI

enum Screen {
    case welcome, signIn, signUp, home, game, howTo, profile, shop
    case kidsHome, kidsGame, kidsStory, kidsSong, kidsStickers, parentGate

    var isKids: Bool {
        switch self {
        case .kidsHome, .kidsGame, .kidsStory, .kidsSong, .kidsStickers, .parentGate: return true
        default: return false
        }
    }
}

final class AppModel: ObservableObject {
    let store: ProfileStore
    let speaker = Speaker()

    @Published var screen: Screen
    @Published var profile: Profile?
    @Published var guest = false
    @Published var roundSeconds = 240
    /// True while the game screen is running the guided practice round.
    @Published var practice = false
    @Published var kidsStars: Int
    @Published var kidsStickers: [String]

    // The wallet of whoever is playing: the signed-in account, or the guest on this phone.
    @Published var coins: Int
    @Published var owned: [String]
    @Published var stall: String
    @Published var hat: String

    init() {
        let store = ProfileStore()
        self.store = store
        let p = store.current()
        profile = p
        screen = p == nil ? .welcome : .home
        kidsStars = store.kidsStars()
        kidsStickers = store.kidsStickers()
        coins = store.coins()
        owned = store.owned()
        stall = store.stall()
        hat = store.hat()
        G.stall = stall
    }

    var grownUpRoot: Screen { (profile != nil || guest) ? .home : .welcome }

    func back() {
        speaker.stop()
        switch screen {
        case .signIn, .signUp: screen = .welcome
        case .game, .howTo, .profile, .shop: screen = .home
        case .kidsHome: screen = .parentGate
        case .parentGate, .kidsGame, .kidsStory, .kidsSong, .kidsStickers: screen = .kidsHome
        default: break
        }
    }

    /// Re-read coins, prizes and the look in use. Call after the account changes and after
    /// coins are earned or spent.
    func syncWallet() {
        coins = store.coins()
        owned = store.owned()
        hat = store.hat()
        G.stall = store.stall()
        stall = G.stall
    }

    func signIn(email: String, password: String) -> String? {
        let err = store.signIn(email: email, password: password)
        if err == nil {
            profile = store.current()
            syncWallet()
            screen = .home
        }
        return err
    }

    func signUp(name: String, email: String, password: String) -> String? {
        let err = store.signUp(name: name, email: email, password: password)
        if err == nil {
            profile = store.current()
            syncWallet()
            screen = .home
        }
        return err
    }

    func signOut(delete: Bool = false) {
        if delete { store.deleteAccount() } else { store.signOut() }
        profile = nil
        guest = false
        syncWallet()
        screen = .welcome
    }

    func play(seconds: Int) {
        practice = false
        roundSeconds = seconds
        screen = .game
    }

    func startPractice() {
        practice = true
        screen = .game
    }

    /// A real round ended: save the stats and pay out coins. Returns the coins earned.
    func finishRound(net: Int, won: Bool) -> Int {
        store.recordGame(net: net, won: won)
        profile = store.current()
        let earned = coinsFor(net: net, won: won)
        if earned > 0 { store.addCoins(earned) }
        syncWallet()
        return earned
    }

    /// The practice round ended. It pays a small welcome reward, once.
    func finishPractice() -> Int {
        let earned = store.once("practiceReward") ? practiceCoins : 0
        if earned > 0 { store.addCoins(earned) }
        syncWallet()
        return earned
    }

    func redeem(_ prize: Prize) {
        if store.redeem(id: prize.id, price: prize.price) {
            store.use(kind: prize.kind, value: prize.value)
        }
        syncWallet()
    }

    func use(kind: String, value: String) {
        store.use(kind: kind, value: value)
        syncWallet()
    }

    func kidsReward(stars: Int, sticker: String) {
        store.addKidsReward(stars: stars, sticker: sticker)
        kidsStars = store.kidsStars()
        kidsStickers = store.kidsStickers()
    }
}

@main
struct PipAndSwapApp: App {
    @StateObject private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(model)
                .preferredColorScheme(.dark)
        }
    }
}

struct RootView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ZStack {
            if model.screen.isKids {
                KidsBackground()
            } else {
                G.night.ignoresSafeArea()
            }
            // Colours come from G, which SwiftUI cannot watch. Rebuilding the screen when the
            // stall colour changes makes every view pick up the new palette.
            content.id(model.stall)
        }
    }

    @ViewBuilder
    private var content: some View {
        switch model.screen {
        case .welcome: WelcomeView()
        case .signIn: SignInView()
        case .signUp: SignUpView()
        case .home: HomeView()
        case .game:
            GameView(
                playerName: model.profile?.name ?? "You",
                roundSeconds: model.roundSeconds,
                practice: model.practice,
                onFinished: { net, won in model.finishRound(net: net, won: won) },
                onPracticeFinished: { model.finishPractice() },
                onPlayReal: { model.play(seconds: 240) },
                onExit: { model.back() }
            )
            // Leaving the practice round for a real one starts a fresh game screen.
            .id(model.practice)
        case .howTo: HowToView()
        case .profile: ProfileView()
        case .shop: PrizeStallView()
        case .kidsHome: KidsHomeView()
        case .kidsGame: FruitSwapView()
        case .kidsStory: StoryView(title: "The Giggle Market", pages: KidsStories.market)
        case .kidsSong: StoryView(title: "The Swap Song", pages: KidsStories.song)
        case .kidsStickers: StickerBookView()
        case .parentGate: ParentGateView()
        }
    }
}
