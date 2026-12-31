# Görev 4 · Academic veritabanı

24 tablo. [ER diyagramı](diagrams/ER.svg) · [Veritabanı şeması](../../database/complete_schema.sql)

## SQL nesneleri

- `CREATE UNIQUE INDEX uq_aktif_donem`
- `CREATE INDEX idx_kullanici_oturum_kullanici`
- `CREATE INDEX idx_ders_oturum_baslangic`
- `CREATE INDEX idx_program_ders_gun`
- `CREATE INDEX idx_ders_durum_gecmis_oturum`
- `CREATE INDEX idx_ogrenci_profil_bolum`
- `CREATE INDEX idx_ogrenci_profil_danisman`
- `CREATE INDEX idx_acilan_ders_donem`
- `CREATE INDEX idx_acilan_ders_akademisyen`
- `CREATE INDEX idx_ders_kayit_ders_durum`
- `CREATE INDEX idx_denetim_hedef`
- `CREATE FUNCTION fn_aktif_ders_kaydi`
- `CREATE OR REPLACE FUNCTION fn_ders_aktif_ogrencileri`
- `CREATE FUNCTION fn_ders_grubu_olustur`
- `CREATE TRIGGER trg_ders_grubu`
- `CREATE FUNCTION fn_ders_kaydi_gecmis`
- `CREATE TRIGGER trg_ders_kaydi_gecmis`
- `CREATE PROCEDURE sp_ogrenci_ders_kaydi`
- `CREATE FUNCTION fn_ders_durum_gecmisi`
- `CREATE TRIGGER trg_ders_durum_gecmisi`
- `CREATE VIEW vw_aktif_ders_kayitlari`
- `CREATE VIEW vw_ders_kontenjan`
- `CREATE VIEW vw_ogrenci_ders_programi`
- `CREATE VIEW vw_akademisyen_ders_programi`

### `acilan_ders`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `acilan_ders_id` | `bigint` | Hayır |
| `ders_id` | `bigint` | Hayır |
| `donem_id` | `bigint` | Hayır |
| `akademisyen_id` | `bigint` | Hayır |
| `sube_kodu` | `varchar` | Hayır |
| `kontenjan` | `integer` | Hayır |
| `aktif_mi` | `boolean` | Hayır |
| `sinif_id` | `bigint` | Evet |

- `acilan_ders_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `acilan_ders_akademisyen_id_fkey` · `FOREIGN KEY (akademisyen_id) REFERENCES akademisyen_profil(kullanici_id) ON DELETE RESTRICT`
- `acilan_ders_akademisyen_id_not_null` · `NOT NULL akademisyen_id`
- `acilan_ders_aktif_mi_not_null` · `NOT NULL aktif_mi`
- `acilan_ders_ders_id_donem_id_sube_kodu_key` · `UNIQUE (ders_id, donem_id, sube_kodu)`
- `acilan_ders_ders_id_fkey` · `FOREIGN KEY (ders_id) REFERENCES ders(ders_id) ON DELETE RESTRICT`
- `acilan_ders_ders_id_not_null` · `NOT NULL ders_id`
- `acilan_ders_donem_id_fkey` · `FOREIGN KEY (donem_id) REFERENCES akademik_donem(donem_id) ON DELETE RESTRICT`
- `acilan_ders_donem_id_not_null` · `NOT NULL donem_id`
- `acilan_ders_kontenjan_check` · `CHECK ((kontenjan > 0))`
- `acilan_ders_kontenjan_not_null` · `NOT NULL kontenjan`
- `acilan_ders_pkey` · `PRIMARY KEY (acilan_ders_id)`
- `acilan_ders_sinif_id_fkey` · `FOREIGN KEY (sinif_id) REFERENCES akademik_sinif(sinif_id)`
- `acilan_ders_sube_kodu_not_null` · `NOT NULL sube_kodu`

### `akademik_donem`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `donem_id` | `bigint` | Hayır |
| `yil` | `smallint` | Hayır |
| `donem_tipi` | `varchar` | Hayır |
| `aktif_mi` | `boolean` | Hayır |

- `akademik_donem_aktif_mi_not_null` · `NOT NULL aktif_mi`
- `akademik_donem_donem_id_not_null` · `NOT NULL donem_id`
- `akademik_donem_donem_tipi_check` · `CHECK (((donem_tipi)::text = ANY ((ARRAY['Guz'::character varying, 'Bahar'::character varying, 'Yaz'::character varying])::text[])))`
- `akademik_donem_donem_tipi_not_null` · `NOT NULL donem_tipi`
- `akademik_donem_pkey` · `PRIMARY KEY (donem_id)`
- `akademik_donem_yil_check` · `CHECK ((yil >= 2000))`
- `akademik_donem_yil_donem_tipi_key` · `UNIQUE (yil, donem_tipi)`
- `akademik_donem_yil_not_null` · `NOT NULL yil`

### `akademik_sinif`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `sinif_id` | `bigint` | Hayır |
| `bolum_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |
| `duzey` | `smallint` | Hayır |
| `danisman_id` | `bigint` | Evet |

