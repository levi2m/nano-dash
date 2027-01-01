package dev.nanodash.logger.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.net.toUri
import dev.nanodash.core.ride.SpeedUnit
import dev.nanodash.logger.BuildConfigInfo
import dev.nanodash.logger.VoiceMode
import dev.nanodash.logger.ui.components.SectionLabel
import dev.nanodash.logger.ui.theme.NanoText
import dev.nanodash.logger.ui.theme.Space
import dev.nanodash.logger.ui.theme.nanoColors
import androidx.compose.ui.unit.dp

private const val RELEASES_URL = "https://github.com/levi2m/nano-dash/releases/latest"

private fun openReleases(context: Context) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, RELEASES_URL.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Composable
internal fun SettingsDialog(
    unit: SpeedUnit,
    onUnit: (SpeedUnit) -> Unit,
    quickStart: Boolean,
    onToggleQuickStart: () -> Unit,
    headsetMic: Boolean,
    onToggleHeadsetMic: () -> Unit,
    voiceMode: VoiceMode,
    onVoiceMode: (VoiceMode) -> Unit,
    watchName: String?,
    watchSeen: Boolean,
    onChooseWatch: () -> Unit,
    onWatchGuide: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = nanoColors
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(1.dp, c.hairline, MaterialTheme.shapes.extraLarge),
        containerColor = c.card,
        title = { Text("Settings", style = NanoText.title, color = c.text, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SectionLabel("Units")
                ChoiceRow("Speed", "Speed unit", SpeedUnit.entries, unit, { it.speedLabel }, onUnit)
                SectionLabel("Watch remote", Modifier.padding(top = Space.m))
                SwitchRow("Quick start from the watch", "Adds one quiet notification", quickStart, onToggleQuickStart)
                if (quickStart) {
                    SettingRow("Watch", watchName ?: "None chosen", "Choose the watch", onChooseWatch)
                    SettingRow("Watch app", if (watchSeen) "Connected before" else "Not seen yet", "Show how to install the watch app", onWatchGuide)
                }
                SectionLabel("Helmet microphone", Modifier.padding(top = Space.m))
                SwitchRow(
                    "Record the headset microphone", "Saves audio.m4a with each track. Music may sound like a phone call while it records",
                    headsetMic, onToggleHeadsetMic,
                )
                if (headsetMic) {
                    ChoiceRow("Voice", "Voice processing", VoiceMode.entries, voiceMode, { it.label }, onVoiceMode)
                    Text(voiceMode.hint, style = NanoText.label, color = c.textMuted)
                }
                // An F-Droid install is updated by F-Droid, so the GitHub link is hidden there.
                if (!BuildConfigInfo.fromFDroid(context)) {
                    SectionLabel("About", Modifier.padding(top = Space.m))
                    SettingRow("Check for updates", "Opens your browser", "Open the releases page in your browser") { openReleases(context) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", style = NanoText.button, color = c.text) } },
    )
}

/** A setting with a few choices side by side. [description] names the group for screen readers. */
@Composable
private fun <T> ChoiceRow(title: String, description: String, options: List<T>, current: T, label: (T) -> String, onPick: (T) -> Unit) {
    val c = nanoColors
    val shape = CircleShape
    val picker = @Composable {
        Row(Modifier.clip(shape).background(c.raised).border(1.dp, c.hairline, shape).selectableGroup().semantics { contentDescription = description }) {
            options.forEach { option ->
                val selected = option == current
                Box(
                    Modifier.heightIn(min = 48.dp)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { onPick(option) })
                        // The fill sits inside the track; the whole 48 dp height still takes the touch.
                        .padding(4.dp).clip(shape).background(if (selected) c.fill else c.raised).padding(horizontal = Space.m),
                    contentAlignment = Alignment.Center,
                ) {
                    // Heavier as well as filled, so the choice does not rest on colour alone.
                    Text(
                        label(option),
                        style = NanoText.label.copy(fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
                        color = if (selected) c.onFill else c.textSecondary,
                    )
                }
            }
        }
    }
    // At large font sizes the choices need the whole width, so they go under the title.
    if (LocalDensity.current.fontScale > 1.3f) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            Text(title, style = NanoText.body, color = c.text)
            picker()
        }
    } else {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = NanoText.body, color = c.text)
            picker()
        }
    }
}

/** A setting that is on or off; the whole row is the switch. */
@Composable
private fun SwitchRow(title: String, hint: String, on: Boolean, onToggle: () -> Unit) {
    val c = nanoColors
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(on, role = Role.Switch) { onToggle() }.padding(vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = NanoText.body, color = c.text)
            Text(hint, style = NanoText.label, color = c.textMuted)
        }
        Switch(on, null, colors = SwitchDefaults.colors(checkedTrackColor = c.fill, checkedThumbColor = c.onFill))
    }
}

