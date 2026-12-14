package dev.nanodash.core.audio

/** What the dashboard says about the helmet headset's microphone before a track. Recording itself is not built yet. */
enum class MicStatus(val text: String) {
    Off("Off in settings"),
    WaitingForHeadset("Waiting for the headset"),
    Ready("Headset ready"),
    ;

    companion object {
        /** [wanted] is the settings switch; [headsetPresent] is whether Android lists a Bluetooth headset microphone right now. */
        fun of(wanted: Boolean, headsetPresent: Boolean): MicStatus = when {
            !wanted -> Off
            headsetPresent -> Ready
            else -> WaitingForHeadset
        }
    }
}
