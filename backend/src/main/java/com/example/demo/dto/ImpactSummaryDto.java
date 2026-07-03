package com.example.demo.dto;

public class ImpactSummaryDto {
    private Double totalHoursContributed;
    private Integer totalBeneficiariesServed;
    private Double averageRating;
    private Long totalReports;

    public ImpactSummaryDto() {}
    public Double getTotalHoursContributed() { return totalHoursContributed; }
    public void setTotalHoursContributed(Double totalHoursContributed) { this.totalHoursContributed = totalHoursContributed; }
    public Integer getTotalBeneficiariesServed() { return totalBeneficiariesServed; }
    public void setTotalBeneficiariesServed(Integer totalBeneficiariesServed) { this.totalBeneficiariesServed = totalBeneficiariesServed; }
    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
    public Long getTotalReports() { return totalReports; }
    public void setTotalReports(Long totalReports) { this.totalReports = totalReports; }
}
