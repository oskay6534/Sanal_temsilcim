package com.sanaltemsilcim.gorev4_academic.course;

import static com.sanaltemsilcim.common.ApiProblem.*;
import static com.sanaltemsilcim.gorev4_academic.course.CourseInput.*;

import com.sanaltemsilcim.common.CourseEvent;
import com.sanaltemsilcim.gorev4_academic.catalog.CatalogRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

// TASARIM KALIBI | Facade | Şube, kayıt, program ve oturum işlemleri için erişim, zaman ve veri
// bileşenlerini tek servis üzerinden koordine eder.
@Service
public class CourseService {
    private final AcademicAccess access;
    private final CatalogRepository data;
    private final ApplicationEventPublisher events;
    private final CourseTimePolicy timePolicy;

    public CourseService(
            AcademicAccess access,
            CatalogRepository data,
            ApplicationEventPublisher events,
            CourseTimePolicy timePolicy) {
        this.access = access;
        this.data = data;
        this.events = events;
        this.timePolicy = timePolicy;
    }

    @Transactional
    public Map<String, Object> open(Offering input) {
        data.lockSchedule();
        long instructor =
                input.getAkademisyenId() == null ? access.userId() : input.getAkademisyenId();
        if (!access.role("ADMIN")
                && (!access.role("AKADEMISYEN")
                        || instructor != access.userId()
                        || !data.exists(
                                """
                                select 1 from ders d join akademisyen_profil p using(bolum_id)
                                where d.ders_id=? and p.kullanici_id=?
                                """,
                                input.getDersId(),
                                instructor))) throw forbidden();
        if (!data.exists(
                "select 1 from akademik_donem where donem_id=? and aktif_mi", input.getDonemId()))
            throw invalid("Dönem aktif olmalıdır.");
        requireInstructor(instructor);
        if (input.getSinifId() != null
                && !data.exists(
                        """
select 1 from akademik_sinif s join ders d using(bolum_id) where s.sinif_id=? and d.ders_id=?
""",
                        input.getSinifId(),
                        input.getDersId())) throw invalid("Ders ve sınıf aynı bölümde olmalıdır.");
        long id =
                data.id(
                        """
insert into acilan_ders(ders_id,donem_id,akademisyen_id,sube_kodu,kontenjan,sinif_id)
values(?,?,?,?,?,?) returning acilan_ders_id
""",
                        input.getDersId(),
                        input.getDonemId(),
                        instructor,
                        input.getSube().strip(),
                        input.getKontenjan(),
                        input.getSinifId());
        audit("DERS_AC", "acilan_ders", id);
        return groupDetail(id);
    }

    public Map<String, Object> groupDetail(long ders) {
        return data.row(
                "select d.*,g.grup_id,g.ad grup_adi from acilan_ders d join ders_grubu g"
                    + " using(acilan_ders_id) where d.acilan_ders_id=?",
                ders);
    }

    @Transactional
    public Map<String, Object> update(long ders, Management input) {
        data.lockSchedule();
        access.requireManage(ders);
        if (input.getAkademisyenId() != access.userId()) access.admin();
        requireInstructor(input.getAkademisyenId());
        if (data.exists(
                "select 1 from vw_ders_kontenjan where acilan_ders_id=? and kayitli>?",
                ders,
                input.getKontenjan())) {
            throw conflict("Kontenjan mevcut kayıt sayısından az olamaz.");
        }
        Map<String, Object> result =
                data.row(
                        """
update acilan_ders set akademisyen_id=?,kontenjan=?,aktif_mi=? where acilan_ders_id=? returning *
""",
                        input.getAkademisyenId(),
                        input.getKontenjan(),
                        input.isAktif(),
                        ders);
        if (input.isAktif()) {
            validateTimetable(ders);
        }
        audit("DERS_GUNCELLE", "acilan_ders", ders);
        return result;
    }

