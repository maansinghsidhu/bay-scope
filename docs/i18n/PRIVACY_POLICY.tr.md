# BayScope Gizlilik Politikası

**Yürürlük Tarihi:** Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Adres:** 89 Queens Head Road, Birmingham, Birleşik Krallık  
**İletişim:** maanindersinghsidhu@gmail.com  
**Paket Kimliği:** `com.northfield.bayscope`

## 1. Çevrimdışı Öncelikli Tasarım ve Yerel Veri Depolama
BayScope varsayılan olarak çevrimdışı çalışır. SAE J2012 arıza kodu çözme, dondurulmuş çerçeve tutarlılık hesaplamaları ve görsel motor aşınma atlası, hiçbir tanılama girdisini herhangi bir sunucuya iletmeden tamamen cihazınızda çalışır. Araç profilleri, tanılama oturumları ve görsel motor incelemeleri Android Room ve Jetpack DataStore kullanılarak cihazınızda yerel olarak saklanır.

## 2. İsteğe Bağlı Yapay Zeka Motor Triyajı (Pro Seviye)
Bir motor bölmesi görüntüsü yakalamayı veya seçmeyi açıkça seçip **YSA Motor Triyajını Çalıştır** düğmesine dokunduğunuzda, seçilen fotoğraf, girilen OBD-II kodu, dondurulmuş çerçeve özeti ve isteğe bağlı gözlem notları, yalnızca tanı inceleme önerileri üretmek amacıyla TLS üzerinden Firebase AI Logic (`gemini-2.5-flash`) hizmetine gönderilir. Kamera ve galeri izinleri yalnızca Kamera veya Galeriye dokunduğunuzda istenir ve görseller asla satılmaz veya BayScope tarafından reklam amacıyla kullanılmaz.

## 3. İsteğe Bağlı Çoklu Cihaz Garaj Senkronizasyonu (Pro Seviye)
Google ile oturum açmak (Android Credential Manager aracılığıyla) ve Cloud Firestore Garaj Senkronizasyonunu etkinleştirmek kesinlikle isteğe bağlıdır. `bay-scope-22qfd` kiracısına oturum açmayı ve Bulut Senkronizasyonunu tetiklemeyi seçerseniz; e-posta adresiniz, kullanıcı UID'niz, araç profilleriniz ve kaydedilmiş tanılama oturumlarınız, atölye günlüğünüze birden fazla cihazdan erişebilmeniz için kimliği doğrulanmış hesap yolunuz altında kiracı izolasyonlu bir Cloud Firestore veritabanında (`bay-scope`) saklanır. İstediğiniz zaman oturumu kapatabilir ve BayScope'u çevrimdışı kullanmaya devam edebilirsiniz.

## 4. Google Play Faturalandırma ve Abonelikler
Pro abonelikler ve ömür boyu yükseltmeler (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) yalnızca Google Play Faturalandırma tarafından işlenir. Northfield Software LTD, ödeme kartı veya banka hesabı detaylarınızı asla toplamaz veya saklamaz.

## 5. Dışa Aktarımlar, Yedeklemeler ve Veri Silme
Düz metin tamirci notları, CSV günlükleri, tamirci teslim PDF raporları ve JSON garaj yedeklemeleri yalnızca bir dışa aktarım başlattığınızda cihazda oluşturulur. Kaydedilmiş oturumları, incelemeleri veya yerel uygulama verilerini uygulama içinden veya Android sistem ayarlarından istediğiniz zaman silebilir veya bulutta senkronize edilmiş kayıtların silinmesini maanindersinghsidhu@gmail.com adresine e-posta göndererek talep edebilirsiniz.

## 6. Çocukların Gizliliği ve Politika Güncellemeleri
BayScope, 13 yaşın altındaki çocuklara yönelik olmayan bir otomotiv atölyesi aracıdır. Bu politikanın güncellemeleri `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope` adresinde yayınlanır.
