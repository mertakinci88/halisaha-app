package com.msc.halisaha.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Aidat dönemi: ayın 15'inden ertesi ayın 15'ine (ertesi ayın 15'i yeni dönem); dönem başladığı ayın adıyla anılır. */
class OgrenciOdemeDurumuTest {

    private static OgrenciOdemeDurumu durum(boolean tamam, boolean kismi, int yil, int ay, String bugun) {
        return OgrenciOdemeDurumu.hesapla(tamam, kismi, yil, ay, LocalDate.parse(bugun));
    }

    @Test
    void tamamOdemeVarsaHerZamanOdendi() {
        assertEquals(OgrenciOdemeDurumu.ODENDI, durum(true, true, 2026, 10, "2026-10-30"));
        assertEquals(OgrenciOdemeDurumu.ODENDI, durum(true, false, 2027, 1, "2026-10-01"));   // parasız kapatma / peşin ödeme
    }

    @Test
    void donemBaslamadanEtiketYok() {
        // Aralık dönemi 15 Aralık'ta başlar
        assertEquals(OgrenciOdemeDurumu.DONEM_BASLAMADI, durum(false, false, 2026, 12, "2026-12-01"));
        assertEquals(OgrenciOdemeDurumu.DONEM_BASLAMADI, durum(false, false, 2026, 12, "2026-12-14"));
        assertEquals(OgrenciOdemeDurumu.DONEM_BASLAMADI, durum(false, false, 2027, 3, "2026-12-14"));
    }

    @Test
    void donemBaslayincaBitisineKadarOdemeBekliyor() {
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, durum(false, false, 2026, 12, "2026-12-15"));
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, durum(false, false, 2026, 12, "2026-12-31"));
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, durum(false, false, 2026, 12, "2027-01-05"));   // Ocak'ta yapılan ödeme de Aralık dönemine ait
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, durum(false, false, 2026, 12, "2027-01-14"));   // 14'ü dahil
    }

    @Test
    void donemBitinceOdenmedi() {
        assertEquals(OgrenciOdemeDurumu.ODENMEDI, durum(false, false, 2026, 12, "2027-01-15"));
        assertEquals(OgrenciOdemeDurumu.ODENMEDI, durum(false, false, 2026, 10, "2026-12-01"));
        assertEquals(OgrenciOdemeDurumu.ODENMEDI, durum(false, false, 2025, 12, "2026-01-15"));   // yıl geçişi
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, durum(false, false, 2025, 12, "2026-01-14"));
    }

    @Test
    void kismiOdemeDonemBitinceGecikmis() {
        assertEquals(OgrenciOdemeDurumu.KISMI_ODENDI, durum(false, true, 2026, 10, "2026-11-14"));
        assertEquals(OgrenciOdemeDurumu.KISMI_GECIKMIS, durum(false, true, 2026, 10, "2026-11-15"));
        assertEquals(OgrenciOdemeDurumu.KISMI_ODENDI, durum(false, true, 2026, 12, "2026-12-10"));   // peşin kısmi ödeme
    }

    @Test
    void odemeDonemiSinirlari() {
        assertEquals(YearMonth.of(2026, 11), OdemeDonemi.icinde(LocalDate.parse("2026-12-14")));
        assertEquals(YearMonth.of(2026, 12), OdemeDonemi.icinde(LocalDate.parse("2026-12-15")));
        assertEquals(YearMonth.of(2026, 12), OdemeDonemi.icinde(LocalDate.parse("2027-01-14")));
        assertEquals(YearMonth.of(2027, 1), OdemeDonemi.icinde(LocalDate.parse("2027-01-15")));
        assertEquals(YearMonth.of(2025, 12), OdemeDonemi.icinde(LocalDate.parse("2026-01-01")));   // yıl geçişi
        assertEquals(LocalDate.parse("2026-12-15"), OdemeDonemi.baslangic(YearMonth.of(2026, 12)));
        assertEquals(LocalDate.parse("2027-01-14"), OdemeDonemi.bitis(YearMonth.of(2026, 12)));
    }
}
