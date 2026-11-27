package com.veterinaria.service.impl;

import com.veterinaria.exception.ResourceNotFoundException;
import com.veterinaria.model.dto.PetDTO;
import com.veterinaria.model.entity.Owner;
import com.veterinaria.model.entity.Pet;
import com.veterinaria.repository.OwnerRepository;
import com.veterinaria.repository.PetRepository;
import com.veterinaria.service.PetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;

    @Override
    @Transactional
    public PetDTO create(PetDTO dto) {
        Owner owner = ownerRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Propietario no encontrado con id: " + dto.getOwnerId()));

        Pet pet = Pet.builder()
                .name(dto.getName())
                .species(dto.getSpecies())
                .breed(dto.getBreed())
                .age(dto.getAge())
                .gender(dto.getGender())
                .weight(dto.getWeight())
                .birthDate(dto.getBirthDate())
                .owner(owner)
                .build();

        return mapToDTO(petRepository.save(pet));
    }

    @Override
    @Transactional
    public PetDTO update(Long id, PetDTO dto) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada con id: " + id));

        if (!pet.getOwner().getId().equals(dto.getOwnerId())) {
            Owner newOwner = ownerRepository.findById(dto.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Propietario no encontrado con id: " + dto.getOwnerId()));
            pet.setOwner(newOwner);
        }

        pet.setName(dto.getName());
        pet.setSpecies(dto.getSpecies());
        pet.setBreed(dto.getBreed());
        pet.setAge(dto.getAge());
        pet.setGender(dto.getGender());
        pet.setWeight(dto.getWeight());
        pet.setBirthDate(dto.getBirthDate());

        return mapToDTO(petRepository.save(pet));
    }

    @Override
    @Transactional(readOnly = true)
    public PetDTO findById(Long id) {
        return petRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Mascota no encontrada con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PetDTO> findAll() {
        return petRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PetDTO> findByOwnerId(Long ownerId) {
        return petRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResourceNotFoundException("Mascota no encontrada con id: " + id);
        }
        petRepository.deleteById(id);
    }

    private PetDTO mapToDTO(Pet pet) {
        return PetDTO.builder()
                .id(pet.getId())
                .name(pet.getName())
                .species(pet.getSpecies())
                .breed(pet.getBreed())
                .age(pet.getAge())
                .gender(pet.getGender())
                .weight(pet.getWeight())
                .birthDate(pet.getBirthDate())
                .ownerId(pet.getOwner().getId())
                .ownerName(pet.getOwner().getFirstName() + " " + pet.getOwner().getLastName())
                .build();
    }
}
