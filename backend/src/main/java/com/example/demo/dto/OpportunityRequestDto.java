package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class OpportunityRequestDto {
    @NotBlank @Size(max = 200)
    private String title;
    @NotBlank
    private String description;
    @NotBlank @Size(max = 255)
    private String location;
    @Size(max = 50)
    private String category;
    @NotBlank
    private String scheduledDate;
    @NotBlank
    private String startTime;
    @NotBlank
    private String endTime;
    @NotNull @Min(1)
    private Integer maxCapacity;
    @Size(max = 500)
    private String requiredSkills;
    @NotNull
    private Long organizationId;

    public OpportunityRequestDto() {}
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }
    public Long getOrganizationId() { return organizationId; }
    public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }
}
