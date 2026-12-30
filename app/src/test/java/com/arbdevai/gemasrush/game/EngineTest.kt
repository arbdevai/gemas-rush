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

    @Test fun hudPublisherScoreAndComboMoveFromZero() {
        val e = Engine(0, Random(11))
        val publisher = HudPublisher(e)
        assertEquals(0, publisher.state.value.score)
        assertEquals(0, publisher.state.value.combo)
        e.collects += Collect(e.playerX, e.playerY, gold = false, vy = 0f)
        repeat(30) { e.update(1f / 60f, 50f, 120f) }
        publisher.publish(e)
        assertTrue(publisher.state.value.score > 0)
        assertTrue(publisher.state.value.combo > 0)
        assertEquals(e.score.toInt(), publisher.state.value.score)
        assertEquals(e.combo, publisher.state.value.combo)
    }

    @Test fun feverConsumesCombo() {
        val e = Engine(0, Random(12))
        e.combo = 14
        e.comboTimer = 3f
        e.collects += Collect(e.playerX, e.playerY, gold = false, vy = 0f)
        e.update(1f / 60f, 50f, 120f)
        assertTrue(e.fever)
        assertEquals(1, e.feverCount)
        assertEquals(0, e.combo)
    }

    @Test fun threeKillsGiveSmallCombo() {
        val e = Engine(0, Random(13))
        e.lives = 99
        repeat(3) {
            e.enemies.clear()
            e.enemies += Enemy(
                e.playerX, e.playerY - 13f, 6.5f, 1, 1,
                EnemyKind.NORMAL, 0, 0f, 0f
            )
            repeat(20) { e.update(1f / 60f, e.playerX, e.playerY) }
        }
        assertTrue(e.kills >= 3)
        assertTrue(e.combo >= 1)
    }

    @Test fun floatersStayCapped() {
        val e = Engine(0, Random(14))
        repeat(10) { i ->
            e.collects += Collect(e.playerX, e.playerY, gold = true, vy = 0f)
            e.update(1f / 60f, 50f, 120f)
            assertTrue("floater ${e.floaters.size} pada iterasi $i", e.floaters.size <= 4)
        }
    }

    @Test fun permanentUpgradesAffectEngine() {
        val base = Engine(0, Random(21))
        val upgraded = Engine(
            0, Random(21),
            EngineUpgrades(power = 4, fireRate = 5, branch = 4, magnet = 5)
        )
        assertTrue(upgraded.bulletDamage > base.bulletDamage)
        assertTrue(upgraded.fireIntervalMultiplier < base.fireIntervalMultiplier)
        assertEquals(2, upgraded.branchBullets)
        assertTrue(upgraded.magnetRadius > base.magnetRadius)
        upgraded.update(1f / 60f, 50f, 120f)
        assertTrue(upgraded.bullets.size >= 3)
    }

    @Test fun comboDecays() {
        val e = Engine(1, Random(5))
        e.combo = 10
        e.comboTimer = 0.05f
        e.update(0.1f, 50f, 120f)
        assertEquals(0, e.combo)
    }
}
