# SPGATM Android

Projek utama Android kini dibangunkan sebagai **aplikasi native Kotlin + Jetpack Compose**. Prototaip React + Capacitor terdahulu dikekalkan dalam branch asal sebagai rujukan dan tidak menjadi runtime aplikasi native ini.

## Projek Android native

Buka folder [`native-android/`](native-android/) menggunakan Android Studio.

- Kotlin + Jetpack Compose + Material 3
- Reka bentuk Military Premium: hijau tentera, aksen emas
- Navigasi bawah: Utama, Perkhidmatan, Akaun
- Android WebView untuk portal rasmi `https://spgatm.ugat.mil.my/`
- Pengesahan dan data pengguna kekal dikendalikan portal rasmi

Rujuk [native-android/README.md](native-android/README.md) untuk setup, binaan dan senarai ujian.

## Keselamatan

- HTTPS sahaja; sijil TLS yang gagal disahkan akan ditolak.
- Tiada pintasan SSL.
- Aplikasi tidak menyimpan kata laluan, nombor pengenalan, nombor tentera atau maklumat kewangan.
- Jangan hardcode data peribadi daripada portal.
- Kebenaran rasmi UGAT/ATM dan semakan keselamatan perlu diperoleh sebelum pengedaran.

## Status

Kod asas native telah ditambah. Login sebenar, kesinambungan sesi, muat turun PDF, pautan luar, ujian peranti dan binaan APK masih perlu disahkan dalam Android Studio/peranti sebenar.
