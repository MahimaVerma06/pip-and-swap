import SwiftUI

enum Screen {
    case welcome, signIn, signUp, home, game, howTo, profile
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
    @Published var kidsStars: Int
    @Published var kidsStickers: [String]

    init() {
        let store = ProfileStore()
        self.store = store
        let p = store.current()
        profile = p
        screen = p == nil ? .welcome : .home
        kidsStars = store.kidsStars()
        kidsStickers = store.kidsStickers()
    }

    var grownUpRoot: Screen { (profile != nil || guest) ? .home : .welcome }

    func back() {
        speaker.stop()
        switch screen {
        case .signIn, .signUp: screen = .welcome
        case .game, .howTo, .profile: screen = .home
        case .kidsHome: screen = .parentGate
        case .parentGate, .kidsGame, .kidsStory, .kidsSong, .kidsStickers: screen = .kidsHome
        default: break
        }
    }

    func signIn(email: String, password: String) -> String? {
        let err = store.signIn(email: email, password: password)
        if err == nil {
            profile = store.current()
            screen = .home
        }
        return err
    }

    func signUp(name: String, email: String, password: String) -> String? {
        let err = store.signUp(name: name, email: email, password: password)
        if err == nil {
            profile = store.current()
            screen = .home
        }
        return err
    }

    func signOut(delete: Bool = false) {
        if delete { store.deleteAccount() } else { store.signOut() }
        profile = nil
        guest = false
        screen = .welcome
    }

    func recordGame(net: Int, won: Bool) {
        store.recordGame(net: net, won: won)
        profile = store.current()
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
            content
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
                onFinished: { net, won in model.recordGame(net: net, won: won) },
                onExit: { model.back() }
            )
        case .howTo: HowToView()
        case .profile: ProfileView()
        case .kidsHome: KidsHomeView()
        case .kidsGame: FruitSwapView()
        case .kidsStory: StoryView(title: "The Giggle Market", pages: KidsStories.market)
        case .kidsSong: StoryView(title: "The Swap Song", pages: KidsStories.song)
        case .kidsStickers: StickerBookView()
        case .parentGate: ParentGateView()
        }
    }
}
