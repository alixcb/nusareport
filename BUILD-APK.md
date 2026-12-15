# Build APK NusaReport dengan GitHub Actions

## Cara menjalankan
1. Ekstrak seluruh isi project ini.
2. Upload/push isi folder project ke repository GitHub (branch `main` atau `master`).
3. Buka tab **Actions** pada repository GitHub.
4. Pilih workflow **Build Android APK**.
5. Klik **Run workflow** jika ingin menjalankan build secara manual. Workflow juga berjalan otomatis saat ada push atau pull request ke `main`/`master`.
6. Setelah job selesai dengan status sukses, buka bagian **Artifacts** pada halaman run dan unduh `NusaReport-debug-apk`.

## Lokasi APK
Di dalam hasil build runner, APK berada di:
`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions mengunggah file tersebut sebagai artifact bernama `NusaReport-debug-apk` (retensi 14 hari).

## Catatan
- Workflow menghasilkan **Debug APK** yang ditandatangani dengan debug keystore otomatis dari Gradle.
- APK debug cocok untuk pengujian dan instalasi manual, bukan rilis produksi ke Play Store.
- Build memerlukan akses internet runner untuk mengunduh Gradle, Android SDK, plugin, dan dependency.
- Build lokal belum dapat diverifikasi di lingkungan ini karena koneksi ke `services.gradle.org` tidak tersedia. Hasil kompilasi final harus dikonfirmasi dari status GitHub Actions.
- Jangan commit file `.env`, API key, atau keystore pribadi ke repository.
