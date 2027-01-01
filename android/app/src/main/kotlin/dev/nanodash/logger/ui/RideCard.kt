package dev.nanodash.logger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.nanodash.core.ride.RideSummary
import dev.nanodash.core.ride.SpeedUnit
import dev.nanodash.core.ride.TrackLength
import dev.nanodash.logger.ui.components.ButtonKind
import dev.nanodash.logger.ui.components.Health
import dev.nanodash.logger.ui.components.NanoButton
import dev.nanodash.logger.ui.components.Notice
import dev.nanodash.logger.ui.components.Panel
import dev.nanodash.logger.ui.components.RouteLine
import dev.nanodash.logger.ui.theme.NanoText
import dev.nanodash.logger.ui.theme.Radius
import dev.nanodash.logger.ui.theme.Space
import dev.nanodash.logger.ui.theme.nanoColors
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.roundToLong

@Composable
internal fun EmptyRides() {
    Panel {
        Text("No tracks yet", Modifier.semantics { heading() }, style = NanoText.heading, color = nanoColors.text)
        Notice("1. Connect the camera if you have it with you.\n2. Start the track before you move off.\n3. Stop it when you arrive, then share the .fit file and import it in Mimo together with the clip.")
    }
}

@Composable
internal fun RideCard(ride: RideSummary, emphasise: Boolean, unit: SpeedUnit, onOpenRoute: () -> Unit, onShareFit: () -> Unit, onShareAll: () -> Unit, onRebuild: () -> Unit, onDelete: () -> Unit, onAddHeartRate: (() -> Unit)?, healthNote: String?) {
    val c = nanoColors
    val locale = LocalConfiguration.current.locales[0]
    // The quiet Delete button is 48 dp tall with its label centred, so the card needs less bottom padding than the others.
    Panel(bottomPadding = Space.s) {
        Row(verticalAlignment = Alignment.Top) {
            Text(SimpleDateFormat("EEE d MMM, HH:mm", locale).format(Date(ride.startUtcMillis)), Modifier.weight(1f).semantics { heading() }, style = NanoText.heading, color = c.text)
            Text(ride.durationSeconds?.let(TrackLength::text) ?: "–", style = NanoText.bodyNumbers, color = c.textSecondary)
        }
        // The route is the product's signature; a ride without a track shows no empty box, only the reason.
        if (ride.route.size >= 2) {
            RouteLine(
                ride.route,
                Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(Radius.control)).background(c.raised)
                    .clickable(onClickLabel = "Open the route in a maps app", role = Role.Button, onClick = onOpenRoute)
                    .semantics { contentDescription = "Route of the track, drawn from ${ride.fixes} GPS fixes" },
            )
            // Said once, on the newest track; the route on every card opens the same way.
            if (emphasise) Text("Tap the route to open it in a maps app", style = NanoText.label, color = c.textMuted)
        }
        // The ride first; what the log holds is one quiet line under it.
        val facts = buildList<Pair<String, String>> {
            ride.distanceM?.takeIf { it > 0 }?.let { add("Distance" to "%.1f %s".format(it / unit.metersPerDistanceUnit, unit.distanceLabel)) }
            ride.topSpeedMps?.takeIf { it > 0 }?.let { add("Top speed" to "%.0f %s".format(it * unit.speedPerMps, unit.speedLabel)) }
            ride.cameraClipSeconds.forEachIndexed { i, s ->
                add((if (ride.cameraClipSeconds.size == 1) "Camera clip" else "Camera ${i + 1} clip") to TrackLength.text(s.roundToLong()))
            }
            // GPS is logged once a second, so a long wait means a tunnel or the phone pausing the app; 10 s keeps ordinary hiccups out.
            ride.longestGapSeconds?.takeIf { it >= 10 }?.let { add("Longest GPS gap" to TrackLength.text(it)) }
        }
        if (facts.isNotEmpty()) Column { facts.forEach { (label, value) -> Fact(label, value) } }
        Text(
            listOfNotNull(
                count(ride.fixes, "GPS fix", "GPS fixes"),
                ride.heartRateReadings.takeIf { it > 0 }?.let { count(it, "heart rate reading", "heart rate readings") },
                "%,d\u00A0KB".format(ride.sizeKb),
            ).joinToString(", "),
            style = NanoText.label, color = c.textMuted,
        )

        // Amber is spent on the newest ride only, so a list of old no-fix rides does not shout.
        val tone = if (emphasise) Health.Wait else Health.Off
        when {
            ride.hasFit -> Unit
            ride.fixes == 0 -> Notice("No GPS fix, so there is no .fit to import", health = tone)
            else -> Notice("Interrupted before the .fit was written. It can be rebuilt from the GPS log.", health = tone)
        }

        // Ember marks one action, so only the newest track gets it, and none while a track records.
        val main = if (emphasise) ButtonKind.Primary else ButtonKind.Secondary
        // At large font sizes two buttons do not fit side by side, so they stack.
        val stacked = LocalDensity.current.fontScale > 1.3f
        val mainAction: Pair<String, () -> Unit>? = when {
            ride.hasFit -> (if (ride.fits.size > 1) "Share .fit files" else "Share .fit") to onShareFit
            ride.fixes > 0 -> "Rebuild .fit" to onRebuild
            else -> null
        }
        val filesLabel = if (mainAction == null) "Share raw files" else "All files"
        if (stacked) {
            mainAction?.let { (label, action) -> NanoButton(label, action, Modifier.fillMaxWidth(), main, height = 48.dp) }
            NanoButton(filesLabel, onShareAll, Modifier.fillMaxWidth(), ButtonKind.Secondary, height = 48.dp)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                mainAction?.let { (label, action) -> NanoButton(label, action, Modifier.weight(1f), main, height = 48.dp) }
                NanoButton(filesLabel, onShareAll, Modifier.weight(1f), ButtonKind.Secondary, height = 48.dp)
            }
        }
        healthNote?.let { Notice(it) }
        val heartRateLabel = if (ride.heartRateReadings > 0) "Update heart rate" else "Add heart rate"
        if (stacked && onAddHeartRate != null) NanoButton(heartRateLabel, onAddHeartRate, Modifier.fillMaxWidth(), ButtonKind.Secondary, height = 48.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
            if (!stacked && onAddHeartRate != null) NanoButton(heartRateLabel, onAddHeartRate, Modifier.weight(1f), ButtonKind.Secondary, height = 48.dp)
            NanoButton("Delete track", onDelete, kind = ButtonKind.QuietDanger, height = 48.dp)
        }
    }
}

private fun count(n: Int, one: String, many: String): String = "%,d %s".format(n, if (n == 1) one else many)

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = NanoText.body, color = nanoColors.textSecondary)
        Text(value, Modifier.weight(1f), style = NanoText.bodyNumbers, color = nanoColors.text, textAlign = TextAlign.End)
    }
}
