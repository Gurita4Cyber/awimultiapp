# AwiMultiApp

📱 **Multi akun tanpa iklan** — clone aplikasi versi web dengan ruang login terpisah, dalam satu aplikasi Android ringan.

*by Mang Awi AI*

## Fitur

- **Clone Saya** — grid kartu clone. Ketuk untuk membuka, tekan lama untuk menghapus.
- **Tambah Clone** — pilihan siap pakai: Facebook, Instagram, TikTok, WhatsApp Web, Gmail, X/Twitter, Telegram Web, YouTube, Tokopedia, Shopee, plus clone custom (nama + alamat web bebas).
- **Login terpisah per duplikat** — aplikasi yang sama boleh ditambah berkali-kali ("Facebook", "Facebook 2", ...). Tiap duplikat berjalan di proses Android sendiri dengan folder cookie/data sendiri, jadi bisa login akun yang berbeda-beda. Maksimal 8 clone duplikat terisolasi (butuh Android 9+; di Android lebih lama duplikat berbagi sesi).
- **Aplikasi Terpasang** — daftar aplikasi di HP lengkap dengan ikon, ketuk untuk membuka, plus panduan dual-account aplikasi native.
- **Tanpa iklan, tanpa tracker.** Ukuran APK di bawah 1 MB.

## Batasan (jujur-jujuran)

- AwiMultiApp meng-clone **versi web** aplikasi, bukan aplikasi native-nya. Pengalaman pakainya mengikuti situs mobile masing-masing layanan.
- Sebagian layanan (mis. Google) kadang menolak login di dalam WebView. Di layar clone ada tombol **Browser** untuk membuka alamat yang sama di browser HP sebagai jalan keluar (sesi browser terpisah dari sesi clone).
- Untuk dua akun di aplikasi native (mis. dua WhatsApp), cara resmi dan paling stabil adalah fitur bawaan HP: Aplikasi Ganda (Xiaomi), Dual Messenger (Samsung), Clone Apps (Oppo/Realme/Vivo), atau Profil Kerja (Work Profile) lewat aplikasi seperti Shelter.

## Cara pasang

1. Download `AwiMultiApp-v1.0.apk` dari halaman Releases.
2. Buka file-nya di HP Android, izinkan "Pasang dari sumber tidak dikenal" bila diminta.
3. Buka AwiMultiApp → ketuk **＋ Tambah** → pilih aplikasi → login seperti biasa.
4. Mau akun kedua? Tambahkan aplikasi yang sama sekali lagi, clone barunya punya ruang login sendiri.

## Build dari source

Butuh JDK 17 + Android SDK (platform 34, build-tools 34.0.0) + Kotlin compiler.

```bash
./build.sh
```

Script membangun APK release yang ditandatangani dengan keystore lokal (`awimultiapp-release.jks`, tidak ikut di repo). Alternatif: buka folder ini di Android Studio (Gradle) lalu Build APK.

- Package: `id.mangawi.awimultiapp`
- minSdk 24 (Android 7.0), targetSdk 34
- Bahasa antarmuka: Indonesia

## Lisensi

Kode original buatan Mang Awi AI. Bebas dipakai untuk keperluan pribadi.