- `akademik_sinif_ad_not_null` · `NOT NULL ad`
- `akademik_sinif_bolum_id_ad_key` · `UNIQUE (bolum_id, ad)`
- `akademik_sinif_bolum_id_fkey` · `FOREIGN KEY (bolum_id) REFERENCES bolum(bolum_id)`
- `akademik_sinif_bolum_id_not_null` · `NOT NULL bolum_id`
- `akademik_sinif_danisman_id_fkey` · `FOREIGN KEY (danisman_id) REFERENCES akademisyen_profil(kullanici_id)`
- `akademik_sinif_duzey_check` · `CHECK (((duzey >= 1) AND (duzey <= 8)))`
- `akademik_sinif_duzey_not_null` · `NOT NULL duzey`
- `akademik_sinif_pkey` · `PRIMARY KEY (sinif_id)`
- `akademik_sinif_sinif_id_not_null` · `NOT NULL sinif_id`

### `akademisyen_profil`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kullanici_id` | `bigint` | Hayır |
| `bolum_id` | `bigint` | Hayır |
| `unvan` | `varchar` | Hayır |
| `ofis_no` | `varchar` | Evet |

- `akademisyen_profil_bolum_id_fkey` · `FOREIGN KEY (bolum_id) REFERENCES bolum(bolum_id) ON DELETE RESTRICT`
- `akademisyen_profil_bolum_id_not_null` · `NOT NULL bolum_id`
- `akademisyen_profil_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `akademisyen_profil_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `akademisyen_profil_pkey` · `PRIMARY KEY (kullanici_id)`
- `akademisyen_profil_unvan_not_null` · `NOT NULL unvan`

### `bolum`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `bolum_id` | `bigint` | Hayır |
| `fakulte_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |
| `bolum_kodu` | `varchar` | Hayır |

- `bolum_ad_not_null` · `NOT NULL ad`
- `bolum_bolum_id_not_null` · `NOT NULL bolum_id`
- `bolum_bolum_kodu_key` · `UNIQUE (bolum_kodu)`
- `bolum_bolum_kodu_not_null` · `NOT NULL bolum_kodu`
- `bolum_fakulte_id_fkey` · `FOREIGN KEY (fakulte_id) REFERENCES fakulte(fakulte_id) ON DELETE RESTRICT`
- `bolum_fakulte_id_not_null` · `NOT NULL fakulte_id`
- `bolum_pkey` · `PRIMARY KEY (bolum_id)`

### `denetim_kaydi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `log_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Evet |
| `islem_tipi` | `varchar` | Hayır |
| `hedef_tablo` | `varchar` | Hayır |
| `hedef_id` | `bigint` | Evet |
| `eski_deger_json` | `jsonb` | Evet |
| `yeni_deger_json` | `jsonb` | Evet |
| `zaman_damgasi` | `timestamptz` | Hayır |

- `denetim_kaydi_hedef_tablo_not_null` · `NOT NULL hedef_tablo`
- `denetim_kaydi_islem_tipi_not_null` · `NOT NULL islem_tipi`
- `denetim_kaydi_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE SET NULL`
- `denetim_kaydi_log_id_not_null` · `NOT NULL log_id`
- `denetim_kaydi_pkey` · `PRIMARY KEY (log_id)`
- `denetim_kaydi_zaman_damgasi_not_null` · `NOT NULL zaman_damgasi`

### `ders`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `ders_id` | `bigint` | Hayır |
| `bolum_id` | `bigint` | Hayır |
| `ders_kodu` | `varchar` | Hayır |
| `ders_adi` | `varchar` | Hayır |
| `kredi` | `smallint` | Hayır |
| `akts` | `smallint` | Hayır |

- `ders_akts_check` · `CHECK ((akts >= 0))`
- `ders_akts_not_null` · `NOT NULL akts`
- `ders_bolum_id_fkey` · `FOREIGN KEY (bolum_id) REFERENCES bolum(bolum_id) ON DELETE RESTRICT`
- `ders_bolum_id_not_null` · `NOT NULL bolum_id`
- `ders_ders_adi_not_null` · `NOT NULL ders_adi`
- `ders_ders_id_not_null` · `NOT NULL ders_id`
- `ders_ders_kodu_key` · `UNIQUE (ders_kodu)`
- `ders_ders_kodu_not_null` · `NOT NULL ders_kodu`
- `ders_kredi_check` · `CHECK ((kredi >= 0))`
- `ders_kredi_not_null` · `NOT NULL kredi`
- `ders_pkey` · `PRIMARY KEY (ders_id)`

### `ders_durum_gecmisi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `gecmis_id` | `bigint` | Hayır |
| `oturum_id` | `bigint` | Hayır |
| `eski_durum` | `varchar` | Hayır |
| `yeni_durum` | `varchar` | Hayır |
| `eski_baslangic` | `timestamptz` | Hayır |
| `yeni_baslangic` | `timestamptz` | Hayır |
| `degistiren_id` | `bigint` | Evet |
| `zaman` | `timestamptz` | Hayır |

