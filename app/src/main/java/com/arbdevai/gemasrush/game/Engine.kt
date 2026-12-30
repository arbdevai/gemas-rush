package com.arbdevai.gemasrush.game

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class EnemyKind { NORMAL, BIG, HOMING }

class Enemy(
    var x: Float, var y: Float, val r: Float, var hp: Int, val maxHp: Int,
    val kind: EnemyKind, val variant: Int, var vx: Float, var vy: Float
) {
    var flash = 0f
    var nearMissCounted = false
    var wobble = 0f
}

class Bullet(var x: Float, var y: Float, val vx: Float, val vy: Float)
class Collect(var x: Float, var y: Float, val gold: Boolean, var vy: Float)
class PowerDrop(var x: Float, var y: Float, val kind: PowerKind)
class Particle(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val gold: Boolean)
class Wall(var y: Float, val gapX: Float, val gapW: Float) { var resolved = false }
class Floater(var x: Float, var y: Float, val text: String, var life: Float = 1.1f)

data class EngineUpgrades(
    val power: Int = 0,
    val fireRate: Int = 0,
    val branch: Int = 0,
    val magnet: Int = 0
)

class Engine(
    startWorld: Int,
    private val random: Random = Random.Default,
    val upgrades: EngineUpgrades = EngineUpgrades()
) {
    var width = 100f
    var height = 160f

    var score = 0f
    var lives = 3
    var combo = 0
    var comboTimer = 0f
    var feverTimer = 0f
    var worldIndex = startWorld.mod(Worlds.all.size)
    var visitedWorldsMask = 1 shl worldIndex
    var worldTimer = 0f
    var wave = 1
    var time = 0f
    var gameOver = false
    var banner = ""
    var bannerKind = BannerKind.NONE
    var bannerTimer = 0f
    /** Zona aman di bawah HUD (unit arena); entitas tidak tampil di atas garis ini. */
    val safeTop = 29f
    var shake = 0f

    var playerX = 50f
    var playerY = 128f
    val playerR = 7f
    var invuln = 0f
    var recoil = 0f

    var shieldTimer = 0f
    var magnetTimer = 0f
    var slowTimer = 0f

    var stars = 0
    var kills = 0
    var nearMiss = 0
    var feverCount = 0

    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    val collects = mutableListOf<Collect>()
    val powers = mutableListOf<PowerDrop>()
    val particles = mutableListOf<Particle>()
    val walls = mutableListOf<Wall>()
    val floaters = mutableListOf<Floater>()

    private var fireTimer = 0f
    private var enemyTimer = 1.15f
    private var collectTimer = 0.55f
    private var killComboCounter = 0
    private var powerTimer = 9f
    private var wallTimer = 16f
    private var eventTimer = 20f
    private var homingTimer = 12f
    private var waveTimer = 0f

    val world: WorldDef get() = Worlds.all[worldIndex]
    val fever: Boolean get() = feverTimer > 0f
    val multiplier: Int get() = if (fever) 2 else 1
    val weaponLevel: Int get() = min(3, 1 + combo / 8)
    val bulletDamage: Int get() = 1 + upgrades.power / 2
    val fireIntervalMultiplier: Float get() = 1f - upgrades.fireRate * 0.07f
    val branchBullets: Int get() = upgrades.branch / 2
    val magnetRadius: Float get() = 18f + upgrades.magnet * 8f
    val nextWorld: Int get() = (worldIndex + 1) % Worlds.all.size

    init {
        showBanner(world.name, BannerKind.WORLD, 1.6f)
    }

    private fun showBanner(text: String, kind: BannerKind, duration: Float) {
        banner = text
        bannerKind = kind
        bannerTimer = duration
    }

    /** Floater dibatasi maksimum 4 dan teks sama digabung agar tidak bertumpuk. */
    private fun addFloater(x: Float, y: Float, text: String) {
        val existing = floaters.firstOrNull { it.text == text }
        if (existing != null) {
            existing.x = x; existing.y = y; existing.life = 0.85f
            return
        }
        if (floaters.size >= 4) floaters.removeAt(0)
        floaters += Floater(x, y, text, life = 0.85f)
    }

    /** Pilih x spawn yang tidak terlalu dekat entitas lain di zona atas. */
    private fun spawnX(margin: Float): Float {
        var best = margin + random.nextFloat() * (width - margin * 2)
        var bestDist = -1f
        repeat(6) {
            val candidate = margin + random.nextFloat() * (width - margin * 2)
            var nearest = Float.MAX_VALUE
            for (e in enemies) if (e.y < safeTop + 18f) nearest = min(nearest, abs(e.x - candidate))
            for (c in collects) if (c.y < safeTop + 18f) nearest = min(nearest, abs(c.x - candidate))
            if (nearest > bestDist) { bestDist = nearest; best = candidate }
            if (bestDist >= 17f) return best
        }
        return best
    }

    fun update(dtRaw: Float, targetX: Float?, targetY: Float?) {
        if (gameOver) return
        val dt = min(dtRaw, 0.05f)
        time += dt
        score += dt * 5f * multiplier
        if (bannerTimer > 0) bannerTimer -= dt
        if (invuln > 0) invuln -= dt
        if (recoil > 0) recoil -= dt * 6f
        if (shake > 0) shake = max(0f, shake - dt * 2.5f)
        if (shieldTimer > 0) shieldTimer -= dt
        if (magnetTimer > 0) magnetTimer -= dt
        if (slowTimer > 0) slowTimer -= dt
        if (feverTimer > 0) feverTimer -= dt
        if (combo > 0) {
            comboTimer -= dt
            if (comboTimer <= 0f) combo = 0
        }

        // Gerak pemain mengikuti target (di atas jari).
        if (targetX != null && targetY != null) {
            val k = min(1f, dt * 14f)
            playerX += (targetX - playerX) * k
            playerY += (targetY - playerY) * k
        }
        playerX = playerX.coerceIn(playerR, width - playerR)
        playerY = playerY.coerceIn(height * 0.35f, height - playerR - 2f)

        // Rotasi dunia tiap 25 detik.
        worldTimer += dt
        if (worldTimer >= 25f) {
            worldTimer = 0f
            worldIndex = nextWorld
            visitedWorldsMask = visitedWorldsMask or (1 shl worldIndex)
            showBanner(world.name, BannerKind.WORLD, 1.6f)
            burst(playerX, playerY, 18, gold = true)
        }
        waveTimer += dt
        if (waveTimer >= 20f) {
            waveTimer = 0f
            wave++
            showBanner("Gelombang $wave", BannerKind.WAVE, 0.9f)
        }

        spawn(dt)
        fire(dt)
        stepEntities(dt)
        collide()
    }

    private fun spawn(dt: Float) {
        enemyTimer -= dt
        if (enemyTimer <= 0f) {
            enemyTimer = max(0.58f, 1.28f - wave * 0.08f) * (0.8f + random.nextFloat() * 0.45f)
            val big = random.nextFloat() < 0.18f
            val hp = if (big) 6 + wave else 2 + wave / 2
            enemies += Enemy(
                x = spawnX(9f), y = -14f,
                r = if (big) 9f else 6.5f, hp = hp, maxHp = hp,
                kind = if (big) EnemyKind.BIG else EnemyKind.NORMAL,
                variant = random.nextInt(2),
                vx = (random.nextFloat() - 0.5f) * 8f,
                vy = (16f + wave * 1.6f) * (0.85f + random.nextFloat() * 0.4f)
            )
        }
        homingTimer -= dt
        if (homingTimer <= 0f) {
            homingTimer = max(6f, 13f - wave.toFloat())
            if (wave >= 2) {
                val hp = 8 + wave
                enemies += Enemy(
                    x = spawnX(13f), y = -16f,
                    r = 8.5f, hp = hp, maxHp = hp, kind = EnemyKind.HOMING,
                    variant = 0, vx = 0f, vy = 13f
                )
                addFloater(width / 2, safeTop + 8f, "Musuh bermahkota")
            }
        }
        collectTimer -= dt
        if (collectTimer <= 0f) {
            collectTimer = 0.85f + random.nextFloat() * 0.55f
            collects += Collect(
                spawnX(8f), -10f,
                gold = random.nextFloat() < 0.14f, vy = 20f + random.nextFloat() * 8f
            )
        }
        powerTimer -= dt
        if (powerTimer <= 0f) {
            powerTimer = 10f + random.nextFloat() * 5f
            powers += PowerDrop(
                spawnX(11f), -12f,
                PowerKind.entries[random.nextInt(PowerKind.entries.size)]
            )
        }
        wallTimer -= dt
        if (wallTimer <= 0f) {
            wallTimer = 17f + random.nextFloat() * 5f
            walls += Wall(-10f, 22f + random.nextFloat() * (width - 44f), 32f)
        }
        eventTimer -= dt
        if (eventTimer <= 0f) {
            eventTimer = 21f + random.nextFloat() * 8f
            if (random.nextBoolean()) {
                showBanner("Hujan bintang", BannerKind.EVENT, 1.0f)
                repeat(9) {
                    collects += Collect(
                        spawnX(7f),
                        -10f - random.nextFloat() * 52f,
                        gold = random.nextFloat() < 0.2f, vy = 24f
                    )
                }
            } else {
                showBanner("Badai musuh", BannerKind.EVENT, 1.0f)
                repeat(5) {
                    val hp = 2 + wave / 2
                    enemies += Enemy(
                        spawnX(9f),
                        -14f - random.nextFloat() * 48f,
                        6.5f, hp, hp, EnemyKind.NORMAL, random.nextInt(2),
                        0f, 20f + wave
                    )
                }
            }
        }
    }

    private fun fire(dt: Float) {
        fireTimer -= dt
        if (fireTimer > 0f) return
        fireTimer = (when {
            fever -> 0.16f
            weaponLevel >= 3 -> 0.15f
            weaponLevel == 2 -> 0.19f
            else -> 0.24f
        }) * fireIntervalMultiplier
        recoil = 1f
        val speed = -95f
        val count = 1 + (weaponLevel - 1) + branchBullets + if (fever) 1 else 0
        val offsets = when (count) {
            1 -> listOf(0f)
            2 -> listOf(-3.2f, 3.2f)
            3 -> listOf(-4.2f, 0f, 4.2f)
            4 -> listOf(-5.4f, -1.8f, 1.8f, 5.4f)
            else -> listOf(-6.4f, -3.2f, 0f, 3.2f, 6.4f)
        }
        for (offset in offsets) {
            bullets += Bullet(
                playerX + offset, playerY - playerR - 1f,
                offset * 2.2f, speed - if (offset == 0f && fever) 8f else 0f
            )
        }
    }

    private fun stepEntities(dt: Float) {
        val slowFactor = if (slowTimer > 0) 0.45f else 1f
        val itE = enemies.iterator()
        while (itE.hasNext()) {
            val e = itE.next()
            e.wobble += dt * 5f
            if (e.flash > 0) e.flash -= dt * 6f
            if (e.kind == EnemyKind.HOMING) {
                val dx = playerX - e.x
                e.vx += (dx.coerceIn(-30f, 30f) * 0.55f - e.vx) * min(1f, dt * 1.6f)
            }
            e.x += e.vx * dt * slowFactor
            e.y += e.vy * dt * slowFactor
            if (e.x < e.r || e.x > width - e.r) e.vx = -e.vx
            e.x = e.x.coerceIn(e.r, width - e.r)
            if (!e.nearMissCounted && e.y > playerY + playerR) {
                e.nearMissCounted = true
                val dx = abs(e.x - playerX)
                if (dx > e.r + playerR * 0.7f && dx < e.r + playerR + 7f && invuln <= 0f) {
                    nearMiss++
                    addCombo(1)
                    val gain = 6 * multiplier
                    score += gain
                    addFloater(playerX, playerY - 14f, "NYARIS +$gain")
                }
            }
            if (e.y > height + 14f) itE.remove()
        }
        bullets.removeAll { b ->
            b.x += b.vx * dt; b.y += b.vy * dt
            b.y < -8f || b.x < -4f || b.x > width + 4f
        }
        collects.removeAll { c ->
            val activeMagnetRadius = if (magnetTimer > 0) 46f else magnetRadius
            if (upgrades.magnet > 0 || magnetTimer > 0) {
                val d = hypot(playerX - c.x, playerY - c.y)
                if (d < activeMagnetRadius && d > 0.1f) {
                    c.x += (playerX - c.x) / d * 70f * dt
                    c.y += (playerY - c.y) / d * 70f * dt
                } else c.y += c.vy * dt
            } else c.y += c.vy * dt
            c.y > height + 8f
        }
        powers.removeAll { p -> p.y += 17f * dt; p.y > height + 10f }
        walls.removeAll { w -> w.y += (15f + wave) * dt * slowFactor; w.y > height + 12f }
        particles.removeAll { p ->
            p.life -= dt
            p.x += p.vx * dt; p.y += p.vy * dt; p.vy += 26f * dt
            p.life <= 0f
        }
        floaters.removeAll { f -> f.life -= dt; f.y -= 9f * dt; f.life <= 0f }
    }

    private fun addCombo(n: Int) {
        combo += n
        comboTimer = 3.2f
        if (combo >= 15 && feverTimer <= 0f) {
            feverTimer = 6f
            feverCount++
            // Combo dikonsumsi FEVER agar tidak langsung retrigger.
            combo = 0
            comboTimer = 0f
            showBanner("FEVER poin dobel", BannerKind.FEVER, 1.0f)
            burst(playerX, playerY, 22, gold = true)
        }
    }

    private fun burst(x: Float, y: Float, count: Int, gold: Boolean) {
        repeat(count) {
            val a = random.nextFloat() * 6.283f
            val s = 12f + random.nextFloat() * 30f
            particles += Particle(
                x, y, kotlin.math.cos(a) * s, kotlin.math.sin(a) * s - 8f,
                0.45f + random.nextFloat() * 0.4f, gold
            )
        }
    }

    private fun collide() {
        // Peluru vs musuh
        val deadBullets = mutableSetOf<Bullet>()
        val deadEnemies = mutableSetOf<Enemy>()
        for (b in bullets) {
            for (e in enemies) {
                if (e in deadEnemies) continue
                if (hypot(b.x - e.x, b.y - e.y) < e.r + 2.2f) {
                    deadBullets += b
                    e.hp -= bulletDamage
                    e.flash = 1f
                    e.y -= 1.6f
                    burst(b.x, b.y, 4, gold = false)
                    if (e.hp <= 0) {
                        deadEnemies += e
                        kills++
                        killComboCounter++
                        if (killComboCounter >= 3) {
                            killComboCounter = 0
                            addCombo(1)
                        }
                        val gain = (when (e.kind) {
                            EnemyKind.HOMING -> 80
                            EnemyKind.BIG -> 45
                            EnemyKind.NORMAL -> 25
                        }) * multiplier
                        score += gain
                        addFloater(e.x, e.y, "+$gain")
                        burst(e.x, e.y, 16, gold = true)
                        if (random.nextFloat() < 0.22f) {
                            collects += Collect(e.x, e.y, gold = random.nextFloat() < 0.25f, vy = 18f)
                        } else if (random.nextFloat() < 0.07f) {
                            powers += PowerDrop(e.x, e.y, PowerKind.entries[random.nextInt(PowerKind.entries.size)])
                        }
                    }
                    break
                }
            }
        }
        bullets.removeAll(deadBullets)
        enemies.removeAll(deadEnemies)

        // Koleksi
        collects.removeAll { c ->
            val hit = hypot(c.x - playerX, c.y - playerY) < playerR + 4.5f
            if (hit) {
                stars++
                addCombo(if (c.gold) 3 else 1)
                val gain = (if (c.gold) 50 else 10) * multiplier
                score += gain
                if (c.gold) addFloater(c.x, c.y, "+$gain")
                burst(c.x, c.y, 8, gold = true)
            }
            hit
        }
        // Power-up
        powers.removeAll { p ->
            val hit = hypot(p.x - playerX, p.y - playerY) < playerR + 5f
            if (hit) applyPower(p.kind)
            hit
        }
        // Musuh vs pemain
        if (invuln <= 0f) {
            val hitEnemy = enemies.firstOrNull {
                hypot(it.x - playerX, it.y - playerY) < it.r * 0.82f + playerR * 0.72f
            }
            if (hitEnemy != null) {
                enemies.remove(hitEnemy)
                damage()
            }
        }
        // Dinding kebal
        for (w in walls) {
            if (!w.resolved && abs(w.y - playerY) < 5f) {
                val inGap = abs(playerX - w.gapX) < w.gapW / 2 - 2f
                if (!inGap) {
                    w.resolved = true
                    if (invuln <= 0f) damage()
                } else if (w.y > playerY + 4f) {
                    w.resolved = true
                    score += 30 * multiplier
                    addFloater(playerX, playerY - 14f, "Lolos +${30 * multiplier}")
                }
            }
        }
    }

    private fun applyPower(kind: PowerKind) {
        addFloater(playerX, playerY - 16f, Worlds.powerName(kind))
        burst(playerX, playerY, 14, gold = true)
        when (kind) {
            PowerKind.SHIELD -> shieldTimer = 8f
            PowerKind.MAGNET -> magnetTimer = 8f
            PowerKind.SLOW -> slowTimer = 5f
            PowerKind.HEART -> lives = min(5, lives + 1)
            PowerKind.BOMB -> {
                val gain = enemies.size * 20 * multiplier
                score += gain
                kills += enemies.size
                killComboCounter = 0
                if (gain > 0) addFloater(playerX, playerY - 20f, "Bom +$gain")
                enemies.forEach { burst(it.x, it.y, 10, gold = false) }
                enemies.clear()
                shake = 1f
            }
        }
    }

    private fun damage() {
        if (shieldTimer > 0) {
            shieldTimer = 0f
            invuln = 1.2f
            addFloater(playerX, playerY - 16f, "Perisai pecah")
            burst(playerX, playerY, 16, gold = false)
            return
        }
        lives--
        combo = 0
        comboTimer = 0f
        invuln = 1.6f
        shake = 1f
        burst(playerX, playerY, 20, gold = false)
        if (lives <= 0) gameOver = true
    }
}
