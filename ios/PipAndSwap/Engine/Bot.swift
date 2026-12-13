import Foundation

/// A simple bot trader. It estimates how likely each suit is to be the goal
/// suit from the cards it holds, turns that into a fair price per card, then
/// quotes around that price and takes quotes that look cheap or rich.
final class Bot {
    let id: Int

    init(id: Int) {
        self.id = id
    }

    /// Probability that each suit is the goal suit, given this bot's hand.
    func beliefs(hand: [Int]) -> [Double] {
        var p = [Double](repeating: 0, count: 4)
        for twelve in Suit.allCases {
            for eight in Suit.allCases where eight != twelve {
                var like = 1.0
                for s in Suit.allCases {
                    let n = s == twelve ? 12 : (s == eight ? 8 : 10)
                    like *= choose(n, hand[s.rawValue])
                }
                p[twelve.partner.rawValue] += like
            }
        }
        let total = p.reduce(0, +)
        if total <= 0 { return [Double](repeating: 0.25, count: 4) }
        return p.map { $0 / total }
    }

    func value(game: Game, suit: Suit) -> Double {
        let hand = game.players[id].hand
        let p = beliefs(hand: hand)[suit.rawValue]
        let majorityPull = Double(min(8, 2 + hand[suit.rawValue]))
        var v = Double(Game.cardValue) * p + p * majorityPull
        if let last = game.lastPrice(suit) {
            v = 0.7 * v + 0.3 * Double(last)
        }
        return v
    }

    /// Take at most one action. Returns nil when the bot decides to wait.
    @discardableResult
    func act(game: Game) -> ActionResult? {
        if game.finished { return nil }
        let me = game.players[id]
        let suit = Suit.allCases.randomElement()!
        let i = suit.rawValue
        let v = value(game: game, suit: suit) + Double.random(in: -0.7...0.7)
        let offer = game.offers[i]
        let bid = game.bids[i]
        if let o = offer, o.player != id, Double(o.price) <= v - 0.5, me.chips >= o.price {
            return game.buy(player: id, suit: suit)
        }
        if let b = bid, b.player != id, Double(b.price) >= v + 0.5, me.hand[i] > 0 {
            return game.sell(player: id, suit: suit)
        }
        if Bool.random() {
            if me.chips < 1 { return nil }
            let raw = Int((v - Double(Int.random(in: 1...3))).rounded())
            let price = max(1, min(raw, min(Game.maxPrice, me.chips)))
            if let b = bid, price <= b.price { return nil }
            if let o = offer, o.player == id, price >= o.price { return nil }
            return game.bid(player: id, suit: suit, price: price)
        } else {
            if me.hand[i] < 1 { return nil }
            let raw = Int((v + Double(Int.random(in: 1...3))).rounded())
            let price = max(2, min(raw, Game.maxPrice))
            if let o = offer, price >= o.price { return nil }
            if let b = bid, b.player == id, price <= b.price { return nil }
            return game.offer(player: id, suit: suit, price: price)
        }
    }

    private func choose(_ n: Int, _ k: Int) -> Double {
        if k < 0 || k > n { return 0 }
        if k == 0 { return 1 }
        var r = 1.0
        for j in 1...k {
            r = r * Double(n - k + j) / Double(j)
        }
        return r
    }
}
