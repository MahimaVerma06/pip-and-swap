package com.pipandswap.app.engine

import kotlin.random.Random

/**
 * Pip & Swap rules engine (no Android imports, so it can be unit-tested on any JVM).
 *
 * 40 cards in four suits: one suit has 12 cards, one has 8, two have 10.
 * The GOAL suit is the same-colour partner of the 12-card suit.
 * 4 players ante 50 chips each (pot 200) and get 10 cards.
 * After trading, every goal card pays 10 from the pot and the player holding
 * the most goal cards takes whatever is left in the pot.
 */
enum class Suit(val label: String, val emoji: String, val warm: Boolean) {
    EMBER("Ember", "🔥", true),
    SUN("Sun", "☀️", true),
    WAVE("Wave", "🌊", false),
    LEAF("Leaf", "🍃", false);

    val partner: Suit
        get() = when (this) {
            EMBER -> SUN
            SUN -> EMBER
            WAVE -> LEAF
            LEAF -> WAVE
        }
}

data class Quote(val player: Int, val price: Int)

data class Trade(val suit: Suit, val price: Int, val buyer: Int, val seller: Int, val secondsLeft: Int)

class Player(val id: Int, val name: String, val isBot: Boolean, var chips: Int) {
    val hand = IntArray(4)
    val cardCount: Int get() = hand.sum()
}

data class Payout(
    val player: Int,
    val goalCards: Int,
    val cardPay: Int,
    val bonus: Int,
    val finalChips: Int,
    val net: Int,
)

sealed class ActionResult {
    data object Ok : ActionResult()
    data class Traded(val trade: Trade) : ActionResult()
    data class Rejected(val reason: String) : ActionResult()
}

/** A fixed deal, used by the practice round: the big suit, the small suit and every hand. */
class Deal(val twelve: Suit, val eight: Suit, val hands: List<IntArray>)

