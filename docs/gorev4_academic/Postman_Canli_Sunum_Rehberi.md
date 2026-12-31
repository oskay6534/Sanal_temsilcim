# Görev 4 — Academic Postman canlı sunumu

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

## Görev işlemleri

### JWT olmadan profil iste

- **Amaç** JWT olmadan profil iste.
- **İstek** `GET http://localhost:8080/api/academic/me`. Postman karşılığı `{{baseUrl}}/api/academic/me`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 401. Aşağıdaki değerler örnektir.

```json
{
  "status": 401,
  "error": "Unauthorized"
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized"
}
```
- **Java** `SecurityConfig.apiSecurity` → Bearer zinciri; AccountController.me çalışmaz..
- **SQL ve kayıt etkisi** Uygulama veri tabanına iş kaydı yazmaz.

### Öğrenciyle admin işlemi dene

- **Amaç** Öğrenciyle admin işlemi dene.
- **İstek** `GET http://localhost:8080/api/academic/reports`. Postman karşılığı `{{baseUrl}}/api/academic/reports`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 403. Aşağıdaki değerler örnektir.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `ReportController.overview` → AcademicAccess.admin → ApiProblem.forbidden.
- **SQL ve kayıt etkisi** Rapor sorgusu çalışmaz.

### Fakülte oluştur

