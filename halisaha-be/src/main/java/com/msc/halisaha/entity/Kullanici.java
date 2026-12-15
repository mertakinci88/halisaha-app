package com.msc.halisaha.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "kullanici")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "isletme_id")
    private Isletme isletme;

    @Column(name = "kullanici_adi", nullable = false, unique = true)
    private String kullaniciAdi;

    @Column(name = "sifre", nullable = false)
    private String sifre;

    @Column(name = "ad_soyad", nullable = false)
    private String adSoyad;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private KullaniciDurum durum;

    @Column(name = "kayit_tarih", nullable = false, updatable = false)
    private LocalDateTime kayitTarih;

    /**
     * PERSONEL rolündeki kullanıcının kullanabildiği ek menüler. ADMIN için bu koleksiyon
     * dikkate alınmaz; ADMIN her zaman tüm modüllere erişebilir (bkz. UserPrincipal).
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "kullanici_yetki", joinColumns = @JoinColumn(name = "kullanici_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "modul", length = 30)
    @Builder.Default
    private Set<Modul> yetkiler = new HashSet<>();

    /**
     * true ise PERSONEL yalnızca {@link #izinliGruplar} içindeki grupların öğrencilerini görür/yönetir;
     * false ise tüm gruplar (varsayılan). ADMIN için dikkate alınmaz. Kısıtlı ve liste boşsa hiçbir grup görünmez.
     */
    @Column(name = "grup_kisitli", nullable = false)
    @Builder.Default
    private boolean grupKisitli = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "kullanici_grup", joinColumns = @JoinColumn(name = "kullanici_id"))
    @Column(name = "grup_id")
    @Builder.Default
    private Set<Long> izinliGruplar = new HashSet<>();

    /**
     * Kullanıcının fiilen erişebildiği modüller: ADMIN için işletmenin paketindeki tüm modüller,
     * PERSONEL için kendi yetkilerinin paketle kesişimi. SUPER_ADMIN için boştur.
     */
    public Set<Modul> etkinModuller() {
        if (rol == Rol.SUPER_ADMIN || isletme == null || isletme.getPaket() == null) {
            return Set.of();
        }
        Set<Modul> paketModulleri = isletme.getPaket().getModuller();
        if (rol == Rol.ADMIN) {
            return Set.copyOf(paketModulleri);
        }
        Set<Modul> sonuc = new HashSet<>(yetkiler);
        sonuc.retainAll(paketModulleri);
        return sonuc;
    }

    @PrePersist
    void prePersist() {
        if (kayitTarih == null) {
            kayitTarih = LocalDateTime.now();
        }
        if (durum == null) {
            durum = KullaniciDurum.AKTIF;
        }
    }
}
