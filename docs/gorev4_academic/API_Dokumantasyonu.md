# Görev 4 · Academic REST API

Uçların gövde ve sorgu parametreleri çalışan uygulamada Swagger UI üzerinden görülebilir. Kimlik doğrulama gereken uçlara Bearer token gönderilir.

| Yöntem | Yol | Controller |
| --- | --- | --- |
| GET | `/api/academic/faculties` | `CatalogController` |
| POST | `/api/academic/faculties` | `CatalogController` |
| PUT | `/api/academic/faculties/{id}` | `CatalogController` |
| GET | `/api/academic/departments` | `CatalogController` |
| POST | `/api/academic/departments` | `CatalogController` |
| PUT | `/api/academic/departments/{id}` | `CatalogController` |
| GET | `/api/academic/departments/{id}/students` | `CatalogController` |
| GET | `/api/academic/departments/{id}/instructors` | `CatalogController` |
| GET | `/api/academic/classrooms` | `CatalogController` |
| POST | `/api/academic/classrooms` | `CatalogController` |
| PUT | `/api/academic/classrooms/{id}` | `CatalogController` |
| GET | `/api/academic/courses` | `CatalogController` |
| POST | `/api/academic/courses` | `CatalogController` |
| PUT | `/api/academic/courses/{id}` | `CatalogController` |
| GET | `/api/academic/semesters` | `CatalogController` |
| POST | `/api/academic/semesters` | `CatalogController` |
| PUT | `/api/academic/semesters/{id}/active` | `CatalogController` |
| GET | `/api/academic/classes` | `CatalogController` |
| POST | `/api/academic/classes` | `CatalogController` |
| PUT | `/api/academic/classes/{id}` | `CatalogController` |
| PUT | `/api/academic/classes/{id}/students/{student}` | `CatalogController` |
| DELETE | `/api/academic/classes/{id}/students/{student}` | `CatalogController` |
| GET | `/api/academic/classes/{id}/students` | `CatalogController` |
| GET | `/api/academic/classes/{id}/offerings` | `CatalogController` |
| GET | `/api/academic/classes/{id}/schedule` | `CatalogController` |
| GET | `/api/academic/offerings` | `CourseController` |
| POST | `/api/academic/offerings` | `CourseController` |
| GET | `/api/academic/offerings/{ders}` | `CourseController` |
| PUT | `/api/academic/offerings/{ders}` | `CourseController` |
| GET | `/api/academic/offerings/{ders}/students` | `CourseController` |
| PUT | `/api/academic/offerings/{ders}/students/{ogrenci}` | `CourseController` |
| DELETE | `/api/academic/offerings/{ders}/students/{ogrenci}` | `CourseController` |
| GET | `/api/academic/offerings/{ders}/students/{ogrenci}/history` | `CourseController` |
| GET | `/api/academic/me/offerings` | `CourseController` |
| GET | `/api/academic/me/schedule` | `CourseController` |
| GET | `/api/academic/groups/{grup}` | `CourseController` |
| GET | `/api/academic/groups/{grup}/members` | `CourseController` |
| GET | `/api/academic/groups/{grup}/membership` | `CourseController` |
| GET | `/api/academic/offerings/{ders}/schedule` | `CourseController` |
| POST | `/api/academic/offerings/{ders}/schedule` | `CourseController` |
| PUT | `/api/academic/offerings/{ders}/schedule/{id}` | `CourseController` |
| DELETE | `/api/academic/offerings/{ders}/schedule/{id}` | `CourseController` |
| POST | `/api/academic/offerings/{ders}/sessions` | `CourseController` |
| GET | `/api/academic/offerings/{ders}/sessions` | `CourseController` |
| PATCH | `/api/academic/offerings/{ders}/sessions/{id}` | `CourseController` |
| GET | `/api/academic/offerings/{ders}/sessions/{id}/history` | `CourseController` |
| GET | `/api/academic/reports` | `ReportController` |
| GET | `/api/academic/reports/capacity` | `ReportController` |
| GET | `/api/academic/reports/logins` | `ReportController` |
| GET | `/api/academic/reports/audit` | `ReportController` |
| GET | `/api/academic/reports/users` | `ReportController` |
| POST | `/api/auth/register` | `AccountController` |
| POST | `/api/auth/login` | `AccountController` |
| POST | `/api/auth/logout` | `AccountController` |
| GET | `/api/academic/me` | `AccountController` |
| PUT | `/api/academic/me` | `AccountController` |
| PUT | `/api/academic/me/password` | `AccountController` |
| POST | `/api/academic/users` | `AccountController` |
| GET | `/api/academic/users/{id}` | `AccountController` |
| PATCH | `/api/academic/users/{id}/activation` | `AccountController` |

## Örnek istek gövdeleri

- `POST /api/auth/register` için `sicil`, `ad`, `soyad`, `eposta`, `parola`, `bolumId`, `sinifDuzeyi` ve `girisYili` alanlarını gönderin. Admin aktivasyonu `PATCH /api/academic/users/{id}/activation?aktif=true` yoluyla yapılır.
- `POST /api/academic/offerings` için `dersId`, `donemId`, `akademisyenId`, `sube`, `kontenjan` ve varsa `sinifId` gönderin. Dönen `grup_id` Communication uçları içindir.
- `POST /api/academic/offerings/{ders}/schedule` örneği aşağıdadır. Günler `Pazartesi`, `Sali`, `Carsamba`, `Persembe`, `Cuma`, `Cumartesi`, `Pazar` değerlerini alır.

```json
{"derslikId":1,"gun":"Pazartesi","baslangic":"10:00","bitis":"11:50"}
```

- İptal için `PATCH /api/academic/offerings/{ders}/sessions/{id}` yoluna `{"durum":"IPTAL_EDILDI","neden":"Seminer"}` gönderin.
- Erteleme için aynı uçta `durum` değerini `ERTELENDI` yapın ve `yeniOturum` nesnesinde `derslikId`, ISO-8601 ofsetli `baslangic` ve `bitis` gönderin.

## İkinci aşamada eklenen uçlar

| Yöntem | Yol | Yetki ve gövde | Başarı |
| --- | --- | --- | --- |
| PUT | `/api/academic/users/{id}/role` | Yönetici. `rol` ve gerekiyorsa `profil` | 200, güncel profil |
| PATCH | `/api/academic/me/instructor-profile` | Akademisyen. `ofisNo` | 200, güncel profil |

Rol değişikliğinde kendi hesabını değiştirme 400, engelleyen etkin ders veya sınıf bağı 409 döndürür. Hedef rol daha önceki bir profili kullanabiliyorsa `profil` gönderilmez. Başarılı rol değişikliğinde hedef hesabın eski JWT’leri geçersiz hale gelir.

[Rol ve profil için Postman istekleri](Postman_Canli_Sunum_Rehberi.md)