    private void validateTimetable(long ders) {
        for (Map<String, Object> p :
                data.rows("select * from ders_programi where acilan_ders_id=?", ders)) {
            timePolicy.checkSchedule(
                    ders,
                    ((Number) p.get("program_id")).longValue(),
                    ((Number) p.get("derslik_id")).longValue(),
                    (String) p.get("gun"),
                    ((java.sql.Time) p.get("baslangic_saati")).toLocalTime(),
                    ((java.sql.Time) p.get("bitis_saati")).toLocalTime());
        }
        for (Map<String, Object> o :
                data.rows(
                        """
select oturum_id,derslik_id,baslangic,bitis from ders_oturumu where acilan_ders_id=?
and durum in ('PLANLANDI','YAPILACAK','ERTELENDI') and bitis>now()
""",
                        ders)) {
            timePolicy.checkSession(
                    ders,
                    ((Number) o.get("oturum_id")).longValue(),
                    ((Number) o.get("derslik_id")).longValue(),
                    ((java.sql.Timestamp) o.get("baslangic")).toInstant().atOffset(ZoneOffset.UTC),
                    ((java.sql.Timestamp) o.get("bitis")).toInstant().atOffset(ZoneOffset.UTC));
        }
    }

    @Transactional
    public void enrollment(long ders, long ogrenci, boolean active) {
        data.lockSchedule();
        access.requireManage(ders);
        data.row("select acilan_ders_id from acilan_ders where acilan_ders_id=?", ders);
        if (active
                && !data.exists(
                        """
select 1 from kullanici_rol join rol using(rol_id) where kullanici_id=? and rol_adi='OGRENCI'
""",
                        ogrenci))
            throw invalid("Yalnızca öğrenci rolü bulunan kullanıcılar derse kaydedilebilir.");
        data.update("call sp_ogrenci_ders_kaydi(?,?,?)", ders, ogrenci, active);
        audit(active ? "DERS_KAYDET" : "DERS_KAYDI_BITIR", "acilan_ders", ders);
    }

    @Transactional
    public Map<String, Object> schedule(long ders, Long id, Schedule input) {
        data.lockSchedule();
        access.requireManage(ders);
        timePolicy.checkSchedule(
                ders,
                id == null ? -1 : id,
                input.getDerslikId(),
                input.getGun().name(),
                input.getBaslangic(),
                input.getBitis());
        Map<String, Object> result =
                id == null
                        ? data.row(
                                """
insert into ders_programi(acilan_ders_id,derslik_id,gun,baslangic_saati,bitis_saati) values(?,?,?,?,?) returning *
""",
                                ders,
                                input.getDerslikId(),
                                input.getGun().name(),
                                input.getBaslangic(),
                                input.getBitis())
                        : data.row(
                                """
update ders_programi set derslik_id=?,gun=?,baslangic_saati=?,bitis_saati=?
where program_id=? and acilan_ders_id=? returning *
""",
                                input.getDerslikId(),
                                input.getGun().name(),
                                input.getBaslangic(),
                                input.getBitis(),
                                id,
                                ders);
        publish(
                ders,
                ((Number) result.get("program_id")).longValue(),
                "PROGRAM_DEGISIKLIGI",
                "Haftalık ders programı güncellendi.");
        return result;
    }

    @Transactional
    public void removeSchedule(long ders, long id) {
        data.lockSchedule();
        access.requireManage(ders);
        if (data.update(
                        "delete from ders_programi where program_id=? and acilan_ders_id=?",
                        id,
                        ders)
                == 0) throw missing();
        publish(ders, id, "PROGRAM_DEGISIKLIGI", "Haftalık ders programından bir saat kaldırıldı.");
    }

    @Transactional
    public Map<String, Object> createSession(long ders, Session input) {
        data.lockSchedule();
        access.requireManage(ders);
        timePolicy.checkSession(
                ders, -1, input.getDerslikId(), input.getBaslangic(), input.getBitis());
        return data.row(
                """
insert into ders_oturumu(acilan_ders_id,derslik_id,baslangic,bitis,degistiren_id) values(?,?,?,?,?) returning *
""",
                ders,
                input.getDerslikId(),
                input.getBaslangic(),
                input.getBitis(),
                access.userId());
    }

