# SPGATM Android

Aplikasi Android hibrid dengan UI bergaya native untuk akses mudah alih kepada Sistem Penyata Gaji Angkatan Tentera Malaysia (SPGATM).

## Skop projek

Rujuk [Dokumen Skop Projek](docs/PROJECT-SCOPE.md) untuk aliran pengguna, modul, prinsip keselamatan, fasa pembangunan dan perkara yang belum disahkan.

## Seni bina

- **UI aplikasi:** React + Vite, reka bentuk mobile-first.
- **Runtime Android:** Capacitor 7.
- **Portal rasmi:** `https://spgatm.ugat.mil.my/`.
- **Pengesahan:** Kekal dikendalikan oleh portal rasmi; aplikasi tidak menyimpan kata laluan.
- **Portal asal:** ASP.NET Web Forms dengan server-side state/postback. Jangan bina semula request berdasarkan HTML statik atau pintas pengesahan.

Scaffold semasa menggunakan Capacitor Browser untuk membuka portal. Perkongsian sesi, navigasi dan muat turun PDF perlu diuji pada Android sebelum kaedah integrasi ini dianggap muktamad.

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

## Keselamatan dan penerbitan

1. Dapatkan kebenaran organisasi untuk menggunakan nama/identiti SPGATM dan mengakses portal rasmi.
2. Patuhi dasar keselamatan ICT dan pengedaran aplikasi ATM/UGAT.
3. Jangan simpan kata laluan, nombor pengenalan, nombor tentera, data gaji, bank atau cukai dalam aplikasi/log.
4. Jangan pintas SSL atau menerima sijil yang tidak sah.
5. Jangan hardcode data contoh daripada HTML portal.
6. Sahkan logo, pautan bantuan, dasar privasi dan keperluan accessibility dengan pemilik sistem.

## Identiti visual

UI menggunakan gaya Military Premium, tema hijau tentera + emas dan navigasi bawah (Utama, Perkhidmatan, Akaun). Logo ATM dirujuk daripada aset portal rasmi `https://spgatm.ugat.mil.my/Public/images/Logo-ATM.png`; ketersediaan aset dan kebenaran penggunaan perlu disahkan sebelum penerbitan.

## Status

Draf awal: scaffold React + Capacitor dan dokumen skop tersedia. Integrasi portal, ujian Android sebenar, pengendalian PDF, semakan keselamatan dan kelulusan pemilik sistem masih diperlukan.
