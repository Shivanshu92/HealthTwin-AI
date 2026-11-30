package com.healthtwinai.controller;

import com.healthtwinai.dto.DigitalTwinDto;
import com.healthtwinai.entity.DigitalTwin;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DigitalTwinService;
import com.healthtwinai.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/digital-twins")
@Tag(name = "Digital Twin", description = "Patient physiological digital twin state and history")
public class DigitalTwinController {

    private final DigitalTwinService digitalTwinService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public DigitalTwinController(DigitalTwinService digitalTwinService,
                                 PatientRepository patientRepository,
                                 DoctorRepository doctorRepository,
                                 DoctorService doctorService) {
        this.digitalTwinService = digitalTwinService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get digital twin of the currently authenticated patient")
    public ResponseEntity<DigitalTwinDto> getMyDigitalTwin(@AuthenticationPrincipal UserPrincipal principal) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getId()));

        DigitalTwin twin = digitalTwinService.getOrCreateTwin(patient.getId());
        return ResponseEntity.ok(digitalTwinService.toDto(twin));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update lifestyle info, existing conditions, or lab parameters on my digital twin")
    public ResponseEntity<DigitalTwinDto> updateMyDigitalTwin(@AuthenticationPrincipal UserPrincipal principal,
                                                              @jakarta.validation.Valid @RequestBody DigitalTwinDto updateDto) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getId()));

        DigitalTwin updated = digitalTwinService.updateTwinMetadata(patient.getId(), updateDto);
        return ResponseEntity.ok(digitalTwinService.toDto(updated));
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get digital twin of a specific patient (authorized doctors and admin)")
    public ResponseEntity<DigitalTwinDto> getDigitalTwinByPatientId(@PathVariable String patientId,
                                                                   @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        DigitalTwin twin = digitalTwinService.getOrCreateTwin(patientId);
        return ResponseEntity.ok(digitalTwinService.toDto(twin));
    }

    @PutMapping("/{patientId}")
    @Operation(summary = "Update digital twin metadata for an authorized patient")
    public ResponseEntity<DigitalTwinDto> updateDigitalTwinByPatientId(@PathVariable String patientId,
                                                                      @jakarta.validation.Valid @RequestBody DigitalTwinDto updateDto,
                                                                      @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        DigitalTwin updated = digitalTwinService.updateTwinMetadata(patientId, updateDto);
        return ResponseEntity.ok(digitalTwinService.toDto(updated));
    }

    private void verifyAccess(UserPrincipal principal, String patientId) {
        if (principal.getRole() == Role.ROLE_ADMIN) {
            if (!patientRepository.existsById(patientId)) {
                throw new ResourceNotFoundException("Patient not found: " + patientId);
            }
            return;
        }

        if (principal.getRole() == Role.ROLE_PATIENT) {
            Patient p = patientRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (!p.getId().equals(patientId)) {
                throw new UnauthorizedAccessException("Patients can only access their own digital twin");
            }
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), patientId);
        }
        else {
            throw new UnauthorizedAccessException("Role is not authorized to access digital twins");
        }
    }
}
