package com.msc.halisaha.entity;

/** Öğrenci listesinde içinde bulunulan aidat döneminin (15'i – ertesi ayın 15'i) ödeme durumuna göre filtre. */
public enum OgrenciOdemeFiltre {
    /** Dönemi tamamlayan ("tamamı ödendi" ya da parasız kapatılmış) ödemesi olanlar. */
    ODENDI,
    /** Dönemi tamamlayan ("tamamı ödendi") ödemesi olmayanlar: hiç ödemesi olmayan ve kısmi ödeme yapanlar. */
    BEKLEYEN,
    /** Bu dönem hiç ödeme yapmamış ve dönemi parasız da kapatılmamış olanlar. */
    HIC,
    /** Ödeme yapmış ama dönemi tamamlamamış olanlar. */
    KISMI,
    /** Bitmiş önceki dönemlerden (kayıt döneminden itibaren) en az birini tamamlamamış olanlar. */
    ONCEKI_BORCLU,
    /** Ödeme alınmayan (Ödemesiz etiketli) öğrenciler. */
    ODEMESIZ
}
