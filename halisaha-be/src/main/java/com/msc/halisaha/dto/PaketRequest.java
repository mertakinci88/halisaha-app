package com.msc.halisaha.dto;

import com.msc.halisaha.entity.Modul;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PaketRequest(
        @NotBlank(message = "Paket adı zorunludur") @Size(max = 100, message = "Paket adı en fazla 100 karakter olabilir") String ad,
        /** Boşsa kullanıcı sayısı sınırsızdır. */
        @Min(value = 1, message = "Kullanıcı limiti en az 1 olmalıdır") Integer kullaniciLimiti,
        /** Boşsa saha sayısı sınırsızdır. */
        @Min(value = 1, message = "Saha limiti en az 1 olmalıdır") Integer sahaLimiti,
        @NotNull(message = "Modül listesi zorunludur") Set<Modul> moduller
) {
}
