import SwiftUI

private let startMessage = "Tap a suit, set a price, then say what you will pay or sell for."

/// One step of the practice round. The coach (Pip) says `text`. The player moves on either
/// with a button labelled `next`, or by making the one move named in `allow`
/// ("buy:Leaf", "bid" or "offer"). Suits in `mark` are outlined.
struct Lesson {
    let text: String
    var next: String? = nil
    var allow: String? = nil
    var mark: [Suit] = []
}

// Wave is the 12-card suit in the practice deal, so its partner Leaf is the prize.
private let lessons: [Lesson] = [
    Lesson(
        text: "Welcome to the night market! You run a stall. You start with 300 chips and 10 cards. Nova, Rex and Juno run stalls too. This is a practice round: no clock, nothing to lose.",
        next: "Show me"
    ),
    Lesson(
        text: "At closing time one secret prize suit pays 10 chips a card. The clue is in your hand: you hold 5 🌊 Wave, so Wave is probably the biggest suit. The prize is the partner of the biggest suit, and the partner of Wave is 🍃 Leaf. So collect Leaf!",
        next: "Got it",
        mark: [.wave, .leaf]
    ),
    Lesson(
        text: "Juno is selling a 🍃 Leaf for 6. It should pay 10 at closing, so that is a bargain. Press \"Buy · 6\".",
        allow: "buy:Leaf"
    ),
    Lesson(
        text: "One more Leaf for you. Now sell what you do not need. 🌊 Wave probably pays nothing, so put one up for sale: press \"I'll sell for 4\".",
        allow: "offer"
    ),
    Lesson(
        text: "Rex bought your Wave: 4 chips for a card worth nothing. Now name your own buying price. Press \"I'll pay 5\" for a 🍃 Leaf and see who bites.",
        allow: "bid"
    ),
    Lesson(
        text: "Nova sold you a Leaf, so you hold 4. Now Rex wants one and will pay 7. Tempting! But Leaf should pay 10, and whoever holds the most prize cards wins the rest of the pot. Sometimes the best trade is no trade.",
        next: "Keep my Leaf"
    ),
    Lesson(
        text: "Closing bell! 🍃 Leaf was the prize. Your 4 Leaf paid 40 chips, and you held the most, so the rest of the pot is yours too. That is the whole game: guess the prize suit, buy it cheap, sell the rest."
    ),
]

final class GameModel: ObservableObject {
    /// The engine is plain Swift, so we bump this after every change to redraw.
    @Published var version = 0
    @Published var message: String
    @Published var selected: Suit
    @Published var price = 5
    /// Which lesson of the practice round is showing.
    @Published var lessonIndex = 0
    /// Coins won in the round that just finished.
    @Published var earned = 0

    /// True for the guided practice round: fixed hands, no clock, one move at a time.
    let practice: Bool
    private(set) var game: Game
    private var bots: [Bot] = [Bot(id: 1), Bot(id: 2), Bot(id: 3)]
    private var timer: Timer?
    private let playerName: String
    private let roundSeconds: Int
    private let onFinished: (Int, Bool) -> Int
    private let onPracticeFinished: () -> Int
    private var reported = false

    init(
        playerName: String,
        roundSeconds: Int,
        practice: Bool,
        onFinished: @escaping (Int, Bool) -> Int,
        onPracticeFinished: @escaping () -> Int
    ) {
        self.playerName = playerName
        self.roundSeconds = roundSeconds
        self.practice = practice
        self.onFinished = onFinished
        self.onPracticeFinished = onPracticeFinished
        message = practice ? "" : startMessage
        selected = practice ? .leaf : .ember
        if practice {
            game = Game(
                names: ["You", "Nova", "Rex", "Juno"],
                deal: Deal(twelve: .wave, eight: .ember, hands: [[1, 2, 5, 2], [3, 3, 2, 2], [2, 3, 3, 2], [2, 2, 2, 4]])
            )
        } else {
            game = Game(names: [playerName, "Nova", "Rex", "Juno"], roundSeconds: roundSeconds)
        }
    }

    var lesson: Lesson? { practice ? lessons[lessonIndex] : nil }

    /// While the coach is guiding, only the move it asks for is enabled.
    var guiding: Bool { practice && !game.finished }

    func allowed(_ key: String) -> Bool { !guiding || lesson?.allow == key }

    func glowing(_ key: String) -> Bool { guiding && lesson?.allow == key }

