package com.veterinaria.service;

import com.veterinaria.model.dto.AuthResponseDTO;
import com.veterinaria.model.dto.LoginRequestDTO;
import com.veterinaria.model.dto.RegisterRequestDTO;
import com.veterinaria.model.dto.UserDTO;

import java.util.List;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO loginDto);
    String register(RegisterRequestDTO registerDto);
    List<UserDTO> findAllUsers();
    UserDTO findUserById(Long id);
    UserDTO updateUser(Long id, RegisterRequestDTO dto);
    void deleteUser(Long id);
}
