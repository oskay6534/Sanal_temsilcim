-- Yalnızca yerel sunum veritabanı içindir.
BEGIN;

INSERT INTO fakulte(ad) VALUES ('Mühendislik Fakültesi') ON CONFLICT DO NOTHING;
INSERT INTO bolum(fakulte_id,ad,bolum_kodu)
SELECT fakulte_id,'Yazılım Mühendisliği','YZM' FROM fakulte WHERE ad='Mühendislik Fakültesi' ON CONFLICT DO NOTHING;
INSERT INTO akademik_donem(yil,donem_tipi,aktif_mi)
SELECT 2026,'Guz',NOT EXISTS(SELECT 1 FROM akademik_donem WHERE aktif_mi) ON CONFLICT DO NOTHING;
INSERT INTO derslik(bina_adi,oda_kodu,kapasite) VALUES ('Mühendislik','A101',60),('Mühendislik','A102',50) ON CONFLICT DO NOTHING;
INSERT INTO kullanici(okul_no_veya_sicil,ad,soyad,kurumsal_eposta,sifre_hash)
VALUES ('DEMO-A','Deniz','Yönetici','admin@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu'),
       ('DEMO-I1','Emre','Öğretim','akademisyen@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu'),
       ('DEMO-I2','Derya','Akademik','akademisyen2@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu'),
       ('DEMO-S1','Ece','Öğrenci','ogrenci@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu'),
       ('DEMO-S2','Arda','Öğrenci','ogrenci2@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu'),
       ('DEMO-S3','Ada','Öğrenci','ogrenci3@demo.example','$2b$12$h4Wli46Aq8ELSUCNrCzdlelIrtYfHPQ89rtoRz2oJkbco0uWIJMPu')
ON CONFLICT DO NOTHING;
INSERT INTO kullanici_rol(kullanici_id,rol_id)
SELECT k.kullanici_id,r.rol_id FROM kullanici k JOIN rol r ON r.rol_adi=
    CASE WHEN k.okul_no_veya_sicil='DEMO-A' THEN 'ADMIN'
         WHEN k.okul_no_veya_sicil LIKE 'DEMO-I%' THEN 'AKADEMISYEN' ELSE 'OGRENCI' END
WHERE k.kurumsal_eposta IN ('admin@demo.example','akademisyen@demo.example','akademisyen2@demo.example',
    'ogrenci@demo.example','ogrenci2@demo.example','ogrenci3@demo.example') AND k.okul_no_veya_sicil LIKE 'DEMO-%'
