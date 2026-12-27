# BayScope (`bay-scope`)

OBD-II arıza kodlarını çözün ve bujileri, kayışları ve motor kaçaklarını yan yana inceleyin.

## Genel Bakış
BayScope, DIY mekanikerler ve atölye profesyonelleri için tasarlanmış gelişmiş çevrimdışı otomotiv tanılama komuta güvertesidir. Güçlü bir çevrimdışı SAE J2012 P/B/C/U arıza kod çözücüsünü dondurulmuş çerçeve (freeze-frame) tutarlılık hesaplamaları ve interaktif motor bölmesi aşınma atlası ile birleştirir.

## Temel Özellikler
- **Çevrimdışı SAE J2012 Çözücü**: Aktif internet bağlantısı gerektirmeden önem puanı ve kök neden olasılık sıralaması ile anında P/B/C/U arıza kodu sorgulama.
- **Dondurulmuş Çerçeve Tutarlılık Hesaplayıcısı**: Gizli vakum kaçaklarını veya arızalı termostatları tespit etmek için STFT/LTFT yakıt trimlerini, soğutma sıvısı ısınma eğimlerini ve şarj voltajlarını değerlendirir.
- **İnteraktif Motor Atlası**: Buji izolatör birikintileri, V kayışı çatlaması ve renkli sıvı kaçağı tespiti için görsel karşılaştırmalı kılavuz.
- **Oturum Günlüğü ve Teslim**: Tanılama oturumlarını kaydedin ve temiz düz metin veya CSV tamirci teslim notları dışarı aktarın.
- **Pro Gemini 2.5 Flash Triyajı (Pro Seviye)**: Arıza kodlarını buji ve sıvı durumuyla ilişkilendiren çok modlu yapay zeka motor bölmesi fotoğraf analizi.
- **Çoklu Cihaz Garaj Senkronizasyonu**: Firebase Auth (Google Sign-In) ve Cloud Firestore aracılığıyla güvenli araç filosu yedeklemesi.
- **Markalı Tamirci Raporları**: Canlı OBD telemetrisini açıklamalı motor bölmesi inceleme fotoğraflarıyla birleştiren kapsamlı PDF raporları oluşturun.

## Mimari ve Teknoloji Yığını
- **Arayüz**: Jetpack Compose, Material 3, Barlow Condensed & JetBrains Mono tipografi, uçtan uca (edge-to-edge) desteği.
- **Mimari**: Temiz MVVM, Kotlin Coroutines & Flow, yerel Room veritabanı, DataStore tercihleri.
- **İkili Varyantlar**: `foss` (%100 açık kaynak, sıfır izleyici/tescilli ikili dosya) ve `play` (Google Play Billing v8, Firebase Auth, Gemini AI).

## Gizlilik Politikası
[BayScope Gizlilik Politikası](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## Derleme Talimatları
```bash
# FOSS debug APK derle
./gradlew :app:assembleFossDebug

# Birim ve enstrümantal testleri çalıştır
./gradlew :app:testFossDebugUnitTest
```

## Lisans
Apache-2.0 © 2026 Northfield Software LTD.
