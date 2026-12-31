package com.sanaltemsilcim.gorev4_academic.report;

import com.sanaltemsilcim.gorev4_academic.catalog.CatalogRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/academic/reports")
public class ReportController {
    private final CatalogRepository data;
    private final AcademicAccess access;

    public ReportController(CatalogRepository data, AcademicAccess access) {
        this.data = data;
        this.access = access;
    }

    @GetMapping
    Map<String, Object> overview() {
        access.admin();
        return data.row(
                """
select (select count(*) from kullanici) kullanici,
    (select count(*) from kullanici where aktif_mi) aktif,
    (select count(*) from kullanici where not aktif_mi) pasif,
    (select count(*) from kullanici_rol join rol using(rol_id) where rol_adi='OGRENCI') ogrenci,
    (select count(*) from kullanici_rol join rol using(rol_id) where rol_adi='AKADEMISYEN') akademisyen,
    (select count(*) from fakulte) fakulte,(select count(*) from bolum) bolum,
    (select count(*) from akademik_sinif) sinif,(select count(*) from acilan_ders) acilan_ders,
    (select donem_id from akademik_donem where aktif_mi) aktif_donem,
    (select count(*) from ders_grubu) grup,
    (select count(*) from ders_oturumu where durum='IPTAL_EDILDI') iptal,
    (select count(*) from ders_oturumu where durum='ERTELENDI') ertelenen,
    (select count(*) from soru) soru,(select count(*) from ders_duyuru) duyuru,
    (select count(*) from dokuman) dokuman,(select count(*) from anket) anket,
    (select count(*) from proje_ekip) proje_ekip,(select count(*) from talep) talep
""");
    }

    @com.fasterxml.jackson.databind.annotation.JsonNaming(
            com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Capacity {
        private long acilanDersId;
        private int kontenjan;
        private long kayitli;
        private java.math.BigDecimal dolulukYuzdesi;

        public Capacity() {}

        public Capacity(
                long acilanDersId,
                int kontenjan,
                long kayitli,
                java.math.BigDecimal dolulukYuzdesi) {
            this.acilanDersId = acilanDersId;
            this.kontenjan = kontenjan;
            this.kayitli = kayitli;
            this.dolulukYuzdesi = dolulukYuzdesi;
        }

        public long getAcilanDersId() {
            return acilanDersId;
        }

        public void setAcilanDersId(long acilanDersId) {
            this.acilanDersId = acilanDersId;
        }

        public int getKontenjan() {
            return kontenjan;
        }

        public void setKontenjan(int kontenjan) {
            this.kontenjan = kontenjan;
        }

        public long getKayitli() {
            return kayitli;
        }

        public void setKayitli(long kayitli) {
            this.kayitli = kayitli;
        }

        public java.math.BigDecimal getDolulukYuzdesi() {
            return dolulukYuzdesi;
        }

        public void setDolulukYuzdesi(java.math.BigDecimal dolulukYuzdesi) {
            this.dolulukYuzdesi = dolulukYuzdesi;
        }
    }

    @GetMapping("/capacity")
    List<Capacity> capacity() {
        access.admin();
        return data.mapped(
                Capacity.class, "select * from vw_ders_kontenjan order by acilan_ders_id");
    }

    @GetMapping("/logins")
    List<Map<String, Object>> logins() {
        access.admin();
        return data.rows(
                """
select date(zaman) gun,count(*) filter(where basarili) basarili,count(*) filter(where not basarili) basarisiz
from giris_gecmisi group by date(zaman) order by gun desc limit 90
""");
    }

    @GetMapping("/audit")
    List<Map<String, Object>> audit() {
        access.admin();
        return data.rows(
                "select * from denetim_kaydi order by zaman_damgasi desc,log_id desc limit 200");
    }

    @GetMapping("/users")
    List<Map<String, Object>> users() {
        access.admin();
        return data.rows(
                "select kullanici_id,okul_no_veya_sicil,ad,soyad,kurumsal_eposta,aktif_mi from"
                    + " kullanici order by kullanici_id");
    }
}
