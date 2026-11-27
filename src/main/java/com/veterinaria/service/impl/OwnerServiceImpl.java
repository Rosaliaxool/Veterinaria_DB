package com.veterinaria.service.impl;

import com.veterinaria.exception.ResourceNotFoundException;
import com.veterinaria.model.dto.OwnerDTO;
import com.veterinaria.model.entity.Owner;
import com.veterinaria.repository.OwnerRepository;
import com.veterinaria.service.OwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;

    @Override
    @Transactional
    public OwnerDTO create(OwnerDTO dto) {
        Owner owner = Owner.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();
        Owner saved = ownerRepository.save(owner);
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public OwnerDTO update(Long id, OwnerDTO dto) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Propietario no encontrado con id: " + id));

        owner.setFirstName(dto.getFirstName());
        owner.setLastName(dto.getLastName());
        owner.setEmail(dto.getEmail());
        owner.setPhone(dto.getPhone());
        owner.setAddress(dto.getAddress());

        return mapToDTO(ownerRepository.save(owner));
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerDTO findById(Long id) {
        return ownerRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Propietario no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnerDTO> findAll() {
        return ownerRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!ownerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Propietario no encontrado con id: " + id);
        }
        ownerRepository.deleteById(id);
    }

    private OwnerDTO mapToDTO(Owner owner) {
        return OwnerDTO.builder()
                .id(owner.getId())
                .firstName(owner.getFirstName())
                .lastName(owner.getLastName())
                .email(owner.getEmail())
                .phone(owner.getPhone())
                .address(owner.getAddress())
                .build();
    }
}
