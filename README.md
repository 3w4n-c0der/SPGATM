# SPGATM Android

Aplikasi Android hibrid untuk akses mudah alih kepada Sistem Penyata Gaji Angkatan Tentera Malaysia (SPGATM).

## Seni bina

- **UI aplikasi:** React + Vite, reka bentuk mobile-first.
- **Runtime Android:** Capacitor 7.
- **Log masuk:** Dibuka melalui portal rasmi `https://spgatm.ugat.mil.my/` menggunakan paparan pelayar selamat Capacitor Browser.
- **Kredensial:** Aplikasi tidak mengutip atau menyimpan nama pengguna/kata laluan. Pengesahan, sesi dan data kekal diurus oleh pelayan rasmi SPGATM.

Portal asal menggunakan ASP.NET Web Forms dan mekanisme postback/server-state. Oleh itu, borang log masuk asal tidak disalin atau digantikan dengan pengesahan buatan sendiri.

## Keperluan

- Node.js 20+
- Android Studio + Android SDK
- JDK yang disokong oleh Android Gradle Plugin yang digunakan oleh Android Studio

## Pratonton web

```bash
npm install
npm run dev
```

## Sediakan projek Android

```bash
npm install
npm run android:add
npm run android:sync
npm run android:open
```

Kemudian jalankan aplikasi pada emulator atau peranti melalui Android Studio.

## Bina web assets

```bash
npm run build
```

## Nota keselamatan dan penerbitan

1. Pastikan organisasi mempunyai kebenaran untuk menerbitkan aplikasi yang menggunakan nama/identiti SPGATM dan mengakses portal rasmi.
2. Semak polisi keselamatan ICT dan pengedaran aplikasi ATM/UGAT sebelum ujian pengguna atau penerbitan.
3. Jangan tambah penyimpanan kata laluan, pemintasan pengesahan, atau scraping data portal.
4. Untuk kegunaan produksi, sahkan logo rasmi, teks, pautan bantuan, dasar privasi dan keperluan aksesibiliti dengan pemilik sistem.
5. Folder projek native `android/` dijana melalui `npm run android:add` dan tidak disimpan dalam repositori pada peringkat scaffold ini.

## Status

Peringkat awal: rangka aplikasi, UI utama dan pautan selamat ke portal rasmi. Ujian build Android dan semakan pemilik sistem masih diperlukan.
