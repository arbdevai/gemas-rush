package com.arbdevai.gemasrush.core

import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerTest {
    @Test fun newerMinorWins() {
        assertTrue(SemVer.compare("0.2.0", "0.1.9") > 0)
        assertTrue(SemVer.compare("v1.10.0", "1.9.0") > 0)
        assertTrue(SemVer.compare("0.1.0", "0.1.0") == 0)
    }
}
