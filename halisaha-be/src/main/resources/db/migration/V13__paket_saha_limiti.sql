-- Paketteki en fazla aktif saha sayısı (boş = sınırsız); Rezervasyon paketi 1 saha ile sınırlı
ALTER TABLE paket ADD COLUMN saha_limiti integer;
ALTER TABLE paket ADD CONSTRAINT paket_saha_limiti_check CHECK (saha_limiti IS NULL OR saha_limiti >= 1);
UPDATE paket SET saha_limiti = 1 WHERE id = 2;
