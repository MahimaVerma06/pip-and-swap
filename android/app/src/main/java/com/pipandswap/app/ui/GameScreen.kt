package com.pipandswap.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.engine.ActionResult
import com.pipandswap.app.engine.Bot
import com.pipandswap.app.engine.Deal
import com.pipandswap.app.engine.Game
import com.pipandswap.app.engine.Quote
import com.pipandswap.app.engine.Suit
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val START_MESSAGE = "Tap a suit, set a price, then say what you will pay or sell for."

/**
 * One step of the practice round. The coach (Pip) says [text]. The player moves on either
 * with a button labelled [next], or by making the one move named in [allow]
 * ("buy:LEAF", "bid" or "offer"). Suits in [mark] are outlined.
 */
private class TutStep(
    val text: String,
    val next: String? = null,
    val allow: String? = null,
    val mark: List<Suit> = emptyList(),
)

// Wave is the 12-card suit in the practice deal, so its partner Leaf is the prize.
private val TUT = listOf(
    TutStep(
        "Welcome to the night market! You run a stall. You start with 300 chips and 10 cards. " +
            "Nova, Rex and Juno run stalls too. This is a practice round: no clock, nothing to lose.",
        next = "Show me",
    ),
    TutStep(
        "At closing time one secret prize suit pays 10 chips a card. The clue is in your hand: you hold " +
            "5 🌊 Wave, so Wave is probably the biggest suit. The prize is the partner of the biggest suit, " +
            "and the partner of Wave is 🍃 Leaf. So collect Leaf!",
        next = "Got it",
        mark = listOf(Suit.WAVE, Suit.LEAF),
    ),
    TutStep(
        "Juno is selling a 🍃 Leaf for 6. It should pay 10 at closing, so that is a bargain. Press \"Buy · 6\".",
        allow = "buy:LEAF",
    ),
    TutStep(
        "One more Leaf for you. Now sell what you do not need. 🌊 Wave probably pays nothing, " +
            "so put one up for sale: press \"I'll sell for 4\".",
        allow = "offer",
    ),
    TutStep(
        "Rex bought your Wave: 4 chips for a card worth nothing. Now name your own buying price. " +
            "Press \"I'll pay 5\" for a 🍃 Leaf and see who bites.",
        allow = "bid",
    ),
    TutStep(
        "Nova sold you a Leaf, so you hold 4. Now Rex wants one and will pay 7. Tempting! But Leaf should " +
            "pay 10, and whoever holds the most prize cards wins the rest of the pot. " +
            "Sometimes the best trade is no trade.",
        next = "Keep my Leaf",
    ),
    TutStep(
        "Closing bell! 🍃 Leaf was the prize. Your 4 Leaf paid 40 chips, and you held the most, so the rest " +
            "of the pot is yours too. That is the whole game: guess the prize suit, buy it cheap, sell the rest.",
    ),
)

/** Hands are in suit order: Ember, Sun, Wave, Leaf. */
private fun practiceGame() = Game(
    listOf("You", "Nova", "Rex", "Juno"),
    240,
    deal = Deal(
        twelve = Suit.WAVE,
        eight = Suit.EMBER,
        hands = listOf(intArrayOf(1, 2, 5, 2), intArrayOf(3, 3, 2, 2), intArrayOf(2, 3, 3, 2), intArrayOf(2, 2, 2, 4)),
    ),
)

