package com.example.demo.dto;

import jakarta.validation.constraints.*;

public class OrganizationRequestDto {
    @NotBlank @Size(max = 150)
    private String name;
    @NotBlank
    private String mission;
    @NotBlank @Size(max = 255)
    private String address;
    @NotBlank
    private String contactEmail;
    @Size(max = 20)
    private String contactPhone;
    @Min(1000) @Max(2100)
    private Integer foundedYear;
    private Long coordinatorId;

    public OrganizationRequestDto() {}
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMission() { return mission; }
    public void setMission(String mission) { this.mission = mission; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public Integer getFoundedYear() { return foundedYear; }
    public void setFoundedYear(Integer foundedYear) { this.foundedYear = foundedYear; }
    public Long getCoordinatorId() { return coordinatorId; }
    public void setCoordinatorId(Long coordinatorId) { this.coordinatorId = coordinatorId; }
}
