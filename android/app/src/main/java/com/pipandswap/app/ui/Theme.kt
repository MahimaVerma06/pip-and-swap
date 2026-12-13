package com.pipandswap.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.engine.Suit

const val PRIVACY_URL = "https://mahimaverma06.github.io/pip-and-swap/privacy.html"

/**
 * What the player has in use from the prize stall. These are Compose state, so every
 * screen that reads a colour or draws Pip redraws when the player picks something new.
 */
object Look {
    var stall by mutableStateOf("gold")
    var hat by mutableStateOf("")
}

class Palette(val night: Color, val card: Color, val cardHi: Color, val accent: Color, val dim: Color)

/** Stall colours. "gold" is the free default; the others are won at the prize stall. */
val STALLS: Map<String, Palette> = mapOf(
    "gold" to Palette(Color(0xFF12122B), Color(0xFF1F1F47), Color(0xFF2C2C63), Color(0xFFFFC53D), Color(0xFFB6B6D8)),
    "ocean" to Palette(Color(0xFF0D1B33), Color(0xFF16294D), Color(0xFF203A6B), Color(0xFF5CC8FF), Color(0xFFB3C6E6)),
    "sunset" to Palette(Color(0xFF2A1226), Color(0xFF421B3C), Color(0xFF5C2752), Color(0xFFFF9F6B), Color(0xFFE0BCD4)),
    "forest" to Palette(Color(0xFF0F2420), Color(0xFF183A33), Color(0xFF235247), Color(0xFF7BE495), Color(0xFFB4D6CB)),
)

object GColors {
    private val palette: Palette get() = STALLS[Look.stall] ?: STALLS.getValue("gold")

    val Night: Color get() = palette.night
    val Card: Color get() = palette.card
    val CardHi: Color get() = palette.cardHi
    val Accent: Color get() = palette.accent
    val Dim: Color get() = palette.dim
    val Mint = Color(0xFF4FE3B0)
    val Rose = Color(0xFFFF6B8B)

    // Kids Zone cast
    val Giggi = Color(0xFFFFD23F)
    val Momo = Color(0xFFFF8FB1)
    val Pip = Color(0xFF5CC8FF)
    val Bubbles = Color(0xFF7BE495)
    val KidsInk = Color(0xFF2B2B4A)
}

fun suitColor(s: Suit): Color = when (s) {
    Suit.EMBER -> Color(0xFFFF6B4A)
    Suit.SUN -> Color(0xFFFFC53D)
    Suit.WAVE -> Color(0xFF4DA8FF)
    Suit.LEAF -> Color(0xFF5BD68A)
}

@Composable
fun PipAndSwapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = GColors.Accent,
            onPrimary = GColors.Night,
            secondary = GColors.Mint,
            onSecondary = GColors.Night,
            background = GColors.Night,
            onBackground = Color.White,
            surface = GColors.Card,
            onSurface = Color.White,
            surfaceVariant = GColors.CardHi,
            onSurfaceVariant = GColors.Dim,
            error = GColors.Rose,
        ),
        content = content,
    )
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = GColors.Accent,
    textColor: Color = GColors.Night,
    enabled: Boolean = true,
    /** Draws a white ring: the practice round uses it to show which button to press. */
    glow: Boolean = false,
) {
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(if (glow) Modifier.border(3.dp, Color.White, shape) else Modifier),
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = textColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

/** Opens the privacy policy web page in the phone's browser. */
@Composable
fun PrivacyLink() {
    val uri = LocalUriHandler.current
    TextButton(onClick = { uri.openUri(PRIVACY_URL) }) {
        Text("Privacy policy", color = GColors.Accent, fontSize = 13.sp)
    }
}
