# Project State

## Status
- Fase: Bagian 1 scaffold + CI
- Versi: 0.1.0 (versionCode 100)
- CI terakhir: Bagian 1 gagal signing PKCS12 (run 52804738681), diperbaiki

## Selesai
- [x] Repo arbdevai/gemas-rush dibuat public
- [ ] Bagian 1 scaffold + CI hijau
- [ ] Bagian 2 aset + menu + progres
- [ ] Bagian 3 mesin + renderer + 3 dunia
- [ ] Bagian 4 misi/streak/transfer/updater/polish
- [ ] Bagian 5 release + verifikasi APK

## Known CI Failure Patterns
- Unit test yang menyentuh org.json butuh testImplementation org.json:json (stub Android melempar di JVM).
- Literal \n di generator Python harus di-escape ganda agar tidak jadi newline mentah di string Kotlin.
- Keystore PKCS12: key password wajib sama dengan store password, kalau beda packageDebug gagal BadPaddingException. Secret KEY_PASSWORD disamakan dengan KEYSTORE_PASSWORD.
