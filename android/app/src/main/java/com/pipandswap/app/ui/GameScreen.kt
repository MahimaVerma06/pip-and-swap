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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.engine.ActionResult
import com.pipandswap.app.engine.Bot
import com.pipandswap.app.engine.Game
import com.pipandswap.app.engine.Quote
import com.pipandswap.app.engine.Suit
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GameScreen(
    playerName: String,
    roundSeconds: Int,
    onFinished: (net: Int, won: Boolean) -> Unit,
    onExit: () -> Unit,
) {
    var round by remember { mutableIntStateOf(0) }
    val game = remember(round) { Game(listOf(playerName, "Nova", "Rex", "Juno"), roundSeconds) }
    val bots = remember(round) { listOf(Bot(1), Bot(2), Bot(3)) }
    // The engine is plain Kotlin, so we bump this counter after every change to redraw.
    var version by remember { mutableIntStateOf(0) }
    var message by remember(round) { mutableStateOf("Tap a suit, set a price, then Bid or Offer.") }
    var selected by remember { mutableStateOf(Suit.EMBER) }
    var price by remember { mutableIntStateOf(5) }
    val latestOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(round) {
        while (!game.finished) {
            delay(1000)
            for (b in bots) if (Random.nextDouble() < 0.35) b.act(game)
            game.tick()
            version++
        }
        val me = game.payouts[0]
        latestOnFinished(me.net, me.net == game.payouts.maxOf { it.net })
    }

    fun who(i: Int): String = if (i == 0) "You" else game.players[i].name

    fun act(r: ActionResult) {
        message = when (r) {
            is ActionResult.Ok -> "Quote posted."
            is ActionResult.Traded ->
                "${who(r.trade.buyer)} bought ${r.trade.suit.emoji} from ${who(r.trade.seller)} at ${r.trade.price}."
            is ActionResult.Rejected -> r.reason
        }
        version++
    }

    val tick = version // reading it here makes this screen redraw on every change
    val me = game.players[0]

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill("⏱ ${game.secondsLeft / 60}:${(game.secondsLeft % 60).toString().padStart(2, '0')}", GColors.Accent)
            Spacer(Modifier.width(8.dp))
            Pill("Chips ${me.chips}", GColors.Mint)
            Spacer(Modifier.width(8.dp))
            Pill("Pot ${game.pot}", GColors.Dim)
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

        if (!game.finished) {
            for (s in Suit.entries) {
                val i = s.ordinal
                SuitRow(
                    suit = s,
                    held = me.hand[i],
                    bid = game.bids[i],
                    offer = game.offers[i],
                    selected = s == selected,
                    bidder = game.bids[i]?.let { who(it.player) } ?: "",
                    offerer = game.offers[i]?.let { who(it.player) } ?: "",
                    onSelect = {
                        selected = s
                        game.lastPrice(s)?.let { price = it }
                    },
                    onSell = { act(game.sell(0, s)) },
                    onBuy = { act(game.buy(0, s)) },
                )
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GColors.CardHi).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Your price for ${selected.emoji} ${selected.label}",
                        color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                    )
                    StepButton("−") { price = (price - 1).coerceAtLeast(1) }
                    Text(
                        price.toString(), color = GColors.Accent, fontSize = 24.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.width(48.dp), textAlign = TextAlign.Center,
                    )
                    StepButton("+") { price = (price + 1).coerceAtMost(Game.MAX_PRICE) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BigButton("Bid $price", { act(game.bid(0, selected, price)) }, Modifier.weight(1f), color = GColors.Mint)
                    BigButton("Offer $price", { act(game.offer(0, selected, price)) }, Modifier.weight(1f), color = GColors.Rose, textColor = Color.White)
                }
                TextButton(onClick = { game.cancelAll(0); message = "Your quotes were cancelled."; version++ }) {
                    Text("Cancel my quotes", color = GColors.Dim)
                }
            }

            Text(message, color = GColors.Accent, fontSize = 14.sp)
            Text("Recent trades", color = GColors.Dim, fontSize = 13.sp)
            for (t in game.trades.takeLast(5).reversed()) {
                Text(
                    "${who(t.buyer)} bought ${t.suit.emoji} from ${who(t.seller)} at ${t.price}",
                    color = Color.White, fontSize = 13.sp,
                )
            }
        } else {
            ResultPanel(game, tick, { who(it) }, onAgain = { round++ }, onExit = onExit)
        }
    }
}

@Composable
private fun SuitRow(
    suit: Suit,
    held: Int,
    bid: Quote?,
    offer: Quote?,
    selected: Boolean,
    bidder: String,
    offerer: String,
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
            .border(BorderStroke(2.dp, if (selected) color else Color.Transparent), RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(86.dp)) {
            Text("${suit.emoji} ${suit.label}", color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("You hold $held", color = Color.White, fontSize = 12.sp)
        }
        QuoteButton(
            label = if (bid == null) "No bid" else "Sell ${bid.price}",
            sub = if (bid == null) "" else "bid: $bidder",
            enabled = bid != null && bid.player != 0 && held > 0,
            color = GColors.Rose,
            onClick = onSell,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        QuoteButton(
            label = if (offer == null) "No offer" else "Buy ${offer.price}",
            sub = if (offer == null) "" else "offer: $offerer",
            enabled = offer != null && offer.player != 0,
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
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (enabled) color else GColors.CardHi),
        contentPadding = PaddingValues(4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = if (enabled) color else GColors.Dim, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (sub.isNotEmpty()) Text(sub, color = GColors.Dim, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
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
    onAgain: () -> Unit,
    onExit: () -> Unit,
) {
    val goal = game.goal
    val mine = game.payouts[0]
    val best = game.payouts.maxOf { it.net }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (mine.net == best) "🏆 You won the round!" else "Round over",
            fontSize = 26.sp, fontWeight = FontWeight.Black, color = GColors.Accent,
        )
        Text(
            "The goal suit was ${goal.emoji} ${goal.label}",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = suitColor(goal),
        )
        Text(
            "Deck: " + Suit.entries.joinToString("   ") { "${it.emoji} ${game.deckCounts[it.ordinal]}" },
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
                        "${p.goalCards} goal cards · ${p.cardPay} + bonus ${p.bonus}",
                        color = GColors.Dim, fontSize = 12.sp,
                    )
                }
                Text(
                    signed(p.net), fontSize = 20.sp, fontWeight = FontWeight.Black,
                    color = if (p.net >= 0) GColors.Mint else GColors.Rose,
                )
            }
        }
        BigButton("Play again", onAgain)
        BigButton("Home", onExit, color = GColors.CardHi, textColor = Color.White)
    }
}
