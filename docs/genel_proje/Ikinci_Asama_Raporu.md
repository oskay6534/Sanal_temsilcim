# Sanal Temsilcim ikinci aşama raporu

Masaüstündeki mevcut Spring Boot projesi üzerinden ilerlenmiştir. REST yolları ve ortak 52 tablonun yapısı korunmuştur. Eski proje arşivi bu aşamada kaynak incelemesi için okunmuştur.

## Analiz formu ile karşılaştırma

| Analiz gereksinimi | Bu aşamada gözden geçirilen akış ve sonucu |
| --- | --- |
| Üye ve grup yöneticisi rolleri, kişisel verinin ayrılması | Academic kayıt, aktivasyon, BCrypt/JWT ve ders erişimi çalışıyor. Yönetici rol değişimi, eski oturumu iptal etme ve akademisyenin kendi ofisini güncellemesi eklendi. |
| Anonim ve normal soru, benzerlik, ders içi cevap | Hem normal hem anonim POST, benzerlik gözlemi ve 409, resmî yanıt ve soru durumu gösterildi. Soru View’ında net oy ve cevap sayısının birbirini çoğaltması giderildi. |
| Duyuru, belge paylaşımı, zamanlanmış cevap anahtarı, anlık bildirim | Ders sahibinin duyurusu ve öğrenciye özel STOMP, belge yükleme/onay/indirme, anahtarın vade öncesi ve sonrası erişimi canlı kontrol edildi. Kategori varsayılanı sayısal sabit yerine türün katalog adına dayanır. |
| Anket, talep ve ekip çalışması | Oy, kapanış, tekrar oy, State geçişleri ve kontenjan doğrulandı. Oy/kapatma, durum geçişi ve ekip değişimlerinin yazma yoluna satır kilidi eklendi. |
| Akademik katalog, dönem, ders oda/akademisyen çakışması, iptal ve telafi | Controller’dan katalog kuralları CatalogService’e, zamanlama denetimleri CourseTimePolicy’ye taşındı. Kayıt, kontenjan, çakışma, Yapılacak, erteleme, iptal ve geçmiş gösterildi. |
| Rol ve grup bazlı teknik gösterim | Dört ayrı rehber gerçek HTTP isteklerini Java, SQL ve UML ile eşliyor. Örnek verideki roller ve grup/şube ilişkileri ortak. |

## Korunan sözleşmeler ve teknik kararlar

- AccountResponse, temel CatalogResponse ve Capacity rolleri/kolonları sabit olan cevapları record’a dönüştürüyor. Mevcut camelCase veya snake_case anahtarları korunuyor. Dinamik JDBC sorgu sonuçlarında Map kullanımı devam ediyor.
- Rol değişikliği için yeni admin ucu eski profilleri tarihsel yabancı anahtarlar için saklar. Güncel profil ve rapor sayımı yürürlükteki role bakar. Etkin ders, kayıt veya danışman bağlantıları varsa rol değişikliği 409 döndürür. Başarılı geçiş yeni rol, gerekirse yeni profil, oturum iptali ve denetim kaydını bir transaction’da işler.
- Kullanıcıların rol ve profil değişikliklerinde mevcut JWT’yi denetleyen SQL sözleşmesi korunur. Tutarlı ders erişimi için AcademicAccess güncel role de bakar.
- Interaction yazma sorgularında yeni satır kilidi metotları kullanılır. Kaldırılan veya eklenen PostgreSQL tablosu yoktur. Communication görünümünün düzeltilmiş tanımı kurulum SQL’ine işlendi. Önceden kurulu veritabanında yalnızca görünüm sayımı düzeltmesini almak için [Communication SQL belgesindeki](../gorev1_communication/Veritabani_Dokumantasyonu.md) `CREATE OR REPLACE VIEW vw_ders_soru_ozeti` komutu pgAdmin’de tek başına uygulanabilir.

## Doğrulama

- Maven `-DskipTests package` ile çalıştırılabilir JAR üretildi. 143 ana Java dosyası ve 10 mevcut test kaynağı derlendi.
- İzole PGlite/PostgreSQL ortamında tek Spring Boot uygulaması pgJDBC ile açıldı. Kurulum 52 tablo oluşturdu, örnek veri iki kez işlendi.
- 91 HTTP isteği ve üç STOMP kontrolü başarılı oldu. Dört sunum akışında olumsuz HTTP durumları, vade öncesi ve sonrası belge erişimi, rol değişimi sonrası JWT reddi ve hem Yapılacak hem İptal Edildi bildirimleri doğrulandı.
- Dört pgAdmin sorgu dosyasındaki 46 SQL ifadesi ve bir oy/iki cevap regresyonu izole motor üzerinde çalıştırıldı.
- Beş koleksiyon Postman v2.1 JSON Schema ile doğrulandı. Aynı HTTP davranışları REST üzerinden çalıştırıldı. Postman uygulamasındaki GUI import ve Swagger ekranında elle tıklama bu oturumda doğrulanmadı.
- 28 SVG üretim çıktısı XML olarak açıldı. Yeni ve etkilenen UML kaynakları ilgili Java sınıflarıyla eşleştirildi.
- Yerel Windows PostgreSQL 14 istemcisi sistem DLL konum hatasıyla açılmadı. Yerel pgAdmin, birden çok fiziksel veritabanı bağlantısıyla eşzamanlı yarış ve dış SMTP/FCM teslimi doğrulama dışında kaldı.
- Mevcut yedi Strategy, Chain, State, Builder ve servis test sınıfındaki 80 test geçti. Bu kapsam mevcut testlerden seçildi; yeni otomatik test altyapısı eklenmedi.

## Teslim içeriği

Dört görev için Proje_Anlatimi, Sinif_ve_Metotlar, Veritabani_Dokumantasyonu, Canli_SQL_Sorgulari, Postman_Canli_Sunum_Rehberi, Sunum_Senaryosu ve Hoca_Sorulari_ve_Cevaplari dosyaları ilgili klasörlerde bulunur. [Postman kullanım rehberi](../../postman/Postman_Kullanim_Rehberi.md) ortak ve ayrı koleksiyonları, rol ortamını, dinamik ID’leri ve kişisel STOMP bağlantısını gösterir.
