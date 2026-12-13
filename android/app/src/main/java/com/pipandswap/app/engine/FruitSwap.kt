package com.pipandswap.app.engine

import kotlin.random.Random

data class SwapOffer(val friend: Int, val give: Int, val want: Int)

/**
 * Kids' game: a gentle, money-free version of the trading idea.
 * One fruit is the secret "Giggle Fruit". Friends offer one-for-one swaps and
 * Giggi gives two clues about which fruit it is NOT. Collect the Giggle Fruit!
 */
class FruitSwap(private val rng: Random = Random.Default) {
    companion object {
        val FRUITS = listOf("🍓", "🍊", "🍇", "🥝")
        val NAMES = listOf("strawberry", "orange", "grapes", "kiwi")
        val FRIENDS = listOf("Momo", "Pip", "Bubbles")
        const val TURNS = 8
    }

    val basket: MutableList<Int> = MutableList(6) { rng.nextInt(4) }
    val friends: List<MutableList<Int>> = List(3) { MutableList(6) { rng.nextInt(4) } }
    val giggle: Int = rng.nextInt(4)
    /** Two fruits that are NOT the Giggle Fruit; the second is revealed halfway. */
    val clues: List<Int> = (0 until 4).filter { it != giggle }.shuffled(rng).take(2)
    var turn = 0
        private set
    var offer: SwapOffer? = null
        private set

    val finished: Boolean get() = turn >= TURNS
    val cluesShown: Int get() = if (turn >= TURNS / 2) 2 else 1
    val giggleCount: Int get() = basket.count { it == giggle }
    val stars: Int get() = when {
        giggleCount >= 4 -> 3
        giggleCount >= 2 -> 2
        else -> 1
    }

    init {
        nextOffer()
    }

    fun answer(accept: Boolean) {
        val o = offer ?: return
        if (accept) {
            basket.remove(o.want)
            basket.add(o.give)
            friends[o.friend].remove(o.give)
            friends[o.friend].add(o.want)
        }
        turn++
        if (finished) offer = null else nextOffer()
    }

    private fun nextOffer() {
        repeat(40) {
            val f = rng.nextInt(3)
            val give = friends[f].random(rng)
            val want = basket.random(rng)
            if (give != want) {
                offer = SwapOffer(f, give, want)
                return
            }
        }
        // Everyone holds the same fruit: nothing left to swap.
        offer = null
        turn = TURNS
    }
}
