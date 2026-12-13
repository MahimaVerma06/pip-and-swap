package com.pipandswap.app.engine

import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * A simple bot trader. It estimates how likely each suit is to be the goal
 * suit from the cards it holds, turns that into a fair price per card, then
 * quotes around that price and takes quotes that look cheap or rich.
 */
class Bot(val id: Int, private val rng: Random = Random.Default) {

    /** Probability that each suit is the goal suit, given this bot's hand. */
    fun beliefs(hand: IntArray): DoubleArray {
        val p = DoubleArray(4)
        for (twelve in Suit.entries) {
            for (eight in Suit.entries) {
                if (eight == twelve) continue
                var like = 1.0
                for (s in Suit.entries) {
                    val n = when (s) {
                        twelve -> 12
                        eight -> 8
                        else -> 10
                    }
                    like *= choose(n, hand[s.ordinal])
                }
                p[twelve.partner.ordinal] += like
            }
        }
        val total = p.sum()
        if (total <= 0.0) return DoubleArray(4) { 0.25 }
        for (i in 0 until 4) p[i] /= total
        return p
    }

    fun value(game: Game, suit: Suit): Double {
        val hand = game.players[id].hand
        val p = beliefs(hand)[suit.ordinal]
        val majorityPull = min(8, 2 + hand[suit.ordinal])
        var v = Game.CARD_VALUE * p + p * majorityPull
        game.lastPrice(suit)?.let { v = 0.7 * v + 0.3 * it }
        return v
    }

    /** Take at most one action. Returns null when the bot decides to wait. */
    fun act(game: Game): ActionResult? {
        if (game.finished) return null
        val me = game.players[id]
        val suit = Suit.entries.random(rng)
        val i = suit.ordinal
        val v = value(game, suit) + rng.nextDouble(-0.7, 0.7)
        val offer = game.offers[i]
        val bid = game.bids[i]
        if (offer != null && offer.player != id && offer.price <= v - 0.5 && me.chips >= offer.price) {
            return game.buy(id, suit)
        }
        if (bid != null && bid.player != id && bid.price >= v + 0.5 && me.hand[i] > 0) {
            return game.sell(id, suit)
        }
        if (rng.nextBoolean()) {
            if (me.chips < 1) return null
            val price = (v - rng.nextInt(1, 4)).roundToInt().coerceIn(1, min(Game.MAX_PRICE, me.chips))
            if (bid != null && price <= bid.price) return null
            if (offer != null && offer.player == id && price >= offer.price) return null
            return game.bid(id, suit, price)
        } else {
            if (me.hand[i] < 1) return null
            val price = (v + rng.nextInt(1, 4)).roundToInt().coerceIn(2, Game.MAX_PRICE)
            if (offer != null && price >= offer.price) return null
            if (bid != null && bid.player == id && price <= bid.price) return null
            return game.offer(id, suit, price)
        }
    }

    private fun choose(n: Int, k: Int): Double {
        if (k < 0 || k > n) return 0.0
        var r = 1.0
        for (j in 1..k) r = r * (n - k + j) / j
        return r
    }
}
