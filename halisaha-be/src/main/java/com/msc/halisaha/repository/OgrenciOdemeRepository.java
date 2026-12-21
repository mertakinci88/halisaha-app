package com.msc.halisaha.repository;

import com.msc.halisaha.entity.OgrenciOdeme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OgrenciOdemeRepository extends JpaRepository<OgrenciOdeme, Long> {

    /** Öğrenci silinirken adını ödemelerine yazar ve öğrenci bağlantısını boşaltır. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE OgrenciOdeme o SET o.ogrenciAd = :ad, o.ogrenci = NULL WHERE o.ogrenci.id = :ogrenciId")
    int ogrenciAdiniYaz(@Param("ogrenciId") Long ogrenciId, @Param("ad") String ad);

    @Query("SELECT o FROM OgrenciOdeme o LEFT JOIN FETCH o.hesap WHERE o.ogrenci.id = :ogrenciId AND o.yil = :yil ORDER BY o.ay, o.odemeTarihi, o.id")
    List<OgrenciOdeme> findByOgrenciIdAndYil(@Param("ogrenciId") Long ogrenciId, @Param("yil") int yil);

    @Query("SELECT o FROM OgrenciOdeme o LEFT JOIN FETCH o.hesap WHERE o.id = :id AND o.ogrenci.id = :ogrenciId")
    Optional<OgrenciOdeme> findByIdAndOgrenciId(@Param("id") Long id, @Param("ogrenciId") Long ogrenciId);

    /** Öğrencilerin verilen aydaki ödemeleri (durum hesabı için; ödemesiz not kayıtları dahil). */
    @Query("SELECT o FROM OgrenciOdeme o WHERE o.ogrenci.id IN :ogrenciIdleri AND o.yil = :yil AND o.ay = :ay")
    List<OgrenciOdeme> findDonem(@Param("ogrenciIdleri") Collection<Long> ogrenciIdleri, @Param("yil") int yil, @Param("ay") int ay);

    /** Öğrencilerin "tamamı ödendi" işaretli ödeme dönemleri (borç hesabı için): {ogrenciId, yil, ay}. */
    @Query("SELECT DISTINCT o.ogrenci.id, o.yil, o.ay FROM OgrenciOdeme o WHERE o.ogrenci.id IN :ogrenciIdleri AND o.tamam = TRUE")
    List<Object[]> tamamDonemler(@Param("ogrenciIdleri") Collection<Long> ogrenciIdleri);

    /** Kayıtlı ödemelerin yılları (yıl seçicisi için). */
    @Query("SELECT DISTINCT o.yil FROM OgrenciOdeme o WHERE o.ogrenci.id = :ogrenciId ORDER BY o.yil")
    List<Integer> yillar(@Param("ogrenciId") Long ogrenciId);

    boolean existsByHesapId(Long hesapId);

    boolean existsByOgrenciId(Long ogrenciId);

    /** Verilen öğrencilerden en az bir ödeme kaydı olanların id'leri. */
    @Query("SELECT DISTINCT o.ogrenci.id FROM OgrenciOdeme o WHERE o.ogrenci.id IN :ogrenciIdleri")
    List<Long> kayitliOgrenciler(@Param("ogrenciIdleri") Collection<Long> ogrenciIdleri);
}
