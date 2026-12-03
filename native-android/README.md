# SPGATM — Native Android (Kotlin + Jetpack Compose)

Ini ialah projek Android native berasingan daripada prototaip React + Capacitor yang terdahulu.

## Teknologi
- Kotlin
- Jetpack Compose + Material 3
- Android WebView untuk portal rasmi SPGATM
- AndroidX WebKit / Android System WebView

## Buka projek
1. Pasang Android Studio dan JDK 17.
2. Pilih **Open** dan buka folder `native-android`.
3. Benarkan Gradle sync memuat turun Android Gradle Plugin dan dependencies.
4. Jalankan konfigurasi `app` pada emulator atau peranti Android.

## Integrasi portal
Aplikasi menyediakan shell native (Utama, Perkhidmatan, Akaun) dan memaparkan portal di dalam WebView. Pengesahan pengguna, data gaji, Borang EC dan dokumen kekal di bawah kawalan portal rasmi. Tiada kata laluan atau data kewangan disimpan oleh aplikasi.

WebView hanya membenarkan HTTPS ke `spgatm.ugat.mil.my` dan subdomain `ugat.mil.my`. Ralat sijil TLS akan dibatalkan; tiada pintasan SSL.

## Perlu diuji sebelum digunakan
- Login sebenar dan pengesahan imej/frasa keselamatan
- Kekekalan sesi selepas navigasi
- Muat turun dan paparan PDF
- Pautan luar, muat naik fail dan papan kekunci
- Back navigation, rotation dan pemulihan WebView
- Peranti Android minimum yang disokong
- Ujian keselamatan dan kebenaran rasmi UGAT/ATM

## Batasan prototaip
Fungsi akaun khusus, notifikasi dan tetapan profil belum disambungkan kepada API rasmi. Jangan anggap butang/operasi portal berfungsi tanpa ujian dengan pemilik sistem.
