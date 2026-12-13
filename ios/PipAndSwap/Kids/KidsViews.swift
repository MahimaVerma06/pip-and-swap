import SwiftUI

let kidsStickerSet = ["🦄", "🚀", "🌈", "🐳", "🦖", "🎈", "🍭", "🐝", "🦋", "🎨", "🏆", "🌟"]

struct StoryPage {
    let text: String
    let cast: [Int]
}

/// Original Pip & Swap stories. cast: 0 Giggi, 1 Momo, 2 Pip, 3 Bubbles
enum KidsStories {
    static let market = [
        StoryPage(text: "Welcome to the Giggle Market! This is Giggi. Giggi loves fruit, and loves to share.", cast: [0]),
        StoryPage(text: "Every morning, friends bring baskets of fruit. Momo has strawberries. Pip has oranges. Bubbles has grapes and kiwis.", cast: [1, 2, 3]),
        StoryPage(text: "One fruit each day is the secret Giggle Fruit. Nobody knows which one! Giggi only whispers little clues.", cast: [0]),
        StoryPage(text: "Friends swap fruit with each other. I will give you my orange for your kiwi! You can say yes, or no thank you.", cast: [2, 3]),
        StoryPage(text: "Listen to the clues and think. Which fruit could be the Giggle Fruit? Try to collect lots of it!", cast: [0, 1]),
        StoryPage(text: "When the bell rings, the Giggle Fruit is revealed, and everybody giggles! Swapping is fun when everyone is happy. Ready to play?", cast: [0, 1, 2, 3]),
    ]
    static let song = [
        StoryPage(text: "Swap, swap, swap with me, one for you and one for me!", cast: [0, 1]),
        StoryPage(text: "Strawberry red and orange bright, trade them left and trade them right!", cast: [1, 2]),
        StoryPage(text: "Grapes go pop and kiwis roll, filling up my basket bowl!", cast: [3, 0]),
        StoryPage(text: "Share a smile and shout hooray, Giggle Fruit will save the day!", cast: [0, 1, 2, 3]),
    ]
}

struct KidsBackground: View {
    var body: some View {
        LinearGradient(
            colors: [Color(hex: 0x8EE3FF), Color(hex: 0xD9F7FF), Color(hex: 0xFFF3B0)],
            startPoint: .top, endPoint: .bottom
        )
        .ignoresSafeArea()
    }
}

private func kidsTitle(_ text: String) -> some View {
    Text(text)
        .font(.system(size: 32, weight: .black))
        .foregroundColor(G.ink)
        .multilineTextAlignment(.center)
}

struct KidsHomeView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                HStack(alignment: .bottom, spacing: 0) {
                    CastMascot(who: 1, size: 60)
                    CastMascot(who: 0, size: 100)
                    CastMascot(who: 2, size: 60)
                    CastMascot(who: 3, size: 60)
                }
                .padding(.top, 16)
                kidsTitle("Giggle Market")
                Text("⭐ \(model.kidsStars) stars")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(G.ink)
                BigButton(title: "🍓  Fruit Swap game", color: Color(hex: 0xFF6B8B), textColor: .white) { model.screen = .kidsGame }
                BigButton(title: "📖  Story time", color: Color(hex: 0x7C5CFF), textColor: .white) { model.screen = .kidsStory }
                BigButton(title: "🎵  The Swap Song", color: Color(hex: 0x22B8A7), textColor: .white) { model.screen = .kidsSong }
                BigButton(title: "🌟  My stickers", color: Color(hex: 0xFF9F1C), textColor: .white) { model.screen = .kidsStickers }
                Button("🔒 Grown-ups") { model.screen = .parentGate }
                    .foregroundColor(G.ink)
                    .padding(.top, 8)
            }
            .padding(24)
        }
    }
}

struct StoryView: View {
    @EnvironmentObject var model: AppModel
    let title: String
    let pages: [StoryPage]
    @State private var page = 0

