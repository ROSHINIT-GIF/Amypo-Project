package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class EnrollmentRequestDto {
    @NotNull(message = "Opportunity ID is required")
    private Long opportunityId;
    @Size(max = 500)
    private String notes;
    private Double hoursLogged;

    public EnrollmentRequestDto() {}
    public Long getOpportunityId() { return opportunityId; }
    public void setOpportunityId(Long opportunityId) { this.opportunityId = opportunityId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Double getHoursLogged() { return hoursLogged; }
    public void setHoursLogged(Double hoursLogged) { this.hoursLogged = hoursLogged; }
}