    func start() {
        if practice { return }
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
        earned = 0
        message = startMessage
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
            earned = onFinished(me.net, me.net == best)
        }
    }

    func who(_ i: Int) -> String {
        i == 0 ? "You" : game.players[i].name
    }

    func handle(_ result: ActionResult) {
        switch result {
        case .ok:
            message = "Your price is up. Waiting for someone to take it."
        case .traded(let t):
            message = "\(who(t.buyer)) bought \(t.suit.emoji) from \(who(t.seller)) at \(t.price)."
        case .rejected(let reason):
            message = reason
        }
        version += 1
    }

    /// A move by the player: in practice it moves the lesson on, otherwise it is reported.
    func play(_ result: ActionResult) {
        if guiding { advance() } else { handle(result) }
    }

    /// Practice round: play the other traders' scripted reply, then set up the next lesson.
    func advance() {
        switch lessonIndex {
        case 3: _ = game.buy(player: 2, suit: .wave) // Rex takes the Wave you put up for sale
        case 4: _ = game.sell(player: 1, suit: .leaf) // Nova sells into your price
        default: break
        }
        lessonIndex += 1
        switch lessonIndex {
        case 2:
            _ = game.offer(player: 3, suit: .leaf, price: 6) // Juno puts a Leaf up for sale
        case 3:
            selected = .wave
            price = 4
        case 4:
            selected = .leaf
            price = 5
        case 5:
            _ = game.bid(player: 2, suit: .leaf, price: 7) // Rex asks for a Leaf
        case 6:
            game.settle()
            earned = onPracticeFinished()
        default:
            break
        }
        message = ""
        version += 1
    }

    func select(_ suit: Suit) {
        if guiding { return }
        selected = suit
        if let last = game.lastPrice(suit) { price = last }
    }

    func cancelMine() {
        game.cancelAll(player: 0)
        message = "Your prices were taken back."
        version += 1
    }
}

struct GameView: View {
    @EnvironmentObject var model: AppModel
    @StateObject private var vm: GameModel
    private let onPlayReal: () -> Void
    private let onExit: () -> Void

    init(
        playerName: String,
        roundSeconds: Int,
        practice: Bool,
        onFinished: @escaping (Int, Bool) -> Int,
        onPracticeFinished: @escaping () -> Int,
        onPlayReal: @escaping () -> Void,
        onExit: @escaping () -> Void
    ) {
        _vm = StateObject(wrappedValue: GameModel(
            playerName: playerName, roundSeconds: roundSeconds, practice: practice,
            onFinished: onFinished, onPracticeFinished: onPracticeFinished
        ))
        self.onPlayReal = onPlayReal
        self.onExit = onExit
    }

