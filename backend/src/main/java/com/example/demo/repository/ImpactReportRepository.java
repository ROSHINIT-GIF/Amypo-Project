package com.example.demo.repository;

import com.example.demo.entity.ImpactReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ImpactReportRepository extends JpaRepository<ImpactReport, Long> {
    boolean existsByEnrollmentId(Long enrollmentId);

    @EntityGraph(attributePaths = {"enrollment", "volunteer", "enrollment.opportunity", "enrollment.opportunity.organization"})
    Page<ImpactReport> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"enrollment", "volunteer", "enrollment.opportunity", "enrollment.opportunity.organization"})
    Page<ImpactReport> findByVolunteerId(Long volunteerId, Pageable pageable);

    @Query("SELECT r FROM ImpactReport r WHERE r.enrollment.opportunity.organization.id = :orgId")
    List<ImpactReport> findByOrganizationId(@Param("orgId") Long orgId);

    @Query("SELECT SUM(r.hoursContributed) FROM ImpactReport r WHERE r.volunteer.id = :volunteerId")
    Optional<Double> sumHoursContributedByVolunteerId(@Param("volunteerId") Long volunteerId);

    @Query("SELECT SUM(r.beneficiariesServed) FROM ImpactReport r WHERE r.volunteer.id = :volunteerId")
    Optional<Integer> sumBeneficiariesServedByVolunteerId(@Param("volunteerId") Long volunteerId);

    @Query("SELECT AVG(r.rating) FROM ImpactReport r WHERE r.volunteer.id = :volunteerId")
    Optional<Double> avgRatingByVolunteerId(@Param("volunteerId") Long volunteerId);

    @Query("SELECT SUM(r.hoursContributed) FROM ImpactReport r WHERE r.enrollment.opportunity.organization.id = :orgId")
    Optional<Double> sumHoursContributedByOrganizationId(@Param("orgId") Long orgId);

    @Query("SELECT SUM(r.beneficiariesServed) FROM ImpactReport r WHERE r.enrollment.opportunity.organization.id = :orgId")
    Optional<Integer> sumBeneficiariesServedByOrganizationId(@Param("orgId") Long orgId);

    @Query("SELECT COUNT(r) FROM ImpactReport r WHERE r.enrollment.opportunity.organization.id = :orgId")
    long countByOrganizationId(@Param("orgId") Long orgId);

    List<ImpactReport> findByVolunteerId(Long volunteerId);
}
