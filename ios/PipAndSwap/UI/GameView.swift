import SwiftUI

final class GameModel: ObservableObject {
    /// The engine is plain Swift, so we bump this after every change to redraw.
    @Published var version = 0
    @Published var message = "Tap a suit, set a price, then Bid or Offer."
    @Published var selected: Suit = .ember
    @Published var price = 5

    private(set) var game: Game
    private var bots: [Bot] = [Bot(id: 1), Bot(id: 2), Bot(id: 3)]
    private var timer: Timer?
    private let playerName: String
    private let roundSeconds: Int
    private let onFinished: (Int, Bool) -> Void
    private var reported = false

    init(playerName: String, roundSeconds: Int, onFinished: @escaping (Int, Bool) -> Void) {
        self.playerName = playerName
        self.roundSeconds = roundSeconds
        self.onFinished = onFinished
        game = Game(names: [playerName, "Nova", "Rex", "Juno"], roundSeconds: roundSeconds)
    }

    func start() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in
            self?.step()
        }
    }

    func stop() {
        timer?.invalidate()
        timer = nil
    }

    func newRound() {
        game = Game(names: [playerName, "Nova", "Rex", "Juno"], roundSeconds: roundSeconds)
        reported = false
        message = "Tap a suit, set a price, then Bid or Offer."
        version += 1
        start()
    }

    private func step() {
        for b in bots where Double.random(in: 0..<1) < 0.35 {
            b.act(game: game)
        }
        game.tick()
        version += 1
        if game.finished && !reported {
            reported = true
            stop()
            let me = game.payouts[0]
            let best = game.payouts.map { $0.net }.max() ?? 0
            onFinished(me.net, me.net == best)
        }
    }

    func who(_ i: Int) -> String {
        i == 0 ? "You" : game.players[i].name
    }

    func handle(_ result: ActionResult) {
        switch result {
        case .ok:
            message = "Quote posted."
        case .traded(let t):
            message = "\(who(t.buyer)) bought \(t.suit.emoji) from \(who(t.seller)) at \(t.price)."
        case .rejected(let reason):
            message = reason
        }
        version += 1
    }

    func select(_ suit: Suit) {
        selected = suit
        if let last = game.lastPrice(suit) { price = last }
    }

    func cancelMine() {
        game.cancelAll(player: 0)
        message = "Your quotes were cancelled."
        version += 1
    }
}

struct GameView: View {
    @StateObject private var vm: GameModel
    private let onExit: () -> Void

    init(playerName: String, roundSeconds: Int, onFinished: @escaping (Int, Bool) -> Void, onExit: @escaping () -> Void) {
        _vm = StateObject(wrappedValue: GameModel(playerName: playerName, roundSeconds: roundSeconds, onFinished: onFinished))
        self.onExit = onExit
    }

    var body: some View {
        let game = vm.game
        let me = game.players[0]
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 8) {
                    pill(String(format: "⏱ %d:%02d", game.secondsLeft / 60, game.secondsLeft % 60), G.accent)
                    pill("Chips \(me.chips)", G.mint)
                    pill("Pot \(game.pot)", G.dim)
                    Spacer()
                    Button(action: onExit) {
                        Text("✕").font(.system(size: 20)).foregroundColor(G.dim).padding(8)
                    }
                }

