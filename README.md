# Nusantara TV — Aplikasi Android TV Indonesia Gratis

[![Download APK](https://img.shields.io/badge/Download-APK%20v1.0.0-E50914?style=for-the-badge&logo=android&logoColor=white)](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.0.0-debug.apk)

Aplikasi Android modern (Kotlin + Jetpack Compose + Media3 ExoPlayer) untuk menonton siaran TV Indonesia gratis dari playlist M3U publik (default: [iptv-org Indonesia](https://iptv-org.github.io/iptv/countries/id.m3u)).

## Download & Instalasi Cepat (HP Android / Android TV)
1. Unduh langsung APK: **[NusantaraTV-v1.0.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.0.0-debug.apk)** (~20 MB).
2. Buka file APK yang sudah diunduh.
3. Izinkan *Install from unknown sources / Sumber tidak dikenal* jika diminta.
4. Selesai! Buka **Nusantara TV** dan pilih saluran yang ingin ditonton.

## Fitur Utama
- **170+ Saluran TV Indonesia Gratis**: Daftar saluran bawaan siap pakai saat offline + sinkronisasi otomatis ke playlist publik terbaru (`iptv-org/iptv`).
- **Pemutar Live HLS Berbasis Media3 (ExoPlayer)**:
  - Dukungan header HTTP per saluran (`User-Agent` & `Referer`).
  - Mendukung siaran `https://` maupun `http://` (TV daerah).
  - Mode **Layar Penuh (Landscape)** otomatis dan imersif.
  - Mode **Picture-in-Picture (PiP)** untuk Android 8.0+ (API 26+).
  - Pilihan rasio layar: **Normal**, **Penuh**, dan **Zoom**.
  - Tombol **Mute**, **Muat Ulang**, **Sebelumnya / Berikutnya**, serta panel **Ganti Saluran Cepat** tanpa keluar dari pemutar.
- **Navigasi & Manajemen Saluran**:
  - Pencarian cepat & filter kategori (`Semua`, `Favorit`, `Nasional`, `Berita`, `Bisnis`, `Hiburan`, `Olahraga`, `Religi`, `Pendidikan`, `Daerah`).
  - Tampilan **Grid** dan **Daftar (List)**.
  - **Favorit** & **Baru Ditonton** (tersimpan lokal di perangkat).
  - Tambah **Playlist M3U kustom** maupun **saluran manual**.
  - Opsi sembunyikan saluran *Geo-blocked* (berguna saat berada di luar Indonesia).
- **Tema Gelap Modern & Ramah Android TV (Leanback)**.

## Cara Build dari Source
1. Clone repositori:
   ```bash
   git clone https://github.com/tradersgemini6/NusantaraTV.git
   cd NusantaraTV
   ```
2. Buka di Android Studio, **atau** build melalui terminal:
   ```bash
   gradle assembleDebug
   ```
3. File APK hasil build berada di:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```
4. Pasang ke perangkat Android via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

## Catatan Hukum
Aplikasi ini hanyalah pemutar media / playlist M3U untuk tautan siaran publik gratis yang tersedia di internet dan tidak menyimpan atau menayangkan ulang konten video di server sendiri. Ketersediaan masing-masing saluran bergantung pada server penyiar asli dan lokasi geografis pengguna.
