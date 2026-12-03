# Skop Projek — Aplikasi Android SPGATM

## 1. Matlamat

Membangunkan aplikasi Android hibrid dengan pengalaman UI bergaya native untuk memudahkan anggota mengakses Sistem Penyata Gaji Angkatan Tentera Malaysia (SPGATM). Sistem rasmi di `https://spgatm.ugat.mil.my/` kekal sebagai sumber pengesahan, sesi pengguna dan data.

Dokumen ini ialah draf keperluan berdasarkan penerangan pengguna dan HTML portal yang dikongsi. Ia bukan pengesahan teknikal daripada UGAT dan bukan bukti bahawa semua fungsi portal boleh diintegrasikan melalui API.

## 2. Platform dan teknologi

- Platform sasaran: Android.
- Pendekatan: Hybrid.
- UI aplikasi: React + Vite, mobile-first, Bahasa Melayu.
- Runtime native: Capacitor 7.
- Portal: HTTPS, SPGATM rasmi.
- Repo kerja: `3w4n-c0der/SPGATM`.
- Branch pembangunan: `feature/native-android-ui`.

## 3. Aliran dan modul yang dikenal pasti

### 3.1 Log masuk

1. Pengguna membuka aplikasi dan memilih Log Masuk.
2. Portal meminta Nama Pengguna.
3. Portal memaparkan Gambar Keselamatan dan Frasa Keselamatan.
4. Pengguna mengesahkan sama ada gambar dan frasa itu miliknya melalui pilihan Tidak atau Ya.
5. Jika disahkan, portal memaparkan medan Kata Laluan.
6. Pengguna memasukkan kata laluan dan menekan Log Masuk.
7. Pengesahan dan pembentukan sesi dilakukan oleh portal rasmi.

**Keputusan reka bentuk:** Jangan bina sistem pengesahan alternatif, jangan simpan kata laluan, dan jangan salin data contoh daripada HTML ke dalam aplikasi.

### 3.2 Lupa Nama Pengguna

Portal menyediakan dialog yang meminta Nombor Tentera dan Nombor Kad Pengenalan. Kaedah penghantaran dan hasil sebenar perlu diuji dengan portal rasmi sebelum dipersembahkan sebagai fungsi yang disokong dalam aplikasi.

### 3.3 Lupa Kata Laluan

1. Pengguna membuka pilihan Lupa Kata Laluan.
2. Dialog meminta alamat emel berdaftar.
3. Pengguna menekan Hantar.

HTML respons yang dikongsi memaparkan ralat **“Input string was not in a correct format.”** Oleh itu, kejayaan reset kata laluan atau penghantaran emel belum disahkan. Aplikasi tidak boleh memaparkan mesej berjaya melainkan portal benar-benar mengesahkannya.

### 3.4 Dashboard

Menu yang dikenal pasti selepas log masuk:
- Paparan Utama / Dashboard.
- Penyata Gaji.
- Borang EC.
- Menu profil pengguna: Tukar Maklumat dan Log Keluar.

Pada paparan mudah alih, navigasi portal menggunakan butang hamburger.

### 3.5 Penyata Gaji

Keperluan yang diterangkan:
- Paparan penyata gaji mengikut bulan/tahun yang tersedia.
- Navigasi ke rekod terdahulu/berikutnya menggunakan anak panah.
- Paparan butiran perkhidmatan, pendapatan, potongan, gaji bersih dan maklumat bank seperti yang dibekalkan oleh portal.
- Pilihan Muat Turun Penyata Gaji dalam format PDF.

Butiran sebenar, ketersediaan rekod, tingkah laku muat turun dan penghantaran emel perlu disahkan melalui ujian portal. Semua data peribadi/pendapatan dalam HTML contoh dianggap data ujian dan tidak boleh digunakan dalam aplikasi.

### 3.6 Borang EC

Keperluan yang diterangkan:
- Paparan Penyata Pendapatan individu mengikut tahun yang tersedia.
- Navigasi tahun terdahulu/berikutnya.
- Bahagian Borang EC yang dipaparkan oleh portal, termasuk butiran pekerja, pendapatan dan manfaat, potongan, caruman LTAT/insurans kelompok serta elaun/perkuisit/manfaat yang dikecualikan cukai.
- Pilihan Muat Turun PDF.

Kandungan sebenar, ketersediaan tahun dan tingkah laku muat turun perlu disahkan melalui ujian portal. Jangan simpan atau hardcode maklumat cukai dan pekerjaan daripada HTML contoh.

### 3.7 Tukar Maklumat Akaun

Halaman Pertukaran Maklumat Akaun menunjukkan empat pilihan:
- Kata Laluan.
- Emel.
- Gambar & Frasa Keselamatan.
- Soalan Keselamatan.

Menurut penerangan pengguna, keempat-empat fungsi tersebut tidak berfungsi pada portal ketika diperiksa. Dalam draf aplikasi, pilihan ini perlu ditandakan sebagai **Belum disokong / Fungsi portal tidak beroperasi** dan tidak boleh mendakwa perubahan telah disimpan. Fungsi hanya boleh diaktifkan selepas disahkan berfungsi dengan pemilik sistem.

### 3.8 Log Keluar

Log Keluar tersedia melalui menu profil portal. Pengesahan bahawa sesi telah tamat perlu dibuat berdasarkan respons portal, bukan sekadar menutup paparan aplikasi.

## 4. Prinsip seni bina

Portal menggunakan ASP.NET Web Forms, termasuk hidden state seperti `__VIEWSTATE`, `__EVENTVALIDATION` dan mekanisme postback. Oleh itu:

