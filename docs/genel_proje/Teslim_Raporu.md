# Sanal Temsilcim teslim raporu

Tek çalıştırılabilir Spring Boot uygulaması, modül paketleri, PostgreSQL kurulum betikleri, mevcut test kaynakları, örnek veriler ve dört görev için Türkçe sunum dosyaları teslim edildi.

## Kaynak ve mimari kararları

- Masaüstü arşivindeki üç kaynak proje kendi çalışma kopyalarında incelendi. Orijinal arşiv ve çıkarılan orijinal kaynaklar değişikliklerin dışında tutuldu.
- A şemasındaki 36 tablo Yapı B’de de bulunuyor. B’nin 43 tablolu şeması anket, talep ve proje ekibi için yedi tablo daha içeriyor. Nihai şema B üzerine kuruldu. Her proje Java 17 belirtiyordu. İki servis Spring Boot 3.5.0, Resource farklı Spring Boot bağımlılıkları kullanıyordu. Birleşik POM ortak 3.5.6 sürümünü kullanır.
- `groupId` iletişim grubunun, `acilanDersId` dönem şubesinin kimliğidir. Üyelik açılan dersteki etkin kayıttan türetilir. Duyurunun tek kaynağı `ders_duyuru` tablosudur. İki modülün duyuru HTTP girişleri aynı servise bağlanır.
- `AccountService` bir saatlik JWT ve sunucu oturumu üretir. Kimlik ve yetki denetimleri ortak `AcademicAccess` ile uygulanır. İstemcinin aktör alanları yetki kaynağı olarak kullanılmaz.
- Yayın görevleri mevcut PostgreSQL işlem kilitlerini kullanır. Duyuru bildiriminin kaydı ile gönderildi işareti aynı transaction’da yazılır. Akademik olaylar kalıcı bir kuyruktan commit sonrası asenkron teslim edilir. Başarısız teslimler tekrar denenir.

## Kaynak çalışmalar ve entegrasyon

| Görev | Mevcut yetenekler | Birleşik uygulamadaki değişiklik |
| --- | --- | --- |
| Görev 1 · Communication | Soru, cevap, benzerlik, duyuru CRUD ve mevcut Strategy/Facade | Yapı B’ye entity eşlemesi, erişim kontrolleri, benzer soru onayı ve zamanlanmış duyuru bildirimi |
| Görev 2 · Resource | Belge onayı ve depolama, cevap anahtarı, bildirim tercihleri, Proxy/Observer/Adapter ve STOMP | Özel STOMP hedefi, JWT sahipliği, dosya kuralları, versiyon ve indirme kaydı, akademik olay teslimi |
| Görev 3 · Interaction | Anket, talep ve proje ekibi. State, Builder ve uygunluk zinciri | JWT göndereni ve sahiplik filtresi, ortak aktif kayıt SQL sözleşmesi |
| Görev 4 · Academic | Yeni modül | Hesap ve rol, profil, fakülte, bölüm, sınıf, danışman, dönem, derslik, ders/şube, program, kayıt, grup, oturum, denetim ve rapor |

## Analiz formu karşılığı

| Gereksinim | Uygulama |
| --- | --- |
| Güvenli giriş, yönetici hesabı, ders ve sınıf tanımları | AccountController, CatalogController, CourseController |
| Öğrenci, akademisyen, yönetici rolleri ve kaynak erişimi | SecurityConfig, JwtService, AcademicAccess, modül uçları |
| Anonim ve normal soru, tekrar eden soru uyarısı, resmi yanıt | QuestionController, QuestionService, TextSimilarityStrategy |
| Duyuru, zamanlanmış mesaj ve anlık bildirim | AnnouncementService, AnnouncementEventListener, InAppNotificationSender |
| Ders materyali ve planlı sınav anahtarı | DocumentController, DocumentService, AnswerKeyProxy |
| Anket oluşturma, seçenek, tek oy ve sonuç | PollController, PollService, PollEligibilityChain |
| Takım ve üye yönetimi | ProjectTeamController, ProjectTeamService, TeamDirector |
| İstek ve şikâyet yaşam döngüsü | StudentRequestService, RequestState uygulamaları |
| Dönem dersi ve haftalık oturumu ayrı yönetme | acilan_ders, ders_programi, ders_oturumu, CourseService |
| Ders iptali, erteleme, durum geçmişi ve anlık bildirim | CourseService, SQL geçmiş tetikleyicisi, AcademicNotificationRelay |
| Yönetim istatistikleri ve denetim | ReportController, vw_ders_kontenjan, denetim_kaydi, giris_gecmisi |

## Tablo sahipliği

Nihai kurulum 52 tablo içerir. Dokuz yeni tablo eklendi. `akademik_sinif`, `sinif_ogrenci`, `ders_grubu`, `ders_kayit_gecmisi`, `ders_oturumu`, `ders_durum_gecmisi`, `kullanici_oturum`, `giris_gecmisi` ve `akademik_bildirim_olayi`.

