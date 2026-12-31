package com.sanaltemsilcim.gorev3_interaction.common.academic;

import java.util.Optional;

/**
 * Akademik modülün (B yapısı) tablolarına yalnızca OKUMA amaçlı erişim sözleşmesi.
 * Servisler ve zincir halkaları bu arayüze bağımlıdır; gerçek uygulama JDBC ile
 * veritabanından okur, testlerde ise Mockito ile taklit edilir.
 */
public interface AcademicLookup {

    /** acilan_ders tablosunda kayıt var mı? */
    boolean courseExists(Long acilanDersId);

    /** acilan_ders.kontenjan değeri (ders yoksa boş). */
    Optional<Integer> findCourseQuota(Long acilanDersId);

    /** ogrenci_ders_kayit'ta durum = 'AKTIF' olan kaydı var mı? */
    boolean isActiveStudentOfCourse(Long studentId, Long acilanDersId);

    /** Kullanıcı dersin akademisyeni mi veya yönetici mi? */
    boolean isInstructorOrAdmin(Long userId, Long acilanDersId);
}
