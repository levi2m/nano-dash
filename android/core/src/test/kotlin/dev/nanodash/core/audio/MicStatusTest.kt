package dev.nanodash.core.audio

import kotlin.test.Test
import kotlin.test.assertEquals

class MicStatusTest {
    private fun of(wanted: Boolean = true, permitted: Boolean = true, headset: Boolean = true, recording: Boolean = false, lost: Boolean = false) =
        MicStatus.of(wanted, permitted, headset, recording, lost)

    @Test
    fun theSwitchThenThePermissionThenTheHeadsetDecide() {
        assertEquals(MicStatus.Off, of(wanted = false))
        assertEquals(MicStatus.NeedsPermission, of(permitted = false))
        assertEquals(MicStatus.WaitingForHeadset, of(headset = false))
        assertEquals(MicStatus.Ready, of())
    }

    @Test
    fun whatIsHappeningWinsOverTheSetup() {
        assertEquals(MicStatus.Recording, of(wanted = false, headset = false, recording = true))
        assertEquals(MicStatus.Lost, of(headset = false, lost = true))
        assertEquals(MicStatus.Recording, of(recording = true, lost = true))
    }
}
