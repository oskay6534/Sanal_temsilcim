package com.sanaltemsilcim.gorev4_academic.catalog;

import static com.sanaltemsilcim.common.ApiProblem.*;
import static com.sanaltemsilcim.gorev4_academic.catalog.CatalogInput.*;
import static com.sanaltemsilcim.gorev4_academic.catalog.CatalogResponse.*;

import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CatalogService {
    private final CatalogRepository data;
    private final AcademicAccess access;

    public CatalogService(CatalogRepository data, AcademicAccess access) {
        this.data = data;
        this.access = access;
    }

    List<FacultyView> faculties() {
        return data.mapped(FacultyView.class, "select * from fakulte order by ad");
    }

    FacultyView createFaculty(Faculty f) {
        access.admin();
        return data.mappedRow(
                FacultyView.class,
                "insert into fakulte(ad) values(?) returning *",
                f.getAd().strip());
    }

    FacultyView updateFaculty(long id, Faculty f) {
        access.admin();
        return data.mappedRow(
                FacultyView.class,
                "update fakulte set ad=? where fakulte_id=? returning *",
                f.getAd().strip(),
                id);
    }

    List<DepartmentView> departments(Long fakulteId) {
        return fakulteId == null
                ? data.mapped(DepartmentView.class, "select * from bolum order by ad")
                : data.mapped(
                        DepartmentView.class,
                        "select * from bolum where fakulte_id=? order by ad",
                        fakulteId);
    }

    DepartmentView createDepartment(Department d) {
        access.admin();
        return data.mappedRow(
                DepartmentView.class,
                "insert into bolum(fakulte_id,ad,bolum_kodu) values(?,?,?) returning *",
                d.getFakulteId(),
                d.getAd().strip(),
                d.getKod().strip());
    }

    DepartmentView updateDepartment(long id, Department d) {
        access.admin();
        return data.mappedRow(
                DepartmentView.class,
                "update bolum set fakulte_id=?,ad=?,bolum_kodu=? where bolum_id=? returning *",
                d.getFakulteId(),
                d.getAd().strip(),
                d.getKod().strip(),
                id);
    }

    List<Map<String, Object>> departmentStudents(long id) {
        access.admin();
        return data.rows(
                "select p.*,k.ad,k.soyad,k.aktif_mi from ogrenci_profil p join kullanici k"
                    + " using(kullanici_id) where p.bolum_id=? and exists (select 1 from"
                    + " kullanici_rol kr join rol using(rol_id) where"
                    + " kr.kullanici_id=k.kullanici_id and rol_adi='OGRENCI')",
                id);
    }

    List<Map<String, Object>> activeInstructors() {
        access.admin();
        return data.rows(
                """
                select distinct k.kullanici_id, k.ad, k.soyad
                from akademisyen_profil p
                join kullanici k using (kullanici_id)
                join kullanici_rol kr using (kullanici_id)
                join rol r using (rol_id)
                where k.aktif_mi and r.rol_adi = 'AKADEMISYEN'
                order by k.ad, k.soyad, k.kullanici_id
                """);
    }

    List<Map<String, Object>> departmentInstructors(long id) {
        access.admin();
        return data.rows(
                "select p.*,k.ad,k.soyad,k.aktif_mi from akademisyen_profil p join kullanici k"
                    + " using(kullanici_id) join kullanici_rol kr using(kullanici_id) join rol"
                    + " using(rol_id) where p.bolum_id=? and rol_adi='AKADEMISYEN'",
                id);
    }

    List<RoomView> rooms() {
        return data.mapped(RoomView.class, "select * from derslik order by bina_adi,oda_kodu");
    }

    RoomView createRoom(Room r) {
        access.admin();
        return data.mappedRow(
                RoomView.class,
                "insert into derslik(bina_adi,oda_kodu,kapasite) values(?,?,?) returning *",
                r.getBina().strip(),
                r.getOda().strip(),
                r.getKapasite());
    }

    @Transactional
    RoomView updateRoom(long id, Room r) {
        access.admin();
        data.lockSchedule();
        if (data.exists(
                """
select 1 from acilan_ders d where d.aktif_mi and d.kontenjan>? and (
    exists(select 1 from ders_programi p where p.acilan_ders_id=d.acilan_ders_id and p.derslik_id=?)
    or exists(select 1 from ders_oturumu o where o.acilan_ders_id=d.acilan_ders_id and o.derslik_id=?
       and o.bitis>now() and o.durum in ('PLANLANDI','YAPILACAK','ERTELENDI')))
""",
                r.getKapasite(),
                id,
                id)) throw conflict("Derslik kapasitesi mevcut ders kontenjanının altında olamaz.");
        return data.mappedRow(
                RoomView.class,
                "update derslik set bina_adi=?,oda_kodu=?,kapasite=? where derslik_id=? returning"
                    + " *",
                r.getBina().strip(),
                r.getOda().strip(),
                r.getKapasite(),
                id);
    }

    List<CourseView> courses() {
        return data.mapped(CourseView.class, "select * from ders order by ders_kodu");
    }

    CourseView createCourse(Course d) {
        access.admin();
        return data.mappedRow(
                CourseView.class,
                "insert into ders(bolum_id,ders_kodu,ders_adi,kredi,akts) values(?,?,?,?,?)"
                    + " returning *",
                d.getBolumId(),
                d.getKod().strip(),
                d.getAd().strip(),
                d.getKredi(),
                d.getAkts());
    }

    @Transactional
    CourseView updateCourse(long id, Course d) {
        access.admin();
        data.lockSchedule();
        if (data.exists(
                """
                select 1 from acilan_ders a join akademik_sinif s using(sinif_id)
                where a.ders_id=? and s.bolum_id<>?
                """,
                id,
                d.getBolumId())) throw conflict("Açılan dersin sınıfı yeni bölümle uyumsuz.");
        return data.mappedRow(
                CourseView.class,
                "update ders set bolum_id=?,ders_kodu=?,ders_adi=?,kredi=?,akts=? where ders_id=?"
                    + " returning *",
                d.getBolumId(),
                d.getKod().strip(),
                d.getAd().strip(),
                d.getKredi(),
                d.getAkts(),
                id);
    }

    List<SemesterView> semesters() {
        return data.mapped(
                SemesterView.class, "select * from akademik_donem order by yil desc,donem_id desc");
    }

    SemesterView createSemester(Semester d) {
        access.admin();
        return data.mappedRow(
                SemesterView.class,
                "insert into akademik_donem(yil,donem_tipi) values(?,?) returning *",
                d.getYil(),
                d.getTip().name());
    }

    @Transactional
    SemesterView activateSemester(long id) {
        access.admin();
        data.lockSchedule();
        if (!data.exists("select 1 from akademik_donem where donem_id=?", id)) throw missing();
        data.update("update akademik_donem set aktif_mi=false where aktif_mi and donem_id<>?", id);
        return data.mappedRow(
                SemesterView.class,
                "update akademik_donem set aktif_mi=true where donem_id=? returning *",
                id);
    }

    List<ClassView> classes() {
        return data.mapped(
                ClassView.class, "select * from akademik_sinif order by bolum_id,duzey,ad");
    }

    @Transactional
    ClassView createClass(SchoolClass s) {
        access.admin();
        data.lockSchedule();
        checkAdvisor(s);
        return data.mappedRow(
                ClassView.class,
                "insert into akademik_sinif(bolum_id,ad,duzey,danisman_id) values(?,?,?,?)"
                    + " returning *",
                s.getBolumId(),
                s.getAd().strip(),
                s.getDuzey(),
                s.getDanismanId());
    }

    @Transactional
    ClassView updateClass(long id, SchoolClass s) {
        access.admin();
        data.lockSchedule();
        checkAdvisor(s);
        if (data.exists(
                """
select 1 from sinif_ogrenci m join ogrenci_profil o on o.kullanici_id=m.ogrenci_id
where m.sinif_id=? and (o.bolum_id<>? or o.sinif_duzeyi<>?)
union all select 1 from acilan_ders d join ders using(ders_id) where d.sinif_id=? and ders.bolum_id<>?
""",
                id,
                s.getBolumId(),
                s.getDuzey(),
                id,
                s.getBolumId()))
            throw conflict("Mevcut öğrenci veya ders kayıtları yeni sınıf bilgileriyle uyumsuz.");
        ClassView updated =
                data.mappedRow(
                        ClassView.class,
                        "update akademik_sinif set bolum_id=?,ad=?,duzey=?,danisman_id=? where"
                            + " sinif_id=? returning *",
                        s.getBolumId(),
                        s.getAd().strip(),
                        s.getDuzey(),
                        s.getDanismanId(),
                        id);
        data.update(
                "update ogrenci_profil set danisman_id=? where kullanici_id in (select ogrenci_id"
                    + " from sinif_ogrenci where sinif_id=?)",
                s.getDanismanId(),
                id);
        return updated;
    }

    @Transactional
    void addStudent(long id, long student) {
        access.admin();
        data.lockSchedule();
        if (!data.exists(
                """
select 1 from akademik_sinif s join ogrenci_profil p using(bolum_id)
where s.sinif_id=? and p.kullanici_id=? and s.duzey=p.sinif_duzeyi and exists (
    select 1 from kullanici_rol k join rol using(rol_id) where k.kullanici_id=p.kullanici_id and rol_adi='OGRENCI')
""",
                id,
                student)) throw invalid("Sınıf ve öğrenci bölüm veya düzey bilgileri uyuşmuyor.");
        data.update(
                "insert into sinif_ogrenci values(?,?) on conflict(sinif_id,ogrenci_id) do nothing",
                id,
                student);
        data.update(
                "update ogrenci_profil set danisman_id=(select danisman_id from akademik_sinif"
                    + " where sinif_id=?) where kullanici_id=?",
                id,
                student);
    }

    @Transactional
    void removeStudent(long id, long student) {
        access.admin();
        data.lockSchedule();
        if (data.update("delete from sinif_ogrenci where sinif_id=? and ogrenci_id=?", id, student)
                > 0) {
            data.update("update ogrenci_profil set danisman_id=null where kullanici_id=?", student);
        }
    }

    List<Map<String, Object>> classStudents(long id) {
        if (!access.role("ADMIN")
                && !data.exists(
                        "select 1 from akademik_sinif where sinif_id=? and danisman_id=?",
                        id,
                        access.userId())) throw forbidden();
        return data.rows(
                "select k.kullanici_id,k.ad,k.soyad from sinif_ogrenci s join kullanici k on"
                    + " k.kullanici_id=s.ogrenci_id where s.sinif_id=?",
                id);
    }

    List<Map<String, Object>> classCourses(long id) {
        return data.rows(
                "select d.*,c.ders_kodu,c.ders_adi from acilan_ders d join ders c using(ders_id)"
                    + " where sinif_id=?",
                id);
    }

    List<Map<String, Object>> classSchedule(long id) {
        return data.rows(
                "select p.*,d.donem_id from ders_programi p join acilan_ders d"
                    + " using(acilan_ders_id) join akademik_donem a using(donem_id) where"
                    + " d.sinif_id=? and d.aktif_mi and a.aktif_mi order by"
                    + " p.gun,p.baslangic_saati",
                id);
    }

    private void checkAdvisor(SchoolClass s) {
        if (s.getDanismanId() != null
                && !data.exists(
                        """
select 1 from akademisyen_profil a join kullanici k using(kullanici_id)
where k.aktif_mi and a.bolum_id=? and a.kullanici_id=? and exists (
    select 1 from kullanici_rol kr join rol using(rol_id) where kr.kullanici_id=k.kullanici_id and rol_adi='AKADEMISYEN')
""",
                        s.getBolumId(),
                        s.getDanismanId()))
            throw invalid("Danışman ilgili bölümde aktif bir akademisyen olmalıdır.");
    }
}