| Görev | Tablo sayısı | Tablolar |
| --- | ---: | --- |
| Görev 1 · Communication | 8 | `benzer_soru_eslesme`, `cevap`, `cevap_oylama`, `ders_duyuru`, `soru`, `soru_etiket`, `soru_etiket_iliski`, `soru_oylama` |
| Görev 2 · Resource | 13 | `bildirim`, `bildirim_tercih`, `cevap_anahtari`, `cihaz_token`, `ders_iptal_detay`, `dokuman`, `dokuman_indirme_log`, `dokuman_kategori`, `dokuman_raporlama`, `dokuman_versiyon`, `sinav`, `sinav_itiraz_talebi`, `yayin_zamanlama` |
| Görev 3 · Interaction | 7 | `anket`, `anket_oy`, `anket_secenek`, `proje_ekip`, `proje_ekip_uye`, `talep`, `talep_durum_gecmis` |
| Görev 4 · Academic | 23 | `acilan_ders`, `akademik_bildirim_olayi`, `akademik_donem`, `akademik_sinif`, `akademisyen_profil`, `bolum`, `denetim_kaydi`, `ders`, `ders_durum_gecmisi`, `ders_grubu`, `ders_kayit_gecmisi`, `ders_oturumu`, `ders_programi`, `derslik`, `fakulte`, `giris_gecmisi`, `kullanici`, `kullanici_oturum`, `kullanici_rol`, `ogrenci_ders_kayit`, `ogrenci_profil`, `rol`, `sinif_ogrenci` |

SQL kolon, FK, PK, UNIQUE, CHECK, indeks, Function, Procedure, Trigger, View ve Materialized View envanteri görevlerin veritabanı belgelerindedir.

## Sınıflar ve kalıplar

- [Communication sınıfları ve kalıpları](../gorev1_communication/Proje_Anlatimi.md) · [SQL](../gorev1_communication/Veritabani_Dokumantasyonu.md) · [Diyagramlar](../gorev1_communication/Diyagramlar.md)
- [Resource sınıfları ve kalıpları](../gorev2_resource/Proje_Anlatimi.md) · [SQL](../gorev2_resource/Veritabani_Dokumantasyonu.md) · [Diyagramlar](../gorev2_resource/Diyagramlar.md)
- [Interaction sınıfları ve kalıpları](../gorev3_interaction/Proje_Anlatimi.md) · [SQL](../gorev3_interaction/Veritabani_Dokumantasyonu.md) · [Diyagramlar](../gorev3_interaction/Diyagramlar.md)
- [Academic sınıfları ve kalıpları](../gorev4_academic/Proje_Anlatimi.md) · [SQL](../gorev4_academic/Veritabani_Dokumantasyonu.md) · [Diyagramlar](../gorev4_academic/Diyagramlar.md)

Mevcut kaynaklardan değiştirilen başlıca akışlar QuestionService, AnnouncementService, CommunicationFacade, DocumentService, FileStorageService, WebSocketConfig, NotificationService, AnnouncementEventListener, PollController, StudentRequestController, ProjectTeamController ve JdbcAcademicLookup’tır. Yeni Java kodları Academic kategorileri, ortak olay sözleşmeleri, merkezi hata işleme ve Resource akademik bildirim teslimi altında yer alır. Eski başlatma sınıflarının yerini tek `SanalTemsilcimApplication` aldı. Resource’un ikinci duyuru entity ve repository’si birleşik projede ortak Communication eşlemesiyle değiştirildi.

[Mevcut ve yeni Java dosyalarının karşılaştırmalı listesi](Kaynak_Degisiklikleri.md)

## Doğrulama

- **Maven:** `mvn -DskipTests package` başarılı. 137 ana Java dosyası ile 10 mevcut test kaynağı derlendi. Çalıştırılabilir paket `backend/target/sanal-temsilcim-0.0.1-SNAPSHOT-app.jar`. Paketleme sırasında mevcut testler çalıştırılmadı.
- **SQL ve başlangıç:** `complete_schema.sql` izole PostgreSQL motorunda 52 tablo oluşturdu. `seed_data.sql` arka arkaya iki kez çalıştırıldı. Uygulama pgJDBC ile bağlandı ve Hibernate şema doğrulamasını geçti.
- **Modüller arası 48 kontrol:** Beş örnek hesapla JWT, Swagger, ders yetkisi, anonim soru, benzerlik, resmi yanıt, zamanlanmış duyuru, kişisel STOMP, belge yükleme/onay/indirme/silme, planlı belge erişimi, tek oy, talep sahipliği, talep geçmişi, ekip yönetimi, ders iptali bildirimi, yönetici raporu ve çıkış doğrulandı.
- **Academic 39 kontrol:** Fakülte, bölüm, akademisyen ve öğrenci profilleri, aktivasyon, danışman ve sınıf, dönem, derslik, şube ve grup oluşturma, derslik ve akademisyen program çakışması, kontenjan, oturum erteleme ve geçmişi, kayıt bitiminde üyelik, parola değişimi, JWT iptali ve raporlar doğrulandı.
- **Diyagramlar:** 26 PlantUML kaynağının SVG çıktısı üretildi ve 26 dosya XML olarak ayrıştırıldı.
- **Giderilen hatalar:** Duyuruların ortak entity ve servis üzerinden bağlanması, SQL kurulum bağımlılıkları, aynı Windows JAR dosyasını yeniden paketleme ve akademik bildirimin tek bağlantılı havuzda işlem bağlantısını beklemesi düzeltildi. İptal bildirimi son pakette WebSocket üzerinden alındı.
- **Doğrulama sınırı:** Manuel çalışma PGlite üzerinden izole PostgreSQL motorunda yapıldı. Kurulu Windows PostgreSQL 14 istemcisi ve `initdb` bu ortamda sistem DLL hatasıyla açılmadı. Yerel PostgreSQL 14 ve pgAdmin çalıştırması ile birden fazla fiziksel bağlantının eşzamanlı kontenjan testi açık kaldı. Harici SMTP ve FCM kanalları yapılandırılmadığı için bu kanallarda gerçek gönderim doğrulanmadı.
