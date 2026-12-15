package com.msc.halisaha.entity;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Öğrencinin bir aidat dönemine ait ödeme durumu; saklanmaz, ödeme kayıtları ve bugünün tarihinden türetilir.
 * Dönem 15'inden sonraki ayın 15'ine işler (bkz. {@link OdemeDonemi}); "ay" dönemin başladığı aydır.
 */
public enum OgrenciOdemeDurumu {
    /** O ay için "tamamı ödendi" işaretli bir ödeme (ya da parasız kapatma) girilmiş. */
    ODENDI,
    /** Ödeme girilmiş ama dönem tamamlanmamış; dönem henüz bitmedi (ya da hiç başlamadı). */
    KISMI_ODENDI,
    /** Ödeme girilmiş ama dönem tamamlanmamış ve dönem bitmiş. */
    KISMI_GECIKMIS,
    /** Ödeme girilmemiş; dönem başlamış ve henüz bitmemiş. */
    ODEME_BEKLIYOR,
    /** Ödeme girilmemiş ve dönem bitmiş. */
    ODENMEDI,
    /** Öğrenciden ödeme alınmaz; hiçbir ay için borç oluşmaz. */
    ODEMESIZ,
    /** Dönem henüz başlamamış (ör. 10 Aralık'ta Aralık dönemi); ödeme girilmemiş. Ekranda etiket gösterilmez. */
    DONEM_BASLAMADI;

    /** @param tamam dönemde tamamı ödendi işaretli kayıt var mı; @param kismi tamam değil ama ödenen tutar var mı */
    public static OgrenciOdemeDurumu hesapla(boolean tamam, boolean kismi, int yil, int ay, LocalDate bugun) {
        if (tamam) {
            return ODENDI;
        }
        YearMonth donem = YearMonth.of(yil, ay);
        boolean basladi = !bugun.isBefore(OdemeDonemi.baslangic(donem));
        boolean bitti = bugun.isAfter(OdemeDonemi.bitis(donem));
        if (kismi) {
            return bitti ? KISMI_GECIKMIS : KISMI_ODENDI;
        }
        if (!basladi) {
            return DONEM_BASLAMADI;
        }
        return bitti ? ODENMEDI : ODEME_BEKLIYOR;
    }
}