/** A tappable settings row: the name on the left, its current value on the right, and a chevron that says it opens something. */
@Composable
private fun SettingRow(title: String, value: String, actionLabel: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClickLabel = actionLabel, role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.s),
    ) {
        if (LocalDensity.current.fontScale > 1.3f) {
            // Side by side, large text squeezes the value into a narrow column, so it goes under the title.
            Column(Modifier.weight(1f).padding(vertical = Space.xs)) {
                Text(title, style = NanoText.body, color = nanoColors.text)
                Text(value, style = NanoText.label, color = nanoColors.textSecondary)
            }
        } else {
            Text(title, style = NanoText.body, color = nanoColors.text)
            Text(value, Modifier.weight(1f), style = NanoText.label, color = nanoColors.textSecondary, textAlign = TextAlign.End)
        }
        Chevron()
    }
}

/** Drawn like the route mark, so one small arrow needs no icon library. */
@Composable
private fun Chevron() {
    val color = nanoColors.textMuted
    Canvas(Modifier.size(width = 8.dp, height = 12.dp)) {
        val w = 2.dp.toPx()
        val tip = Offset(size.width - w / 2, size.height / 2)
        drawLine(color, Offset(w / 2, w / 2), tip, strokeWidth = w, cap = StrokeCap.Round)
        drawLine(color, tip, Offset(w / 2, size.height - w / 2), strokeWidth = w, cap = StrokeCap.Round)
    }
}

@Composable
internal fun WatchGuideDialog(onDismiss: () -> Unit) {
    val c = nanoColors
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(1.dp, c.hairline, MaterialTheme.shapes.extraLarge),
        containerColor = c.card,
        title = { Text("Put the watch app on your watch", style = NanoText.title, color = c.text) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                Text("Wear OS only installs apps from a computer or the Play Store, so this phone cannot send it. Once, with a computer:", style = NanoText.body, color = c.textSecondary)
                Text("1. Download the watch APK (nano-dash-wear) from the releases page.", style = NanoText.body, color = c.textSecondary)
                Text("2. On the watch: Settings, About watch, Software, tap Software version 7 times; then Developer options, turn on Debug over Wi-Fi.", style = NanoText.body, color = c.textSecondary)
                Text("3. On the computer: adb connect <watch address>, then adb install nano-dash-wear-<version>.apk", style = NanoText.body, color = c.textSecondary)
                Text("Then open Nano Dash on the watch. This row changes to connected.", style = NanoText.body, color = c.textSecondary)
            }
        },
        confirmButton = { TextButton(onClick = { openReleases(context) }) { Text("Open releases page", style = NanoText.button, color = c.text) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", style = NanoText.button, color = c.text) } },
    )
}

@Composable
internal fun ChooseWatchDialog(onPick: (name: String, address: String) -> Unit, onDismiss: () -> Unit) {
    val c = nanoColors
    val context = LocalContext.current
    val devices = remember { pairedDevices(context) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(1.dp, c.hairline, MaterialTheme.shapes.extraLarge),
        containerColor = c.card,
        title = { Text("Which is your watch?", style = NanoText.title, color = c.text) },
        text = {
            if (devices.isEmpty()) {
                Text("No paired devices were found. Pair your watch with this phone first.", style = NanoText.body, color = c.textSecondary)
            } else {
                Column {
                    Text("Only this device can start and stop tracks.", style = NanoText.body, color = c.textSecondary)
                    devices.forEach { (name, address) ->
                        TextButton(
                            onClick = { onPick(name, address) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text(name, style = NanoText.button, color = c.text) }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", style = NanoText.button, color = c.text) } },
    )
}

/** The devices already paired with this phone, by name, for choosing which one is the watch. */
@SuppressLint("MissingPermission")
private fun pairedDevices(context: Context): List<Pair<String, String>> = runCatching {
    context.getSystemService(BluetoothManager::class.java).adapter.bondedDevices
        .map { (it.name ?: it.address) to it.address }.sortedBy { it.first.lowercase() }
}.getOrDefault(emptyList())

@Composable
internal fun DeleteTrackDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val c = nanoColors
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(1.dp, c.hairline, MaterialTheme.shapes.extraLarge),
        containerColor = c.card,
        title = { Text("Delete this track?", style = NanoText.title, color = c.text) },
        text = { Text("Its GPS, motion and camera timing files are removed from this phone. Copies you already shared are not affected.", style = NanoText.body, color = c.textSecondary) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete", style = NanoText.button, color = c.bad) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Keep", style = NanoText.button, color = c.text) } },
    )
}
