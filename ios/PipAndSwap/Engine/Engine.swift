import Foundation

// Pip & Swap rules engine (no UI imports). Mirrors android/.../engine/Engine.kt.
//
// 40 cards in four suits: one suit has 12 cards, one has 8, two have 10.
// The GOAL suit is the same-colour partner of the 12-card suit.
// 4 players ante 50 chips each (pot 200) and get 10 cards.
// After trading, every goal card pays 10 from the pot and the player holding
// the most goal cards takes whatever is left in the pot.

enum Suit: Int, CaseIterable, Hashable {
    case ember, sun, wave, leaf

    var label: String {
        switch self {
        case .ember: return "Ember"
        case .sun: return "Sun"
        case .wave: return "Wave"
        case .leaf: return "Leaf"
        }
    }

    var emoji: String {
        switch self {
        case .ember: return "🔥"
        case .sun: return "☀️"
        case .wave: return "🌊"
        case .leaf: return "🍃"
        }
    }

    var partner: Suit {
        switch self {
        case .ember: return .sun
        case .sun: return .ember
        case .wave: return .leaf
        case .leaf: return .wave
        }
    }
}

struct Quote: Equatable {
    let player: Int
    let price: Int
}

struct Trade: Identifiable {
    let id = UUID()
    let suit: Suit
    let price: Int
    let buyer: Int
    let seller: Int
    let secondsLeft: Int
}

final class Player {
    let id: Int
    let name: String
    var chips: Int
    var hand = [Int](repeating: 0, count: 4)
    var cardCount: Int { hand.reduce(0, +) }

    init(id: Int, name: String, chips: Int) {
        self.id = id
        self.name = name
        self.chips = chips
    }
}

struct Payout: Identifiable {
    var id: Int { player }
    let player: Int
    let goalCards: Int
    let cardPay: Int
    let bonus: Int
    let finalChips: Int
    let net: Int
}

enum ActionResult {
    case ok
    case traded(Trade)
    case rejected(String)
}

/// A fixed deal, used by the practice round: the big suit, the small suit and every hand
/// (hands are in suit order: Ember, Sun, Wave, Leaf).
struct Deal {
    let twelve: Suit
    let eight: Suit
    let hands: [[Int]]
}

final class Game {
    static let startChips = 350
    static let ante = 50
    static let cardValue = 10
    static let maxPrice = 99

    let players: [Player]
    let pot: Int
    let goal: Suit
    /// How many cards of each suit are in the deck (hidden until the end).
    private(set) var deckCounts = [Int](repeating: 10, count: 4)
    private(set) var bids = [Quote?](repeating: nil, count: 4)
    private(set) var offers = [Quote?](repeating: nil, count: 4)
    private(set) var trades: [Trade] = []
    private(set) var secondsLeft: Int
    private(set) var finished = false
    private(set) var payouts: [Payout] = []

    init(names: [String], roundSeconds: Int = 240, deal: Deal? = nil) {
        precondition(names.count == 4, "Pip & Swap v1 is a 4-player game")
        players = names.enumerated().map { Player(id: $0.offset, name: $0.element, chips: Game.startChips - Game.ante) }
        pot = Game.ante * names.count
        secondsLeft = roundSeconds
        let twelve = deal?.twelve ?? Suit.allCases.randomElement()!
        let eight = deal?.eight ?? Suit.allCases.filter { $0 != twelve }.randomElement()!
        goal = twelve.partner
        deckCounts[twelve.rawValue] = 12
        deckCounts[eight.rawValue] = 8
        if let deal = deal {
            for (i, hand) in deal.hands.enumerated() {
                players[i].hand = hand
            }
        } else {
            var deck: [Suit] = []
            for s in Suit.allCases {
                deck.append(contentsOf: [Suit](repeating: s, count: deckCounts[s.rawValue]))
            }
            deck.shuffle()
            for (i, s) in deck.enumerated() {
                players[i % 4].hand[s.rawValue] += 1
            }
        }
    }

    func lastPrice(_ suit: Suit) -> Int? {
        trades.last(where: { $0.suit == suit })?.price
    }

