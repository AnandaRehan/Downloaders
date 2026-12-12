# AGENTS.md (Bahasa Indonesia)

Terjemahan bahasa Indonesia dari `AGENTS.md`. Versi bahasa Inggris tetap menjadi acuan utama.

Aplikasi Android satu modul (`:app`, paket `com.ehan.downloaders`): pengunduh media TikTok dengan UI Jetpack Compose. Tidak ada README; skrip Gradle dan workflow CI adalah sumber kebenaran.

## Perintah

- `./gradlew assembleDebug` — membangun APK debug (`app/build/outputs/apk/debug/app-debug.apk`). Memakai JDK 21 dan Gradle wrapper 9.4.1.
- `./gradlew testDebugUnitTest` — pengujian Robolectric/JUnit, termasuk pengujian tangkapan layar Compose.
- Satu pengujian: `./gradlew testDebugUnitTest --tests "com.ehan.downloaders.util.FileNameTest"`.
- `./gradlew assembleRelease` — APK rilis yang diminifikasi/diperkecil; memerlukan signing rilis (lihat di bawah).

## Kuirk build/toolchain

- AGP 9.2.1 memiliki kompilasi Kotlin bawaan. Jangan terapkan plugin `org.jetbrains.kotlin.android`; root `build.gradle.kts` hanya mendeklarasikannya untuk mematok versi Kotlin yang dipakai plugin compiler Compose.
- Semua versi dependensi ada di `gradle/libs.versions.toml`; tambahkan library di sana dan rujuk sebagai `libs.*`.
- `compileSdk = 37` diwajibkan oleh Compose BOM (2026.09.00); `targetSdk = 36`, `minSdk = 24`. Jangan turunkan compileSdk.
- `app_name` dihasilkan oleh `resValue` per build type; `res/values/strings.xml` hanya berisi versi yang dikomentari. Menambahkan `app_name` ke strings.xml akan bentrok.
- Build debug mendapat akhiran applicationId `.debug` dan nama launcher "Downloaders (Debug)", jadi debug dan rilis bisa berdampingan.
- `local.properties` (atau variabel lingkungan/properti Gradle) menyediakan `TIKWM_API_KEY` bawaan dan, untuk rilis, keempat nilai signing `RELEASE_*`. Urutan pencarian: variabel lingkungan → properti Gradle → `local.properties`; lihat nama-namanya di `local.properties.example`. Pengguna dapat mengganti kunci bawaan saat runtime dari Pengaturan → API TikTok; kunci custom disimpan di DataStore dan dibaca lewat `data/AppRuntimeSettings`.
- Setiap nama task yang mengandung "Release" gagal dikonfigurasi kecuali keempat nilai signing tersedia. `TIKWM_API_KEY` yang hilang tidak menggagalkan build; resolusi TikTok akan melempar error saat runtime.
- Rilis diminifikasi R8 dengan resource shrinking; mapping ada di `app/build/outputs/mapping/release/mapping.txt`.

## Arsitektur

- Titik masuk: `MainActivity` → `ui/App.kt` (rute navigasi adalah konstanta di `Destinations`) → `ui/screens/*`. `MainActivity.MainScreen` hanyalah placeholder preview/tangkapan layar; UI sebenarnya adalah `App`.
- `ui/MainViewModel` adalah `AndroidViewModel` yang dibuat oleh `provideFactory`; ia melakukan cast Application ke `Downloaders`, jadi custom Application harus tetap terdaftar di manifest.
- Unduhan melewati DownloadManager Android: `download/DownloadEngine` adalah singleton seluruh proses dengan `StateFlow` di memori, mengunduh lewat OkHttp. Konkurensi diatur `download/ConcurrencyGate` dan default-nya 1 unduhan bersamaan (bisa diubah 1–5 di Pengaturan). Task aktif hilang saat proses mati; berkas yang selesai disimpan di Room. UI (`MainViewModel.download`) dan bubble melayang (`service/FloatingDownloadProcessor`) harus mengantrekan lewat `DownloadEngine`, dan nama berkas harus berasal dari `util/FileName.build`.
- API 29+ menyimpan via MediaStore di bawah `Downloads/`; versi lama memakai penyimpanan eksternal aplikasi + FileProvider. Subfolder default-nya `Downloaders` dan bisa diubah di Pengaturan → Unduhan (path relatif, dikunci per unduhan saat diantrekan). Unduhan selesai juga dimasukkan ke DB galeri (`downloader_gallery.db`).
- Persistensi terpisah: DataStore untuk preferensi dan riwayat 8 item (`HistoryStore`), Room untuk item galeri. Room tidak punya migrasi atau destructive fallback; naikkan versi DB dan tambahkan migrasi saat entity berubah.
- Hanya `tiktok` yang aktif di `data/Providers.kt`. Provider lain adalah placeholder nonaktif; mengaktifkannya butuh deteksi plus dispatch di `MainViewModel.submit` dan `FloatingDownloadProcessor`.
- Layanan latar depan (foreground service): `MediaDownloadService` (`dataSync`) menjaga unduhan tetap hidup; `FloatingDownloaderService` (`specialUse`) memiliki bubble overlay dan membaca clipboard lewat `ClipboardCaptureActivity` transparan.
- Teks yang dilihat pengguna berbahasa Indonesia; pertahankan teks baru dalam bahasa Indonesia.

## Pengujian dan CI

- `testDebugUnitTest` biasa **merekam** tangkapan layar karena `gradle.properties` menetapkan `roborazzi.test.record=true`; PNG ditulis ke `app/src/test/screenshots/` (dikonfigurasi oleh `roborazzi { outputDir }`). Untuk pemeriksaan regresi, setel `roborazzi.test.record=false` dan `roborazzi.test.verify=true` agar tangkapan layar yang di-commit dibandingkan, bukan ditimpa.
- Pengujian tangkapan layar menangkap `MainScreenPreview`, bukan UI `App` sebenarnya. Pengujian Robolectric biasa memakai SDK 34; pengujian tangkapan layar Compose memakai SDK 35 + `GraphicsMode.NATIVE`.
- `app/src/androidTest` belum terhubung (tidak ada `androidTestImplementation`); gunakan pengujian Robolectric alih-alih pengujian terhubung/emulator.
- CI memakai JDK 21. `.github/workflows/build-debug.yml` berjalan pada push ke `main`/`master`; workflow rilis hanya manual. Pengujian unit dijalankan dengan `|| true`, jadi workflow hijau bukan berarti pengujian lolos; periksa artefak `test-results`.