                HStack(spacing: 8) {
                    ForEach(1..<4, id: \.self) { i in
                        let p = game.players[i]
                        VStack(spacing: 2) {
                            Text(p.name).font(.system(size: 15, weight: .bold)).foregroundColor(.white)
                            Text("\(p.chips) chips").font(.system(size: 12)).foregroundColor(G.dim)
                            Text("\(p.cardCount) cards").font(.system(size: 12)).foregroundColor(G.dim)
                        }
                        .padding(10)
                        .frame(maxWidth: .infinity)
                        .background(G.card)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                }

                if game.finished {
                    results(game)
                } else {
                    ForEach(Suit.allCases, id: \.self) { s in
                        suitRow(s, game: game, held: me.hand[s.rawValue])
                    }
                    quotePanel(game)
                    Text(vm.message).font(.system(size: 14)).foregroundColor(G.accent)
                    Text("Recent trades").font(.system(size: 13)).foregroundColor(G.dim)
                    ForEach(Array(game.trades.suffix(5).reversed())) { t in
                        Text("\(vm.who(t.buyer)) bought \(t.suit.emoji) from \(vm.who(t.seller)) at \(t.price)")
                            .font(.system(size: 13))
                            .foregroundColor(.white)
                    }
                }
            }
            .padding(16)
        }
        .onAppear { vm.start() }
        .onDisappear { vm.stop() }
    }

    private func pill(_ text: String, _ color: Color) -> some View {
        Text(text)
            .font(.system(size: 15, weight: .bold))
            .foregroundColor(color)
            .padding(.horizontal, 12)
            .padding(.vertical, 6)
            .background(G.card)
            .clipShape(Capsule())
    }

    private func suitRow(_ s: Suit, game: Game, held: Int) -> some View {
        let color = suitColor(s)
        let bid = game.bids[s.rawValue]
        let offer = game.offers[s.rawValue]
        let canSell = bid != nil && bid?.player != 0 && held > 0
        let canBuy = offer != nil && offer?.player != 0
        return HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text("\(s.emoji) \(s.label)").font(.system(size: 15, weight: .bold)).foregroundColor(color)
                Text("You hold \(held)").font(.system(size: 12)).foregroundColor(.white)
            }
            .frame(width: 86, alignment: .leading)
            quoteButton(
                label: bid == nil ? "No bid" : "Sell \(bid!.price)",
                sub: bid == nil ? "" : "bid: \(vm.who(bid!.player))",
                enabled: canSell, color: G.rose
            ) { vm.handle(game.sell(player: 0, suit: s)) }
            quoteButton(
                label: offer == nil ? "No offer" : "Buy \(offer!.price)",
                sub: offer == nil ? "" : "offer: \(vm.who(offer!.player))",
                enabled: canBuy, color: G.mint
            ) { vm.handle(game.buy(player: 0, suit: s)) }
        }
        .padding(10)
        .background(G.card)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(vm.selected == s ? color : Color.clear, lineWidth: 2)
        )
        .contentShape(Rectangle())
        .onTapGesture { vm.select(s) }
    }

    private func quoteButton(label: String, sub: String, enabled: Bool, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 1) {
                Text(label).font(.system(size: 14, weight: .bold)).foregroundColor(enabled ? color : G.dim)
                if !sub.isEmpty {
                    Text(sub).font(.system(size: 10)).foregroundColor(G.dim)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 48)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(enabled ? color : G.cardHi, lineWidth: 1)
            )
        }
        .disabled(!enabled)
    }

    private func quotePanel(_ game: Game) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text("Your price for \(vm.selected.emoji) \(vm.selected.label)")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.white)
                Spacer()
                stepButton("−") { vm.price = max(1, vm.price - 1) }
                Text("\(vm.price)")
                    .font(.system(size: 24, weight: .black))
                    .foregroundColor(G.accent)
                    .frame(width: 48)
                stepButton("+") { vm.price = min(Game.maxPrice, vm.price + 1) }
            }
            HStack(spacing: 8) {
                BigButton(title: "Bid \(vm.price)", color: G.mint) {
                    vm.handle(game.bid(player: 0, suit: vm.selected, price: vm.price))
                }
                BigButton(title: "Offer \(vm.price)", color: G.rose, textColor: .white) {
                    vm.handle(game.offer(player: 0, suit: vm.selected, price: vm.price))
                }
            }
            Button("Cancel my quotes") { vm.cancelMine() }
                .foregroundColor(G.dim)
        }
        .padding(12)
        .background(G.cardHi)
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }

    private func stepButton(_ label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 22))
                .foregroundColor(.white)
                .frame(width: 44, height: 44)
                .background(G.card)
                .clipShape(RoundedRectangle(cornerRadius: 12))
        }
    }

    private func results(_ game: Game) -> some View {
        let goal = game.goal
        let mine = game.payouts.first?.net ?? 0
        let best = game.payouts.map { $0.net }.max() ?? 0
        let deck = Suit.allCases.map { "\($0.emoji) \(game.deckCounts[$0.rawValue])" }.joined(separator: "   ")
        return VStack(alignment: .leading, spacing: 10) {
            Text(mine == best ? "🏆 You won the round!" : "Round over")
                .font(.system(size: 26, weight: .black))
                .foregroundColor(G.accent)
            Text("The goal suit was \(goal.emoji) \(goal.label)")
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(suitColor(goal))
            Text("Deck: \(deck)").foregroundColor(G.dim)
            ForEach(game.payouts.sorted { $0.net > $1.net }) { p in
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(vm.who(p.player)).font(.system(size: 16, weight: .bold)).foregroundColor(.white)
                        Text("\(p.goalCards) goal cards · \(p.cardPay) + bonus \(p.bonus)")
                            .font(.system(size: 12))
                            .foregroundColor(G.dim)
                    }
                    Spacer()
                    Text(signed(p.net))
                        .font(.system(size: 20, weight: .black))
                        .foregroundColor(p.net >= 0 ? G.mint : G.rose)
                }
                .padding(12)
                .background(G.card)
                .clipShape(RoundedRectangle(cornerRadius: 14))
            }
            BigButton(title: "Play again") { vm.newRound() }
            BigButton(title: "Home", color: G.cardHi, textColor: .white, action: onExit)
        }
    }
}
