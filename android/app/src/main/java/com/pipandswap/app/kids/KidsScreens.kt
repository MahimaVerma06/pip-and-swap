package com.pipandswap.app.kids

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.engine.FruitSwap
import com.pipandswap.app.ui.BigButton
import com.pipandswap.app.ui.GColors
import com.pipandswap.app.ui.Look
import com.pipandswap.app.ui.Mascot
import kotlin.random.Random

private val Ink = GColors.KidsInk
private val friendColors = listOf(GColors.Momo, GColors.Pip, GColors.Bubbles)
val STICKERS = listOf("🦄", "🚀", "🌈", "🐳", "🦖", "🎈", "🍭", "🐝", "🦋", "🎨", "🏆", "🌟")

class StoryPage(val text: String, val cast: List<Int>)

/** Original Pip & Swap stories. cast: 0 Giggi, 1 Momo, 2 Pip, 3 Bubbles */
object KidsStories {
    val market = listOf(
        StoryPage("Welcome to the Giggle Market! This is Giggi. Giggi loves fruit, and loves to share.", listOf(0)),
        StoryPage("Every morning, friends bring baskets of fruit. Momo has strawberries. Pip has oranges. Bubbles has grapes and kiwis.", listOf(1, 2, 3)),
        StoryPage("One fruit each day is the secret Giggle Fruit. Nobody knows which one! Giggi only whispers little clues.", listOf(0)),
        StoryPage("Friends swap fruit with each other. I will give you my orange for your kiwi! You can say yes, or no thank you.", listOf(2, 3)),
        StoryPage("Listen to the clues and think. Which fruit could be the Giggle Fruit? Try to collect lots of it!", listOf(0, 1)),
        StoryPage("When the bell rings, the Giggle Fruit is revealed, and everybody giggles! Swapping is fun when everyone is happy. Ready to play?", listOf(0, 1, 2, 3)),
    )
    val song = listOf(
        StoryPage("Swap, swap, swap with me, one for you and one for me!", listOf(0, 1)),
        StoryPage("Strawberry red and orange bright, trade them left and trade them right!", listOf(1, 2)),
        StoryPage("Grapes go pop and kiwis roll, filling up my basket bowl!", listOf(3, 0)),
        StoryPage("Share a smile and shout hooray, Giggle Fruit will save the day!", listOf(0, 1, 2, 3)),
    )
}

@Composable
fun KidsBackground() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF8EE3FF), Color(0xFFD9F7FF), Color(0xFFFFF3B0))),
        ),
    )
}

@Composable
fun CastMascot(who: Int, dp: androidx.compose.ui.unit.Dp) {
    val color = when (who) {
        0 -> GColors.Giggi
        1 -> GColors.Momo
        2 -> GColors.Pip
        else -> GColors.Bubbles
    }
    Mascot(color, dp = dp, ears = who, hat = if (who == 2) Look.hat else "")
}

@Composable
private fun KidsTitle(text: String) {
    Text(text, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Ink, textAlign = TextAlign.Center)
}

@Composable
private fun KidsBack(onBack: () -> Unit) {
    TextButton(onClick = onBack) { Text("‹ Back", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun KidsHomeScreen(
    stars: Int,
    onGame: () -> Unit,
    onStory: () -> Unit,
    onSong: () -> Unit,
    onStickers: () -> Unit,
    onGrownUps: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            CastMascot(1, 60.dp)
            CastMascot(0, 100.dp)
            CastMascot(2, 60.dp)
            CastMascot(3, 60.dp)
        }
        KidsTitle("Giggle Market")
        Text("⭐ $stars stars", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        BigButton("🍓  Fruit Swap game", onGame, color = Color(0xFFFF6B8B), textColor = Color.White)
        BigButton("📖  Story time", onStory, color = Color(0xFF7C5CFF), textColor = Color.White)
        BigButton("🎵  The Swap Song", onSong, color = Color(0xFF22B8A7), textColor = Color.White)
        BigButton("🌟  My stickers", onStickers, color = Color(0xFFFF9F1C), textColor = Color.White)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onGrownUps) { Text("🔒 Grown-ups", color = Ink) }
    }
}

@Composable
fun StoryScreen(title: String, pages: List<StoryPage>, speaker: Speaker, onBack: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val current = pages[page]
    LaunchedEffect(page) { speaker.say(current.text) }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth()) { KidsBack(onBack) }
        KidsTitle(title)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (c in current.cast) CastMascot(c, if (current.cast.size > 2) 76.dp else 120.dp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            current.text,
            fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(20.dp),
        )
        Spacer(Modifier.weight(1f))
        Text("${page + 1} / ${pages.size}", color = Ink)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("◀", { if (page > 0) page-- }, Modifier.weight(1f), color = Color.White, textColor = Ink, enabled = page > 0)
            BigButton("🔊", { speaker.say(current.text) }, Modifier.weight(1f), color = Color(0xFFFF9F1C), textColor = Color.White)
            if (page < pages.size - 1) {
                BigButton("▶", { page++ }, Modifier.weight(1f), color = Color(0xFF7C5CFF), textColor = Color.White)
            } else {
                BigButton("Done", onBack, Modifier.weight(1f), color = Color(0xFF22B8A7), textColor = Color.White)
            }
        }
    }
}

