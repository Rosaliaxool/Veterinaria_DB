package com.veterinaria.model.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medical_appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime appointmentDate;

    @Column(nullable = false, length = 150)
    private String reason; // Motivo de consulta

    @Column(nullable = false, length = 100)
    private String veterinarianName;

    @Column(length = 20)
    @Builder.Default
    private String status = "SCHEDULED"; // SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    // Relacion Maestro - Detalle con Cascada Completa
    @OneToMany(mappedBy = "medicalAppointment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @Builder.Default
    private List<AppointmentDetail> details = new ArrayList<>();

    // Metodos helper para mantener consistencia bidireccional y cascada
    public void addDetail(AppointmentDetail detail) {
        details.add(detail);
        detail.setMedicalAppointment(this);
        recalculateTotal();
    }

    public void removeDetail(AppointmentDetail detail) {
        details.remove(detail);
        detail.setMedicalAppointment(null);
        recalculateTotal();
    }

    public void recalculateTotal() {
        this.totalAmount = details.stream()
                .map(AppointmentDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
