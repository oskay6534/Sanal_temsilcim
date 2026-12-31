# Görev 3 — Interaction teknik sorular ve cevaplar

## Zincirin halkaları hangi sırada?

PollEligibilityChain ilk PollOpenHandler ile başlar. Ardından doğru anket seçeneği, etkin öğrenci ve önceki oy kontrol edilir. İlk iş kuralı hatası 422 koduna dönüşür.

## Bir kullanıcı iki istek yollarsa neden çift oy oluşmaz?

vote, PollRepository.findForUpdate ile anket satırını kilitler. PostgreSQL UNIQUE aynı anket/kullanıcı çifti için ikinci satırı da engeller.

## Anket kapanırken gelen oy nasıl sıralanır?

vote ve closePoll aynı anket satırını yazma kilidiyle alır. Önce kapanış tamamlanırsa sonraki kontrol POLL_CLOSED üretir.

## Akademik üyelik nasıl öğreniliyor?

JdbcAcademicLookup, fn_aktif_ders_kaydi fonksiyonunu ve dersin akademisyen bilgisini okur. Interaction ders kaydı tablosuna kendi üyelik modelini eklemez.

## State neyi çözüyor?

Talebin izinli bir sonraki durumunu sınıfın state nesnesi belirler. SubmittedState yalnız IN_REVIEW, InReviewState yalnız RESOLVED döndürür. ResolvedState terminaldir.

## Geçersiz durum geçişi geçmişe yazılır mı?

StudentRequest.changeStatus önce state’i doğrular. Hata service transaction’ını geri alır ve RequestStatusHistoryRepository yeni satır yazmaz.

## Builder üyelik değişiminde de kullanılıyor mu?

TeamDirector ve StandardTeamBuilder yalnız başlangıçta isim, ders, lider ve kontenjanla geçerli ProjectTeam oluşturur. Sonraki üyelik işlemleri aynı takım satırını kilitleyen service içinde yürütülür.

## Aynı derste iki takıma katılım neden olmuyor?

Üyelik kontrolü Academic üzerinden, önceki ekip kontrolü TeamMemberRepository üzerinden yapılır. Şema, acilan_ders_id ve ogrenci_id kombinasyonu için UNIQUE tutar.

[Java kaynak izleri](Sinif_ve_Metotlar.md) · [SQL ve gösterim](Veritabani_Dokumantasyonu.md)
