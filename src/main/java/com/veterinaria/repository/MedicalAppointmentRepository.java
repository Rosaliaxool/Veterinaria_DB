package com.veterinaria.repository;

import com.veterinaria.model.entity.MedicalAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalAppointmentRepository extends JpaRepository<MedicalAppointment, Long> {
    List<MedicalAppointment> findByPetId(Long petId);
    List<MedicalAppointment> findByStatus(String status);
    boolean existsByPetIdAndAppointmentDate(Long petId, LocalDateTime appointmentDate);
    boolean existsByVeterinarianNameIgnoreCaseAndAppointmentDate(String veterinarianName, LocalDateTime appointmentDate);
}
