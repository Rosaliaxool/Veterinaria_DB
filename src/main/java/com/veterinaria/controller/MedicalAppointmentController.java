package com.veterinaria.controller;

import com.veterinaria.model.dto.MedicalAppointmentDTO;
import com.veterinaria.service.MedicalAppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class MedicalAppointmentController {

    private final MedicalAppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<MedicalAppointmentDTO> create(@Valid @RequestBody MedicalAppointmentDTO dto) {
        return new ResponseEntity<>(appointmentService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalAppointmentDTO> update(@PathVariable Long id, @Valid @RequestBody MedicalAppointmentDTO dto) {
        return ResponseEntity.ok(appointmentService.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalAppointmentDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<MedicalAppointmentDTO>> findAll() {
        return ResponseEntity.ok(appointmentService.findAll());
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<MedicalAppointmentDTO>> findByPetId(@PathVariable Long petId) {
        return ResponseEntity.ok(appointmentService.findByPetId(petId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
