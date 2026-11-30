package com.healthtwinai.service;

import com.healthtwinai.dto.AdminStatsDto;
import com.healthtwinai.dto.DoctorDto;
import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.dto.UserDto;
import com.healthtwinai.entity.AlertStatus;
import com.healthtwinai.entity.Doctor;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.entity.User;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.repository.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DigitalTwinRepository digitalTwinRepository;
    private final HealthObservationRepository observationRepository;
    private final PredictionRecordRepository predictionRecordRepository;
    private final AlertRepository alertRepository;
    private final AuditService auditService;
    private final DoctorService doctorService;

    public AdminService(UserRepository userRepository,
                        PatientRepository patientRepository,
                        DoctorRepository doctorRepository,
                        DigitalTwinRepository digitalTwinRepository,
                        HealthObservationRepository observationRepository,
                        PredictionRecordRepository predictionRecordRepository,
                        AlertRepository alertRepository,
                        AuditService auditService,
                        DoctorService doctorService) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.digitalTwinRepository = digitalTwinRepository;
        this.observationRepository = observationRepository;
        this.predictionRecordRepository = predictionRecordRepository;
        this.alertRepository = alertRepository;
        this.auditService = auditService;
        this.doctorService = doctorService;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getEmail(), u.getFullName(), u.getRole(), u.isEnabled(), u.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(doctorService::toPatientDto)
                .collect(Collectors.toList());
    }

    public List<DoctorDto> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(doctorService::toDoctorDto)
                .collect(Collectors.toList());
    }

    public UserDto toggleUserStatus(String userId, boolean enabled, String adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.getId().equals(adminId) && !enabled) {
            throw new BadRequestException("Administrator cannot deactivate their own active account");
        }

        user.setEnabled(enabled);
        user.setUpdatedAt(Instant.now());
        User saved = userRepository.save(user);

        auditService.log(adminId, null, "ROLE_ADMIN", "TOGGLE_USER_STATUS", "User", userId, "Set enabled=" + enabled, null);

        return new UserDto(saved.getId(), saved.getEmail(), saved.getFullName(), saved.getRole(), saved.isEnabled(), saved.getCreatedAt());
    }

    public UserDto updateUserRole(String userId, Role newRole, String adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.getId().equals(adminId) && newRole != Role.ROLE_ADMIN) {
            throw new BadRequestException("Administrator cannot remove their own ADMIN role");
        }

        Role previousRole = user.getRole();
        if (newRole == Role.ROLE_DOCTOR && doctorRepository.findByUserId(userId).isEmpty()) {
            Doctor doctor = new Doctor();
            doctor.setUserId(userId);
            doctor.setFullName(user.getFullName());
            doctor.setEmail(user.getEmail());
            doctor.setCreatedAt(Instant.now());
            doctor.setUpdatedAt(Instant.now());
            doctorRepository.save(doctor);
        } else if (newRole == Role.ROLE_PATIENT && patientRepository.findByUserId(userId).isEmpty()) {
            Patient patient = new Patient();
            patient.setUserId(userId);
            patient.setFullName(user.getFullName());
            patient.setEmail(user.getEmail());
            patient.setCreatedAt(Instant.now());
            patient.setUpdatedAt(Instant.now());
            patientRepository.save(patient);
        }
        user.setRole(newRole);
        user.setUpdatedAt(Instant.now());
        User saved = userRepository.save(user);

        auditService.log(adminId, null, "ROLE_ADMIN", "UPDATE_USER_ROLE", "User", userId,
                "Role modified from " + previousRole + " to " + newRole, null);

        return new UserDto(saved.getId(), saved.getEmail(), saved.getFullName(), saved.getRole(), saved.isEnabled(), saved.getCreatedAt());
    }

    public void assignPatientToDoctor(String doctorId, String patientId, String adminId) {
        doctorService.assignPatient(doctorId, patientId);
        auditService.log(adminId, null, "ROLE_ADMIN", "ADMIN_ASSIGN_PATIENT", "Doctor-Patient", doctorId + "-" + patientId, "Admin assigned patient to doctor", null);
    }

    public AdminStatsDto getSystemStats() {
        AdminStatsDto stats = new AdminStatsDto();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalPatients(patientRepository.count());
        stats.setTotalDoctors(doctorRepository.count());
        stats.setTotalDigitalTwins(digitalTwinRepository.count());
        stats.setTotalObservations(observationRepository.count());
        stats.setTotalPredictions(predictionRecordRepository.count());
        stats.setTotalAlerts(alertRepository.count());
        stats.setPendingAlerts(alertRepository.countByStatus(AlertStatus.PENDING));

        Map<String, Long> roleMap = new HashMap<>();
        roleMap.put("PATIENTS", userRepository.countByRole(Role.ROLE_PATIENT));
        roleMap.put("DOCTORS", userRepository.countByRole(Role.ROLE_DOCTOR));
        roleMap.put("ADMINS", userRepository.countByRole(Role.ROLE_ADMIN));
        stats.setUserCountByRole(roleMap);

        return stats;
    }
}