    var body: some View {
        let current = pages[page]
        VStack(spacing: 12) {
            BackButton(color: G.ink) { model.back() }
            kidsTitle(title)
            Spacer()
            HStack(alignment: .bottom, spacing: 6) {
                ForEach(current.cast, id: \.self) { c in
                    CastMascot(who: c, size: current.cast.count > 2 ? 76 : 120)
                }
            }
            Text(current.text)
                .font(.system(size: 22, weight: .bold))
                .foregroundColor(G.ink)
                .multilineTextAlignment(.center)
                .padding(20)
                .frame(maxWidth: .infinity)
                .background(Color.white)
                .clipShape(RoundedRectangle(cornerRadius: 24))
            Spacer()
            Text("\(page + 1) / \(pages.count)").foregroundColor(G.ink)
            HStack(spacing: 10) {
                BigButton(title: "◀", color: .white, textColor: G.ink, enabled: page > 0) { go(page - 1) }
                BigButton(title: "🔊", color: Color(hex: 0xFF9F1C), textColor: .white) { model.speaker.say(current.text) }
                if page < pages.count - 1 {
                    BigButton(title: "▶", color: Color(hex: 0x7C5CFF), textColor: .white) { go(page + 1) }
                } else {
                    BigButton(title: "Done", color: Color(hex: 0x22B8A7), textColor: .white) { model.back() }
                }
            }
        }
        .padding(24)
        .onAppear { model.speaker.say(pages[page].text) }
    }

    private func go(_ to: Int) {
        guard to >= 0, to < pages.count else { return }
        page = to
        model.speaker.say(pages[to].text)
    }
}

struct FruitSwapView: View {
    @EnvironmentObject var model: AppModel
    @State private var game = FruitSwap()
    @State private var sticker = kidsStickerSet.randomElement() ?? "🌟"
    /// The engine is a plain class, so we bump this after every change to redraw.
    @State private var version = 0

    private let friendColors = [G.momo, G.pip, G.bubbles]

    private var clueText: String {
        var s = "Psst! The Giggle Fruit is not the \(FruitSwap.names[game.clues[0]])"
        if game.cluesShown > 1 { s += ", and not the \(FruitSwap.names[game.clues[1]])" }
        return s + "!"
    }

    var body: some View {
        let _ = version
        ScrollView {
            VStack(spacing: 12) {
                HStack {
                    BackButton(color: G.ink) { model.back() }
                    if !game.finished {
                        Text("Swap \(game.turn + 1) of \(FruitSwap.turns)")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(G.ink)
                            .fixedSize()
                    }
                }

                HStack(spacing: 10) {
                    CastMascot(who: 0, size: 64)
                    Text(clueText)
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(G.ink)
                    Spacer(minLength: 0)
                }
                .padding(12)
                .background(Color.white)
                .clipShape(RoundedRectangle(cornerRadius: 24))

                if let offer = game.offer, !game.finished {
                    VStack(spacing: 8) {
                        Mascot(color: friendColors[offer.friend], size: 96, ears: offer.friend + 1)
                        Text("\(FruitSwap.friendNames[offer.friend]) says: swap with me?")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(G.ink)
                        HStack(spacing: 14) {
                            VStack {
                                Text(FruitSwap.fruits[offer.give]).font(.system(size: 56))
                                Text("you get").foregroundColor(G.ink)
                            }
                            Text("⇄").font(.system(size: 34)).foregroundColor(G.ink)
                            VStack {
                                Text(FruitSwap.fruits[offer.want]).font(.system(size: 56))
                                Text("you give").foregroundColor(G.ink)
                            }
                        }
                        HStack(spacing: 10) {
                            BigButton(title: "👍 Swap!", color: Color(hex: 0x22B8A7), textColor: .white) { answer(true) }
                            BigButton(title: "No thanks", color: .white, textColor: G.ink) { answer(false) }
                        }
                    }
                    .padding(16)
                    .background(Color(hex: 0xFFFBEA))
                    .clipShape(RoundedRectangle(cornerRadius: 24))
                }

                if game.finished {
                    Celebration(stars: game.stars)
                    Text("The Giggle Fruit was \(FruitSwap.fruits[game.giggle])!")
                        .font(.system(size: 24, weight: .black))
                        .foregroundColor(G.ink)
                    Text("You collected \(game.giggleCount). New sticker: \(sticker)")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(G.ink)
                    BigButton(title: "Play again", color: Color(hex: 0xFF6B8B), textColor: .white) { restart() }
                }

                Text("Your basket")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(G.ink)
                HStack {
                    ForEach(Array(game.basket.sorted().enumerated()), id: \.offset) { item in
                        Text(FruitSwap.fruits[item.element])
                            .font(.system(size: 36))
                            .frame(maxWidth: .infinity)
                    }
                }
                .padding(12)
                .background(Color.white)
                .clipShape(RoundedRectangle(cornerRadius: 24))
            }
            .padding(20)
        }
        .onAppear { model.speaker.say(clueText) }
    }

