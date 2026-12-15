package com.msc.halisaha.service;

import com.msc.halisaha.TestOturum;
import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.dto.KullaniciOlusturRequest;
import com.msc.halisaha.dto.KullaniciResponse;
import com.msc.halisaha.entity.Isletme;
import com.msc.halisaha.entity.Kullanici;
import com.msc.halisaha.entity.KullaniciDurum;
import com.msc.halisaha.entity.Modul;
import com.msc.halisaha.entity.Paket;
import com.msc.halisaha.entity.Rol;
import com.msc.halisaha.repository.IsletmeRepository;
import com.msc.halisaha.repository.KullaniciRepository;
import com.msc.halisaha.repository.PaketRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Paket modülleri (etkin yetki) ve kullanıcı limiti. */
@SpringBootTest
@Transactional
class PaketTest {

    @Autowired KullaniciService kullaniciService;
    @Autowired IsletmeRepository isletmeRepository;
    @Autowired KullaniciRepository kullaniciRepository;
    @Autowired PaketRepository paketRepository;
    @Autowired SahaService sahaService;

    private Paket rezervasyon;
    private Isletme isletme;
    private Kullanici admin;

    @BeforeEach
    void hazirla() {
        rezervasyon = paketRepository.findById(2L).orElseThrow();
        isletme = isletmeRepository.save(Isletme.builder().ad("Rezervasyon İşletmesi").paket(rezervasyon).build());
        admin = TestOturum.kullanici(kullaniciRepository, isletme, Rol.ADMIN);
        TestOturum.girisYap(admin);
    }

    @AfterEach
    void temizle() {
        TestOturum.temizle();
    }

    @Test
    void migrationPaketleri_dogru() {
        assertEquals(Set.of(Modul.SAHA, Modul.URUN, Modul.HESAP, Modul.ABONELIK), rezervasyon.getModuller());
        assertEquals(2, rezervasyon.getKullaniciLimiti());
        assertEquals(1, rezervasyon.getSahaLimiti());
        Paket tam = paketRepository.findById(1L).orElseThrow();
        assertEquals(EnumSet.allOf(Modul.class), tam.getModuller());
        assertEquals(null, tam.getKullaniciLimiti());
    }

    @Test
    void adminEtkinModuller_paketinModulleridir() {
        assertEquals(rezervasyon.getModuller(), admin.etkinModuller());
        assertEquals(rezervasyon.getModuller(), KullaniciResponse.from(admin).yetkiler());
    }

    @Test
    void personelEtkinModuller_paketleKesisir() {
        Kullanici personel = TestOturum.kullanici(kullaniciRepository, isletme, Rol.PERSONEL);
        personel.getYetkiler().addAll(Set.of(Modul.URUN, Modul.OGRENCI, Modul.ENVANTER));
        assertEquals(Set.of(Modul.URUN), personel.etkinModuller());
    }

    @Test
    void personelYetkisi_paketDisiModuldeVerilemez() {
        Kullanici personel = TestOturum.kullanici(kullaniciRepository, isletme, Rol.PERSONEL);
        var sonuc = kullaniciService.yetkileriGuncelle(personel.getId(),
                new com.msc.halisaha.dto.YetkiGuncelleRequest(Set.of(Modul.URUN, Modul.OGRENCI)));
        assertEquals(Set.of(Modul.URUN), sonuc.yetkiler());
    }

    @Test
    void kullaniciLimiti_dolunca_yeniKullaniciOlusturulamaz() {
        kullaniciService.create(new KullaniciOlusturRequest("p-" + System.nanoTime(), "123456", "Personel", Rol.PERSONEL, Set.of(Modul.URUN)));
        // admin + 1 personel = limit (2) dolu
        ApiException hata = assertThrows(ApiException.class, () ->
                kullaniciService.create(new KullaniciOlusturRequest("q-" + System.nanoTime(), "123456", "Fazla", Rol.PERSONEL, null)));
        assertTrue(hata.getMessage().contains("en fazla 2 kullanıcı"));
    }

    @Test
    void pasifKullanici_limiteSayilmaz_amaYenidenAktiflestirmeLimitiAsamaz() {
        var personel = kullaniciService.create(new KullaniciOlusturRequest("p-" + System.nanoTime(), "123456", "Personel", Rol.PERSONEL, null));
        kullaniciService.durumGuncelle(personel.id(), KullaniciDurum.PASIF);
        var yeni = kullaniciService.create(new KullaniciOlusturRequest("y-" + System.nanoTime(), "123456", "Yeni", Rol.PERSONEL, null));
        assertEquals(KullaniciDurum.AKTIF, yeni.durum());
        assertThrows(ApiException.class, () -> kullaniciService.durumGuncelle(personel.id(), KullaniciDurum.AKTIF));
    }

    @Test
    void sahaLimiti_dolunca_ikinciAktifSahaOlusturulamaz_pasifSayilmaz() {
        var ilk = sahaService.create(new com.msc.halisaha.dto.SahaRequest("Saha 1", null, new java.math.BigDecimal("500")));
        ApiException hata = assertThrows(ApiException.class, () ->
                sahaService.create(new com.msc.halisaha.dto.SahaRequest("Saha 2", null, new java.math.BigDecimal("500"))));
        assertTrue(hata.getMessage().contains("en fazla 1 aktif saha"));
        // Pasife alınan saha limite sayılmaz; ama yeniden aktif etmek limiti aşamaz
        sahaService.update(ilk.id(), new com.msc.halisaha.dto.SahaRequest("Saha 1", com.msc.halisaha.entity.SahaDurum.PASIF, new java.math.BigDecimal("500")));
        var ikinci = sahaService.create(new com.msc.halisaha.dto.SahaRequest("Saha 2", null, new java.math.BigDecimal("500")));
        assertThrows(ApiException.class, () ->
                sahaService.update(ilk.id(), new com.msc.halisaha.dto.SahaRequest("Saha 1", com.msc.halisaha.entity.SahaDurum.AKTIF, new java.math.BigDecimal("500"))));
        assertEquals(com.msc.halisaha.entity.SahaDurum.AKTIF, ikinci.durum());
    }

    @Test
    void tamPaket_sinirsizKullanici() {
        Isletme tamIsletme = TestOturum.isletme(isletmeRepository, "Tam İşletme");
        Kullanici tamAdmin = TestOturum.kullanici(kullaniciRepository, tamIsletme, Rol.ADMIN);
        TestOturum.girisYap(tamAdmin);
        for (int i = 0; i < 5; i++) {
            kullaniciService.create(new KullaniciOlusturRequest("t" + i + "-" + System.nanoTime(), "123456", "P" + i, Rol.PERSONEL, null));
        }
        assertEquals(6, kullaniciRepository.countByIsletmeIdAndDurum(tamIsletme.getId(), KullaniciDurum.AKTIF));
    }
}