- `ders_durum_gecmisi_degistiren_id_fkey` · `FOREIGN KEY (degistiren_id) REFERENCES kullanici(kullanici_id)`
- `ders_durum_gecmisi_eski_baslangic_not_null` · `NOT NULL eski_baslangic`
- `ders_durum_gecmisi_eski_durum_not_null` · `NOT NULL eski_durum`
- `ders_durum_gecmisi_gecmis_id_not_null` · `NOT NULL gecmis_id`
- `ders_durum_gecmisi_oturum_id_fkey` · `FOREIGN KEY (oturum_id) REFERENCES ders_oturumu(oturum_id)`
- `ders_durum_gecmisi_oturum_id_not_null` · `NOT NULL oturum_id`
- `ders_durum_gecmisi_pkey` · `PRIMARY KEY (gecmis_id)`
- `ders_durum_gecmisi_yeni_baslangic_not_null` · `NOT NULL yeni_baslangic`
- `ders_durum_gecmisi_yeni_durum_not_null` · `NOT NULL yeni_durum`
- `ders_durum_gecmisi_zaman_not_null` · `NOT NULL zaman`

### `ders_grubu`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `grup_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |

- `ders_grubu_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `ders_grubu_acilan_ders_id_key` · `UNIQUE (acilan_ders_id)`
- `ders_grubu_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `ders_grubu_ad_not_null` · `NOT NULL ad`
- `ders_grubu_grup_id_not_null` · `NOT NULL grup_id`
- `ders_grubu_pkey` · `PRIMARY KEY (grup_id)`

### `ders_kayit_gecmisi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `gecmis_id` | `bigint` | Hayır |
| `kayit_id` | `bigint` | Hayır |
| `eski_durum` | `varchar` | Evet |
| `yeni_durum` | `varchar` | Hayır |
| `zaman` | `timestamptz` | Hayır |

- `ders_kayit_gecmisi_gecmis_id_not_null` · `NOT NULL gecmis_id`
- `ders_kayit_gecmisi_kayit_id_fkey` · `FOREIGN KEY (kayit_id) REFERENCES ogrenci_ders_kayit(kayit_id)`
- `ders_kayit_gecmisi_kayit_id_not_null` · `NOT NULL kayit_id`
- `ders_kayit_gecmisi_pkey` · `PRIMARY KEY (gecmis_id)`
- `ders_kayit_gecmisi_yeni_durum_not_null` · `NOT NULL yeni_durum`
- `ders_kayit_gecmisi_zaman_not_null` · `NOT NULL zaman`

### `ders_oturumu`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `oturum_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `derslik_id` | `bigint` | Hayır |
| `baslangic` | `timestamptz` | Hayır |
| `bitis` | `timestamptz` | Hayır |
| `durum` | `varchar` | Hayır |
| `neden` | `text` | Evet |
| `degistiren_id` | `bigint` | Evet |

