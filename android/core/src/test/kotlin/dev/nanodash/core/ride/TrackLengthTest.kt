package dev.nanodash.core.ride

import kotlin.test.Test
import kotlin.test.assertEquals

class TrackLengthTest {
    @Test
    fun aLengthUsesTheTwoLargestUnitsItNeeds() {
        assertEquals("0 s", TrackLength.text(0))
        assertEquals("59 s", TrackLength.text(59))
        assertEquals("1 min 00 s", TrackLength.text(60))
        assertEquals("17 min 17 s", TrackLength.text(1037))
        assertEquals("1 h 00 min", TrackLength.text(3600))
        assertEquals("2 h 05 min", TrackLength.text(7507))
    }
}
