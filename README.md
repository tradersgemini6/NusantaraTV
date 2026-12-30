# Nusantara TV — Aplikasi Android TV Indonesia Gratis

[![Download APK v1.1.0](https://img.shields.io/badge/Download-APK%20v1.1.0-E50914?style=for-the-badge&logo=android&logoColor=white)](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.1.0-debug.apk)

Aplikasi Android modern (Kotlin + Jetpack Compose + Media3 ExoPlayer) untuk menonton siaran TV Indonesia gratis dengan **daftar saluran terverifikasi gambar + suara (`ffprobe`)**, dukungan **multi-server failover otomatis**, dan akses cepat ke portal siaran resmi gratis.

## Download & Instalasi Cepat (HP Android / Android TV)
- **Terbaru (v1.1.0 — Perbaikan TV Nasional & Audio/Video)**: **[NusantaraTV-v1.1.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.1.0-debug.apk)**
- Versi sebelumnya (v1.0.0): [NusantaraTV-v1.0.0-debug.apk](https://github.com/tradersgemini6/NusantaraTV/raw/main/releases/NusantaraTV-v1.0.0-debug.apk)

1. Unduh file APK di atas langsung dari browser HP Android.
2. Buka file APK yang sudah diunduh dan izinkan *Install from unknown sources / Sumber tidak dikenal* jika diminta.
3. Selesai! Buka **Nusantara TV** dan langsung tonton.

## Yang Baru di v1.1.0
- **97 saluran terverifikasi gambar + suara (`H.264` + `AAC`)**: Menghapus 80+ tautan mati/error (termasuk IP `202.150.172.59` & URL expired) dari `iptv-org` yang sebelumnya membuat banyak TV nasional gagal tayang.
- **TV Nasional Aktif**: TVRI Nasional, TVRI Sport HD, TVRI World, SCTV, Indosiar, Moji TV, Metro TV, tvOne, Kompas TV, iNews, BTV, BN Channel, MDTV, Nusantara TV, Garuda TV, Magna Channel, DAAI TV, Jawa Pos TV, plus 30+ TVRI daerah & saluran lokal/religi.
- **Pemutar Lebih Stabil**:
  - Dukungan penuh header `Origin`, `Referer`, `User-Agent` (termasuk `#EXTVLCOPT`, `#KODIPROP`, `#EXTHTTP`).
  - Persiapan HLS aman (`setAllowChunklessPreparation(false)`) dan `LiveConfiguration` untuk mencegah layar hitam atau suara hilang.
  - **Failover Otomatis & Fallback HTTP/1.1**: Otomatis berpindah ke koneksi HTTP/1.1 dan **server cadangan (`#EXTBACKUP`)** bila server utama gagal atau buffering >12 detik.
  - Tombol **Ganti Server (`S1/S2`)** dan indikator status **`V+A`** langsung di pemutar.
- **Playlist Preset**:
  - `Nusantara TV Terverifikasi (V+A)` (default — `playlist/id_verified.m3u`)
  - `IPTV Indonesia (Tes Harian Depok)` (`yositapjani/iptv-indonesia`)
  - `IPTV-Org Indonesia (Semua Publik)`
- **Portal Web Resmi Gratis**: Akses 1 ketukan ke web resmi gratis untuk jaringan yang membatasi stream langsung via token/geo (RCTI/MNCTV/GTV via RCTI+, Trans TV, Trans7, CNN Indonesia, CNBC Indonesia, ANTV, RTV, BeritaSatu).

## Cara Build dari Source
```bash
git clone https://github.com/tradersgemini6/NusantaraTV.git
cd NusantaraTV
gradle assembleDebug
```
Hasil APK berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan Hukum
Aplikasi ini hanyalah pemutar media / playlist M3U untuk tautan siaran publik gratis yang tersedia di internet dan tidak menyimpan atau menayangkan ulang konten video di server sendiri. Ketersediaan saluran dapat berubah sewaktu-waktu tergantung server penyiar asli dan wilayah geografis pengguna.
