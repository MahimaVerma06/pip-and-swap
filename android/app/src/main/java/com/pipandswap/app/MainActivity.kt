package com.pipandswap.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.pipandswap.app.data.ProfileStore
import com.pipandswap.app.kids.FruitSwapScreen
import com.pipandswap.app.kids.KidsBackground
import com.pipandswap.app.kids.KidsHomeScreen
import com.pipandswap.app.kids.KidsStories
import com.pipandswap.app.kids.ParentGateScreen
import com.pipandswap.app.kids.Speaker
import com.pipandswap.app.kids.StickerBookScreen
import com.pipandswap.app.kids.StoryScreen
import com.pipandswap.app.ui.GColors
import com.pipandswap.app.ui.GameScreen
import com.pipandswap.app.ui.PipAndSwapTheme
import com.pipandswap.app.ui.HomeScreen
import com.pipandswap.app.ui.HowToScreen
import com.pipandswap.app.ui.Look
import com.pipandswap.app.ui.PRACTICE_COINS
import com.pipandswap.app.ui.PrizeStallScreen
import com.pipandswap.app.ui.coinsFor
import com.pipandswap.app.ui.ProfileScreen
import com.pipandswap.app.ui.SignInScreen
import com.pipandswap.app.ui.SignUpScreen
import com.pipandswap.app.ui.WelcomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PipAndSwapTheme { PipAndSwapApp() } }
    }
}

enum class Screen(val kids: Boolean = false) {
    WELCOME, SIGN_IN, SIGN_UP, HOME, GAME, HOW_TO, PROFILE, SHOP,
    KIDS_HOME(true), KIDS_GAME(true), KIDS_STORY(true), KIDS_SONG(true), KIDS_STICKERS(true), PARENT_GATE(true),
}

