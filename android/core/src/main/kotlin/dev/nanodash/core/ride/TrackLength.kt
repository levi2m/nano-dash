package dev.nanodash.core.ride

/** How the phone writes a finished length: "17 min 17 s" reads as a length, where "17:17" could be mistaken for a time of day. */
object TrackLength {
    fun text(totalSeconds: Long): String = when {
        totalSeconds >= 3600 -> "%d h %02d min".format(totalSeconds / 3600, (totalSeconds / 60) % 60)
        totalSeconds >= 60 -> "%d min %02d s".format(totalSeconds / 60, totalSeconds % 60)
        else -> "$totalSeconds s"
    }
}
