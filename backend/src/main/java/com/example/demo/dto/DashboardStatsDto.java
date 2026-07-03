package com.example.demo.dto;

public class DashboardStatsDto {
    private long totalVolunteers;
    private long totalOrganizations;
    private long totalOpportunities;
    private long totalEnrollments;
    private long pendingOrganizations;
    private long approvedOrganizations;
    private long openOpportunities;
    private long pendingEnrollments;
    private long approvedEnrollments;
    private long completedEnrollments;
    private long rejectedEnrollments;
    private long totalImpactReports;

    public DashboardStatsDto() {}
    public long getTotalVolunteers() { return totalVolunteers; }
    public void setTotalVolunteers(long totalVolunteers) { this.totalVolunteers = totalVolunteers; }
    public long getTotalOrganizations() { return totalOrganizations; }
    public void setTotalOrganizations(long totalOrganizations) { this.totalOrganizations = totalOrganizations; }
    public long getTotalOpportunities() { return totalOpportunities; }
    public void setTotalOpportunities(long totalOpportunities) { this.totalOpportunities = totalOpportunities; }
    public long getTotalEnrollments() { return totalEnrollments; }
    public void setTotalEnrollments(long totalEnrollments) { this.totalEnrollments = totalEnrollments; }
    public long getPendingOrganizations() { return pendingOrganizations; }
    public void setPendingOrganizations(long pendingOrganizations) { this.pendingOrganizations = pendingOrganizations; }
    public long getApprovedOrganizations() { return approvedOrganizations; }
    public void setApprovedOrganizations(long approvedOrganizations) { this.approvedOrganizations = approvedOrganizations; }
    public long getOpenOpportunities() { return openOpportunities; }
    public void setOpenOpportunities(long openOpportunities) { this.openOpportunities = openOpportunities; }
    public long getPendingEnrollments() { return pendingEnrollments; }
    public void setPendingEnrollments(long pendingEnrollments) { this.pendingEnrollments = pendingEnrollments; }
    public long getApprovedEnrollments() { return approvedEnrollments; }
    public void setApprovedEnrollments(long approvedEnrollments) { this.approvedEnrollments = approvedEnrollments; }
    public long getCompletedEnrollments() { return completedEnrollments; }
    public void setCompletedEnrollments(long completedEnrollments) { this.completedEnrollments = completedEnrollments; }
    public long getRejectedEnrollments() { return rejectedEnrollments; }
    public void setRejectedEnrollments(long rejectedEnrollments) { this.rejectedEnrollments = rejectedEnrollments; }
    public long getTotalImpactReports() { return totalImpactReports; }
    public void setTotalImpactReports(long totalImpactReports) { this.totalImpactReports = totalImpactReports; }
}
