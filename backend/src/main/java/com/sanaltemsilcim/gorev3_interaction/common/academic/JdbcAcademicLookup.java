package com.sanaltemsilcim.gorev3_interaction.common.academic;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * AcademicLookup'ın JdbcTemplate ile yazılmış gerçek uygulaması. Tablolar bu servise ait olmadığı
 * için JPA entity'si yazılmaz, salt okunur SQL kullanılır.
 */
@Component
@RequiredArgsConstructor
public class JdbcAcademicLookup implements AcademicLookup {

    private final JdbcTemplate jdbc;

    @Override
    public boolean courseExists(Long acilanDersId) {
        return exists(
                "SELECT EXISTS (SELECT 1 FROM acilan_ders WHERE acilan_ders_id = ?)", acilanDersId);
    }

    @Override
    public Optional<Integer> findCourseQuota(Long acilanDersId) {
        List<Integer> result =
                jdbc.queryForList(
                        "SELECT kontenjan FROM acilan_ders WHERE acilan_ders_id = ?",
                        Integer.class,
                        acilanDersId);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(result.get(0));
    }

    @Override
    public boolean isActiveStudentOfCourse(Long studentId, Long acilanDersId) {
        return exists("select fn_aktif_ders_kaydi(?,?)", acilanDersId, studentId);
    }

    @Override
    public boolean isInstructorOrAdmin(Long userId, Long acilanDersId) {
        return exists(
                """
SELECT EXISTS (
    SELECT 1 FROM acilan_ders WHERE acilan_ders_id=? AND akademisyen_id=?
    UNION ALL
    SELECT 1 FROM kullanici_rol JOIN rol USING(rol_id) WHERE kullanici_id=? AND rol_adi='ADMIN')
""",
                acilanDersId,
                userId,
                userId);
    }

    private boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, args));
    }
}
