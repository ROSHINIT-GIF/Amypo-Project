package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "volunteer_enrollments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"volunteer_id", "opportunity_id"}, name = "uk_volunteer_opportunity")
)
public class VolunteerEnrollment {

    public enum EnrollmentStatus { PENDING, APPROVED, STARTED, COMPLETED, REJECTED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private SystemUser volunteer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opportunity_id", nullable = false)
    private Opportunity opportunity;

    @Enumerated(EnumType.STRING)
    @Column(name = "enrollment_status", nullable = true, length = 30)
    private EnrollmentStatus status;

    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private LocalDateTime enrolledAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "hours_logged")
    private Double hoursLogged;

    @Column(length = 500)
    private String notes;

    @PrePersist
    protected void onCreate() {
        enrolledAt = LocalDateTime.now();
        if (status == null) status = EnrollmentStatus.PENDING;
        if (hoursLogged == null) hoursLogged = 0.0;
    }

    public VolunteerEnrollment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SystemUser getVolunteer() { return volunteer; }
    public void setVolunteer(SystemUser volunteer) { this.volunteer = volunteer; }
    public Opportunity getOpportunity() { return opportunity; }
    public void setOpportunity(Opportunity opportunity) { this.opportunity = opportunity; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
    public void setEnrolledAt(LocalDateTime enrolledAt) { this.enrolledAt = enrolledAt; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    public Double getHoursLogged() { return hoursLogged; }
    public void setHoursLogged(Double hoursLogged) { this.hoursLogged = hoursLogged; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
