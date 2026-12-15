package com.msc.halisaha.controller;

import com.msc.halisaha.dto.PaketRequest;
import com.msc.halisaha.dto.PaketResponse;
import com.msc.halisaha.service.PaketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Paket tanımları yalnızca SUPER_ADMIN tarafından yönetilir. */
@RestController
@RequestMapping("/api/paketler")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class PaketController {

    private final PaketService paketService;

    @GetMapping
    public List<PaketResponse> list() {
        return paketService.list();
    }

    @GetMapping("/{id}")
    public PaketResponse getById(@PathVariable Long id) {
        return paketService.getById(id);
    }

    @PostMapping
    public ResponseEntity<PaketResponse> create(@Valid @RequestBody PaketRequest request) {
        return ResponseEntity.status(201).body(paketService.create(request));
    }

    @PutMapping("/{id}")
    public PaketResponse update(@PathVariable Long id, @Valid @RequestBody PaketRequest request) {
        return paketService.update(id, request);
    }

    @PatchMapping("/{id}/aktif")
    public PaketResponse aktifGuncelle(@PathVariable Long id, @RequestParam boolean aktif) {
        return paketService.aktifGuncelle(id, aktif);
    }
}
