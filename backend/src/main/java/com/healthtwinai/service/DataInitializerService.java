package com.healthtwinai.service;

import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.entity.*;
import com.healthtwinai.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Profile({"dev", "demo", "admin-bootstrap"})
public class DataInitializerService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializerService.class);

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DigitalTwinRepository digitalTwinRepository;
    private final ObservationService observationService;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;
    private final String bootstrapAdminEmail;
    private final String bootstrapAdminPassword;

    private record DemoAccountCredentials(
            String email,
            String password,
            String emailVariable,
            String passwordVariable
    ) {}

    private record DemoSeedCredentials(
            DemoAccountCredentials admin,
            DemoAccountCredentials doctor,
            DemoAccountCredentials patientOne,
            DemoAccountCredentials patientTwo
    ) {}

    public DataInitializerService(UserRepository userRepository,
                                  PatientRepository patientRepository,
                                  DoctorRepository doctorRepository,
                                  DigitalTwinRepository digitalTwinRepository,
                                  ObservationService observationService,
                                  PasswordEncoder passwordEncoder,
                                  Environment environment,
                                  @Value("${app.bootstrap.admin.email:}") String bootstrapAdminEmail,
                                  @Value("${app.bootstrap.admin.password:}") String bootstrapAdminPassword) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.digitalTwinRepository = digitalTwinRepository;
        this.observationService = observationService;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
        this.bootstrapAdminEmail = bootstrapAdminEmail;
        this.bootstrapAdminPassword = bootstrapAdminPassword;
    }

    @Override
    public void run(String... args) {
        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            log.info("Production profile active; administrator bootstrap and demo data seeding are disabled.");
            return;
        }

        if (environment.acceptsProfiles(Profiles.of("admin-bootstrap"))) {
            bootstrapAdministrator();
            return;
        }

        if (userRepository.count() > 0) {
            log.info("Database already populated. Skipping demo data initialization.");
            return;
        }

        DemoSeedCredentials demoCredentials = loadDemoSeedCredentials();

        log.info("Initializing HealthTwin AI default demonstration accounts...");

        // 1. Create Administrator
        User adminUser = new User(demoCredentials.admin().email(), passwordEncoder.encode(demoCredentials.admin().password()), "System Administrator", Role.ROLE_ADMIN);
        userRepository.save(adminUser);
        log.info("Created Admin Account: {}", adminUser.getEmail());

        // 2. Create Doctor
        User doctorUser = new User(demoCredentials.doctor().email(), passwordEncoder.encode(demoCredentials.doctor().password()), "Dr. Ananya Sharma, MD", Role.ROLE_DOCTOR);
        doctorUser = userRepository.save(doctorUser);

        Doctor doctor = new Doctor();
        doctor.setUserId(doctorUser.getId());
        doctor.setFullName(doctorUser.getFullName());
        doctor.setEmail(doctorUser.getEmail());
        doctor.setSpecialization("Cardiology & Internal Medicine");
        doctor.setLicenseNumber("MED-IND-2024-8891");
        doctor.setHospitalAffiliation("Apex Healthcare & Digital Health Research Center");
        doctor = doctorRepository.save(doctor);
        log.info("Created Doctor Account: {}", doctorUser.getEmail());

        // 3. Create Patient 1: Rahul Verma
        User patient1User = new User(demoCredentials.patientOne().email(), passwordEncoder.encode(demoCredentials.patientOne().password()), "Rahul Verma", Role.ROLE_PATIENT);
        patient1User = userRepository.save(patient1User);

        Patient patient1 = new Patient();
        patient1.setUserId(patient1User.getId());
        patient1.setFullName(patient1User.getFullName());
        patient1.setEmail(patient1User.getEmail());
        patient1.setAge(48);
        patient1.setGender("MALE");
        patient1.setDateOfBirth("1978-04-12");
        patient1.setBloodGroup("B+");
        patient1.setPhoneNumber("+91 98765 43210");
        patient1.setEmergencyContact("+91 98765 43211 (Spouse)");
        patient1.setMedicalHistory(List.of("Mild Hypertension (diagnosed 2022)", "Sedentary lifestyle"));
        patient1.setAllergies(List.of("Penicillin"));
        patient1.getAssignedDoctorIds().add(doctor.getId());
        patient1 = patientRepository.save(patient1);

        doctor.getAssignedPatientIds().add(patient1.getId());
        doctorRepository.save(doctor);

        // Pre-seed Digital Twin for Rahul Verma
        DigitalTwin twin1 = new DigitalTwin(patient1.getId());
        twin1.setAge(patient1.getAge());
        twin1.setGender(patient1.getGender());
        twin1.setHeight(174.0);
        twin1.setWeight(78.5);
        twin1.setExistingConditions(List.of("Mild Hypertension", "Prediabetes Monitoring"));
        twin1.setLifestyleInfo(java.util.Map.of(
                "activityLevel", "Light (2-3 walks/week)",
                "dietPattern", "Balanced / Low Sodium",
                "smokingStatus", "Non-smoker",
                "sleepHours", "7 hrs/night"
        ));
        twin1.setLabParameters(java.util.Map.of("HbA1c", 6.1, "TotalCholesterol", 205.0));
        twin1.updateBmi();
        digitalTwinRepository.save(twin1);

        // Seed 3 historical observations over recent days
        Instant now = Instant.now();

        ObservationRequestDto obs1 = new ObservationRequestDto();
        obs1.setRecordedAt(now.minus(3, ChronoUnit.DAYS));
        obs1.setSystolicBp(138);
        obs1.setDiastolicBp(88);
        obs1.setHeartRate(76);
        obs1.setBloodGlucose(126.0);
        obs1.setOxygenSaturation(98.0);
        obs1.setBodyTemperature(36.8);
        obs1.setHeight(174.0);
        obs1.setWeight(79.0);
        obs1.setNotes("Baseline morning checkup");
        observationService.createObservation(patient1.getId(), obs1);

        ObservationRequestDto obs2 = new ObservationRequestDto();
        obs2.setRecordedAt(now.minus(1, ChronoUnit.DAYS));
        obs2.setSystolicBp(142);
        obs2.setDiastolicBp(92);
        obs2.setHeartRate(82);
        obs2.setBloodGlucose(145.0);
        obs2.setOxygenSaturation(97.0);
        obs2.setBodyTemperature(37.1);
        obs2.setHeight(174.0);
        obs2.setWeight(78.5);
        obs2.setSymptoms(List.of("Mild headache", "Fatigue"));
        obs2.setNotes("Post-work reading; mild headache reported");
        observationService.createObservation(patient1.getId(), obs2);

        // 4. Create Patient 2: Priya Nair
        User patient2User = new User(demoCredentials.patientTwo().email(), passwordEncoder.encode(demoCredentials.patientTwo().password()), "Priya Nair", Role.ROLE_PATIENT);
        patient2User = userRepository.save(patient2User);

        Patient patient2 = new Patient();
        patient2.setUserId(patient2User.getId());
        patient2.setFullName(patient2User.getFullName());
        patient2.setEmail(patient2User.getEmail());
        patient2.setAge(52);
        patient2.setGender("FEMALE");
        patient2.setDateOfBirth("1974-09-24");
        patient2.setBloodGroup("O+");
        patient2.setPhoneNumber("+91 98123 45678");
        patient2.setEmergencyContact("+91 98123 45679");
        patient2.setMedicalHistory(List.of("Borderline elevated fasting glucose"));
        patient2.getAssignedDoctorIds().add(doctor.getId());
        patient2 = patientRepository.save(patient2);

        doctor.getAssignedPatientIds().add(patient2.getId());
        doctorRepository.save(doctor);

        DigitalTwin twin2 = new DigitalTwin(patient2.getId());
        twin2.setAge(patient2.getAge());
        twin2.setGender(patient2.getGender());
        twin2.setHeight(162.0);
        twin2.setWeight(65.0);
        twin2.updateBmi();
        digitalTwinRepository.save(twin2);

        ObservationRequestDto obsPriya = new ObservationRequestDto();
        obsPriya.setRecordedAt(now.minus(1, ChronoUnit.DAYS));
        obsPriya.setSystolicBp(120);
        obsPriya.setDiastolicBp(80);
        obsPriya.setHeartRate(72);
        obsPriya.setBloodGlucose(110.0);
        obsPriya.setOxygenSaturation(99.0);
        obsPriya.setBodyTemperature(36.6);
        obsPriya.setHeight(162.0);
        obsPriya.setWeight(65.0);
        obsPriya.setNotes("Normal routine checkup");
        observationService.createObservation(patient2.getId(), obsPriya);

        log.info("Default demonstration accounts successfully initialized.");
    }

    private DemoSeedCredentials loadDemoSeedCredentials() {
        List<String> missingVariables = new ArrayList<>();
        DemoSeedCredentials credentials = new DemoSeedCredentials(
                readDemoAccount("app.demo.admin.email", "app.demo.admin.password",
                        "APP_DEMO_ADMIN_EMAIL", "APP_DEMO_ADMIN_PASSWORD", missingVariables),
                readDemoAccount("app.demo.doctor.email", "app.demo.doctor.password",
                        "APP_DEMO_DOCTOR_EMAIL", "APP_DEMO_DOCTOR_PASSWORD", missingVariables),
                readDemoAccount("app.demo.patient-one.email", "app.demo.patient-one.password",
                        "APP_DEMO_PATIENT_ONE_EMAIL", "APP_DEMO_PATIENT_ONE_PASSWORD", missingVariables),
                readDemoAccount("app.demo.patient-two.email", "app.demo.patient-two.password",
                        "APP_DEMO_PATIENT_TWO_EMAIL", "APP_DEMO_PATIENT_TWO_PASSWORD", missingVariables)
        );

        if (!missingVariables.isEmpty()) {
            throw new IllegalStateException(
                    "Demo seeding requires environment variables: " + String.join(", ", missingVariables));
        }

        Map<String, String> emailOwners = new HashMap<>();
        Map<String, String> passwordOwners = new HashMap<>();
        Set<String> invalidVariables = new LinkedHashSet<>();
        for (DemoAccountCredentials account : List.of(
                credentials.admin(), credentials.doctor(), credentials.patientOne(), credentials.patientTwo())) {
            String normalizedEmail = account.email().toLowerCase(Locale.ROOT);
            String previousEmailOwner = emailOwners.putIfAbsent(normalizedEmail, account.emailVariable());
            if (previousEmailOwner != null) {
                invalidVariables.add(previousEmailOwner);
                invalidVariables.add(account.emailVariable());
            }

            if (account.password().length() < 16) {
                invalidVariables.add(account.passwordVariable());
            }
            String previousPasswordOwner = passwordOwners.putIfAbsent(account.password(), account.passwordVariable());
            if (previousPasswordOwner != null) {
                invalidVariables.add(previousPasswordOwner);
                invalidVariables.add(account.passwordVariable());
            }
        }

        if (!invalidVariables.isEmpty()) {
            throw new IllegalStateException(
                    "Demo account emails and passwords must be unique, and passwords must be at least 16 characters: "
                            + String.join(", ", invalidVariables));
        }

        return credentials;
    }

    private DemoAccountCredentials readDemoAccount(
            String emailProperty,
            String passwordProperty,
            String emailVariable,
            String passwordVariable,
            List<String> missingVariables
    ) {
        String email = environment.getProperty(emailProperty);
        String password = environment.getProperty(passwordProperty);
        if (!StringUtils.hasText(email)) {
            missingVariables.add(emailVariable);
        }
        if (!StringUtils.hasText(password)) {
            missingVariables.add(passwordVariable);
        }
        return new DemoAccountCredentials(email, password, emailVariable, passwordVariable);
    }

    private void bootstrapAdministrator() {
        if (userRepository.countByRole(Role.ROLE_ADMIN) > 0) {
            log.info("Administrator already exists; one-time bootstrap skipped.");
            return;
        }

        if (!StringUtils.hasText(bootstrapAdminEmail)
                || !StringUtils.hasText(bootstrapAdminPassword)
                || bootstrapAdminPassword.length() < 16) {
            throw new IllegalStateException(
                    "One-time admin bootstrap requires APP_ADMIN_BOOTSTRAP_EMAIL and an APP_ADMIN_BOOTSTRAP_PASSWORD of at least 16 characters");
        }

        if (userRepository.existsByEmail(bootstrapAdminEmail)) {
            throw new IllegalStateException("The bootstrap email is already registered to a non-administrator account");
        }

        User adminUser = new User(
                bootstrapAdminEmail,
                passwordEncoder.encode(bootstrapAdminPassword),
                "System Administrator",
                Role.ROLE_ADMIN
        );
        userRepository.save(adminUser);
        log.info("One-time administrator bootstrap completed for {}", bootstrapAdminEmail);
    }
}
