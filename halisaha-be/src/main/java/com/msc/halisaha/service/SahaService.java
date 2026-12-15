package com.msc.halisaha.service;

import com.msc.halisaha.common.TurkceSirala;
import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.common.security.IsletmeContext;
import com.msc.halisaha.dto.SahaRequest;
import com.msc.halisaha.dto.SahaResponse;
import com.msc.halisaha.entity.Isletme;
import com.msc.halisaha.entity.Saha;
import com.msc.halisaha.entity.SahaDurum;
import com.msc.halisaha.repository.RezervasyonRepository;
import com.msc.halisaha.repository.SahaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SahaService {

    private final SahaRepository sahaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final IsletmeContext isletmeContext;

    public List<SahaResponse> list() {
        return sahaRepository.findByIsletmeId(isletmeContext.id()).stream()
                .sorted(TurkceSirala.<Saha>alfabetik(Saha::getAd).thenComparing(Saha::getId))
                .map(SahaResponse::from)
                .toList();
    }

    public SahaResponse getById(Long id) {
        return SahaResponse.from(getEntity(id));
    }

    @Transactional
    public SahaResponse create(SahaRequest request) {
        SahaDurum durum = request.durum() != null ? request.durum() : SahaDurum.AKTIF;
        Isletme isletme = isletmeContext.getir();
        if (durum == SahaDurum.AKTIF) {
            sahaLimitiKontrol(isletme);
        }
        Saha saha = Saha.builder()
                .isletme(isletme)
                .ad(request.ad())
                .durum(durum)
                .saatlikUcret(request.saatlikUcret())
                .build();
        return SahaResponse.from(sahaRepository.save(saha));
    }

    @Transactional
    public SahaResponse update(Long id, SahaRequest request) {
        Saha saha = getEntity(id);
        saha.setAd(request.ad());
        saha.setSaatlikUcret(request.saatlikUcret());
        if (request.durum() != null) {
            if (request.durum() == SahaDurum.AKTIF && saha.getDurum() != SahaDurum.AKTIF) {
                sahaLimitiKontrol(saha.getIsletme());
            }
            saha.setDurum(request.durum());
        }
        return SahaResponse.from(saha);
    }

    @Transactional
    public void delete(Long id) {
        Saha saha = getEntity(id);
        if (rezervasyonRepository.existsBySahaId(id)) {
            saha.setDurum(SahaDurum.PASIF);
            return;
        }
        sahaRepository.delete(saha);
    }

    /** Paketin saha limiti doluysa (yalnızca aktif sahalar sayılır) yeni aktif saha oluşturulamaz / pasif saha aktif edilemez. */
    private void sahaLimitiKontrol(Isletme isletme) {
        Integer limit = isletme.getPaket().getSahaLimiti();
        if (limit == null) {
            return;
        }
        if (sahaRepository.countByIsletmeIdAndDurum(isletme.getId(), SahaDurum.AKTIF) >= limit) {
            throw new ApiException(HttpStatus.CONFLICT, "Paketinizde en fazla " + limit
                    + " aktif saha tanımlanabilir (" + isletme.getPaket().getAd() + " paketi). Daha fazlasına ihtiyacınız varsa bir üst pakete geçebilirsiniz.");
        }
    }

    private Saha getEntity(Long id) {
        return sahaRepository.findByIdAndIsletmeId(id, isletmeContext.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Saha bulunamadı: " + id));
    }
}
