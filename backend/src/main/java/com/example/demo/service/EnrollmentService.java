package com.example.demo.service;

import com.example.demo.dto.EnrollmentRequestDto;
import com.example.demo.dto.EnrollmentResponseDto;
import com.example.demo.entity.Opportunity;
import com.example.demo.entity.SystemUser;
import com.example.demo.entity.VolunteerEnrollment;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.SystemUserRepository;
import com.example.demo.repository.VolunteerEnrollmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class EnrollmentService {

    private final VolunteerEnrollmentRepository enrollmentRepository;
    private final SystemUserRepository userRepository;
    private final OpportunityRepository opportunityRepository;

    public EnrollmentService(VolunteerEnrollmentRepository enrollmentRepository,
                             SystemUserRepository userRepository,
                             OpportunityRepository opportunityRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public EnrollmentResponseDto enrollVolunteer(Long volunteerId, EnrollmentRequestDto dto) {
        SystemUser volunteer = userRepository.findById(volunteerId)
            .orElseThrow(() -> new ResourceNotFoundException("User", volunteerId));
        if (volunteer.getRole() != SystemUser.Role.VOLUNTEER)
            throw new BusinessValidationException("Only users with VOLUNTEER role can enroll");
        if (volunteer.getStatus() != SystemUser.UserStatus.APPROVED)
            throw new BusinessValidationException("Your account must be APPROVED by an administrator before you can enroll");

        Opportunity opp = opportunityRepository.findById(dto.getOpportunityId())
            .orElseThrow(() -> new ResourceNotFoundException("Opportunity", dto.getOpportunityId()));
        if (opp.getStatus() != Opportunity.OpportunityStatus.OPEN)
            throw new BusinessValidationException("Cannot enroll in opportunity. Only OPEN opportunities accept enrollments");
        if (enrollmentRepository.existsByVolunteerIdAndOpportunityId(volunteerId, opp.getId()))
            throw new BusinessValidationException("You are already enrolled in this opportunity");
        if (opp.getEnrolledCount() >= opp.getMaxCapacity())
            throw new BusinessValidationException("Opportunity is at full capacity");

        VolunteerEnrollment enrollment = new VolunteerEnrollment();
        enrollment.setVolunteer(volunteer);
        enrollment.setOpportunity(opp);
        enrollment.setStatus(VolunteerEnrollment.EnrollmentStatus.PENDING);
        enrollment.setNotes(dto.getNotes());
        enrollmentRepository.save(enrollment);

        opp.setEnrolledCount(opp.getEnrolledCount() + 1);
        opportunityRepository.save(opp);

        return mapToDto(enrollment);
    }

    @Transactional(rollbackFor = Exception.class)
    public EnrollmentResponseDto approveEnrollment(Long enrollmentId, SystemUser actor) {
        VolunteerEnrollment enrollment = findAndVerifyActor(enrollmentId, actor);
        if (enrollment.getStatus() != VolunteerEnrollment.EnrollmentStatus.PENDING)
            throw new BusinessValidationException("Only PENDING enrollments can be approved");
        enrollment.setStatus(VolunteerEnrollment.EnrollmentStatus.APPROVED);
        enrollment.setApprovedAt(LocalDateTime.now());
        return mapToDto(enrollmentRepository.save(enrollment));
    }

    @Transactional(rollbackFor = Exception.class)
    public EnrollmentResponseDto checkIn(Long enrollmentId, SystemUser actor) {
        VolunteerEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) {
            Long orgId = enrollment.getOpportunity().getOrganization().getId();
            if (actor.getOrganization() == null || !actor.getOrganization().getId().equals(orgId))
                throw new BusinessValidationException("Access Denied. You can only check in volunteers for your assigned organization.");
        }
        if (enrollment.getStatus() != VolunteerEnrollment.EnrollmentStatus.APPROVED)
            throw new BusinessValidationException("Volunteer must be APPROVED before checking in.");
        enrollment.setStatus(VolunteerEnrollment.EnrollmentStatus.STARTED);
        return mapToDto(enrollmentRepository.save(enrollment));
    }

    @Transactional(rollbackFor = Exception.class)
    public EnrollmentResponseDto completeEnrollment(Long enrollmentId, Double hours, SystemUser actor) {
        VolunteerEnrollment enrollment = findAndVerifyActor(enrollmentId, actor);
        if (enrollment.getStatus() != VolunteerEnrollment.EnrollmentStatus.STARTED)
            throw new BusinessValidationException("Volunteer must be in STARTED status before completion");
        enrollment.setStatus(VolunteerEnrollment.EnrollmentStatus.COMPLETED);
        enrollment.setHoursLogged(hours);
        return mapToDto(enrollmentRepository.save(enrollment));
    }

    @Transactional(rollbackFor = Exception.class)
    public EnrollmentResponseDto rejectEnrollment(Long enrollmentId, SystemUser actor) {
        VolunteerEnrollment enrollment = findAndVerifyActor(enrollmentId, actor);
        if (enrollment.getStatus() != VolunteerEnrollment.EnrollmentStatus.PENDING)
            throw new BusinessValidationException("Only PENDING enrollments can be rejected");
        Opportunity opp = enrollment.getOpportunity();
        opp.setEnrolledCount(Math.max(0, opp.getEnrolledCount() - 1));
        opportunityRepository.save(opp);
        enrollment.setStatus(VolunteerEnrollment.EnrollmentStatus.REJECTED);
        return mapToDto(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentResponseDto> getAllEnrollments(Pageable pageable) {
        return enrollmentRepository.findAll(pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentResponseDto> getEnrollmentsByVolunteer(Long volunteerId, Pageable pageable) {
        return enrollmentRepository.findByVolunteerId(volunteerId, pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentResponseDto> getEnrollmentsByOrganization(Long orgId, Pageable pageable) {
        return enrollmentRepository.findByOrganizationId(orgId, pageable).map(this::mapToDto);
    }

    private VolunteerEnrollment findAndVerifyActor(Long enrollmentId, SystemUser actor) {
        VolunteerEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));
        if (actor.getRole() == SystemUser.Role.ORGANIZATION_COORDINATOR) {
            Long orgId = enrollment.getOpportunity().getOrganization().getId();
            if (actor.getOrganization() == null || !actor.getOrganization().getId().equals(orgId))
                throw new BusinessValidationException("Access Denied. You can only manage enrollments for your assigned organization.");
        }
        return enrollment;
    }

    public EnrollmentResponseDto mapToDto(VolunteerEnrollment e) {
        EnrollmentResponseDto dto = new EnrollmentResponseDto();
        dto.setId(e.getId());
        dto.setStatus(e.getStatus() != null ? e.getStatus().name() : null);
        dto.setEnrolledAt(e.getEnrolledAt());
        dto.setApprovedAt(e.getApprovedAt());
        dto.setHoursLogged(e.getHoursLogged());
        dto.setNotes(e.getNotes());
        if (e.getVolunteer() != null) {
            dto.setVolunteerId(e.getVolunteer().getId());
            dto.setVolunteerName(e.getVolunteer().getFullName());
        }
        if (e.getOpportunity() != null) {
            dto.setOpportunityId(e.getOpportunity().getId());
            dto.setOpportunityTitle(e.getOpportunity().getTitle());
            if (e.getOpportunity().getOrganization() != null)
                dto.setOrganizationName(e.getOpportunity().getOrganization().getName());
        }
        return dto;
    }
}
