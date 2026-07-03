package com.example.demo.dto;

import java.time.LocalDateTime;

public class ImpactReportResponseDto {
    private Long id;
    private Long enrollmentId;
    private Long volunteerId;
    private String volunteerName;
    private String opportunityTitle;
    private String organizationName;
    private String summary;
    private Double hoursContributed;
    private Integer beneficiariesServed;
    private Integer rating;
    private LocalDateTime submittedAt;

    public ImpactReportResponseDto() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
    public Long getVolunteerId() { return volunteerId; }
    public void setVolunteerId(Long volunteerId) { this.volunteerId = volunteerId; }
    public String getVolunteerName() { return volunteerName; }
    public void setVolunteerName(String volunteerName) { this.volunteerName = volunteerName; }
    public String getOpportunityTitle() { return opportunityTitle; }
    public void setOpportunityTitle(String opportunityTitle) { this.opportunityTitle = opportunityTitle; }
    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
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
