package dev.nanodash.logger.ui

import android.Manifest
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.location.LocationManager
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.nanodash.core.ride.*
import dev.nanodash.logger.*
import dev.nanodash.logger.ui.theme.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.*
import org.robolectric.shadows.ShadowDialog
import java.io.File
import kotlin.math.*

fun save(v: View, name: String) {
    val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
    v.draw(Canvas(b))
    File(System.getenv("SHOTS")!!, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-rUS-w384dp-h1900dp-xhdpi")
class RenderTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val lm = app.getSystemService(LocationManager::class.java)
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun seed() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        RideStore.update { RideUiState() }
        val root = RideFiles.root(app)
        listOf(1_798_000_000_000L to 4325L, 1_797_900_000_000L to 754L).forEachIndexed { i, (start, secs) ->
            val d = File(root, RideLog.FOLDER_PREFIX + "2026122${9 - i}_100000").apply { mkdirs() }
            File(d, RideLog.META).writeText("""{"start_utc_ms": $start, "end_utc_ms": ${start + secs * 1000}, "gnss_fixes": ${if (i == 0) 4310 else 750}}""")
            File(d, RideLog.ROUTE_CACHE).writeText("gap=${if (i == 0) 14 else 2};dist=${if (i == 0) 48213.0 else 8100.0};top=${if (i == 0) 27.4 else 17.0}\n" +
                (0..80).joinToString("\n") { t -> "${10 + 0.02 * sin(t / 9.0) + t * 0.0002},${20 + t * 0.001 + 0.004 * cos(t / 5.0)}" })
            File(d, RideLog.fitName()).writeBytes(ByteArray(260_000))
            if (i == 0) File(d, RideLog.fitName("-B2")).writeBytes(ByteArray(260_000))
        }
    }

    private fun screen(name: String, scale: Float, dark: Boolean) {
        seed(); RuntimeEnvironment.setFontScale(scale)
        rule.setContent { NanoTheme(dark) { LoggerScreen() } }
        rule.waitUntil(5000) { rule.onAllNodesWithText("All files").fetchSemanticsNodes().size == 2 }
        save(rule.activity.window.decorView, name)
    }
    @Test fun mainDark() = screen("main-dark", 1f, true)
    @Test fun mainLight() = screen("main-light", 1f, false)
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w384dp-h3200dp-xhdpi") fun mainBig() = screen("main-big", 2f, true)

    @Test fun recording() {
        seed()
        rule.setContent { NanoTheme(true) { LoggerScreen() } }
        rule.waitUntil(5000) { rule.onAllNodesWithText("All files").fetchSemanticsNodes().size == 2 }
        rule.mainClock.autoAdvance = false
        RideStore.update { RideUiState(recording = true, startedUtcMillis = System.currentTimeMillis() - 754_000, fixes = 700, lastSpeedMps = 15f, lastAccuracyM = 4f, satellitesUsed = 14, imuSamples = 120000) }
        rule.mainClock.advanceTimeBy(600); Thread.sleep(300); org.robolectric.shadows.ShadowLooper.idleMainLooper(); rule.mainClock.advanceTimeBy(600)
        save(rule.activity.window.decorView, "recording")
        RideStore.update { RideUiState() }
    }

    @Test @Config(sdk = [36], qualifiers = "en-rGB-w384dp-h832dp-xxhdpi") fun docs() {
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true)
        RideStore.update { RideUiState() }; RideFiles.root(app).deleteRecursively()
        rule.setContent { NanoTheme(true) { LoggerScreen() } }
        rule.waitUntil(5000) { rule.onAllNodesWithText("No tracks yet").fetchSemanticsNodes().isNotEmpty() }
        save(rule.activity.window.decorView, "docs")
    }

    private fun cards(name: String, scale: Float, dark: Boolean) {
        RuntimeEnvironment.setFontScale(scale)
        val dir = File(app.cacheDir, "r").apply { mkdirs() }; File(dir, "ride-1.fit").writeText("x"); File(dir, "ride-2.fit").writeText("x")
        val route = (0..80).map { t -> 10 + 0.02 * sin(t / 9.0) + t * 0.0002 to 20 + t * 0.001 + 0.004 * cos(t / 5.0) }
        val r = RideSummary(dir, 1_798_000_000_000L, 4325, 4310, 14, 48213.0, 27.4f, true, listOf(4320.2), 1540, route, emptyList(), 3900)
        rule.setContent { NanoTheme(dark) { Column(Modifier.background(nanoColors.bg).padding(16.dp), Arrangement.spacedBy(16.dp)) {
            listOf(true, false).forEach { e -> RideCard(r, e, SpeedUnit.Metric, {}, {}, {}, {}, {}, {}, null) }
        } } }
        rule.waitForIdle(); save(rule.activity.window.decorView, name)
    }
    @Test fun cardsDark() = cards("cards-dark", 1f, true)
    @Test fun cardsLight() = cards("cards-light", 1f, false)
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w384dp-h2400dp-xhdpi") fun cardsBig() = cards("cards-big", 2f, false)

    private fun settings(name: String, scale: Float, dark: Boolean) {
        RuntimeEnvironment.setFontScale(scale)
        rule.setContent { NanoTheme(dark) { SettingsDialog(SpeedUnit.Metric, {}, true, {}, true, {}, VoiceMode.NATURAL, {}, "Galaxy Watch6 Classic", true, {}, {}, {}) } }
        rule.waitForIdle(); save(ShadowDialog.getLatestDialog().window!!.decorView, name)
    }
    @Test fun settingsDark() = settings("settings-dark", 1f, true)
    @Test fun settingsLight() = settings("settings-light", 1f, false)
    @Test fun settingsBig() = settings("settings-big", 2f, true)

    @Test fun icon() {
        val b = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(Color.DKGRAY)
        app.getDrawable(dev.nanodash.logger.R.drawable.ic_stat_route)!!.apply { setBounds(0, 0, 192, 192); draw(c) }
        File(System.getenv("SHOTS")!!, "icon.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Item 3: Location switched off from the quick settings shade, which does not pause the app. */
    @Test fun locationOffWhileOpen() {
        seed(); rule.setContent { NanoTheme(true) { LoggerScreen() } }
        rule.onNodeWithText("Ready").assertExists()
        shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        app.sendBroadcast(Intent(LocationManager.PROVIDERS_CHANGED_ACTION))
        org.robolectric.shadows.ShadowLooper.idleMainLooper(); rule.waitForIdle()
        rule.onNodeWithText("Location is off").assertExists()
    }
    @Test fun locationOffAtOpen() {
        seed(); shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false)
        rule.setContent { NanoTheme(true) { LoggerScreen() } }
        rule.onNodeWithText("Location is off").assertExists()
    }
}
