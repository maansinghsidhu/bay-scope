# Kebijakan Privasi BayScope

**Tanggal Efektif:** Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat:** 89 Queens Head Road, Birmingham, United Kingdom  
**Kontak:** maanindersinghsidhu@gmail.com  
**ID Paket:** `com.northfield.bayscope`

## 1. Desain Offline-First & Penyimpanan Data Lokal
BayScope beroperasi secara offline secara default. Dekode kode kerusakan SAE J2012, perhitungan plausibilitas freeze-frame, dan atlas keausan visual ruang mesin berjalan sepenuhnya di perangkat Anda tanpa mengirimkan entri diagnostik ke server mana pun. Profil kendaraan, sesi diagnostik, dan inspeksi bay visual disimpan secara lokal di perangkat Anda menggunakan Android Room dan Jetpack DataStore.

## 2. Triage Foto Bay AI Opsional (Tier Pro)
Ketika Anda secara eksplisit memilih untuk mengambil atau memilih gambar ruang mesin dan mengetuk **Jalankan Triage Bay AI**, foto yang dipilih, kode OBD-II yang dimasukkan, ringkasan freeze-frame, dan catatan pengamatan opsional dikirim melalui TLS ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk menghasilkan rekomendasi inspeksi diagnostik. Izin kamera dan pemilihan foto diminta hanya saat Anda mengetuk Kamera atau Galeri, dan gambar tidak dijual atau digunakan oleh BayScope untuk periklanan.

## 3. Sinkronisasi Garasi Multi-Perangkat Opsional (Tier Pro)
Masuk dengan Google (melalui Android Credential Manager) dan mengaktifkan Sinkronisasi Garasi Cloud Firestore adalah opsional. Jika Anda memilih untuk masuk ke tenant `bay-scope-22qfd` dan memicu Cloud Sync, alamat email, UID pengguna, profil kendaraan, dan sesi diagnostik yang disimpan akan disimpan di database Cloud Firestore (`bay-scope`) yang diisolasi tenant di bawah jalur akun terautentikasi Anda sehingga Anda dapat mengakses log garasi di berbagai perangkat. Anda dapat keluar kapan saja dan terus menggunakan BayScope secara offline.

## 4. Google Play Billing & Langganan
Langganan Pro dan peningkatan seumur hidup (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak pernah mengumpulkan atau menyimpan detail kartu pembayaran atau rekening bank Anda.

## 5. Ekspor, Cadangan, & Penghapusan Data
Catatan mekanik teks biasa, log CSV, brief PDF handoff mekanik, dan cadangan garasi JSON dibuat di perangkat hanya saat Anda memulai ekspor. Anda dapat menghapus sesi yang disimpan, inspeksi, atau data aplikasi lokal kapan saja di dalam aplikasi atau melalui pengaturan sistem Android, atau meminta penghapusan catatan Firestore yang disinkronkan di cloud dengan mengirim email ke maanindersinghsidhu@gmail.com.

## 6. Privasi Anak & Pembaruan Kebijakan
BayScope adalah alat bengkel otomotif yang tidak ditujukan untuk anak-anak di bawah usia 13 tahun. Pembaruan untuk kebijakan ini dipublikasikan di `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`.
