# Görev 3 · Interaction veritabanı

7 tablo. [ER diyagramı](diagrams/ER.svg) · [Veritabanı şeması](../../database/complete_schema.sql)

## SQL nesneleri

- `CREATE UNIQUE INDEX uq_anket_secenek_anket_metin`
- `CREATE UNIQUE INDEX uq_proje_ekip_ders_ad`
- `CREATE UNIQUE INDEX uq_proje_ekip_uye_lider`
- `CREATE INDEX idx_anket_ders_bitis`
- `CREATE INDEX idx_anket_oy_anket_secenek`
- `CREATE INDEX idx_talep_ogrenci_tarih`
- `CREATE INDEX idx_talep_ders_durum`
- `CREATE INDEX idx_talep_gecmis_talep`
- `CREATE INDEX idx_proje_ekip_ders`
- `CREATE INDEX idx_proje_ekip_uye_ogrenci`

### `anket`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `anket_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `olusturan_id` | `bigint` | Hayır |
| `soru_metni` | `varchar` | Hayır |
| `aciklama` | `text` | Evet |
| `bitis_zamani` | `timestamptz` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `anket_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `anket_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `anket_anket_id_not_null` · `NOT NULL anket_id`
- `anket_bitis_zamani_not_null` · `NOT NULL bitis_zamani`
- `anket_olusturan_id_fkey` · `FOREIGN KEY (olusturan_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `anket_olusturan_id_not_null` · `NOT NULL olusturan_id`
- `anket_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `anket_pkey` · `PRIMARY KEY (anket_id)`
- `anket_soru_metni_not_null` · `NOT NULL soru_metni`
- `ck_anket_bitis_sonra` · `CHECK ((bitis_zamani >= olusturma_tarihi))`
- `ck_anket_soru_dolu` · `CHECK ((length(btrim((soru_metni)::text)) > 0))`

