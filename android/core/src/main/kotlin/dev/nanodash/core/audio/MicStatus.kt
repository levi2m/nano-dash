package dev.nanodash.core.audio

/** What the dashboard says about the helmet headset's microphone. */
enum class MicStatus(val text: String) {
    Off("Off in settings"),
    NeedsPermission("Needs microphone permission"),
    WaitingForHeadset("Waiting for the headset"),
    Ready("Headset ready"),
    Recording("Recording"),
    /** The headset went away, or the recording could not start. The track itself goes on. */
    Lost("Audio stopped"),
    ;

    companion object {
        /** What is happening wins over what is set up: a recording or a loss is shown even if the switch changed meanwhile. */
        fun of(wanted: Boolean, permitted: Boolean, headsetPresent: Boolean, recording: Boolean, lost: Boolean): MicStatus = when {
            recording -> Recording
            lost -> Lost
            !wanted -> Off
            !permitted -> NeedsPermission
            headsetPresent -> Ready
            else -> WaitingForHeadset
        }
    }
}
