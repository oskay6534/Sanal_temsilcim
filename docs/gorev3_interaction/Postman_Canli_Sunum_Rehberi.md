# Görev 3 — Interaction Postman canlı sunumu

Yerel örnek SQL yüklendikten sonra [Postman kullanım rehberindeki](../../postman/Postman_Kullanim_Rehberi.md) ortamı seçin. URL’lerde `{{...}}` Postman değişkenidir. Örnek cevaplarda kimlikler ve saatler temsilidir. Hata örneklerinde sunucunun ekleyebileceği zaman damgası gibi alanlar atlanabilir. `{{baseUrl}}` varsayılanı `http://localhost:8080`.

## Hazırlık

### Admin girişi

- **Amaç** Admin girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{adminEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 1,
    "roller": [
      "ADMIN"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `adminToken` ← `accessToken`, `adminId` ← `kullanici.kullanici_id`.

### Akademisyen girişi

- **Amaç** Akademisyen girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{teacherEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 2,
    "roller": [
      "AKADEMISYEN"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `teacherToken` ← `accessToken`, `akademisyenId` ← `kullanici.kullanici_id`.

### Öğrenci girişi

- **Amaç** Öğrenci girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{studentEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 4,
    "roller": [
      "OGRENCI"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `studentToken` ← `accessToken`, `ogrenciId` ← `kullanici.kullanici_id`.

### Öğrencinin ders ve grup kimliğini al

- **Amaç** Öğrencinin ders ve grup kimliğini al.
- **İstek** `GET http://localhost:8080/api/academic/me/offerings`. Postman karşılığı `{{baseUrl}}/api/academic/me/offerings`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "acilan_ders_id": 1,
    "ders_id": 1,
    "donem_id": 1,
    "akademisyen_id": 2,
    "sube_kodu": "01",
    "kontenjan": 30,
    "sinif_id": 1,
    "aktif_mi": true,
    "grup_id": 1,
    "ders_kodu": "YZM305",
    "ders_adi": "Yazılım Tasarımı ve Mimarisi"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me/offerings"
}
```
- **Java** `CourseController.myCourses` → CatalogRepository.rows; JWT kimliği ve ders/grup eşlemesi.
- **SQL ve kayıt etkisi** fn_aktif_ders_kaydi, acilan_ders, ders ve ders_grubu. Salt okuma.
- **Sonraki adım için** `acilanDersId` ← `0.acilan_ders_id`, `grupId` ← `0.grup_id`, `seedDonemId` ← `0.donem_id`.

### İkinci öğrenci girişi

- **Amaç** İkinci öğrenci girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{secondStudentEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 5,
    "roller": [
      "OGRENCI"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `secondStudentToken` ← `accessToken`, `ogrenci2Id` ← `kullanici.kullanici_id`.

### Üçüncü öğrenci girişi

- **Amaç** Üçüncü öğrenci girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{thirdStudentEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 6,
    "roller": [
      "OGRENCI"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `thirdStudentToken` ← `accessToken`, `thirdStudentId` ← `kullanici.kullanici_id`.

## Görev işlemleri

### Anket oluştur

- **Amaç** Anket oluştur.
- **İstek** `POST http://localhost:8080/api/v1/polls`. Postman karşılığı `{{baseUrl}}/api/v1/polls`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "acilanDersId": {{acilanDersId}},
  "question": "Sunum hangi gün olsun?",
  "description": "Canlı oylama",
  "expiresAt": "{{pollExpiryUtc}}",
  "options": [
    "Pazartesi",
    "Salı"
  ]
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Anket oluşturuldu",
  "data": {
    "id": 41,
    "acilanDersId": 1,
    "question": "Sunum hangi gün olsun?",
    "description": "Canlı oylama",
    "createdBy": 2,
    "createdAt": "2026-12-13T12:00:00Z",
    "expiresAt": "2026-12-13T12:02:00Z",
    "active": true,
    "options": [
      {
        "id": 82,
        "text": "Pazartesi"
      },
      {
        "id": 83,
        "text": "Salı"
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/polls"
}
```
- **Java** `PollController.create` → PollService.createPoll → AcademicLookup.isInstructorOrAdmin → PollRepository.save.
- **SQL ve kayıt etkisi** anket ve anket_secenek INSERT. Seçenek sırası ve benzersizliği.
- **Sonraki adım için** `anketId` ← `data.id`, `secenekId` ← `data.options.0.id`.

### Ders anketlerini listele

- **Amaç** Ders anketlerini listele.
- **İstek** `GET http://localhost:8080/api/v1/polls?acilanDersId={{acilanDersId}}&activeOnly=true`. Postman karşılığı `{{baseUrl}}/api/v1/polls?acilanDersId={{acilanDersId}}&activeOnly=true`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `acilanDersId={{acilanDersId}}&activeOnly=true`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "data": [
    {
      "id": 41,
      "acilanDersId": 1,
      "question": "Sunum hangi gün olsun?",
      "description": "Canlı oylama",
      "createdBy": 2,
      "createdAt": "2026-12-13T12:00:00Z",
      "expiresAt": "2026-12-13T12:02:00Z",
      "active": true,
      "options": [
        {
          "id": 82,
          "text": "Pazartesi"
        },
        {
          "id": 83,
          "text": "Salı"
        }
      ]
    }
  ],
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/polls"
}
```
- **Java** `PollController.list` → PollService.listPolls → PollRepository. Uygulamada ders erişim filtresi.
- **SQL ve kayıt etkisi** anket ve anket_secenek salt okuma.

### Ankette oy kullan

- **Amaç** Ankette oy kullan.
- **İstek** `POST http://localhost:8080/api/v1/polls/{{anketId}}/votes`. Postman karşılığı `{{baseUrl}}/api/v1/polls/{{anketId}}/votes`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `anketId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "optionId": {{secenekId}}
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Oyunuz kaydedildi",
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Aynı istek tekrar gönderilir. HTTP 422.

```json
{
  "success": false,
  "message": "Bu ankette zaten oy kullandınız.",
  "data": {
    "code": "ALREADY_VOTED"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `PollController.vote` → PollService.vote → PollRepository.findForUpdate → PollEligibilityChain.verify → PollVoteRepository.saveAndFlush.
- **SQL ve kayıt etkisi** anket satırı kilitlenir. Anket_oy INSERT. Bileşik FK ve UNIQUE.

### İkinci oy reddi

- **Amaç** İkinci oy reddi.
- **İstek** `POST http://localhost:8080/api/v1/polls/{{anketId}}/votes`. Postman karşılığı `{{baseUrl}}/api/v1/polls/{{anketId}}/votes`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `anketId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "optionId": {{secenekId}}
}
```
- **Beklenen sonuç** HTTP 422. Aşağıdaki değerler örnektir.

```json
{
  "success": false,
  "message": "Bu ankette zaten oy kullandınız.",
  "data": {
    "code": "ALREADY_VOTED"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Aynı istek tekrar gönderilir. HTTP 422.

```json
{
  "success": false,
  "message": "Bu ankette zaten oy kullandınız.",
  "data": {
    "code": "ALREADY_VOTED"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `PollController.vote` → PollService.vote → PollRepository.findForUpdate → PollEligibilityChain.verify → PollVoteRepository.saveAndFlush.
- **SQL ve kayıt etkisi** anket satırı kilitlenir. Anket_oy INSERT. Bileşik FK ve UNIQUE.

### Anket sonuçlarını getir

- **Amaç** Anket sonuçlarını getir.
- **İstek** `GET http://localhost:8080/api/v1/polls/{{anketId}}/results`. Postman karşılığı `{{baseUrl}}/api/v1/polls/{{anketId}}/results`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `anketId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "data": {
    "pollId": 41,
    "question": "Sunum hangi gün olsun?",
    "totalVotes": 1,
    "results": [
      {
        "optionId": 82,
        "text": "Pazartesi",
        "voteCount": 1,
        "percentage": 100
      },
      {
        "optionId": 83,
        "text": "Salı",
        "voteCount": 0,
        "percentage": 0
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/polls/{{anketId}}/results"
}
```
- **Java** `PollController.results` → PollService.getResults → PollVoteRepository.countVotesByOption; Java toplam ve yüzdeler.
- **SQL ve kayıt etkisi** anket_secenek ve anket_oy okunur. Boş seçeneğin sayısı ve yüzdesi sıfır.

### Anketi kapat veya sürenin dolmasını bekle

- **Amaç** Anketi kapat veya sürenin dolmasını bekle.
- **İstek** `PATCH http://localhost:8080/api/v1/polls/{{anketId}}/close`. Postman karşılığı `{{baseUrl}}/api/v1/polls/{{anketId}}/close`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `anketId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Anket kapatıldı",
  "data": {
    "id": 41,
    "acilanDersId": 1,
    "question": "Sunum hangi gün olsun?",
    "description": "Canlı oylama",
    "createdBy": 2,
    "createdAt": "2026-12-13T12:00:00Z",
    "expiresAt": "2026-12-13T12:02:00Z",
    "active": false,
    "options": [
      {
        "id": 82,
        "text": "Pazartesi"
      },
      {
        "id": 83,
        "text": "Salı"
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/polls/{{anketId}}/close"
}
```
- **Java** `PollController.close` → PollService.closePoll → PollRepository.findForUpdate → Poll.close.
- **SQL ve kayıt etkisi** anket.bitis_zamani oylamaya kapalı hale gelir.

### Süresi dolan ankette oy reddi

- **Amaç** Süresi dolan ankette oy reddi.
- **İstek** `POST http://localhost:8080/api/v1/polls/{{anketId}}/votes`. Postman karşılığı `{{baseUrl}}/api/v1/polls/{{anketId}}/votes`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `anketId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "optionId": {{secenekId}}
}
```
- **Beklenen sonuç** HTTP 422. Aşağıdaki değerler örnektir.

```json
{
  "success": false,
  "message": "Bu anket oylamaya kapalıdır.",
  "data": {
    "code": "POLL_CLOSED"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Aynı istek tekrar gönderilir. HTTP 422.

```json
{
  "success": false,
  "message": "Bu ankette zaten oy kullandınız.",
  "data": {
    "code": "ALREADY_VOTED"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `PollController.vote` → PollService.vote → PollRepository.findForUpdate → PollEligibilityChain.verify → PollVoteRepository.saveAndFlush.
- **SQL ve kayıt etkisi** anket satırı kilitlenir. Anket_oy INSERT. Bileşik FK ve UNIQUE.
- **Sunum notu** Sürenin geçmesini bekle veya bir önceki kapatma isteğini gönder. Süre halkası çift oy halkasından önce çalışır.

### İstek oluştur

- **Amaç** İstek oluştur.
- **İstek** `POST http://localhost:8080/api/v1/requests`. Postman karşılığı `{{baseUrl}}/api/v1/requests`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "acilanDersId": {{acilanDersId}},
  "type": "REQUEST",
  "subject": "Örnek UML talebi",
  "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Talebiniz alındı",
  "data": {
    "id": 51,
    "acilanDersId": 1,
    "studentId": 4,
    "type": "REQUEST",
    "subject": "Örnek UML talebi",
    "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?",
    "status": "SUBMITTED",
    "createdAt": "2026-12-13T12:00:00Z",
    "updatedAt": "2026-12-13T12:00:00Z"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/requests"
}
```
- **Java** `StudentRequestController.create` → StudentRequestService.create → StudentRequestRepository.save ve RequestStatusHistoryRepository.save.
- **SQL ve kayıt etkisi** talep INSERT ve ilk talep_durum_gecmis INSERT birlikte.
- **Sonraki adım için** `talepId` ← `data.id`.

### Şikâyet oluştur

- **Amaç** Şikâyet oluştur.
- **İstek** `POST http://localhost:8080/api/v1/requests`. Postman karşılığı `{{baseUrl}}/api/v1/requests`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "acilanDersId": {{acilanDersId}},
  "type": "COMPLAINT",
  "subject": "Duyuru geri bildirimi",
  "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Talebiniz alındı",
  "data": {
    "id": 52,
    "acilanDersId": 1,
    "studentId": 4,
    "type": "COMPLAINT",
    "subject": "Duyuru geri bildirimi",
    "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?",
    "status": "SUBMITTED",
    "createdAt": "2026-12-13T12:00:00Z",
    "updatedAt": "2026-12-13T12:00:00Z"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/requests"
}
```
- **Java** `StudentRequestController.create` → StudentRequestService.create → StudentRequestRepository.save ve RequestStatusHistoryRepository.save.
- **SQL ve kayıt etkisi** talep INSERT ve ilk talep_durum_gecmis INSERT birlikte.
- **Sonraki adım için** `sikayetId` ← `data.id`.

### Geçersiz State geçişini dene

- **Amaç** Geçersiz State geçişini dene.
- **İstek** `PATCH http://localhost:8080/api/v1/requests/{{talepId}}/status`. Postman karşılığı `{{baseUrl}}/api/v1/requests/{{talepId}}/status`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `talepId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "status": "RESOLVED"
}
```
- **Beklenen sonuç** HTTP 422. Aşağıdaki değerler örnektir.

```json
{
  "success": false,
  "message": "Geçersiz durum geçişi: SUBMITTED -> RESOLVED",
  "data": {
    "code": "INVALID_STATE_TRANSITION"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** İletildi durumundan doğrudan RESOLVED iste. HTTP 422.

```json
{
  "success": false,
  "message": "Geçersiz durum geçişi: SUBMITTED -> RESOLVED",
  "data": {
    "code": "INVALID_STATE_TRANSITION"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `StudentRequestController.updateStatus` → StudentRequestService.updateStatus → StudentRequestRepository.findForUpdate → StudentRequest.changeStatus → RequestState.transitionTo.
- **SQL ve kayıt etkisi** Geçerliyse talep UPDATE ve talep_durum_gecmis INSERT. Hatalı geçişte ikisi de değişmez.

### Talebi incelemeye al

- **Amaç** Talebi incelemeye al.
- **İstek** `PATCH http://localhost:8080/api/v1/requests/{{talepId}}/status`. Postman karşılığı `{{baseUrl}}/api/v1/requests/{{talepId}}/status`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `talepId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "status": "IN_REVIEW"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Talep durumu güncellendi",
  "data": {
    "id": 51,
    "acilanDersId": 1,
    "studentId": 4,
    "type": "REQUEST",
    "subject": "Örnek UML talebi",
    "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?",
    "status": "IN_REVIEW",
    "createdAt": "2026-12-13T12:00:00Z",
    "updatedAt": "2026-12-13T12:00:00Z"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** İletildi durumundan doğrudan RESOLVED iste. HTTP 422.

```json
{
  "success": false,
  "message": "Geçersiz durum geçişi: SUBMITTED -> RESOLVED",
  "data": {
    "code": "INVALID_STATE_TRANSITION"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `StudentRequestController.updateStatus` → StudentRequestService.updateStatus → StudentRequestRepository.findForUpdate → StudentRequest.changeStatus → RequestState.transitionTo.
- **SQL ve kayıt etkisi** Geçerliyse talep UPDATE ve talep_durum_gecmis INSERT. Hatalı geçişte ikisi de değişmez.

### Talebi çözüldü yap

- **Amaç** Talebi çözüldü yap.
- **İstek** `PATCH http://localhost:8080/api/v1/requests/{{talepId}}/status`. Postman karşılığı `{{baseUrl}}/api/v1/requests/{{talepId}}/status`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `talepId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "status": "RESOLVED"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Talep durumu güncellendi",
  "data": {
    "id": 51,
    "acilanDersId": 1,
    "studentId": 4,
    "type": "REQUEST",
    "subject": "Örnek UML talebi",
    "description": "Bir sınıf diyagramı örneği paylaşabilir misiniz?",
    "status": "RESOLVED",
    "createdAt": "2026-12-13T12:00:00Z",
    "updatedAt": "2026-12-13T12:00:00Z"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** İletildi durumundan doğrudan RESOLVED iste. HTTP 422.

```json
{
  "success": false,
  "message": "Geçersiz durum geçişi: SUBMITTED -> RESOLVED",
  "data": {
    "code": "INVALID_STATE_TRANSITION"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `StudentRequestController.updateStatus` → StudentRequestService.updateStatus → StudentRequestRepository.findForUpdate → StudentRequest.changeStatus → RequestState.transitionTo.
- **SQL ve kayıt etkisi** Geçerliyse talep UPDATE ve talep_durum_gecmis INSERT. Hatalı geçişte ikisi de değişmez.

### Talebin geçmişini göster

- **Amaç** Talebin geçmişini göster.
- **İstek** `GET http://localhost:8080/api/v1/requests/{{talepId}}/history`. Postman karşılığı `{{baseUrl}}/api/v1/requests/{{talepId}}/history`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `talepId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "data": [
    {
      "id": 71,
      "oldStatus": null,
      "newStatus": "SUBMITTED",
      "changedBy": 4,
      "changedAt": "2026-12-13T12:00:00Z"
    },
    {
      "id": 72,
      "oldStatus": "SUBMITTED",
      "newStatus": "IN_REVIEW",
      "changedBy": 2,
      "changedAt": "2026-12-13T12:00:00Z"
    },
    {
      "id": 73,
      "oldStatus": "IN_REVIEW",
      "newStatus": "RESOLVED",
      "changedBy": 2,
      "changedAt": "2026-12-13T12:00:00Z"
    }
  ],
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/requests/{{talepId}}/history"
}
```
- **Java** `StudentRequestController.history` → StudentRequestService.getHistory → RequestStatusHistoryRepository.findByRequestIdOrderByChangedAtAscIdAsc.
- **SQL ve kayıt etkisi** talep_durum_gecmis salt okuma.

### Üçüncü öğrenciyi demo derse kaydet

- **Amaç** Üçüncü öğrenciyi demo derse kaydet.
- **İstek** `PUT http://localhost:8080/api/academic/offerings/{{acilanDersId}}/students/{{thirdStudentId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{acilanDersId}}/students/{{thirdStudentId}}`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `acilanDersId`, `thirdStudentId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Boş gövde.
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings/{{acilanDersId}}/students/{{thirdStudentId}}"
}
```
- **Java** `CourseController.enroll` → CourseService.enrollment → CatalogRepository.update.
- **SQL ve kayıt etkisi** sp_ogrenci_ders_kaydi. Ogrenci_ders_kayit ve geçmiş trigger.
- **Sunum notu** Koleksiyondaki üçüncü öğrenci girişini bu isteğin önünde çalıştır.

### İki kişilik proje ekibi oluştur

- **Amaç** İki kişilik proje ekibi oluştur.
- **İstek** `POST http://localhost:8080/api/v1/teams`. Postman karşılığı `{{baseUrl}}/api/v1/teams`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "acilanDersId": {{acilanDersId}},
  "name": "{{teamName}}",
  "quota": 2
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Takım oluşturuldu",
  "data": {
    "id": 61,
    "acilanDersId": 1,
    "name": "Canlı sunum takımı",
    "leaderId": 4,
    "quota": 2,
    "memberCount": 1,
    "remainingSlots": 1,
    "full": false,
    "createdAt": "2026-12-13T12:00:00Z",
    "members": [
      {
        "id": 75,
        "studentId": 4,
        "role": "LEADER",
        "joinedAt": "2026-12-13T12:00:00Z"
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/teams"
}
```
- **Java** `ProjectTeamController.create` → ProjectTeamService.createTeam → TeamDirector.buildCustomTeam → StandardTeamBuilder → ProjectTeamRepository.save.
- **SQL ve kayıt etkisi** proje_ekip ve lider olan proje_ekip_uye satırı INSERT.
- **Sonraki adım için** `ekipId` ← `data.id`.
- **Sunum notu** Öğrenci önceki bir denemede bu derste takım kurduysa eski takımı sil veya boş sunum veri tabanı kullan.

### Üçüncü öğrenciyi takıma ekle

- **Amaç** Üçüncü öğrenciyi takıma ekle.
- **İstek** `POST http://localhost:8080/api/v1/teams/{{ekipId}}/members`. Postman karşılığı `{{baseUrl}}/api/v1/teams/{{ekipId}}/members`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `ekipId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "studentId": {{thirdStudentId}},
  "role": "MEMBER"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Üye eklendi",
  "data": {
    "id": 61,
    "acilanDersId": 1,
    "name": "Canlı sunum takımı",
    "leaderId": 4,
    "quota": 2,
    "memberCount": 2,
    "remainingSlots": 0,
    "full": true,
    "createdAt": "2026-12-13T12:00:00Z",
    "members": [
      {
        "id": 75,
        "studentId": 4,
        "role": "LEADER",
        "joinedAt": "2026-12-13T12:00:00Z"
      },
      {
        "id": 76,
        "studentId": 6,
        "role": "MEMBER",
        "joinedAt": "2026-12-13T12:00:00Z"
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Takım doluyken henüz bu takımda olmayan bir öğrenciyi ekle. HTTP 422.

```json
{
  "success": false,
  "message": "Takım kontenjanı doldu (kontenjan: 2, üye: 2).",
  "data": {
    "code": "TEAM_QUOTA_FULL"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `ProjectTeamController.addMember` → ProjectTeamService.addMember → ProjectTeamRepository.findForUpdate → AcademicLookup / TeamMemberRepository, ProjectTeam.addMember.
- **SQL ve kayıt etkisi** proje_ekip satırı kilitlenir. Proje_ekip_uye INSERT.

### Ekip kontenjanını göster

- **Amaç** Ekip kontenjanını göster.
- **İstek** `GET http://localhost:8080/api/v1/teams/{{ekipId}}/quota`. Postman karşılığı `{{baseUrl}}/api/v1/teams/{{ekipId}}/quota`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `ekipId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "data": {
    "teamId": 61,
    "quota": 2,
    "memberCount": 2,
    "remainingSlots": 0,
    "full": true
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/teams/{{ekipId}}/quota"
}
```
- **Java** `ProjectTeamController.quota` → ProjectTeamService.getQuota → ProjectTeamRepository.findWithMembersById.
- **SQL ve kayıt etkisi** proje_ekip ve üyeler salt okunur.

### Dolu ekibe üye ekleme reddi

- **Amaç** Dolu ekibe üye ekleme reddi.
- **İstek** `POST http://localhost:8080/api/v1/teams/{{ekipId}}/members`. Postman karşılığı `{{baseUrl}}/api/v1/teams/{{ekipId}}/members`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `ekipId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "studentId": {{ogrenci2Id}}
}
```
- **Beklenen sonuç** HTTP 422. Aşağıdaki değerler örnektir.

```json
{
  "success": false,
  "message": "Takım kontenjanı doldu (kontenjan: 2, üye: 2).",
  "data": {
    "code": "TEAM_QUOTA_FULL"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Takım doluyken henüz bu takımda olmayan bir öğrenciyi ekle. HTTP 422.

```json
{
  "success": false,
  "message": "Takım kontenjanı doldu (kontenjan: 2, üye: 2).",
  "data": {
    "code": "TEAM_QUOTA_FULL"
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Java** `ProjectTeamController.addMember` → ProjectTeamService.addMember → ProjectTeamRepository.findForUpdate → AcademicLookup / TeamMemberRepository, ProjectTeam.addMember.
- **SQL ve kayıt etkisi** proje_ekip satırı kilitlenir. Proje_ekip_uye INSERT.
- **Sunum notu** Önce ikinci öğrenci girişinden ogrenci2Id değişkenini doldur.

### Öğrenciyi ekipten çıkar

- **Amaç** Öğrenciyi ekipten çıkar.
- **İstek** `DELETE http://localhost:8080/api/v1/teams/{{ekipId}}/members/{{thirdStudentId}}`. Postman karşılığı `{{baseUrl}}/api/v1/teams/{{ekipId}}/members/{{thirdStudentId}}`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `ekipId`, `thirdStudentId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Üye çıkarıldı",
  "data": {
    "id": 61,
    "acilanDersId": 1,
    "name": "Canlı sunum takımı",
    "leaderId": 4,
    "quota": 2,
    "memberCount": 1,
    "remainingSlots": 1,
    "full": false,
    "createdAt": "2026-12-13T12:00:00Z",
    "members": [
      {
        "id": 75,
        "studentId": 4,
        "role": "LEADER",
        "joinedAt": "2026-12-13T12:00:00Z"
      }
    ]
  },
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/teams/{{ekipId}}/members/{{thirdStudentId}}"
}
```
- **Java** `ProjectTeamController.removeMember` → ProjectTeamService.removeMember → ProjectTeamRepository.findForUpdate / TeamMemberRepository.
- **SQL ve kayıt etkisi** proje_ekip_uye DELETE, lider korunur.

### Sunum ekibini sil

- **Amaç** Sunum ekibini sil.
- **İstek** `DELETE http://localhost:8080/api/v1/teams/{{ekipId}}`. Postman karşılığı `{{baseUrl}}/api/v1/teams/{{ekipId}}`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `ekipId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "success": true,
  "message": "Takım silindi",
  "timestamp": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/teams/{{ekipId}}"
}
```
- **Java** `ProjectTeamController.delete` → ProjectTeamService.deleteTeam → ProjectTeamRepository.findForUpdate/delete.
- **SQL ve kayıt etkisi** proje_ekip ve ilişkili üyeler kaldırılır.
