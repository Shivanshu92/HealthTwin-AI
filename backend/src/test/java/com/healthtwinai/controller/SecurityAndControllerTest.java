package com.healthtwinai.controller;

import com.healthtwinai.config.CorsConfig;
import com.healthtwinai.config.SecurityConfig;
import com.healthtwinai.dto.AlertReviewRequestDto;
import com.healthtwinai.dto.AdminStatsDto;
import com.healthtwinai.dto.AuthRequest;
import com.healthtwinai.dto.DoctorDto;
import com.healthtwinai.dto.PatientDto;
import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.dto.ObservationResponseDto;
import com.healthtwinai.entity.Doctor;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.entity.Role;
import com.healthtwinai.entity.User;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.CustomUserDetailsService;
import com.healthtwinai.security.JwtAuthenticationFilter;
import com.healthtwinai.security.JwtTokenProvider;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.AdminService;
import com.healthtwinai.service.AuthService;
import com.healthtwinai.service.AuditService;
import com.healthtwinai.service.DigitalTwinService;
import com.healthtwinai.service.DoctorService;
import com.healthtwinai.service.ObservationService;
import com.healthtwinai.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.dao.DataAccessResourceFailureException;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for security boundary enforcement and admin/patient endpoints.
 * Uses a hand-rolled UserDetailsService stub to avoid Mockito byte-buddy
 * incompatibilities with JDK 25.
 */
@WebMvcTest(controllers = {
        AdminController.class, PatientController.class, DoctorController.class, AuthController.class,
        DigitalTwinController.class, ObservationController.class, PredictionController.class, AlertController.class
})
@Import({SecurityConfig.class, CorsConfig.class, JwtTokenProvider.class,
         JwtAuthenticationFilter.class, SecurityAndControllerTest.StubUserDetailsConfig.class})
