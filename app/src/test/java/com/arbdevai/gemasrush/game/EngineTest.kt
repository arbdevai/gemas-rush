package com.arbdevai.gemasrush.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineTest {
    @Test fun worldRotatesAfter25Seconds() {
        val e = Engine(0, Random(7))
        e.lives = 99
        repeat(60 * 26) { e.update(1f / 60f, 50f, 120f) }
        assertEquals(1, e.worldIndex)
    }

    @Test fun autoFireProducesBullets() {
        val e = Engine(2, Random(3))
        repeat(30) { e.update(1f / 60f, 50f, 120f) }
        assertTrue(e.bullets.isNotEmpty() || e.kills > 0)
    }

    @Test fun comboDecays() {
        val e = Engine(1, Random(5))
        e.combo = 10
        e.comboTimer = 0.05f
        e.update(0.1f, 50f, 120f)
        assertEquals(0, e.combo)
    }
}
