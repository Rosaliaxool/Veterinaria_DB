package com.veterinaria.config;

import com.veterinaria.model.entity.AppointmentDetail;
import com.veterinaria.model.entity.MedicalAppointment;
import com.veterinaria.model.entity.Owner;
import com.veterinaria.model.entity.Pet;
import com.veterinaria.model.entity.User;
import com.veterinaria.repository.MedicalAppointmentRepository;
import com.veterinaria.repository.OwnerRepository;
import com.veterinaria.repository.PetRepository;
import com.veterinaria.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;
    private final MedicalAppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Cargar usuarios de prueba para login inmediato si la base está limpia
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@veterinaria.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(Set.of("ROLE_ADMIN", "ROLE_USER"))
                    .build();
            userRepository.save(admin);

            User user = User.builder()
                    .username("veterinario")
                    .email("vet@veterinaria.com")
                    .password(passwordEncoder.encode("vet123"))
                    .roles(Set.of("ROLE_USER"))
                    .build();
            userRepository.save(user);
        }

        // 2. Cargar datos iniciales del catálogo (Dueño y Mascota con ID 1)
        if (ownerRepository.count() == 0) {
            Owner owner = Owner.builder()
                    .firstName("Juan")
                    .lastName("Pérez")
                    .email("juan.perez@example.com")
                    .phone("+52 55 1234 5678")
                    .address("Calle Principal #100, Col. Centro")
                    .build();
            Owner savedOwner = ownerRepository.save(owner);

            Pet pet = Pet.builder()
                    .name("Firulais")
                    .species("Canino")
                    .breed("Golden Retriever")
                    .age(4)
                    .gender("Macho")
                    .weight(32.5)
                    .birthDate(LocalDate.now().minusYears(4))
                    .owner(savedOwner)
                    .build();
            Pet savedPet = petRepository.save(pet);

            // 3. Cargar un registro de prueba Maestro-Detalle persistido en cascada
            MedicalAppointment appointment = MedicalAppointment.builder()
                    .appointmentDate(LocalDateTime.now().minusDays(2))
                    .reason("Revisión general y vacunación de refuerzo")
                    .veterinarianName("Dra. Sofia Morales")
                    .status("COMPLETED")
                    .pet(savedPet)
                    .build();

            AppointmentDetail detail1 = AppointmentDetail.builder()
                    .treatmentDescription("Examen físico general y control de peso")
                    .medication("Ninguno")
                    .dosage("N/A")
                    .quantity(1)
                    .unitPrice(new BigDecimal("300.00"))
                    .build();
            detail1.calculateSubtotal();
            appointment.addDetail(detail1);

            AppointmentDetail detail2 = AppointmentDetail.builder()
                    .treatmentDescription("Vacuna Séxtuple canina")
                    .medication("Nobivac DHPPi + L")
                    .dosage("1 dosis subcutánea")
                    .quantity(1)
                    .unitPrice(new BigDecimal("450.00"))
                    .build();
            detail2.calculateSubtotal();
            appointment.addDetail(detail2);

            appointmentRepository.save(appointment);
        }
    }
}
