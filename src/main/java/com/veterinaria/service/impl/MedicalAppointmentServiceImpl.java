package com.veterinaria.service.impl;

import com.veterinaria.exception.ResourceNotFoundException;
import com.veterinaria.model.dto.AppointmentDetailDTO;
import com.veterinaria.model.dto.MedicalAppointmentDTO;
import com.veterinaria.model.entity.AppointmentDetail;
import com.veterinaria.model.entity.MedicalAppointment;
import com.veterinaria.model.entity.Pet;
import com.veterinaria.repository.MedicalAppointmentRepository;
import com.veterinaria.repository.PetRepository;
import com.veterinaria.service.MedicalAppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalAppointmentServiceImpl implements MedicalAppointmentService {

    private final MedicalAppointmentRepository appointmentRepository;
    private final PetRepository petRepository;

    @Override
    @Transactional
    public MedicalAppointmentDTO create(MedicalAppointmentDTO dto) {
        Pet pet = petRepository.findById(dto.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada con id: " + dto.getPetId()));

        MedicalAppointment appointment = MedicalAppointment.builder()
                .appointmentDate(dto.getAppointmentDate())
                .reason(dto.getReason())
                .veterinarianName(dto.getVeterinarianName())
                .status(dto.getStatus() != null ? dto.getStatus() : "SCHEDULED")
                .pet(pet)
                .details(new ArrayList<>())
                .build();

        // Persistencia Maestro-Detalle con Cascada
        if (dto.getDetails() != null) {
            for (AppointmentDetailDTO detailDTO : dto.getDetails()) {
                AppointmentDetail detail = AppointmentDetail.builder()
                        .treatmentDescription(detailDTO.getTreatmentDescription())
                        .medication(detailDTO.getMedication())
                        .dosage(detailDTO.getDosage())
                        .quantity(detailDTO.getQuantity() != null ? detailDTO.getQuantity() : 1)
                        .unitPrice(detailDTO.getUnitPrice() != null ? detailDTO.getUnitPrice() : BigDecimal.ZERO)
                        .build();
                detail.calculateSubtotal();
                appointment.addDetail(detail); // Vincula bidirectional y recalculate total
            }
        }

        MedicalAppointment saved = appointmentRepository.save(appointment);
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public MedicalAppointmentDTO update(Long id, MedicalAppointmentDTO dto) {
        MedicalAppointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita médica no encontrada con id: " + id));

        if (!appointment.getPet().getId().equals(dto.getPetId())) {
            Pet pet = petRepository.findById(dto.getPetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada con id: " + dto.getPetId()));
            appointment.setPet(pet);
        }

        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setReason(dto.getReason());
        appointment.setVeterinarianName(dto.getVeterinarianName());
        if (dto.getStatus() != null) {
            appointment.setStatus(dto.getStatus());
        }

        // Actualizar detalles mediante Cascada (orphanRemoval=true)
        appointment.getDetails().clear();
        if (dto.getDetails() != null) {
            for (AppointmentDetailDTO detailDTO : dto.getDetails()) {
                AppointmentDetail detail = AppointmentDetail.builder()
                        .treatmentDescription(detailDTO.getTreatmentDescription())
                        .medication(detailDTO.getMedication())
                        .dosage(detailDTO.getDosage())
                        .quantity(detailDTO.getQuantity() != null ? detailDTO.getQuantity() : 1)
                        .unitPrice(detailDTO.getUnitPrice() != null ? detailDTO.getUnitPrice() : BigDecimal.ZERO)
                        .build();
                detail.calculateSubtotal();
                appointment.addDetail(detail);
            }
        }

        return mapToDTO(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalAppointmentDTO findById(Long id) {
        return appointmentRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Cita médica no encontrada con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalAppointmentDTO> findAll() {
        return appointmentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalAppointmentDTO> findByPetId(Long petId) {
        return appointmentRepository.findByPetId(petId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cita médica no encontrada con id: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    private MedicalAppointmentDTO mapToDTO(MedicalAppointment app) {
        List<AppointmentDetailDTO> detailDTOs = app.getDetails().stream()
                .map(d -> AppointmentDetailDTO.builder()
                        .id(d.getId())
                        .treatmentDescription(d.getTreatmentDescription())
                        .medication(d.getMedication())
                        .dosage(d.getDosage())
                        .quantity(d.getQuantity())
                        .unitPrice(d.getUnitPrice())
                        .subtotal(d.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return MedicalAppointmentDTO.builder()
                .id(app.getId())
                .appointmentDate(app.getAppointmentDate())
                .reason(app.getReason())
                .veterinarianName(app.getVeterinarianName())
                .status(app.getStatus())
                .totalAmount(app.getTotalAmount())
                .petId(app.getPet().getId())
                .petName(app.getPet().getName())
                .ownerName(app.getPet().getOwner().getFirstName() + " " + app.getPet().getOwner().getLastName())
                .details(detailDTOs)
                .build();
    }
}