- Jangan cuba membina semula request Web Forms secara manual berdasarkan HTML statik.
- Jangan anggap URL halaman boleh dipanggil terus tanpa sesi dan state yang betul.
- Kekalkan pengesahan, kawalan akses dan data di pelayan rasmi.
- Jangan memintas SSL, menerima sijil tidak sah atau menggunakan `ignoreSslErrors`.
- Jangan menyimpan kata laluan, nombor kad pengenalan, nombor tentera, data gaji, maklumat bank atau data cukai dalam log aplikasi.
- Uji perkongsian/persistensi sesi, navigasi kembali ke aplikasi, muat turun PDF dan pembukaan dokumen pada Android sebenar.

**Perkara teknikal yang masih perlu diputuskan:** scaffold semasa menggunakan Capacitor Browser untuk membuka portal. Browser ini mungkin menggunakan konteks sesi berasingan daripada WebView aplikasi. Sebelum memilih integrasi akhir, perlu diuji sama ada sesi portal, postback, muat turun PDF dan pautan emel berfungsi dengan konsisten. Jika perlu WebView khusus, ia mesti dibina dengan kawalan keselamatan dan kebenaran pemilik sistem.

## 5. Cadangan fasa pembangunan

### Fasa 1 — Scaffold dan reka bentuk
- Lengkapkan UI utama native-style.
- Sediakan navigasi, identiti visual dan keadaan loading/ralat.
- Sediakan dokumentasi setup dan keselamatan.
- Pastikan projek web boleh dibina.

### Fasa 2 — Integrasi portal
- Pilih kaedah paparan portal yang mengekalkan sesi dengan selamat.
- Uji log masuk dua peringkat dan logout.
- Uji dashboard, Penyata Gaji dan Borang EC.
- Uji PDF, pautan luaran dan back navigation.

### Fasa 3 — Ujian Android
- Jana projek Android Capacitor.
- Uji pada emulator dan peranti sebenar.
- Uji rangkaian lemah/terputus, sesi tamat, ralat pelayan dan orientasi skrin.
- Semak accessibility, saiz teks dan paparan telefon/tablet.

### Fasa 4 — Semakan dan penerbitan
- Dapatkan kebenaran pemilik sistem UGAT untuk penggunaan nama, logo dan integrasi portal.
- Semak dasar keselamatan ICT, privasi dan pengedaran aplikasi ATM/UGAT.
- Lengkapkan metadata, ikon, dasar privasi dan ujian penerimaan.
- Bina APK/AAB release hanya selepas kelulusan dan ujian.

## 6. Kriteria penerimaan awal

- Aplikasi boleh dibina menggunakan arahan dalam README.
- UI utama boleh digunakan pada skrin telefon.
- Portal rasmi dibuka melalui HTTPS.
- Aplikasi tidak meminta atau menyimpan kata laluan secara tersendiri.
- Tiada data contoh peribadi/gaji/cukai daripada HTML dikodkan ke dalam aplikasi.
- Fungsi yang belum beroperasi dilabel dengan jelas dan tidak memaparkan kejayaan palsu.
- Sesi, navigasi portal dan muat turun PDF telah diuji pada Android sebelum dianggap siap.

## 7. Risiko dan perkara belum disahkan

1. Tiada API rasmi didedahkan dalam bahan yang dikongsi; integrasi bergantung kepada portal web semasa.
2. HTML sahaja tidak membuktikan semua operasi pelayan berjaya.
3. Fungsi Lupa Kata Laluan menunjukkan ralat dalam respons yang dikongsi.
4. Empat fungsi Tukar Maklumat dilaporkan tidak berfungsi.
5. Tingkah laku sesi dan PDF pada Android belum diuji.
6. Kebenaran UGAT/ATM untuk aplikasi pihak ketiga atau aplikasi pendamping perlu diperoleh sebelum penerbitan.

## 8. Status draf

**Status:** Draf skop dan keperluan awal.

**Belum siap:** Integrasi portal yang disahkan, ujian Android, ujian muat turun PDF, semakan keselamatan/privasi, kelulusan pemilik sistem dan binaan release.


## 9. Identiti visual dan navigasi aplikasi

Pilihan reka bentuk yang dipersetujui:
- Gaya: **Military Premium**.
- Tema: **Hijau tentera + emas**.
- Navigasi: **Bottom navigation**.
- Penggunaan logo: logo ATM rasmi dirujuk daripada aset portal `https://spgatm.ugat.mil.my/Public/images/Logo-ATM.png` yang disenaraikan dalam HTML portal yang dikongsi. Paparan menyediakan fallback ringkas jika aset tidak dapat dimuatkan.

Prinsip UI:
- Reka bentuk mobile-first dengan kad perkhidmatan, ruang putih yang selesa dan tipografi jelas.
- Warna hijau gelap untuk identiti utama, emas sebagai aksen dan latar neutral untuk kandungan.
- Navigasi bawah untuk Utama, Perkhidmatan dan Akaun.
- Tiada data pengguna atau butiran gaji contoh dipaparkan sebagai kandungan sebenar.
- Aksi Penyata Gaji, Borang EC dan pengurusan akaun membuka portal rasmi; aliran mendalam dan perkongsian sesi masih perlu diuji.

**Nota aset logo:** UI menggunakan URL aset logo rasmi daripada portal. Ketersediaan aset melalui rangkaian peranti dan kebenaran penggunaan identiti ATM perlu disahkan sebelum penerbitan produksi.
