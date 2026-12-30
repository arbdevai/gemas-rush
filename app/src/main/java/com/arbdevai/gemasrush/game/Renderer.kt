package com.arbdevai.gemasrush.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import kotlin.math.atan2
import kotlin.math.sin

class Assets(context: Context) {
    private val cache = mutableMapOf<Int, Bitmap>()
    private val res = context.resources
    fun bitmap(id: Int): Bitmap = cache.getOrPut(id) {
        BitmapFactory.decodeResource(res, id)
    }
}

class Renderer(private val assets: Assets) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setShadowLayer(4f, 0f, 2f, Color.argb(160, 60, 10, 30))
    }

    fun draw(canvas: Canvas, e: Engine, skinColor: Long, viewW: Float, viewH: Float) {
        val scale = viewW / e.width
        canvas.save()
        if (e.shake > 0) {
            val s = e.shake * 6f
            canvas.translate((Math.random().toFloat() - 0.5f) * s, (Math.random().toFloat() - 0.5f) * s)
        }
        drawBackground(canvas, e, viewW, viewH)
        canvas.scale(scale, scale)

        drawWalls(canvas, e)
        for (c in e.collects) {
            val bob = sin(e.time * 6f + c.x) * 0.8f
            glow(canvas, c.x, c.y + bob, if (c.gold) 7f else 5.5f, Color.argb(72, 255, 197, 61))
            sprite(canvas, assets.bitmap(if (c.gold) e.world.collectGoldRes else e.world.collectRes),
                c.x, c.y + bob, if (c.gold) 11f else 8.5f)
            sparkle(canvas, c.x + 4.6f, c.y + bob - 4.4f, 1.7f)
        }
        for (p in e.powers) {
            glow(canvas, p.x, p.y, 8f, Color.argb(82, 25, 184, 201))
            fill.style = Paint.Style.STROKE
            fill.strokeWidth = 0.8f
            fill.color = Color.argb(190, 255, 255, 255)
            canvas.drawCircle(p.x, p.y, 6.8f, fill)
            fill.style = Paint.Style.FILL
            sprite(canvas, assets.bitmap(Worlds.powerRes(p.kind)), p.x, p.y, 11f)
        }
        for (en in e.enemies) {
            val wob = sin(en.wobble) * 1.2f
            fill.color = Color.argb(58, 58, 20, 34)
            canvas.drawOval(
                RectF(en.x - en.r * 0.82f, en.y + en.r * 0.72f, en.x + en.r * 0.82f, en.y + en.r * 1.02f),
                fill
            )
            val resId = if (en.kind == EnemyKind.HOMING) e.world.homingRes
                else e.world.enemyRes[en.variant % e.world.enemyRes.size]
            sprite(canvas, assets.bitmap(resId), en.x + wob * 0.3f, en.y, en.r * 2.15f)
            warningBadge(canvas, en.x + en.r * 0.78f, en.y - en.r * 0.82f, if (en.kind == EnemyKind.HOMING) 3.4f else 2.8f)
            if (en.flash > 0) {
                fill.color = Color.argb((en.flash.coerceIn(0f, 1f) * 170).toInt(), 255, 255, 255)
                canvas.drawCircle(en.x, en.y, en.r, fill)
            }
            if (en.hp < en.maxHp) {
                val wBar = en.r * 1.7f
                fill.color = Color.argb(170, 40, 10, 20)
                canvas.drawRoundRect(RectF(en.x - wBar / 2, en.y - en.r - 4.4f, en.x + wBar / 2, en.y - en.r - 2.6f), 1f, 1f, fill)
                fill.color = Color.rgb(255, 70, 90)
                val frac = en.hp.toFloat() / en.maxHp
                canvas.drawRoundRect(RectF(en.x - wBar / 2, en.y - en.r - 4.4f, en.x - wBar / 2 + wBar * frac, en.y - en.r - 2.6f), 1f, 1f, fill)
            }
        }
        for (b in e.bullets) {
            val angle = Math.toDegrees(atan2(b.vy.toDouble(), b.vx.toDouble())).toFloat() + 90f
            fill.color = Color.argb(105, 255, 220, 120)
            fill.strokeWidth = 1.15f
            fill.style = Paint.Style.STROKE
            fill.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(b.x - b.vx * 0.045f, b.y - b.vy * 0.045f, b.x, b.y, fill)
            fill.style = Paint.Style.FILL
            canvas.save()
            canvas.translate(b.x, b.y)
            canvas.rotate(angle)
            val bmp = assets.bitmap(e.world.bulletRes)
            canvas.drawBitmap(bmp, null, RectF(-1.9f, -4.4f, 1.9f, 4.4f), paint)
            canvas.restore()
        }
        for (p in e.particles) {
            fill.color = if (p.gold) Color.argb((p.life * 300).toInt().coerceIn(0, 255), 255, 197, 61)
                else Color.argb((p.life * 300).toInt().coerceIn(0, 255), 255, 110, 140)
            canvas.drawCircle(p.x, p.y, 1.15f, fill)
        }
        drawPlayer(canvas, e, skinColor)
        textPaint.textSize = 5.2f
        for (f in e.floaters) {
            textPaint.alpha = (f.life * 255).toInt().coerceIn(0, 255)
            canvas.drawText(f.text, f.x, f.y, textPaint)
        }
        textPaint.alpha = 255
        canvas.restore()
    }

    private fun drawBackground(canvas: Canvas, e: Engine, viewW: Float, viewH: Float) {
        val bmp = assets.bitmap(e.world.bgRes)
        val scroll = ((e.time * 26f) % viewH).toInt()
        val dst1 = Rect(0, scroll - viewH.toInt(), viewW.toInt(), scroll)
        val dst2 = Rect(0, scroll, viewW.toInt(), scroll + viewH.toInt())
        paint.alpha = 255
        canvas.drawBitmap(bmp, null, dst1, paint)
        canvas.drawBitmap(bmp, null, dst2, paint)
        // Redam latar agar entitas aktif terbaca.
        fill.color = Color.argb(30, 255, 250, 240)
        canvas.drawRect(0f, 0f, viewW, viewH, fill)
    }

    private fun drawWalls(canvas: Canvas, e: Engine) {
        for (w in e.walls) {
            val h = 7f
            val gapL = w.gapX - w.gapW / 2
            val gapR = w.gapX + w.gapW / 2
            hazardBar(canvas, 0f, w.y - h / 2, gapL, w.y + h / 2)
            hazardBar(canvas, gapR, w.y - h / 2, e.width, w.y + h / 2)
            fill.color = Color.rgb(20, 160, 90)
            canvas.drawCircle(gapL, w.y, 1.8f, fill)
            canvas.drawCircle(gapR, w.y, 1.8f, fill)
        }
    }

    private fun hazardBar(canvas: Canvas, l: Float, t: Float, r: Float, b: Float) {
        if (r <= l) return
        fill.color = Color.rgb(122, 16, 32)
        canvas.drawRect(l, t, r, b, fill)
        fill.color = Color.rgb(255, 247, 232)
        var x = l - 6f
        while (x < r) {
            val path = android.graphics.Path()
            path.moveTo(x, b); path.lineTo(x + 3.5f, t); path.lineTo(x + 7f, t); path.lineTo(x + 3.5f, b)
            path.close()
            canvas.save()
            canvas.clipRect(l, t, r, b)
            canvas.drawPath(path, fill)
            canvas.restore()
            x += 10f
        }
        fill.style = Paint.Style.STROKE
        fill.strokeWidth = 0.9f
        fill.color = Color.rgb(70, 5, 18)
        canvas.drawRect(l, t, r, b, fill)
        fill.style = Paint.Style.FILL
    }

    private fun drawPlayer(canvas: Canvas, e: Engine, skinColor: Long) {
        val blink = e.invuln > 0 && (e.time * 14).toInt() % 2 == 0
        // Bayangan, halo cream, dan jejak skin: penanda pemain tanpa cincin debug.
        fill.color = Color.argb(62, 60, 30, 40)
        canvas.drawOval(RectF(e.playerX - 8f, e.playerY + 7.5f, e.playerX + 8f, e.playerY + 11f), fill)
        for (i in 1..3) {
            val alpha = 78 - i * 18
            fill.color = Color.argb(alpha, Color.red(skinColor.toInt()), Color.green(skinColor.toInt()), Color.blue(skinColor.toInt()))
            val trailY = e.playerY + 8f + i * 3.2f + sin(e.time * 10f + i) * 0.7f
            canvas.drawOval(RectF(e.playerX - 4.8f + i * 0.7f, trailY, e.playerX + 4.8f - i * 0.7f, trailY + 2.2f), fill)
        }
        glow(canvas, e.playerX, e.playerY, 11.5f, Color.argb(54, 255, 247, 232))
        paint.alpha = if (blink) 110 else 255
        val squash = 1f - e.recoil.coerceIn(0f, 1f) * 0.08f
        sprite(canvas, assets.bitmap(e.world.playerRes), e.playerX, e.playerY, 19f * squash)
        paint.alpha = 255
        if (e.shieldTimer > 0) {
            fill.style = Paint.Style.STROKE
            fill.strokeWidth = 1.3f
            fill.color = Color.argb(210, 25, 184, 201)
            canvas.drawCircle(e.playerX, e.playerY, e.playerR + 5.6f, fill)
            fill.style = Paint.Style.FILL
        }
        if (e.fever) {
            glow(canvas, e.playerX, e.playerY, 15f, Color.argb(70, 255, 160, 40))
        }
    }

    private fun warningBadge(canvas: Canvas, x: Float, y: Float, r: Float) {
        val path = android.graphics.Path()
        path.moveTo(x, y - r)
        path.lineTo(x + r, y + r * 0.82f)
        path.lineTo(x - r, y + r * 0.82f)
        path.close()
        fill.color = Color.rgb(255, 197, 61)
        canvas.drawPath(path, fill)
        fill.style = Paint.Style.STROKE
        fill.strokeWidth = 0.55f
        fill.color = Color.rgb(122, 16, 32)
        canvas.drawPath(path, fill)
        fill.style = Paint.Style.FILL
        fill.color = Color.rgb(122, 16, 32)
        canvas.drawCircle(x, y + r * 0.38f, r * 0.16f, fill)
        canvas.drawRect(x - r * 0.13f, y - r * 0.42f, x + r * 0.13f, y + r * 0.12f, fill)
    }

    private fun sparkle(canvas: Canvas, x: Float, y: Float, r: Float) {
        fill.color = Color.argb(220, 255, 255, 255)
        val path = android.graphics.Path()
        path.moveTo(x, y - r)
        path.lineTo(x + r * 0.28f, y - r * 0.28f)
        path.lineTo(x + r, y)
        path.lineTo(x + r * 0.28f, y + r * 0.28f)
        path.lineTo(x, y + r)
        path.lineTo(x - r * 0.28f, y + r * 0.28f)
        path.lineTo(x - r, y)
        path.lineTo(x - r * 0.28f, y - r * 0.28f)
        path.close()
        canvas.drawPath(path, fill)
    }

    private fun glow(canvas: Canvas, x: Float, y: Float, r: Float, color: Int) {
        fill.color = color
        canvas.drawCircle(x, y, r, fill)
    }

    private fun sprite(canvas: Canvas, bmp: Bitmap, cx: Float, cy: Float, size: Float) {
        val ratio = bmp.width.toFloat() / bmp.height.toFloat()
        val w = if (ratio >= 1f) size else size * ratio
        val h = if (ratio >= 1f) size / ratio else size
        val dst = RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
        canvas.drawBitmap(bmp, null, dst, paint)
    }
}
