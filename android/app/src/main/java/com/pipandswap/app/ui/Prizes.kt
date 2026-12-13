package com.pipandswap.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Play coins and the prize stall. Coins are won in real rounds and swapped for looks:
 * hats for Pip and stall colours. They have no cash value and cannot be bought.
 */
data class Prize(val id: String, val kind: String, val value: String, val name: String, val price: Int)

const val WIN_COINS = 10
const val PRACTICE_COINS = 5

val PRIZES = listOf(
    Prize("hat-party", "hat", "party", "Party hat", 15),
    Prize("hat-top", "hat", "top", "Top hat", 40),
    Prize("hat-crown", "hat", "crown", "Crown", 80),
    Prize("stall-ocean", "stall", "ocean", "Ocean stall", 25),
    Prize("stall-sunset", "stall", "sunset", "Sunset stall", 25),
    Prize("stall-forest", "stall", "forest", "Forest stall", 25),
)

/** Coins for a finished real round: 10 for the win, plus 1 for every 10 chips of profit. */
fun coinsFor(net: Int, won: Boolean): Int = if (won) WIN_COINS + maxOf(0, net / 10) else 0

@Composable
fun CoinIcon(dp: Dp = 18.dp) {
    Canvas(Modifier.size(dp)) {
        val r = size.minDimension / 2f
        drawCircle(Color(0xFFFFC53D), r)
        drawCircle(Color(0xFFE0A100), r * 0.9f, style = Stroke(width = r * 0.2f))
        drawCircle(Color(0xFFE0A100), r * 0.45f, style = Stroke(width = r * 0.15f))
    }
}

@Composable
fun CoinPill(coins: Int) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(GColors.Card).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoinIcon()
        Spacer(Modifier.width(6.dp))
        Text(coins.toString(), color = GColors.Accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun PrizeStallScreen(
    coins: Int,
    owns: (String) -> Boolean,
    onRedeem: (Prize) -> Unit,
    onUse: (kind: String, value: String) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Prize stall", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.weight(1f),
            )
            CoinPill(coins)
        }
        Text("Win a round to earn coins, then swap them for prizes here.", color = GColors.Dim)

        Text("Hats for Pip", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        for (p in PRIZES.filter { it.kind == "hat" }) {
            PrizeRow(p, coins, owned = owns(p.id), inUse = Look.hat == p.value, onRedeem = onRedeem, onUse = onUse)
        }

        Text("Stall colours", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        PrizeRow(
            Prize("stall-gold", "stall", "gold", "Golden stall", 0), coins,
            owned = true, inUse = Look.stall == "gold", onRedeem = onRedeem, onUse = onUse,
        )
        for (p in PRIZES.filter { it.kind == "stall" }) {
            PrizeRow(p, coins, owned = owns(p.id), inUse = Look.stall == p.value, onRedeem = onRedeem, onUse = onUse)
        }

        Text(
            "Coins are play coins. They have no cash value and can only be spent in this game.",
            color = GColors.Dim, fontSize = 12.sp,
        )
    }
}

@Composable
private fun PrizeRow(
    prize: Prize,
    coins: Int,
    owned: Boolean,
    inUse: Boolean,
    onRedeem: (Prize) -> Unit,
    onUse: (kind: String, value: String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GColors.Card).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (prize.kind == "hat") {
            Mascot(GColors.Pip, dp = 56.dp, ears = 2, bounce = false, hat = prize.value)
        } else {
            val palette = STALLS[prize.value] ?: STALLS.getValue("gold")
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.night)
                    .border(2.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(palette.accent))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(prize.name, color = Color.White, fontWeight = FontWeight.Bold)
            if (owned) {
                Text("Yours", color = GColors.Dim, fontSize = 12.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoinIcon(14.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(prize.price.toString(), color = GColors.Dim, fontSize = 12.sp)
                }
            }
        }
        when {
            !owned && coins >= prize.price -> SmallButton("Get it", GColors.Mint, GColors.Night) { onRedeem(prize) }
            !owned -> Text("Need ${prize.price - coins} more", color = GColors.Dim, fontSize = 12.sp)
            inUse && prize.kind == "hat" -> SmallButton("Take off", GColors.CardHi, Color.White) { onUse("hat", "") }
            inUse -> Text("In use", color = GColors.Mint, fontWeight = FontWeight.Bold)
            else -> SmallButton("Use", GColors.Accent, GColors.Night) { onUse(prize.kind, prize.value) }
        }
    }
}

@Composable
private fun SmallButton(text: String, color: Color, textColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = textColor),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
