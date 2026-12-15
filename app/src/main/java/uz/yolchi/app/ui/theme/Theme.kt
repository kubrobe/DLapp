package uz.yolchi.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import uz.yolchi.app.R

object Palette {
    val Black = Color(0xFF000000)
    val Glass = Color(0x14FFFFFF)        // ~8% white
    val GlassBright = Color(0x21FFFFFF)  // ~13% white (pressed)
    val Hairline = Color(0x1AFFFFFF)     // 10% white
    val Highlight = Color(0x0FFFFFFF)
    val Cream = Color(0xFFEDE3CF)
    val Secondary = Color(0xFFA89F8E)
    val Muted = Color(0xFF6E675B)
    val Warm1 = Color(0xFFE2D8C4)
    val Warm2 = Color(0xFFC9BFAE)
    val Warm3 = Color(0xFF8A8173)
    val Sage = Color(0xFF9AAA94)
    val SageHover = Color(0xFFABBBA5)
    val SageTint = Color(0x249AAA94)
    val OnSage = Color(0xFF0B0B0B)
    val Amber = Color(0xFFC9A46A)
    val Clay = Color(0xFFC2705A)
}

val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
)
val GeistMono = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
    Font(R.font.geist_mono_semibold, FontWeight.SemiBold),
)

object Type {
    val h1 = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp, color = Palette.Cream)
    val h2 = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.3).sp, color = Palette.Cream)
    val h3 = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp, color = Palette.Cream)
    val body = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp, color = Palette.Cream)
    val bodyMedium = body.copy(fontWeight = FontWeight.Medium)
    val small = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp, color = Palette.Secondary)
    val label = TextStyle(fontFamily = GeistMono, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp, color = Palette.Secondary)
    val tiny = TextStyle(fontFamily = Geist, fontWeight = FontWeight.Medium, fontSize = 10.5.sp, lineHeight = 13.sp, color = Palette.Muted)
    val number = TextStyle(fontFamily = GeistMono, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 24.sp, color = Palette.Cream)
    val hero = TextStyle(fontFamily = GeistMono, fontWeight = FontWeight.Medium, fontSize = 64.sp, lineHeight = 68.sp, letterSpacing = (-2).sp, color = Palette.Cream)
}

object Motion {
    fun <T> springy() = spring<T>(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
}

@Composable
fun YolchiTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = Palette.Sage,
        onPrimary = Palette.OnSage,
        background = Palette.Black,
        onBackground = Palette.Cream,
        surface = Palette.Black,
        onSurface = Palette.Cream,
        surfaceVariant = Color(0xFF151515),
        onSurfaceVariant = Palette.Secondary,
        outline = Palette.Hairline,
        error = Palette.Clay,
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
