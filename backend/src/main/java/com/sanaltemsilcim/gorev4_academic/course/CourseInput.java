package com.sanaltemsilcim.gorev4_academic.course;

import jakarta.validation.constraints.*;

import java.time.*;

public final class CourseInput {
    private CourseInput() {}

    public static class Offering {
        @Positive private long dersId;
        @Positive private long donemId;
        @Positive private Long akademisyenId;

        @NotBlank
        @Size(max = 10)
        private String sube;

        @Positive private int kontenjan;
        @Positive private Long sinifId;

        public Offering() {}

        public Offering(
                long dersId,
                long donemId,
                Long akademisyenId,
                String sube,
                int kontenjan,
                Long sinifId) {
            this.dersId = dersId;
            this.donemId = donemId;
            this.akademisyenId = akademisyenId;
            this.sube = sube;
            this.kontenjan = kontenjan;
            this.sinifId = sinifId;
        }

        public long getDersId() {
            return dersId;
        }

        public void setDersId(long dersId) {
            this.dersId = dersId;
        }

        public long getDonemId() {
            return donemId;
        }

        public void setDonemId(long donemId) {
            this.donemId = donemId;
        }

        public Long getAkademisyenId() {
            return akademisyenId;
        }

        public void setAkademisyenId(Long akademisyenId) {
            this.akademisyenId = akademisyenId;
        }

        public String getSube() {
            return sube;
        }

        public void setSube(String sube) {
            this.sube = sube;
        }

        public int getKontenjan() {
            return kontenjan;
        }

        public void setKontenjan(int kontenjan) {
            this.kontenjan = kontenjan;
        }

        public Long getSinifId() {
            return sinifId;
        }

        public void setSinifId(Long sinifId) {
            this.sinifId = sinifId;
        }
    }

    public static class Management {
        @Positive private long akademisyenId;
        @Positive private int kontenjan;
        private boolean aktif;

        public Management() {}

        public Management(long akademisyenId, int kontenjan, boolean aktif) {
            this.akademisyenId = akademisyenId;
            this.kontenjan = kontenjan;
            this.aktif = aktif;
        }

        public long getAkademisyenId() {
            return akademisyenId;
        }

        public void setAkademisyenId(long akademisyenId) {
            this.akademisyenId = akademisyenId;
        }

        public int getKontenjan() {
            return kontenjan;
        }

        public void setKontenjan(int kontenjan) {
            this.kontenjan = kontenjan;
        }

        public boolean isAktif() {
            return aktif;
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
        }
    }

    public enum Day {
        Pazartesi,
        Sali,
        Carsamba,
        Persembe,
        Cuma,
        Cumartesi,
        Pazar
    }

    public static class Schedule {
        @Positive private long derslikId;
        @NotNull private Day gun;
        @NotNull private LocalTime baslangic;
        @NotNull private LocalTime bitis;

        public Schedule() {}

        public Schedule(long derslikId, Day gun, LocalTime baslangic, LocalTime bitis) {
            this.derslikId = derslikId;
            this.gun = gun;
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public long getDerslikId() {
            return derslikId;
        }

        public void setDerslikId(long derslikId) {
            this.derslikId = derslikId;
        }

        public Day getGun() {
            return gun;
        }

        public void setGun(Day gun) {
            this.gun = gun;
        }

        public LocalTime getBaslangic() {
            return baslangic;
        }

        public void setBaslangic(LocalTime baslangic) {
            this.baslangic = baslangic;
        }

        public LocalTime getBitis() {
            return bitis;
        }

        public void setBitis(LocalTime bitis) {
            this.bitis = bitis;
        }
    }

    public enum Status {
        PLANLANDI,
        YAPILACAK,
        IPTAL_EDILDI,
        ERTELENDI,
        TAMAMLANDI
    }

    public static class Session {
        @Positive private long derslikId;
        @NotNull private OffsetDateTime baslangic;
        @NotNull private OffsetDateTime bitis;

        public Session() {}

        public Session(long derslikId, OffsetDateTime baslangic, OffsetDateTime bitis) {
            this.derslikId = derslikId;
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public long getDerslikId() {
            return derslikId;
        }

        public void setDerslikId(long derslikId) {
            this.derslikId = derslikId;
        }

        public OffsetDateTime getBaslangic() {
            return baslangic;
        }

        public void setBaslangic(OffsetDateTime baslangic) {
            this.baslangic = baslangic;
        }

        public OffsetDateTime getBitis() {
            return bitis;
        }

        public void setBitis(OffsetDateTime bitis) {
            this.bitis = bitis;
        }
    }

    public static class Change {
        @NotNull private Status durum;

        @Size(max = 1000)
        private String neden;

        @jakarta.validation.Valid private Session yeniOturum;

        public Change() {}

        public Change(Status durum, String neden, Session yeniOturum) {
            this.durum = durum;
            this.neden = neden;
            this.yeniOturum = yeniOturum;
        }

        public Status getDurum() {
            return durum;
        }

        public void setDurum(Status durum) {
            this.durum = durum;
        }

        public String getNeden() {
            return neden;
        }

        public void setNeden(String neden) {
            this.neden = neden;
        }

        public Session getYeniOturum() {
            return yeniOturum;
        }

        public void setYeniOturum(Session yeniOturum) {
            this.yeniOturum = yeniOturum;
        }
    }
}
