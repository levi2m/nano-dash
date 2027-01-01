package dev.nanodash.logger.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nanodash.core.palette.Palette
import dev.nanodash.logger.R

/*
 * Design tokens. One neutral graphite ramp carries every surface; one ember accent marks the primary action and the
 * one figure that matters; semantic colours only carry meaning (ok, wait, problem). The pairs below were checked for
 * contrast: text on its surface is at least 4.5:1 (primary text about 15:1), the accent on dark surfaces about 7:1.
 * Muted text is for meta on the page or card surface only, never on the raised surface (that pair is 4.3:1).
 */
@Immutable
class NanoColors(
    val bg: Color,
    val card: Color,
    val raised: Color,
    val hairline: Color,
    /** The tray a card sits in: one step off the page, around the card itself. */
    val shell: Color,
    /** The light caught on a card's top edge. */
    val highlight: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,
    /** Fill for selected and switched-on controls, with [onFill] on top. Light theme uses the darker ember: 5.88:1 against white. */
    val fill: Color,
    val onFill: Color,
    val danger: Color,
    val onDanger: Color,
    val ok: Color,
    val warn: Color,
    val bad: Color,
)

val DarkColors = NanoColors(
    bg = Color(Palette.BG), card = Color(Palette.CARD), raised = Color(Palette.RAISED), hairline = Color(Palette.HAIRLINE),
    shell = Color(0xFF121214), highlight = Color(0x1FFFFFFF),
    text = Color(Palette.TEXT), textSecondary = Color(Palette.TEXT_SECONDARY), textMuted = Color(Palette.TEXT_MUTED),
    accent = Color(Palette.ACCENT), onAccent = Color(Palette.ON_ACCENT_PHONE), accentText = Color(Palette.ACCENT),
    fill = Color(Palette.ACCENT), onFill = Color(Palette.ON_ACCENT_PHONE),
    danger = Color(Palette.DANGER), onDanger = Color(Palette.ON_DANGER),
    ok = Color(Palette.OK), warn = Color(Palette.WARN), bad = Color(Palette.BAD),
)

val LightColors = NanoColors(
    bg = Color(0xFFF1F1F3), card = Color(0xFFFFFFFF), raised = Color(0xFFF4F4F5), hairline = Color(0x12171717),
    shell = Color(0xFFE8E8EC), highlight = Color(0xFFFFFFFF),
    text = Color(0xFF171717), textSecondary = Color(0xFF525252), textMuted = Color(0xFF737373),
    accent = Color(Palette.ACCENT), onAccent = Color(Palette.ON_ACCENT_PHONE), accentText = Color(0xFFB53A00),
    fill = Color(0xFFB53A00), onFill = Color(0xFFFFFFFF),
    danger = Color(Palette.DANGER), onDanger = Color(Palette.ON_DANGER),
    ok = Color(0xFF15803D), warn = Color(0xFF8A6100), bad = Color(Palette.DANGER),
)

val LocalNanoColors = staticCompositionLocalOf { DarkColors }

/** Spacing steps on a 4 dp grid. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
}

/** A card is two nested shapes with one centre: the shell's radius is the card's plus the gap between them. */
object Radius {
    val control = 16.dp
    val card = 24.dp
    val shellGap = 5.dp
    val shell = card + shellGap
}

/** The one easing curve of the app: fast out of the gate, a long soft landing. */
val NanoEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

/** Geist, bundled (SIL Open Font License, see NOTICE). One variable file gives both weights. */
@OptIn(ExperimentalTextApi::class)
val Geist = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium).map {
        Font(R.font.geist, weight = it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

/** Text styles: two weights (400 and 500), sentence case, tabular figures wherever numbers change. */
object NanoText {
    private const val TABULAR = "tnum"
    private val face = Geist

    /** The speed readout. */
    val hero = TextStyle(fontFamily = face, fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight.Medium, letterSpacing = (-4).sp, fontFeatureSettings = TABULAR)
    val figure = TextStyle(fontFamily = face, fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp, fontFeatureSettings = TABULAR)
    val title = TextStyle(fontFamily = face, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.5).sp)
    val heading = TextStyle(fontFamily = face, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.2).sp)
    val body = TextStyle(fontFamily = face, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    val bodyNumbers = body.copy(fontFeatureSettings = TABULAR)
    val label = TextStyle(fontFamily = face, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp)
    val button = TextStyle(fontFamily = face, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
}

@Composable
fun NanoTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkColors else LightColors
    val primary = if (dark) c.accent else c.accentText
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary, onPrimary = if (dark) c.onAccent else c.card, surfaceTint = primary,
        background = c.bg, onBackground = c.text, surface = c.card, onSurface = c.text,
        surfaceVariant = c.raised, onSurfaceVariant = c.textSecondary, outline = c.textMuted, outlineVariant = c.hairline, error = c.bad,
        surfaceContainerHighest = c.raised,   // the track of a switch that is off; unset, it is Material's violet-tinted grey
    )
    val type = Typography(
        headlineSmall = NanoText.title, titleLarge = NanoText.title, titleMedium = NanoText.heading, titleSmall = NanoText.heading,
        bodyLarge = NanoText.body, bodyMedium = NanoText.body, bodySmall = NanoText.label, labelLarge = NanoText.button,
        labelMedium = NanoText.label, labelSmall = NanoText.label,
    )
    val shapes = Shapes(
        small = androidx.compose.foundation.shape.RoundedCornerShape(Radius.control),
        medium = androidx.compose.foundation.shape.RoundedCornerShape(Radius.control),
        large = androidx.compose.foundation.shape.RoundedCornerShape(Radius.card),
        extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(Radius.shell),   // dialogs
    )
    CompositionLocalProvider(LocalNanoColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = type, shapes = shapes, content = content)
    }
}

val nanoColors: NanoColors
    @Composable get() = LocalNanoColors.current
