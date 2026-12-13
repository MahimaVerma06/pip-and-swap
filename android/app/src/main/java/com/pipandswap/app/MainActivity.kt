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
import androidx.compose.runtime.getValue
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
    WELCOME, SIGN_IN, SIGN_UP, HOME, GAME, HOW_TO, PROFILE,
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

    val grownUpRoot = if (profile != null || guest) Screen.HOME else Screen.WELCOME

    fun back() {
        speaker.stop()
        screen = when (screen) {
            Screen.SIGN_IN, Screen.SIGN_UP -> Screen.WELCOME
            Screen.GAME, Screen.HOW_TO, Screen.PROFILE -> Screen.HOME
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
                        if (err == null) { profile = store.current(); screen = Screen.HOME }
                        err
                    },
                    onBack = { back() },
                )
                Screen.SIGN_UP -> SignUpScreen(
                    onSubmit = { name, email, pw ->
                        val err = store.signUp(name, email, pw)
                        if (err == null) { profile = store.current(); screen = Screen.HOME }
                        err
                    },
                    onBack = { back() },
                )
                Screen.HOME -> HomeScreen(
                    name = profile?.name ?: "Guest",
                    onPlay = { secs -> roundSeconds = secs; screen = Screen.GAME },
                    onHowTo = { screen = Screen.HOW_TO },
                    onProfile = { screen = Screen.PROFILE },
                    onKids = { screen = Screen.KIDS_HOME },
                )
                Screen.GAME -> GameScreen(
                    playerName = profile?.name ?: "You",
                    roundSeconds = roundSeconds,
                    onFinished = { net, won ->
                        store.recordGame(net, won)
                        profile = store.current()
                    },
                    onExit = { back() },
                )
                Screen.HOW_TO -> HowToScreen(onBack = { back() })
                Screen.PROFILE -> ProfileScreen(
                    profile = profile,
                    onSignOut = {
                        store.signOut(); profile = null; guest = false; screen = Screen.WELCOME
                    },
                    onDelete = {
                        store.deleteAccount(); profile = null; guest = false; screen = Screen.WELCOME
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