ON CONFLICT DO NOTHING;
INSERT INTO akademisyen_profil(kullanici_id,bolum_id,unvan,ofis_no)
SELECT k.kullanici_id,b.bolum_id,'Dr. Öğretim Üyesi','B201'
FROM kullanici k CROSS JOIN bolum b WHERE b.bolum_kodu='YZM' AND k.okul_no_veya_sicil IN ('DEMO-I1','DEMO-I2')
ON CONFLICT DO NOTHING;
INSERT INTO ogrenci_profil(kullanici_id,bolum_id,sinif_duzeyi,giris_yili)
SELECT k.kullanici_id,b.bolum_id,3,2024 FROM kullanici k CROSS JOIN bolum b
WHERE b.bolum_kodu='YZM' AND k.okul_no_veya_sicil IN ('DEMO-S1','DEMO-S2','DEMO-S3') ON CONFLICT DO NOTHING;
INSERT INTO akademik_sinif(bolum_id,ad,duzey,danisman_id)
SELECT b.bolum_id,'Yazılım Mühendisliği 3. Sınıf',3,k.kullanici_id FROM bolum b CROSS JOIN kullanici k
WHERE b.bolum_kodu='YZM' AND k.okul_no_veya_sicil='DEMO-I1' ON CONFLICT DO NOTHING;
INSERT INTO sinif_ogrenci(sinif_id,ogrenci_id)
SELECT s.sinif_id,k.kullanici_id FROM akademik_sinif s CROSS JOIN kullanici k
WHERE s.ad='Yazılım Mühendisliği 3. Sınıf' AND k.okul_no_veya_sicil IN ('DEMO-S1','DEMO-S2','DEMO-S3') ON CONFLICT DO NOTHING;
UPDATE ogrenci_profil p SET danisman_id=s.danisman_id FROM sinif_ogrenci m JOIN akademik_sinif s USING(sinif_id)
WHERE p.kullanici_id=m.ogrenci_id AND p.danisman_id IS NULL AND s.ad='Yazılım Mühendisliği 3. Sınıf';
INSERT INTO ders(bolum_id,ders_kodu,ders_adi,kredi,akts)
SELECT bolum_id,'YZM305','Yazılım Tasarımı ve Mimarisi',3,5 FROM bolum WHERE bolum_kodu='YZM' ON CONFLICT DO NOTHING;
INSERT INTO acilan_ders(ders_id,donem_id,akademisyen_id,sube_kodu,kontenjan,sinif_id)
SELECT d.ders_id,t.donem_id,k.kullanici_id,x.sube,30,s.sinif_id FROM ders d JOIN akademik_sinif s USING(bolum_id)
CROSS JOIN akademik_donem t CROSS JOIN (VALUES ('01','DEMO-I1'),('02','DEMO-I2')) x(sube,sicil)
JOIN kullanici k ON k.okul_no_veya_sicil=x.sicil
WHERE d.ders_kodu='YZM305' AND s.ad='Yazılım Mühendisliği 3. Sınıf' AND t.yil=2026 AND t.donem_tipi='Guz'
ON CONFLICT DO NOTHING;
INSERT INTO ders_programi(acilan_ders_id,derslik_id,gun,baslangic_saati,bitis_saati)
SELECT d.acilan_ders_id,l.derslik_id,CASE d.sube_kodu WHEN '01' THEN 'Pazartesi' ELSE 'Sali' END,TIME '10:00',TIME '12:00'
FROM acilan_ders d JOIN ders c USING(ders_id) JOIN akademik_donem t USING(donem_id) CROSS JOIN derslik l
WHERE c.ders_kodu='YZM305' AND t.yil=2026 AND t.donem_tipi='Guz' AND l.bina_adi='Mühendislik' AND l.oda_kodu='A101'
AND NOT EXISTS(SELECT 1 FROM ders_programi p WHERE p.acilan_ders_id=d.acilan_ders_id);
DO $$
DECLARE secim record;
BEGIN
    FOR secim IN
        SELECT d.acilan_ders_id,k.kullanici_id FROM acilan_ders d JOIN ders c USING(ders_id)
        JOIN akademik_donem t USING(donem_id) CROSS JOIN kullanici k
        WHERE c.ders_kodu='YZM305' AND t.yil=2026 AND t.donem_tipi='Guz'
          AND ((d.sube_kodu='01' AND k.okul_no_veya_sicil IN ('DEMO-S1','DEMO-S2'))
             OR (d.sube_kodu='02' AND k.okul_no_veya_sicil='DEMO-S3'))
          AND NOT EXISTS(SELECT 1 FROM ogrenci_ders_kayit r WHERE r.acilan_ders_id=d.acilan_ders_id AND r.ogrenci_id=k.kullanici_id)
    LOOP
        CALL sp_ogrenci_ders_kaydi(secim.acilan_ders_id,secim.kullanici_id,true);
    END LOOP;
END $$;
CREATE TEMP VIEW demo_ders AS
SELECT d.* FROM acilan_ders d JOIN ders c USING(ders_id) JOIN akademik_donem t USING(donem_id)
WHERE c.ders_kodu='YZM305' AND t.yil=2026 AND t.donem_tipi='Guz' AND d.sube_kodu='01';

