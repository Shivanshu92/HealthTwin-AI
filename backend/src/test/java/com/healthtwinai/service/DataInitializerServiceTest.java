package com.healthtwinai.service;

import com.healthtwinai.entity.Doctor;
import com.healthtwinai.entity.DigitalTwin;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.entity.User;
import com.healthtwinai.repository.DigitalTwinRepository;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DataInitializerServiceTest {

    @Test
    void demoSeederIsOnlyRegisteredForDevelopmentProfiles() {
        AnnotationConfigApplicationContext productionContext = new AnnotationConfigApplicationContext();
        productionContext.getEnvironment().setActiveProfiles("prod");
        productionContext.register(DataInitializerService.class);
        productionContext.refresh();

        assertFalse(productionContext.containsBean("dataInitializerService"));
        productionContext.close();

        AnnotationConfigApplicationContext developmentContext = new AnnotationConfigApplicationContext();
        developmentContext.getEnvironment().setActiveProfiles("dev");
        registerDependencies(developmentContext);
        developmentContext.register(DataInitializerService.class);
        developmentContext.refresh();

        assertTrue(developmentContext.containsBean("dataInitializerService"));
        developmentContext.close();
    }

    @Test
    void demoSeedRejectsMissingEnvironmentCredentialsBeforeWriting() {
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        DigitalTwinRepository digitalTwinRepository = mock(DigitalTwinRepository.class);
        ObservationService observationService = mock(ObservationService.class);
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        when(userRepository.count()).thenReturn(0L);

        DataInitializerService service = new DataInitializerService(
                userRepository,
                patientRepository,
                doctorRepository,
                digitalTwinRepository,
                observationService,
                new BCryptPasswordEncoder(),
                environment,
                "",
                ""
        );

        IllegalStateException error = assertThrows(IllegalStateException.class, service::run);

        assertTrue(error.getMessage().contains("APP_DEMO_ADMIN_EMAIL"));
        assertTrue(error.getMessage().contains("APP_DEMO_PATIENT_TWO_PASSWORD"));
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(patientRepository, doctorRepository, digitalTwinRepository, observationService);
    }

    @Test
    void demoSeedCreatesCorrectRolesWithConfiguredCredentials() {
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        DigitalTwinRepository digitalTwinRepository = mock(DigitalTwinRepository.class);
        ObservationService observationService = mock(ObservationService.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");

        String runId = UUID.randomUUID().toString();
        String[] emails = {
                "admin-" + runId + "@example.invalid",
                "doctor-" + runId + "@example.invalid",
                "patient-one-" + runId + "@example.invalid",
                "patient-two-" + runId + "@example.invalid"
        };
        String[] passwords = {
                "Admin-" + runId + "-test",
                "Doctor-" + runId + "-test",
                "PatientOne-" + runId + "-test",
                "PatientTwo-" + runId + "-test"
        };
        String[] roles = {"admin", "doctor", "patient-one", "patient-two"};
        Role[] expectedRoles = {
                Role.ROLE_ADMIN,
                Role.ROLE_DOCTOR,
                Role.ROLE_PATIENT,
                Role.ROLE_PATIENT
        };
        for (int i = 0; i < roles.length; i++) {
            environment.setProperty("app.demo." + roles[i] + ".email", emails[i]);
            environment.setProperty("app.demo." + roles[i] + ".password", passwords[i]);
        }

        when(userRepository.count()).thenReturn(0L);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID().toString());
            return user;
        });
        when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> {
            Doctor doctor = invocation.getArgument(0);
            doctor.setId(UUID.randomUUID().toString());
            return doctor;
        });
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> {
            Patient patient = invocation.getArgument(0);
            patient.setId(UUID.randomUUID().toString());
            return patient;
        });
        when(digitalTwinRepository.save(any(DigitalTwin.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DataInitializerService service = new DataInitializerService(
                userRepository,
                patientRepository,
                doctorRepository,
                digitalTwinRepository,
                observationService,
                passwordEncoder,
                environment,
                "",
                ""
        );

        service.run();

        var users = org.mockito.ArgumentCaptor.forClass(User.class);
        org.mockito.Mockito.verify(userRepository, org.mockito.Mockito.times(4)).save(users.capture());
        for (User user : users.getAllValues()) {
            int accountIndex = java.util.Arrays.asList(emails).indexOf(user.getEmail());
            assertTrue(accountIndex >= 0);
            assertEquals(expectedRoles[accountIndex], user.getRole());
            assertTrue(passwordEncoder.matches(passwords[accountIndex], user.getPassword()));
        }
    }

    @Test
    void demoSeedRejectsWeakOrReusedCredentialsBeforeWriting() {
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        DigitalTwinRepository digitalTwinRepository = mock(DigitalTwinRepository.class);
        ObservationService observationService = mock(ObservationService.class);
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");

        String runId = UUID.randomUUID().toString();
        String[] roles = {"admin", "doctor", "patient-one", "patient-two"};
        for (String role : roles) {
            environment.setProperty("app.demo." + role + ".email",
                    role + "-" + runId + "@example.invalid");
            environment.setProperty("app.demo." + role + ".password",
                    "Unique-" + role + "-" + runId);
        }
        environment.setProperty("app.demo.admin.password", "short");
        when(userRepository.count()).thenReturn(0L);

        DataInitializerService service = new DataInitializerService(
                userRepository,
                patientRepository,
                doctorRepository,
                digitalTwinRepository,
                observationService,
                new BCryptPasswordEncoder(),
                environment,
                "",
                ""
        );

        IllegalStateException error = assertThrows(IllegalStateException.class, service::run);

        assertTrue(error.getMessage().contains("APP_DEMO_ADMIN_PASSWORD"));
        environment.setProperty("app.demo.admin.email", environment.getProperty("app.demo.doctor.email"));
        environment.setProperty("app.demo.admin.password", environment.getProperty("app.demo.doctor.password"));
        IllegalStateException duplicateError = assertThrows(IllegalStateException.class, service::run);
        assertTrue(duplicateError.getMessage().contains("APP_DEMO_ADMIN_EMAIL"));
        assertTrue(duplicateError.getMessage().contains("APP_DEMO_ADMIN_PASSWORD"));
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(patientRepository, doctorRepository, digitalTwinRepository, observationService);
    }

    @Test
    void existingDemoDatabaseSkipsSeedingWithoutRequiringNewCredentials() {
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        DigitalTwinRepository digitalTwinRepository = mock(DigitalTwinRepository.class);
        ObservationService observationService = mock(ObservationService.class);
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        when(userRepository.count()).thenReturn(1L);

        DataInitializerService service = new DataInitializerService(
                userRepository,
                patientRepository,
                doctorRepository,
                digitalTwinRepository,
                observationService,
                new BCryptPasswordEncoder(),
                environment,
                "",
                ""
        );

        service.run();

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(patientRepository, doctorRepository, digitalTwinRepository, observationService);
    }

    @Test
    void bootstrapCreatesOnlyHashedAdministrator() {
        UserRepository userRepository = mock(UserRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        DigitalTwinRepository digitalTwinRepository = mock(DigitalTwinRepository.class);
        ObservationService observationService = mock(ObservationService.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("admin-bootstrap");
        String bootstrapEmail = "bootstrap-" + UUID.randomUUID() + "@example.invalid";
        String bootstrapPassword = "Bootstrap-" + UUID.randomUUID() + "-test";

        when(userRepository.countByRole(Role.ROLE_ADMIN)).thenReturn(0L);
        when(userRepository.existsByEmail(bootstrapEmail)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DataInitializerService service = new DataInitializerService(
                userRepository,
                patientRepository,
                doctorRepository,
                digitalTwinRepository,
                observationService,
                passwordEncoder,
                environment,
                bootstrapEmail,
                bootstrapPassword
        );

        service.run();

        verify(userRepository).save(argThat(user ->
                user.getRole() == Role.ROLE_ADMIN
                        && user.getEmail().equals(bootstrapEmail)
                        && passwordEncoder.matches(bootstrapPassword, user.getPassword())));
        verifyNoInteractions(patientRepository, doctorRepository, digitalTwinRepository, observationService);
    }

    @Test
    void bootstrapRejectsMissingOrWeakPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.countByRole(Role.ROLE_ADMIN)).thenReturn(0L);
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("admin-bootstrap");
        DataInitializerService service = new DataInitializerService(
                userRepository,
                mock(PatientRepository.class),
                mock(DoctorRepository.class),
                mock(DigitalTwinRepository.class),
                mock(ObservationService.class),
                new BCryptPasswordEncoder(),
                environment,
                "ops@example.org",
                "short"
        );

        assertThrows(IllegalStateException.class, service::run);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void productionProfileSuppressesDemoSeedEvenWhenDevIsAlsoActive() {
        UserRepository userRepository = mock(UserRepository.class);
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod", "dev");
        DataInitializerService service = new DataInitializerService(
                userRepository,
                mock(PatientRepository.class),
                mock(DoctorRepository.class),
                mock(DigitalTwinRepository.class),
                mock(ObservationService.class),
                new BCryptPasswordEncoder(),
                environment,
                "",
                ""
        );

        service.run();

        verifyNoInteractions(userRepository);
    }

    private static void registerDependencies(AnnotationConfigApplicationContext context) {
        context.registerBean(UserRepository.class, () -> mock(UserRepository.class));
        context.registerBean(PatientRepository.class, () -> mock(PatientRepository.class));
        context.registerBean(DoctorRepository.class, () -> mock(DoctorRepository.class));
        context.registerBean(DigitalTwinRepository.class, () -> mock(DigitalTwinRepository.class));
        context.registerBean(ObservationService.class, () -> mock(ObservationService.class));
        context.registerBean(PasswordEncoder.class, () -> new BCryptPasswordEncoder());
    }
}
