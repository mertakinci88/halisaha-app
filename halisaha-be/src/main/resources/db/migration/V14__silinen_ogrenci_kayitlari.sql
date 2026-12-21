-- Öğrenci silinince ödemeleri ve envanter satışları gelir raporlarında kalır; öğrenci bağlantısı boşalır, silinen öğrencinin adı kayıtta tutulur.
ALTER TABLE ogrenci_odeme ADD COLUMN ogrenci_ad character varying(255);
ALTER TABLE ogrenci_odeme ALTER COLUMN ogrenci_id DROP NOT NULL;
ALTER TABLE ogrenci_odeme DROP CONSTRAINT fk_ogrenci_odeme_isletme;
ALTER TABLE ogrenci_odeme DROP CONSTRAINT ogrenci_odeme_ogrenci_id_fkey;
ALTER TABLE ogrenci_odeme ADD CONSTRAINT fk_ogrenci_odeme_isletme FOREIGN KEY (ogrenci_id, isletme_id) REFERENCES ogrenci(id, isletme_id) ON DELETE SET NULL (ogrenci_id);

ALTER TABLE envanter_satis ADD COLUMN ogrenci_ad character varying(255);
ALTER TABLE envanter_satis ALTER COLUMN ogrenci_id DROP NOT NULL;
ALTER TABLE envanter_satis DROP CONSTRAINT envanter_satis_ogrenci_id_fkey;
ALTER TABLE envanter_satis ADD CONSTRAINT envanter_satis_ogrenci_id_fkey FOREIGN KEY (ogrenci_id) REFERENCES ogrenci(id) ON DELETE SET NULL;