### `anket_oy`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `oy_id` | `bigint` | Hayır |
| `anket_id` | `bigint` | Hayır |
| `secenek_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `oy_tarihi` | `timestamptz` | Hayır |

- `anket_oy_anket_id_not_null` · `NOT NULL anket_id`
- `anket_oy_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `anket_oy_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `anket_oy_oy_id_not_null` · `NOT NULL oy_id`
- `anket_oy_oy_tarihi_not_null` · `NOT NULL oy_tarihi`
- `anket_oy_pkey` · `PRIMARY KEY (oy_id)`
- `anket_oy_secenek_id_not_null` · `NOT NULL secenek_id`
- `fk_anket_oy_anket` · `FOREIGN KEY (anket_id) REFERENCES anket(anket_id) ON DELETE CASCADE`
- `fk_anket_oy_secenek_anket` · `FOREIGN KEY (secenek_id, anket_id) REFERENCES anket_secenek(secenek_id, anket_id) ON DELETE CASCADE`
- `uk_anket_oy_anket_kullanici` · `UNIQUE (anket_id, kullanici_id)`

### `anket_secenek`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `secenek_id` | `bigint` | Hayır |
| `anket_id` | `bigint` | Hayır |
| `secenek_metni` | `varchar` | Hayır |
| `sira` | `smallint` | Hayır |

- `anket_secenek_anket_id_fkey` · `FOREIGN KEY (anket_id) REFERENCES anket(anket_id) ON DELETE CASCADE`
- `anket_secenek_anket_id_not_null` · `NOT NULL anket_id`
- `anket_secenek_pkey` · `PRIMARY KEY (secenek_id)`
- `anket_secenek_secenek_id_not_null` · `NOT NULL secenek_id`
- `anket_secenek_secenek_metni_not_null` · `NOT NULL secenek_metni`
- `anket_secenek_sira_not_null` · `NOT NULL sira`
- `ck_anket_secenek_metin_dolu` · `CHECK ((length(btrim((secenek_metni)::text)) > 0))`
- `ck_anket_secenek_sira` · `CHECK ((sira > 0))`
- `uk_anket_secenek_anket_sira` · `UNIQUE (anket_id, sira)`
- `uk_anket_secenek_id_anket` · `UNIQUE (secenek_id, anket_id)`

### `proje_ekip`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `ekip_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `olusturan_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |
| `kontenjan` | `integer` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `ck_proje_ekip_ad_dolu` · `CHECK ((length(btrim((ad)::text)) > 0))`
- `ck_proje_ekip_kontenjan` · `CHECK (((kontenjan >= 2) AND (kontenjan <= 8)))`
- `proje_ekip_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `proje_ekip_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `proje_ekip_ad_not_null` · `NOT NULL ad`
- `proje_ekip_ekip_id_not_null` · `NOT NULL ekip_id`
- `proje_ekip_kontenjan_not_null` · `NOT NULL kontenjan`
- `proje_ekip_olusturan_id_fkey` · `FOREIGN KEY (olusturan_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `proje_ekip_olusturan_id_not_null` · `NOT NULL olusturan_id`
- `proje_ekip_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `proje_ekip_pkey` · `PRIMARY KEY (ekip_id)`
- `uk_proje_ekip_id_ders` · `UNIQUE (ekip_id, acilan_ders_id)`

### `proje_ekip_uye`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `uye_id` | `bigint` | Hayır |
| `ekip_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `ogrenci_id` | `bigint` | Hayır |
| `ekip_rolu` | `varchar` | Hayır |
| `katilma_tarihi` | `timestamptz` | Hayır |

- `ck_proje_ekip_uye_rol_dolu` · `CHECK ((length(btrim((ekip_rolu)::text)) > 0))`
- `fk_proje_ekip_uye_ekip` · `FOREIGN KEY (ekip_id, acilan_ders_id) REFERENCES proje_ekip(ekip_id, acilan_ders_id) ON DELETE CASCADE`
- `proje_ekip_uye_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `proje_ekip_uye_ekip_id_not_null` · `NOT NULL ekip_id`
- `proje_ekip_uye_ekip_rolu_not_null` · `NOT NULL ekip_rolu`
- `proje_ekip_uye_katilma_tarihi_not_null` · `NOT NULL katilma_tarihi`
- `proje_ekip_uye_ogrenci_id_fkey` · `FOREIGN KEY (ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE RESTRICT`
- `proje_ekip_uye_ogrenci_id_not_null` · `NOT NULL ogrenci_id`
- `proje_ekip_uye_pkey` · `PRIMARY KEY (uye_id)`
- `proje_ekip_uye_uye_id_not_null` · `NOT NULL uye_id`
- `uk_proje_ekip_uye_ders_ogrenci` · `UNIQUE (acilan_ders_id, ogrenci_id)`
- `uk_proje_ekip_uye_ekip_ogrenci` · `UNIQUE (ekip_id, ogrenci_id)`

### `talep`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `talep_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `ogrenci_id` | `bigint` | Hayır |
| `talep_tipi` | `varchar` | Hayır |
| `baslik` | `varchar` | Hayır |
| `aciklama` | `text` | Hayır |
| `durum` | `varchar` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |
| `guncelleme_tarihi` | `timestamptz` | Hayır |

- `ck_talep_baslik_dolu` · `CHECK ((length(btrim((baslik)::text)) > 0))`
- `ck_talep_durum` · `CHECK (((durum)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'IN_REVIEW'::character varying, 'RESOLVED'::character varying])::text[])))`
- `ck_talep_tipi` · `CHECK (((talep_tipi)::text = ANY ((ARRAY['REQUEST'::character varying, 'COMPLAINT'::character varying])::text[])))`
- `talep_aciklama_not_null` · `NOT NULL aciklama`
- `talep_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `talep_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `talep_baslik_not_null` · `NOT NULL baslik`
- `talep_durum_not_null` · `NOT NULL durum`
- `talep_guncelleme_tarihi_not_null` · `NOT NULL guncelleme_tarihi`
- `talep_ogrenci_id_fkey` · `FOREIGN KEY (ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE RESTRICT`
- `talep_ogrenci_id_not_null` · `NOT NULL ogrenci_id`
- `talep_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `talep_pkey` · `PRIMARY KEY (talep_id)`
- `talep_talep_id_not_null` · `NOT NULL talep_id`
- `talep_talep_tipi_not_null` · `NOT NULL talep_tipi`

### `talep_durum_gecmis`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `gecmis_id` | `bigint` | Hayır |
| `talep_id` | `bigint` | Hayır |
| `eski_durum` | `varchar` | Evet |
| `yeni_durum` | `varchar` | Hayır |
| `degistiren_id` | `bigint` | Evet |
| `zaman_damgasi` | `timestamptz` | Hayır |

- `ck_tdg_degisim` · `CHECK (((eski_durum IS NULL) OR ((eski_durum)::text <> (yeni_durum)::text)))`
- `ck_tdg_eski_durum` · `CHECK (((eski_durum IS NULL) OR ((eski_durum)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'IN_REVIEW'::character varying, 'RESOLVED'::character varying])::text[]))))`
- `ck_tdg_yeni_durum` · `CHECK (((yeni_durum)::text = ANY ((ARRAY['SUBMITTED'::character varying, 'IN_REVIEW'::character varying, 'RESOLVED'::character varying])::text[])))`
- `talep_durum_gecmis_degistiren_id_fkey` · `FOREIGN KEY (degistiren_id) REFERENCES kullanici(kullanici_id) ON DELETE SET NULL`
- `talep_durum_gecmis_gecmis_id_not_null` · `NOT NULL gecmis_id`
- `talep_durum_gecmis_pkey` · `PRIMARY KEY (gecmis_id)`
- `talep_durum_gecmis_talep_id_fkey` · `FOREIGN KEY (talep_id) REFERENCES talep(talep_id) ON DELETE CASCADE`
- `talep_durum_gecmis_talep_id_not_null` · `NOT NULL talep_id`
- `talep_durum_gecmis_yeni_durum_not_null` · `NOT NULL yeni_durum`
- `talep_durum_gecmis_zaman_damgasi_not_null` · `NOT NULL zaman_damgasi`

## Nesnelerin uygulamadaki kullanımı

Yapı B’nin Interaction uzantısı anket, talep ve ekip tablolarını, kısıtlarını ve indekslerini tanımlar. Talep geçişi Java State, uygunluk Chain ve ekip kurulumu Builder üzerinden yürür. Akademik üyelik ortak `fn_aktif_ders_kaydi` fonksiyonundan okunur. `uk_anket_oy_anket_kullanici` çift oyu, `uk_proje_ekip_uye_ders_ogrenci` aynı dersteki ikinci üyeliği engeller.

## Canlı SQL ile önce ve sonra

[pgAdmin sorguları](Canli_SQL_Sorgulari.sql). Sayısal örnekleri canlı istekten dönen kimliklerle değiştirin. Aynı SELECT’i yazma isteğinden önce ve sonra çalıştırın. Nesne tanımlarını PostgreSQL Object Browser veya dosyanın sonundaki pg_get_* sorgularıyla açın.

Bu modülde Java’dan kullanılan ortak PostgreSQL üyelik fonksiyonu Academic’e aittir. Yerel anket, talep ve ekip yazımlarında PostgreSQL FK, CHECK ve UNIQUE kısıtlarıyla birlikte JPA transaction’ları kullanılır. Örneğin ilk oy öncesi anket_oy boş, ilk oydan sonra bir satır, ikinci isteğin reddinden sonra aynı bir satır görülür. Talep geçmişi State döngüsünden, ekip doluluğu kilitli servis üzerinden üretilir.

[Academic SQL nesneleri](../gorev4_academic/Veritabani_Dokumantasyonu.md)

