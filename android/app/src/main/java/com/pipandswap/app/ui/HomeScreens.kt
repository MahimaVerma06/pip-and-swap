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
    onPlay: (seconds: Int) -> Unit,
    onHowTo: () -> Unit,
    onProfile: () -> Unit,
    onKids: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mascot(GColors.Pip, dp = 72.dp, ears = 2)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Hi, $name!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Ready to trade?", color = GColors.Dim)
            }
        }
        Spacer(Modifier.height(8.dp))
        BigButton("▶  Play  ·  4 minutes", { onPlay(240) })
        BigButton("⚡  Quick game  ·  2 minutes", { onPlay(120) }, color = GColors.Mint)
        BigButton("How to play", onHowTo, color = GColors.CardHi, textColor = Color.White)
        BigButton("Profile & stats", onProfile, color = GColors.CardHi, textColor = Color.White)
        Spacer(Modifier.height(8.dp))
        BigButton("🎈 Kids Zone", onKids, color = GColors.Rose, textColor = Color.White)
    }
}

@Composable
fun HowToScreen(onBack: () -> Unit) {
    val steps = listOf(
        "The deck" to "40 cards in four suits: 🔥 Ember, ☀️ Sun, 🌊 Wave and 🍃 Leaf. One suit has 12 cards, one has 8 and two have 10. Nobody knows which is which.",
        "The goal suit" to "Ember and Sun are the warm pair; Wave and Leaf are the cool pair. The goal suit is the partner of the 12-card suit. So if Wave has 12 cards, Leaf is the goal.",
        "The pot" to "Four players each put 50 chips in the pot (200 total) and get 10 cards.",
        "Trading" to "While the clock runs, anyone can Bid (offer to buy a card) or Offer (to sell one) in any suit. Tap Buy or Sell to take someone's price. Every trade clears all the markets.",
        "Scoring" to "When time is up the goal suit is revealed. Each goal card pays 10 chips from the pot. Whoever holds the most goal cards wins the rest of the pot.",
        "Tip" to "Count your cards. A suit you hold lots of is probably common, which makes its partner more likely to be the goal. Watch what the others are keen to buy!",
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Text("How to play", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
fun ProfileScreen(profile: Profile?, onSignOut: () -> Unit, onDelete: () -> Unit, onBack: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = GColors.Dim, fontSize = 16.sp) }
        Text("Profile", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (profile == null) {
            Text("You are playing as a guest. Create an account to keep your stats.", color = GColors.Dim)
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
            Spacer(Modifier.height(8.dp))
            BigButton("Sign out", onSignOut, color = GColors.CardHi, textColor = Color.White)
            TextButton(onClick = { confirm = true }) { Text("Delete my account", color = GColors.Rose) }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete account?") },
            text = { Text("Your account and stats will be removed from this phone. This cannot be undone.") },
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
