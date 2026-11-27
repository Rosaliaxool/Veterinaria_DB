package com.veterinaria.service;

import com.veterinaria.model.dto.OwnerDTO;
import java.util.List;

public interface OwnerService {
    OwnerDTO create(OwnerDTO dto);
    OwnerDTO update(Long id, OwnerDTO dto);
    OwnerDTO findById(Long id);
    List<OwnerDTO> findAll();
    void delete(Long id);
}
