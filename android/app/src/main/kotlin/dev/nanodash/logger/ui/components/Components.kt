package dev.nanodash.logger.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nanodash.logger.ui.theme.NanoEase
import dev.nanodash.logger.ui.theme.NanoText
import dev.nanodash.logger.ui.theme.Radius
import dev.nanodash.logger.ui.theme.Space
import dev.nanodash.logger.ui.theme.nanoColors

/** How a status row is doing. The colour is never the only signal: every row also says it in words. */
enum class Health { Ok, Wait, Bad, Off }

@Composable
private fun Health.color(): Color = when (this) {
    Health.Ok -> nanoColors.ok
    Health.Wait -> nanoColors.warn
    Health.Bad -> nanoColors.bad
    Health.Off -> nanoColors.textMuted
}

/**
 * A card set into a tray: an outer shell with a hairline, then the card itself with light on its top edge. In the dark theme
 * depth comes from those surface steps; the light theme adds one wide, faint shadow.
 */
@Composable
fun Panel(modifier: Modifier = Modifier, bottomPadding: Dp = Space.xl, content: @Composable ColumnScope.() -> Unit) {
    val c = nanoColors
    val shell = RoundedCornerShape(Radius.shell)
    val core = RoundedCornerShape(Radius.card)
    Column(
        modifier
            .fillMaxWidth()
            .then(if (c.bg.luminance() > 0.5f) Modifier.shadow(14.dp, shell, ambientColor = Color(0x33171717), spotColor = Color(0x33171717)) else Modifier)
            .clip(shell)
            .background(c.shell)
            .border(1.dp, c.hairline, shell)
            .padding(Radius.shellGap)
            .clip(core)
            .background(c.card)
            .border(1.dp, Brush.verticalGradient(listOf(c.highlight, c.hairline)), core)
            .padding(start = 18.dp, top = Space.xl, end = 18.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(Space.m),
        content = content,
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = NanoText.heading, color = nanoColors.text)
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(nanoColors.hairline))
}

/** One line of a checklist: a small status light, a label, and the value in words on the right. */
@Composable
fun StatusRow(label: String, value: String, health: Health, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label: $value" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The light changes colour over 160 ms instead of snapping. The faint ring round it makes it read as a lamp.
        val light by animateColorAsState(health.color(), tween(160, easing = NanoEase), label = "status light")
        Box(Modifier.size(16.dp).clip(CircleShape).background(light.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(light))
        }
        if (LocalDensity.current.fontScale > 1.3f) {
            // Side by side, large text leaves the value one word per line, so the value goes under its label instead.
            Column(Modifier.weight(1f).padding(start = Space.m, top = Space.xs, bottom = Space.xs)) {
                Text(label, style = NanoText.body, color = nanoColors.textSecondary)
                Text(value, style = NanoText.bodyNumbers, color = nanoColors.text)
            }
        } else {
            Text(label, Modifier.padding(start = Space.m), style = NanoText.body, color = nanoColors.textSecondary)
            Text(
                value,
                Modifier.weight(1f).padding(start = Space.m),
                style = NanoText.bodyNumbers,
                color = nanoColors.text,
                textAlign = TextAlign.End,
            )
        }
    }
}

/** True when the rider turned animations off (Remove animations or animator duration scale 0). */
@Composable
fun reducedMotion(): Boolean {
    val context = LocalContext.current
    return Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}

/** Busy bar: indeterminate normally, a static half-filled bar when animations are off. The text next to it says what is happening. */
@Composable
fun BusyBar(modifier: Modifier = Modifier) {
    if (reducedMotion()) {
        LinearProgressIndicator(progress = { 0.5f }, modifier = modifier, color = nanoColors.fill, trackColor = nanoColors.raised)
    } else {
        LinearProgressIndicator(modifier, color = nanoColors.fill, trackColor = nanoColors.raised)
    }
}

/** Short captions end without a period; only text of several sentences keeps its full stops. */
fun caption(text: String): String =
    if (text.endsWith(".") && !text.contains(". ") && !text.contains("\n")) text.dropLast(1) else text

/** A plain sentence under a control, with a severity colour only when it matters. */
@Composable
fun Notice(text: String, modifier: Modifier = Modifier, health: Health = Health.Off) {
    val color = when (health) {
        Health.Off, Health.Ok -> nanoColors.textSecondary
        Health.Wait -> nanoColors.warn
        Health.Bad -> nanoColors.bad
    }
    Text(caption(text), modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, style = NanoText.body, color = color)
}