@Composable
fun PipAndSwapApp() {
    val context = LocalContext.current
    val store = remember { ProfileStore(context) }
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    var profile by remember { mutableStateOf(store.current()) }
    var guest by rememberSaveable { mutableStateOf(false) }
    var screen by rememberSaveable { mutableStateOf(if (store.current() != null) Screen.HOME else Screen.WELCOME) }
    var roundSeconds by rememberSaveable { mutableIntStateOf(240) }
    var kidsVersion by remember { mutableIntStateOf(0) }
    var practice by rememberSaveable { mutableStateOf(false) }
    var coins by remember { mutableIntStateOf(store.coins()) }
    var ownedPrizes by remember { mutableStateOf(store.owned()) }

    // The wallet belongs to the signed-in account (or the guest), so re-read it whenever
    // the account changes or coins are earned or spent.
    fun syncWallet() {
        coins = store.coins()
        ownedPrizes = store.owned()
        Look.stall = store.stall()
        Look.hat = store.hat()
    }
    LaunchedEffect(Unit) { syncWallet() }

    val grownUpRoot = if (profile != null || guest) Screen.HOME else Screen.WELCOME

    fun back() {
        speaker.stop()
        screen = when (screen) {
            Screen.SIGN_IN, Screen.SIGN_UP -> Screen.WELCOME
            Screen.GAME, Screen.HOW_TO, Screen.PROFILE, Screen.SHOP -> Screen.HOME
            Screen.KIDS_HOME -> Screen.PARENT_GATE
            Screen.PARENT_GATE, Screen.KIDS_GAME, Screen.KIDS_STORY, Screen.KIDS_SONG, Screen.KIDS_STICKERS -> Screen.KIDS_HOME
            else -> screen
        }
    }
    BackHandler(enabled = screen != Screen.WELCOME && screen != Screen.HOME) { back() }

    Box(Modifier.fillMaxSize().background(GColors.Night)) {
        if (screen.kids) KidsBackground()
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            when (screen) {
                Screen.WELCOME -> WelcomeScreen(
                    onSignIn = { screen = Screen.SIGN_IN },
                    onSignUp = { screen = Screen.SIGN_UP },
                    onGuest = { guest = true; screen = Screen.HOME },
                    onKids = { screen = Screen.KIDS_HOME },
                )
                Screen.SIGN_IN -> SignInScreen(
                    onSubmit = { email, pw ->
                        val err = store.signIn(email, pw)
                        if (err == null) { profile = store.current(); syncWallet(); screen = Screen.HOME }
                        err
                    },
                    onBack = { back() },
                )
                Screen.SIGN_UP -> SignUpScreen(
                    onSubmit = { name, email, pw ->
                        val err = store.signUp(name, email, pw)
                        if (err == null) { profile = store.current(); syncWallet(); screen = Screen.HOME }
                        err
                    },
                    onBack = { back() },
                )
                Screen.HOME -> HomeScreen(
                    name = profile?.name ?: "Guest",
                    coins = coins,
                    onPlay = { secs -> practice = false; roundSeconds = secs; screen = Screen.GAME },
                    onPractice = { practice = true; screen = Screen.GAME },
                    onShop = { screen = Screen.SHOP },
                    onHowTo = { screen = Screen.HOW_TO },
                    onProfile = { screen = Screen.PROFILE },
                    onKids = { screen = Screen.KIDS_HOME },
                )
                // key(practice): leaving the practice round for a real one starts a fresh screen.
                Screen.GAME -> key(practice) {
                    GameScreen(
                        playerName = profile?.name ?: "You",
                        roundSeconds = roundSeconds,
                        practice = practice,
                        onFinished = { net, won ->
                            store.recordGame(net, won)
                            profile = store.current()
                            val earned = coinsFor(net, won)
                            if (earned > 0) store.addCoins(earned)
                            syncWallet()
                            earned
                        },
                        onPracticeFinished = {
                            val earned = if (store.once("practiceReward")) PRACTICE_COINS else 0
                            if (earned > 0) store.addCoins(earned)
                            syncWallet()
                            earned
                        },
                        onPlayReal = { roundSeconds = 240; practice = false },
                        onExit = { back() },
                    )
                }
                Screen.HOW_TO -> HowToScreen(
                    onPractice = { practice = true; screen = Screen.GAME },
                    onBack = { back() },
                )
                Screen.PROFILE -> ProfileScreen(
                    profile = profile,
                    coins = coins,
                    prizes = ownedPrizes.size,
                    onSignOut = {
                        store.signOut(); profile = null; guest = false; syncWallet(); screen = Screen.WELCOME
                    },
                    onDelete = {
                        store.deleteAccount(); profile = null; guest = false; syncWallet(); screen = Screen.WELCOME
                    },
                    onBack = { back() },
                )
                Screen.SHOP -> PrizeStallScreen(
                    coins = coins,
                    owns = { it in ownedPrizes },
                    onRedeem = { prize ->
                        if (store.redeem(prize.id, prize.price)) store.use(prize.kind, prize.value)
                        syncWallet()
                    },
                    onUse = { kind, value ->
                        store.use(kind, value)
                        syncWallet()
                    },
                    onBack = { back() },
                )
                Screen.KIDS_HOME -> KidsHomeScreen(
                    stars = remember(kidsVersion) { store.kidsStars() },
                    onGame = { screen = Screen.KIDS_GAME },
                    onStory = { screen = Screen.KIDS_STORY },
                    onSong = { screen = Screen.KIDS_SONG },
                    onStickers = { screen = Screen.KIDS_STICKERS },
                    onGrownUps = { screen = Screen.PARENT_GATE },
                )
                Screen.KIDS_GAME -> FruitSwapScreen(
                    speaker = speaker,
                    onReward = { stars, sticker -> store.addKidsReward(stars, sticker); kidsVersion++ },
                    onBack = { back() },
                )
                Screen.KIDS_STORY -> StoryScreen("The Giggle Market", KidsStories.market, speaker, onBack = { back() })
                Screen.KIDS_SONG -> StoryScreen("The Swap Song", KidsStories.song, speaker, onBack = { back() })
                Screen.KIDS_STICKERS -> StickerBookScreen(
                    stars = remember(kidsVersion) { store.kidsStars() },
                    stickers = remember(kidsVersion) { store.kidsStickers() },
                    onBack = { back() },
                )
                Screen.PARENT_GATE -> ParentGateScreen(
                    onPass = { screen = grownUpRoot },
                    onCancel = { screen = Screen.KIDS_HOME },
                )
            }
        }
    }
}
