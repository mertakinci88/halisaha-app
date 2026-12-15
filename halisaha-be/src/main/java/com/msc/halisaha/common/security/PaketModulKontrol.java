package com.msc.halisaha.common.security;

import com.msc.halisaha.common.exception.ApiException;
import com.msc.halisaha.entity.Isletme;
import com.msc.halisaha.entity.Modul;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.Optional;

/**
 * İşletmenin paketinde olmayan bir modüle ait endpoint'lere erişimi engeller. Menüyü gizlemek yetmez
 * (ADMIN rolü modül yetkisine bakmadan geçer), bu yüzden kontrol merkezi olarak istek yolundan yapılır.
 * Panel, takvim, rezervasyon, rapor ve personel her pakette açıktır; bu yollar burada listelenmez.
 */
@Component
public class PaketModulKontrol implements HandlerInterceptor {

    /**
     * yol öneki → modül. {@code sadeceYazma}: yalnızca değiştiren isteklere (POST/PUT/PATCH/DELETE) uygulanır;
     * okuma (liste) rezervasyon ekranlarında (saha/ürün/hesap seçimi) çekirdek olarak kullanıldığı için serbesttir.
     */
    private record Kural(String onek, Modul modul, boolean sadeceYazma) {
    }

    private static final List<Kural> KURALLAR = List.of(
            new Kural("/api/ogrenciler", Modul.OGRENCI, false),
            new Kural("/api/gruplar", Modul.GRUP, false),
            new Kural("/api/yoklamalar", Modul.YOKLAMA, false),
            new Kural("/api/envanterler", Modul.ENVANTER, false),
            new Kural("/api/envanter-setleri", Modul.ENVANTER, false),
            new Kural("/api/envanter-turleri", Modul.ENVANTER, false),
            new Kural("/api/transferler", Modul.TRANSFER, false),
            new Kural("/api/abonelikler", Modul.ABONELIK, false),
            new Kural("/api/sahalar", Modul.SAHA, true),
            new Kural("/api/urunler", Modul.URUN, true),
            new Kural("/api/hesaplar", Modul.HESAP, true),
            new Kural("/api/raporlar/ogrenci", Modul.OGRENCI, false),
            new Kural("/api/raporlar/yoklama", Modul.YOKLAMA, false),
            new Kural("/api/raporlar/envanter", Modul.ENVANTER, false)
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return true;
        }
        Isletme isletme = principal.getKullanici().getIsletme();
        if (isletme == null || isletme.getPaket() == null) {
            return true; // SUPER_ADMIN işletme verisine zaten erişemez
        }
        Optional<Modul> gerekli = gerekliModul(request.getRequestURI(), request.getMethod());
        if (gerekli.isPresent() && !isletme.getPaket().getModuller().contains(gerekli.get())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bu özellik paketinizde bulunmuyor (" + isletme.getPaket().getAd() + " paketi)");
        }
        return true;
    }

    static Optional<Modul> gerekliModul(String yol, String metot) {
        boolean okuma = HttpMethod.GET.matches(metot) || HttpMethod.HEAD.matches(metot) || HttpMethod.OPTIONS.matches(metot);
        for (Kural kural : KURALLAR) {
            if (yolEslesir(yol, kural.onek()) && !(kural.sadeceYazma() && okuma)) {
                return Optional.of(kural.modul());
            }
        }
        return Optional.empty();
    }

    private static boolean yolEslesir(String yol, String onek) {
        return yol.equals(onek) || yol.startsWith(onek + "/");
    }
}