public class SecurityAndControllerTest {

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(new byte[32]));
    }

    // ---------------------------------------------------------------------------
    // Stub UserDetailsService — avoids Mockito byte-buddy on JDK 25
    // ---------------------------------------------------------------------------
    @TestConfiguration
    static class StubUserDetailsConfig {
        /** Registry populated per-test via the static map below. */
        static final Map<String, UserDetails> REGISTRY = new HashMap<>();
        static RuntimeException loadFailure;

        @Bean
        public CustomUserDetailsService customUserDetailsService() {
            return new CustomUserDetailsService(null) {
                @Override
                public UserDetails loadUserByUsername(String username) {
                    if (loadFailure != null) throw loadFailure;
                    UserDetails ud = REGISTRY.get(username);
                    if (ud == null) throw new UsernameNotFoundException("Not found: " + username);
                    return ud;
                }
            };
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private AdminService adminService;

    @MockBean
    private AuthService authService;

    @MockBean
    private AuditService auditService;

    @MockBean
    private DigitalTwinService digitalTwinService;

    @MockBean
    private ObservationService observationService;

    @MockBean
    private PredictionService predictionService;

    @MockBean
    private AlertRepository alertRepository;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private DoctorRepository doctorRepository;

    @MockBean
    private DoctorService doctorService;

    // ---------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------
    private String registerAndToken(User user) {
        UserPrincipal principal = UserPrincipal.create(user);
        StubUserDetailsConfig.REGISTRY.put(user.getEmail(), principal);
        return jwtTokenProvider.generateToken(principal);
    }

    // ---------------------------------------------------------------------------
    // 1. Unauthenticated access is denied
    // ---------------------------------------------------------------------------
    @Test
    public void testUnauthenticatedAccessReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testUnauthenticatedAccessToCurrentUserEndpointReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDatabaseFailureDuringJwtAuthenticationReturnsServiceUnavailable() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);
        StubUserDetailsConfig.loadFailure =
                new DataAccessResourceFailureException("Synthetic MongoDB connection failure");

        try {
            mockMvc.perform(get("/api/auth/me")
                            .header("Authorization", "Bearer " + token)
                            .accept(APPLICATION_JSON))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.error").value("Database Error"))
                    .andExpect(jsonPath("$.message").value("The data store is temporarily unavailable"));
        } finally {
            StubUserDetailsConfig.loadFailure = null;
        }
    }

    @Test
    public void testMalformedJwtRemainsUnauthenticatedAndReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer not-a-valid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDisabledAccountLoginReturnsForbidden() throws Exception {
        when(authService.authenticate(any(AuthRequest.class)))
                .thenThrow(new DisabledException("User is disabled"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"email\":\"disabled@healthtwin.test\",\"password\":\"Synthetic-Password\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message")
                        .value("Account has been deactivated. Please contact administrator."));
    }

    @Test
    public void testInvalidCredentialsRemainUnauthorized() throws Exception {
        when(authService.authenticate(any(AuthRequest.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"email\":\"patient@healthtwin.test\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    // ---------------------------------------------------------------------------
    // 2. Patient cannot access admin endpoint
    // ---------------------------------------------------------------------------
    @Test
    public void testPatientCannotAccessAdminEndpoint() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testPatientCannotAccessDoctorEndpoint() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        mockMvc.perform(get("/api/doctor/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testDoctorCannotAccessAdminEndpoint() throws Exception {
        User doctorUser = new User("doctor@healthtwin.ai", "pw", "Doctor One", Role.ROLE_DOCTOR);
        doctorUser.setId("U-DOC");
        String token = registerAndToken(doctorUser);

        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------------------
    // 3. Admin can access admin/stats
    // ---------------------------------------------------------------------------
    @Test
    public void testAdminCanAccessAdminStats() throws Exception {
        User adminUser = new User("admin@healthtwin.ai", "pw", "Admin User", Role.ROLE_ADMIN);
        adminUser.setId("U-ADM");
        String token = registerAndToken(adminUser);

        AdminStatsDto stats = new AdminStatsDto();
        stats.setTotalUsers(5);
        stats.setTotalPatients(3);

        when(adminService.getSystemStats()).thenReturn(stats);

        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(5))
                .andExpect(jsonPath("$.totalPatients").value(3));
    }

    @Test
    public void testAdminCanAccessDoctorEndpoint() throws Exception {
        User adminUser = new User("admin@healthtwin.ai", "pw", "Admin User", Role.ROLE_ADMIN);
        adminUser.setId("U-ADM");
        String token = registerAndToken(adminUser);
        when(doctorService.getDoctorProfile("U-ADM")).thenReturn(new DoctorDto());

        mockMvc.perform(get("/api/doctor/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------------------------
    // 4. Patient cannot view another patient's record
    // ---------------------------------------------------------------------------
    @Test
    public void testPatientCannotViewOtherPatientRecord() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        Patient ownPatient = new Patient();
        ownPatient.setId("P-OWN");
        ownPatient.setUserId("U-PAT");

        when(patientRepository.findByUserId("U-PAT")).thenReturn(Optional.of(ownPatient));

        mockMvc.perform(get("/api/patients/P-OTHER")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------------------
    // 5. Patient can view their own profile
    // ---------------------------------------------------------------------------
    @Test
    public void testPatientCanViewOwnProfile() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        Patient ownPatient = new Patient();
        ownPatient.setId("P-OWN");
        ownPatient.setUserId("U-PAT");
        ownPatient.setFullName("Patient One");

        PatientDto dto = new PatientDto();
        dto.setId("P-OWN");
        dto.setFullName("Patient One");

        when(patientRepository.findByUserId("U-PAT")).thenReturn(Optional.of(ownPatient));
        when(doctorService.toPatientDto(ownPatient)).thenReturn(dto);

        mockMvc.perform(get("/api/patients/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("P-OWN"))
                .andExpect(jsonPath("$.fullName").value("Patient One"));
    }

    @Test
    public void testPatientCannotSubmitObservationForAnotherPatient() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        Patient ownPatient = new Patient();
        ownPatient.setId("P-OWN");
        ownPatient.setUserId("U-PAT");
        when(patientRepository.findByUserId("U-PAT")).thenReturn(Optional.of(ownPatient));

        ObservationResponseDto response = new ObservationResponseDto();
        response.setPatientId("P-OWN");
        response.setHeartRate(78);
        when(observationService.createObservation(eq("P-OWN"), any(ObservationRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/observations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content("{\"patientId\":\"P-OTHER\",\"heartRate\":78}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value("P-OWN"));

        verify(observationService).createObservation(eq("P-OWN"), any(ObservationRequestDto.class));
    }

    @Test
    public void testDisabledAccountCannotUsePreviouslyIssuedToken() throws Exception {
        User disabledUser = new User("disabled@healthtwin.ai", "pw", "Disabled Patient", Role.ROLE_PATIENT);
        disabledUser.setId("U-DISABLED");
        disabledUser.setEnabled(false);
        String token = registerAndToken(disabledUser);

        mockMvc.perform(get("/api/patients/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testPatientCannotAccessAnotherPatientsPrivateHealthData() throws Exception {
        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String token = registerAndToken(patientUser);

        Patient ownPatient = new Patient();
        ownPatient.setId("P-OWN");
        ownPatient.setUserId("U-PAT");
        when(patientRepository.findByUserId("U-PAT")).thenReturn(Optional.of(ownPatient));

        mockMvc.perform(get("/api/digital-twins/P-OTHER").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/observations/P-OTHER").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/predictions/P-OTHER").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/alerts/P-OTHER").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testDoctorCannotCreateUnverifiedPatientAssignment() throws Exception {
        User doctorUser = new User("doctor@healthtwin.ai", "pw", "Doctor One", Role.ROLE_DOCTOR);
        doctorUser.setId("U-DOC");
        String token = registerAndToken(doctorUser);

        Doctor doctor = new Doctor();
        doctor.setId("D-1");
        doctor.setUserId("U-DOC");
        when(doctorRepository.findByUserId("U-DOC")).thenReturn(Optional.of(doctor));
        doThrow(new UnauthorizedAccessException("Doctor is not assigned to this patient"))
                .when(doctorService).verifyDoctorPatientAccess("D-1", "P-OTHER");

        mockMvc.perform(post("/api/doctor/assign/P-OTHER")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        verify(doctorService, never()).assignPatient(anyString(), anyString());
    }

    @Test
    public void testDoctorCanOnlyRepairAnAlreadyAuthorizedAssignment() throws Exception {
        User doctorUser = new User("doctor@healthtwin.ai", "pw", "Doctor One", Role.ROLE_DOCTOR);
        doctorUser.setId("U-DOC");
        String token = registerAndToken(doctorUser);

        Doctor doctor = new Doctor();
        doctor.setId("D-1");
        doctor.setUserId("U-DOC");
        when(doctorRepository.findByUserId("U-DOC")).thenReturn(Optional.of(doctor));

        mockMvc.perform(post("/api/doctor/assign/P-1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(doctorService).verifyDoctorPatientAccess("D-1", "P-1");
        verify(doctorService).assignPatient("D-1", "P-1");
    }

    @Test
    public void testAdministratorCanAssignPatientThroughAdminEndpoint() throws Exception {
        User adminUser = new User("admin@healthtwin.ai", "pw", "Admin User", Role.ROLE_ADMIN);
        adminUser.setId("U-ADM");
        String token = registerAndToken(adminUser);

        mockMvc.perform(post("/api/admin/assign")
                        .param("doctorId", "D-1")
                        .param("patientId", "P-1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        verify(adminService).assignPatientToDoctor("D-1", "P-1", "U-ADM");
    }

    @Test
    public void testAdministratorCanReviewAlertAndPatientCannot() throws Exception {
        User adminUser = new User("admin@healthtwin.ai", "pw", "Admin User", Role.ROLE_ADMIN);
        adminUser.setId("U-ADM");
        String adminToken = registerAndToken(adminUser);

        mockMvc.perform(patch("/api/alerts/A-1/review")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"REVIEWED\",\"doctorNotes\":\"Reviewed by admin\"}"))
                .andExpect(status().isOk());

        verify(doctorService).reviewAlert(eq("A-1"), eq("U-ADM"), eq(Role.ROLE_ADMIN), any(AlertReviewRequestDto.class));

        User patientUser = new User("p@healthtwin.ai", "pw", "Patient One", Role.ROLE_PATIENT);
        patientUser.setId("U-PAT");
        String patientToken = registerAndToken(patientUser);

        mockMvc.perform(patch("/api/alerts/A-1/review")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(APPLICATION_JSON)
                        .content("{\"status\":\"REVIEWED\",\"doctorNotes\":\"Not authorized\"}"))
                .andExpect(status().isForbidden());
    }
}
