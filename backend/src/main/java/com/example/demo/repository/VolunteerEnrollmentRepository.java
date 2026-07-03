package com.example.demo.repository;

import com.example.demo.entity.VolunteerEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface VolunteerEnrollmentRepository extends JpaRepository<VolunteerEnrollment, Long> {
    boolean existsByVolunteerIdAndOpportunityId(Long volunteerId, Long opportunityId);
    Page<VolunteerEnrollment> findByVolunteerId(Long volunteerId, Pageable pageable);
    List<VolunteerEnrollment> findByStatus(VolunteerEnrollment.EnrollmentStatus status);
    long countByStatus(VolunteerEnrollment.EnrollmentStatus status);

    @Query("SELECT e FROM VolunteerEnrollment e WHERE e.opportunity.id = :oppId AND e.status = :status")
    List<VolunteerEnrollment> findByOpportunityIdAndStatus(@Param("oppId") Long oppId, @Param("status") VolunteerEnrollment.EnrollmentStatus status);

    @Query("SELECT SUM(e.hoursLogged) FROM VolunteerEnrollment e WHERE e.volunteer.id = :volunteerId AND e.status = 'COMPLETED'")
    Optional<Double> sumHoursLoggedByVolunteerId(@Param("volunteerId") Long volunteerId);

    @Query("SELECT COUNT(e) FROM VolunteerEnrollment e WHERE e.opportunity.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") Long orgId);

    @Query("SELECT e FROM VolunteerEnrollment e WHERE e.opportunity.organization.id = :orgId")
    Page<VolunteerEnrollment> findByOrganizationId(@Param("orgId") Long orgId, Pageable pageable);
}
