# BayScope (`bay-scope`) - Indonesia

Dekode kerusakan OBD-II dan periksa busi, sabuk, serta kebocoran mesin secara berdampingan.

## Ikhtisar
BayScope adalah dek perintah diagnostik otomotif offline-first canggih yang dibangun untuk mekanik DIY dan profesional bengkel. Ini memadukan dekoder kode kerusakan SAE J2012 P/B/C/U offline yang tangguh dengan perhitungan plausibilitas freeze-frame dan atlas keausan ruang mesin interaktif.

## Fitur Utama
- **Dekoder SAE J2012 Offline**: Pencarian kode kerusakan P/B/C/U instan dengan penilaian tingkat keparahan dan peringkat probabilitas penyebab utama tanpa memerlukan koneksi internet aktif.
- **Kalkulator Plausibilitas Freeze-Frame**: Mengevaluasi trim bahan bakar STFT/LTFT, kemiringan pemanasan pendingin, dan tegangan pengisian untuk mendeteksi kebocoran vakum tersembunyi atau termostat yang rusak.
- **Atlas Bay Interaktif**: Panduan perbandingan visual untuk endapan insulator busi, keretakan tulang rusuk sabuk serpentine, dan identifikasi kebocoran cairan berwarna.
- **Pencatatan & Handoff Sesi**: Catat sesi diagnostik dan ekspor catatan handoff mekanik teks biasa atau CSV yang bersih.
- **Triage Gemini 2.5 Flash Pro (Tier Pro)**: Analisis foto ruang mesin AI multimodal yang menghubungkan kode kerusakan dengan kondisi busi dan cairan.
- **Sinkronisasi Garasi Multi-Perangkat**: Cadangan armada kendaraan yang aman melalui Firebase Auth (Google Sign-In) dan Cloud Firestore.
- **Brief Mekanik Bermerek**: Hasilkan laporan PDF komprehensif yang menggabungkan telemetri OBD langsung dengan foto inspeksi ruang mesin beradnotasi.

## Arsitektur & Tech Stack
- **UI**: Jetpack Compose, Material 3, tipografi Barlow Condensed & JetBrains Mono, dukungan edge-to-edge.
- **Arsitektur**: Clean MVVM, Kotlin Coroutines & Flow, database lokal Room, preferensi DataStore.
- **Dual Flavor**: `foss` (100% open-source, nol pelacak/biner berpemilik) dan `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Kebijakan Privasi
[Kebijakan Privasi BayScope](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Petunjuk Build
```bash
# Susun APK debug FOSS
./gradlew :app:assembleFossDebug

# Jalankan unit dan tes terinstrumentasi
./gradlew :app:testFossDebugUnitTest
```

## Lisensi
Apache-2.0 © 2026 Northfield Software LTD.