    /// Post a bid (an offer to buy one card). Trades at once if it reaches the current offer.
    func bid(player: Int, suit: Suit, price: Int) -> ActionResult {
        if finished { return .rejected("Round is over") }
        if price < 1 || price > Game.maxPrice { return .rejected("Price must be 1–\(Game.maxPrice)") }
        if players[player].chips < price { return .rejected("Not enough chips") }
        let i = suit.rawValue
        if let offer = offers[i], price >= offer.price {
            if offer.player == player { return .rejected("That would trade with yourself") }
            return execute(suit: suit, price: offer.price, buyer: player, seller: offer.player)
        }
        if let current = bids[i], price <= current.price { return .rejected("Bid must beat \(current.price)") }
        bids[i] = Quote(player: player, price: price)
        return .ok
    }

    /// Post an offer (an offer to sell one card). Trades at once if it reaches the current bid.
    func offer(player: Int, suit: Suit, price: Int) -> ActionResult {
        if finished { return .rejected("Round is over") }
        if price < 1 || price > Game.maxPrice { return .rejected("Price must be 1–\(Game.maxPrice)") }
        let i = suit.rawValue
        if players[player].hand[i] < 1 { return .rejected("You have no \(suit.label) to sell") }
        if let bid = bids[i], price <= bid.price {
            if bid.player == player { return .rejected("That would trade with yourself") }
            return execute(suit: suit, price: bid.price, buyer: bid.player, seller: player)
        }
        if let current = offers[i], price >= current.price { return .rejected("Offer must be under \(current.price)") }
        offers[i] = Quote(player: player, price: price)
        return .ok
    }

    /// Buy one card at the current offer.
    func buy(player: Int, suit: Suit) -> ActionResult {
        if finished { return .rejected("Round is over") }
        guard let offer = offers[suit.rawValue] else { return .rejected("Nobody is offering \(suit.label)") }
        if offer.player == player { return .rejected("That is your own offer") }
        if players[player].chips < offer.price { return .rejected("Not enough chips") }
        return execute(suit: suit, price: offer.price, buyer: player, seller: offer.player)
    }

    /// Sell one card at the current bid.
    func sell(player: Int, suit: Suit) -> ActionResult {
        if finished { return .rejected("Round is over") }
        guard let bid = bids[suit.rawValue] else { return .rejected("Nobody is bidding for \(suit.label)") }
        if bid.player == player { return .rejected("That is your own bid") }
        if players[player].hand[suit.rawValue] < 1 { return .rejected("You have no \(suit.label) to sell") }
        return execute(suit: suit, price: bid.price, buyer: bid.player, seller: player)
    }

    /// Remove all of one player's quotes.
    func cancelAll(player: Int) {
        for i in 0..<4 {
            if bids[i]?.player == player { bids[i] = nil }
            if offers[i]?.player == player { offers[i] = nil }
        }
    }

    private func execute(suit: Suit, price: Int, buyer: Int, seller: Int) -> ActionResult {
        let b = players[buyer]
        let s = players[seller]
        let i = suit.rawValue
        // A resting quote can go stale (its owner spent the chips or sold the card): drop it.
        if b.chips < price || s.hand[i] < 1 {
            if bids[i]?.player == buyer && b.chips < price { bids[i] = nil }
            if offers[i]?.player == seller && s.hand[i] < 1 { offers[i] = nil }
            return .rejected("That quote is no longer good")
        }
        b.chips -= price
        s.chips += price
        s.hand[i] -= 1
        b.hand[i] += 1
        let trade = Trade(suit: suit, price: price, buyer: buyer, seller: seller, secondsLeft: secondsLeft)
        trades.append(trade)
        // As on a trading floor: every trade clears all markets.
        bids = [Quote?](repeating: nil, count: 4)
        offers = [Quote?](repeating: nil, count: 4)
        return .traded(trade)
    }

    /// Advance the clock by one second; settles the round when time runs out.
    func tick() {
        if finished { return }
        secondsLeft -= 1
        if secondsLeft <= 0 {
            secondsLeft = 0
            settle()
        }
    }

    func settle() {
        if finished { return }
        finished = true
        let g = goal.rawValue
        let totalGoal = players.reduce(0) { $0 + $1.hand[g] }
        let remainder = pot - Game.cardValue * totalGoal
        let best = players.map { $0.hand[g] }.max() ?? 0
        let winners = players.filter { $0.hand[g] == best }
        let share = remainder / winners.count
        payouts = players.map { p in
            let cardPay = Game.cardValue * p.hand[g]
            let bonus = p.hand[g] == best ? share : 0
            p.chips += cardPay + bonus
            return Payout(player: p.id, goalCards: p.hand[g], cardPay: cardPay, bonus: bonus,
                          finalChips: p.chips, net: p.chips - Game.startChips)
        }
    }
}
