package com.example.demo.service;

import com.example.demo.dto.OrganizationRequestDto;
import com.example.demo.dto.OrganizationResponseDto;
import com.example.demo.entity.Organization;
import com.example.demo.entity.SystemUser;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.SystemUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private final OrganizationRepository orgRepository;
    private final SystemUserRepository userRepository;

    public OrganizationService(OrganizationRepository orgRepository, SystemUserRepository userRepository) {
        this.orgRepository = orgRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrganizationResponseDto createOrganization(OrganizationRequestDto dto, SystemUser actor) {
        if (orgRepository.existsByName(dto.getName()))
            throw new BusinessValidationException("Organization name already exists");

        SystemUser coordinator = resolveCoordinator(dto, actor);
        Organization org = new Organization();
        mapDtoToEntity(dto, org, coordinator);
        return mapToDto(orgRepository.save(org));
    }

    @Transactional
    public OrganizationResponseDto updateOrganization(Long id, OrganizationRequestDto dto, SystemUser actor) {
        Organization org = orgRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) {
            if (org.getCoordinator() == null || !org.getCoordinator().getId().equals(actor.getId()))
                throw new BusinessValidationException("Access Denied. You can only manage your own organization.");
        }
        SystemUser coordinator = resolveCoordinator(dto, actor);
        mapDtoToEntity(dto, org, coordinator);
        return mapToDto(orgRepository.save(org));
    }

    @Transactional
    public OrganizationResponseDto approveOrganization(Long id) {
        Organization org = orgRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
        org.setStatus(Organization.OrganizationStatus.APPROVED);
        return mapToDto(orgRepository.save(org));
    }

    @Transactional
    public OrganizationResponseDto suspendOrganization(Long id) {
        Organization org = orgRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
        org.setStatus(Organization.OrganizationStatus.SUSPENDED);
        return mapToDto(orgRepository.save(org));
    }

    @Transactional
    public void deleteOrganization(Long id) {
        Organization org = orgRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
        orgRepository.delete(org);
    }

    @Transactional(readOnly = true)
    public Page<OrganizationResponseDto> getAllOrganizations(Pageable pageable) {
        return orgRepository.findAll(pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public OrganizationResponseDto getOrganizationById(Long id) {
        return mapToDto(orgRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", id)));
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponseDto> getByCoordinatorId(Long coordinatorId) {
        return orgRepository.findAllByCoordinatorId(coordinatorId).stream()
            .map(this::mapToDto).collect(Collectors.toList());
    }

    private SystemUser resolveCoordinator(OrganizationRequestDto dto, SystemUser actor) {
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) return actor;
        if (dto.getCoordinatorId() != null)
            return userRepository.findById(dto.getCoordinatorId())
                .orElseThrow(() -> new ResourceNotFoundException("User", dto.getCoordinatorId()));
        return actor;
    }

    private void mapDtoToEntity(OrganizationRequestDto dto, Organization org, SystemUser coordinator) {
        org.setName(dto.getName());
        org.setMission(dto.getMission());
        org.setAddress(dto.getAddress());
        org.setContactEmail(dto.getContactEmail());
        org.setContactPhone(dto.getContactPhone());
        org.setFoundedYear(dto.getFoundedYear());
        org.setCoordinator(coordinator);
    }

    public OrganizationResponseDto mapToDto(Organization org) {
        OrganizationResponseDto dto = new OrganizationResponseDto();
        dto.setId(org.getId());
        dto.setName(org.getName());
        dto.setMission(org.getMission());
        dto.setAddress(org.getAddress());
        dto.setContactEmail(org.getContactEmail());
        dto.setContactPhone(org.getContactPhone());
        dto.setFoundedYear(org.getFoundedYear());
        dto.setStatus(org.getStatus().name());
        dto.setCreatedAt(org.getCreatedAt());
        dto.setUpdatedAt(org.getUpdatedAt());
        if (org.getCoordinator() != null) {
            dto.setCoordinatorId(org.getCoordinator().getId());
            dto.setCoordinatorName(org.getCoordinator().getFullName());
        }
        return dto;
    }
}
