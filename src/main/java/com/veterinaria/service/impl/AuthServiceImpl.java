package com.veterinaria.service.impl;

import com.veterinaria.exception.DuplicateResourceException;
import com.veterinaria.exception.ResourceNotFoundException;
import com.veterinaria.model.dto.AuthResponseDTO;
import com.veterinaria.model.dto.LoginRequestDTO;
import com.veterinaria.model.dto.RegisterRequestDTO;
import com.veterinaria.model.dto.UserDTO;
import com.veterinaria.model.entity.User;
import com.veterinaria.repository.UserRepository;
import com.veterinaria.security.JwtTokenProvider;
import com.veterinaria.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public AuthResponseDTO login(LoginRequestDTO loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getUsername(),
                        loginDto.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(loginDto.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return AuthResponseDTO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .roles(user.getRoles())
                .build();
    }

    @Override
    @Transactional
    public String register(RegisterRequestDTO registerDto) {
        if (registerDto.getId() != null && userRepository.existsById(registerDto.getId())) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con el ID: " + registerDto.getId());
        }

        if (userRepository.existsByUsername(registerDto.getUsername())) {
            throw new DuplicateResourceException("El nombre de usuario ya está en uso");
        }

        if (userRepository.existsByEmail(registerDto.getEmail())) {
            throw new DuplicateResourceException("El correo electrónico ya está registrado");
        }

        Set<String> roles = registerDto.getRoles();
        if (roles == null || roles.isEmpty()) {
            roles = new HashSet<>();
            roles.add("ROLE_USER");
        }

        User user = User.builder()
                .username(registerDto.getUsername())
                .email(registerDto.getEmail())
                .password(passwordEncoder.encode(registerDto.getPassword()))
                .roles(roles)
                .build();

        userRepository.save(user);
        return "Usuario registrado exitosamente";
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> findAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        return mapToDTO(user);
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long id, RegisterRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        boolean samePassword = dto.getPassword() == null || dto.getPassword().isBlank()
                || passwordEncoder.matches(dto.getPassword(), user.getPassword());
        boolean sameRoles = dto.getRoles() == null || dto.getRoles().isEmpty()
                || java.util.Objects.equals(user.getRoles(), dto.getRoles());

        if (java.util.Objects.equals(user.getUsername(), dto.getUsername())
                && java.util.Objects.equals(user.getEmail(), dto.getEmail())
                && samePassword
                && sameRoles) {
            throw new IllegalArgumentException("No se detectaron cambios en los datos del usuario; no es necesario actualizar");
        }

        if (!user.getUsername().equals(dto.getUsername()) && userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("El nombre de usuario ya está en uso");
        }
        if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("El correo electrónico ya está registrado");
        }

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoles() != null && !dto.getRoles().isEmpty()) {
            user.setRoles(dto.getRoles());
        }

        return mapToDTO(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .build();
    }
}