    private func answer(_ accept: Bool) {
        let before = game.cluesShown
        game.answer(accept: accept)
        version += 1
        if game.finished {
            model.kidsReward(stars: game.stars, sticker: sticker)
            model.speaker.say("The Giggle Fruit was the \(FruitSwap.names[game.giggle])! You got \(game.stars) stars!")
        } else if game.cluesShown != before {
            model.speaker.say(clueText)
        }
    }

    private func restart() {
        game = FruitSwap()
        sticker = kidsStickerSet.randomElement() ?? "🌟"
        version += 1
        model.speaker.say(clueText)
    }
}

struct Celebration: View {
    let stars: Int
    @State private var big = false

    var body: some View {
        HStack(spacing: 8) {
            ForEach(0..<3, id: \.self) { i in
                Text(i < stars ? "⭐" : "☆")
                    .font(.system(size: 56))
                    .foregroundColor(G.ink)
                    .scaleEffect(i < stars ? (big ? 1.15 : 0.85) : 1)
            }
        }
        .onAppear {
            withAnimation(.easeInOut(duration: 0.45).repeatForever(autoreverses: true)) {
                big = true
            }
        }
    }
}

struct StickerBookView: View {
    @EnvironmentObject var model: AppModel
    private let columns = [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())]

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                BackButton(color: G.ink) { model.back() }
                kidsTitle("My stickers")
                Text("⭐ \(model.kidsStars) stars")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(G.ink)
                LazyVGrid(columns: columns, spacing: 12) {
                    ForEach(kidsStickerSet, id: \.self) { s in
                        let owned = model.kidsStickers.contains(s)
                        Text(owned ? s : "?")
                            .font(.system(size: 44))
                            .foregroundColor(G.ink)
                            .frame(maxWidth: .infinity, minHeight: 96)
                            .background(Color.white.opacity(owned ? 1 : 0.35))
                            .clipShape(RoundedRectangle(cornerRadius: 20))
                    }
                }
                Text("Play Fruit Swap to win more!").foregroundColor(G.ink)
            }
            .padding(24)
        }
    }
}

struct ParentGateView: View {
    @EnvironmentObject var model: AppModel
    @State private var a = Int.random(in: 6...9)
    @State private var b = Int.random(in: 6...9)
    @State private var answer = ""
    @State private var wrong = false

    var body: some View {
        VStack(spacing: 14) {
            Spacer()
            kidsTitle("Grown-ups only")
            Text("To leave Kids Zone, please answer:")
                .font(.system(size: 18))
                .foregroundColor(G.ink)
            Text("\(a) × \(b) = ?")
                .font(.system(size: 36, weight: .black))
                .foregroundColor(G.ink)
            TextField("", text: $answer)
                .keyboardType(.numberPad)
                .multilineTextAlignment(.center)
                .font(.system(size: 28, weight: .bold))
                .foregroundColor(G.ink)
                .padding(12)
                .background(Color.white)
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .frame(width: 160)
            if wrong {
                Text("Not quite. Try again.")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(Color(hex: 0xD7263D))
            }
            BigButton(title: "Continue", color: Color(hex: 0x7C5CFF), textColor: .white) {
                if Int(answer) == a * b {
                    model.screen = model.grownUpRoot
                } else {
                    wrong = true
                }
            }
            BigButton(title: "Back to Kids Zone", color: .white, textColor: G.ink) { model.screen = .kidsHome }
            Spacer()
        }
        .padding(24)
    }
}
