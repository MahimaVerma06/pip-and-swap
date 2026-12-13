package com.pipandswap.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipandswap.app.engine.Suit

object GColors {
    val Night = Color(0xFF12122B)
    val Card = Color(0xFF1F1F47)
    val CardHi = Color(0xFF2C2C63)
    val Accent = Color(0xFFFFC53D)
    val Mint = Color(0xFF4FE3B0)
    val Rose = Color(0xFFFF6B8B)
    val Dim = Color(0xFFB6B6D8)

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
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = textColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