- **Amaç** Fakülte oluştur.
- **İstek** `POST http://localhost:8080/api/academic/faculties`. Postman karşılığı `{{baseUrl}}/api/academic/faculties`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "ad": "{{facultyName}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "fakulte_id": 9,
  "ad": "Sunum Fakültesi"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/faculties"
}
```
- **Java** `CatalogController.createFaculty` → CatalogService.createFaculty → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** fakulte INSERT / RETURNING.
- **Sonraki adım için** `fakulteId` ← `fakulte_id`.

### Bölüm oluştur

- **Amaç** Bölüm oluştur.
- **İstek** `POST http://localhost:8080/api/academic/departments`. Postman karşılığı `{{baseUrl}}/api/academic/departments`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "fakulteId": {{fakulteId}},
  "ad": "Yazılım Bölümü",
  "kod": "{{departmentCode}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "bolum_id": 9,
  "fakulte_id": 9,
  "ad": "Yazılım Bölümü",
  "bolum_kodu": "S2026"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/departments"
}
```
- **Java** `CatalogController.createDepartment` → CatalogService.createDepartment → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** bolum INSERT. Fakulte FK.
- **Sonraki adım için** `bolumId` ← `bolum_id`.

### Akademik sınıf oluştur

- **Amaç** Akademik sınıf oluştur.
- **İstek** `POST http://localhost:8080/api/academic/classes`. Postman karşılığı `{{baseUrl}}/api/academic/classes`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "bolumId": {{bolumId}},
  "ad": "Üçüncü sınıf",
  "duzey": 3
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "sinif_id": 9,
  "bolum_id": 9,
  "ad": "Üçüncü sınıf",
  "duzey": 3,
  "danisman_id": null
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/classes"
}
```
- **Java** `CatalogController.createClass` → CatalogService.createClass/checkAdvisor → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** akademik_sinif INSERT. Danışman gönderilirse aktif rol ve aynı bölüm.
- **Sonraki adım için** `sinifId` ← `sinif_id`.

### Öğrenci kaydı oluştur

- **Amaç** Öğrenci kaydı oluştur.
- **İstek** `POST http://localhost:8080/api/auth/register`. Postman karşılığı `{{baseUrl}}/api/auth/register`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "sicil": "{{newStudentNumber}}",
  "ad": "Deniz",
  "soyad": "Yılmaz",
  "eposta": "{{newStudentEmail}}",
  "parola": "{{demoPassword}}",
  "bolumId": {{bolumId}},
  "sinifDuzeyi": 3,
  "girisYili": 2024
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "kullanici_id": 12,
  "okul_no_veya_sicil": "SUNUM-12",
  "ad": "Deniz",
  "soyad": "Yılmaz",
  "kurumsal_eposta": "sunum-12@demo.example",
  "aktif_mi": false,
  "bolum_id": 9,
  "danisman_id": null,
  "sinif_duzeyi": 3,
  "giris_yili": 2024,
  "unvan": null,
  "ofis_no": null,
  "roller": [
    "OGRENCI"
  ]
}
```
- **Olumsuz deneme** JSON gövdesindeki zorunlu e-posta veya sicil alanını kaldır. HTTP 400.

```json
{
  "status": 400,
  "error": "Bad Request",
  "path": "/api/auth/register"
}
```
- **Java** `AccountController.register` → AccountService.create → JPA saveAndFlush → StudentProfileCreator.profileWriter → rol ve denetim.
- **SQL ve kayıt etkisi** kullanici (pasif), ogrenci_profil, kullanici_rol ve denetim_kaydi INSERT.
- **Sonraki adım için** `kullaniciId` ← `kullanici_id`.

### Pasif öğrenci girişi reddi

- **Amaç** Pasif öğrenci girişi reddi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{newStudentEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 401. Aşağıdaki değerler örnektir.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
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

### Yeni öğrenciyi etkinleştir

- **Amaç** Yeni öğrenciyi etkinleştir.
- **İstek** `PATCH http://localhost:8080/api/academic/users/{{kullaniciId}}/activation?aktif=true`. Postman karşılığı `{{baseUrl}}/api/academic/users/{{kullaniciId}}/activation?aktif=true`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** `aktif=true`.
- **Body** none.
- **Beklenen sonuç** HTTP 204. Boş gövde.
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/users/{{kullaniciId}}/activation"
}
```
- **Java** `AccountController.activate` → AccountService.activation → yönetim kilidi, JdbcTemplate.update.
- **SQL ve kayıt etkisi** kullanici.aktif_mi UPDATE ve denetim kaydı.

### Yeni öğrenci girişi

- **Amaç** Yeni öğrenci girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{newStudentEmail}}",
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
    "kullanici_id": 12,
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
- **Sonraki adım için** `newStudentToken` ← `accessToken`, `kullaniciId` ← `kullanici.kullanici_id`.

### Yeni öğrencinin profilini görüntüle

- **Amaç** Yeni öğrencinin profilini görüntüle.
- **İstek** `GET http://localhost:8080/api/academic/me`. Postman karşılığı `{{baseUrl}}/api/academic/me`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "kullanici_id": 12,
  "okul_no_veya_sicil": "SUNUM-12",
  "ad": "Deniz",
  "soyad": "Yılmaz",
  "kurumsal_eposta": "sunum-12@demo.example",
  "aktif_mi": true,
  "bolum_id": 9,
  "danisman_id": null,
  "sinif_duzeyi": 3,
  "giris_yili": 2024,
  "unvan": null,
  "ofis_no": null,
  "roller": [
    "OGRENCI"
  ]
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me"
}
```
- **Java** `AccountController.me` → AccountService.profile → JdbcTemplate RowMapper → AccountResponse.Profile.
- **SQL ve kayıt etkisi** kullanici, rol ve etkin rolün profili salt okunur.

### Kendi profil adını düzenle

- **Amaç** Kendi profil adını düzenle.
- **İstek** `PUT http://localhost:8080/api/academic/me`. Postman karşılığı `{{baseUrl}}/api/academic/me`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "ad": "Deniz",
  "soyad": "Sunum"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "kullanici_id": 12,
  "okul_no_veya_sicil": "SUNUM-12",
  "ad": "Deniz",
  "soyad": "Sunum",
  "kurumsal_eposta": "sunum-12@demo.example",
  "aktif_mi": true,
  "bolum_id": 9,
  "danisman_id": null,
  "sinif_duzeyi": 3,
  "giris_yili": 2024,
  "unvan": null,
  "ofis_no": null,
  "roller": [
    "OGRENCI"
  ]
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me"
}
```
- **Java** `AccountController.update` → AccountService.update → JdbcTemplate.update → profile.
- **SQL ve kayıt etkisi** kullanici.ad ve soyad UPDATE.

### Akademisyen ofisini düzenle

- **Amaç** Akademisyen ofisini düzenle.
- **İstek** `PATCH http://localhost:8080/api/academic/me/instructor-profile`. Postman karşılığı `{{baseUrl}}/api/academic/me/instructor-profile`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "ofisNo": "B-204"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "kullanici_id": 2,
  "ofis_no": "B-204",
  "roller": [
    "AKADEMISYEN"
  ]
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me/instructor-profile"
}
```
- **Java** `AccountController.updateOffice` → AccountService.updateOffice → kullanıcı satır kilidi ve etkin rol kontrolü.
- **SQL ve kayıt etkisi** akademisyen_profil.ofis_no UPDATE.

### Akademik dönem oluştur

- **Amaç** Akademik dönem oluştur.
- **İstek** `POST http://localhost:8080/api/academic/semesters`. Postman karşılığı `{{baseUrl}}/api/academic/semesters`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "yil": {{sunumYili}},
  "tip": "Bahar"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "donem_id": 9,
  "yil": 2030,
  "donem_tipi": "Bahar",
  "aktif_mi": false
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/semesters"
}
```
- **Java** `CatalogController.createSemester` → CatalogService.createSemester → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** akademik_donem INSERT; (yil,donem_tipi) benzersiz.
- **Sonraki adım için** `donemId` ← `donem_id`.

### Dönemi etkinleştir

- **Amaç** Dönemi etkinleştir.
- **İstek** `PUT http://localhost:8080/api/academic/semesters/{{donemId}}/active`. Postman karşılığı `{{baseUrl}}/api/academic/semesters/{{donemId}}/active`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `donemId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "donem_id": 9,
  "yil": 2030,
  "donem_tipi": "Bahar",
  "aktif_mi": true
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/semesters/{{donemId}}/active"
}
```
- **Java** `CatalogController.activateSemester` → CatalogService.activateSemester → lockSchedule ve iki UPDATE.
- **SQL ve kayıt etkisi** akademik_donem. Önce eski aktif dönem, ardından hedef dönem.

### Fiziksel derslik oluştur

- **Amaç** Fiziksel derslik oluştur.
- **İstek** `POST http://localhost:8080/api/academic/classrooms`. Postman karşılığı `{{baseUrl}}/api/academic/classrooms`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "bina": "{{roomBuilding}}",
  "oda": "101",
  "kapasite": 40
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "derslik_id": 9,
  "bina_adi": "Sunum Binası",
  "oda_kodu": "101",
  "kapasite": 40
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/classrooms"
}
```
- **Java** `CatalogController.createRoom` → CatalogService.createRoom → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** derslik INSERT.
- **Sonraki adım için** `derslikId` ← `derslik_id`.

### Katalog dersi oluştur

- **Amaç** Katalog dersi oluştur.
- **İstek** `POST http://localhost:8080/api/academic/courses`. Postman karşılığı `{{baseUrl}}/api/academic/courses`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "bolumId": {{bolumId}},
  "kod": "{{courseCode}}",
  "ad": "Yazılım Tasarımı Sunumu",
  "kredi": 3,
  "akts": 5
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "ders_id": 9,
  "bolum_id": 9,
  "ders_kodu": "S2026-D",
  "ders_adi": "Yazılım Tasarımı Sunumu",
  "kredi": 3,
  "akts": 5
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/courses"
}
```
- **Java** `CatalogController.createCourse` → CatalogService.createCourse → CatalogRepository.mappedRow.
- **SQL ve kayıt etkisi** ders INSERT. Bölüm FK.
- **Sonraki adım için** `dersId` ← `ders_id`.

### Şube aç ve otomatik grubu al

- **Amaç** Şube aç ve otomatik grubu al.
- **İstek** `POST http://localhost:8080/api/academic/offerings`. Postman karşılığı `{{baseUrl}}/api/academic/offerings`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "dersId": {{dersId}},
  "donemId": {{donemId}},
  "akademisyenId": {{akademisyenId}},
  "sube": "01",
  "kontenjan": 1,
  "sinifId": {{sinifId}}
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "acilan_ders_id": 9,
  "ders_id": 9,
  "donem_id": 9,
  "akademisyen_id": 2,
  "sube_kodu": "01",
  "kontenjan": 1,
  "sinif_id": 9,
  "aktif_mi": true,
  "grup_id": 9,
  "grup_adi": "S2026-D / 01"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings"
}
```
- **Java** `CourseController.open` → CourseService.open → CatalogRepository.id → groupDetail.
- **SQL ve kayıt etkisi** acilan_ders INSERT. Trg_ders_grubu → ders_grubu INSERT.
- **Sonraki adım için** `sunumDersId` ← `acilan_ders_id`, `sunumGrupId` ← `grup_id`.

### İkinci şubeyi aç

- **Amaç** İkinci şubeyi aç.
- **İstek** `POST http://localhost:8080/api/academic/offerings`. Postman karşılığı `{{baseUrl}}/api/academic/offerings`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "dersId": {{dersId}},
  "donemId": {{donemId}},
  "akademisyenId": {{akademisyenId}},
  "sube": "02",
  "kontenjan": 1,
  "sinifId": {{sinifId}}
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "acilan_ders_id": 10,
  "ders_id": 9,
  "donem_id": 9,
  "akademisyen_id": 2,
  "sube_kodu": "02",
  "kontenjan": 1,
  "sinif_id": 9,
  "aktif_mi": true,
  "grup_id": 10,
  "grup_adi": "S2026-D / 02"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings"
}
```
- **Java** `CourseController.open` → CourseService.open → CatalogRepository.id → groupDetail.
- **SQL ve kayıt etkisi** Aynı ders/dönem için farklı sube_kodu. Otomatik ikinci grup.
- **Sonraki adım için** `ikinciDersId` ← `acilan_ders_id`.

### Öğrenciyi şubeye kaydet

- **Amaç** Öğrenciyi şubeye kaydet.
- **İstek** `PUT http://localhost:8080/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumDersId`, `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Boş gövde.
- **Olumsuz deneme** Kontenjanı dolu şubeye başka bir öğrenci kaydet. HTTP 409.