@Composable
fun FruitSwapScreen(speaker: Speaker, onReward: (stars: Int, sticker: String) -> Unit, onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
    val game = remember(round) { FruitSwap() }
    val sticker = remember(round) { STICKERS.random() }
    var version by remember { mutableIntStateOf(0) }
    val tick = version
    val fruits = FruitSwap.FRUITS
    val names = FruitSwap.NAMES
    val offer = game.offer

    val clueText = buildString {
        append("Psst! The Giggle Fruit is not the ${names[game.clues[0]]}")
        if (game.cluesShown > 1) append(", and not the ${names[game.clues[1]]}")
        append("!")
    }

    LaunchedEffect(round, game.cluesShown) { speaker.say(clueText) }
    LaunchedEffect(round, game.finished) {
        if (game.finished) {
            onReward(game.stars, sticker)
            speaker.say("The Giggle Fruit was the ${names[game.giggle]}! You got ${game.stars} stars!")
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            KidsBack(onBack)
            Spacer(Modifier.weight(1f))
            if (!game.finished) Text("Swap ${game.turn + 1} of ${FruitSwap.TURNS}", color = Ink, fontWeight = FontWeight.Bold)
        }

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CastMascot(0, 64.dp)
            Spacer(Modifier.width(10.dp))
            Text(clueText, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }

        if (!game.finished && offer != null) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFFFFFBEA)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Mascot(friendColors[offer.friend], dp = 96.dp, ears = offer.friend + 1)
                Text(
                    "${FruitSwap.FRIENDS[offer.friend]} says: swap with me?",
                    color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fruits[offer.give], fontSize = 56.sp)
                        Text("you get", color = Ink)
                    }
                    Text("  ⇄  ", fontSize = 34.sp, color = Ink)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(fruits[offer.want], fontSize = 56.sp)
                        Text("you give", color = Ink)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("👍 Swap!", { game.answer(true); version++ }, Modifier.weight(1f), color = Color(0xFF22B8A7), textColor = Color.White)
                    BigButton("No thanks", { game.answer(false); version++ }, Modifier.weight(1f), color = Color.White, textColor = Ink)
                }
            }
        }

        if (game.finished) {
            Celebration(stars = game.stars)
            Text(
                "The Giggle Fruit was ${fruits[game.giggle]}!",
                fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink, textAlign = TextAlign.Center,
            )
            Text(
                "You collected ${game.giggleCount}. New sticker: $sticker",
                fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Bold,
            )
            BigButton("Play again", { round++; version++ }, color = Color(0xFFFF6B8B), textColor = Color.White)
        }

        Text("Your basket", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            // `tick` is read above so the basket redraws after each swap
            for (f in game.basket.sorted()) Text(fruits[f], fontSize = 36.sp)
        }
        if (tick < 0) Spacer(Modifier.height(0.dp))
    }
}

@Composable
private fun Celebration(stars: Int) {
    val t = rememberInfiniteTransition(label = "stars")
    val pulse by t.animateFloat(0.85f, 1.15f, infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "pulse")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(3) { i ->
            Text(
                if (i < stars) "⭐" else "☆",
                fontSize = 56.sp,
                color = Ink,
                modifier = Modifier.graphicsLayer {
                    val s = if (i < stars) pulse else 1f
                    scaleX = s
                    scaleY = s
                },
            )
        }
    }
}

@Composable
fun StickerBookScreen(stars: Int, stickers: List<String>, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth()) { KidsBack(onBack) }
        KidsTitle("My stickers")
        Text("⭐ $stars stars", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        for (rowItems in STICKERS.chunked(3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (s in rowItems) {
                    val owned = s in stickers
                    Box(
                        Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(20.dp))
                            .background(if (owned) Color.White else Color(0x55FFFFFF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (owned) s else "?", fontSize = 44.sp, color = Ink)
                    }
                }
            }
        }
        Text("Play Fruit Swap to win more!", color = Ink)
    }
}

@Composable
fun ParentGateScreen(onPass: () -> Unit, onCancel: () -> Unit) {
    val a = remember { Random.nextInt(6, 10) }
    val b = remember { Random.nextInt(6, 10) }
    var answer by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        KidsTitle("Grown-ups only")
        Text("To leave Kids Zone, please answer:", color = Ink, fontSize = 18.sp)
        Text("$a × $b = ?", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Ink)
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it.filter(Char::isDigit).take(3); wrong = false },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        if (wrong) Text("Not quite. Try again.", color = Color(0xFFD7263D), fontWeight = FontWeight.Bold)
        BigButton("Continue", { if (answer.toIntOrNull() == a * b) onPass() else wrong = true }, color = Color(0xFF7C5CFF), textColor = Color.White)
        BigButton("Back to Kids Zone", onCancel, color = Color.White, textColor = Ink)
    }
}
