package com.veterinaria.service;

import com.veterinaria.model.dto.MedicalAppointmentDTO;
import java.util.List;

public interface MedicalAppointmentService {
    MedicalAppointmentDTO create(MedicalAppointmentDTO dto);
    MedicalAppointmentDTO update(Long id, MedicalAppointmentDTO dto);
    MedicalAppointmentDTO findById(Long id);
    List<MedicalAppointmentDTO> findAll();
    List<MedicalAppointmentDTO> findByPetId(Long petId);
    void delete(Long id);
}
