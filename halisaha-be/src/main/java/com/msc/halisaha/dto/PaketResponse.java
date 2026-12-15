package com.msc.halisaha.dto;

import com.msc.halisaha.entity.Modul;
import com.msc.halisaha.entity.Paket;

import java.util.Set;

public record PaketResponse(
        Long id,
        String ad,
        Integer kullaniciLimiti,
        Integer sahaLimiti,
        boolean aktif,
        Set<Modul> moduller,
        long isletmeSayisi
) {

    public static PaketResponse from(Paket paket, long isletmeSayisi) {
        return new PaketResponse(paket.getId(), paket.getAd(), paket.getKullaniciLimiti(), paket.getSahaLimiti(), paket.isAktif(),
                Set.copyOf(paket.getModuller()), isletmeSayisi);
    }
}