class Game(
    names: List<String>,
    val roundSeconds: Int = 240,
    private val rng: Random = Random.Default,
    deal: Deal? = null,
) {
    companion object {
        const val START_CHIPS = 350
        const val ANTE = 50
        const val CARD_VALUE = 10
        const val MAX_PRICE = 99
    }

    val players: List<Player> = names.mapIndexed { i, n -> Player(i, n, i != 0, START_CHIPS - ANTE) }
    val pot: Int = ANTE * players.size
    val goal: Suit
    /** How many cards of each suit are in the deck (hidden from players until the end). */
    val deckCounts = IntArray(4)
    val bids = arrayOfNulls<Quote>(4)
    val offers = arrayOfNulls<Quote>(4)
    val trades = mutableListOf<Trade>()
    var secondsLeft = roundSeconds
        private set
    var finished = false
        private set
    var payouts: List<Payout> = emptyList()
        private set

    init {
        require(players.size == 4) { "Pip & Swap v1 is a 4-player game" }
        val twelve = deal?.twelve ?: Suit.entries.random(rng)
        val eight = deal?.eight ?: Suit.entries.filter { it != twelve }.random(rng)
        goal = twelve.partner
        for (s in Suit.entries) deckCounts[s.ordinal] = when (s) {
            twelve -> 12
            eight -> 8
            else -> 10
        }
        if (deal != null) {
            deal.hands.forEachIndexed { i, hand -> hand.copyInto(players[i].hand) }
        } else {
            val deck = ArrayList<Suit>(40)
            for (s in Suit.entries) repeat(deckCounts[s.ordinal]) { deck.add(s) }
            deck.shuffle(rng)
            deck.forEachIndexed { i, s -> players[i % 4].hand[s.ordinal]++ }
        }
    }

    fun lastPrice(suit: Suit): Int? = trades.lastOrNull { it.suit == suit }?.price

    /** Post a bid (an offer to buy one card). Trades at once if it reaches the current offer. */
    fun bid(player: Int, suit: Suit, price: Int): ActionResult {
        if (finished) return ActionResult.Rejected("Round is over")
        if (price !in 1..MAX_PRICE) return ActionResult.Rejected("Price must be 1–$MAX_PRICE")
        val p = players[player]
        if (p.chips < price) return ActionResult.Rejected("Not enough chips")
        val i = suit.ordinal
        val offer = offers[i]
        if (offer != null && price >= offer.price) {
            if (offer.player == player) return ActionResult.Rejected("That would trade with yourself")
            return execute(suit, offer.price, buyer = player, seller = offer.player)
        }
        val current = bids[i]
        if (current != null && price <= current.price) return ActionResult.Rejected("Bid must beat ${current.price}")
        bids[i] = Quote(player, price)
        return ActionResult.Ok
    }

    /** Post an offer (an offer to sell one card). Trades at once if it reaches the current bid. */
    fun offer(player: Int, suit: Suit, price: Int): ActionResult {
        if (finished) return ActionResult.Rejected("Round is over")
        if (price !in 1..MAX_PRICE) return ActionResult.Rejected("Price must be 1–$MAX_PRICE")
        val p = players[player]
        val i = suit.ordinal
        if (p.hand[i] < 1) return ActionResult.Rejected("You have no ${suit.label} to sell")
        val bid = bids[i]
        if (bid != null && price <= bid.price) {
            if (bid.player == player) return ActionResult.Rejected("That would trade with yourself")
            return execute(suit, bid.price, buyer = bid.player, seller = player)
        }
        val current = offers[i]
        if (current != null && price >= current.price) return ActionResult.Rejected("Offer must be under ${current.price}")
        offers[i] = Quote(player, price)
        return ActionResult.Ok
    }

    /** Buy one card at the current offer. */
    fun buy(player: Int, suit: Suit): ActionResult {
        if (finished) return ActionResult.Rejected("Round is over")
        val offer = offers[suit.ordinal] ?: return ActionResult.Rejected("Nobody is offering ${suit.label}")
        if (offer.player == player) return ActionResult.Rejected("That is your own offer")
        if (players[player].chips < offer.price) return ActionResult.Rejected("Not enough chips")
        return execute(suit, offer.price, buyer = player, seller = offer.player)
    }

    /** Sell one card at the current bid. */
    fun sell(player: Int, suit: Suit): ActionResult {
        if (finished) return ActionResult.Rejected("Round is over")
        val bid = bids[suit.ordinal] ?: return ActionResult.Rejected("Nobody is bidding for ${suit.label}")
        if (bid.player == player) return ActionResult.Rejected("That is your own bid")
        if (players[player].hand[suit.ordinal] < 1) return ActionResult.Rejected("You have no ${suit.label} to sell")
        return execute(suit, bid.price, buyer = bid.player, seller = player)
    }

    /** Remove all of one player's quotes. */
    fun cancelAll(player: Int) {
        for (i in 0 until 4) {
            if (bids[i]?.player == player) bids[i] = null
            if (offers[i]?.player == player) offers[i] = null
        }
    }

    private fun execute(suit: Suit, price: Int, buyer: Int, seller: Int): ActionResult {
        val b = players[buyer]
        val s = players[seller]
        val i = suit.ordinal
        // A resting quote can go stale (its owner spent the chips or sold the card): drop it.
        if (b.chips < price || s.hand[i] < 1) {
            if (bids[i]?.player == buyer && b.chips < price) bids[i] = null
            if (offers[i]?.player == seller && s.hand[i] < 1) offers[i] = null
            return ActionResult.Rejected("That quote is no longer good")
        }
        b.chips -= price
        s.chips += price
        s.hand[i]--
        b.hand[i]++
        val trade = Trade(suit, price, buyer, seller, secondsLeft)
        trades.add(trade)
        // As on a trading floor: every trade clears all markets.
        for (k in 0 until 4) {
            bids[k] = null
            offers[k] = null
        }
        return ActionResult.Traded(trade)
    }

    /** Advance the clock by one second; settles the round when time runs out. */
    fun tick() {
        if (finished) return
        secondsLeft--
        if (secondsLeft <= 0) {
            secondsLeft = 0
            settle()
        }
    }

    fun settle() {
        if (finished) return
        finished = true
        val g = goal.ordinal
        val totalGoal = players.sumOf { it.hand[g] }
        val remainder = pot - CARD_VALUE * totalGoal
        val best = players.maxOf { it.hand[g] }
        val winners = players.filter { it.hand[g] == best }
        val share = remainder / winners.size
        payouts = players.map { p ->
            val cardPay = CARD_VALUE * p.hand[g]
            val bonus = if (p in winners) share else 0
            p.chips += cardPay + bonus
            Payout(p.id, p.hand[g], cardPay, bonus, p.chips, p.chips - START_CHIPS)
        }
    }
}
