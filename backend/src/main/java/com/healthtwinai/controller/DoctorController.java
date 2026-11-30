package com.healthtwinai.controller;

import com.healthtwinai.dto.DoctorDto;
import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.entity.Doctor;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor")
@PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
@Tag(name = "Doctor Portal", description = "Authorized patient review and clinical assignment")
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorService doctorService, DoctorRepository doctorRepository) {
        this.doctorService = doctorService;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated doctor's profile")
    public ResponseEntity<DoctorDto> getDoctorProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(doctorService.getDoctorProfile(principal.getId()));
    }

    @GetMapping("/patients")
    @Operation(summary = "Get all patients authorized to the current doctor")
    public ResponseEntity<List<PatientDto>> getMyPatients(@AuthenticationPrincipal UserPrincipal principal) {
        Doctor doctor = doctorRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
        return ResponseEntity.ok(doctorService.getAuthorizedPatients(doctor.getId()));
    }

    @PostMapping("/assign/{patientId}")
    @Operation(summary = "Confirm or repair an existing patient assignment")
    public ResponseEntity<Map<String, String>> assignPatient(@PathVariable String patientId,
                                                             @AuthenticationPrincipal UserPrincipal principal) {
        Doctor doctor = doctorRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
        doctorService.verifyDoctorPatientAccess(doctor.getId(), patientId);
        doctorService.assignPatient(doctor.getId(), patientId);
        return ResponseEntity.ok(Map.of("message", "Existing patient assignment confirmed"));
    }
}
