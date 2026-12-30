# Project State

## Status
- Fase: v0.3.0 perbaikan layout/HUD + ekonomi SoCute Coin, CI hijau, release diterbitkan
- Versi: 0.3.0 (versionCode 300), package com.arbdevai.gemasrush,
  minSdk 26, target/compile SDK 36
- Repo: https://github.com/arbdevai/gemas-rush
- Release: https://github.com/arbdevai/gemas-rush/releases/tag/v0.1.0
- APK: GemasRush-v0.1.0-universal-debug.apk, 19.170.569 byte
  https://github.com/arbdevai/gemas-rush/releases/download/v0.1.0/GemasRush-v0.1.0-universal-debug.apk
- SHA-256 APK:
  f4b8ee266bc3f1aa620fd90e6870a32de468eebdaa0e5d11e1568e2219bbff97
- Commit release: 44e36078c5fd666af4e24d27661490bd45f1df6a
- CI release hijau: run 52807037658
  https://github.com/arbdevai/gemas-rush/actions/runs/52807037658
- CI hijau sebelumnya: run 52806376848, commit a57bc10dba69
- CI merah awal: 3 run (52804738681 signing PKCS12, 52805613494 literal
  newline string Kotlin, 52806006781 unit test org.json stub)

## Selesai
- [x] Repo arbdevai/gemas-rush dibuat public, secret signing terdaftar
      (nama saja: KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)
- [x] Bagian 1 scaffold + CI (hijau sesudah perbaikan signing)
- [x] Bagian 2 aset 3 dunia + menu + progres lokal
- [x] Bagian 3 mesin Kotlin modular + renderer Canvas + 3 dunia bergantian
- [x] Bagian 4 misi/streak/tantangan harian/transfer progres/updater
- [x] Bagian 5 release v0.1.0 + verifikasi APK dari GitHub Release

## Verifikasi APK release (2026-12-31)
- APK diunduh dari GitHub Release, ukuran cocok dengan aset release
  (19.170.569 byte), salinan lokal di releases/.
- aapt2 dump badging: package com.arbdevai.gemasrush,
  versionCode 100, versionName 0.1.0, minSdk 26, targetSdk 36,
  label GEMAS RUSH.
- apksigner verify: lolos, skema v2 + v3, 1 signer RSA 2048,
  DN CN=GEMAS RUSH, O=arbdevai, C=ID, SHA-256 sertifikat
  218bb1f4d02805c2d88d874e876a412ed834a7a97cebc629cc0a770504274ee2.
- Isi APK: 167 entri, zip utuh, aset tiga dunia lengkap
  (bg/player/enemy/collect/bullet candy+forest+sea, enemy homing
  tiap dunia, 5 power-up), ikon launcher semua densitas.
- Tidak ada keystore/credential/secret di APK maupun tree repo;
  folder signing/ masuk .gitignore.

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

## v0.2.0 UI/UX anak (2026-12-31)
- Mockup empat halaman disetujui user dan diterapkan: Beranda,
  Main, Hadiah selesai ronde, Misi, plus Karakter dan Hadiah nyata.
- Aset ikon UI glossy clay baru: gift, trophy, flame, target, home,
  cat, lock, star, heart; terkompres WebP 256px.
- HUD ikon, lingkaran debug entitas dihapus, peluru memanjang,
  petunjuk Geser, confetti, bobbing/wiggle, opsi Kurangi gerakan.
- Data baru kompatibel v0.1.0: selectedWorld, penghitung misi
  harian, klaim hadiah harian, klaim stiker, reducedMotion.
  Unit test migrasi/klaim anti-dobel/reset harian ditambahkan.
- Audit sebelum push: verify_kotlin_syntax.py 22 Kotlin + 6 XML
  lolos; referensi drawable lengkap; tidak ada TODO; file <600 baris.
- CI pertama run 52811313121 merah hanya karena import dp hilang
  di ExtraPanels; audit semua file .dp/.sp, diperbaiki batch.
- CI hijau run 52811723859, commit 42ba97f70fce.
- Belum terbukti: rasa UI di HP user sesudah update v0.2.0.

