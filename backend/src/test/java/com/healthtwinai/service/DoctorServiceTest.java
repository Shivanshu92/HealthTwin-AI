package com.healthtwinai.service;

import com.healthtwinai.dto.AlertReviewRequestDto;
import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.AlertStatus;
import com.healthtwinai.entity.Role;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DoctorRepository;
import com.healthtwinai.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DoctorServiceTest {

    private AlertRepository alertRepository;
    private DoctorRepository doctorRepository;
    private PatientRepository patientRepository;
    private AuditService auditService;
    private DoctorService doctorService;

    @BeforeEach
    void setUp() {
        alertRepository = mock(AlertRepository.class);
        doctorRepository = mock(DoctorRepository.class);
        patientRepository = mock(PatientRepository.class);
        auditService = mock(AuditService.class);
        doctorService = new DoctorService(doctorRepository, patientRepository, alertRepository, auditService);
    }

    @Test
    void administratorCanReviewAlertWithoutBeingTreatedAsDoctor() {
        Alert alert = new Alert();
        alert.setId("A-1");
        alert.setPatientId("P-1");
        when(alertRepository.findById("A-1")).thenReturn(Optional.of(alert));
        when(alertRepository.save(alert)).thenReturn(alert);

        AlertReviewRequestDto request = new AlertReviewRequestDto();
        request.setStatus(AlertStatus.REVIEWED);
        request.setDoctorNotes("Reviewed by administrator");

        doctorService.reviewAlert("A-1", "U-ADM", Role.ROLE_ADMIN, request);

        assertEquals(AlertStatus.REVIEWED, alert.getStatus());
        assertEquals("ADMIN_U-ADM", alert.getReviewedByDoctorId());
        verify(doctorRepository, never()).findById(anyString());
        verify(auditService).log("U-ADM", null, "ROLE_ADMIN", "ALERT_REVIEWED", "Alert", "A-1",
                "Alert status updated to REVIEWED", null);
    }
}
