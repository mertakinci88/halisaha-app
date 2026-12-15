package com.msc.halisaha.service;

import com.msc.halisaha.common.TurkceSirala;
import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.dto.PaketRequest;
import com.msc.halisaha.dto.PaketResponse;
import com.msc.halisaha.entity.Modul;
import com.msc.halisaha.entity.Paket;
import com.msc.halisaha.repository.IsletmeRepository;
import com.msc.halisaha.repository.PaketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Paket yönetimi (SUPER_ADMIN): hangi modüllerin açık olduğu ve kullanıcı limiti. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaketService {

    private static final Set<Modul> OGRENCI_ALT_YETKILERI =
            Set.of(Modul.OGRENCI_TRANSFER, Modul.OGRENCI_ODEME, Modul.OGRENCI_ENVANTER, Modul.OGRENCI_YOKLAMA);

    private final PaketRepository paketRepository;
    private final IsletmeRepository isletmeRepository;

    public List<PaketResponse> list() {
        return paketRepository.findAll().stream()
                .sorted(TurkceSirala.<Paket>alfabetik(Paket::getAd).thenComparing(Paket::getId))
                .map(this::yanit)
                .toList();
    }

    public PaketResponse getById(Long id) {
        return yanit(getEntity(id));
    }

    @Transactional
    public PaketResponse create(PaketRequest request) {
        String ad = request.ad().trim();
        if (paketRepository.existsByAdIgnoreCase(ad)) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu isimde bir paket zaten var");
        }
        Paket paket = Paket.builder()
                .ad(ad)
                .kullaniciLimiti(request.kullaniciLimiti())
                .sahaLimiti(request.sahaLimiti())
                .moduller(modulTemizle(request.moduller()))
                .build();
        return yanit(paketRepository.save(paket));
    }

    /** Modül/limit değişikliği paketteki tüm işletmelere hemen yansır; personelin kayıtlı yetkileri silinmez, yalnızca etkisiz kalır. */
    @Transactional
    public PaketResponse update(Long id, PaketRequest request) {
        Paket paket = getEntity(id);
        String ad = request.ad().trim();
        if (paketRepository.existsByAdIgnoreCaseAndIdNot(ad, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Bu isimde bir paket zaten var");
        }
        paket.setAd(ad);
        paket.setKullaniciLimiti(request.kullaniciLimiti());
        paket.setSahaLimiti(request.sahaLimiti());
        paket.getModuller().clear();
        paket.getModuller().addAll(modulTemizle(request.moduller()));
        return yanit(paket);
    }

    /** Pasif paket yeni işletmelere atanamaz; mevcut işletmeler etkilenmez. */
    @Transactional
    public PaketResponse aktifGuncelle(Long id, boolean aktif) {
        Paket paket = getEntity(id);
        paket.setAktif(aktif);
        return yanit(paket);
    }

    /** Öğrenci detay kartı yetkileri Öğrenciler menüsü olmadan anlamsızdır; menü yoksa düşürülür. */
    private static Set<Modul> modulTemizle(Set<Modul> moduller) {
        Set<Modul> sonuc = new HashSet<>(moduller);
        if (!sonuc.contains(Modul.OGRENCI)) {
            sonuc.removeAll(OGRENCI_ALT_YETKILERI);
        }
        return sonuc;
    }

    private PaketResponse yanit(Paket paket) {
        return PaketResponse.from(paket, isletmeRepository.countByPaketId(paket.getId()));
    }

    private Paket getEntity(Long id) {
        return paketRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Paket bulunamadı: " + id));
    }
}
