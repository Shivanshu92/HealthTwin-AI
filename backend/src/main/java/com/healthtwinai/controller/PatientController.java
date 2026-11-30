package com.healthtwinai.controller;

import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/patients")
@Tag(name = "Patients", description = "Patient demographic and profile management")
public class PatientController {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;

    public PatientController(PatientRepository patientRepository,
                             DoctorRepository doctorRepository,
                             DoctorService doctorService) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.doctorService = doctorService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get current authenticated patient's profile")
    public ResponseEntity<PatientDto> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getId()));
        return ResponseEntity.ok(doctorService.toPatientDto(patient));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update current patient's profile information")
    public ResponseEntity<PatientDto> updateMyProfile(@AuthenticationPrincipal UserPrincipal principal,
                                                      @jakarta.validation.Valid @RequestBody PatientDto updateDto) {
        Patient patient = patientRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getId()));

        if (updateDto.getFullName() != null) patient.setFullName(updateDto.getFullName());
        if (updateDto.getDateOfBirth() != null) patient.setDateOfBirth(updateDto.getDateOfBirth());
        if (updateDto.getAge() != null) patient.setAge(updateDto.getAge());
        if (updateDto.getGender() != null) patient.setGender(updateDto.getGender());
        if (updateDto.getBloodGroup() != null) patient.setBloodGroup(updateDto.getBloodGroup());
        if (updateDto.getPhoneNumber() != null) patient.setPhoneNumber(updateDto.getPhoneNumber());
        if (updateDto.getEmergencyContact() != null) patient.setEmergencyContact(updateDto.getEmergencyContact());
        if (updateDto.getMedicalHistory() != null) patient.setMedicalHistory(updateDto.getMedicalHistory());
        if (updateDto.getAllergies() != null) patient.setAllergies(updateDto.getAllergies());
        patient.setUpdatedAt(Instant.now());

        Patient saved = patientRepository.save(patient);
        return ResponseEntity.ok(doctorService.toPatientDto(saved));
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get patient profile by ID (authorized access only)")
    public ResponseEntity<PatientDto> getPatientById(@PathVariable String patientId,
                                                     @AuthenticationPrincipal UserPrincipal principal) {
        verifyAccess(principal, patientId);
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));
        return ResponseEntity.ok(doctorService.toPatientDto(patient));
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
                throw new UnauthorizedAccessException("Patients can only access their own records");
            }
        } else if (principal.getRole() == Role.ROLE_DOCTOR) {
            var doc = doctorRepository.findByUserId(principal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
            doctorService.verifyDoctorPatientAccess(doc.getId(), patientId);
        }
        else {
            throw new UnauthorizedAccessException("Role is not authorized to access patient records");
        }
    }
}
