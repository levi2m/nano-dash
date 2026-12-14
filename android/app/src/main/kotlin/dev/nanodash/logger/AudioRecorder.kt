package dev.nanodash.logger

import android.content.Context
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import dev.nanodash.core.camera.Stamp
import java.io.File

/**
 * Records the Bluetooth headset microphone into one `.m4a` (AAC, mono, 16 kHz: the call-quality link most headsets offer).
 * Not tested on a real phone and headset. If the headset goes away the recording stops there, and [onLost] says so; it never falls back to the phone's microphone.
 * Everything here runs on the main thread, where Android also delivers the device callback.
 */
class AudioRecorder(private val context: Context) {
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var recorder: MediaRecorder? = null
    private var stopWatching: (() -> Unit)? = null

    /** The moment recording began, on the same two clocks as a GPS fix; null when it could not start. */
    @Suppress("DEPRECATION")
    fun start(file: File, onLost: () -> Unit): Stamp? {
        val device = HeadsetMic.device(context) ?: return null
        val routed = if (Build.VERSION.SDK_INT >= 31) {
            audio.mode = AudioManager.MODE_IN_COMMUNICATION
            audio.setCommunicationDevice(device)
        } else {
            audio.mode = AudioManager.MODE_IN_COMMUNICATION
            audio.startBluetoothSco()          // opens asynchronously, so the first moments may be silent on Android 11 and older
            audio.isBluetoothScoOn = true
            true
        }
        if (!routed) { unroute(); return null }
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        try {
            r.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1)
            r.setAudioSamplingRate(16_000)
            r.setAudioEncodingBitRate(32_000)
            r.setOutputFile(file.path)
            r.prepare()
            r.start()
        } catch (e: Exception) {            // no permission, the microphone in use by a call, a full disk
            runCatching { r.release() }
            unroute()
            return null
        }
        val stamp = Stamp(System.currentTimeMillis(), SystemClock.elapsedRealtimeNanos())
        recorder = r
        stopWatching = HeadsetMic.watch(context) { if (!HeadsetMic.present(context)) onLost() }
        return stamp
    }

    /** Ends the recording and returns the moment it ended, or null if none was running. Safe to call twice. */
    fun stop(): Stamp? {
        val r = recorder ?: return null
        recorder = null
        stopWatching?.invoke()
        stopWatching = null
        val end = Stamp(System.currentTimeMillis(), SystemClock.elapsedRealtimeNanos())
        runCatching { r.stop() }            // throws when nothing was recorded; the file is then empty
        runCatching { r.release() }
        unroute()
        return end
    }

    @Suppress("DEPRECATION")
    private fun unroute() {
        if (Build.VERSION.SDK_INT >= 31) audio.clearCommunicationDevice() else { audio.stopBluetoothSco(); audio.isBluetoothScoOn = false }
        audio.mode = AudioManager.MODE_NORMAL
    }
}
