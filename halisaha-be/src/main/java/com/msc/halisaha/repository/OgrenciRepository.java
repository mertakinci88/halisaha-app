package com.msc.halisaha.repository;

import com.msc.halisaha.entity.Ogrenci;
import com.msc.halisaha.entity.OgrenciDurum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OgrenciRepository extends JpaRepository<Ogrenci, Long> {

    Optional<Ogrenci> findByIdAndIsletmeId(Long id, Long isletmeId);

    List<Ogrenci> findByIsletmeIdAndGrupIdAndDurum(Long isletmeId, Long grupId, OgrenciDurum durum);

    @Query("""
            SELECT o FROM Ogrenci o LEFT JOIN o.grup g
            WHERE o.isletme.id = :isletmeId
              AND (:grupId IS NULL OR g.id = :grupId)
              AND (:kisitli = FALSE OR g.id IN :izinliGruplar)
              AND (:durum IS NULL OR o.durum = :durum)
              AND ((:odemesiz = TRUE AND o.odemeAlinir = FALSE)
                   OR (:odemesiz = FALSE AND ((:tamamlanmis = FALSE AND :tamamlanmamis = FALSE AND :oncekiBorc = FALSE) OR o.odemeAlinir = TRUE)))
              AND (:tamamlanmis = FALSE OR EXISTS (
                     SELECT 1 FROM OgrenciOdeme p WHERE p.ogrenci = o AND p.yil = :yil AND p.ay = :ay AND p.tamam = TRUE))
              AND (:tamamlanmamis = FALSE OR NOT EXISTS (
                     SELECT 1 FROM OgrenciOdeme p WHERE p.ogrenci = o AND p.yil = :yil AND p.ay = :ay AND p.tamam = TRUE))
              AND (:tutarDurumu = 0
                   OR (:tutarDurumu = 1 AND NOT EXISTS (
                         SELECT 1 FROM OgrenciOdeme p WHERE p.ogrenci = o AND p.yil = :yil AND p.ay = :ay AND p.odenenTutar > 0))
                   OR (:tutarDurumu = 2 AND EXISTS (
                         SELECT 1 FROM OgrenciOdeme p WHERE p.ogrenci = o AND p.yil = :yil AND p.ay = :ay AND p.odenenTutar > 0)))
              AND (:oncekiBorc = FALSE OR (
                     (:guncelSira - (year(o.kayitTarih) * 12 + month(o.kayitTarih) - (CASE WHEN day(o.kayitTarih) < 15 THEN 1 ELSE 0 END)))
                     > (SELECT COUNT(DISTINCT (p.yil * 12 + p.ay)) FROM OgrenciOdeme p WHERE p.ogrenci = o AND p.tamam = TRUE
                          AND (p.yil * 12 + p.ay) >= (year(o.kayitTarih) * 12 + month(o.kayitTarih) - (CASE WHEN day(o.kayitTarih) < 15 THEN 1 ELSE 0 END))
                          AND (p.yil * 12 + p.ay) < :guncelSira)))
              AND o.kayitTarih >= :kayitBas
              AND (:antrenmanGun IS NULL OR o.antrenmanGunSayisi = :antrenmanGun)
              AND (:transferBekleyen = FALSE OR EXISTS (
                     SELECT 1 FROM OgrenciTransfer t WHERE t.ogrenci = o AND t.durum = com.msc.halisaha.entity.TransferDurum.BEKLIYOR))
              AND (:devamsizlik = 0 OR (
                     SELECT COUNT(y) FROM Yoklama y WHERE y.ogrenci = o AND y.durum = com.msc.halisaha.entity.YoklamaDurum.GELMEDI
                       AND y.tarih >= :devamsizlikBas) >= :devamsizlik)
              AND (:envanterFiltre = ''
                   OR (:envanterFiltre = 'SAHIP' AND EXISTS (
                         SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND (:envanterTur IS NULL OR k.envanter.tur.id = :envanterTur)))
                   OR (:envanterFiltre = 'TESLIM_BEKLEYEN' AND EXISTS (
                         SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND k.odendi = TRUE AND k.teslimEdildi = FALSE
                           AND (:envanterTur IS NULL OR k.envanter.tur.id = :envanterTur)))
                   OR (:envanterFiltre = 'BORCLU' AND EXISTS (
                         SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND k.satis.odenenTutar < k.satis.setTutari
                           AND (:envanterTur IS NULL OR k.envanter.tur.id = :envanterTur)))
                   OR (:envanterFiltre = 'ALMAMIS' AND NOT EXISTS (
                         SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND (:envanterTur IS NULL OR k.envanter.tur.id = :envanterTur)))
                   OR (:envanterFiltre = 'TAMAM'
                         AND EXISTS (SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND (:envanterTur IS NULL OR k.envanter.tur.id = :envanterTur))
                         AND NOT EXISTS (SELECT 1 FROM EnvanterSatis s WHERE s.ogrenci = o AND s.odenenTutar < s.setTutari)
                         AND NOT EXISTS (SELECT 1 FROM EnvanterSatisKalem k WHERE k.satis.ogrenci = o AND k.odendi = TRUE AND k.teslimEdildi = FALSE)))
              AND (:q IS NULL OR :q = ''
                   OR cast(function('tr_sade', o.adSoyad) as string) LIKE CONCAT('%', :q, '%')
                   OR cast(function('tr_sade', o.veliAdSoyad) as string) LIKE CONCAT('%', :q, '%')
                   OR o.grup.id IN :arananGruplar)
            """)
    Page<Ogrenci> ara(@Param("isletmeId") Long isletmeId, @Param("grupId") Long grupId, @Param("q") String q,
                      @Param("durum") OgrenciDurum durum,
                      @Param("tamamlanmis") boolean tamamlanmis, @Param("tamamlanmamis") boolean tamamlanmamis, @Param("tutarDurumu") int tutarDurumu,
                      @Param("envanterFiltre") String envanterFiltre, @Param("envanterTur") Long envanterTur,
                      @Param("kayitBas") LocalDateTime kayitBas, @Param("antrenmanGun") Integer antrenmanGun,
                      @Param("transferBekleyen") boolean transferBekleyen,
                      @Param("devamsizlik") int devamsizlik, @Param("devamsizlikBas") LocalDate devamsizlikBas,
                      @Param("yil") int yil, @Param("ay") int ay,
                      @Param("oncekiBorc") boolean oncekiBorc, @Param("odemesiz") boolean odemesiz, @Param("guncelSira") int guncelSira,
                      @Param("arananGruplar") Collection<Long> arananGruplar,
                      @Param("kisitli") boolean kisitli, @Param("izinliGruplar") Collection<Long> izinliGruplar,
                      Pageable pageable);
}
