package com.example.demo.controller;

import com.example.demo.dto.OpportunityRequestDto;
import com.example.demo.dto.OpportunityResponseDto;
import com.example.demo.entity.SystemUser;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.repository.SystemUserRepository;
import com.example.demo.service.OpportunityService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;
    private final SystemUserRepository userRepository;

    public OpportunityController(OpportunityService opportunityService, SystemUserRepository userRepository) {
        this.opportunityService = opportunityService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Page<OpportunityResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(opportunityService.getAllOpportunities(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OpportunityResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(opportunityService.getOpportunityById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OpportunityResponseDto> create(
            @AuthenticationPrincipal Object principal,
            @Valid @RequestBody OpportunityRequestDto dto) {
        SystemUser actor = getAttachedUser(principal);
        if (actor == null) throw new BusinessValidationException("Authentication required to create opportunities.");
        return ResponseEntity.status(HttpStatus.CREATED).body(opportunityService.createOpportunity(dto, actor));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OpportunityResponseDto> update(
            @PathVariable Long id,
            @AuthenticationPrincipal Object principal,
            @Valid @RequestBody OpportunityRequestDto dto) {
        return ResponseEntity.ok(opportunityService.updateOpportunity(id, dto, getAttachedUser(principal)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal Object principal) {
        opportunityService.deleteOpportunity(id, getAttachedUser(principal));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OpportunityResponseDto> publish(@PathVariable Long id, @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(opportunityService.publishOpportunity(id, getAttachedUser(principal)));
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OpportunityResponseDto> close(@PathVariable Long id, @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(opportunityService.closeOpportunity(id, getAttachedUser(principal)));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','ORGANIZATION_COORDINATOR')")
    public ResponseEntity<OpportunityResponseDto> complete(@PathVariable Long id, @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(opportunityService.completeOpportunity(id, getAttachedUser(principal)));
    }

    private SystemUser getAttachedUser(Object principal) {
        if (principal instanceof SystemUser user)
            return userRepository.findById(user.getId()).orElse(null);
        return null;
    }
}
