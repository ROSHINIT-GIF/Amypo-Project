package com.example.demo.controller;

import com.example.demo.dto.ImpactReportRequestDto;
import com.example.demo.dto.ImpactReportResponseDto;
import com.example.demo.dto.ImpactSummaryDto;
import com.example.demo.entity.SystemUser;
import com.example.demo.service.ImpactReportService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/impact-reports")
public class ImpactReportController {

    private final ImpactReportService reportService;

    public ImpactReportController(ImpactReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<Page<ImpactReportResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reportService.getAllReports(
            PageRequest.of(page, size, Sort.by("submittedAt").descending())));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<Page<ImpactReportResponseDto>> getMy(
            @AuthenticationPrincipal SystemUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reportService.getReportsByVolunteer(user.getId(), PageRequest.of(page, size)));
    }

    @GetMapping("/organization/{orgId}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<List<ImpactReportResponseDto>> getByOrganization(@PathVariable Long orgId) {
        return ResponseEntity.ok(reportService.getReportsByOrganization(orgId));
    }

    @PostMapping
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<ImpactReportResponseDto> submit(
            @AuthenticationPrincipal SystemUser user,
            @Valid @RequestBody ImpactReportRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.submitReport(user.getId(), dto));
    }

    @GetMapping("/volunteer/{volunteerId}/summary")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','VOLUNTEER')")
    public ResponseEntity<ImpactSummaryDto> getVolunteerSummary(@PathVariable Long volunteerId) {
        return ResponseEntity.ok(reportService.getVolunteerImpactSummary(volunteerId));
    }

    @GetMapping("/organization/{orgId}/summary")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<ImpactSummaryDto> getOrganizationSummary(@PathVariable Long orgId) {
        return ResponseEntity.ok(reportService.getOrganizationImpactSummary(orgId));
    }
}
