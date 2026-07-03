package com.example.demo.service;

import com.example.demo.dto.DashboardStatsDto;
import com.example.demo.entity.Opportunity;
import com.example.demo.entity.Organization;
import com.example.demo.entity.SystemUser;
import com.example.demo.entity.VolunteerEnrollment;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final SystemUserRepository userRepository;
    private final OrganizationRepository orgRepository;
    private final OpportunityRepository opportunityRepository;
    private final VolunteerEnrollmentRepository enrollmentRepository;
    private final ImpactReportRepository reportRepository;

    public DashboardService(SystemUserRepository userRepository,
                            OrganizationRepository orgRepository,
                            OpportunityRepository opportunityRepository,
                            VolunteerEnrollmentRepository enrollmentRepository,
                            ImpactReportRepository reportRepository) {
        this.userRepository = userRepository;
        this.orgRepository = orgRepository;
        this.opportunityRepository = opportunityRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getPlatformStats() {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalVolunteers(userRepository.countByRole(SystemUser.Role.VOLUNTEER));
        stats.setTotalOrganizations(orgRepository.count());
        stats.setTotalOpportunities(opportunityRepository.count());
        stats.setTotalEnrollments(enrollmentRepository.count());
        stats.setPendingOrganizations(orgRepository.countByStatus(Organization.OrganizationStatus.PENDING));
        stats.setApprovedOrganizations(orgRepository.countByStatus(Organization.OrganizationStatus.APPROVED));
        stats.setOpenOpportunities(opportunityRepository.countByStatus(Opportunity.OpportunityStatus.OPEN));
        stats.setPendingEnrollments(enrollmentRepository.countByStatus(VolunteerEnrollment.EnrollmentStatus.PENDING));
        stats.setApprovedEnrollments(enrollmentRepository.countByStatus(VolunteerEnrollment.EnrollmentStatus.APPROVED));
        stats.setCompletedEnrollments(enrollmentRepository.countByStatus(VolunteerEnrollment.EnrollmentStatus.COMPLETED));
        stats.setRejectedEnrollments(enrollmentRepository.countByStatus(VolunteerEnrollment.EnrollmentStatus.REJECTED));
        stats.setTotalImpactReports(reportRepository.count());
        return stats;
    }
}
