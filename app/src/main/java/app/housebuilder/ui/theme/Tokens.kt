package app.housebuilder.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.housebuilder.R

/**
 * House Builder design tokens. Mirrors design/tokens.css from the design canvas:
 * neutral surfaces, one accent (ink), one corner radius, a 4/8 spacing scale.
 */
object HB {
    // Colour: neutral surfaces + one accent (ink)
    val Bg = Color(0xFFEDEDEB)
    val BgLight = Color(0xFFFBFBFA)
    val BgShade = Color(0xFFCFCFCD)
    val Surface = Color(0xE6FFFFFF)        // glass panels (no backdrop blur on Android: a denser white)
    val SurfaceSolid = Color(0xFFFFFFFF)
    val Field = Color(0xFFF1F1EF)
    val Line = Color(0x14141416)
    val Ink = Color(0xFF141416)            // the one accent
    val OnInk = Color(0xFFFFFFFF)
    val Text2 = Color(0xFF4F4F55)          // 8.0:1 on white
    val Text3 = Color(0xFF66666C)          // 5.7:1 on white

    // Shape and space
    val Radius = 16.dp
    val S1 = 4.dp
    val S2 = 8.dp
    val S3 = 12.dp
    val S4 = 16.dp
    val S5 = 24.dp
    val S6 = 32.dp
    val S7 = 48.dp
    val S8 = 64.dp
    val Touch = 44.dp

    // Motion
    const val DurationMs = 180
}

object HBType {
    val Display = FontFamily(Font(R.font.instrument_serif, FontWeight.Normal))
    val Ui = FontFamily(
        Font(R.font.geist, FontWeight.Normal),
        Font(R.font.geist, FontWeight.Medium),
        Font(R.font.geist, FontWeight.SemiBold),
    )
    val Mono = FontFamily(Font(R.font.geist_mono, FontWeight.Normal), Font(R.font.geist_mono, FontWeight.Medium))

    val Title = TextStyle(fontFamily = Display, fontSize = 24.sp, lineHeight = 26.sp, color = HB.Ink)
    val TitleLarge = TextStyle(fontFamily = Display, fontSize = 32.sp, lineHeight = 34.sp, color = HB.Ink)
    val Body = TextStyle(fontFamily = Ui, fontSize = 15.sp, lineHeight = 21.sp, color = HB.Ink)
    val Label = TextStyle(fontFamily = Ui, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = HB.Ink)
    val Caption = TextStyle(fontFamily = Ui, fontSize = 12.sp, lineHeight = 16.sp, color = HB.Text2)
    val Measure = TextStyle(fontFamily = Mono, fontSize = 12.sp, lineHeight = 16.sp, color = HB.Text2)
}