- `ders_oturumu_acilan_ders_id_baslangic_key` · `UNIQUE (acilan_ders_id, baslangic)`
- `ders_oturumu_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id)`
- `ders_oturumu_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `ders_oturumu_baslangic_not_null` · `NOT NULL baslangic`
- `ders_oturumu_bitis_not_null` · `NOT NULL bitis`
- `ders_oturumu_check` · `CHECK ((bitis > baslangic))`
- `ders_oturumu_degistiren_id_fkey` · `FOREIGN KEY (degistiren_id) REFERENCES kullanici(kullanici_id)`
- `ders_oturumu_derslik_id_fkey` · `FOREIGN KEY (derslik_id) REFERENCES derslik(derslik_id)`
- `ders_oturumu_derslik_id_not_null` · `NOT NULL derslik_id`
- `ders_oturumu_durum_check` · `CHECK (((durum)::text = ANY ((ARRAY['PLANLANDI'::character varying, 'YAPILACAK'::character varying, 'IPTAL_EDILDI'::character varying, 'ERTELENDI'::character varying, 'TAMAMLANDI'::character varying])::text[])))`
- `ders_oturumu_durum_not_null` · `NOT NULL durum`
- `ders_oturumu_oturum_id_not_null` · `NOT NULL oturum_id`
- `ders_oturumu_pkey` · `PRIMARY KEY (oturum_id)`

### `ders_programi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `program_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `derslik_id` | `bigint` | Hayır |
| `gun` | `varchar` | Hayır |
| `baslangic_saati` | `time` | Hayır |
| `bitis_saati` | `time` | Hayır |

- `ders_programi_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `ders_programi_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `ders_programi_baslangic_saati_not_null` · `NOT NULL baslangic_saati`
- `ders_programi_bitis_saati_not_null` · `NOT NULL bitis_saati`
- `ders_programi_check` · `CHECK ((bitis_saati > baslangic_saati))`
- `ders_programi_derslik_id_fkey` · `FOREIGN KEY (derslik_id) REFERENCES derslik(derslik_id) ON DELETE RESTRICT`
- `ders_programi_derslik_id_not_null` · `NOT NULL derslik_id`
- `ders_programi_gun_check` · `CHECK (((gun)::text = ANY ((ARRAY['Pazartesi'::character varying, 'Sali'::character varying, 'Carsamba'::character varying, 'Persembe'::character varying, 'Cuma'::character varying, 'Cumartesi'::character varying, 'Pazar'::character varying])::text[])))`
- `ders_programi_gun_not_null` · `NOT NULL gun`
- `ders_programi_pkey` · `PRIMARY KEY (program_id)`
- `ders_programi_program_id_not_null` · `NOT NULL program_id`

### `derslik`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `derslik_id` | `bigint` | Hayır |
| `bina_adi` | `varchar` | Hayır |
| `oda_kodu` | `varchar` | Hayır |
| `kapasite` | `integer` | Hayır |

- `derslik_bina_adi_not_null` · `NOT NULL bina_adi`
- `derslik_bina_adi_oda_kodu_key` · `UNIQUE (bina_adi, oda_kodu)`
- `derslik_derslik_id_not_null` · `NOT NULL derslik_id`
- `derslik_kapasite_check` · `CHECK ((kapasite > 0))`
- `derslik_kapasite_not_null` · `NOT NULL kapasite`
- `derslik_oda_kodu_not_null` · `NOT NULL oda_kodu`
- `derslik_pkey` · `PRIMARY KEY (derslik_id)`

### `fakulte`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `fakulte_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |

- `fakulte_ad_key` · `UNIQUE (ad)`
- `fakulte_ad_not_null` · `NOT NULL ad`
- `fakulte_fakulte_id_not_null` · `NOT NULL fakulte_id`
- `fakulte_pkey` · `PRIMARY KEY (fakulte_id)`

### `giris_gecmisi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `giris_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Evet |
| `basarili` | `boolean` | Hayır |
| `zaman` | `timestamptz` | Hayır |

- `giris_gecmisi_basarili_not_null` · `NOT NULL basarili`
- `giris_gecmisi_giris_id_not_null` · `NOT NULL giris_id`
- `giris_gecmisi_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE SET NULL`
- `giris_gecmisi_pkey` · `PRIMARY KEY (giris_id)`
- `giris_gecmisi_zaman_not_null` · `NOT NULL zaman`

### `kullanici`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kullanici_id` | `bigint` | Hayır |
| `okul_no_veya_sicil` | `varchar` | Hayır |
| `ad` | `varchar` | Hayır |
| `soyad` | `varchar` | Hayır |
| `kurumsal_eposta` | `varchar` | Hayır |
| `sifre_hash` | `text` | Hayır |
| `aktif_mi` | `boolean` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `kullanici_ad_not_null` · `NOT NULL ad`
- `kullanici_aktif_mi_not_null` · `NOT NULL aktif_mi`
- `kullanici_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `kullanici_kurumsal_eposta_key` · `UNIQUE (kurumsal_eposta)`
- `kullanici_kurumsal_eposta_not_null` · `NOT NULL kurumsal_eposta`
- `kullanici_okul_no_veya_sicil_key` · `UNIQUE (okul_no_veya_sicil)`
- `kullanici_okul_no_veya_sicil_not_null` · `NOT NULL okul_no_veya_sicil`
- `kullanici_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `kullanici_pkey` · `PRIMARY KEY (kullanici_id)`
- `kullanici_sifre_hash_not_null` · `NOT NULL sifre_hash`
- `kullanici_soyad_not_null` · `NOT NULL soyad`

### `kullanici_oturum`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `oturum_id` | `uuid` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `son_tarih` | `timestamptz` | Hayır |

- `kullanici_oturum_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `kullanici_oturum_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `kullanici_oturum_oturum_id_not_null` · `NOT NULL oturum_id`
- `kullanici_oturum_pkey` · `PRIMARY KEY (oturum_id)`
- `kullanici_oturum_son_tarih_not_null` · `NOT NULL son_tarih`

