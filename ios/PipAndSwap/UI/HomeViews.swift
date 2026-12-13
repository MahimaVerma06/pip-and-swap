import SwiftUI

struct HomeView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                HStack(spacing: 12) {
                    Mascot(color: G.pip, size: 72, ears: 2)
                    VStack(alignment: .leading) {
                        Text("Hi, \(model.profile?.name ?? "Guest")!")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundColor(.white)
                        Text("Ready to trade?").foregroundColor(G.dim)
                    }
                }
                .padding(.bottom, 8)
                BigButton(title: "▶  Play  ·  4 minutes") { play(240) }
                BigButton(title: "⚡  Quick game  ·  2 minutes", color: G.mint) { play(120) }
                BigButton(title: "How to play", color: G.cardHi, textColor: .white) { model.screen = .howTo }
                BigButton(title: "Profile & stats", color: G.cardHi, textColor: .white) { model.screen = .profile }
                BigButton(title: "🎈 Kids Zone", color: G.rose, textColor: .white) { model.screen = .kidsHome }
                    .padding(.top, 8)
            }
            .padding(24)
        }
    }

    private func play(_ seconds: Int) {
        model.roundSeconds = seconds
        model.screen = .game
    }
}

struct HowToView: View {
    @EnvironmentObject var model: AppModel

    private let steps: [(String, String)] = [
        ("The deck", "40 cards in four suits: 🔥 Ember, ☀️ Sun, 🌊 Wave and 🍃 Leaf. One suit has 12 cards, one has 8 and two have 10. Nobody knows which is which."),
        ("The goal suit", "Ember and Sun are the warm pair; Wave and Leaf are the cool pair. The goal suit is the partner of the 12-card suit. So if Wave has 12 cards, Leaf is the goal."),
        ("The pot", "Four players each put 50 chips in the pot (200 total) and get 10 cards."),
        ("Trading", "While the clock runs, anyone can Bid (offer to buy a card) or Offer (to sell one) in any suit. Tap Buy or Sell to take someone's price. Every trade clears all the markets."),
        ("Scoring", "When time is up the goal suit is revealed. Each goal card pays 10 chips from the pot. Whoever holds the most goal cards wins the rest of the pot."),
        ("Tip", "Count your cards. A suit you hold lots of is probably common, which makes its partner more likely to be the goal. Watch what the others are keen to buy!"),
    ]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                BackButton { model.back() }
                Text("How to play")
                    .font(.system(size: 30, weight: .bold))
                    .foregroundColor(.white)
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
                    BigButton(title: "Sign out", color: G.cardHi, textColor: .white) { model.signOut() }
                        .padding(.top, 8)
                    Button("Delete my account") { confirm = true }
                        .foregroundColor(G.rose)
                        .padding(.top, 4)
                } else {
                    Text("You are playing as a guest. Create an account to keep your stats.")
                        .foregroundColor(G.dim)
                    BigButton(title: "Back to welcome") { model.signOut() }
                }
            }
            .padding(24)
        }
        .alert("Delete account?", isPresented: $confirm) {
            Button("Delete", role: .destructive) { model.signOut(delete: true) }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("Your account and stats will be removed from this phone. This cannot be undone.")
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