    @Transactional
    public Map<String, Object> changeSession(long ders, long id, Change input) {
        data.lockSchedule();
        access.requireManage(ders);
        var eski =
                data.row(
                        "select * from ders_oturumu where oturum_id=? and acilan_ders_id=? for"
                            + " update",
                        id,
                        ders);
        Status once = Status.valueOf((String) eski.get("durum"));
        if (once == input.getDurum() && input.getDurum() != Status.ERTELENDI) return eski;
        if (once == Status.TAMAMLANDI
                || once == Status.IPTAL_EDILDI
                || input.getDurum() == Status.PLANLANDI) {
            throw conflict("Bu ders durumu geçişine izin verilmiyor.");
        }
        if (input.getDurum() == Status.ERTELENDI) {
            if (input.getYeniOturum() == null)
                throw invalid("Erteleme için yeni tarih, saat ve derslik zorunludur.");
            Session yeni = input.getYeniOturum();
            timePolicy.checkSession(
                    ders, id, yeni.getDerslikId(), yeni.getBaslangic(), yeni.getBitis());
        } else if (input.getYeniOturum() != null)
            throw invalid("Yeni oturum yalnızca ertelemede verilir.");
        Session yeni = input.getYeniOturum();
        var result =
                yeni == null
                        ? data.row(
                                """
update ders_oturumu set durum=?,neden=?,degistiren_id=? where oturum_id=? returning *
""",
                                input.getDurum().name(),
                                input.getNeden(),
                                access.userId(),
                                id)
                        : data.row(
                                """
update ders_oturumu set durum=?,neden=?,degistiren_id=?,derslik_id=?,baslangic=?,bitis=?
where oturum_id=? returning *
""",
                                input.getDurum().name(),
                                input.getNeden(),
                                access.userId(),
                                yeni.getDerslikId(),
                                yeni.getBaslangic(),
                                yeni.getBitis(),
                                id);
        switch (input.getDurum()) {
            case YAPILACAK -> publish(ders, id, "DERS_YAPILACAK", "Ders oturumu yapılacak.");
            case IPTAL_EDILDI -> publish(ders, id, "DERS_IPTALI", "Bir ders oturumu iptal edildi.");
            case ERTELENDI ->
                    publish(
                            ders,
                            id,
                            "DERS_ERTELEME",
                            "Ders oturumu için yeni başlangıç: "
                                    + input.getYeniOturum().getBaslangic());
            default -> {}
        }
        audit("OTURUM_DURUMU", "ders_oturumu", id);
        return result;
    }

    private void requireInstructor(long id) {
        if (!data.exists(
                "select 1 from akademisyen_profil join kullanici using(kullanici_id) join"
                    + " kullanici_rol using(kullanici_id) join rol using(rol_id) where"
                    + " kullanici_id=? and aktif_mi and rol_adi='AKADEMISYEN'",
                id)) {
            throw invalid("Aktif bir akademisyen seçilmelidir.");
        }
    }

    private void audit(String tip, String tablo, long id) {
        data.update(
                "insert into denetim_kaydi(kullanici_id,islem_tipi,hedef_tablo,hedef_id)"
                    + " values(?,?,?,?)",
                access.userId(),
                tip,
                tablo,
                id);
    }

    private void publish(long ders, long id, String tip, String mesaj) {

        long olayId =
                data.id(
                        """
insert into akademik_bildirim_olayi(acilan_ders_id,referans_id,tip,baslik,mesaj)
values(?,?,?,'Akademik güncelleme',?) returning olay_id
""",
                        ders,
                        id,
                        tip,
                        mesaj);
        // TASARIM KALIBI | Observer | Ders oturumu değişikliğini CourseEvent olarak yayımlar.
        // Bildirimi Resource modülündeki dinleyici üretir.
        events.publishEvent(new CourseEvent(olayId));
    }
}
