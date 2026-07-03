package com.example.demo.service;

import com.example.demo.dto.UserResponseDto;
import com.example.demo.entity.SystemUser;
import com.example.demo.entity.Organization;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.SystemUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final SystemUserRepository userRepository;
    private final OrganizationRepository orgRepository;

    public UserService(SystemUserRepository userRepository, OrganizationRepository orgRepository) {
        this.userRepository = userRepository;
        this.orgRepository = orgRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public UserResponseDto updateStatus(Long id, String statusStr) {
        SystemUser user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setStatus(SystemUser.UserStatus.valueOf(statusStr.toUpperCase()));
        return mapToDto(userRepository.save(user));
    }

    @Transactional
    public UserResponseDto assignOrganization(Long userId, Long orgId) {
        SystemUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Organization org = orgRepository.findById(orgId)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", orgId));
        user.setOrganization(org);
        return mapToDto(userRepository.save(user));
    }

    public UserResponseDto mapToDto(SystemUser u) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setFullName(u.getFullName());
        dto.setPhoneNumber(u.getPhoneNumber());
        dto.setRole(u.getRole().name());
        dto.setStatus(u.getStatus().name());
        dto.setCreatedAt(u.getCreatedAt());
        if (u.getOrganization() != null) {
            dto.setOrganizationId(u.getOrganization().getId());
            dto.setOrganizationName(u.getOrganization().getName());
        }
        return dto;
    }
}
