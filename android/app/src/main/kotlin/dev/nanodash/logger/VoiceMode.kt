package dev.nanodash.logger

import android.media.MediaRecorder

/**
 * How Android treats the headset microphone while recording. Each choice is one Android audio source; what each does to
 * the sound on a given phone and headset is not measured (a test ride per choice is the check).
 */
enum class VoiceMode(val label: String, val hint: String, val source: Int) {
    /** The call setting: Android may cancel echo, reduce noise and level the volume (automatic gain). Was the only choice in the first test build, and came out far too loud. */
    CLEAN("Clean", "Call processing: noise reduction and automatic volume", MediaRecorder.AudioSource.VOICE_COMMUNICATION),
    /** The speech-recognition setting: Android may reduce noise but normally does not level the volume. */
    NATURAL("Natural", "Voice setting, without automatic volume", MediaRecorder.AudioSource.VOICE_RECOGNITION),
    /** The plain microphone setting: no processing asked for. */
    RAW("Raw", "No processing. Clean it up in an editor", MediaRecorder.AudioSource.MIC),
    ;

    companion object {
        val DEFAULT = NATURAL
        fun saved(name: String?): VoiceMode = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
