package com.msc.halisaha.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * Öğrenci aidat dönemi takvim ayına göre değil, ayın 15'inden sonraki ayın 15'ine (ertesi ayın 15'i yeni dönemin ilk günüdür) işler.
 * Dönem, başladığı ayın adıyla anılır: "Aralık dönemi" = 15 Aralık – 14 Ocak. Ödeme kayıtları (yıl, ay) ile
 * bu dönem adına yazılır; Ocak'ın 3'ünde alınan ödeme de Aralık dönemine aittir.
 */
public final class OdemeDonemi {

    /** Dönemin ilk günü (ayın 15'i); bir önceki dönem ayın 14'ünde biter. */
    public static final int DONEM_ILK_GUNU = 15;

    private OdemeDonemi() {
    }

    /** Verilen gün hangi dönemdeyse onun adı (başladığı ay): 15'i ve sonrası o ay, 14'ü ve öncesi bir önceki ay. */
    public static YearMonth icinde(LocalDate gun) {
        YearMonth ay = YearMonth.from(gun);
        return gun.getDayOfMonth() >= DONEM_ILK_GUNU ? ay : ay.minusMonths(1);
    }

    public static YearMonth icinde(LocalDateTime zaman) {
        return icinde(zaman.toLocalDate());
    }

    /** Dönemin ilk günü (15'i). */
    public static LocalDate baslangic(YearMonth donem) {
        return donem.atDay(DONEM_ILK_GUNU);
    }

    /** Dönemin son günü (sonraki ayın 14'ü, dahil). */
    public static LocalDate bitis(YearMonth donem) {
        return donem.plusMonths(1).atDay(DONEM_ILK_GUNU - 1);
    }

    /** Dönemleri sıralı karşılaştırmak için yıl*12+ay sayısı. */
    public static int sira(int yil, int ay) {
        return yil * 12 + ay;
    }

    public static int sira(YearMonth donem) {
        return sira(donem.getYear(), donem.getMonthValue());
    }
}
