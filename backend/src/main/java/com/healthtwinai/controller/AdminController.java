package com.healthtwinai.controller;

import com.healthtwinai.dto.AdminStatsDto;
import com.healthtwinai.dto.DoctorDto;
import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.dto.UserDto;
import com.healthtwinai.entity.AuditLog;
import com.healthtwinai.entity.Role;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.AdminService;
import com.healthtwinai.service.AuditService;
import com.healthtwinai.service.AuthService;
import com.healthtwinai.dto.RegisterRequest;
import com.healthtwinai.dto.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administrator Portal", description = "User management, system statistics, and audit inspection")
public class AdminController {

    private final AdminService adminService;
    private final AuditService auditService;
    private final AuthService authService;

    public AdminController(AdminService adminService, AuditService auditService, AuthService authService) {
        this.adminService = adminService;
        this.auditService = auditService;
        this.authService = authService;
    }

    @GetMapping("/users")
    @Operation(summary = "List all registered accounts in the system")
    public ResponseEntity<List<UserDto>> listUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/patients")
    @Operation(summary = "List all registered patient records")
    public ResponseEntity<List<PatientDto>> listPatients() {
        return ResponseEntity.ok(adminService.getAllPatients());
    }

    @GetMapping("/doctors")
    @Operation(summary = "List all registered doctor profiles")
    public ResponseEntity<List<DoctorDto>> listDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Activate or deactivate a user account")
    public ResponseEntity<UserDto> toggleUserStatus(@PathVariable String userId,
                                                    @RequestParam boolean enabled,
                                                    @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(adminService.toggleUserStatus(userId, enabled, principal.getId()));
    }

    @PatchMapping("/users/{userId}/role")
    @Operation(summary = "Assign or update a user's role (Admin only)")
    public ResponseEntity<UserDto> updateUserRole(@PathVariable String userId,
                                                  @RequestParam Role role,
                                                  @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(adminService.updateUserRole(userId, role, principal.getId()));
    }

    @PostMapping("/assign")
    @Operation(summary = "Assign a patient to a doctor")
    public ResponseEntity<Map<String, String>> assignPatientToDoctor(@RequestParam String doctorId,
                                                                     @RequestParam String patientId,
                                                                     @AuthenticationPrincipal UserPrincipal principal) {
        adminService.assignPatientToDoctor(doctorId, patientId, principal.getId());
        return ResponseEntity.ok(Map.of("message", "Patient successfully assigned to doctor by administrator"));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get system-wide health and usage statistics")
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(adminService.getSystemStats());
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Retrieve recent security and administrative audit logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditService.getRecentLogs());
    }

    @PostMapping("/doctors/register")
    @Operation(summary = "Provision a new doctor account (Admin only)")
    public ResponseEntity<AuthResponse> registerDoctor(@RequestBody @jakarta.validation.Valid RegisterRequest request) {
        return ResponseEntity.ok(authService.registerDoctorByAdmin(request));
    }
}
