package com.ems.service;

import com.ems.dto.*;
import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.exception.BadRequestException;
import com.ems.repository.UserRepository;
import com.ems.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Invalid username or role."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid password.");
        }

        Role requestedRole = Role.valueOf(request.getRole().toUpperCase());
        if (user.getRole() != requestedRole) {
            throw new BadRequestException("Invalid username or role.");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return buildAuthResponse(user, token);
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists.");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .displayName(request.getDisplayName() != null && !request.getDisplayName().isBlank()
                        ? request.getDisplayName()
                        : request.getFirstName() + " " + request.getLastName())
                .nickname(request.getNickname())
                .website(request.getWebsite())
                .bio(request.getBio())
                .role(Role.STUDENT)
                .mustChangePassword(false)
                .build();

        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return buildAuthResponse(user, token);
    }

    public boolean verifySuperAdmin(SuperAdminVerifyRequest request) {
        User superAdmin = userRepository.findByUsername(request.getUsername()).orElse(null);
        if (superAdmin == null || superAdmin.getRole() != Role.SUPERADMIN) {
            return false;
        }
        return passwordEncoder.matches(request.getPassword(), superAdmin.getPassword());
    }

    public AuthResponse createAdmin(CreateAdminRequest request) {
        // Verify super admin credentials
        User superAdmin = userRepository.findByUsername(request.getSuperAdminUsername())
                .orElseThrow(() -> new BadRequestException("Invalid super admin credentials."));

        if (superAdmin.getRole() != Role.SUPERADMIN
                || !passwordEncoder.matches(request.getSuperAdminPassword(), superAdmin.getPassword())) {
            throw new BadRequestException("Invalid super admin credentials.");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists.");
        }

        User admin = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getTempPassword()))
                .firstName(request.getUsername())
                .lastName("Admin")
                .displayName(request.getUsername())
                .role(Role.ADMIN)
                .mustChangePassword(true)
                .build();

        admin = userRepository.save(admin);

        return AuthResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .displayName(admin.getDisplayName())
                .firstName(admin.getFirstName())
                .lastName(admin.getLastName())
                .role(admin.getRole().name().toLowerCase())
                .mustChangePassword(admin.getMustChangePassword())
                .build();
    }

    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("User not found."));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
    }

    public List<AuthResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> AuthResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .email(u.getEmail())
                        .displayName(u.getDisplayName())
                        .firstName(u.getFirstName())
                        .lastName(u.getLastName())
                        .nickname(u.getNickname())
                        .website(u.getWebsite())
                        .bio(u.getBio())
                        .role(u.getRole().name().toLowerCase())
                        .mustChangePassword(u.getMustChangePassword())
                        .build())
                .toList();
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .nickname(user.getNickname())
                .website(user.getWebsite())
                .bio(user.getBio())
                .role(user.getRole().name().toLowerCase())
                .mustChangePassword(user.getMustChangePassword())
                .build();
    }
}
