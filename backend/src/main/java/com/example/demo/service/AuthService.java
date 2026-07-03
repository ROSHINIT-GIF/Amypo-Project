package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.SystemUser;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.repository.SystemUserRepository;
import com.example.demo.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final SystemUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(SystemUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponseDto register(RegisterDto dto) {
        if (userRepository.existsByUsername(dto.getUsername()))
            throw new BusinessValidationException("Username already taken");
        if (userRepository.existsByEmail(dto.getEmail()))
            throw new BusinessValidationException("Email already registered");

        SystemUser user = new SystemUser();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setFullName(dto.getFullName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(SystemUser.Role.valueOf(dto.getRole().toUpperCase()));
        user.setStatus(SystemUser.UserStatus.PENDING);
        user.setIsActive(true);
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponseDto login(AuthRequestDto dto) {
        SystemUser user = userRepository.findByUsername(dto.getUsername())
            .orElseThrow(() -> new BusinessValidationException("Invalid credentials"));
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash()))
            throw new BusinessValidationException("Invalid credentials");
        return buildAuthResponse(user);
    }

    public AuthResponseDto refresh(RefreshTokenRequestDto dto) {
        String username = jwtService.extractUsername(dto.getRefreshToken());
        SystemUser user = userRepository.findByUsername(username)
            .orElseThrow(() -> new BusinessValidationException("Invalid refresh token"));
        if (!jwtService.isTokenValid(dto.getRefreshToken(), username))
            throw new BusinessValidationException("Invalid or expired refresh token");
        return buildAuthResponse(user);
    }

    private AuthResponseDto buildAuthResponse(SystemUser user) {
        AuthResponseDto resp = new AuthResponseDto();
        resp.setAccessToken(jwtService.generateAccessToken(user));
        resp.setRefreshToken(jwtService.generateRefreshToken(user));
        resp.setUsername(user.getUsername());
        resp.setFullName(user.getFullName());
        resp.setRole(user.getRole().name());
        resp.setStatus(user.getStatus().name());
        resp.setUserId(user.getId());
        if (user.getOrganization() != null) {
            resp.setOrganizationId(user.getOrganization().getId());
            resp.setOrganizationName(user.getOrganization().getName());
        }
        return resp;
    }
}
