package com.msc.halisaha.service;

import com.msc.halisaha.common.AramaMetni;
import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.common.security.IsletmeContext;
import com.msc.halisaha.dto.OgrenciRequest;
import com.msc.halisaha.common.AppZaman;
import com.msc.halisaha.dto.OgrenciFiltre;
import com.msc.halisaha.dto.OgrenciResponse;
import com.msc.halisaha.dto.PageResponse;
import com.msc.halisaha.entity.Grup;
import com.msc.halisaha.entity.EnvanterDurumFiltre;
import com.msc.halisaha.entity.OdemeDonemi;
import com.msc.halisaha.entity.OgrenciKayitFiltre;
import com.msc.halisaha.entity.OgrenciOdemeFiltre;
import com.msc.halisaha.entity.OgrenciOdemeDurumu;
import com.msc.halisaha.entity.Ogrenci;
import com.msc.halisaha.entity.OgrenciDurum;
import com.msc.halisaha.repository.EnvanterSatisRepository;
import com.msc.halisaha.repository.GrupRepository;
import com.msc.halisaha.repository.OgrenciOdemeRepository;
import com.msc.halisaha.repository.OgrenciRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OgrenciService {

    private final OgrenciRepository ogrenciRepository;
    private final GrupRepository grupRepository;
    private final IsletmeContext isletmeContext;
    private final EnvanterSatisRepository envanterSatisRepository;
    private final OgrenciOdemeRepository ogrenciOdemeRepository;
    private final GrupKapsami grupKapsami;

    /** Devamsızlık filtresinde bakılan dönem (gün). */
    static final int DEVAMSIZLIK_GUN = 30;

    /** Kayıt filtresinin başlangıç zamanı; filtre yoksa her kaydı kapsayan çok eski bir tarih. */
    private static LocalDateTime kayitBaslangic(OgrenciKayitFiltre kayit, LocalDate bugun) {
        if (kayit == null) {
            return LocalDateTime.of(1900, 1, 1, 0, 0);
        }
        return (kayit == OgrenciKayitFiltre.BU_AY ? bugun.withDayOfMonth(1) : bugun.withDayOfMonth(1).minusMonths(2)).atStartOfDay();
    }

    /** Eski çağrı biçimi: odemeBekleyen = ödeme filtresi BEKLEYEN. */
    public PageResponse<OgrenciResponse> list(Long grupId, String q, boolean odemeBekleyen, boolean envanterEksik, int sayfa, int boyut) {
        return list(new OgrenciFiltre(grupId, q, null, odemeBekleyen ? OgrenciOdemeFiltre.BEKLEYEN : null, envanterEksik), sayfa, boyut);
    }

    /**
     * Filtreler birlikte uygulanır. odeme: içinde bulunulan ayın ödeme durumu (bkz. {@link OgrenciOdemeFiltre});
     * envanter / envanterTur: envanter durumuna ve türüne göre filtre (bkz. {@link EnvanterDurumFiltre}).
     */
    public PageResponse<OgrenciResponse> list(OgrenciFiltre filtre, int sayfa, int boyut) {
        Long grupId = filtre.grupId();
        String q = AramaMetni.sadelestir(filtre.q());
        PageRequest pageRequest = PageRequest.of(sayfa, boyut, Sort.by(Sort.Direction.ASC, "adSoyad"));
        LocalDate bugun = AppZaman.bugun();
        Long isletmeId = isletmeContext.id();
        // Grup adıyla eşleşme ayrı bulunur: arama koşulunun tüm dalları öğrenci kolonlarında kalır ve trigram indeksleri kullanılır.
        // Eşleşen grup yoksa listeye hiçbir grupla eşleşmeyen bir id (-1) konur (boş liste IN koşulunda hata verir).
        List<Long> arananGruplar = q == null || q.isEmpty() ? List.of(-1L) : grupRepository.adaGoreIdler(isletmeId, q);
        if (arananGruplar.isEmpty()) {
            arananGruplar = List.of(-1L);
        }
        // Grup kısıtlı personel yalnızca izinli grupların öğrencilerini görür (boş küme IN koşulunda hata verdiği için -1 konur)
        Set<Long> izinli = grupKapsami.izinli();
        if (grupId != null) {
            grupKapsami.kontrolGrup(grupId);
        }
        List<Long> izinliListe = izinli == null || izinli.isEmpty() ? List.of(-1L) : List.copyOf(izinli);
        OgrenciOdemeFiltre odeme = filtre.odeme();
        // Ödeme dönemi takvim ayına göre değil, 15'inden ertesi ayın 15'ine işler; "içinde bulunulan dönem" bugünün düştüğü dönemdir
        YearMonth guncelDonem = OdemeDonemi.icinde(bugun);
        boolean oncekiBorc = odeme == OgrenciOdemeFiltre.ONCEKI_BORCLU;
        // Durum seçilmeden yalnızca tür seçilirse o türden kalemi olanlar (SAHIP) gelir
        String envanterFiltre = filtre.envanter() != null ? filtre.envanter().name() : filtre.envanterTur() != null ? "SAHIP" : "";
        int devamsizlik = filtre.devamsizlik() != null && filtre.devamsizlik() > 0 ? filtre.devamsizlik() : 0;
        boolean tamamlanmis = odeme == OgrenciOdemeFiltre.ODENDI;
        boolean odemesiz = odeme == OgrenciOdemeFiltre.ODEMESIZ;
        boolean tamamlanmamis = odeme != null && !tamamlanmis && !oncekiBorc && !odemesiz;
        int tutarDurumu = odeme == OgrenciOdemeFiltre.HIC ? 1 : odeme == OgrenciOdemeFiltre.KISMI ? 2 : 0;
        Page<Ogrenci> sonuc = ogrenciRepository.ara(isletmeId, grupId, q, filtre.durum(), tamamlanmis, tamamlanmamis, tutarDurumu, envanterFiltre, filtre.envanterTur(),
                kayitBaslangic(filtre.kayit(), bugun), filtre.antrenmanGun(), filtre.transferBekleyen(),
                devamsizlik, bugun.minusDays(DEVAMSIZLIK_GUN),
                guncelDonem.getYear(), guncelDonem.getMonthValue(), oncekiBorc, odemesiz, OdemeDonemi.sira(guncelDonem), arananGruplar, izinli != null, izinliListe, pageRequest);
        Map<Long, OgrenciOdemeDurumu> durumlar = buAyDurumlari(sonuc.getContent());
        Set<Long> kayitlilar = odemeKaydiOlanlar(sonuc.getContent());
        Map<Long, List<OgrenciResponse.DonemAyi>> borclar = oncekiBorclar(sonuc.getContent());
        return PageResponse.from(sonuc, o -> OgrenciResponse.from(o, durumlar.get(o.getId()), kayitlilar.contains(o.getId()),
                borclar.getOrDefault(o.getId(), List.of())));
    }

    public OgrenciResponse getById(Long id) {
        Ogrenci ogrenci = getEntity(id);
        return yanit(ogrenci);
    }

    @Transactional
    public OgrenciResponse create(OgrenciRequest request) {
        Ogrenci ogrenci = Ogrenci.builder()
                .isletme(isletmeContext.getir())
                .grup(resolveGrup(request.grupId()))
                .adSoyad(request.adSoyad())
                .durum(request.durum() != null ? request.durum() : OgrenciDurum.AKTIF)
                .build();
        applyRequest(ogrenci, request);
        ogrenci.setOdemeAlinir(request.odemeAlinir() == null || request.odemeAlinir());
        return yanit(ogrenciRepository.save(ogrenci));
    }

    @Transactional
    public OgrenciResponse update(Long id, OgrenciRequest request) {
        Ogrenci ogrenci = getEntity(id);
        ogrenci.setGrup(resolveGrup(request.grupId()));
        applyRequest(ogrenci, request);
        if (request.durum() != null) {
            ogrenci.setDurum(request.durum());
        }
        return yanit(ogrenci);
    }

    @Transactional
    public void delete(Long id) {
        Ogrenci ogrenci = getEntity(id);
        // Ödemeler ve envanter satışları gelir raporlarında kalır; öğrenci bağlantısı boşalır, adı kayıtta saklanır.
        // Stok adedi değişmez (teslim edilenler öğrenciyle gitti).
        ogrenciOdemeRepository.ogrenciAdiniYaz(id, ogrenci.getAdSoyad());
        envanterSatisRepository.ogrenciAdiniYaz(id, ogrenci.getAdSoyad());
        ogrenciRepository.delete(getEntity(id)); // güncellemeler oturumu temizlediği için yeniden okunur
    }

    private void applyRequest(Ogrenci ogrenci, OgrenciRequest request) {
        ogrenci.setAdSoyad(request.adSoyad());
        ogrenci.setDogumTarih(request.dogumTarih());
        ogrenci.setVeliAdSoyad(request.veliAdSoyad());
        ogrenci.setVeliTelNo(request.veliTelNo());
        ogrenci.setAntrenmanGunSayisi(request.antrenmanGunSayisi());
        ogrenci.setNot(request.not());
    }

    private OgrenciResponse yanit(Ogrenci ogrenci) {
        return OgrenciResponse.from(ogrenci, buAyDurumlari(List.of(ogrenci)).get(ogrenci.getId()),
                odemeKaydiOlanlar(List.of(ogrenci)).contains(ogrenci.getId()),
                oncekiBorclar(List.of(ogrenci)).getOrDefault(ogrenci.getId(), List.of()));
    }

    private Set<Long> odemeKaydiOlanlar(Collection<Ogrenci> ogrenciler) {
        // Henüz kaydedilmemiş (id'siz) öğrencilerin kaydı olamaz
        List<Long> idler = ogrenciler.stream().map(Ogrenci::getId).filter(java.util.Objects::nonNull).toList();
        return idler.isEmpty() ? Set.of() : new java.util.HashSet<>(ogrenciOdemeRepository.kayitliOgrenciler(idler));
    }

    /**
     * Bitmiş önceki dönemlerden tamamlanmamış olanlar: öğrencinin kayıt döneminden, içinde bulunulan dönemden hemen öncesine kadar
     * "tamamı ödendi" işaretli ödemesi olmayan her dönem borçtur. Ödeme almayan (ödemesiz) öğrencilerde borç oluşmaz.
     */
    private Map<Long, List<OgrenciResponse.DonemAyi>> oncekiBorclar(Collection<Ogrenci> ogrenciler) {
        List<Long> idler = ogrenciler.stream().filter(Ogrenci::isOdemeAlinir).map(Ogrenci::getId).filter(java.util.Objects::nonNull).toList();
        if (idler.isEmpty()) {
            return Map.of();
        }
        YearMonth guncel = OdemeDonemi.icinde(AppZaman.bugun());
        Map<Long, Set<Integer>> odenenler = new HashMap<>();
        for (Object[] satir : ogrenciOdemeRepository.tamamDonemler(idler)) {
            odenenler.computeIfAbsent((Long) satir[0], k -> new java.util.HashSet<>()).add(OdemeDonemi.sira((Integer) satir[1], (Integer) satir[2]));
        }
        Map<Long, List<OgrenciResponse.DonemAyi>> sonuc = new HashMap<>();
        for (Ogrenci o : ogrenciler) {
            if (!o.isOdemeAlinir() || o.getId() == null) {
                continue;
            }
            Set<Integer> odenen = odenenler.getOrDefault(o.getId(), Set.of());
            List<OgrenciResponse.DonemAyi> borc = new java.util.ArrayList<>();
            for (YearMonth d = OdemeDonemi.icinde(o.getKayitTarih()); d.isBefore(guncel); d = d.plusMonths(1)) {
                if (!odenen.contains(OdemeDonemi.sira(d))) {
                    borc.add(new OgrenciResponse.DonemAyi(d.getYear(), d.getMonthValue()));
                }
            }
            sonuc.put(o.getId(), borc);
        }
        return sonuc;
    }

    /** İçinde bulunulan aidat döneminin durumu: tamamı ödendi işaretli ödeme varsa ODENDI; ödeme var ama tamam değilse KISMI_*; yoksa dönem bitene kadar ODEME_BEKLIYOR, sonrasında ODENMEDI. */
    private Map<Long, OgrenciOdemeDurumu> buAyDurumlari(Collection<Ogrenci> ogrenciler) {
        if (ogrenciler.isEmpty()) {
            return Map.of();
        }
        LocalDate bugun = AppZaman.bugun();
        YearMonth donem = OdemeDonemi.icinde(bugun);
        Set<Long> tamamlar = new java.util.HashSet<>();
        Set<Long> kismiler = new java.util.HashSet<>();
        for (var k : ogrenciOdemeRepository.findDonem(ogrenciler.stream().map(Ogrenci::getId).toList(), donem.getYear(), donem.getMonthValue())) {
            if (k.isTamam()) {
                tamamlar.add(k.getOgrenci().getId());
            } else if (k.getOdenenTutar().signum() > 0) {
                kismiler.add(k.getOgrenci().getId());
            }
        }
        Map<Long, OgrenciOdemeDurumu> sonuc = new HashMap<>();
        for (Ogrenci o : ogrenciler) {
            sonuc.put(o.getId(), OgrenciOdemeDurumu.hesapla(tamamlar.contains(o.getId()), kismiler.contains(o.getId()),
                    donem.getYear(), donem.getMonthValue(), bugun));
        }
        return sonuc;
    }

    private Grup resolveGrup(Long grupId) {
        if (grupId == null) {
            // Grup kısıtlı personel grupsuz öğrenci açamaz: açsa bile kendisi göremezdi
            if (grupKapsami.kisitli()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Grup seçmelisiniz");
            }
            return null;
        }
        grupKapsami.kontrolGrup(grupId);
        return grupRepository.findByIdAndIsletmeId(grupId, isletmeContext.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Grup bulunamadı: " + grupId));
    }

    private Ogrenci getEntity(Long id) {
        Ogrenci ogrenci = ogrenciRepository.findByIdAndIsletmeId(id, isletmeContext.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Öğrenci bulunamadı: " + id));
        grupKapsami.kontrol(ogrenci);
        return ogrenci;
    }
}
