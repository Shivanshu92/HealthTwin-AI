package com.healthtwinai.service;

import com.healthtwinai.dto.AuthRequest;
import com.healthtwinai.dto.AuthResponse;
import com.healthtwinai.dto.RegisterRequest;
import com.healthtwinai.entity.*;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.exception.UnauthorizedAccessException;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import com.healthtwinai.repository.UserRepository;
import com.healthtwinai.security.JwtTokenProvider;
import com.healthtwinai.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private AuthenticationManager authenticationManager;
    private UserRepository userRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    private DigitalTwinService digitalTwinService;
    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuditService auditService;
    private AuthService authService;

    @BeforeEach
    public void setup() {
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        userRepository = Mockito.mock(UserRepository.class);
        patientRepository = Mockito.mock(PatientRepository.class);
        doctorRepository = Mockito.mock(DoctorRepository.class);
        digitalTwinService = Mockito.mock(DigitalTwinService.class);
        passwordEncoder = new BCryptPasswordEncoder();
        String testKey = Base64.getEncoder().encodeToString(new byte[32]);
        jwtTokenProvider = new JwtTokenProvider(testKey, 3600000L);
        auditService = Mockito.mock(AuditService.class);

        authService = new AuthService(
                authenticationManager, userRepository, patientRepository,
                doctorRepository, digitalTwinService, passwordEncoder,
                jwtTokenProvider, auditService
        );
    }

    @Test
    public void testPatientRegistrationCreatesTwinAndReturnsJwt() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new.patient@healthtwin.ai");
        req.setPassword("Secret@123");
        req.setFullName("New Patient");
        req.setRole(Role.ROLE_PATIENT);
        req.setAge(30);
        req.setGender("FEMALE");

        when(userRepository.existsByEmail("new.patient@healthtwin.ai")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("U-1");
            return u;
        });
        when(patientRepository.save(any(Patient.class))).thenAnswer(inv -> {
            Patient p = inv.getArgument(0);
            p.setId("P-1");
            return p;
        });

        AuthResponse res = authService.register(req);

        assertNotNull(res.getToken());
        assertEquals("P-1", res.getPatientId());
        assertEquals(Role.ROLE_PATIENT, res.getRole());
        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertTrue(passwordEncoder.matches("Secret@123", savedUser.getValue().getPassword()));
        verify(digitalTwinService, times(1)).getOrCreateTwin("P-1");
        verify(auditService, times(1)).log(eq("U-1"), any(), eq("ROLE_PATIENT"), eq("PATIENT_REGISTER"), any(), eq("P-1"), any(), any());
    }

    @Test
    public void testCannotSelfRegisterAsAdmin() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("hacker@healthtwin.ai");
        req.setPassword("Secret@123");
        req.setFullName("Hacker");
        req.setRole(Role.ROLE_ADMIN);

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testCannotSelfRegisterAsDoctor() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("doctor@healthtwin.ai");
        req.setPassword("Secret@123");
        req.setFullName("Unauthorized Doctor");
        req.setRole(Role.ROLE_DOCTOR);

        when(userRepository.existsByEmail(req.getEmail())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testDuplicateEmailRejected() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@healthtwin.ai");
        req.setPassword("Secret@123");
        req.setFullName("Dup");
        req.setRole(Role.ROLE_PATIENT);

        when(userRepository.existsByEmail("existing@healthtwin.ai")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(req));
    }

    @Test
    public void testDeactivatedUserCannotAuthenticate() {
        User disabledUser = new User("disabled@healthtwin.ai", "hashed", "Disabled User", Role.ROLE_PATIENT);
        disabledUser.setId("U-2");
        disabledUser.setEnabled(false);

        UserPrincipal principal = UserPrincipal.create(disabledUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findById("U-2")).thenReturn(Optional.of(disabledUser));

        assertThrows(UnauthorizedAccessException.class,
                () -> authService.authenticate(new AuthRequest("disabled@healthtwin.ai", "Secret@123")));
    }
}