INSERT INTO ders_oturumu(acilan_ders_id,derslik_id,baslangic,bitis,durum)
SELECT d.acilan_ders_id,l.derslik_id,now()+interval '1 day',now()+interval '1 day 2 hours','PLANLANDI'
FROM demo_ders d CROSS JOIN derslik l WHERE l.bina_adi='Mühendislik' AND l.oda_kodu='A101'
AND NOT EXISTS(SELECT 1 FROM ders_oturumu o WHERE o.acilan_ders_id=d.acilan_ders_id);


INSERT INTO soru(acilan_ders_id,yazar_ogrenci_id,baslik,icerik,anonim_mi)
SELECT d.acilan_ders_id,k.kullanici_id,v.baslik,v.icerik,v.anonim FROM demo_ders d CROSS JOIN kullanici k
CROSS JOIN (VALUES ('Strategy ile desen seçimi','Benzer soruların eşik puanı nasıl hesaplanıyor?',false),
                   ('Ödev teslim tarihi','Sınıf diyagramı hangi haftada teslim edilecek?',true)) v(baslik,icerik,anonim)
WHERE k.okul_no_veya_sicil='DEMO-S1' AND NOT EXISTS(SELECT 1 FROM soru s WHERE s.acilan_ders_id=d.acilan_ders_id AND s.baslik=v.baslik);
INSERT INTO cevap(soru_id,yazar_kullanici_id,icerik,resmi_cevap_mi,onaylandi_mi)
SELECT s.soru_id,d.akademisyen_id,'Teslim tarihi dönem takviminde açıklanacak.',true,true
FROM demo_ders d JOIN soru s USING(acilan_ders_id)
WHERE s.baslik='Ödev teslim tarihi' AND NOT EXISTS(SELECT 1 FROM cevap c WHERE c.soru_id=s.soru_id);
INSERT INTO ders_duyuru(acilan_ders_id,olusturan_id,duyuru_tipi,baslik,icerik)
SELECT d.acilan_ders_id,d.akademisyen_id,'Genel','İlk ders duyurusu','Desen sunumu için örnek dosya Dokümanlar bölümünde.'
FROM demo_ders d WHERE NOT EXISTS(SELECT 1 FROM ders_duyuru y WHERE y.acilan_ders_id=d.acilan_ders_id AND y.baslik='İlk ders duyurusu');


WITH yeni AS (
    INSERT INTO dokuman(acilan_ders_id,yukleyen_id,kategori_id,baslik,onay_durumu,dokuman_tipi,planlanan_yayin_zamani,
                       yayinlandi_mi,depolanan_dosya_adi,orijinal_dosya_adi,sha256_ozet)
    SELECT d.acilan_ders_id,d.akademisyen_id,c.kategori_id,'Hafta 1 ders notu','ONAYLANDI','NORMAL',
        null,true,'cdfbc8c0-fda2-4d55-b2b1-17dce5d87110.txt','Hafta 1 - Tasarım desenleri.txt','062579b1762087ddb7c389d494d931a0d65366410ef48e665dfba0f1b771d022'
    FROM demo_ders d CROSS JOIN dokuman_kategori c WHERE c.ad='Ders Notu'
    AND NOT EXISTS(SELECT 1 FROM dokuman v WHERE v.acilan_ders_id=d.acilan_ders_id AND v.depolanan_dosya_adi='cdfbc8c0-fda2-4d55-b2b1-17dce5d87110.txt')
    RETURNING dokuman_id,sha256_ozet
)
INSERT INTO dokuman_versiyon(dokuman_id,versiyon_no,dosya_yolu,dosya_boyutu,mime_tipi,checksum)
SELECT dokuman_id,1,'cdfbc8c0-fda2-4d55-b2b1-17dce5d87110.txt',170,'text/plain',sha256_ozet FROM yeni;


