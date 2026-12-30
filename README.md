# Nusantara TV — Aplikasi Android TV Indonesia Gratis

[![Download APK v1.2.0](https://img.shields.io/badge/Download-APK%20v1.2.0-E50914?style=for-the-badge&logo=android&logoColor=white)](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.2.0-debug.apk)

Aplikasi Android modern (Kotlin + Jetpack Compose + Media3 ExoPlayer + Pemutar Web In-App) untuk menonton siaran TV Indonesia gratis **100% langsung di dalam aplikasi tanpa harus keluar ke browser**.

## Download & Instalasi Cepat (HP Android / Android TV)
- **Terbaru (v1.2.0 — Perbaikan SCTV & Pemutar In-App)**: **[NusantaraTV-v1.2.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.2.0-debug.apk)**
- Versi v1.1.0: [NusantaraTV-v1.1.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.1.0-debug.apk)
- Versi v1.0.0: [NusantaraTV-v1.0.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.0.0-debug.apk)

1. Unduh file APK di atas langsung dari browser HP Android.
2. Buka file APK yang sudah diunduh dan izinkan *Install from unknown sources / Sumber tidak dikenal* jika diminta.
3. Selesai! Buka **Nusantara TV** dan langsung tonton.

## Yang Baru di v1.2.0
- **Perbaikan SCTV (Layar Hitam)**: Ditemukan bahwa tautan HLS `cdnjktbpid01.transvision.co.id` sebelumnya terenkripsi **Apple FairPlay DRM (`skd://fps?...`)** sehingga gambar tidak muncul di Android. Kini SCTV langsung diputar melalui **pemutar Web In-App resmi (`vidio.com/live/204-sctv`)** dengan dukungan EME/Widevine + fullscreen.
- **Semua TV Nasional Langsung di Dalam Aplikasi (Tanpa Keluar ke Browser)**:
  - **SCTV, RCTI, MNCTV, GTV, Trans TV, Trans7, ANTV, RTV, CNN Indonesia, CNBC Indonesia, BeritaSatu** kini muncul langsung sebagai kartu saluran di grid utama dengan label **`IN-APP`**.
  - Saat diketuk, langsung terbuka di **`WebPlayerScreen`** bawaan aplikasi (tanpa melempar ke Chrome), lengkap dengan:
    - Dukungan layar penuh video HTML5 otomatis (`onShowCustomView` + rotasi landscape).
    - Izin `RESOURCE_PROTECTED_MEDIA_ID` untuk pemutar resmi ber-DRM.
    - User-Agent Chrome standar (tanpa tag `; wv`) + tombol toggle **Mode Desktop / Mobile**.
    - Tombol **Sebelumnya / Berikutnya**, **Daftar Saluran** geser samping, **Favorit**, dan **Muat Ulang**.
    - Blokir tautan `intent://` / deep-link yang mencoba keluar dari aplikasi.
- **96 Saluran HLS Terverifikasi Gambar + Suara (Tanpa DRM)**: Seluruh TV nasional utama HLS (TVRI Nasional, TVRI Sport HD, TVRI World, Indosiar, Moji TV, Metro TV, tvOne, Kompas TV, iNews, BTV, BN Channel, MDTV, Nusantara TV, Garuda TV, Magna Channel, DAAI TV, Jawa Pos TV Jakarta) telah diaudit decode frame `ffmpeg` untuk memastikan gambar & suara bebas enkripsi.
- **Tombol Mode Web di Pemutar ExoPlayer**: Kapan pun stream HLS mengalami kendala, ketuk ikon 🌐 di pojok atas untuk langsung beralih ke pemutar web resmi **di dalam aplikasi**.
- **Migrasi Cache Otomatis**: Pengguna yang meng-update dari versi sebelumnya otomatis memuat daftar saluran terbaru `v1.2.0`.

## Cara Build dari Source
```bash
git clone https://github.com/tradersgemini6/NusantaraTV.git
cd NusantaraTV
gradle assembleDebug
```
Hasil APK berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan Hukum
Aplikasi ini hanyalah pemutar media / playlist M3U & web resmi gratis yang tersedia di internet dan tidak menyimpan atau menayangkan ulang konten video di server sendiri. Ketersediaan saluran bergantung pada server penyiar asli dan wilayah geografis pengguna.
