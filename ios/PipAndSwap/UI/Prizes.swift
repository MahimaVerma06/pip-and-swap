import SwiftUI

// Play coins and the prize stall. Coins are won in real rounds and swapped for looks:
// hats for Pip and stall colours. They have no cash value and cannot be bought.

struct Prize: Identifiable {
    let id: String
    /// "hat" or "stall"
    let kind: String
    let value: String
    let name: String
    let price: Int
}

let winCoins = 10
let practiceCoins = 5
let privacyURL = "https://mahimaverma06.github.io/pip-and-swap/privacy.html"

let prizes: [Prize] = [
    Prize(id: "hat-party", kind: "hat", value: "party", name: "Party hat", price: 15),
    Prize(id: "hat-top", kind: "hat", value: "top", name: "Top hat", price: 40),
    Prize(id: "hat-crown", kind: "hat", value: "crown", name: "Crown", price: 80),
    Prize(id: "stall-ocean", kind: "stall", value: "ocean", name: "Ocean stall", price: 25),
    Prize(id: "stall-sunset", kind: "stall", value: "sunset", name: "Sunset stall", price: 25),
    Prize(id: "stall-forest", kind: "stall", value: "forest", name: "Forest stall", price: 25),
]

/// Coins for a finished real round: 10 for the win, plus 1 for every 10 chips of profit.
func coinsFor(net: Int, won: Bool) -> Int {
    won ? winCoins + max(0, net / 10) : 0
}

struct CoinIcon: View {
    var size: CGFloat = 18

    var body: some View {
        let edge = Color(hex: 0xE0A100)
        ZStack {
            Circle().fill(Color(hex: 0xFFC53D))
            Circle().strokeBorder(edge, lineWidth: size * 0.1)
            Circle().stroke(edge, lineWidth: size * 0.08).frame(width: size * 0.45, height: size * 0.45)
        }
        .frame(width: size, height: size)
    }
}

struct CoinPill: View {
    let coins: Int

    var body: some View {
        HStack(spacing: 6) {
            CoinIcon()
            Text("\(coins)").font(.system(size: 15, weight: .bold)).foregroundColor(G.accent)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .background(G.card)
        .clipShape(Capsule())
    }
}

/// Opens the privacy policy web page in the phone's browser.
struct PrivacyLink: View {
    var body: some View {
        if let url = URL(string: privacyURL) {
            Link("Privacy policy", destination: url)
                .font(.system(size: 13))
                .tint(G.accent)
        }
    }
}

struct PrizeStallView: View {
    @EnvironmentObject var model: AppModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                BackButton { model.back() }
                HStack {
                    Text("Prize stall")
                        .font(.system(size: 30, weight: .bold))
                        .foregroundColor(.white)
                    Spacer()
                    CoinPill(coins: model.coins)
                }
                Text("Win a round to earn coins, then swap them for prizes here.")
                    .foregroundColor(G.dim)

                heading("Hats for Pip")
                ForEach(prizes.filter { $0.kind == "hat" }) { p in
                    row(p, owned: model.owned.contains(p.id), inUse: model.hat == p.value)
                }

                heading("Stall colours")
                row(
                    Prize(id: "stall-gold", kind: "stall", value: "gold", name: "Golden stall", price: 0),
                    owned: true, inUse: model.stall == "gold"
                )
                ForEach(prizes.filter { $0.kind == "stall" }) { p in
                    row(p, owned: model.owned.contains(p.id), inUse: model.stall == p.value)
                }

                Text("Coins are play coins. They have no cash value and can only be spent in this game.")
                    .font(.system(size: 12))
                    .foregroundColor(G.dim)
            }
            .padding(24)
        }
    }

    private func heading(_ text: String) -> some View {
        Text(text).font(.system(size: 18, weight: .bold)).foregroundColor(.white).padding(.top, 4)
    }

    private func row(_ prize: Prize, owned: Bool, inUse: Bool) -> some View {
        HStack(spacing: 12) {
            preview(prize)
            VStack(alignment: .leading, spacing: 2) {
                Text(prize.name).font(.system(size: 16, weight: .bold)).foregroundColor(.white)
                if owned {
                    Text("Yours").font(.system(size: 12)).foregroundColor(G.dim)
                } else {
                    HStack(spacing: 4) {
                        CoinIcon(size: 14)
                        Text("\(prize.price)").font(.system(size: 12)).foregroundColor(G.dim)
                    }
                }
            }
            Spacer()
            action(prize, owned: owned, inUse: inUse)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(G.card)
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    @ViewBuilder
    private func preview(_ prize: Prize) -> some View {
        if prize.kind == "hat" {
            Mascot(color: G.pip, size: 56, ears: 2, bounce: false, hat: prize.value)
        } else {
            let palette = G.stalls[prize.value] ?? G.defaultPalette
            ZStack(alignment: .bottom) {
                RoundedRectangle(cornerRadius: 14).fill(palette.night)
                RoundedRectangle(cornerRadius: 14).strokeBorder(Color.white.opacity(0.2), lineWidth: 2)
                RoundedRectangle(cornerRadius: 6).fill(palette.accent).frame(height: 12).padding(8)
            }
            .frame(width: 56, height: 56)
        }
    }

    @ViewBuilder
    private func action(_ prize: Prize, owned: Bool, inUse: Bool) -> some View {
        if !owned && model.coins >= prize.price {
            smallButton("Get it", color: G.mint, textColor: G.night) { model.redeem(prize) }
        } else if !owned {
            Text("Need \(prize.price - model.coins) more").font(.system(size: 12)).foregroundColor(G.dim)
        } else if inUse && prize.kind == "hat" {
            smallButton("Take off", color: G.cardHi, textColor: .white) { model.use(kind: "hat", value: "") }
        } else if inUse {
            Text("In use").font(.system(size: 15, weight: .bold)).foregroundColor(G.mint)
        } else {
            smallButton("Use", color: G.accent, textColor: G.night) { model.use(kind: prize.kind, value: prize.value) }
        }
    }

    private func smallButton(_ title: String, color: Color, textColor: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(textColor)
                .padding(.horizontal, 18)
                .frame(minHeight: 44)
                .background(color)
                .clipShape(RoundedRectangle(cornerRadius: 14))
        }
    }
}