WITH yeni AS (
    INSERT INTO dokuman(acilan_ders_id,yukleyen_id,kategori_id,baslik,onay_durumu,dokuman_tipi,planlanan_yayin_zamani,
                       yayinlandi_mi,depolanan_dosya_adi,orijinal_dosya_adi,sha256_ozet)
    SELECT d.acilan_ders_id,d.akademisyen_id,c.kategori_id,'Örnek sınav cevap anahtarı','ONAYLANDI','ANSWER_KEY',
        now()+interval '1 hour',false,'d2b7d033-a331-4d10-8bad-0fadcf84888e.txt','Örnek cevap anahtarı.txt','34ace0ac8cfc77824a426186f5ba5df5111df8aa36b88c896c9c675c2b8dd439'
    FROM demo_ders d CROSS JOIN dokuman_kategori c WHERE c.ad='Cevap Anahtarı'
    AND NOT EXISTS(SELECT 1 FROM dokuman v WHERE v.acilan_ders_id=d.acilan_ders_id AND v.depolanan_dosya_adi='d2b7d033-a331-4d10-8bad-0fadcf84888e.txt')
    RETURNING dokuman_id,sha256_ozet
)
INSERT INTO dokuman_versiyon(dokuman_id,versiyon_no,dosya_yolu,dosya_boyutu,mime_tipi,checksum)
SELECT dokuman_id,1,'d2b7d033-a331-4d10-8bad-0fadcf84888e.txt',64,'text/plain',sha256_ozet FROM yeni;


INSERT INTO anket(acilan_ders_id,olusturan_id,soru_metni,aciklama,bitis_zamani)
SELECT acilan_ders_id,akademisyen_id,'Desen sunumu hangi gün olsun?','Örnek sınıf anketi',now()+interval '30 days'
FROM demo_ders d WHERE NOT EXISTS(SELECT 1 FROM anket a WHERE a.acilan_ders_id=d.acilan_ders_id AND a.soru_metni='Desen sunumu hangi gün olsun?');
INSERT INTO anket_secenek(anket_id,secenek_metni,sira)
SELECT a.anket_id,v.metin,v.sira FROM demo_ders d JOIN anket a USING(acilan_ders_id)
CROSS JOIN (VALUES ('Pazartesi',1),('Salı',2)) v(metin,sira) WHERE soru_metni='Desen sunumu hangi gün olsun?' ON CONFLICT DO NOTHING;
WITH yeni AS (
    INSERT INTO talep(acilan_ders_id,ogrenci_id,talep_tipi,baslik,aciklama)
    SELECT d.acilan_ders_id,k.kullanici_id,'REQUEST','Örnek diyagram talebi','Bir örnek sınıf diyagramı paylaşılabilir mi?'
    FROM demo_ders d CROSS JOIN kullanici k WHERE k.okul_no_veya_sicil='DEMO-S1'
    AND NOT EXISTS(SELECT 1 FROM talep t WHERE t.acilan_ders_id=d.acilan_ders_id AND t.ogrenci_id=k.kullanici_id AND t.baslik='Örnek diyagram talebi')
    RETURNING talep_id,ogrenci_id,durum
)
INSERT INTO talep_durum_gecmis(talep_id,yeni_durum,degistiren_id) SELECT talep_id,durum,ogrenci_id FROM yeni;
WITH yeni AS (
    INSERT INTO proje_ekip(acilan_ders_id,olusturan_id,ad,kontenjan)
    SELECT d.acilan_ders_id,k.kullanici_id,'Tasarım Desenleri Ekibi',4 FROM demo_ders d CROSS JOIN kullanici k
    WHERE k.okul_no_veya_sicil='DEMO-S2'
      AND NOT EXISTS(SELECT 1 FROM proje_ekip_uye u WHERE u.acilan_ders_id=d.acilan_ders_id AND u.ogrenci_id=k.kullanici_id)
    ON CONFLICT DO NOTHING RETURNING ekip_id,acilan_ders_id,olusturan_id
)
INSERT INTO proje_ekip_uye(ekip_id,acilan_ders_id,ogrenci_id,ekip_rolu)
SELECT ekip_id,acilan_ders_id,olusturan_id,'LEADER' FROM yeni;

DROP VIEW demo_ders;
COMMIT;
