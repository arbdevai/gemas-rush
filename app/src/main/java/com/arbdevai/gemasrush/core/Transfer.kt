package com.arbdevai.gemasrush.core

import com.arbdevai.gemasrush.data.Progress
import org.json.JSONObject
import java.util.Base64
import java.util.zip.CRC32

object Transfer {
    private const val PREFIX = "GEMAS1"

    fun encode(p: Progress): String {
        val json = p.toJson().toString()
        val bytes = json.toByteArray(Charsets.UTF_8)
        val body = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        return "$PREFIX.$body.${checksum(bytes)}"
    }

    fun decode(code: String): Progress {
        val parts = code.trim().split(".")
        require(parts.size == 3 && parts[0] == PREFIX) { "Kode tidak dikenal" }
        val bytes = try {
            Base64.getUrlDecoder().decode(parts[1])
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Kode rusak")
        }
        require(checksum(bytes) == parts[2].lowercase()) { "Checksum tidak cocok, kode mungkin terpotong" }
        val json = JSONObject(String(bytes, Charsets.UTF_8))
        val p = Progress.fromJson(json)
        require(p.bestScore >= 0 && p.xp >= 0 && p.level in 1..200) { "Isi kode tidak wajar" }
        return p
    }

    private fun checksum(bytes: ByteArray): String {
        val crc = CRC32()
        crc.update(bytes)
        return crc.value.toString(16).padStart(8, '0')
    }
}
