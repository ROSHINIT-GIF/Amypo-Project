package com.example.demo.controller;

import com.example.demo.dto.OrganizationRequestDto;
import com.example.demo.dto.OrganizationResponseDto;
import com.example.demo.entity.SystemUser;
import com.example.demo.service.OrganizationService;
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
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService orgService;

    public OrganizationController(OrganizationService orgService) {
        this.orgService = orgService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR','VOLUNTEER')")
    public ResponseEntity<Page<OrganizationResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orgService.getAllOrganizations(
            PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR','VOLUNTEER')")
    public ResponseEntity<OrganizationResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orgService.getOrganizationById(id));
    }

    @GetMapping("/coordinator/{coordinatorId}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<List<OrganizationResponseDto>> getByCoordinator(@PathVariable Long coordinatorId) {
        return ResponseEntity.ok(orgService.getByCoordinatorId(coordinatorId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OrganizationResponseDto> create(
            @AuthenticationPrincipal SystemUser actor,
            @Valid @RequestBody OrganizationRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orgService.createOrganization(dto, actor));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OrganizationResponseDto> update(
            @PathVariable Long id,
            @AuthenticationPrincipal SystemUser actor,
            @Valid @RequestBody OrganizationRequestDto dto) {
        return ResponseEntity.ok(orgService.updateOrganization(id, dto, actor));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<OrganizationResponseDto> approve(@PathVariable Long id) {
        return ResponseEntity.ok(orgService.approveOrganization(id));
    }

    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<OrganizationResponseDto> suspend(@PathVariable Long id) {
        return ResponseEntity.ok(orgService.suspendOrganization(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orgService.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }
}
