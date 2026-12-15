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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/** İşletmenin bağlı olduğu paket: hangi modüllerin açık olduğunu ve kullanıcı limitini belirler. */
@Entity
@Table(name = "paket")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ad", nullable = false, length = 100)
    private String ad;

    /** Paketteki en fazla aktif kullanıcı sayısı (admin dahil); null ise sınırsız. */
    @Column(name = "kullanici_limiti")
    private Integer kullaniciLimiti;

    /** Paketteki en fazla aktif saha sayısı; null ise sınırsız. */
    @Column(name = "saha_limiti")
    private Integer sahaLimiti;

    @Column(name = "aktif", nullable = false)
    @Builder.Default
    private boolean aktif = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "paket_modul", joinColumns = @JoinColumn(name = "paket_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "modul", length = 30)
    @Builder.Default
    private Set<Modul> moduller = new HashSet<>();
}
