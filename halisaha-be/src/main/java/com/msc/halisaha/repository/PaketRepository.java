package com.msc.halisaha.repository;

import com.msc.halisaha.entity.Paket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaketRepository extends JpaRepository<Paket, Long> {

    boolean existsByAdIgnoreCase(String ad);

    boolean existsByAdIgnoreCaseAndIdNot(String ad, Long id);
}
