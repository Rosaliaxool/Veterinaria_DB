package com.veterinaria.repository;

import com.veterinaria.model.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByOwnerId(Long ownerId);
    boolean existsByOwnerIdAndBirthDateAndAge(Long ownerId, LocalDate birthDate, Integer age);
    long countByBirthDateAndAge(LocalDate birthDate, Integer age);
}
