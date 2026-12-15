package com.msc.halisaha.service;

import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.dto.IsletmeOlusturRequest;
import com.msc.halisaha.dto.IsletmeRequest;
import com.msc.halisaha.dto.PaketRequest;
import com.msc.halisaha.dto.PaketResponse;
import com.msc.halisaha.entity.Modul;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PaketServiceTest {

    @Autowired PaketService paketService;
    @Autowired IsletmeService isletmeService;

    @Test
    void paketOlusturVeGuncelle_ogrenciAltYetkileriOgrencisizDusurulur() {
        PaketResponse p = paketService.create(new PaketRequest("Deneme " + System.nanoTime(), 3, null,
                Set.of(Modul.SAHA, Modul.OGRENCI_ODEME)));
        assertEquals(Set.of(Modul.SAHA), p.moduller());
        PaketResponse g = paketService.update(p.id(), new PaketRequest(p.ad(), null, null, Set.of(Modul.OGRENCI, Modul.OGRENCI_ODEME)));
        assertEquals(Set.of(Modul.OGRENCI, Modul.OGRENCI_ODEME), g.moduller());
        assertEquals(null, g.kullaniciLimiti());
    }

    @Test
    void ayniAdliPaketOlusmaz() {
        assertThrows(ApiException.class, () -> paketService.create(new PaketRequest("tam", null, null, Set.of())));
    }

    @Test
    void isletmeOlusturma_paketiAtar_pasifPaketReddedilir() {
        var isletme = isletmeService.create(new IsletmeOlusturRequest("Yeni İşl " + System.nanoTime(), null, null, 2L,
                new IsletmeOlusturRequest.Yonetici("adm-" + System.nanoTime(), "123456", "Yönetici")));
        assertEquals("Rezervasyon", isletme.paketAd());
        assertEquals(2, isletme.kullaniciLimiti());

        PaketResponse pasif = paketService.create(new PaketRequest("Pasif " + System.nanoTime(), null, null, Set.of()));
        paketService.aktifGuncelle(pasif.id(), false);
        assertFalse(paketService.getById(pasif.id()).aktif());
        assertThrows(ApiException.class, () -> isletmeService.update(isletme.id(), new IsletmeRequest("X", null, null, pasif.id())));

        var tam = isletmeService.update(isletme.id(), new IsletmeRequest("X", null, null, 1L));
        assertEquals("Tam", tam.paketAd());
        assertTrue(paketService.getById(1L).isletmeSayisi() >= 1);
    }
}
