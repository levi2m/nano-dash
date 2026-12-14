package dev.nanodash.logger

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build

/** Whether Android lists a Bluetooth headset microphone. Untested on a real phone and headset; LE Audio headsets are only matched on Android 12 and later. */
object HeadsetMic {
    private fun isHeadset(d: AudioDeviceInfo) =
        d.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || (Build.VERSION.SDK_INT >= 31 && d.type == AudioDeviceInfo.TYPE_BLE_HEADSET)

    fun present(context: Context): Boolean =
        (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).getDevices(AudioManager.GET_DEVICES_INPUTS).any(::isHeadset)

    /** Calls [onChange] when any audio device appears or goes; returns the function that stops listening. */
    fun watch(context: Context, onChange: () -> Unit): () -> Unit {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) = onChange()
            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) = onChange()
        }
        audio.registerAudioDeviceCallback(callback, null)
        return { audio.unregisterAudioDeviceCallback(callback) }
    }
}
