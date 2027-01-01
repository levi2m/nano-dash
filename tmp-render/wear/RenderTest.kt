package dev.nanodash.wear

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.nanodash.core.watch.*
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RenderTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    @Suppress("UNCHECKED_CAST")
    private fun <T> field(o: Any, n: String) = o.javaClass.getDeclaredField(n).apply { isAccessible = true }.get(o) as T
    private fun shot(name: String) {
        rule.waitForIdle(); val v = rule.activity.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888); v.draw(Canvas(b))
        File(System.getenv("SHOTS")!!, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun run(size: String, scale: Float) {
        RuntimeEnvironment.setFontScale(scale)
        val link = PhoneLink(rule.activity)
        val model: MutableStateFlow<LinkModel> = field(link, "_model")
        val refusals: MutableSharedFlow<String> = field(link, "_refusals")
        val p = "w$size-$scale"
        rule.setContent { WatchApp(link, Haptics(rule.activity)) }
        rule.onNodeWithText("No phone").assertExists(); shot("$p-nophone")
        model.value = LinkModel.Connected(WatchState(RideState.Idle, 0, GpsState.Fix, WatchCamera.Ready)); shot("$p-show-ready")
        model.value = LinkModel.Connected(WatchState(RideState.Recording, 754, GpsState.Fix, WatchCamera.Recording)); shot("$p-show-rec")
        model.value = LinkModel.Connected(WatchState(RideState.Idle, 0, GpsState.Fix, WatchCamera.Ready)); rule.waitForIdle(); rule.mainClock.advanceTimeBy(3000)
        model.value = LinkModel.Connected(WatchState(RideState.Idle, 0, GpsState.Fix, WatchCamera.Problem)); shot("$p-ready")
        listOf("gps-off", "no-permission", "unknown").forEach { r ->
            refusals.tryEmit(r); shot("$p-$r")
            rule.onNodeWithText("OK").performClick(); rule.waitForIdle(); rule.onNodeWithText("Ready").assertExists()
        }
        model.value = LinkModel.Connected(WatchState(RideState.Recording, 754, GpsState.Searching, WatchCamera.Recording)); shot("$p-rec")
        model.value = LinkModel.Connected(WatchState(RideState.Recording, 4354, GpsState.Searching, WatchCamera.Recording)); shot("$p-rec-long")
    }
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w240dp-h240dp-round-xhdpi") fun a() = run("240", 1f)
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w240dp-h240dp-round-xhdpi") fun b() = run("240", 1.3f)
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w192dp-h192dp-round-xhdpi") fun c() = run("192", 1f)
    @Test @Config(sdk = [36], qualifiers = "en-rUS-w192dp-h192dp-round-xhdpi") fun d() = run("192", 1.3f)

    /** Item 9. The hold is timed with System.nanoTime, which Robolectric ties to its own clock. */
    private fun hold(ms: Long): Boolean {
        val link = PhoneLink(rule.activity)
        field<MutableStateFlow<LinkModel>>(link, "_model").value = LinkModel.Connected(WatchState(RideState.Recording, 754, GpsState.Fix, WatchCamera.None))
        rule.setContent { WatchApp(link, Haptics(rule.activity)) }
        rule.waitForIdle(); rule.mainClock.autoAdvance = false
        val n = rule.onNodeWithContentDescription("Hold to stop")
        n.performTouchInput { down(center) }
        var t = 0L
        while (t < ms) { Thread.sleep(16); rule.mainClock.advanceTimeBy(16); org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(16)); t += 16 }
        rule.mainClock.advanceTimeBy(32)
        n.performTouchInput { up() }
        return field<kotlinx.coroutines.channels.Channel<*>>(link, "commands").tryReceive().isSuccess
    }
    @Test @Config(sdk = [36], qualifiers = "w240dp-h240dp-round-xhdpi") fun tapDoesNotStop() = Assert.assertFalse(hold(100))
    @Test @Config(sdk = [36], qualifiers = "w240dp-h240dp-round-xhdpi") fun earlyReleaseDoesNotStop() = Assert.assertFalse(hold(900))
    @Test @Config(sdk = [36], qualifiers = "w240dp-h240dp-round-xhdpi") fun holdStops() = Assert.assertTrue(hold(1600))
}
