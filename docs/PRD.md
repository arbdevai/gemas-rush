# Product Requirement Document (PRD)

## 1. Identitas
- Nama: GEMAS RUSH
- Package: com.arbdevai.gemasrush
- Min SDK 26, target/compile SDK 36, portrait
- Versi awal: 0.1.0 (versionCode 100)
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
- Bahasa visual: pemain besar/terang outline cream + cincin; musuh
  gelap ungu-merah berduri galak + badge peringatan + outline
  marun/rim merah, homing bermahkota duri; koleksi emas berkilau;
  power-up kapsul cyan; dinding hazard merah-cream; latar diredam.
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
