package com.healthtwinai.service;

import com.healthtwinai.dto.AuthRequest;
import com.healthtwinai.dto.AuthResponse;
import com.healthtwinai.dto.RegisterRequest;
import com.healthtwinai.entity.*;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.exception.ResourceNotFoundException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.repository.UserRepository;
import com.healthtwinai.security.JwtTokenProvider;
import com.healthtwinai.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DigitalTwinService digitalTwinService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PatientRepository patientRepository,
                       DoctorRepository doctorRepository,
                       DigitalTwinService digitalTwinService,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.digitalTwinService = digitalTwinService;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
    }

    public AuthResponse authenticate(AuthRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        request.setEmail(normalizedEmail);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isEnabled()) {
            throw new UnauthorizedAccessException("Account has been deactivated. Please contact administrator.");
        }

        String token = tokenProvider.generateToken(principal);

        String patientId = null;
        String doctorId = null;

        if (user.getRole() == Role.ROLE_PATIENT) {
            Optional<Patient> p = patientRepository.findByUserId(user.getId());
            if (p.isPresent()) patientId = p.get().getId();
        } else if (user.getRole() == Role.ROLE_DOCTOR) {
            Optional<Doctor> d = doctorRepository.findByUserId(user.getId());
            if (d.isPresent()) doctorId = d.get().getId();
        }

        auditService.log(user.getId(), user.getEmail(), user.getRole().name(), "USER_LOGIN", "User", user.getId(), "User logged in successfully", null);

        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole(), patientId, doctorId);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == null) {
            throw new BadRequestException("Role is required");
        }
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        request.setEmail(normalizedEmail);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered: " + normalizedEmail);
        }

        if (request.getRole() == Role.ROLE_ADMIN) {
            throw new BadRequestException("Administrator accounts cannot be self-registered");
        }
        if (request.getRole() == Role.ROLE_DOCTOR) {
            throw new BadRequestException("Doctor accounts must be provisioned by an administrator");
        }

        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getFullName(),
                request.getRole()
        );
        user = userRepository.save(user);

        String patientId = null;
        String doctorId = null;

        if (request.getRole() == Role.ROLE_PATIENT) {
            Patient patient = new Patient();
            patient.setUserId(user.getId());
            patient.setFullName(user.getFullName());
            patient.setEmail(user.getEmail());
            patient.setAge(request.getAge());
            patient.setGender(request.getGender());
            patient.setDateOfBirth(request.getDateOfBirth());
            patient.setBloodGroup(request.getBloodGroup());
            patient.setPhoneNumber(request.getPhoneNumber());
            patient.setEmergencyContact(request.getEmergencyContact());
            patient.setCreatedAt(Instant.now());
            patient.setUpdatedAt(Instant.now());

            Patient savedPatient = patientRepository.save(patient);
            patientId = savedPatient.getId();

            // Initialize digital twin
            digitalTwinService.getOrCreateTwin(patientId);

            auditService.log(user.getId(), user.getEmail(), user.getRole().name(), "PATIENT_REGISTER", "Patient", patientId, "New patient registered and digital twin initialized", null);
        } else if (request.getRole() == Role.ROLE_DOCTOR) {
            Doctor doctor = new Doctor();
            doctor.setUserId(user.getId());
            doctor.setFullName(user.getFullName());
            doctor.setEmail(user.getEmail());
            doctor.setSpecialization(request.getSpecialization());
            doctor.setLicenseNumber(request.getLicenseNumber());
            doctor.setHospitalAffiliation(request.getHospitalAffiliation());
            doctor.setCreatedAt(Instant.now());
            doctor.setUpdatedAt(Instant.now());

            Doctor savedDoctor = doctorRepository.save(doctor);
            doctorId = savedDoctor.getId();

            auditService.log(user.getId(), user.getEmail(), user.getRole().name(), "DOCTOR_REGISTER", "Doctor", doctorId, "New doctor registered", null);
        }

        UserPrincipal principal = UserPrincipal.create(user);
        String token = tokenProvider.generateToken(principal);

        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole(), patientId, doctorId);
    }

    @Transactional
    public AuthResponse registerDoctorByAdmin(RegisterRequest request) {
        if (request.getRole() != Role.ROLE_DOCTOR) {
            throw new BadRequestException("This endpoint can only provision doctor accounts");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        request.setEmail(normalizedEmail);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered: " + normalizedEmail);
        }

        User user = new User(
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                request.getFullName().trim(),
                Role.ROLE_DOCTOR
        );
        user = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUserId(user.getId());
        doctor.setFullName(user.getFullName());
        doctor.setEmail(user.getEmail());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setHospitalAffiliation(request.getHospitalAffiliation());
        doctor.setCreatedAt(Instant.now());
        doctor.setUpdatedAt(Instant.now());
        Doctor savedDoctor = doctorRepository.save(doctor);

        auditService.log(user.getId(), user.getEmail(), "ROLE_DOCTOR",
                "ADMIN_PROVISION_DOCTOR", "Doctor", savedDoctor.getId(),
                "Doctor account provisioned by administrator", null);

        UserPrincipal principal = UserPrincipal.create(user);
        String token = tokenProvider.generateToken(principal);
        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(),
                user.getRole(), null, savedDoctor.getId());
    }
}
