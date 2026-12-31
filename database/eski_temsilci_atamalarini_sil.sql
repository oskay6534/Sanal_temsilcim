-- DBeaver'da sanal_temsilcim veritabanında tüm dosyayı çalıştırın.
DO $$
DECLARE
    silinen bigint;
BEGIN
    IF current_database() <> 'sanal_temsilcim' THEN
        RAISE EXCEPTION 'Önce sanal_temsilcim veritabanını seçin.';
    END IF;
    IF to_regclass('public.ders_temsilcisi') IS NULL THEN
        RAISE NOTICE 'Eski atama tablosu bulunmuyor.';
        RETURN;
    END IF;
    LOCK TABLE public.ders_temsilcisi IN SHARE ROW EXCLUSIVE MODE;
    IF EXISTS (SELECT 1 FROM pg_constraint WHERE confrelid = 'public.ders_temsilcisi'::regclass)
       OR EXISTS (SELECT 1 FROM pg_trigger WHERE tgrelid = 'public.ders_temsilcisi'::regclass AND NOT tgisinternal) THEN
        RAISE EXCEPTION 'Bağlı tablo veya tetikleyici bulundu. İşlem durduruldu.';
    END IF;
    DELETE FROM public.ders_temsilcisi;
    GET DIAGNOSTICS silinen = ROW_COUNT;
    RAISE NOTICE 'Silinen temsilci ataması: %', silinen;
END $$;
