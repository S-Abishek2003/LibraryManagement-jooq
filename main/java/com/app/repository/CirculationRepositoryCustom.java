package com.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.app.dto.CirculationResponseDTO;

public interface CirculationRepositoryCustom {
    Page<CirculationResponseDTO> searchCirculation(String keyword, Pageable pageable);
}
