package com.veterinaria.service;

import com.veterinaria.model.dto.PetDTO;
import java.util.List;

public interface PetService {
    PetDTO create(PetDTO dto);
    PetDTO update(Long id, PetDTO dto);
    PetDTO findById(Long id);
    List<PetDTO> findAll();
    List<PetDTO> findByOwnerId(Long ownerId);
    void delete(Long id);
}