```json
{
  "error": "İşlem mevcut kayıtlarla veya veri kurallarıyla çakışıyor."
}
```
- **Java** `CourseController.enroll` → CourseService.enrollment → CatalogRepository.update.
- **SQL ve kayıt etkisi** sp_ogrenci_ders_kaydi, fn_aktif_ders_kaydi ve trg_ders_kaydi_gecmis. ogrenci_ders_kayit ve geçmiş INSERT.

### Tekrarlanan kayıt aynı sonucu verir

- **Amaç** Tekrarlanan kayıt aynı sonucu verir.
- **İstek** `PUT http://localhost:8080/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumDersId`, `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Boş gövde.
- **Olumsuz deneme** Kontenjanı dolu şubeye başka bir öğrenci kaydet. HTTP 409.

```json
{
  "error": "İşlem mevcut kayıtlarla veya veri kurallarıyla çakışıyor."
}
```
- **Java** `CourseController.enroll` → CourseService.enrollment → CatalogRepository.update.
- **SQL ve kayıt etkisi** sp_ogrenci_ders_kaydi, fn_aktif_ders_kaydi ve trg_ders_kaydi_gecmis. ogrenci_ders_kayit ve geçmiş INSERT.
- **Sunum notu** Var olan aktif kayıt için prosedür erken döner. Yeni kayıt ve yeni durum geçmişi oluşmaz. CourseService API denetim satırı yine yazabilir.

### Dolu şubeye ikinci kayıt reddi

- **Amaç** Dolu şubeye ikinci kayıt reddi.
- **İstek** `PUT http://localhost:8080/api/academic/offerings/{{sunumDersId}}/students/{{ogrenciId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/students/{{ogrenciId}}`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumDersId`, `ogrenciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 409. Aşağıdaki değerler örnektir.

