package com.pipandswap.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineTest {
    @Test
    fun botGamesConserveChipsAndCards() {
        repeat(200) { seed ->
            val rng = Random(seed)
            val g = Game(listOf("A", "B", "C", "D"), 240, rng)
            val bots = (0 until 4).map { Bot(it, rng) }
            assertEquals(12, g.deckCounts[g.goal.partner.ordinal])
            while (!g.finished) {
                for (b in bots) if (rng.nextDouble() < 0.35) b.act(g)
                assertEquals(1200, g.players.sumOf { it.chips })
                for (s in Suit.entries) assertEquals(g.deckCounts[s.ordinal], g.players.sumOf { it.hand[s.ordinal] })
                assertTrue(g.players.all { it.chips >= 0 })
                g.tick()
            }
            assertTrue(g.players.sumOf { it.chips } in 1398..1400)
        }
    }

    @Test
    fun fruitSwapAlwaysFinishes() {
        repeat(200) { seed ->
            val rng = Random(seed)
            val g = FruitSwap(rng)
            var guard = 0
            while (!g.finished && guard++ < 20) g.answer(rng.nextBoolean())
            assertTrue(g.finished)
            assertEquals(6, g.basket.size)
            assertTrue(g.giggle !in g.clues)
        }
    }
}
