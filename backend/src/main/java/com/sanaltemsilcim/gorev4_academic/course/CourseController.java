package com.sanaltemsilcim.gorev4_academic.course;

import static com.sanaltemsilcim.gorev4_academic.course.CourseInput.*;
import com.sanaltemsilcim.gorev4_academic.catalog.CatalogRepository;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/academic")
public class CourseController {
    private final CourseService service;
    private final CatalogRepository data;
    private final AcademicAccess access;
    public CourseController(CourseService service,CatalogRepository data,AcademicAccess access) {
        this.service=service; this.data=data; this.access=access;
    }

    @GetMapping("/offerings")
    List<Map<String,Object>> offerings() {
        return data.rows("""
                select d.*,c.ders_kodu,c.ders_adi,g.grup_id,q.kayitli,q.doluluk_yuzdesi
                from acilan_ders d join ders c using(ders_id) join ders_grubu g using(acilan_ders_id)
                join vw_ders_kontenjan q using(acilan_ders_id) where (? or d.aktif_mi) order by d.donem_id desc,c.ders_kodu,d.sube_kodu
                """,access.role("ADMIN"));
    }
    @PostMapping("/offerings")
    Map<String,Object> open(@Valid @RequestBody Offering input) { return service.open(input); }
    @GetMapping("/offerings/{ders}")
    Map<String,Object> offering(@PathVariable long ders) { access.requireRead(ders); return service.groupDetail(ders); }
    @PutMapping("/offerings/{ders}")
    Map<String,Object> update(@PathVariable long ders,@Valid @RequestBody Management input) { return service.update(ders,input); }
    @GetMapping("/offerings/{ders}/students")
    List<Map<String,Object>> students(@PathVariable long ders) {
        access.requireManage(ders);
        return data.rows("""
                select k.ogrenci_id,u.ad,u.soyad,k.kayit_tarihi from vw_aktif_ders_kayitlari k
                join kullanici u on u.kullanici_id=k.ogrenci_id where acilan_ders_id=? order by u.ad,u.soyad
                """,ders);
    }
    @PutMapping("/offerings/{ders}/students/{ogrenci}")
    void enroll(@PathVariable long ders,@PathVariable long ogrenci) { service.enrollment(ders,ogrenci,true); }
    @DeleteMapping("/offerings/{ders}/students/{ogrenci}")
    void remove(@PathVariable long ders,@PathVariable long ogrenci) { service.enrollment(ders,ogrenci,false); }
    @GetMapping("/offerings/{ders}/students/{ogrenci}/history")
    List<Map<String,Object>> enrollmentHistory(@PathVariable long ders,@PathVariable long ogrenci) {
        if (ogrenci!=access.userId()) access.requireManage(ders);
        return data.rows("""
                select h.* from ders_kayit_gecmisi h join ogrenci_ders_kayit k using(kayit_id)
                where k.acilan_ders_id=? and k.ogrenci_id=? order by h.gecmis_id
                """,ders,ogrenci);
    }
    @GetMapping("/me/offerings")
    List<Map<String,Object>> myCourses() {
        return data.rows("""
                select d.*,c.ders_kodu,c.ders_adi,g.grup_id from acilan_ders d join ders c using(ders_id)
                join ders_grubu g using(acilan_ders_id)
                where d.akademisyen_id=? or fn_aktif_ders_kaydi(d.acilan_ders_id,?) order by d.donem_id desc,c.ders_kodu
                """,access.userId(),access.userId());
    }
    @GetMapping("/me/schedule")
    List<Map<String,Object>> mySchedule(@RequestParam(required=false) Long donem) {
        if (!access.role("AKADEMISYEN") && !access.role("OGRENCI")) return List.of();
        String view=access.role("AKADEMISYEN")?"vw_akademisyen_ders_programi":"vw_ogrenci_ders_programi";
        String column=access.role("AKADEMISYEN")?"akademisyen_id":"ogrenci_id";
        return data.rows("select * from "+view+" where "+column+"=? and (cast(? as bigint) is null or donem_id=?) order by gun,baslangic_saati",
                access.userId(),donem,donem);
    }
    @GetMapping("/groups/{grup}")
    Map<String,Object> group(@PathVariable long grup) {
        long ders=access.course(grup); access.requireRead(ders); return service.groupDetail(ders);
    }
    @GetMapping("/groups/{grup}/members")
    List<Map<String,Object>> members(@PathVariable long grup) {
        long ders=access.course(grup); access.requireRead(ders);
        return data.rows("""
                select k.kullanici_id,k.ad,k.soyad,(d.akademisyen_id=k.kullanici_id) yonetici
                from acilan_ders d join kullanici k on k.kullanici_id=d.akademisyen_id or fn_aktif_ders_kaydi(d.acilan_ders_id,k.kullanici_id)
                where d.acilan_ders_id=? and k.aktif_mi order by yonetici desc,k.ad,k.soyad
                """,ders);
    }
    @GetMapping("/groups/{grup}/membership")
    Map<String,Boolean> membership(@PathVariable long grup) { return Map.of("aktif",access.reads(access.course(grup))); }
    @GetMapping("/offerings/{ders}/schedule")
    List<Map<String,Object>> schedules(@PathVariable long ders) {
        access.requireRead(ders); return data.rows("select * from ders_programi where acilan_ders_id=? order by gun,baslangic_saati",ders);
    }
    @PostMapping("/offerings/{ders}/schedule")
    Map<String,Object> schedule(@PathVariable long ders,@Valid @RequestBody Schedule input) { return service.schedule(ders,null,input); }
    @PutMapping("/offerings/{ders}/schedule/{id}")
    Map<String,Object> updateSchedule(@PathVariable long ders,@PathVariable long id,@Valid @RequestBody Schedule input) { return service.schedule(ders,id,input); }
    @DeleteMapping("/offerings/{ders}/schedule/{id}")
    void removeSchedule(@PathVariable long ders,@PathVariable long id) { service.removeSchedule(ders,id); }
    @PostMapping("/offerings/{ders}/sessions")
    Map<String,Object> createSession(@PathVariable long ders,@Valid @RequestBody Session input) { return service.createSession(ders,input); }
    @GetMapping("/offerings/{ders}/sessions")
    List<Map<String,Object>> sessions(@PathVariable long ders) {
        access.requireRead(ders); return data.rows("select * from ders_oturumu where acilan_ders_id=? order by baslangic",ders);
    }
    @PatchMapping("/offerings/{ders}/sessions/{id}")
    Map<String,Object> changeSession(@PathVariable long ders,@PathVariable long id,@Valid @RequestBody Change input) { return service.changeSession(ders,id,input); }
    @GetMapping("/offerings/{ders}/sessions/{id}/history")
    List<Map<String,Object>> sessionHistory(@PathVariable long ders,@PathVariable long id) {
        access.requireRead(ders);
        return data.rows("select h.* from ders_durum_gecmisi h join ders_oturumu o using(oturum_id) where o.acilan_ders_id=? and h.oturum_id=? order by h.gecmis_id",ders,id);
    }
}
