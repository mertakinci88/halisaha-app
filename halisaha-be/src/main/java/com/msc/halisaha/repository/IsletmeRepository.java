package com.msc.halisaha.repository;

import com.msc.halisaha.entity.Isletme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IsletmeRepository extends JpaRepository<Isletme, Long> {

    long countByPaketId(Long paketId);
}