- Release v0.2.0 terbit: commit 8eeb56f68e56, CI hijau run
  52812584340, aset GemasRush-v0.2.0-universal-debug.apk
  19.408.369 byte, SHA-256
  129caef59d0c4d1d7467e3779f614334299c0d02d1684416e738a190e98ec678.
- APK terverifikasi dari GitHub Release: package
  com.arbdevai.gemasrush, versionCode 200, versionName 0.2.0,
  minSdk 26, targetSdk 36, 176 entri, sembilan ikon UI baru ada,
  tidak ada keystore/secret. Sertifikat SHA-256 sama dengan
  v0.1.0: 218bb1f4d02805c2d88d874e876a412ed834a7a97cebc629cc0a770504274ee2,
  jadi update di atas v0.1.0 dan progres lokal terjaga.
- Audit carousel menemukan callback swipe bisa memakai dunia awal
  lama; diperbaiki dengan rememberUpdatedState sebelum release.
- Belum phone-proven v0.2.0: rasa UI/carousel/HUD di HP, klaim
  hadiah/misi/stiker di HP, performa Redmi 9C, updater dari v0.1.0.

## v0.2.1 perbaikan dari screenshot HP (2026-12-31)
- User mencoba v0.2.0 di HP: skor/combo HUD membeku 0, teks banner
  di tengah mengganggu, garis combo/background/dinding mengganggu,
  layout terlalu ramai. Akar: HUD membaca engine mutable di
  composition tanpa snapshot trigger; frame hanya dibaca Canvas.
- HUD kini snapshot immutable HudState lewat StateFlow
  (HudPublisher), progress dikuantisasi 1/40. Unit test membuktikan
  skor/combo bergerak dari 0 dan sama dengan engine/hasil akhir.
- Banner pindah chip kecil di bawah HUD, fade/slide singkat;
  dunia 1,6 detik, gelombang/event/FEVER 0,9-1,0 detik berikon.
- Combo bar hanya saat combo/FEVER aktif, 118x9dp, track gelap
  transparan. Background tile dicerminkan agar seamless.
- Dinding jadi balok membulat per dunia + tiang celah hijau +
  chevron; peringatan masuk kecil di zona aman.
- Zona aman arena di bawah HUD (clip safeTop), spawn lebih jarang
  di awal dan berjarak minimum, badge/HP bar hanya big/homing,
  floater maksimum 4 dan digabung, koleksi biasa tanpa floater.
- Hitungan: kill memberi combo kecil tiap 3 kill; combo
  dikonsumsi saat FEVER mulai agar tidak retrigger; sumber skor
  HUD/hasil/progres sama. Balance inti lain tidak diubah.
- Belum phone-proven: seluruh perbaikan v0.2.1 di HP user.

## v0.3.0 SoCute Coin (2026-12-31)
- Logo resmi varian A terkunci: koin emas, S pink, telinga kucing
  + pita, sparkle; aset ui_socute_coin.webp. Varian B/C tidak dipakai.
- Saldo SC tampil Beranda/Misi/Karakter/Hadiah/selesai ronde.
- Migrasi saldo awal satu kali dari progres lama, transfer code
  membawa coin/upgrade/karakter, kode lama tetap bisa dibaca.
- XP/level terlihat dengan angka, bar animasi, NAIK LEVEL, hadiah SC.
- Toko Karakter | Senjata: 4 upgrade x 5 level berpengaruh nyata,
  3 karakter premium berasat beda 450/600/900 SC.
- Unit test migrasi anti-dobel, pendapatan, beli anti-dobel/saldo
  kurang, efek upgrade, level-up reward, transfer ekonomi.
- Belum phone-proven: v0.3.0 di HP user.
- CI v0.3.0 hijau run 52815203525, commit 9c209bcc7d82.
- Release v0.3.0 terbit commit 003b6c406908, CI hijau run
  52815654167, APK 19.694.019 byte, SHA-256
  63beb664004b41bd9bd443f5eb1503c9bbb51d82a1cf71b84717db653d8bd912.
- APK terverifikasi: package sama, versionCode 300, versionName
  0.3.0, minSdk 26, targetSdk 36, 180 entri, logo SoCute varian A
  dan tiga karakter premium ada, tanpa secret, sertifikat sama
  dengan v0.1.0/v0.2.0 sehingga progres terjaga.