### `kullanici_rol`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kullanici_id` | `bigint` | Hayır |
| `rol_id` | `bigint` | Hayır |
| `atanma_tarihi` | `timestamptz` | Hayır |

- `kullanici_rol_atanma_tarihi_not_null` · `NOT NULL atanma_tarihi`
- `kullanici_rol_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `kullanici_rol_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `kullanici_rol_pkey` · `PRIMARY KEY (kullanici_id, rol_id)`
- `kullanici_rol_rol_id_fkey` · `FOREIGN KEY (rol_id) REFERENCES rol(rol_id) ON DELETE RESTRICT`
- `kullanici_rol_rol_id_not_null` · `NOT NULL rol_id`

### `ogrenci_ders_kayit`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kayit_id` | `bigint` | Hayır |
| `ogrenci_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `kayit_tarihi` | `timestamptz` | Hayır |
| `durum` | `varchar` | Hayır |

- `ogrenci_ders_kayit_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `ogrenci_ders_kayit_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `ogrenci_ders_kayit_durum_check` · `CHECK (((durum)::text = ANY ((ARRAY['AKTIF'::character varying, 'BIRAKTI'::character varying, 'TAMAMLANDI'::character varying])::text[])))`
- `ogrenci_ders_kayit_durum_not_null` · `NOT NULL durum`
- `ogrenci_ders_kayit_kayit_id_not_null` · `NOT NULL kayit_id`
- `ogrenci_ders_kayit_kayit_tarihi_not_null` · `NOT NULL kayit_tarihi`
- `ogrenci_ders_kayit_ogrenci_id_acilan_ders_id_key` · `UNIQUE (ogrenci_id, acilan_ders_id)`
- `ogrenci_ders_kayit_ogrenci_id_fkey` · `FOREIGN KEY (ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE CASCADE`
- `ogrenci_ders_kayit_ogrenci_id_not_null` · `NOT NULL ogrenci_id`
- `ogrenci_ders_kayit_pkey` · `PRIMARY KEY (kayit_id)`

### `ogrenci_profil`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kullanici_id` | `bigint` | Hayır |
| `bolum_id` | `bigint` | Hayır |
| `danisman_id` | `bigint` | Evet |
| `sinif_duzeyi` | `smallint` | Hayır |
| `gno` | `numeric` | Evet |
| `giris_yili` | `smallint` | Evet |

- `ogrenci_profil_bolum_id_fkey` · `FOREIGN KEY (bolum_id) REFERENCES bolum(bolum_id) ON DELETE RESTRICT`
- `ogrenci_profil_bolum_id_not_null` · `NOT NULL bolum_id`
- `ogrenci_profil_danisman_id_fkey` · `FOREIGN KEY (danisman_id) REFERENCES akademisyen_profil(kullanici_id) ON DELETE SET NULL`
- `ogrenci_profil_giris_yili_check` · `CHECK ((giris_yili >= 2000))`
- `ogrenci_profil_gno_check` · `CHECK (((gno >= 0.00) AND (gno <= 4.00)))`
- `ogrenci_profil_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `ogrenci_profil_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `ogrenci_profil_pkey` · `PRIMARY KEY (kullanici_id)`
- `ogrenci_profil_sinif_duzeyi_check` · `CHECK (((sinif_duzeyi >= 1) AND (sinif_duzeyi <= 8)))`
- `ogrenci_profil_sinif_duzeyi_not_null` · `NOT NULL sinif_duzeyi`

### `rol`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `rol_id` | `bigint` | Hayır |
| `rol_adi` | `varchar` | Hayır |

- `rol_pkey` · `PRIMARY KEY (rol_id)`
- `rol_rol_adi_key` · `UNIQUE (rol_adi)`
- `rol_rol_adi_not_null` · `NOT NULL rol_adi`
- `rol_rol_id_not_null` · `NOT NULL rol_id`

### `sinif_ogrenci`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `sinif_id` | `bigint` | Hayır |
| `ogrenci_id` | `bigint` | Hayır |

- `sinif_ogrenci_ogrenci_id_fkey` · `FOREIGN KEY (ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE CASCADE`
- `sinif_ogrenci_ogrenci_id_key` · `UNIQUE (ogrenci_id)`
- `sinif_ogrenci_ogrenci_id_not_null` · `NOT NULL ogrenci_id`
- `sinif_ogrenci_pkey` · `PRIMARY KEY (sinif_id, ogrenci_id)`
- `sinif_ogrenci_sinif_id_fkey` · `FOREIGN KEY (sinif_id) REFERENCES akademik_sinif(sinif_id) ON DELETE CASCADE`
- `sinif_ogrenci_sinif_id_not_null` · `NOT NULL sinif_id`

### `akademik_bildirim_olayi`

| Kolon | Tip | İşlev |
| --- | --- | --- |
| `olay_id` | bigint | PK |
| `acilan_ders_id` | bigint | Açılan ders FK |
| `referans_id` | bigint | Oturum, program kimliği |
| `tip` | varchar(40) | Olay türü |
| `baslik` | varchar(150) | Kullanıcıya gösterilen başlık |
| `mesaj` | text | Bildirim içeriği |
| `olusturma_zamani` | timestamptz | İş olayının kalıcılaştırıldığı zaman |
| `teslim_zamani` | timestamptz | Bildirimlerle birlikte commit edilen teslim zamanı |

`idx_akademik_bildirim_bekleyen` yalnızca teslim edilmeyen olayları indeksler. `AcademicNotificationRelay` kilitli satırları atlayarak işlem başına en çok 25 olayı alır. Bildirim yazma hatasında teslim işareti de geri alınır.

## Nesnelerin uygulamadaki kullanımı

| Nesne | Kullanım | Örnek |
| --- | --- | --- |
| `fn_aktif_ders_kaydi` | Etkin ders, kullanıcı ve öğrenci kayıt durumunu birlikte kontrol eder. AcademicAccess ve Interaction kullanır. | `select fn_aktif_ders_kaydi(1,4)` |
| `fn_ders_aktif_ogrencileri` | Bir açılan dersin bildirim alıcılarını döndürür. | `select * from fn_ders_aktif_ogrencileri(1)` |
| `sp_ogrenci_ders_kaydi` | Kayıt değişikliklerini kilitler, kontenjanı ve haftalık programı denetler. CourseService çağırır. | `call sp_ogrenci_ders_kaydi(1,4,true)` |
| `trg_ders_grubu` | Açılan ders eklenince bir iletişim grubu üretir. | Açılan ders API’sini çağırın. |
| `trg_ders_kaydi_gecmis` | Kayıt geçişini saklar. | Kayıt ekleyip kaldırın. |
| `trg_ders_durum_gecmisi` | Tarih veya oturum durumunun değişimini denetim için yazar. | Bir oturumu erteleyin. |
| `vw_aktif_ders_kayitlari` | Dersin etkin öğrencilerini listeler. | `select * from vw_aktif_ders_kayitlari` |
| `vw_ders_kontenjan` | Kontenjan, etkin kayıt sayısı ve doluluğu verir. | `select * from vw_ders_kontenjan` |
| `vw_ogrenci_ders_programi`, `vw_akademisyen_ders_programi` | Öğrenci veya öğretim elemanının haftalık takvimini verir. | `GET /api/academic/me/schedule` |

## Canlı SQL ile önce ve sonra

[pgAdmin sorguları](Canli_SQL_Sorgulari.sql). Sayısal örnekleri canlı istekten dönen kimliklerle değiştirin. Aynı SELECT’i yazma isteğinden önce ve sonra çalıştırın. Nesne tanımlarını PostgreSQL Object Browser veya dosyanın sonundaki pg_get_* sorgularıyla açın.

### `sp_ogrenci_ders_kaydi`

p_ders bigint, p_ogrenci bigint ve p_aktif boolean alır. CourseService.enrollment → CatalogRepository.update bu prosedürü çağırır. Kayıt öncesi p_ders=9 ve p_ogrenci=12 için satır yoktur. İlk PUT sonrası durum AKTIF, tekrar PUT sonrası aynı kayit_id, DELETE sonrası BIRAKTI olur. Öğrenci ve fiziksel şube bilgisi, kapasite ve çakışma sorgularıyla ortak kilidin içindedir. SQL’de olması yarışı Java ön kontrolüne bırakmamasını sağlar.

```sql
CREATE PROCEDURE sp_ogrenci_ders_kaydi(p_ders bigint,p_ogrenci bigint,p_aktif boolean)
LANGUAGE plpgsql AS $$
DECLARE
    ders acilan_ders%ROWTYPE;
BEGIN
    PERFORM pg_advisory_xact_lock(41921);
    SELECT * INTO STRICT ders FROM acilan_ders WHERE acilan_ders_id=p_ders FOR UPDATE;
    IF NOT p_aktif THEN
        UPDATE ogrenci_ders_kayit SET durum='BIRAKTI'
            WHERE acilan_ders_id=p_ders AND ogrenci_id=p_ogrenci AND durum='AKTIF';
        RETURN;
    END IF;
    IF NOT ders.aktif_mi OR NOT EXISTS(SELECT 1 FROM kullanici u JOIN ogrenci_profil p USING(kullanici_id)
        WHERE u.kullanici_id=p_ogrenci AND u.aktif_mi) THEN
        RAISE EXCEPTION 'Ders veya öğrenci pasif.' USING ERRCODE='23514';
    END IF;
    IF fn_aktif_ders_kaydi(p_ders,p_ogrenci) THEN RETURN; END IF;
    IF (SELECT count(*) FROM ogrenci_ders_kayit WHERE acilan_ders_id=p_ders AND durum='AKTIF') >= ders.kontenjan THEN
        RAISE EXCEPTION 'Ders kontenjanı dolu.' USING ERRCODE='23514';
    END IF;
    IF EXISTS (
        SELECT 1 FROM ders_programi p JOIN ders_programi diger ON diger.gun=p.gun
        JOIN ogrenci_ders_kayit k ON k.acilan_ders_id=diger.acilan_ders_id
        JOIN acilan_ders d ON d.acilan_ders_id=k.acilan_ders_id
        WHERE p.acilan_ders_id=p_ders AND k.ogrenci_id=p_ogrenci AND k.durum='AKTIF'
          AND d.aktif_mi AND d.donem_id=ders.donem_id AND diger.acilan_ders_id<>p_ders
          AND p.baslangic_saati<diger.bitis_saati AND diger.baslangic_saati<p.bitis_saati
    ) THEN RAISE EXCEPTION 'Öğrencinin ders programı çakışıyor.' USING ERRCODE='23514'; END IF;
    INSERT INTO ogrenci_ders_kayit(acilan_ders_id,ogrenci_id) VALUES(p_ders,p_ogrenci)
        ON CONFLICT(ogrenci_id,acilan_ders_id) DO UPDATE SET durum='AKTIF',kayit_tarihi=now();
END $$;
```

### `fn_aktif_ders_kaydi`

p_ders ve p_ogrenci bigint alır. Acilan_ders, ogrenci_ders_kayit ve kullanici etkinliğini birlikte sınar. Kayıttan önce false, etkin kayıttan sonra true, ayrılışta false. AcademicAccess.enrolled ve JdbcAcademicLookup bu sonucu kullanır. SQL View’ları da aynı iş kuralını paylaşır.

```sql
CREATE FUNCTION fn_aktif_ders_kaydi(p_ders bigint,p_ogrenci bigint) RETURNS boolean
LANGUAGE sql STABLE AS $$
    SELECT EXISTS (SELECT 1 FROM ogrenci_ders_kayit k JOIN acilan_ders d USING (acilan_ders_id)
      JOIN kullanici u ON u.kullanici_id=k.ogrenci_id
      WHERE k.acilan_ders_id=p_ders AND k.ogrenci_id=p_ogrenci AND k.durum='AKTIF' AND d.aktif_mi AND u.aktif_mi);
$$;
```

### `fn_ders_aktif_ogrencileri`

Açılan ders için bigint alır ve ogrenci_id satırları döndürür. Önce öğrenci listede yok, derse kaydolduktan sonra listede. AcademicAccess.recipients, Communication ve Resource olaylarında bu fonksiyonu kullanır.

```sql
CREATE OR REPLACE FUNCTION fn_ders_aktif_ogrencileri(p_acilan_ders_id bigint)
RETURNS TABLE (ogrenci_id bigint) LANGUAGE sql STABLE AS $$
    SELECT k.ogrenci_id FROM ogrenci_ders_kayit k
    WHERE k.acilan_ders_id=p_acilan_ders_id AND fn_aktif_ders_kaydi(p_acilan_ders_id,k.ogrenci_id);
$$;
```

### `trg_ders_grubu`

Parametre yok. acilan_ders INSERT sonrası, NEW.acilan_ders_id ve ders kodundan grup üretir. Önce eşleşme yok, sonra acilan_ders_id=9 için tek grup. CourseService.open şube eklediğinde dolaylı tetiklenir. Şube ve grubu aynı transaction’a bağlar.

```sql
CREATE TRIGGER trg_ders_grubu AFTER INSERT ON acilan_ders FOR EACH ROW EXECUTE FUNCTION fn_ders_grubu_olustur();
```

### `fn_ders_grubu_olustur`

Trigger fonksiyonu NEW şubeyi okur. ders → ders_grubu ilişkisini yazar ve NEW döndürür. Aynı örnekte önce şubenin grubu yokken INSERT sonrası grupla birlikte commit edilir.

```sql
CREATE FUNCTION fn_ders_grubu_olustur() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO ders_grubu(acilan_ders_id,ad) VALUES(NEW.acilan_ders_id,
        (SELECT ders_kodu FROM ders WHERE ders_id=NEW.ders_id) || ' / ' || NEW.sube_kodu);
    RETURN NEW;
END $$;
```

### `trg_ders_kaydi_gecmis`

ogrenci_ders_kayit INSERT veya durum UPDATE sonrası çalışır. Satır ilk kez etkin olduğunda NULL → AKTIF, ayrılınca AKTIF → BIRAKTI geçmişi yazılır. Değişmeyen durumda ek geçmiş oluşmaz. CourseService.enrollment bu tetikleyiciyi prosedür aracılığıyla işletir.

```sql
CREATE TRIGGER trg_ders_kaydi_gecmis AFTER INSERT OR UPDATE OF durum ON ogrenci_ders_kayit
FOR EACH ROW EXECUTE FUNCTION fn_ders_kaydi_gecmis();
```

### `fn_ders_kaydi_gecmis`

Parametre yok. NEW/OLD durumlarıyla ders_kayit_gecmisi yazar.

```sql
CREATE FUNCTION fn_ders_kaydi_gecmis() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='INSERT' OR NEW.durum IS DISTINCT FROM OLD.durum THEN
        INSERT INTO ders_kayit_gecmisi(kayit_id,eski_durum,yeni_durum)
        VALUES(NEW.kayit_id, CASE WHEN TG_OP='UPDATE' THEN OLD.durum END, NEW.durum);
    END IF;
    RETURN NEW;
END $$;
```

### `trg_ders_durum_gecmisi`

Parametre yok. ders_oturumu UPDATE sonrasında durum veya başlangıç zamanı değişmişse tetiklenir. Önce tarihli oturum PLANLANDI, sonra ERTELENDI ve tek geçmiş satırı. CourseService.changeSession tek UPDATE yaptığı için iki ayrı tarih/durum satırı üretilmez.

```sql
CREATE TRIGGER trg_ders_durum_gecmisi AFTER UPDATE ON ders_oturumu FOR EACH ROW
WHEN (OLD.durum IS DISTINCT FROM NEW.durum OR OLD.baslangic IS DISTINCT FROM NEW.baslangic)
EXECUTE FUNCTION fn_ders_durum_gecmisi();
```

### `fn_ders_durum_gecmisi`

Trigger fonksiyonu OLD/NEW ile oturum ID, önceki ve yeni zaman/durum ve işlemi yapan kişiyi ders_durum_gecmisi tablosuna yazar. Ders iptalinde ERTELENDI → IPTAL_EDILDI örneği görünür.

```sql
CREATE FUNCTION fn_ders_durum_gecmisi() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO ders_durum_gecmisi(oturum_id,eski_durum,yeni_durum,eski_baslangic,yeni_baslangic,degistiren_id)
    VALUES(NEW.oturum_id,OLD.durum,NEW.durum,OLD.baslangic,NEW.baslangic,NEW.degistiren_id);
    RETURN NEW;
END $$;
```

### `vw_ders_kontenjan`

Açılan ders ve kayıtları birleştirir. Önce kontenjan=1, kayitli=0 ve doluluk_yuzdesi=0. İlk kayıttan sonra 1 ve yüzde 100. ReportController.capacity ve şube sorguları ortak sayımı kullanır.

```sql
CREATE VIEW vw_ders_kontenjan AS SELECT d.acilan_ders_id,d.kontenjan,count(k.kayit_id) kayitli,
    round(count(k.kayit_id)*100.0/d.kontenjan,2) doluluk_yuzdesi
FROM acilan_ders d LEFT JOIN ogrenci_ders_kayit k ON k.acilan_ders_id=d.acilan_ders_id AND k.durum='AKTIF'
GROUP BY d.acilan_ders_id;
```

### `vw_aktif_ders_kayitlari`

Etkin kayıt fonksiyonunu kullanarak öğrencileri filtreler. Önce kayıt yoktur, AKTIF kayıtta satır görünür, BIRAKTI sonrası kaybolur. CourseController.students bu görünümden yararlanır.

```sql
CREATE VIEW vw_aktif_ders_kayitlari AS SELECT k.* FROM ogrenci_ders_kayit k
WHERE fn_aktif_ders_kaydi(k.acilan_ders_id,k.ogrenci_id);
```

### `vw_ogrenci_ders_programi`

Etkin üyeliği haftalık plan ve dönem ile birleştirir. Derse kayıt sonrasında uygun program listede görünür. CourseController.mySchedule öğrenci rolünde bunu okur.

```sql
CREATE VIEW vw_ogrenci_ders_programi AS
SELECT k.ogrenci_id,d.donem_id,p.* FROM vw_aktif_ders_kayitlari k
JOIN ders_programi p USING(acilan_ders_id) JOIN acilan_ders d USING(acilan_ders_id);
```

### `vw_akademisyen_ders_programi`

Akademisyenin kimliğine göre etkin şubelerin programını döndürür. Plan oluşturulmadan önce satır yok, sonra dersliğin ve saatlerin satırı döner. CourseController.mySchedule akademisyen rolünde bunu okur.

```sql
CREATE VIEW vw_akademisyen_ders_programi AS
SELECT d.akademisyen_id,d.donem_id,p.* FROM ders_programi p JOIN acilan_ders d USING(acilan_ders_id) WHERE d.aktif_mi;
```