@Composable
fun GameScreen(
    playerName: String,
    roundSeconds: Int,
    /** True for the guided practice round: fixed hands, no clock, one move at a time. */
    practice: Boolean,
    /** Called when a real round ends. Returns the coins the player earned. */
    onFinished: (net: Int, won: Boolean) -> Int,
    /** Called when the practice round ends. Returns the coins the player earned. */
    onPracticeFinished: () -> Int,
    /** Leave practice and start a real round. */
    onPlayReal: () -> Unit,
    onExit: () -> Unit,
) {
    var round by remember { mutableIntStateOf(0) }
    val game = remember(round) {
        if (practice) practiceGame() else Game(listOf(playerName, "Nova", "Rex", "Juno"), roundSeconds)
    }
    val bots = remember(round) { listOf(Bot(1), Bot(2), Bot(3)) }
    // The engine is plain Kotlin, so we bump this counter after every change to redraw.
    var version by remember { mutableIntStateOf(0) }
    var message by remember(round) { mutableStateOf(if (practice) "" else START_MESSAGE) }
    var selected by remember { mutableStateOf(if (practice) Suit.LEAF else Suit.EMBER) }
    var price by remember { mutableIntStateOf(5) }
    var tutStep by remember { mutableIntStateOf(0) }
    var earned by remember(round) { mutableIntStateOf(0) }
    val latestOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(round) {
        if (practice) return@LaunchedEffect
        while (!game.finished) {
            delay(1000)
            for (b in bots) if (Random.nextDouble() < 0.35) b.act(game)
            game.tick()
            version++
        }
        val me = game.payouts[0]
        earned = latestOnFinished(me.net, me.net == game.payouts.maxOf { it.net })
        version++
    }

    fun who(i: Int): String = if (i == 0) "You" else game.players[i].name

    fun act(r: ActionResult) {
        message = when (r) {
            is ActionResult.Ok -> "Your price is up. Waiting for someone to take it."
            is ActionResult.Traded ->
                "${who(r.trade.buyer)} bought ${r.trade.suit.emoji} from ${who(r.trade.seller)} at ${r.trade.price}."
            is ActionResult.Rejected -> r.reason
        }
        version++
    }

    val step: TutStep? = if (practice) TUT[tutStep] else null
    // While the coach is guiding, only the move it asks for is enabled.
    val guiding = practice && !game.finished
    fun allowed(key: String): Boolean = !guiding || step?.allow == key
    fun glowing(key: String): Boolean = guiding && step?.allow == key

    /** Practice round: play the other traders' scripted reply, then set up the next step. */
    fun advance() {
        when (tutStep) {
            3 -> game.buy(2, Suit.WAVE) // Rex takes the Wave you put up for sale
            4 -> game.sell(1, Suit.LEAF) // Nova sells into your price
        }
        tutStep++
        when (tutStep) {
            2 -> game.offer(3, Suit.LEAF, 6) // Juno puts a Leaf up for sale
            3 -> { selected = Suit.WAVE; price = 4 }
            4 -> { selected = Suit.LEAF; price = 5 }
            5 -> game.bid(2, Suit.LEAF, 7) // Rex asks for a Leaf
            6 -> { game.settle(); earned = onPracticeFinished() }
        }
        message = ""
        version++
    }

    /** A move by the player: in practice it moves the lesson on, otherwise it is reported. */
    fun play(r: ActionResult) {
        if (guiding) advance() else act(r)
    }

    val tick = version // reading it here makes this screen redraw on every change
    val me = game.players[0]

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (practice) {
                Pill("🎓 Practice", GColors.Accent)
            } else {
                Pill("⏱ ${game.secondsLeft / 60}:${(game.secondsLeft % 60).toString().padStart(2, '0')}", GColors.Accent)
            }
            Spacer(Modifier.width(8.dp))
            Pill("Chips ${me.chips}", GColors.Mint)
            Spacer(Modifier.width(8.dp))
            Pill("Prize ${game.pot}", GColors.Dim)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onExit) { Text("✕", color = GColors.Dim, fontSize = 20.sp) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (p in game.players.drop(1)) {
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(GColors.Card).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(p.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${p.chips} chips", color = GColors.Dim, fontSize = 12.sp)
                    Text("${p.cardCount} cards", color = GColors.Dim, fontSize = 12.sp)
                }
            }
        }

        if (step != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(12.dp),
            ) {
                Mascot(GColors.Pip, dp = 52.dp, ears = 2, hat = Look.hat)
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(step.text, color = GColors.KidsInk, fontSize = 15.sp, lineHeight = 21.sp)
                    if (step.next != null && !game.finished) {
                        BigButton(step.next, { advance() }, color = GColors.Mint)
                    }
                }
            }
        } else if (!game.finished) {
            Text(
                "You run a market stall. One secret prize suit pays 10 chips a card at closing, " +
                    "and the most prize cards wins the rest of the pot.",
                color = GColors.Dim, fontSize = 12.sp, lineHeight = 16.sp,
            )
        }

        if (!game.finished) {
            for (s in Suit.entries) {
                val i = s.ordinal
                val bid = game.bids[i]
                val offer = game.offers[i]
                val held = me.hand[i]
                SuitRow(
                    suit = s,
                    held = held,
                    last = game.lastPrice(s),
                    bid = bid,
                    offer = offer,
                    outlined = s == selected || (guiding && step != null && s in step.mark),
                    bidder = bid?.let { who(it.player) } ?: "",
                    offerer = offer?.let { who(it.player) } ?: "",
                    sellEnabled = bid != null && bid.player != 0 && held > 0 && allowed("sell:${s.name}"),
                    buyEnabled = offer != null && offer.player != 0 && allowed("buy:${s.name}"),
                    sellGlow = glowing("sell:${s.name}"),
                    buyGlow = glowing("buy:${s.name}"),
                    selectable = !guiding,
                    onSelect = {
                        selected = s
                        game.lastPrice(s)?.let { price = it }
                    },
                    onSell = { play(game.sell(0, s)) },
                    onBuy = { play(game.buy(0, s)) },
                )
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GColors.CardHi).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Name your price for ${selected.emoji} ${selected.label}",
                        color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                    )
                    StepButton("−", enabled = !guiding) { price = (price - 1).coerceAtLeast(1) }
                    Text(
                        price.toString(), color = GColors.Accent, fontSize = 24.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.width(48.dp), textAlign = TextAlign.Center,
                    )
                    StepButton("+", enabled = !guiding) { price = (price + 1).coerceAtMost(Game.MAX_PRICE) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigButton(
                        "I'll pay $price", { play(game.bid(0, selected, price)) }, Modifier.weight(1f),
                        color = GColors.Mint, enabled = allowed("bid"), glow = glowing("bid"),
                    )
                    BigButton(
                        "I'll sell for $price", { play(game.offer(0, selected, price)) }, Modifier.weight(1f),
                        color = GColors.Rose, textColor = Color.White, enabled = allowed("offer"), glow = glowing("offer"),
                    )
                }
                TextButton(
                    onClick = { game.cancelAll(0); message = "Your prices were taken back."; version++ },
                    enabled = !guiding,
                ) {
                    Text("Take back my prices", color = GColors.Dim)
                }
            }

            if (message.isNotEmpty()) Text(message, color = GColors.Accent, fontSize = 14.sp)
            Text("Latest deals", color = GColors.Dim, fontSize = 13.sp)
            if (game.trades.isEmpty()) Text("No deals yet.", color = GColors.Dim, fontSize = 13.sp)
            for (t in game.trades.takeLast(5).reversed()) {
                Text(
                    "${who(t.buyer)} bought ${t.suit.emoji} from ${who(t.seller)} at ${t.price}",
                    color = Color.White, fontSize = 13.sp,
                )
            }
        } else {
            ResultPanel(
                game, tick, { who(it) },
                practice = practice,
                earned = earned,
                onAgain = { if (practice) onPlayReal() else round++ },
                onExit = onExit,
            )
        }
    }
}

