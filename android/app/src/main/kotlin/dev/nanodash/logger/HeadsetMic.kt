package dev.nanodash.logger

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build

/** The Bluetooth headset microphone, as Android lists it. Untested on a real phone and headset; LE Audio headsets are matched on Android 12 and later only. */
object HeadsetMic {
    private fun isHeadset(d: AudioDeviceInfo) =
        d.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || (Build.VERSION.SDK_INT >= 31 && d.type == AudioDeviceInfo.TYPE_BLE_HEADSET)

    private fun audio(context: Context) = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /** The headset to record through, or null. On Android 12 and later this is a device Android allows as the call device, which is what routes the microphone. */
    fun device(context: Context): AudioDeviceInfo? {
        val a = audio(context)
        return if (Build.VERSION.SDK_INT >= 31) a.availableCommunicationDevices.firstOrNull(::isHeadset)
        else a.getDevices(AudioManager.GET_DEVICES_INPUTS).firstOrNull(::isHeadset)
    }

    fun present(context: Context): Boolean = device(context) != null

    /** Calls [onChange] on the main thread when any audio device appears or goes; returns the function that stops listening. */
    fun watch(context: Context, onChange: () -> Unit): () -> Unit {
        val a = audio(context)
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = onChange()
            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = onChange()
        }
        a.registerAudioDeviceCallback(callback, null)
        return { a.unregisterAudioDeviceCallback(callback) }
    }
}
