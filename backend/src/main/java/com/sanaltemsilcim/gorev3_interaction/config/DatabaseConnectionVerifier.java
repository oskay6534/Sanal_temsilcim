package com.sanaltemsilcim.gorev3_interaction.config;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Açılışta pgAdmin'deki PostgreSQL veritabanına bağlanıldığını ve bu servisin kullandığı tabloların
 * orada bulunduğunu doğrular. Eksik tablo varsa uygulama anlaşılır bir mesajla durur (tabloları
 * Spring değil, SQL şeması oluşturur).
 */
@Slf4j
@Component
public class DatabaseConnectionVerifier implements ApplicationRunner {

    /**
     * interaction-service'in kendi 7 tablosu (05_interaction_extension.sql) + B yapısından
     * (01_schema.sql) okuduğu 5 dış tablo.
     */
    private static final List<String> REQUIRED_TABLES =
            List.of(
                    "anket",
                    "anket_secenek",
                    "anket_oy",
                    "talep",
                    "talep_durum_gecmis",
                    "proje_ekip",
                    "proje_ekip_uye",
                    "kullanici",
                    "ogrenci_profil",
                    "acilan_ders",
                    "ogrenci_ders_kayit");

    private final JdbcTemplate jdbc;

    public DatabaseConnectionVerifier(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        String db = jdbc.queryForObject("select current_database()", String.class);
        String user = jdbc.queryForObject("select current_user", String.class);
        log.info("PostgreSQL bağlantısı başarılı: veritabanı='{}', kullanıcı='{}'", db, user);

        List<String> missing = new ArrayList<>();
        for (String table : REQUIRED_TABLES) {
            Boolean exists =
                    jdbc.queryForObject(
                            "select to_regclass(?) is not null", Boolean.class, "public." + table);
            if (Boolean.FALSE.equals(exists)) {
                missing.add(table);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException(
                    "'"
                            + db
                            + "' veritabanında şu tablolar yok: "
                            + missing
                            + ". Önce pgAdmin'de database/complete_schema.sql dosyasını"
                            + " çalıştırın.");
        }
        log.info("Şema doğrulandı: gerekli {} tablo veritabanında mevcut.", REQUIRED_TABLES.size());
    }
}