@Composable
private fun SuitRow(
    suit: Suit,
    held: Int,
    last: Int?,
    bid: Quote?,
    offer: Quote?,
    outlined: Boolean,
    bidder: String,
    offerer: String,
    sellEnabled: Boolean,
    buyEnabled: Boolean,
    sellGlow: Boolean,
    buyGlow: Boolean,
    selectable: Boolean,
    onSelect: () -> Unit,
    onSell: () -> Unit,
    onBuy: () -> Unit,
) {
    val color = suitColor(suit)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GColors.Card)
            .border(BorderStroke(2.dp, if (outlined) color else Color.Transparent), RoundedCornerShape(16.dp))
            .clickable(enabled = selectable, onClick = onSelect)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(86.dp)) {
            Text("${suit.emoji} ${suit.label}", color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("You hold $held", color = Color.White, fontSize = 12.sp)
            if (last != null) Text("last $last", color = GColors.Dim, fontSize = 11.sp)
        }
        QuoteButton(
            label = when {
                bid == null -> "No buyer"
                bid.player == 0 -> "You pay ${bid.price}"
                else -> "Sell · ${bid.price}"
            },
            sub = when {
                bid == null -> ""
                bid.player == 0 -> "waiting for a seller"
                else -> "$bidder is buying"
            },
            enabled = sellEnabled,
            mine = bid != null && bid.player == 0,
            glow = sellGlow,
            color = GColors.Rose,
            onClick = onSell,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        QuoteButton(
            label = when {
                offer == null -> "No seller"
                offer.player == 0 -> "You sell at ${offer.price}"
                else -> "Buy · ${offer.price}"
            },
            sub = when {
                offer == null -> ""
                offer.player == 0 -> "waiting for a buyer"
                else -> "$offerer is selling"
            },
            enabled = buyEnabled,
            mine = offer != null && offer.player == 0,
            glow = buyGlow,
            color = GColors.Mint,
            onClick = onBuy,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuoteButton(
    label: String,
    sub: String,
    enabled: Boolean,
    mine: Boolean,
    glow: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = when {
        enabled -> color
        mine -> GColors.Accent
        else -> GColors.Dim
    }
    val edge = when {
        glow -> BorderStroke(3.dp, Color.White)
        enabled -> BorderStroke(1.dp, color)
        mine -> BorderStroke(1.dp, GColors.Accent)
        else -> BorderStroke(1.dp, GColors.CardHi)
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = edge,
        contentPadding = PaddingValues(4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = tint, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
            if (sub.isNotEmpty()) {
                Text(sub, color = GColors.Dim, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun StepButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GColors.Card, contentColor = Color.White),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.width(44.dp).height(44.dp),
    ) { Text(label, fontSize = 22.sp) }
}

@Composable
private fun Pill(text: String, color: Color) {
    Text(
        text, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(GColors.Card).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun ResultPanel(
    game: Game,
    @Suppress("UNUSED_PARAMETER") tick: Int,
    who: (Int) -> String,
    practice: Boolean,
    earned: Int,
    onAgain: () -> Unit,
    onExit: () -> Unit,
) {
    val goal = game.goal
    val big = goal.partner
    val mine = game.payouts[0]
    val best = game.payouts.maxOf { it.net }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (mine.net == best) "🏆 You won the round!" else "Round over",
            fontSize = 26.sp, fontWeight = FontWeight.Black, color = GColors.Accent,
        )
        Text(
            "The secret prize suit was ${goal.emoji} ${goal.label}",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = suitColor(goal),
        )
        Text(
            "${big.emoji} ${big.label} had 12 cards, so its partner ${goal.label} was the prize.",
            color = GColors.Dim,
        )
        Text(
            "Cards in play: " + Suit.entries.joinToString("   ") { "${it.emoji} ${game.deckCounts[it.ordinal]}" },
            color = GColors.Dim,
        )
        for (p in game.payouts.sortedByDescending { it.net }) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(GColors.Card).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(who(p.player), color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "${p.goalCards} prize cards · ${p.cardPay} chips" +
                            if (p.bonus > 0) " + ${p.bonus} from the pot" else "",
                        color = GColors.Dim, fontSize = 12.sp,
                    )
                }
                Text(
                    signed(p.net), fontSize = 20.sp, fontWeight = FontWeight.Black,
                    color = if (p.net >= 0) GColors.Mint else GColors.Rose,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(GColors.CardHi).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (earned > 0) {
                CoinIcon(22.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                when {
                    earned > 0 && practice -> "You earned $earned coins for finishing practice. Spend them at the prize stall."
                    earned > 0 -> "You earned $earned coins. Spend them at the prize stall."
                    practice -> "Win a real round to earn coins for the prize stall."
                    else -> "No coins this time. Win a round to earn some."
                },
                color = Color.White, fontWeight = FontWeight.Bold,
            )
        }
        BigButton(if (practice) "Play a real round" else "Play again", onAgain)
        BigButton("Home", onExit, color = GColors.CardHi, textColor = Color.White)
    }
}
