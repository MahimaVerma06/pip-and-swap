import SwiftUI

struct HomeView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                HStack(spacing: 12) {
                    Mascot(color: G.pip, size: 72, ears: 2, hat: model.hat)
                    VStack(alignment: .leading) {
                        Text("Hi, \(model.profile?.name ?? "Guest")!")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundColor(.white)
                        Text("Your market stall is ready. Buy low, sell high.").foregroundColor(G.dim)
                    }
                    Spacer()
                    CoinPill(coins: model.coins)
                }
                .padding(.bottom, 8)
                BigButton(title: "🎓  Practice round · learn in 1 minute", color: .white, textColor: G.ink) {
                    model.startPractice()
                }
                BigButton(title: "▶  Play  ·  4 minutes") { model.play(seconds: 240) }
                BigButton(title: "⚡  Quick game  ·  2 minutes", color: G.mint) { model.play(seconds: 120) }
                BigButton(title: "🎁  Prize stall · spend your coins", color: G.cardHi, textColor: .white) {
                    model.screen = .shop
                }
                BigButton(title: "How to play", color: G.cardHi, textColor: .white) { model.screen = .howTo }
                BigButton(title: "Profile & stats", color: G.cardHi, textColor: .white) { model.screen = .profile }
                BigButton(title: "🎈 Kids Zone", color: G.rose, textColor: .white) { model.screen = .kidsHome }
                    .padding(.top, 8)
            }
            .padding(24)
        }
    }
}

struct HowToView: View {
    @EnvironmentObject var model: AppModel

    private let steps: [(String, String)] = [
        ("Who you are", "You run a stall at the night market, next to three other traders: Nova, Rex and Juno. Everyone starts with 10 cards and 300 chips, after putting 50 chips each into a prize pot of 200."),
        ("The cards", "40 cards in four suits: 🔥 Ember, ☀️ Sun, 🌊 Wave and 🍃 Leaf. One suit has 12 cards, one has 8 and two have 10. Nobody knows which is which."),
        ("The secret prize suit", "Ember and Sun are partners; Wave and Leaf are partners. The prize suit is the partner of the 12-card suit. So if Wave is the big suit, Leaf is the prize."),
        ("Buying and selling", "Like haggling at a market. Say what you would pay for a card, or what you would sell one for, and wait for someone to agree. Or press Buy or Sell to take another trader's price straight away. Every deal wipes all the prices off the board."),
        ("Closing time", "When the clock runs out the prize suit is revealed. Each prize card pays 10 chips from the pot. Whoever holds the most prize cards wins the rest of the pot. All other cards pay nothing."),
        ("Coins and prizes", "Win a real round and you earn \(winCoins) coins, plus 1 more for every 10 chips of profit. Spend them at the prize stall on hats for Pip and new colours for your stall. They are play coins: no cash value."),
        ("Tip", "Count your cards. A suit you hold lots of is probably the big one, which makes its partner the likely prize. And watch what the others are keen to buy!"),
    ]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                BackButton { model.back() }
                Text("How to play")
                    .font(.system(size: 30, weight: .bold))
                    .foregroundColor(.white)
                BigButton(title: "🎓  Try a practice round", color: .white, textColor: G.ink) {
                    model.startPractice()
                }
                ForEach(0..<steps.count, id: \.self) { i in
                    VStack(alignment: .leading, spacing: 4) {
                        Text(steps[i].0)
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(G.accent)
                        Text(steps[i].1)
                            .font(.system(size: 15))
                            .foregroundColor(.white)
                    }
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(G.card)
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }
            }
            .padding(24)
        }
    }
}

struct ProfileView: View {
    @EnvironmentObject var model: AppModel
    @State private var confirm = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                BackButton { model.back() }
                Text("Profile")
                    .font(.system(size: 30, weight: .bold))
                    .foregroundColor(.white)
                if let p = model.profile {
                    Text(p.name)
                        .font(.system(size: 22, weight: .bold))
                        .foregroundColor(G.accent)
                    Text(p.email).foregroundColor(G.dim)
                    HStack(spacing: 12) {
                        StatCard(label: "Games", value: "\(p.games)")
                        StatCard(label: "Wins", value: "\(p.wins)")
                    }
                    HStack(spacing: 12) {
                        StatCard(label: "Total chips", value: signed(p.totalNet))
                        StatCard(label: "Best game", value: p.games == 0 ? "–" : signed(p.bestNet))
                    }
                    wallet
                    BigButton(title: "Sign out", color: G.cardHi, textColor: .white) { model.signOut() }
                        .padding(.top, 8)
                    Button("Delete my account") { confirm = true }
                        .foregroundColor(G.rose)
                        .padding(.top, 4)
                } else {
                    Text("You are playing as a guest. Create an account to keep your stats.")
                        .foregroundColor(G.dim)
                    wallet
                    BigButton(title: "Back to welcome") { model.signOut() }
                }
                PrivacyLink()
            }
            .padding(24)
        }
        .alert("Delete account?", isPresented: $confirm) {
            Button("Delete", role: .destructive) { model.signOut(delete: true) }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("Your account, stats, coins and prizes will be removed from this phone. This cannot be undone.")
        }
    }

    private var wallet: some View {
        HStack(spacing: 12) {
            StatCard(label: "Coins", value: "\(model.coins)")
            StatCard(label: "Prizes", value: "\(model.owned.count) of \(prizes.count)")
        }
    }
}

struct StatCard: View {
    let label: String
    let value: String

    var body: some View {
        VStack(alignment: .leading) {
            Text(label).font(.system(size: 13)).foregroundColor(G.dim)
            Text(value).font(.system(size: 26, weight: .bold)).foregroundColor(.white)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(G.card)
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}