/** QuietDanger is a text button in the destructive colour, for Delete where a filled red button would shout. */
enum class ButtonKind { Primary, Danger, Secondary, Quiet, QuietDanger }

/** The mark inside a main button's trailing circle. */
enum class ButtonGlyph { Go, Stop }

/** Touch targets are at least 48 dp, the main action 72 dp so it can be pressed with a glove. */
@Composable
fun NanoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Secondary,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    glyph: ButtonGlyph? = null,
) {
    val c = nanoColors
    // A pill at normal sizes; when large text makes a button tall, the corners stop at 36 dp instead of turning it into an oval.
    val shape = RoundedCornerShape(36.dp)
    // Narrower than Material's 24 dp, so "Share .fit files" stays on one line beside "All files".
    val padding = PaddingValues(horizontal = Space.m, vertical = Space.s)
    // The button gives a little under the thumb.
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.98f else 1f, if (reducedMotion()) snap() else tween(220, easing = NanoEase), label = "press",
    )
    val sized = modifier.heightIn(min = maxOf(height, 48.dp)).graphicsLayer { scaleX = scale; scaleY = scale }
    when (kind) {
        ButtonKind.Primary, ButtonKind.Danger -> {
            val content = if (kind == ButtonKind.Danger) c.onDanger else c.onAccent
            Button(
                onClick, sized, enabled, shape = shape, interactionSource = touch,
                contentPadding = if (glyph == null) padding else PaddingValues(Space.m),
                // The same light edge the cards have.
                border = if (enabled) BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x52FFFFFF), Color.Transparent))) else null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (kind == ButtonKind.Danger) c.danger else c.accent, contentColor = content,
                    disabledContainerColor = c.raised, disabledContentColor = c.textSecondary,
                ),
            ) {
                if (glyph == null) {
                    Text(text, style = NanoText.button, textAlign = TextAlign.Center)
                } else {
                    // The label stays centred: the space on the left is as wide as the circle on the right.
                    Spacer(Modifier.width(48.dp))
                    Text(text, Modifier.weight(1f), style = NanoText.button, textAlign = TextAlign.Center)
                    GlyphCircle(glyph, if (enabled) content else c.textSecondary)
                }
            }
        }

        ButtonKind.Secondary -> OutlinedButton(
            onClick, sized, enabled, shape = shape, contentPadding = padding, interactionSource = touch,
            border = BorderStroke(1.dp, if (enabled) c.textMuted.copy(alpha = 0.55f) else c.hairline),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = c.text.copy(alpha = 0.04f), contentColor = c.text, disabledContentColor = c.textMuted),
        ) { Text(text, style = NanoText.button, textAlign = TextAlign.Center) }

        ButtonKind.QuietDanger -> TextButton(
            onClick, sized, enabled, shape = shape, interactionSource = touch,
            colors = ButtonDefaults.textButtonColors(contentColor = c.bad, disabledContentColor = c.textMuted),
        ) { Text(text, style = NanoText.button) }

        ButtonKind.Quiet -> TextButton(
            onClick, sized, enabled, shape = shape, interactionSource = touch,
            colors = ButtonDefaults.textButtonColors(contentColor = c.textSecondary, disabledContentColor = c.textMuted),
        ) { Text(text, style = NanoText.button) }
    }
}

/** A thin arrow to set off, or a square to stop, drawn like the route mark so no icon library is needed. */
@Composable
private fun GlyphCircle(glyph: ButtonGlyph, color: Color) {
    Canvas(Modifier.size(48.dp)) {
        drawCircle(color.copy(alpha = 0.14f))
        val u = size.width / 48f
        if (glyph == ButtonGlyph.Go) {
            val line = 1.75f * u
            drawLine(color, Offset(18 * u, 30 * u), Offset(30 * u, 18 * u), line, StrokeCap.Round)
            drawLine(color, Offset(20.5f * u, 18 * u), Offset(30 * u, 18 * u), line, StrokeCap.Round)
            drawLine(color, Offset(30 * u, 18 * u), Offset(30 * u, 27.5f * u), line, StrokeCap.Round)
        } else {
            drawRoundRect(color, Offset(18 * u, 18 * u), Size(12 * u, 12 * u), CornerRadius(3 * u))
        }
    }
}
