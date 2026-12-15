package com.msc.halisaha.common.security;

import com.msc.halisaha.entity.Modul;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaketModulKontrolTest {

    @Test
    void cekirdekYollarModulGerektirmez() {
        for (String yol : new String[]{"/api/rezervasyonlar", "/api/rezervasyonlar/5", "/api/kullanicilar", "/api/raporlar/finans",
                "/api/raporlar/rezervasyon", "/api/raporlar/kullanici/kasa", "/api/iadeler", "/api/auth/me"}) {
            assertEquals(Optional.empty(), PaketModulKontrol.gerekliModul(yol, "GET"), yol);
            assertEquals(Optional.empty(), PaketModulKontrol.gerekliModul(yol, "POST"), yol);
        }
    }

    @Test
    void modulYollariIlgiliModuluGerektirir() {
        assertEquals(Optional.of(Modul.OGRENCI), PaketModulKontrol.gerekliModul("/api/ogrenciler", "GET"));
        assertEquals(Optional.of(Modul.OGRENCI), PaketModulKontrol.gerekliModul("/api/ogrenciler/3/odemeler", "POST"));
        assertEquals(Optional.of(Modul.OGRENCI), PaketModulKontrol.gerekliModul("/api/raporlar/ogrenci/aylik", "GET"));
        assertEquals(Optional.of(Modul.ENVANTER), PaketModulKontrol.gerekliModul("/api/envanter-setleri/1", "GET"));
        assertEquals(Optional.of(Modul.ABONELIK), PaketModulKontrol.gerekliModul("/api/abonelikler/ayar", "PUT"));
        assertEquals(Optional.of(Modul.TRANSFER), PaketModulKontrol.gerekliModul("/api/transferler/bekleyen-sayisi", "GET"));
        assertEquals(Optional.of(Modul.YOKLAMA), PaketModulKontrol.gerekliModul("/api/raporlar/yoklama", "GET"));
    }

    @Test
    void sahaUrunHesapOkumasiSerbestYazmasiModulluDur() {
        for (String yol : new String[]{"/api/sahalar", "/api/urunler/2", "/api/hesaplar"}) {
            assertEquals(Optional.empty(), PaketModulKontrol.gerekliModul(yol, "GET"), yol);
        }
        assertEquals(Optional.of(Modul.SAHA), PaketModulKontrol.gerekliModul("/api/sahalar", "POST"));
        assertEquals(Optional.of(Modul.URUN), PaketModulKontrol.gerekliModul("/api/urunler/2", "PUT"));
        assertEquals(Optional.of(Modul.HESAP), PaketModulKontrol.gerekliModul("/api/hesaplar/1", "DELETE"));
    }

    @Test
    void benzerOnekliYollarKarismaz() {
        assertEquals(Optional.empty(), PaketModulKontrol.gerekliModul("/api/ogrencilerX", "GET"));
    }
}
