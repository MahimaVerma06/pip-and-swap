import Foundation

struct SwapOffer {
    let friend: Int
    let give: Int
    let want: Int
}

/// Kids' game: a gentle, money-free version of the trading idea.
/// One fruit is the secret "Giggle Fruit". Friends offer one-for-one swaps and
/// Giggi gives two clues about which fruit it is NOT. Collect the Giggle Fruit!
final class FruitSwap {
    static let fruits = ["🍓", "🍊", "🍇", "🥝"]
    static let names = ["strawberry", "orange", "grapes", "kiwi"]
    static let friendNames = ["Momo", "Pip", "Bubbles"]
    static let turns = 8

    private(set) var basket: [Int]
    private(set) var friends: [[Int]]
    let giggle: Int
    /// Two fruits that are NOT the Giggle Fruit; the second is revealed halfway.
    let clues: [Int]
    private(set) var turn = 0
    private(set) var offer: SwapOffer?

    var finished: Bool { turn >= FruitSwap.turns }
    var cluesShown: Int { turn >= FruitSwap.turns / 2 ? 2 : 1 }
    var giggleCount: Int { basket.filter { $0 == giggle }.count }
    var stars: Int { giggleCount >= 4 ? 3 : (giggleCount >= 2 ? 2 : 1) }

    init() {
        basket = (0..<6).map { _ in Int.random(in: 0..<4) }
        friends = (0..<3).map { _ in (0..<6).map { _ in Int.random(in: 0..<4) } }
        let g = Int.random(in: 0..<4)
        giggle = g
        clues = Array((0..<4).filter { $0 != g }.shuffled().prefix(2))
        nextOffer()
    }

    func answer(accept: Bool) {
        guard let o = offer else { return }
        if accept {
            if let idx = basket.firstIndex(of: o.want) { basket.remove(at: idx) }
            basket.append(o.give)
            if let idx = friends[o.friend].firstIndex(of: o.give) { friends[o.friend].remove(at: idx) }
            friends[o.friend].append(o.want)
        }
        turn += 1
        if finished { offer = nil } else { nextOffer() }
    }

    private func nextOffer() {
        for _ in 0..<40 {
            let f = Int.random(in: 0..<3)
            guard let give = friends[f].randomElement(), let want = basket.randomElement() else { continue }
            if give != want {
                offer = SwapOffer(friend: f, give: give, want: want)
                return
            }
        }
        // Everyone holds the same fruit: nothing left to swap.
        offer = nil
        turn = FruitSwap.turns
    }
}
