package com.healthtwinai.controller;

import com.healthtwinai.client.MlServiceClient;
import com.healthtwinai.config.CorsConfig;
import com.healthtwinai.config.SecurityConfig;
import com.healthtwinai.entity.Role;
import com.healthtwinai.entity.User;
import com.healthtwinai.exception.MlServiceException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.security.CustomUserDetailsService;
import com.healthtwinai.security.JwtAuthenticationFilter;
import com.healthtwinai.security.JwtTokenProvider;
import com.healthtwinai.security.UserPrincipal;
import com.healthtwinai.service.DoctorService;
import com.healthtwinai.service.PredictionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for the /api/predictions/model-info endpoint in PredictionController.
 * Uses a stub UserDetailsService to avoid Mockito byte-buddy issues with JDK 25.
 */
@WebMvcTest(controllers = PredictionController.class)
@Import({SecurityConfig.class, CorsConfig.class, JwtTokenProvider.class,
         JwtAuthenticationFilter.class, ModelInfoControllerTest.StubUserDetailsConfig.class})
public class ModelInfoControllerTest {
    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(new byte[32]));
    }

    // ---------------------------------------------------------------------------
    // Stub UserDetailsService — avoids Mockito byte-buddy on JDK 25
    // ---------------------------------------------------------------------------
    @TestConfiguration
    static class StubUserDetailsConfig {
        static final Map<String, UserDetails> REGISTRY = new HashMap<>();

        @Bean
        public CustomUserDetailsService customUserDetailsService() {
            return new CustomUserDetailsService(null) {
                @Override
                public UserDetails loadUserByUsername(String username) {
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
    private PredictionService predictionService;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private DoctorRepository doctorRepository;

    @MockBean
    private DoctorService doctorService;

    @MockBean
    private MlServiceClient mlServiceClient;

    // ---------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------
    private String registerAndToken(User user) {
        UserPrincipal principal = UserPrincipal.create(user);
        StubUserDetailsConfig.REGISTRY.put(user.getEmail(), principal);
        return jwtTokenProvider.generateToken(principal);
    }

    // ---------------------------------------------------------------------------
    // 1. Unauthenticated request must return 401
    // ---------------------------------------------------------------------------
    @Test
    public void getModelInfo_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/predictions/model-info"))
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------------------
    // 2. Authenticated patient receives model metadata
    // ---------------------------------------------------------------------------
    @Test
    public void getModelInfo_authenticatedPatient_returnsMetadata() throws Exception {
        User patient = new User("p@test.ai", "pw", "Test Patient", Role.ROLE_PATIENT);
        patient.setId("U-PAT");
        String token = registerAndToken(patient);

        Map<String, Object> mockInfo = Map.of(
                "serviceName", "HealthTwin AI ML Microservice",
                "version", "1.0.0",
                "status", "OPERATIONAL",
                "models", Map.of(
                        "diabetes", Map.of("algorithm", "LogisticRegression"),
                        "heart_disease", Map.of("algorithm", "RandomForestClassifier")
                )
        );
        when(predictionService.getModelInfo()).thenReturn(mockInfo);

        mockMvc.perform(get("/api/predictions/model-info")
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceName").value("HealthTwin AI ML Microservice"))
                .andExpect(jsonPath("$.version").value("1.0.0"))
                .andExpect(jsonPath("$.status").value("OPERATIONAL"))
                .andExpect(jsonPath("$.models.diabetes.algorithm").value("LogisticRegression"))
                .andExpect(jsonPath("$.models.heart_disease.algorithm").value("RandomForestClassifier"));
    }

    // ---------------------------------------------------------------------------
    // 3. Authenticated doctor also receives model metadata
    // ---------------------------------------------------------------------------
    @Test
    public void getModelInfo_authenticatedDoctor_returnsMetadata() throws Exception {
        User doctor = new User("doc@test.ai", "pw", "Test Doctor", Role.ROLE_DOCTOR);
        doctor.setId("U-DOC");
        String token = registerAndToken(doctor);

        Map<String, Object> mockInfo = Map.of("version", "1.0.0", "status", "OPERATIONAL");
        when(predictionService.getModelInfo()).thenReturn(mockInfo);

        mockMvc.perform(get("/api/predictions/model-info")
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    // ---------------------------------------------------------------------------
    // 4. When ML microservice is unreachable, returns 503
    // ---------------------------------------------------------------------------
    @Test
    public void getModelInfo_mlServiceDown_returns503() throws Exception {
        User patient = new User("p@test.ai", "pw", "Test Patient", Role.ROLE_PATIENT);
        patient.setId("U-PAT");
        String token = registerAndToken(patient);

        when(predictionService.getModelInfo())
                .thenThrow(new MlServiceException("ML Microservice is unreachable", new RuntimeException()));

        mockMvc.perform(get("/api/predictions/model-info")
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("Prediction service is temporarily unavailable. Please try again later."));
    }
}
