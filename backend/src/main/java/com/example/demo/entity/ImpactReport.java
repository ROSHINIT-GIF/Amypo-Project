package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "impact_reports",
    uniqueConstraints = @UniqueConstraint(columnNames = {"enrollment_id"}, name = "uk_enrollment_report")
)
public class ImpactReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false, unique = true)
    private VolunteerEnrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private SystemUser volunteer;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false)
    private Double hoursContributed;

    @Column(nullable = false)
    private Integer beneficiariesServed;

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }

    public ImpactReport() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public VolunteerEnrollment getEnrollment() { return enrollment; }
    public void setEnrollment(VolunteerEnrollment enrollment) { this.enrollment = enrollment; }
    public SystemUser getVolunteer() { return volunteer; }
    public void setVolunteer(SystemUser volunteer) { this.volunteer = volunteer; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Double getHoursContributed() { return hoursContributed; }
    public void setHoursContributed(Double hoursContributed) { this.hoursContributed = hoursContributed; }
    public Integer getBeneficiariesServed() { return beneficiariesServed; }
    public void setBeneficiariesServed(Integer beneficiariesServed) { this.beneficiariesServed = beneficiariesServed; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
