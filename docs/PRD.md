# Product Requirement Document (PRD)

## 1. Identitas
- Nama: GEMAS RUSH
- Package: com.arbdevai.gemasrush
- Min SDK 26, target/compile SDK 36, portrait
- Versi awal: 0.1.0 (versionCode 100); v0.2.0 UI/UX anak (versionCode 200)
- Arsitektur: Single-Activity, Compose UI saja, mesin game Kotlin
  modular terpisah, renderer Canvas native (tanpa recompose per
  entitas), dunia/musuh/senjata/misi berbasis data.

## 2. Gameplay
- Geser satu jari, karakter di atas jari, tembak otomatis.
- Tiga dunia bergantian tiap 25 detik + banner DUNIA BARU; ronde
  berikutnya mulai di dunia berbeda.
  A Permen Antariksa: kucing astronaut, bintang permen, asteroid
  jelly + donat berduri, peluru bintang.
  B Hutan Jamur: husky pilot, kunang-kunang + biji ek emas,
  jamur + buah berduri, peluru cahaya.
  C Laut Gelembung: axolotl kapal selam, mutiara + kerang emas,
  ubur-ubur + buntal berduri, peluru mutiara.
- Bahasa visual: pemain besar/terang outline cream lembut + bayangan
  + jejak; musuh gelap ungu-merah berduri galak + badge peringatan
  kecil, homing bermahkota duri; koleksi emas berkilau; peluru kecil
  memanjang; power-up kapsul cyan; dinding hazard merah-cream;
  latar diredam. Tanpa lingkaran debug besar di entitas.
- Musuh ber-HP naik per gelombang, hit-flash, knockback, partikel,
  drop. Dinding bercelah kebal. Combo meluruh ~3,2 detik, NYARIS,
  FEVER poin dobel + tembakan ganda, level senjata dari combo,
  event hujan bintang/badai, power-up shield/magnet/slow/bomb/
  heart, nyawa, homing, jeda, suara/getar, legenda menu.

## 3. Progres & sistem
- Lokal: rekor, skor terbaik, XP/level, streak, tantangan harian,
  misi, skin/jejak unlock, pengaturan suara/getar.
- Impor kode transfer progres JSON ter-encode + checksum, validasi,
  konfirmasi bila menimpa progres lebih tinggi.
- Update dalam aplikasi dari GitHub Releases (OkHttp streaming
  .part, verifikasi APK 4 lapis, SemVer numerik).

## 4. Batasan
- UI Bahasa Indonesia polos, tanpa emoji dekoratif di UI.
- File Kotlin < 600 baris, tidak monolit. Zero local Gradle;
  build GitHub Actions. Debug APK nama berversi.

## 5. UI/UX v0.2.0 (mockup disetujui user)
- Empat halaman nyata: Beranda, Misi, Karakter, Hadiah, dengan
  bottom navigation ikon besar dan aset glossy clay seragam.
- Beranda: chip level/rekor/streak, logo, carousel dunia swipe,
  dunia terpilih menjadi dunia awal, tombol MAIN besar, tile
  Hadiah/Misi/Karakter, legenda, pengaturan, transfer, updater.
- Main: HUD ikon hati/skor/pause/combo/progres dunia, petunjuk
  Geser singkat, banner dunia, jeda, layar hadiah selesai ronde.
- Hadiah selesai ronde: tiga bintang, HEBAT, skor besar, statistik
  ikon, pratinjau dunia berikutnya, SEKALI LAGI primer, Menu sekunder.
- Misi: hadiah harian, tiga misi harian bergambar, koleksi stiker,
  misi besar; klaim persisten dan tidak bisa dobel.
- Karakter: tiga karakter/dunia dan jejak/skin unlock nyata.
- Hadiah: hadiah harian, streak, level/XP/rekor, stiker terklaim.
- Interaksi halus: bobbing karakter, tombol MAIN berdenyut sangat
  halus, hadiah bergoyang saat siap, swipe kartu, confetti; opsi
  Kurangi gerakan mematikan animasi dekoratif.
- Migrasi v0.1.0 wajib menjaga package, signing, dan seluruh
  progres lokal; field baru memakai default aman.

## 6. Perbaikan keterbacaan v0.2.1
- HUD wajib real-time dari snapshot state, bukan membaca engine
  mutable langsung di composition.
- Tidak ada teks banner di tengah arena; chip kecil di bawah HUD.
- Tidak ada garis combo/background/dinding yang mengganggu;
  combo bar hanya saat aktif, background seamless, dinding balok
  membulat dengan celah dan chevron jelas.
- Entitas tidak tampil di bawah HUD; kepadatan awal rendah,
  badge/HP bar hanya musuh besar/homing, floater dibatasi.

## 7. Ekonomi SoCute Coin v0.3.0
- Mata uang resmi SoCute Coin, simbol S, singkatan SC, logo varian A:
  koin emas, S pink, telinga kucing + pita, sparkle. Bukan B/C.
- Pendapatan ronde 10-150 SC, misi 40-100 SC, hadiah harian 75 SC,
  naik level 100 x level. Tanpa iklan/IAP.
- Migrasi pemain lama satu kali: totalStars + totalKills/10 +
  level x 50 SC, flag anti-dobel, progres tidak reset.
- Toko segmen Karakter | Senjata. Empat upgrade lima level:
  Kekuatan, Kecepatan, Cabang, Magnet; efek nyata di Engine.
- Tiga karakter dasar gratis, tiga premium 450/600/900 SC dengan
  aset berbeda, owned persisten, Beli lalu Pakai, anti-dobel.
- Selesai ronde menampilkan +XP, +SC, saldo, bar XP, NAIK LEVEL.
