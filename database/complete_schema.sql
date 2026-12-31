-- Boş PostgreSQL veritabanında tek sefer çalıştırın.
BEGIN;

-- gorev4_academic/01_tablolar.sql
CREATE TABLE fakulte (
    fakulte_id      BIGSERIAL PRIMARY KEY,
    ad              VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE bolum (
    bolum_id        BIGSERIAL PRIMARY KEY,
    fakulte_id      BIGINT NOT NULL REFERENCES fakulte(fakulte_id) ON DELETE RESTRICT,
    ad              VARCHAR(150) NOT NULL,
    bolum_kodu      VARCHAR(20) NOT NULL UNIQUE
);


CREATE TABLE kullanici (
    kullanici_id        BIGSERIAL PRIMARY KEY,
    okul_no_veya_sicil  VARCHAR(30) NOT NULL UNIQUE,
    ad                  VARCHAR(80) NOT NULL,
    soyad               VARCHAR(80) NOT NULL,
    kurumsal_eposta     VARCHAR(150) NOT NULL UNIQUE,
    sifre_hash          TEXT NOT NULL,
    aktif_mi            BOOLEAN NOT NULL DEFAULT TRUE,
    olusturma_tarihi    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE rol (
    rol_id          BIGSERIAL PRIMARY KEY,
    rol_adi         VARCHAR(40) NOT NULL UNIQUE
);


CREATE TABLE kullanici_rol (
    kullanici_id    BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    rol_id          BIGINT NOT NULL REFERENCES rol(rol_id) ON DELETE RESTRICT,
    atanma_tarihi   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (kullanici_id, rol_id)
);


CREATE TABLE akademisyen_profil (
    kullanici_id    BIGINT PRIMARY KEY REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    bolum_id        BIGINT NOT NULL REFERENCES bolum(bolum_id) ON DELETE RESTRICT,
    unvan           VARCHAR(60) NOT NULL,
    ofis_no         VARCHAR(30)
);


CREATE TABLE ogrenci_profil (
    kullanici_id    BIGINT PRIMARY KEY REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    bolum_id        BIGINT NOT NULL REFERENCES bolum(bolum_id) ON DELETE RESTRICT,
    danisman_id     BIGINT REFERENCES akademisyen_profil(kullanici_id) ON DELETE SET NULL,
    sinif_duzeyi    SMALLINT NOT NULL CHECK (sinif_duzeyi BETWEEN 1 AND 8),
    gno             NUMERIC(3,2) CHECK (gno >= 0.00 AND gno <= 4.00)
);


CREATE TABLE akademik_donem (
    donem_id        BIGSERIAL PRIMARY KEY,
    yil             SMALLINT NOT NULL CHECK (yil >= 2000),
    donem_tipi      VARCHAR(15) NOT NULL CHECK (donem_tipi IN ('Guz', 'Bahar', 'Yaz')),
    aktif_mi        BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (yil, donem_tipi)
);


CREATE TABLE derslik (
    derslik_id      BIGSERIAL PRIMARY KEY,
    bina_adi        VARCHAR(100) NOT NULL,
    oda_kodu        VARCHAR(30) NOT NULL,
    kapasite        INT NOT NULL CHECK (kapasite > 0),
    UNIQUE (bina_adi, oda_kodu)
);

------------------------------------------------


CREATE TABLE ders (
    ders_id         BIGSERIAL PRIMARY KEY,
    bolum_id        BIGINT NOT NULL REFERENCES bolum(bolum_id) ON DELETE RESTRICT,
    ders_kodu       VARCHAR(25) NOT NULL UNIQUE,
    ders_adi        VARCHAR(150) NOT NULL,
    kredi           SMALLINT NOT NULL CHECK (kredi >= 0),
    akts            SMALLINT NOT NULL CHECK (akts >= 0)
);


CREATE TABLE acilan_ders (
    acilan_ders_id      BIGSERIAL PRIMARY KEY,
    ders_id             BIGINT NOT NULL REFERENCES ders(ders_id) ON DELETE RESTRICT,
    donem_id            BIGINT NOT NULL REFERENCES akademik_donem(donem_id) ON DELETE RESTRICT,
    akademisyen_id      BIGINT NOT NULL REFERENCES akademisyen_profil(kullanici_id) ON DELETE RESTRICT,
    sube_kodu           VARCHAR(10) NOT NULL,
    kontenjan           INT NOT NULL DEFAULT 60 CHECK (kontenjan > 0),
    UNIQUE (ders_id, donem_id, sube_kodu)
);


CREATE TABLE ders_programi (
    program_id          BIGSERIAL PRIMARY KEY,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    derslik_id          BIGINT NOT NULL REFERENCES derslik(derslik_id) ON DELETE RESTRICT,
    gun                 VARCHAR(15) NOT NULL CHECK (gun IN ('Pazartesi', 'Sali', 'Carsamba', 'Persembe', 'Cuma', 'Cumartesi', 'Pazar')),
    baslangic_saati     TIME NOT NULL,
    bitis_saati         TIME NOT NULL,
    CHECK (bitis_saati > baslangic_saati)
);


CREATE TABLE ogrenci_ders_kayit (
    kayit_id            BIGSERIAL PRIMARY KEY,
    ogrenci_id          BIGINT NOT NULL REFERENCES ogrenci_profil(kullanici_id) ON DELETE CASCADE,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    kayit_tarihi        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    durum               VARCHAR(20) NOT NULL DEFAULT 'AKTIF' CHECK (durum IN ('AKTIF', 'BIRAKTI', 'TAMAMLANDI')),
    UNIQUE (ogrenci_id, acilan_ders_id)
);



-----------------------------------------------------


CREATE TABLE denetim_kaydi (
    log_id              BIGSERIAL PRIMARY KEY,
    kullanici_id        BIGINT REFERENCES kullanici(kullanici_id) ON DELETE SET NULL,
    islem_tipi          VARCHAR(30) NOT NULL,
    hedef_tablo         VARCHAR(80) NOT NULL,
    hedef_id            BIGINT,
    eski_deger_json     JSONB,
    yeni_deger_json     JSONB,
    zaman_damgasi       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

------------------------------------------------
-- Etkileşim Servisi (Spring: interaction-service) tabloları
-- anket, anket_secenek, anket_oy, talep, talep_durum_gecmis, proje_ekip, proje_ekip_uye
------------------------------------------------

-- 1) ANKET
-- ---------------------------------------------------------------------


-- gorev1_communication/01_tablolar.sql
CREATE TABLE soru (
    soru_id             BIGSERIAL PRIMARY KEY,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    yazar_ogrenci_id    BIGINT NOT NULL REFERENCES ogrenci_profil(kullanici_id) ON DELETE RESTRICT,
    baslik              VARCHAR(250) NOT NULL,
    icerik              TEXT NOT NULL,
    anonim_mi           BOOLEAN NOT NULL DEFAULT FALSE,
    takma_ad            VARCHAR(60),
    durum               VARCHAR(20) NOT NULL DEFAULT 'ACIK' CHECK (durum IN ('ACIK', 'CEVAPLANDI', 'KAPALI', 'GIZLENDI')),
    olusturma_tarihi    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE soru_etiket (
    etiket_id           BIGSERIAL PRIMARY KEY,
    etiket_adi          VARCHAR(40) NOT NULL UNIQUE
);


CREATE TABLE soru_etiket_iliski (
    soru_id             BIGINT NOT NULL REFERENCES soru(soru_id) ON DELETE CASCADE,
    etiket_id           BIGINT NOT NULL REFERENCES soru_etiket(etiket_id) ON DELETE RESTRICT,
    PRIMARY KEY (soru_id, etiket_id)
);


CREATE TABLE cevap (
    cevap_id            BIGSERIAL PRIMARY KEY,
    soru_id             BIGINT NOT NULL REFERENCES soru(soru_id) ON DELETE CASCADE,
    yazar_kullanici_id  BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT,
    icerik              TEXT NOT NULL,
    resmi_cevap_mi      BOOLEAN NOT NULL DEFAULT FALSE,
    onaylandi_mi        BOOLEAN NOT NULL DEFAULT FALSE,
    olusturma_tarihi    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE soru_oylama (
    oy_id               BIGSERIAL PRIMARY KEY,
    soru_id             BIGINT NOT NULL REFERENCES soru(soru_id) ON DELETE CASCADE,
    kullanici_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    oy_tipi             SMALLINT NOT NULL CHECK (oy_tipi IN (-1, 1)),
    UNIQUE (soru_id, kullanici_id)
);


CREATE TABLE cevap_oylama (
    oy_id               BIGSERIAL PRIMARY KEY,
    cevap_id            BIGINT NOT NULL REFERENCES cevap(cevap_id) ON DELETE CASCADE,
    kullanici_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    faydali_mi          BOOLEAN NOT NULL,
    UNIQUE (cevap_id, kullanici_id)
);


CREATE TABLE benzer_soru_eslesme (
    eslesme_id              BIGSERIAL PRIMARY KEY,
    kaynak_soru_id          BIGINT NOT NULL REFERENCES soru(soru_id) ON DELETE CASCADE,
    hedef_soru_id           BIGINT NOT NULL REFERENCES soru(soru_id) ON DELETE CASCADE,
    benzerlik_skoru         NUMERIC(5,4) NOT NULL CHECK (benzerlik_skoru >= 0.0000 AND benzerlik_skoru <= 1.0000),
    algoritma_versiyonu     VARCHAR(40) NOT NULL,
    kullanici_onayladi_mi   BOOLEAN,
    CHECK (kaynak_soru_id <> hedef_soru_id),
    UNIQUE (kaynak_soru_id, hedef_soru_id)
);

----------------------------------------------------

-- Doküman ve Dönem Başı Not Paylaşımı

CREATE TABLE ders_duyuru (
    duyuru_id           BIGSERIAL PRIMARY KEY,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    olusturan_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT,
    duyuru_tipi         VARCHAR(25) NOT NULL CHECK (duyuru_tipi IN ('Ders Iptali', 'Telafi Dersi', 'Genel')),
    baslik              VARCHAR(200) NOT NULL,
    icerik              TEXT NOT NULL,
    olusturma_tarihi    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);



-- gorev2_resource/01_tablolar.sql
CREATE TABLE dokuman_kategori (
    kategori_id         BIGSERIAL PRIMARY KEY,
    ad                  VARCHAR(60) NOT NULL UNIQUE
);


CREATE TABLE dokuman (
    dokuman_id          BIGSERIAL PRIMARY KEY,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    yukleyen_id         BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT,
    kategori_id         BIGINT NOT NULL REFERENCES dokuman_kategori(kategori_id) ON DELETE RESTRICT,
    baslik              VARCHAR(200) NOT NULL,
    aciklama            TEXT,
    onay_durumu         VARCHAR(20) NOT NULL DEFAULT 'BEKLIYOR' CHECK (onay_durumu IN ('BEKLIYOR', 'ONAYLANDI', 'REDDEDILDI')),
    yuklenme_tarihi     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE dokuman_versiyon (
    versiyon_id         BIGSERIAL PRIMARY KEY,
    dokuman_id          BIGINT NOT NULL REFERENCES dokuman(dokuman_id) ON DELETE CASCADE,
    versiyon_no         INT NOT NULL CHECK (versiyon_no > 0),
    dosya_yolu          TEXT NOT NULL,
    dosya_boyutu        BIGINT NOT NULL CHECK (dosya_boyutu > 0),
    mime_tipi           VARCHAR(100) NOT NULL,
    checksum            VARCHAR(128) NOT NULL,
    UNIQUE (dokuman_id, versiyon_no)
);


CREATE TABLE dokuman_indirme_log (
    log_id              BIGSERIAL PRIMARY KEY,
    dokuman_id          BIGINT NOT NULL REFERENCES dokuman(dokuman_id) ON DELETE CASCADE,
    kullanici_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    indirme_tarihi      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE dokuman_raporlama (
    rapor_id            BIGSERIAL PRIMARY KEY,
    dokuman_id          BIGINT NOT NULL REFERENCES dokuman(dokuman_id) ON DELETE CASCADE,
    raporlayan_id       BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    sebep               TEXT NOT NULL,
    durum               VARCHAR(20) NOT NULL DEFAULT 'ACIK' CHECK (durum IN ('ACIK', 'INCELENIYOR', 'COZULDU', 'REDDEDILDI'))
);

-- Sınav ve Zamanlanmış Cevap Anahtarı

CREATE TABLE sinav (
    sinav_id            BIGSERIAL PRIMARY KEY,
    acilan_ders_id      BIGINT NOT NULL REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE,
    sinav_turu          VARCHAR(25) NOT NULL CHECK (sinav_turu IN ('Vize', 'Final', 'Butunleme', 'Quiz')),
    sinav_tarihi        TIMESTAMPTZ NOT NULL,
    derslik_id          BIGINT REFERENCES derslik(derslik_id) ON DELETE SET NULL
);


CREATE TABLE cevap_anahtari (
    anahtar_id              BIGSERIAL PRIMARY KEY,
    sinav_id                BIGINT NOT NULL REFERENCES sinav(sinav_id) ON DELETE CASCADE,
    yukleyen_akademisyen_id BIGINT NOT NULL REFERENCES akademisyen_profil(kullanici_id) ON DELETE RESTRICT,
    dosya_yolu              TEXT NOT NULL,
    aciklama                TEXT
);


CREATE TABLE yayin_zamanlama (
    zamanlama_id            BIGSERIAL PRIMARY KEY,
    anahtar_id              BIGINT NOT NULL UNIQUE REFERENCES cevap_anahtari(anahtar_id) ON DELETE CASCADE,
    planlanan_yayin_zamani  TIMESTAMPTZ NOT NULL,
    yayinlandi_mi           BOOLEAN NOT NULL DEFAULT FALSE,
    gerceklesen_yayin_zamani TIMESTAMPTZ
);


CREATE TABLE sinav_itiraz_talebi (
    itiraz_id           BIGSERIAL PRIMARY KEY,
    sinav_id            BIGINT NOT NULL REFERENCES sinav(sinav_id) ON DELETE CASCADE,
    ogrenci_id          BIGINT NOT NULL REFERENCES ogrenci_profil(kullanici_id) ON DELETE CASCADE,
    soru_no             VARCHAR(20),
    aciklama            TEXT NOT NULL,
    durum               VARCHAR(20) NOT NULL DEFAULT 'BEKLIYOR' CHECK (durum IN ('BEKLIYOR', 'KABUL', 'RED'))
);

-- Ders İptal Duyuruları, Bildirim ve Denetim Kaydı

CREATE TABLE ders_iptal_detay (
    iptal_id            BIGSERIAL PRIMARY KEY,
    duyuru_id           BIGINT NOT NULL UNIQUE REFERENCES ders_duyuru(duyuru_id) ON DELETE CASCADE,
    iptal_edilen_tarih  TIMESTAMPTZ NOT NULL,
    iptal_nedeni        TEXT,
    telafi_tarihi       TIMESTAMPTZ,
    telafi_derslik_id   BIGINT REFERENCES derslik(derslik_id) ON DELETE SET NULL
);


CREATE TABLE bildirim (
    bildirim_id         BIGSERIAL PRIMARY KEY,
    alici_kullanici_id  BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    bildirim_tipi       VARCHAR(40) NOT NULL,
    referans_tipi       VARCHAR(40),
    referans_id         BIGINT,
    mesaj               TEXT NOT NULL,
    okundu_mu           BOOLEAN NOT NULL DEFAULT FALSE,
    olusturma_tarihi    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE bildirim_tercih (
    tercih_id           BIGSERIAL PRIMARY KEY,
    kullanici_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    bildirim_tipi       VARCHAR(40) NOT NULL,
    push_aktif          BOOLEAN NOT NULL DEFAULT TRUE,
    eposta_aktif        BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (kullanici_id, bildirim_tipi)
);


CREATE TABLE cihaz_token (
    token_id            BIGSERIAL PRIMARY KEY,
    kullanici_id        BIGINT NOT NULL REFERENCES kullanici(kullanici_id) ON DELETE CASCADE,
    fcm_token           TEXT NOT NULL UNIQUE,
    platform            VARCHAR(15) NOT NULL CHECK (platform IN ('ANDROID', 'IOS', 'WEB')),
    son_guncelleme      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);



-- gorev3_interaction/01_tablolar.sql
CREATE TABLE anket (
    anket_id          BIGSERIAL    PRIMARY KEY,
    acilan_ders_id    BIGINT       NOT NULL REFERENCES acilan_ders (acilan_ders_id) ON DELETE CASCADE,
    olusturan_id      BIGINT       NOT NULL REFERENCES kullanici (kullanici_id) ON DELETE RESTRICT,
    soru_metni        VARCHAR(255) NOT NULL,
    aciklama          TEXT,
    bitis_zamani      TIMESTAMPTZ  NOT NULL,
    olusturma_tarihi  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_anket_soru_dolu    CHECK (length(btrim(soru_metni)) > 0),
    CONSTRAINT ck_anket_bitis_sonra  CHECK (bitis_zamani >= olusturma_tarihi)
);


CREATE TABLE anket_secenek (
    secenek_id     BIGSERIAL    PRIMARY KEY,
    anket_id       BIGINT       NOT NULL REFERENCES anket (anket_id) ON DELETE CASCADE,
    secenek_metni  VARCHAR(255) NOT NULL,
    sira           SMALLINT     NOT NULL,
    CONSTRAINT ck_anket_secenek_metin_dolu CHECK (length(btrim(secenek_metni)) > 0),
    CONSTRAINT ck_anket_secenek_sira       CHECK (sira > 0),
    CONSTRAINT uk_anket_secenek_anket_sira UNIQUE (anket_id, sira),
    -- anket_oy'daki bileşik FK'nin hedefi: "seçenek bu ankete aittir" kuralını DB seviyesinde garanti eder
    CONSTRAINT uk_anket_secenek_id_anket   UNIQUE (secenek_id, anket_id)
);
-- Aynı ankette aynı seçenek metni (büyük/küçük harf ve boşluk duyarsız) iki kez olamaz
CREATE UNIQUE INDEX uq_anket_secenek_anket_metin ON anket_secenek (anket_id, lower(btrim(secenek_metni)));


CREATE TABLE anket_oy (
    oy_id         BIGSERIAL   PRIMARY KEY,
    anket_id      BIGINT      NOT NULL,
    secenek_id    BIGINT      NOT NULL,
    kullanici_id  BIGINT      NOT NULL REFERENCES kullanici (kullanici_id) ON DELETE RESTRICT,
    oy_tarihi     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_anket_oy_anket          FOREIGN KEY (anket_id)
        REFERENCES anket (anket_id) ON DELETE CASCADE,
    CONSTRAINT fk_anket_oy_secenek_anket  FOREIGN KEY (secenek_id, anket_id)
        REFERENCES anket_secenek (secenek_id, anket_id) ON DELETE CASCADE,
    -- Bir kullanıcı bir ankette yalnızca bir kez oy kullanır (eşzamanlı çift oya karşı son savunma)
    CONSTRAINT uk_anket_oy_anket_kullanici UNIQUE (anket_id, kullanici_id)
);

-- ---------------------------------------------------------------------
-- 2) TALEP (istek / şikâyet) ve durum geçmişi
-- ---------------------------------------------------------------------

CREATE TABLE talep (
    talep_id           BIGSERIAL    PRIMARY KEY,
    acilan_ders_id     BIGINT       NOT NULL REFERENCES acilan_ders (acilan_ders_id) ON DELETE CASCADE,
    ogrenci_id         BIGINT       NOT NULL REFERENCES ogrenci_profil (kullanici_id) ON DELETE RESTRICT,
    talep_tipi         VARCHAR(30)  NOT NULL,
    baslik             VARCHAR(255) NOT NULL,
    aciklama           TEXT         NOT NULL,
    durum              VARCHAR(30)  NOT NULL DEFAULT 'SUBMITTED',
    olusturma_tarihi   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    guncelleme_tarihi  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_talep_tipi        CHECK (talep_tipi IN ('REQUEST', 'COMPLAINT')),
    CONSTRAINT ck_talep_durum       CHECK (durum IN ('SUBMITTED', 'IN_REVIEW', 'RESOLVED')),
    CONSTRAINT ck_talep_baslik_dolu CHECK (length(btrim(baslik)) > 0)
);


CREATE TABLE talep_durum_gecmis (
    gecmis_id      BIGSERIAL   PRIMARY KEY,
    talep_id       BIGINT      NOT NULL REFERENCES talep (talep_id) ON DELETE CASCADE,
    eski_durum     VARCHAR(30),
    yeni_durum     VARCHAR(30) NOT NULL,
    degistiren_id  BIGINT      REFERENCES kullanici (kullanici_id) ON DELETE SET NULL,
    zaman_damgasi  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_tdg_eski_durum CHECK (eski_durum IS NULL OR eski_durum IN ('SUBMITTED', 'IN_REVIEW', 'RESOLVED')),
    CONSTRAINT ck_tdg_yeni_durum CHECK (yeni_durum IN ('SUBMITTED', 'IN_REVIEW', 'RESOLVED')),
    CONSTRAINT ck_tdg_degisim    CHECK (eski_durum IS NULL OR eski_durum <> yeni_durum)
);

-- ---------------------------------------------------------------------
-- 3) PROJE EKİBİ ve üyeleri
-- ---------------------------------------------------------------------

CREATE TABLE proje_ekip (
    ekip_id           BIGSERIAL    PRIMARY KEY,
    acilan_ders_id    BIGINT       NOT NULL REFERENCES acilan_ders (acilan_ders_id) ON DELETE CASCADE,
    olusturan_id      BIGINT       NOT NULL REFERENCES kullanici (kullanici_id) ON DELETE RESTRICT,
    ad                VARCHAR(150) NOT NULL,
    kontenjan         INTEGER      NOT NULL DEFAULT 5,
    olusturma_tarihi  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_proje_ekip_ad_dolu    CHECK (length(btrim(ad)) > 0),
    CONSTRAINT ck_proje_ekip_kontenjan  CHECK (kontenjan BETWEEN 2 AND 8),
    -- proje_ekip_uye'deki bileşik FK'nin hedefi
    CONSTRAINT uk_proje_ekip_id_ders    UNIQUE (ekip_id, acilan_ders_id)
);
-- Aynı derste takım adı (büyük/küçük harf ve boşluk duyarsız) benzersizdir
CREATE UNIQUE INDEX uq_proje_ekip_ders_ad ON proje_ekip (acilan_ders_id, lower(btrim(ad)));


CREATE TABLE proje_ekip_uye (
    uye_id          BIGSERIAL    PRIMARY KEY,
    ekip_id         BIGINT       NOT NULL,
    acilan_ders_id  BIGINT       NOT NULL,
    ogrenci_id      BIGINT       NOT NULL REFERENCES ogrenci_profil (kullanici_id) ON DELETE RESTRICT,
    ekip_rolu       VARCHAR(50)  NOT NULL DEFAULT 'MEMBER',
    katilma_tarihi  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    -- Üyenin dersi, takımın dersiyle aynı olmak zorunda
    CONSTRAINT fk_proje_ekip_uye_ekip FOREIGN KEY (ekip_id, acilan_ders_id)
        REFERENCES proje_ekip (ekip_id, acilan_ders_id) ON DELETE CASCADE,
    CONSTRAINT ck_proje_ekip_uye_rol_dolu        CHECK (length(btrim(ekip_rolu)) > 0),
    -- Aynı takımda aynı öğrenci yalnızca bir kez
    CONSTRAINT uk_proje_ekip_uye_ekip_ogrenci    UNIQUE (ekip_id, ogrenci_id),
    -- Bir öğrenci bir derste yalnızca tek takımda bulunabilir
    CONSTRAINT uk_proje_ekip_uye_ders_ogrenci    UNIQUE (acilan_ders_id, ogrenci_id)
);
-- Her takımın en fazla bir lideri olur
CREATE UNIQUE INDEX uq_proje_ekip_uye_lider ON proje_ekip_uye (ekip_id) WHERE ekip_rolu = 'LEADER';

-- ---------------------------------------------------------------------

--------tablolar için test--------------

-- Public şemasındaki tüm tabloları listele
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

-- Foreign key (yabancı anahtar) ilişkilerinin eksiksiz bağlandığını gör
SELECT
    tc.table_name AS tablo,
    kcu.column_name AS kolon,
    ccu.table_name AS baglandigi_tablo,
    ccu.column_name AS baglandigi_kolon
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
    ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage ccu
    ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY'
ORDER BY tc.table_name;



-- gorev4_academic/02_akademik.sql

ALTER TABLE acilan_ders ADD COLUMN aktif_mi boolean NOT NULL DEFAULT true;
ALTER TABLE ogrenci_profil ADD COLUMN giris_yili smallint CHECK (giris_yili >= 2000);
CREATE UNIQUE INDEX uq_aktif_donem ON akademik_donem (aktif_mi) WHERE aktif_mi;
CREATE TABLE akademik_sinif (
    sinif_id bigserial PRIMARY KEY,
    bolum_id bigint NOT NULL REFERENCES bolum,
    ad varchar(100) NOT NULL,
    duzey smallint NOT NULL CHECK (duzey BETWEEN 1 AND 8),
    danisman_id bigint REFERENCES akademisyen_profil,
    UNIQUE (bolum_id,ad)
);
CREATE TABLE sinif_ogrenci (
    sinif_id bigint REFERENCES akademik_sinif ON DELETE CASCADE,
    ogrenci_id bigint UNIQUE REFERENCES ogrenci_profil ON DELETE CASCADE,
    PRIMARY KEY (sinif_id,ogrenci_id)
);
ALTER TABLE acilan_ders ADD COLUMN sinif_id bigint REFERENCES akademik_sinif;
CREATE TABLE ders_grubu (
    grup_id bigserial PRIMARY KEY,
    acilan_ders_id bigint NOT NULL UNIQUE REFERENCES acilan_ders ON DELETE CASCADE,
    ad varchar(150) NOT NULL
);
CREATE TABLE ders_kayit_gecmisi (
    gecmis_id bigserial PRIMARY KEY,
    kayit_id bigint NOT NULL REFERENCES ogrenci_ders_kayit,
    eski_durum varchar(20),
    yeni_durum varchar(20) NOT NULL,
    zaman timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE ders_oturumu (
    oturum_id bigserial PRIMARY KEY,
    acilan_ders_id bigint NOT NULL REFERENCES acilan_ders,
    derslik_id bigint NOT NULL REFERENCES derslik,
    baslangic timestamptz NOT NULL,
    bitis timestamptz NOT NULL CHECK (bitis > baslangic),
    durum varchar(20) NOT NULL DEFAULT 'PLANLANDI'
        CHECK (durum IN ('PLANLANDI','YAPILACAK','IPTAL_EDILDI','ERTELENDI','TAMAMLANDI')),
    neden text,
    degistiren_id bigint REFERENCES kullanici,
    UNIQUE (acilan_ders_id, baslangic)
);
CREATE TABLE ders_durum_gecmisi (
    gecmis_id bigserial PRIMARY KEY,
    oturum_id bigint NOT NULL REFERENCES ders_oturumu,
    eski_durum varchar(20) NOT NULL,
    yeni_durum varchar(20) NOT NULL,
    eski_baslangic timestamptz NOT NULL,
    yeni_baslangic timestamptz NOT NULL,
    degistiren_id bigint REFERENCES kullanici,
    zaman timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE kullanici_oturum (
    oturum_id uuid PRIMARY KEY,
    kullanici_id bigint NOT NULL REFERENCES kullanici ON DELETE CASCADE,
    son_tarih timestamptz NOT NULL
);
CREATE INDEX idx_kullanici_oturum_kullanici ON kullanici_oturum(kullanici_id);
CREATE TABLE giris_gecmisi (
    giris_id bigserial PRIMARY KEY,
    kullanici_id bigint REFERENCES kullanici ON DELETE SET NULL,
    basarili boolean NOT NULL,
    zaman timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_ders_oturum_baslangic ON ders_oturumu(baslangic);
CREATE INDEX idx_program_ders_gun ON ders_programi(acilan_ders_id,gun);
CREATE INDEX idx_ders_durum_gecmis_oturum ON ders_durum_gecmisi(oturum_id,gecmis_id);
INSERT INTO rol(rol_adi) VALUES ('ADMIN'),('OGRENCI'),('AKADEMISYEN');

CREATE TABLE akademik_bildirim_olayi (
    olay_id bigserial PRIMARY KEY,
    acilan_ders_id bigint NOT NULL REFERENCES acilan_ders ON DELETE CASCADE,
    referans_id bigint NOT NULL,
    tip varchar(40) NOT NULL,
    baslik varchar(150) NOT NULL,
    mesaj text NOT NULL,
    olusturma_zamani timestamptz NOT NULL DEFAULT now(),
    teslim_zamani timestamptz
);
CREATE INDEX idx_akademik_bildirim_bekleyen ON akademik_bildirim_olayi(olay_id) WHERE teslim_zamani IS NULL;


-- gorev1_communication/02_yayin.sql

ALTER TABLE ders_duyuru ADD COLUMN yayin_zamani timestamptz NOT NULL DEFAULT now(),
    ADD COLUMN bildirim_gonderildi boolean NOT NULL DEFAULT false;
CREATE INDEX idx_duyuru_yayin_bekleyen ON ders_duyuru(yayin_zamani) WHERE NOT bildirim_gonderildi;


-- gorev2_resource/02_belge.sql

ALTER TABLE dokuman ADD COLUMN dokuman_tipi varchar(30) NOT NULL DEFAULT 'NORMAL' CHECK (dokuman_tipi IN ('NORMAL','ANSWER_KEY','COURSE_NOTE','SLIDE','EXAM_QUESTION','LAB_SHEET','OTHER')),
    ADD COLUMN planlanan_yayin_zamani timestamptz,
    ADD COLUMN yayinlandi_mi boolean NOT NULL DEFAULT true,
    ADD COLUMN depolanan_dosya_adi varchar(255),
    ADD COLUMN orijinal_dosya_adi varchar(255),
    ADD COLUMN sha256_ozet varchar(64);
INSERT INTO dokuman_kategori(ad) VALUES ('Ders Notu'),('Ders Materyali'),('Cevap Anahtarı');


-- gorev4_academic/04_indeksler.sql
CREATE INDEX idx_ogrenci_profil_bolum ON ogrenci_profil(bolum_id);
CREATE INDEX idx_ogrenci_profil_danisman ON ogrenci_profil(danisman_id);
CREATE INDEX idx_acilan_ders_donem ON acilan_ders(donem_id);
CREATE INDEX idx_acilan_ders_akademisyen ON acilan_ders(akademisyen_id);
CREATE INDEX idx_ders_kayit_ders_durum ON ogrenci_ders_kayit(acilan_ders_id, durum);
CREATE INDEX idx_denetim_hedef ON denetim_kaydi(hedef_tablo, hedef_id, zaman_damgasi DESC);

-- gorev1_communication/04_indeksler.sql
CREATE INDEX idx_soru_ders_tarih ON soru(acilan_ders_id, olusturma_tarihi DESC);
CREATE INDEX idx_soru_yazar ON soru(yazar_ogrenci_id);
CREATE INDEX idx_cevap_soru_tarih ON cevap(soru_id, olusturma_tarihi ASC);
CREATE INDEX idx_benzer_soru_kaynak_skor ON benzer_soru_eslesme(kaynak_soru_id, benzerlik_skoru DESC);
CREATE INDEX idx_duyuru_ders_tarih ON ders_duyuru(acilan_ders_id, olusturma_tarihi DESC);

-- gorev2_resource/04_indeksler.sql
CREATE INDEX idx_dokuman_ders_onay ON dokuman(acilan_ders_id, onay_durumu);
CREATE INDEX idx_dokuman_indirme_tarih ON dokuman_indirme_log(dokuman_id, indirme_tarihi DESC);
CREATE INDEX idx_sinav_ders_tarih ON sinav(acilan_ders_id, sinav_tarihi);
CREATE INDEX idx_yayin_zamanlama_bekleyen
    ON yayin_zamanlama(planlanan_yayin_zamani)
    WHERE yayinlandi_mi = FALSE;
CREATE INDEX idx_bildirim_alici_okundu ON bildirim(alici_kullanici_id, okundu_mu, olusturma_tarihi DESC);

-- gorev3_interaction/04_indeksler.sql
CREATE INDEX idx_anket_ders_bitis      ON anket (acilan_ders_id, bitis_zamani DESC);
CREATE INDEX idx_anket_oy_anket_secenek ON anket_oy (anket_id, secenek_id);
CREATE INDEX idx_talep_ogrenci_tarih   ON talep (ogrenci_id, olusturma_tarihi DESC);
CREATE INDEX idx_talep_ders_durum      ON talep (acilan_ders_id, durum);
CREATE INDEX idx_talep_gecmis_talep    ON talep_durum_gecmis (talep_id, zaman_damgasi);
CREATE INDEX idx_proje_ekip_ders       ON proje_ekip (acilan_ders_id);
CREATE INDEX idx_proje_ekip_uye_ogrenci ON proje_ekip_uye (ogrenci_id);

-- gorev4_academic/05_nesneler.sql

CREATE FUNCTION fn_aktif_ders_kaydi(p_ders bigint,p_ogrenci bigint) RETURNS boolean
LANGUAGE sql STABLE AS $$
    SELECT EXISTS (SELECT 1 FROM ogrenci_ders_kayit k JOIN acilan_ders d USING (acilan_ders_id)
      JOIN kullanici u ON u.kullanici_id=k.ogrenci_id
      WHERE k.acilan_ders_id=p_ders AND k.ogrenci_id=p_ogrenci AND k.durum='AKTIF' AND d.aktif_mi AND u.aktif_mi);
$$;

CREATE OR REPLACE FUNCTION fn_ders_aktif_ogrencileri(p_acilan_ders_id bigint)
RETURNS TABLE (ogrenci_id bigint) LANGUAGE sql STABLE AS $$
    SELECT k.ogrenci_id FROM ogrenci_ders_kayit k
    WHERE k.acilan_ders_id=p_acilan_ders_id AND fn_aktif_ders_kaydi(p_acilan_ders_id,k.ogrenci_id);
$$;

CREATE FUNCTION fn_ders_grubu_olustur() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO ders_grubu(acilan_ders_id,ad) VALUES(NEW.acilan_ders_id,
        (SELECT ders_kodu FROM ders WHERE ders_id=NEW.ders_id) || ' / ' || NEW.sube_kodu);
    RETURN NEW;
END $$;
CREATE TRIGGER trg_ders_grubu AFTER INSERT ON acilan_ders FOR EACH ROW EXECUTE FUNCTION fn_ders_grubu_olustur();

CREATE FUNCTION fn_ders_kaydi_gecmis() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='INSERT' OR NEW.durum IS DISTINCT FROM OLD.durum THEN
        INSERT INTO ders_kayit_gecmisi(kayit_id,eski_durum,yeni_durum)
        VALUES(NEW.kayit_id, CASE WHEN TG_OP='UPDATE' THEN OLD.durum END, NEW.durum);
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER trg_ders_kaydi_gecmis AFTER INSERT OR UPDATE OF durum ON ogrenci_ders_kayit
FOR EACH ROW EXECUTE FUNCTION fn_ders_kaydi_gecmis();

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
        JOIN kullanici_rol kr USING(kullanici_id) JOIN rol USING(rol_id)
        WHERE u.kullanici_id=p_ogrenci AND u.aktif_mi AND rol_adi='OGRENCI' ) THEN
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
    IF EXISTS (
        SELECT 1 FROM ders_oturumu hedef
        JOIN ders_oturumu diger ON hedef.baslangic < diger.bitis AND diger.baslangic < hedef.bitis
        JOIN ogrenci_ders_kayit k ON k.acilan_ders_id=diger.acilan_ders_id
        JOIN acilan_ders d ON d.acilan_ders_id=k.acilan_ders_id
        WHERE hedef.acilan_ders_id=p_ders AND d.acilan_ders_id<>p_ders AND d.aktif_mi
          AND k.ogrenci_id=p_ogrenci AND k.durum='AKTIF'
          AND hedef.durum IN ('PLANLANDI','YAPILACAK','ERTELENDI')
          AND diger.durum IN ('PLANLANDI','YAPILACAK','ERTELENDI')
          AND hedef.bitis>now() AND diger.bitis>now()
    ) THEN RAISE EXCEPTION 'Öğrencinin ders oturumları çakışıyor.' USING ERRCODE='23514'; END IF;
    INSERT INTO ogrenci_ders_kayit(acilan_ders_id,ogrenci_id) VALUES(p_ders,p_ogrenci)
        ON CONFLICT(ogrenci_id,acilan_ders_id) DO UPDATE SET durum='AKTIF',kayit_tarihi=now();
END $$;

CREATE FUNCTION fn_ders_durum_gecmisi() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO ders_durum_gecmisi(oturum_id,eski_durum,yeni_durum,eski_baslangic,yeni_baslangic,degistiren_id)
    VALUES(NEW.oturum_id,OLD.durum,NEW.durum,OLD.baslangic,NEW.baslangic,NEW.degistiren_id);
    RETURN NEW;
END $$;
CREATE TRIGGER trg_ders_durum_gecmisi AFTER UPDATE ON ders_oturumu FOR EACH ROW
WHEN (OLD.durum IS DISTINCT FROM NEW.durum OR OLD.baslangic IS DISTINCT FROM NEW.baslangic)
EXECUTE FUNCTION fn_ders_durum_gecmisi();

CREATE VIEW vw_aktif_ders_kayitlari AS SELECT k.* FROM ogrenci_ders_kayit k
WHERE fn_aktif_ders_kaydi(k.acilan_ders_id,k.ogrenci_id);
CREATE VIEW vw_ders_kontenjan AS SELECT d.acilan_ders_id,d.kontenjan,count(k.kayit_id) kayitli,
    round(count(k.kayit_id)*100.0/d.kontenjan,2) doluluk_yuzdesi
FROM acilan_ders d LEFT JOIN ogrenci_ders_kayit k ON k.acilan_ders_id=d.acilan_ders_id AND k.durum='AKTIF'
GROUP BY d.acilan_ders_id;
CREATE VIEW vw_ogrenci_ders_programi AS
SELECT k.ogrenci_id,d.donem_id,p.* FROM vw_aktif_ders_kayitlari k
JOIN ders_programi p USING(acilan_ders_id) JOIN acilan_ders d USING(acilan_ders_id);
CREATE VIEW vw_akademisyen_ders_programi AS
SELECT d.akademisyen_id,d.donem_id,p.* FROM ders_programi p JOIN acilan_ders d USING(acilan_ders_id) WHERE d.aktif_mi;


-- gorev1_communication/05_nesneler.sql
-- 1. Resmi veya onaylı cevap eklendiğinde soru durumunu güncelle
CREATE OR REPLACE FUNCTION fn_resmi_cevap_soru_durumu_guncelle()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.resmi_cevap_mi = TRUE OR NEW.onaylandi_mi = TRUE THEN
        UPDATE soru
           SET durum = 'CEVAPLANDI'
         WHERE soru_id = NEW.soru_id
           AND durum = 'ACIK';
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_cevap_soru_durumu ON cevap;

CREATE TRIGGER trg_cevap_soru_durumu
AFTER INSERT ON cevap
FOR EACH ROW
EXECUTE FUNCTION fn_resmi_cevap_soru_durumu_guncelle();

-- 2. Anonim soruda takma ad boşsa otomatik atama
CREATE OR REPLACE FUNCTION fn_anonim_soru_takma_ad_ata()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.anonim_mi = TRUE THEN
        IF NEW.takma_ad IS NULL OR btrim(NEW.takma_ad) = '' THEN
            NEW.takma_ad := 'AnonimOgrenci_' || COALESCE(NEW.soru_id::TEXT, floor(random() * 9000 + 1000)::INT::TEXT);
        END IF;
    ELSE
        NEW.takma_ad := NULL;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_soru_anonim_takma_ad ON soru;

CREATE TRIGGER trg_soru_anonim_takma_ad
BEFORE INSERT ON soru
FOR EACH ROW
EXECUTE FUNCTION fn_anonim_soru_takma_ad_ata();
-- 1. Tek değer döndüren fonksiyon: Sorunun net oy puanı
CREATE OR REPLACE FUNCTION fn_soru_net_oy(p_soru_id BIGINT)
RETURNS BIGINT
LANGUAGE sql
STABLE
AS $$
    SELECT COALESCE(SUM(oy_tipi), 0)
    FROM soru_oylama
    WHERE soru_id = p_soru_id;
$$;

-- 2. Tablo döndüren fonksiyon: Derse aktif kayıtlı öğrenciler

-- 1. Ders bazlı soru özeti (anonim yazar maskelemesi + net oy + cevap sayısı)
CREATE OR REPLACE VIEW vw_ders_soru_ozeti AS
SELECT
    s.soru_id,
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    s.baslik,
    CASE
        WHEN s.anonim_mi THEN COALESCE(s.takma_ad, 'Anonim Ogrenci')
        ELSE k.ad || ' ' || k.soyad
    END AS soru_sahibi,
    s.anonim_mi,
    s.durum,
    fn_soru_net_oy(s.soru_id) AS net_oy,
    (SELECT COUNT(*) FROM cevap c WHERE c.soru_id = s.soru_id) AS cevap_sayisi,
    s.olusturma_tarihi
FROM soru s
JOIN acilan_ders ad ON ad.acilan_ders_id = s.acilan_ders_id
JOIN ders d ON d.ders_id = ad.ders_id
JOIN kullanici k ON k.kullanici_id = s.yazar_ogrenci_id
WHERE s.durum <> 'GIZLENDI';

-- 2. Ders iptal ve telafi özeti görünümü


-- gorev2_resource/05_nesneler.sql
CREATE OR REPLACE PROCEDURE sp_zamanlanmis_cevap_anahtarlarini_yayinla()
LANGUAGE plpgsql
AS $$
DECLARE
    v_kayit RECORD;
    v_etkilenen_sayi INT := 0;
BEGIN
    FOR v_kayit IN
        SELECT
            yz.zamanlama_id,
            yz.anahtar_id,
            sn.sinav_id,
            sn.sinav_turu,
            ad.acilan_ders_id,
            d.ders_kodu
        FROM yayin_zamanlama yz
        JOIN cevap_anahtari ca ON ca.anahtar_id = yz.anahtar_id
        JOIN sinav sn ON sn.sinav_id = ca.sinav_id
        JOIN acilan_ders ad ON ad.acilan_ders_id = sn.acilan_ders_id
        JOIN ders d ON d.ders_id = ad.ders_id
        WHERE yz.yayinlandi_mi = FALSE
          AND yz.planlanan_yayin_zamani <= NOW()
    LOOP
        UPDATE yayin_zamanlama
           SET yayinlandi_mi = TRUE,
               gerceklesen_yayin_zamani = NOW()
         WHERE zamanlama_id = v_kayit.zamanlama_id;

        INSERT INTO bildirim (
            alici_kullanici_id,
            bildirim_tipi,
            referans_tipi,
            referans_id,
            mesaj,
            okundu_mu
        )
        SELECT
            odk.ogrenci_id,
            'CEVAP_ANAHTARI_YAYINDA',
            'CEVAP_ANAHTARI',
            v_kayit.anahtar_id,
            v_kayit.ders_kodu || ' ' || v_kayit.sinav_turu || ' sinavinin cevap anahtari yayinlandi.',
            FALSE
        FROM ogrenci_ders_kayit odk
       WHERE odk.acilan_ders_id = v_kayit.acilan_ders_id
         AND odk.durum = 'AKTIF';

        v_etkilenen_sayi := v_etkilenen_sayi + 1;
    END LOOP;

    INSERT INTO denetim_kaydi (
        kullanici_id,
        islem_tipi,
        hedef_tablo,
        hedef_id,
        yeni_deger_json
    )
    VALUES (
        NULL,
        'CEVAP_ANAHTARI_TOPLU_YAYIN',
        'yayin_zamanlama',
        NULL,
        jsonb_build_object(
            'yayinlanan_kayit_sayisi', v_etkilenen_sayi,
            'calisma_zamani', NOW()
        )
    );
END;
$$;
CREATE OR REPLACE VIEW vw_ders_iptal_ozeti AS
SELECT
    dd.duyuru_id,
    ad.acilan_ders_id,
    d.ders_kodu,
    ad.sube_kodu,
    dd.baslik,
    did.iptal_edilen_tarih,
    did.iptal_nedeni,
    did.telafi_tarihi,
    COALESCE(dl.bina_adi || ' - ' || dl.oda_kodu, 'Henuz Belirlenmedi') AS telafi_dersligi,
    dd.olusturma_tarihi
FROM ders_duyuru dd
JOIN acilan_ders ad ON ad.acilan_ders_id = dd.acilan_ders_id
JOIN ders d ON d.ders_id = ad.ders_id
LEFT JOIN ders_iptal_detay did ON did.duyuru_id = dd.duyuru_id
LEFT JOIN derslik dl ON dl.derslik_id = did.telafi_derslik_id
WHERE dd.duyuru_tipi = 'Ders Iptali';

-- gorev2_resource/06_aktivite.sql


CREATE MATERIALIZED VIEW mv_ders_aktivite_ozeti AS
SELECT
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    adon.yil,
    adon.donem_tipi,
    (adon.yil::TEXT || ' ' || adon.donem_tipi) AS donem_etiketi,
    COUNT(DISTINCT odk.ogrenci_id) FILTER (WHERE odk.durum = 'AKTIF') AS aktif_ogrenci_sayisi,
    COUNT(DISTINCT s.soru_id) FILTER (WHERE s.durum <> 'GIZLENDI') AS toplam_soru_sayisi,
    COUNT(DISTINCT c.cevap_id) AS toplam_cevap_sayisi,
    COUNT(DISTINCT dok.dokuman_id) FILTER (WHERE dok.onay_durumu = 'ONAYLANDI') AS onayli_dokuman_sayisi,
    NOW() AS son_yenilenme_zamani
FROM acilan_ders ad
JOIN ders d ON d.ders_id = ad.ders_id
JOIN akademik_donem adon ON adon.donem_id = ad.donem_id
LEFT JOIN ogrenci_ders_kayit odk ON odk.acilan_ders_id = ad.acilan_ders_id
LEFT JOIN soru s ON s.acilan_ders_id = ad.acilan_ders_id
LEFT JOIN cevap c ON c.soru_id = s.soru_id
LEFT JOIN dokuman dok ON dok.acilan_ders_id = ad.acilan_ders_id
GROUP BY
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    adon.yil,
    adon.donem_tipi;

CREATE UNIQUE INDEX IF NOT EXISTS idx_mv_ders_aktivite_ozeti_ders_id
    ON mv_ders_aktivite_ozeti (acilan_ders_id);
COMMIT;
