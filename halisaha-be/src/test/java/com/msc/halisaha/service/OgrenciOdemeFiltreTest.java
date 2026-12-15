package com.msc.halisaha.service;

import com.msc.halisaha.TestOturum;
import com.msc.halisaha.common.AppZaman;
import com.msc.halisaha.dto.OgrenciFiltre;
import com.msc.halisaha.dto.OgrenciResponse;
import com.msc.halisaha.entity.OgrenciOdemeFiltre;
import com.msc.halisaha.dto.PageResponse;
import com.msc.halisaha.entity.Isletme;
import com.msc.halisaha.entity.OdemeDonemi;
import com.msc.halisaha.entity.OgrenciOdemeDurumu;
import com.msc.halisaha.entity.OdemeYontemi;
import com.msc.halisaha.entity.Ogrenci;
import com.msc.halisaha.entity.OgrenciDurum;
import com.msc.halisaha.entity.OgrenciOdeme;
import com.msc.halisaha.entity.Rol;
import com.msc.halisaha.repository.IsletmeRepository;
import com.msc.halisaha.repository.KullaniciRepository;
import com.msc.halisaha.repository.OgrenciOdemeRepository;
import com.msc.halisaha.repository.OgrenciRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class OgrenciOdemeFiltreTest {

    @Autowired OgrenciService ogrenciService;
    @Autowired OgrenciRepository ogrenciRepository;
    @Autowired OgrenciOdemeRepository ogrenciOdemeRepository;
    @Autowired IsletmeRepository isletmeRepository;
    @Autowired KullaniciRepository kullaniciRepository;

    Isletme testIsletme;

    @BeforeEach
    void hazirla() {
        Isletme isletme = TestOturum.isletme(isletmeRepository, "Ödeme Filtre");
        testIsletme = isletme;
        TestOturum.girisYap(TestOturum.kullanici(kullaniciRepository, isletme, Rol.ADMIN));
        ogrenci(isletme, "Ödedi", "1000", true);
        ogrenci(isletme, "Ödemedi", null, true);
        ogrenci(isletme, "Kısmi", "300", false);
        ogrenciRepository.save(Ogrenci.builder().isletme(isletme).adSoyad("Pasif").durum(OgrenciDurum.PASIF).build());
    }

    @AfterEach
    void temizle() {
        TestOturum.temizle();
    }

    /** odenen: bu ay girilen tutar (null = ödeme girilmemiş); tamam: ödeme ayı tamamlıyor mu. */
    private void ogrenci(Isletme isletme, String ad, String odenen, boolean tamam) {
        Ogrenci o = ogrenciRepository.save(Ogrenci.builder().isletme(isletme).adSoyad(ad).durum(OgrenciDurum.AKTIF).build());
        if (odenen != null) {
            LocalDate bugun = AppZaman.bugun();
            YearMonth donem = OdemeDonemi.icinde(bugun);
            ogrenciOdemeRepository.save(OgrenciOdeme.builder().ogrenci(o).yil(donem.getYear()).ay(donem.getMonthValue())
                    .odenenTutar(new BigDecimal(odenen)).tamam(tamam)
                    .odemeSekli(OdemeYontemi.NAKIT).odemeTarihi(bugun).build());
        }
    }

    private List<OgrenciResponse> liste(boolean odemeBekleyen) {
        PageResponse<OgrenciResponse> sayfa = ogrenciService.list(null, null, odemeBekleyen, false, 0, 50);
        return sayfa.icerik();
    }

    @Test
    void filtreKapaliysaHepsiAcikSaBuAyiTamamlanmamisOlanlarGelir() {
        assertEquals(List.of("Kısmi", "Pasif", "Ödedi", "Ödemedi"), liste(false).stream().map(OgrenciResponse::adSoyad).toList());
        assertEquals(List.of("Kısmi", "Pasif", "Ödemedi"), liste(true).stream().map(OgrenciResponse::adSoyad).toList());
    }

    @Test
    void odemeDurumuBuAyinOdemesindenTuretilir() {
        List<OgrenciResponse> hepsi = liste(false);
        // İçinde bulunulan dönem her zaman başlamış ve henüz bitmemiştir
        assertEquals(OgrenciOdemeDurumu.KISMI_ODENDI, hepsi.get(0).odemeDurumu());
        assertEquals(OgrenciOdemeDurumu.ODENDI, hepsi.get(2).odemeDurumu());
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, hepsi.get(3).odemeDurumu());
    }

    private List<String> adlar(OgrenciFiltre filtre) {
        return ogrenciService.list(filtre, 0, 50).icerik().stream().map(OgrenciResponse::adSoyad).toList();
    }

    @Test
    void durumFiltresiAktifPasifVeTumunuAyirir() {
        assertEquals(List.of("Pasif"), adlar(new OgrenciFiltre(null, null, OgrenciDurum.PASIF, null, false)));
        assertEquals(List.of("Kısmi", "Ödedi", "Ödemedi"), adlar(new OgrenciFiltre(null, null, OgrenciDurum.AKTIF, null, false)));
        assertEquals(4, adlar(new OgrenciFiltre(null, null, null, null, false)).size());
    }

    @Test
    void odemeFiltreleriHicKismiVeOncekiBorcuAyirir() {
        OgrenciDurum aktif = OgrenciDurum.AKTIF;
        assertEquals(List.of("Ödedi"), adlar(new OgrenciFiltre(null, null, aktif, OgrenciOdemeFiltre.ODENDI, false)));
        assertEquals(List.of("Kısmi", "Ödemedi"), adlar(new OgrenciFiltre(null, null, aktif, OgrenciOdemeFiltre.BEKLEYEN, false)));
        assertEquals(List.of("Ödemedi"), adlar(new OgrenciFiltre(null, null, aktif, OgrenciOdemeFiltre.HIC, false)));
        assertEquals(List.of("Kısmi"), adlar(new OgrenciFiltre(null, null, aktif, OgrenciOdemeFiltre.KISMI, false)));
        // Bugün kaydolan öğrencilerin bitmiş önceki dönemi yoktur
        assertEquals(List.of(), adlar(new OgrenciFiltre(null, null, aktif, OgrenciOdemeFiltre.ONCEKI_BORCLU, false)));
    }

    @Test
    void odemesizFiltresiYalnizcaOdemeAlinmayanlariGetirir() {
        ogrenciRepository.save(Ogrenci.builder().isletme(testIsletme).adSoyad("Bedava").durum(OgrenciDurum.AKTIF).odemeAlinir(false).build());
        assertEquals(List.of("Bedava"), adlar(new OgrenciFiltre(null, null, OgrenciDurum.AKTIF, OgrenciOdemeFiltre.ODEMESIZ, false)));
        assertEquals(List.of("Ödedi"), adlar(new OgrenciFiltre(null, null, OgrenciDurum.AKTIF, OgrenciOdemeFiltre.ODENDI, false)));
    }

    /** Kayıt döneminden itibaren bitmiş her dönem için "tamamı ödendi" ödemesi yoksa önceki dönem borcu vardır. */
    @Test
    void oncekiDonemBorcuKayitDonemindenItibarenHesaplanir() {
        Isletme isletme = isletmeRepository.findAll().stream().filter(i -> "Ödeme Filtre".equals(i.getAd())).findFirst().orElseThrow();
        YearMonth guncel = OdemeDonemi.icinde(AppZaman.bugun());
        // Kayıt iki dönem önce: bitmiş iki dönem (guncel-2, guncel-1) var
        java.time.LocalDateTime kayit = OdemeDonemi.baslangic(guncel.minusMonths(2)).atTime(10, 0);
        Ogrenci tam = gecmisOgrenci(isletme, "Hepsini ödedi", kayit);
        Ogrenci yarim = gecmisOgrenci(isletme, "Birini ödedi", kayit);
        Ogrenci hic = gecmisOgrenci(isletme, "Hiçbirini ödemedi", kayit);
        Ogrenci kismiOdeyen = gecmisOgrenci(isletme, "Kısmi ödedi", kayit);
        odemeGir(tam, guncel.minusMonths(2), true);
        odemeGir(tam, guncel.minusMonths(1), true);
        odemeGir(yarim, guncel.minusMonths(1), true);
        odemeGir(kismiOdeyen, guncel.minusMonths(2), false);   // kısmi ödeme dönemi tamamlamaz
        odemeGir(kismiOdeyen, guncel.minusMonths(1), true);

        assertEquals(List.of("Birini ödedi", "Hiçbirini ödemedi", "Kısmi ödedi"),
                adlar(new OgrenciFiltre(null, null, OgrenciDurum.AKTIF, OgrenciOdemeFiltre.ONCEKI_BORCLU, false)));

        var borclar = ogrenciService.list(new OgrenciFiltre(null, null, OgrenciDurum.AKTIF, OgrenciOdemeFiltre.ONCEKI_BORCLU, false), 0, 50).icerik();
        var yarimBorc = borclar.stream().filter(r -> r.adSoyad().equals("Birini ödedi")).findFirst().orElseThrow().oncekiBorclar();
        assertEquals(List.of(new OgrenciResponse.DonemAyi(guncel.minusMonths(2).getYear(), guncel.minusMonths(2).getMonthValue())), yarimBorc);
        var hicBorc = borclar.stream().filter(r -> r.adSoyad().equals("Hiçbirini ödemedi")).findFirst().orElseThrow().oncekiBorclar();
        assertEquals(2, hicBorc.size());
        assertEquals(List.of(), ogrenciService.getById(tam.getId()).oncekiBorclar());
        // Güncel dönem ödenmediği için BEKLEYEN filtresinde dört öğrenci de vardır; önceki borç ayrı kavramdır
        assertEquals(OgrenciOdemeDurumu.ODEME_BEKLIYOR, ogrenciService.getById(hic.getId()).odemeDurumu());
    }

    private Ogrenci gecmisOgrenci(Isletme isletme, String ad, java.time.LocalDateTime kayit) {
        return ogrenciRepository.save(Ogrenci.builder().isletme(isletme).adSoyad(ad).durum(OgrenciDurum.AKTIF).kayitTarih(kayit).build());
    }

    private void odemeGir(Ogrenci o, YearMonth donem, boolean tamam) {
        ogrenciOdemeRepository.save(OgrenciOdeme.builder().ogrenci(o).yil(donem.getYear()).ay(donem.getMonthValue())
                .odenenTutar(new BigDecimal("500")).tamam(tamam).odemeSekli(OdemeYontemi.NAKIT).odemeTarihi(AppZaman.bugun()).build());
    }
}
