package com.example.demo.controller;

import com.example.demo.dto.EnrollmentRequestDto;
import com.example.demo.dto.EnrollmentResponseDto;
import com.example.demo.entity.SystemUser;
import com.example.demo.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<Page<EnrollmentResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments(PageRequest.of(page, size)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<Page<EnrollmentResponseDto>> getMy(
            @AuthenticationPrincipal SystemUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByVolunteer(user.getId(), PageRequest.of(page, size)));
    }

    @GetMapping("/organization/{orgId}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<Page<EnrollmentResponseDto>> getByOrganization(
            @PathVariable Long orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByOrganization(orgId, PageRequest.of(page, size)));
    }

    @PostMapping("/enroll")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<EnrollmentResponseDto> enroll(
            @AuthenticationPrincipal SystemUser user,
            @Valid @RequestBody EnrollmentRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enrollVolunteer(user.getId(), dto));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<EnrollmentResponseDto> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal SystemUser actor) {
        return ResponseEntity.ok(enrollmentService.approveEnrollment(id, actor));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<EnrollmentResponseDto> reject(
            @PathVariable Long id,
            @AuthenticationPrincipal SystemUser actor) {
        return ResponseEntity.ok(enrollmentService.rejectEnrollment(id, actor));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<EnrollmentResponseDto> complete(
            @PathVariable Long id,
            @RequestParam Double hours,
            @AuthenticationPrincipal SystemUser actor) {
        return ResponseEntity.ok(enrollmentService.completeEnrollment(id, hours, actor));
    }

    @PatchMapping("/{id}/check-in")
    @PreAuthorize("hasAnyRole('VOLUNTEER','ORGANIZATION_COORDINATOR','PLATFORM_ADMIN')")
    public ResponseEntity<EnrollmentResponseDto> checkIn(
            @PathVariable Long id,
            @AuthenticationPrincipal SystemUser actor) {
        return ResponseEntity.ok(enrollmentService.checkIn(id, actor));
    }
}
