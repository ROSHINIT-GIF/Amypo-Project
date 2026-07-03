package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class ImpactReportRequestDto {
    @NotNull
    private Long enrollmentId;
    @NotBlank
    private String summary;
    @NotNull @DecimalMin("0.5")
    private Double hoursContributed;
    @NotNull @Min(0)
    private Integer beneficiariesServed;
    @NotNull @Min(1) @Max(5)
    private Integer rating;

    public ImpactReportRequestDto() {}
    public Long getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(Long enrollmentId) { this.enrollmentId = enrollmentId; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Double getHoursContributed() { return hoursContributed; }
    public void setHoursContributed(Double hoursContributed) { this.hoursContributed = hoursContributed; }
    public Integer getBeneficiariesServed() { return beneficiariesServed; }
    public void setBeneficiariesServed(Integer beneficiariesServed) { this.beneficiariesServed = beneficiariesServed; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
}
