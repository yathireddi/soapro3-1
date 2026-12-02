package com.soapro.auth.service;

import com.soapro.auth.dto.UserManagementDto;
import com.soapro.auth.entity.User;
import com.soapro.auth.exception.UserAlreadyExistsException;
import com.soapro.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserManagementService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    public UserManagementService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository; this.passwordEncoder = passwordEncoder;
    }
    public List<UserManagementDto> getAllUsers() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    public UserManagementDto getUser(Long id) { return toDto(findUser(id)); }
    @Transactional
    public UserManagementDto createUser(UserManagementDto dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty() || dto.getEmail() == null || dto.getEmail().trim().isEmpty() || dto.getPassword() == null || dto.getPassword().isEmpty())
            throw new IllegalArgumentException("Username, email and password are required");
        if (repository.existsByUsername(dto.getUsername())) throw new UserAlreadyExistsException("Username already exists");
        if (repository.existsByEmail(dto.getEmail())) throw new UserAlreadyExistsException("Email already exists");
        String role = normalizeRole(dto.getRole());
        User user = User.builder().username(dto.getUsername().trim()).email(dto.getEmail().trim()).password(passwordEncoder.encode(dto.getPassword())).role(role).build();
        return toDto(repository.save(user));
    }
    @Transactional
    public UserManagementDto updateUser(Long id, UserManagementDto dto) {
        User user = findUser(id);
        if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty() && !dto.getUsername().equals(user.getUsername())) {
            if (repository.existsByUsername(dto.getUsername())) throw new UserAlreadyExistsException("Username already exists");
            user.setUsername(dto.getUsername().trim());
        }
        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty() && !dto.getEmail().equals(user.getEmail())) {
            if (repository.existsByEmail(dto.getEmail())) throw new UserAlreadyExistsException("Email already exists");
            user.setEmail(dto.getEmail().trim());
        }
        if (dto.getRole() != null && !dto.getRole().trim().isEmpty()) user.setRole(normalizeRole(dto.getRole()));
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) user.setPassword(passwordEncoder.encode(dto.getPassword()));
        return toDto(repository.save(user));
    }
    @Transactional
    public void deleteUser(Long id) { repository.delete(findUser(id)); }
    private User findUser(Long id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("User with ID " + id + " not found")); }
    private String normalizeRole(String role) {
        if (role == null || role.trim().isEmpty()) return "ROLE_STUDENT";
        String value = role.trim().toUpperCase();
        return value.startsWith("ROLE_") ? value : "ROLE_" + value;
    }
    private UserManagementDto toDto(User user) { return new UserManagementDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), null); }
}