```json
{
  "error": "İşlem mevcut kayıtlarla veya veri kurallarıyla çakışıyor."
}
```
- **Olumsuz deneme** Kontenjanı dolu şubeye başka bir öğrenci kaydet. HTTP 409.

```json
{
  "error": "İşlem mevcut kayıtlarla veya veri kurallarıyla çakışıyor."
}
```
- **Java** `CourseController.enroll` → CourseService.enrollment → CatalogRepository.update.
- **SQL ve kayıt etkisi** sp_ogrenci_ders_kaydi, fn_aktif_ders_kaydi ve trg_ders_kaydi_gecmis. ogrenci_ders_kayit ve geçmiş INSERT.
- **Sunum notu** Bir kontenjanlı şubeye önce yeni öğrenciyi kaydet.

### Grup üyelerini listele

- **Amaç** Grup üyelerini listele.
- **İstek** `GET http://localhost:8080/api/academic/groups/{{sunumGrupId}}/members`. Postman karşılığı `{{baseUrl}}/api/academic/groups/{{sunumGrupId}}/members`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumGrupId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "kullanici_id": 2,
    "ad": "Emre",
    "soyad": "Öğretim",
    "yonetici": true
  },
  {
    "kullanici_id": 12,
    "ad": "Deniz",
    "soyad": "Sunum",
    "yonetici": false
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/groups/{{sunumGrupId}}/members"
}
```
- **Java** `CourseController.members` → AcademicAccess.course/requireRead → CatalogRepository.rows.
- **SQL ve kayıt etkisi** ders_grubu, acilan_ders ve fn_aktif_ders_kaydi. Öğretmen yönetici olarak döner.

### Haftalık ders programı oluştur

- **Amaç** Haftalık ders programı oluştur.
- **İstek** `POST http://localhost:8080/api/academic/offerings/{{sunumDersId}}/schedule`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/schedule`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `sunumDersId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "derslikId": {{derslikId}},
  "gun": "Pazar",
  "baslangic": "14:00",
  "bitis": "15:00"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "program_id": 7,
  "acilan_ders_id": 9,
  "derslik_id": 9,
  "gun": "Pazar",
  "baslangic_saati": "14:00:00",
  "bitis_saati": "15:00:00"
}
```
- **Olumsuz deneme** Aynı gün ve saati ikinci şubeye ekle. HTTP 409.

```json
{
  "error": "Haftalık programda derslik, akademisyen veya öğrenci çakışması var."
}
```
- **Java** `CourseController.schedule` → CourseService.schedule → CourseTimePolicy.checkSchedule → CatalogRepository.row; CourseEvent.
- **SQL ve kayıt etkisi** ders_programi ve akademik_bildirim_olayi INSERT. Ortak 41921 kilidi.
- **Sonraki adım için** `programId` ← `program_id`.

### Çakışan haftalık program reddi

- **Amaç** Çakışan haftalık program reddi.
- **İstek** `POST http://localhost:8080/api/academic/offerings/{{ikinciDersId}}/schedule`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{ikinciDersId}}/schedule`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `ikinciDersId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "derslikId": {{derslikId}},
  "gun": "Pazar",
  "baslangic": "14:00",
  "bitis": "15:00"
}
```
- **Beklenen sonuç** HTTP 409. Aşağıdaki değerler örnektir.

```json
{
  "error": "Haftalık programda derslik, akademisyen veya öğrenci çakışması var."
}
```
- **Olumsuz deneme** Aynı gün ve saati ikinci şubeye ekle. HTTP 409.

```json
{
  "error": "Haftalık programda derslik, akademisyen veya öğrenci çakışması var."
}
```
- **Java** `CourseController.schedule` → CourseService.schedule → CourseTimePolicy.checkSchedule → CatalogRepository.row; CourseEvent.
- **SQL ve kayıt etkisi** ders_programi ve akademik_bildirim_olayi INSERT. Ortak 41921 kilidi.

### Öğrencinin haftalık programı

- **Amaç** Öğrencinin haftalık programı.
- **İstek** `GET http://localhost:8080/api/academic/me/schedule?donem={{donemId}}`. Postman karşılığı `{{baseUrl}}/api/academic/me/schedule?donem={{donemId}}`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `donem={{donemId}}`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "program_id": 7,
    "acilan_ders_id": 9,
    "derslik_id": 9,
    "gun": "Pazar",
    "baslangic_saati": "14:00:00",
    "bitis_saati": "15:00:00",
    "ogrenci_id": 12,
    "donem_id": 9
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me/schedule"
}
```
- **Java** `CourseController.mySchedule` → CatalogRepository.rows → öğrenci View.
- **SQL ve kayıt etkisi** vw_ogrenci_ders_programi. Üyelik fn_aktif_ders_kaydi üzerinden.

### Akademisyenin haftalık programı

- **Amaç** Akademisyenin haftalık programı.
- **İstek** `GET http://localhost:8080/api/academic/me/schedule?donem={{donemId}}`. Postman karşılığı `{{baseUrl}}/api/academic/me/schedule?donem={{donemId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `donem={{donemId}}`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "program_id": 7,
    "acilan_ders_id": 9,
    "derslik_id": 9,
    "gun": "Pazar",
    "baslangic_saati": "14:00:00",
    "bitis_saati": "15:00:00",
    "akademisyen_id": 2,
    "donem_id": 9
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me/schedule"
}
```
- **Java** `CourseController.mySchedule` → CatalogRepository.rows → akademisyen View.
- **SQL ve kayıt etkisi** vw_akademisyen_ders_programi. Akademisyen kimliği JWT’den.

### Tarihli ders oturumu oluştur

- **Amaç** Tarihli ders oturumu oluştur.
- **İstek** `POST http://localhost:8080/api/academic/offerings/{{sunumDersId}}/sessions`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/sessions`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `sunumDersId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "derslikId": {{derslikId}},
  "baslangic": "{{sessionStart}}",
  "bitis": "{{sessionEnd}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "oturum_id": 13,
  "acilan_ders_id": 9,
  "derslik_id": 9,
  "baslangic": "2030-07-07T11:00:00Z",
  "bitis": "2030-07-07T12:00:00Z",
  "durum": "PLANLANDI",
  "neden": null,
  "degistiren_id": 2
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings/{{sunumDersId}}/sessions"
}
```
- **Java** `CourseController.createSession` → CourseService.createSession → CourseTimePolicy.checkSession → CatalogRepository.row.
- **SQL ve kayıt etkisi** ders_oturumu INSERT. Haftalık ders_programi kaydı farklıdır.
- **Sonraki adım için** `oturumId` ← `oturum_id`.

### Oturumu yapılacak olarak duyur

- **Amaç** Oturumu yapılacak olarak duyur.
- **İstek** `PATCH http://localhost:8080/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `sunumDersId`, `oturumId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "durum": "YAPILACAK",
  "neden": "Ders planlandığı saatte yapılacak."
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "oturum_id": 13,
  "acilan_ders_id": 9,
  "derslik_id": 9,
  "baslangic": "2030-07-07T11:00:00Z",
  "bitis": "2030-07-07T12:00:00Z",
  "durum": "YAPILACAK",
  "neden": "Ders planlandığı saatte yapılacak.",
  "degistiren_id": 2
}
```
- **Olumsuz deneme** İptal edilmiş oturumu tekrar planlama veya erteleme. HTTP 409.

```json
{
  "error": "Bu ders durumu geçişine izin verilmiyor."
}
```
- **Java** `CourseController.changeSession` → CourseService.changeSession → CourseTimePolicy (erteleme) → CatalogRepository; Observer CourseEvent.
- **SQL ve kayıt etkisi** ders_oturumu UPDATE. trg_ders_durum_gecmisi → geçmiş. Akademik_bildirim_olayi INSERT, Resource teslimi.
- **Sunum notu** Varsayılan PLANLANDI durumundan geçer ve DERS_YAPILACAK bildirimi oluşturur.

### Oturumu ertele

- **Amaç** Oturumu ertele.
- **İstek** `PATCH http://localhost:8080/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `sunumDersId`, `oturumId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "durum": "ERTELENDI",
  "neden": "Derslik değişikliği",
  "yeniOturum": {
    "derslikId": {{derslikId}},
    "baslangic": "{{shiftedStart}}",
    "bitis": "{{shiftedEnd}}"
  }
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "oturum_id": 13,
  "acilan_ders_id": 9,
  "derslik_id": 9,
  "baslangic": "2030-07-08T11:00:00Z",
  "bitis": "2030-07-08T12:00:00Z",
  "durum": "ERTELENDI",
  "neden": "Derslik değişikliği",
  "degistiren_id": 2
}
```
- **Olumsuz deneme** İptal edilmiş oturumu tekrar planlama veya erteleme. HTTP 409.

```json
{
  "error": "Bu ders durumu geçişine izin verilmiyor."
}
```
- **Java** `CourseController.changeSession` → CourseService.changeSession → CourseTimePolicy (erteleme) → CatalogRepository; Observer CourseEvent.
- **SQL ve kayıt etkisi** ders_oturumu UPDATE. trg_ders_durum_gecmisi → geçmiş. Akademik_bildirim_olayi INSERT, Resource teslimi.
- **Sunum notu** İptalden önce çalıştır. Erteleme aynı oturumun zamanını değiştirir.

### Oturumu iptal et

- **Amaç** Oturumu iptal et.
- **İstek** `PATCH http://localhost:8080/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `sunumDersId`, `oturumId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "durum": "IPTAL_EDILDI",
  "neden": "Sunum provası"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "oturum_id": 13,
  "acilan_ders_id": 9,
  "derslik_id": 9,
  "baslangic": "2030-07-07T11:00:00Z",
  "bitis": "2030-07-07T12:00:00Z",
  "durum": "IPTAL_EDILDI",
  "neden": "Sunum provası",
  "degistiren_id": 2
}
```
- **Olumsuz deneme** İptal edilmiş oturumu tekrar planlama veya erteleme. HTTP 409.

```json
{
  "error": "Bu ders durumu geçişine izin verilmiyor."
}
```
- **Java** `CourseController.changeSession` → CourseService.changeSession → CourseTimePolicy (erteleme) → CatalogRepository; Observer CourseEvent.
- **SQL ve kayıt etkisi** ders_oturumu UPDATE. trg_ders_durum_gecmisi → geçmiş. Akademik_bildirim_olayi INSERT, Resource teslimi.
- **Sunum notu** İptal terminal durumdur. Yeni öğrenci JWT’siyle STOMP bağlantısı veya aşağıdaki bildirim listesi kullanılır.

### Ders durum geçmişini getir

- **Amaç** Ders durum geçmişini getir.
- **İstek** `GET http://localhost:8080/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}/history`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}/history`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumDersId`, `oturumId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "gecmis_id": 16,
    "oturum_id": 13,
    "eski_durum": "PLANLANDI",
    "yeni_durum": "YAPILACAK",
    "eski_baslangic": "2030-07-07T11:00:00Z",
    "yeni_baslangic": "2030-07-07T11:00:00Z",
    "degistiren_id": 2,
    "zaman": "2026-12-13T12:00:00Z"
  },
  {
    "gecmis_id": 17,
    "oturum_id": 13,
    "eski_durum": "YAPILACAK",
    "yeni_durum": "ERTELENDI",
    "eski_baslangic": "2030-07-07T11:00:00Z",
    "yeni_baslangic": "2030-07-08T11:00:00Z",
    "degistiren_id": 2,
    "zaman": "2026-12-13T12:00:00Z"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings/{{sunumDersId}}/sessions/{{oturumId}}/history"
}
```
- **Java** `CourseController.sessionHistory` → CatalogRepository.rows → ders_durum_gecmisi JOIN ders_oturumu.
- **SQL ve kayıt etkisi** trg_ders_durum_gecmisi tarafından oluşturulan satırlar okunur.

### Ders iptali bildirimini al

- **Amaç** Ders iptali bildirimini al.
- **İstek** `GET http://localhost:8080/api/notifications`. Postman karşılığı `{{baseUrl}}/api/notifications`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "bildirimId": 24,
    "aliciKullaniciId": 4,
    "bildirimTipi": "DERS_IPTALI",
    "referansTipi": "DERS_IPTALI",
    "referansId": 13,
    "mesaj": "Bir ders oturumu iptal edildi.",
    "okunduMu": false,
    "olusturmaTarihi": "2026-12-13T12:00:00Z"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications"
}
```
- **Java** `NotificationController.getUserNotifications` → CourseEvent → AcademicNotificationRelay.academic/retry → InAppNotificationSender; NotificationRepository okur.
- **SQL ve kayıt etkisi** akademik_bildirim_olayi.teslim_zamani ve bildirim aynı teslim transaction’ında yazılır.
- **Sunum notu** Asenkron teslim için birkaç saniye sonra tekrar sorgula.

### Admin istatistiklerini görüntüle

- **Amaç** Admin istatistiklerini görüntüle.
- **İstek** `GET http://localhost:8080/api/academic/reports`. Postman karşılığı `{{baseUrl}}/api/academic/reports`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "kullanici": 7,
  "aktif": 7,
  "pasif": 0,
  "ogrenci": 4,
  "akademisyen": 2,
  "fakulte": 2,
  "bolum": 2,
  "sinif": 2,
  "acilan_ders": 4,
  "aktif_donem": 9,
  "grup": 4,
  "iptal": 1,
  "ertelenen": 0,
  "soru": 2,
  "duyuru": 1,
  "dokuman": 2,
  "anket": 1,
  "proje_ekip": 1,
  "talep": 1
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/reports"
}
```
- **Java** `ReportController.overview` → AcademicAccess.admin → CatalogRepository.row.
- **SQL ve kayıt etkisi** kullanıcı, rol, ders, oturum ve modül tablolarından COUNT.

### Kontenjan görünümünü getir

- **Amaç** Kontenjan görünümünü getir.
- **İstek** `GET http://localhost:8080/api/academic/reports/capacity`. Postman karşılığı `{{baseUrl}}/api/academic/reports/capacity`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "acilan_ders_id": 9,
    "kontenjan": 1,
    "kayitli": 1,
    "doluluk_yuzdesi": 100
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/reports/capacity"
}
```
- **Java** `ReportController.capacity` → CatalogRepository.mapped → ReportController.Capacity.
- **SQL ve kayıt etkisi** vw_ders_kontenjan salt okuma.

### Etkin öğrenci kaydı varken rol değişikliği reddi

- **Amaç** Etkin öğrenci kaydı varken rol değişikliği reddi.
- **İstek** `PUT http://localhost:8080/api/academic/users/{{kullaniciId}}/role`. Postman karşılığı `{{baseUrl}}/api/academic/users/{{kullaniciId}}/role`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "rol": "AKADEMISYEN",
  "profil": {
    "bolumId": {{bolumId}},
    "unvan": "Öğretim Görevlisi"
  }
}
```
- **Beklenen sonuç** HTTP 409. Aşağıdaki değerler örnektir.

```json
{
  "error": "Önce öğrencinin etkin ders ve sınıf kayıtlarını sonlandırın."
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 409.

```json
{
  "error": "Önce öğrencinin etkin ders ve sınıf kayıtlarını sonlandırın."
}
```
- **Java** `AccountController.changeRole` → AccountService.changeRole → yönetim ve akademik işlem kilitleri.
- **SQL ve kayıt etkisi** Aktif ders/sınıf referansı varsa kullanici_rol ve oturum değişmez.

### Yeni öğrencinin ders kaydını bitir

- **Amaç** Yeni öğrencinin ders kaydını bitir.
- **İstek** `DELETE http://localhost:8080/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`. Postman karşılığı `{{baseUrl}}/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `sunumDersId`, `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Boş gövde.
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/offerings/{{sunumDersId}}/students/{{kullaniciId}}"
}
```
- **Java** `CourseController.remove` → CourseService.enrollment → CatalogRepository.update.
- **SQL ve kayıt etkisi** sp_ogrenci_ders_kaydi; BIRAKTI, geçmiş kaydı tutulur.

### Öğrenci rolünü akademisyene değiştir

- **Amaç** Öğrenci rolünü akademisyene değiştir.
- **İstek** `PUT http://localhost:8080/api/academic/users/{{kullaniciId}}/role`. Postman karşılığı `{{baseUrl}}/api/academic/users/{{kullaniciId}}/role`.
- **Rol ve yetki** Yönetici, `Authorization: Bearer {{adminToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `kullaniciId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "rol": "AKADEMISYEN",
  "profil": {
    "bolumId": {{bolumId}},
    "unvan": "Öğretim Görevlisi",
    "ofisNo": "A-11"
  }
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "kullanici_id": 12,
  "okul_no_veya_sicil": "SUNUM-12",
  "ad": "Deniz",
  "soyad": "Yılmaz",
  "kurumsal_eposta": "sunum-12@demo.example",
  "aktif_mi": true,
  "bolum_id": 9,
  "danisman_id": null,
  "sinif_duzeyi": null,
  "giris_yili": null,
  "unvan": "Öğretim Görevlisi",
  "ofis_no": "A-11",
  "roller": [
    "AKADEMISYEN"
  ]
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/users/{{kullaniciId}}/role"
}
```
- **Java** `AccountController.changeRole` → AccountService.changeRole → InstructorProfileCreator → rol değişikliği ve oturum iptali.
- **SQL ve kayıt etkisi** akademisyen_profil oluşturulur. Kullanici_rol değişir. Oturumlar silinir ve denetim kaydı yazılır.
- **Sunum notu** Bu adım eski newStudentToken’ı geçersiz kılar. Daha önce bu kullanıcıya sınıf üyeliği yaptıysan onu da sonlandır.

### Rol değişimi öncesindeki JWT reddedilir

- **Amaç** Rol değişimi öncesindeki JWT reddedilir.
- **İstek** `GET http://localhost:8080/api/academic/me`. Postman karşılığı `{{baseUrl}}/api/academic/me`.
- **Rol ve yetki** Bu sunumda kayıt edilen öğrenci, `Authorization: Bearer {{newStudentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 401. Aşağıdaki değerler örnektir.

```json
{
  "status": 401,
  "error": "Unauthorized"
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized"
}
```
- **Java** `SecurityConfig.apiSecurity` → JwtService.authenticate → kullanici_oturum artık yok.
- **SQL ve kayıt etkisi** İptal edilen oturumdan iş kaydı oluşmaz.