    var body: some View {
        let game = vm.game
        let me = game.players[0]
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 8) {
                    if vm.practice {
                        pill("🎓 Practice", G.accent)
                    } else {
                        pill(String(format: "⏱ %d:%02d", game.secondsLeft / 60, game.secondsLeft % 60), G.accent)
                    }
                    pill("Chips \(me.chips)", G.mint)
                    pill("Prize \(game.pot)", G.dim)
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

                if let lesson = vm.lesson {
                    coach(lesson, finished: game.finished)
                } else if !game.finished {
                    Text("You run a market stall. One secret prize suit pays 10 chips a card at closing, and the most prize cards wins the rest of the pot.")
                        .font(.system(size: 12))
                        .foregroundColor(G.dim)
                        .fixedSize(horizontal: false, vertical: true)
                }

                if game.finished {
                    results(game)
                } else {
                    ForEach(Suit.allCases, id: \.self) { s in
                        suitRow(s, game: game, held: me.hand[s.rawValue])
                    }
                    quotePanel(game)
                    if !vm.message.isEmpty {
                        Text(vm.message).font(.system(size: 14)).foregroundColor(G.accent)
                    }
                    Text("Latest deals").font(.system(size: 13)).foregroundColor(G.dim)
                    if game.trades.isEmpty {
                        Text("No deals yet.").font(.system(size: 13)).foregroundColor(G.dim)
                    }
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

    private func coach(_ lesson: Lesson, finished: Bool) -> some View {
        HStack(alignment: .top, spacing: 10) {
            Mascot(color: G.pip, size: 52, ears: 2, hat: model.hat)
            VStack(alignment: .leading, spacing: 8) {
                Text(lesson.text)
                    .font(.system(size: 15))
                    .foregroundColor(G.ink)
                    .fixedSize(horizontal: false, vertical: true)
                if let next = lesson.next, !finished {
                    BigButton(title: next, color: G.mint) { vm.advance() }
                }
            }
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .clipShape(RoundedRectangle(cornerRadius: 20))
    }

    private func suitRow(_ s: Suit, game: Game, held: Int) -> some View {
        let color = suitColor(s)
        let bid = game.bids[s.rawValue]
        let offer = game.offers[s.rawValue]
        let last = game.lastPrice(s)
        let canSell = bid != nil && bid?.player != 0 && held > 0 && vm.allowed("sell:\(s.label)")
        let canBuy = offer != nil && offer?.player != 0 && vm.allowed("buy:\(s.label)")
        let marked = vm.guiding && (vm.lesson?.mark.contains(s) ?? false)

        var sellLabel = "No buyer"
        var sellSub = ""
        if let bid = bid {
            sellLabel = bid.player == 0 ? "You pay \(bid.price)" : "Sell · \(bid.price)"
            sellSub = bid.player == 0 ? "waiting for a seller" : "\(vm.who(bid.player)) is buying"
        }
        var buyLabel = "No seller"
        var buySub = ""
        if let offer = offer {
            buyLabel = offer.player == 0 ? "You sell at \(offer.price)" : "Buy · \(offer.price)"
            buySub = offer.player == 0 ? "waiting for a buyer" : "\(vm.who(offer.player)) is selling"
        }

        return HStack(spacing: 8) {
            VStack(alignment: .leading, spacing: 2) {
                Text("\(s.emoji) \(s.label)").font(.system(size: 15, weight: .bold)).foregroundColor(color)
                Text("You hold \(held)").font(.system(size: 12)).foregroundColor(.white)
                if let last = last {
                    Text("last \(last)").font(.system(size: 11)).foregroundColor(G.dim)
                }
            }
            .frame(width: 86, alignment: .leading)
            quoteButton(
                label: sellLabel, sub: sellSub, enabled: canSell, mine: bid?.player == 0,
                glow: vm.glowing("sell:\(s.label)"), color: G.rose
            ) { vm.play(game.sell(player: 0, suit: s)) }
            quoteButton(
                label: buyLabel, sub: buySub, enabled: canBuy, mine: offer?.player == 0,
                glow: vm.glowing("buy:\(s.label)"), color: G.mint
            ) { vm.play(game.buy(player: 0, suit: s)) }
        }
        .padding(10)
        .background(G.card)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(vm.selected == s || marked ? color : Color.clear, lineWidth: 2)
        )
        .contentShape(Rectangle())
        .onTapGesture { vm.select(s) }
    }

    private func quoteButton(
        label: String, sub: String, enabled: Bool, mine: Bool, glow: Bool, color: Color,
        action: @escaping () -> Void
    ) -> some View {
        let tint = enabled ? color : (mine ? G.accent : G.dim)
        let edge = glow ? Color.white : (enabled ? color : (mine ? G.accent : G.cardHi))
        return Button(action: action) {
            VStack(spacing: 1) {
                Text(label).font(.system(size: 14, weight: .bold)).foregroundColor(tint).lineLimit(1)
                if !sub.isEmpty {
                    Text(sub).font(.system(size: 10)).foregroundColor(G.dim).lineLimit(1)
                }
            }
            .frame(maxWidth: .infinity, minHeight: 48)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(edge, lineWidth: glow ? 3 : 1)
            )
        }
        .disabled(!enabled)
    }

    private func quotePanel(_ game: Game) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text("Name your price for \(vm.selected.emoji) \(vm.selected.label)")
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
                BigButton(
                    title: "I'll pay \(vm.price)", color: G.mint,
                    enabled: vm.allowed("bid"), glow: vm.glowing("bid")
                ) {
                    vm.play(game.bid(player: 0, suit: vm.selected, price: vm.price))
                }
                BigButton(
                    title: "I'll sell for \(vm.price)", color: G.rose, textColor: .white,
                    enabled: vm.allowed("offer"), glow: vm.glowing("offer")
                ) {
                    vm.play(game.offer(player: 0, suit: vm.selected, price: vm.price))
                }
            }
            Button("Take back my prices") { vm.cancelMine() }
                .foregroundColor(G.dim)
                .disabled(vm.guiding)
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
        .disabled(vm.guiding)
    }

    private func results(_ game: Game) -> some View {
        let goal = game.goal
        let big = goal.partner
        let mine = game.payouts.first?.net ?? 0
        let best = game.payouts.map { $0.net }.max() ?? 0
        let deck = Suit.allCases.map { "\($0.emoji) \(game.deckCounts[$0.rawValue])" }.joined(separator: "   ")
        let earned = vm.earned
        var coinsLine = "No coins this time. Win a round to earn some."
        if earned > 0 && vm.practice {
            coinsLine = "You earned \(earned) coins for finishing practice. Spend them at the prize stall."
        } else if earned > 0 {
            coinsLine = "You earned \(earned) coins. Spend them at the prize stall."
        } else if vm.practice {
            coinsLine = "Win a real round to earn coins for the prize stall."
        }
        return VStack(alignment: .leading, spacing: 10) {
            Text(mine == best ? "🏆 You won the round!" : "Round over")
                .font(.system(size: 26, weight: .black))
                .foregroundColor(G.accent)
            Text("The secret prize suit was \(goal.emoji) \(goal.label)")
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(suitColor(goal))
            Text("\(big.emoji) \(big.label) had 12 cards, so its partner \(goal.label) was the prize.")
                .foregroundColor(G.dim)
                .fixedSize(horizontal: false, vertical: true)
            Text("Cards in play: \(deck)").foregroundColor(G.dim)
            ForEach(game.payouts.sorted { $0.net > $1.net }) { p in
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(vm.who(p.player)).font(.system(size: 16, weight: .bold)).foregroundColor(.white)
                        Text("\(p.goalCards) prize cards · \(p.cardPay) chips" + (p.bonus > 0 ? " + \(p.bonus) from the pot" : ""))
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
            HStack(spacing: 8) {
                if earned > 0 {
                    CoinIcon(size: 22)
                }
                Text(coinsLine)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.white)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(G.cardHi)
            .clipShape(RoundedRectangle(cornerRadius: 14))
            if vm.practice {
                BigButton(title: "Play a real round", action: onPlayReal)
            } else {
                BigButton(title: "Play again") { vm.newRound() }
            }
            BigButton(title: "Home", color: G.cardHi, textColor: .white, action: onExit)
        }
    }
}
