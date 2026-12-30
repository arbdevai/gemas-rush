package com.arbdevai.gemasrush.core

import com.arbdevai.gemasrush.data.Progress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TransferTest {
    @Test fun roundTrip() {
        val p = Progress(bestScore = 12571, xp = 900, totalStars = 163, selectedSkin = "gold")
        val back = Transfer.decode(Transfer.encode(p))
        assertEquals(12571, back.bestScore)
        assertEquals(900, back.xp)
        assertEquals("gold", back.selectedSkin)
    }

    @Test fun tamperedRejected() {
        val code = Transfer.encode(Progress(bestScore = 10))
        assertThrows(IllegalArgumentException::class.java) {
            Transfer.decode(code.dropLast(2) + "zz")
        }
    }
}
