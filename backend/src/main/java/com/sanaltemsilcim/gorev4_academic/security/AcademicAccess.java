package com.sanaltemsilcim.gorev4_academic.security;

import com.sanaltemsilcim.common.ApiProblem;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AcademicAccess {
    private final JdbcTemplate jdbc;
    public AcademicAccess(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public long userId() { return Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getName()); }
    public boolean role(String rol) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(yetki -> yetki.getAuthority().equals(rol));
    }
    public void admin() { if (!role("ADMIN")) throw ApiProblem.forbidden(); }
    public boolean manages(long ders) {
        return role("ADMIN") || (role("AKADEMISYEN") && exists("select 1 from acilan_ders where acilan_ders_id=? and akademisyen_id=?", ders, userId()));
    }
    public boolean enrolled(long ders, long kullanici) {
        return Boolean.TRUE.equals(jdbc.queryForObject("select fn_aktif_ders_kaydi(?,?)", Boolean.class, ders, kullanici));
    }
    public boolean reads(long ders) { return manages(ders) || (role("OGRENCI") && enrolled(ders, userId())); }
    public void requireRead(long ders) { if (!reads(ders)) throw ApiProblem.forbidden(); }
    public void requireManage(long ders) { if (!manages(ders)) throw ApiProblem.forbidden(); }
    public void requireStudent(long ders) { if (!role("OGRENCI") || !enrolled(ders,userId())) throw ApiProblem.forbidden(); }
    public long course(long grup) {
        return jdbc.queryForList("select acilan_ders_id from ders_grubu where grup_id=?", Long.class, grup)
                .stream().findFirst().orElseThrow(ApiProblem::missing);
    }
    public long group(long ders) {
        return jdbc.queryForList("select grup_id from ders_grubu where acilan_ders_id=?", Long.class, ders)
                .stream().findFirst().orElseThrow(ApiProblem::missing);
    }
    public List<Long> recipients(long ders) {
        return jdbc.queryForList("""
                select ogrenci_id from fn_ders_aktif_ogrencileri(?)
                """, Long.class, ders);
    }
    private boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(jdbc.queryForObject("select exists ("+sql+")", Boolean.class, args));
    }
}
