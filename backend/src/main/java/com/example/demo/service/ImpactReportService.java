package com.example.demo.service;

import com.example.demo.dto.ImpactReportRequestDto;
import com.example.demo.dto.ImpactReportResponseDto;
import com.example.demo.dto.ImpactSummaryDto;
import com.example.demo.entity.ImpactReport;
import com.example.demo.entity.VolunteerEnrollment;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ImpactReportRepository;
import com.example.demo.repository.VolunteerEnrollmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ImpactReportService {

    private final ImpactReportRepository reportRepository;
    private final VolunteerEnrollmentRepository enrollmentRepository;

    public ImpactReportService(ImpactReportRepository reportRepository,
                               VolunteerEnrollmentRepository enrollmentRepository) {
        this.reportRepository = reportRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public ImpactReportResponseDto submitReport(Long volunteerId, ImpactReportRequestDto dto) {
        VolunteerEnrollment enrollment = enrollmentRepository.findById(dto.getEnrollmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Enrollment", dto.getEnrollmentId()));
        if (!enrollment.getVolunteer().getId().equals(volunteerId))
            throw new BusinessValidationException("You can only submit impact reports for your own enrollments");
        if (enrollment.getStatus() != VolunteerEnrollment.EnrollmentStatus.COMPLETED)
            throw new BusinessValidationException("Impact reports can only be submitted for COMPLETED enrollments. Current status: " + enrollment.getStatus());
        if (reportRepository.existsByEnrollmentId(enrollment.getId()))
            throw new BusinessValidationException("An impact report has already been submitted for this enrollment");
        double loggedHours = enrollment.getHoursLogged() != null ? enrollment.getHoursLogged() : 0.0;
        if (dto.getHoursContributed() > loggedHours * 1.5)
            throw new BusinessValidationException("Reported hours (" + dto.getHoursContributed() + ") significantly exceed logged hours (" + loggedHours + "). Please verify your hours.");

        ImpactReport report = new ImpactReport();
        report.setEnrollment(enrollment);
        report.setVolunteer(enrollment.getVolunteer());
        report.setSummary(dto.getSummary());
        report.setHoursContributed(dto.getHoursContributed());
        report.setBeneficiariesServed(dto.getBeneficiariesServed());
        report.setRating(dto.getRating());
        return mapToDto(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public ImpactSummaryDto getVolunteerImpactSummary(Long volunteerId) {
        ImpactSummaryDto summary = new ImpactSummaryDto();
        summary.setTotalHoursContributed(reportRepository.sumHoursContributedByVolunteerId(volunteerId).orElse(0.0));
        summary.setTotalBeneficiariesServed(reportRepository.sumBeneficiariesServedByVolunteerId(volunteerId).orElse(0));
        summary.setAverageRating(reportRepository.avgRatingByVolunteerId(volunteerId).orElse(0.0));
        summary.setTotalReports((long) reportRepository.findByVolunteerId(volunteerId).size());
        return summary;
    }

    @Transactional(readOnly = true)
    public ImpactSummaryDto getOrganizationImpactSummary(Long orgId) {
        ImpactSummaryDto summary = new ImpactSummaryDto();
        summary.setTotalHoursContributed(reportRepository.sumHoursContributedByOrganizationId(orgId).orElse(0.0));
        summary.setTotalBeneficiariesServed(reportRepository.sumBeneficiariesServedByOrganizationId(orgId).orElse(0));
        summary.setAverageRating(0.0);
        summary.setTotalReports(reportRepository.countByOrganizationId(orgId));
        return summary;
    }

    @Transactional(readOnly = true)
    public Page<ImpactReportResponseDto> getAllReports(Pageable pageable) {
        return reportRepository.findAll(pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public Page<ImpactReportResponseDto> getReportsByVolunteer(Long volunteerId, Pageable pageable) {
        return reportRepository.findByVolunteerId(volunteerId, pageable).map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public List<ImpactReportResponseDto> getReportsByOrganization(Long orgId) {
        return reportRepository.findByOrganizationId(orgId).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ImpactReportResponseDto getReportById(Long id) {
        return mapToDto(reportRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("ImpactReport", id)));
    }

    public ImpactReportResponseDto mapToDto(ImpactReport r) {
        ImpactReportResponseDto dto = new ImpactReportResponseDto();
        dto.setId(r.getId());
        dto.setSummary(r.getSummary());
        dto.setHoursContributed(r.getHoursContributed());
        dto.setBeneficiariesServed(r.getBeneficiariesServed());
        dto.setRating(r.getRating());
        dto.setSubmittedAt(r.getSubmittedAt());
        if (r.getVolunteer() != null) {
            dto.setVolunteerId(r.getVolunteer().getId());
            dto.setVolunteerName(r.getVolunteer().getFullName());
        }
        if (r.getEnrollment() != null) {
            dto.setEnrollmentId(r.getEnrollment().getId());
            if (r.getEnrollment().getOpportunity() != null) {
                dto.setOpportunityTitle(r.getEnrollment().getOpportunity().getTitle());
                if (r.getEnrollment().getOpportunity().getOrganization() != null)
                    dto.setOrganizationName(r.getEnrollment().getOpportunity().getOrganization().getName());
            }
        }
        return dto;
    }
}
