# Project State

## Status
- Fase: Bagian 5 release v0.1.0
- Versi: 0.1.0 (versionCode 100), package com.arbdevai.gemasrush, minSdk 26
- CI hijau terakhir: run 52806376848, commit a57bc10dba69
- CI merah awal: 3 run (52804738681 signing PKCS12, 52805613494 literal
  newline string Kotlin, 52806006781 unit test org.json stub)

## Selesai
- [x] Repo arbdevai/gemas-rush dibuat public, secret signing terdaftar
      (nama saja: KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)
- [x] Bagian 1 scaffold + CI (hijau sesudah perbaikan signing)
- [x] Bagian 2 aset 3 dunia + menu + progres lokal
- [x] Bagian 3 mesin Kotlin modular + renderer Canvas + 3 dunia bergantian
- [x] Bagian 4 misi/streak/tantangan harian/transfer progres/updater
- [ ] Bagian 5 release v0.1.0 + verifikasi APK dari GitHub Release

## Audit sebelum release (2026-12-31)
- Build/workflow/signing dibandingkan dengan Jejak yang terbukti hijau:
  AGP 8.13.0, Kotlin 2.2.20, Compose BOM 2025.09.00, SDK 36, wrapper
  Gradle 8.13 identik. Beda yang disengaja: tanpa Room/KSP/Work,
  debug APK ditandatangani keystore rilis, nama aset universal-debug.
- Audit statis seluruh Kotlin/XML/aset bersih: referensi drawable ada,
  tidak ada quote ganjil/newline mentah, tidak ada TODO, file < 600 baris,
  manifest/FileProvider/versionCode/updater URL konsisten.
- verify_kotlin_syntax.py: 18 Kotlin + 6 XML lolos.

## Known CI Failure Patterns
- Keystore PKCS12: key password wajib sama dengan store password, kalau
  beda packageDebug gagal BadPaddingException. Secret KEY_PASSWORD
  disamakan dengan KEYSTORE_PASSWORD.
- Literal \n di generator Python harus di-escape ganda agar tidak jadi
  newline mentah di string Kotlin.
- Unit test yang menyentuh org.json butuh testImplementation
  org.json:json (stub Android melempar di JVM).
- PUT Actions secret membalas 204 tanpa body; helper membaca JSON bisa
  error walau secret tersimpan. Verifikasi lewat daftar nama secret.

## Belum terbukti
- Belum dipasang/dimainkan di HP user: rasa kontrol, keterbacaan musuh,
  performa Redmi 9C, suara/getar, updater dari versi lama.
