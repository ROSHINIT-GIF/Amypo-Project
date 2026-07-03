package com.example.demo.service;

import com.example.demo.dto.OpportunityRequestDto;
import com.example.demo.dto.OpportunityResponseDto;
import com.example.demo.entity.Opportunity;
import com.example.demo.entity.Organization;
import com.example.demo.entity.SystemUser;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.OrganizationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final OrganizationRepository organizationRepository;

    public OpportunityService(OpportunityRepository opportunityRepository, OrganizationRepository organizationRepository) {
        this.opportunityRepository = opportunityRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public OpportunityResponseDto createOpportunity(OpportunityRequestDto dto, SystemUser actor) {
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) {
            if (actor.getOrganization() == null)
                throw new BusinessValidationException("You must be assigned to an organization before creating opportunities");
            if (!actor.getOrganization().getId().equals(dto.getOrganizationId()))
                throw new BusinessValidationException("Access Denied. You can only create opportunities for your assigned organization.");
        }
        Organization org = organizationRepository.findById(dto.getOrganizationId())
            .orElseThrow(() -> new ResourceNotFoundException("Organization", dto.getOrganizationId()));
        Opportunity opp = new Opportunity();
        mapDtoToEntity(dto, opp, org);
        opp.setStatus(Opportunity.OpportunityStatus.DRAFT);
        opp.setEnrolledCount(0);
        return mapToDto(opportunityRepository.save(opp));
    }

    @Transactional(rollbackFor = Exception.class)
    public OpportunityResponseDto updateOpportunity(Long id, OpportunityRequestDto dto, SystemUser actor) {
        Opportunity opp = findAndVerifyActor(id, actor);
        Organization org = organizationRepository.findById(dto.getOrganizationId())
            .orElseThrow(() -> new ResourceNotFoundException("Organization", dto.getOrganizationId()));
        mapDtoToEntity(dto, opp, org);
        return mapToDto(opportunityRepository.save(opp));
    }

    @Transactional(rollbackFor = Exception.class)
    public OpportunityResponseDto publishOpportunity(Long id, SystemUser actor) {
        Opportunity opp = findAndVerifyActor(id, actor);
        opp.setStatus(Opportunity.OpportunityStatus.OPEN);
        return mapToDto(opportunityRepository.save(opp));
    }

    @Transactional(rollbackFor = Exception.class)
    public OpportunityResponseDto closeOpportunity(Long id, SystemUser actor) {
        Opportunity opp = findAndVerifyActor(id, actor);
        opp.setStatus(Opportunity.OpportunityStatus.CLOSED);
        return mapToDto(opportunityRepository.save(opp));
    }

    @Transactional(rollbackFor = Exception.class)
    public OpportunityResponseDto completeOpportunity(Long id, SystemUser actor) {
        Opportunity opp = findAndVerifyActor(id, actor);
        opp.setStatus(Opportunity.OpportunityStatus.COMPLETED);
        return mapToDto(opportunityRepository.save(opp));
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteOpportunity(Long id, SystemUser actor) {
        Opportunity opp = findAndVerifyActor(id, actor);
        opportunityRepository.delete(opp);
    }

    @Transactional(readOnly = true)
    public Page<OpportunityResponseDto> getAllOpportunities(Pageable pageable) {
        return opportunityRepository.findAll(pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public OpportunityResponseDto getOpportunityById(Long id) {
        return mapToDto(opportunityRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity", id)));
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponseDto> getOpportunitiesByOrganization(Long orgId) {
        return opportunityRepository.findByOrganizationId(orgId).stream()
            .map(this::mapToDto).collect(Collectors.toList());
    }

    private Opportunity findAndVerifyActor(Long id, SystemUser actor) {
        Opportunity opp = opportunityRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity", id));
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) {
            if (actor.getOrganization() == null || !opp.getOrganization().getId().equals(actor.getOrganization().getId()))
                throw new BusinessValidationException("Access Denied. You can only manage opportunities for your assigned organization.");
        }
        return opp;
    }

    private void mapDtoToEntity(OpportunityRequestDto dto, Opportunity opp, Organization org) {
        opp.setTitle(dto.getTitle());
        opp.setDescription(dto.getDescription());
        opp.setLocation(dto.getLocation());
        opp.setCategory(dto.getCategory());
        opp.setScheduledDate(LocalDate.parse(dto.getScheduledDate()));
        opp.setStartTime(LocalTime.parse(dto.getStartTime()));
        opp.setEndTime(LocalTime.parse(dto.getEndTime()));
        opp.setMaxCapacity(dto.getMaxCapacity());
        opp.setRequiredSkills(dto.getRequiredSkills());
        opp.setOrganization(org);
    }

    public OpportunityResponseDto mapToDto(Opportunity opp) {
        OpportunityResponseDto dto = new OpportunityResponseDto();
        dto.setId(opp.getId());
        dto.setTitle(opp.getTitle());
        dto.setDescription(opp.getDescription());
        dto.setLocation(opp.getLocation());
        dto.setCategory(opp.getCategory());
        dto.setScheduledDate(opp.getScheduledDate());
        dto.setStartTime(opp.getStartTime());
        dto.setEndTime(opp.getEndTime());
        dto.setMaxCapacity(opp.getMaxCapacity());
        dto.setEnrolledCount(opp.getEnrolledCount());
        dto.setRequiredSkills(opp.getRequiredSkills());
        dto.setStatus(opp.getStatus().name());
        dto.setCreatedAt(opp.getCreatedAt());
        dto.setUpdatedAt(opp.getUpdatedAt());
        if (opp.getOrganization() != null) {
            dto.setOrganizationId(opp.getOrganization().getId());
            dto.setOrganizationName(opp.getOrganization().getName());
        }
        return dto;
    }
}
