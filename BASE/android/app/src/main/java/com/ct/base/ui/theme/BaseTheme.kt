package com.ct.base.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.ct.base.R

val BasePurple = Color(0xFF5B21B6)
val BasePurpleLight = Color(0xFFEFEAFA)
val BaseBg = Color(0xFFF5F3FA)
val BaseText = Color(0xFF16112B)
val BaseMuted = Color(0xFF6A647D)
val BaseBorder = Color(0xFFD9D2EA)
val BaseTrack = Color(0xFFE4DFF0)
val BaseGreen = Color(0xFF0F7A4A)
val BaseGreenLight = Color(0xFFE1F2E8)
val BaseHero = Color(0xFF25104F)
val BaseTip = Color(0xFFF0EBFA)
val BaseShadow = Color(0xFF3B1480)

@OptIn(ExperimentalTextApi::class)
val Sora = FontFamily(
    Font(R.font.sora, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.sora, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.sora, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

private val Scheme = lightColorScheme(
    primary = BasePurple,
    onPrimary = Color.White,
    background = BaseBg,
    surface = Color.White,
    onBackground = BaseText,
    onSurface = BaseText
)

@Composable
fun BaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
