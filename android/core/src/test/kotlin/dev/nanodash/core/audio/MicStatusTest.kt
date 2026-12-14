package dev.nanodash.core.audio

import kotlin.test.Test
import kotlin.test.assertEquals

class MicStatusTest {
    @Test
    fun theSwitchDecidesFirstAndThenTheHeadset() {
        assertEquals(MicStatus.Off, MicStatus.of(wanted = false, headsetPresent = true))
        assertEquals(MicStatus.Off, MicStatus.of(wanted = false, headsetPresent = false))
        assertEquals(MicStatus.WaitingForHeadset, MicStatus.of(wanted = true, headsetPresent = false))
        assertEquals(MicStatus.Ready, MicStatus.of(wanted = true, headsetPresent = true))
    }
}
