package com.msc.halisaha.dto;

import com.msc.halisaha.entity.OgrenciOdemeDurumu;
import com.msc.halisaha.entity.Ogrenci;
import com.msc.halisaha.entity.OgrenciDurum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record OgrenciResponse(
        Long id,
        Long grupId,
        String grupAd,
        String adSoyad,
        LocalDate dogumTarih,
        String veliAdSoyad,
        String veliTelNo,
        OgrenciDurum durum,
        Integer antrenmanGunSayisi,
        /** İçinde bulunulan aidat döneminin (15'i – ertesi ayın 15'i) durumu: ödeme girilmişse ODENDI; girilmemişse dönem bitene kadar ODEME_BEKLIYOR, sonrasında ODENMEDI. */
        OgrenciOdemeDurumu odemeDurumu,
        LocalDateTime kayitTarih,
        String not,
        /** Kapalıysa öğrenciden ödeme alınmaz (odemeDurumu ODEMESIZ olur). */
        boolean odemeAlinir,
        /** Öğrencinin herhangi bir ödeme kaydı var mı (ödeme alımı kapatılırken uyarı için). */
        boolean odemeKaydiVar,
        /** Bitmiş önceki dönemlerden tamamlanmamış olanlar (dönemin başladığı ay; eskiden yeniye). Kayıt döneminden itibaren hesaplanır. */
        List<DonemAyi> oncekiBorclar
) {
    /** Aidat döneminin adı: başladığı yıl ve ay (Aralık dönemi = 15 Aralık – 15 Ocak). */
    public record DonemAyi(int yil, int ay) {
    }

    public static OgrenciResponse from(Ogrenci ogrenci, OgrenciOdemeDurumu odemeDurumu, boolean odemeKaydiVar, List<DonemAyi> oncekiBorclar) {
        return new OgrenciResponse(
                ogrenci.getId(),
                ogrenci.getGrup() != null ? ogrenci.getGrup().getId() : null,
                ogrenci.getGrup() != null ? ogrenci.getGrup().getAd() : null,
                ogrenci.getAdSoyad(),
                ogrenci.getDogumTarih(),
                ogrenci.getVeliAdSoyad(),
                ogrenci.getVeliTelNo(),
                ogrenci.getDurum(),
                ogrenci.getAntrenmanGunSayisi(),
                ogrenci.isOdemeAlinir() ? odemeDurumu : OgrenciOdemeDurumu.ODEMESIZ,
                ogrenci.getKayitTarih(),
                ogrenci.getNot(),
                ogrenci.isOdemeAlinir(),
                odemeKaydiVar,
                ogrenci.isOdemeAlinir() ? oncekiBorclar : List.of()
        );
    }
}
