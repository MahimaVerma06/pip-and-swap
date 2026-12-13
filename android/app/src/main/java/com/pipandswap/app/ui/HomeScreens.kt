package com.pipandswap.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.data.Profile

@Composable
fun HomeScreen(
    name: String,
    coins: Int,
    onPlay: (seconds: Int) -> Unit,
    onPractice: () -> Unit,
    onShop: () -> Unit,
    onHowTo: () -> Unit,
    onProfile: () -> Unit,
    onKids: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mascot(GColors.Pip, dp = 72.dp, ears = 2, hat = Look.hat)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Hi, $name!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Your market stall is ready. Buy low, sell high.", color = GColors.Dim)
            }
            Spacer(Modifier.width(8.dp))
            CoinPill(coins)
        }
        Spacer(Modifier.height(8.dp))
        BigButton("🎓  Practice round · learn in 1 minute", onPractice, color = Color.White, textColor = GColors.KidsInk)
        BigButton("▶  Play  ·  4 minutes", { onPlay(240) })
        BigButton("⚡  Quick game  ·  2 minutes", { onPlay(120) }, color = GColors.Mint)
        BigButton("🎁  Prize stall · spend your coins", onShop, color = GColors.CardHi, textColor = Color.White)
        BigButton("How to play", onHowTo, color = GColors.CardHi, textColor = Color.White)
        BigButton("Profile & stats", onProfile, color = GColors.CardHi, textColor = Color.White)
        Spacer(Modifier.height(8.dp))
        BigButton("🎈 Kids Zone", onKids, color = GColors.Rose, textColor = Color.White)
    }
}

@Composable
fun HowToScreen(onPractice: () -> Unit, onBack: () -> Unit) {
    val steps = listOf(
        "Who you are" to "You run a stall at the night market, next to three other traders: Nova, Rex and Juno. Everyone starts with 10 cards and 300 chips, after putting 50 chips each into a prize pot of 200.",
        "The cards" to "40 cards in four suits: 🔥 Ember, ☀️ Sun, 🌊 Wave and 🍃 Leaf. One suit has 12 cards, one has 8 and two have 10. Nobody knows which is which.",
        "The secret prize suit" to "Ember and Sun are partners; Wave and Leaf are partners. The prize suit is the partner of the 12-card suit. So if Wave is the big suit, Leaf is the prize.",
        "Buying and selling" to "Like haggling at a market. Say what you would pay for a card, or what you would sell one for, and wait for someone to agree. Or press Buy or Sell to take another trader's price straight away. Every deal wipes all the prices off the board.",
        "Closing time" to "When the clock runs out the prize suit is revealed. Each prize card pays 10 chips from the pot. Whoever holds the most prize cards wins the rest of the pot. All other cards pay nothing.",
        "Coins and prizes" to "Win a real round and you earn $WIN_COINS coins, plus 1 more for every 10 chips of profit. Spend them at the prize stall on hats for Pip and new colours for your stall. They are play coins: no cash value.",
        "Tip" to "Count your cards. A suit you hold lots of is probably the big one, which makes its partner the likely prize. And watch what the others are keen to buy!",
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Text("How to play", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
        BigButton("🎓  Try a practice round", onPractice, color = Color.White, textColor = GColors.KidsInk)
        for ((title, body) in steps) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GColors.Card).padding(16.dp),
            ) {
                Text(title, color = GColors.Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(4.dp))
                Text(body, color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: Profile?,
    coins: Int,
    prizes: Int,
    onSignOut: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var confirm by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Text("Profile", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (profile == null) {
            Text("You are playing as a guest. Create an account to keep your stats.", color = GColors.Dim)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Coins", coins.toString(), Modifier.weight(1f))
                Stat("Prizes", "$prizes of ${PRIZES.size}", Modifier.weight(1f))
            }
            BigButton("Back to welcome", onSignOut)
        } else {
            Text(profile.name, fontSize = 22.sp, color = GColors.Accent, fontWeight = FontWeight.Bold)
            Text(profile.email, color = GColors.Dim)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Games", profile.games.toString(), Modifier.weight(1f))
                Stat("Wins", profile.wins.toString(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Total chips", signed(profile.totalNet), Modifier.weight(1f))
                Stat("Best game", if (profile.games == 0) "–" else signed(profile.bestNet), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("Coins", coins.toString(), Modifier.weight(1f))
                Stat("Prizes", "$prizes of ${PRIZES.size}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            BigButton("Sign out", onSignOut, color = GColors.CardHi, textColor = Color.White)
            TextButton(onClick = { confirm = true }) { Text("Delete my account", color = GColors.Rose) }
        }
        PrivacyLink()
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete account?") },
            text = { Text("Your account, stats, coins and prizes will be removed from this phone. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { confirm = false; onDelete() }) { Text("Delete", color = GColors.Rose) }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
    }
}

fun signed(n: Int): String = if (n > 0) "+$n" else n.toString()

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(GColors.Card).padding(16.dp)) {
        Text(label, color = GColors.Dim, fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}
