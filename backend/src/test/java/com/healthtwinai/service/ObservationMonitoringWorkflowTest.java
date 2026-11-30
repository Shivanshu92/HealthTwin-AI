package com.healthtwinai.service;

import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.dto.ObservationResponseDto;
import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.AlertSeverity;
import com.healthtwinai.entity.AlertStatus;
import com.healthtwinai.entity.DigitalTwin;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DigitalTwinRepository;
import com.healthtwinai.repository.HealthObservationRepository;
import com.healthtwinai.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ObservationMonitoringWorkflowTest {

    private HealthObservationRepository observationRepository;
    private DigitalTwinRepository twinRepository;
    private AlertRepository alertRepository;
    private ObservationService observationService;
    private List<HealthObservation> storedObservations;
    private List<Alert> storedAlerts;

    @BeforeEach
    void setUp() {
        observationRepository = mock(HealthObservationRepository.class);
        twinRepository = mock(DigitalTwinRepository.class);
        alertRepository = mock(AlertRepository.class);
        PatientRepository patientRepository = mock(PatientRepository.class);
        storedObservations = new ArrayList<>();
        storedAlerts = new ArrayList<>();

        when(observationRepository.findByPatientIdOrderByRecordedAtDesc("patient-1"))
                .thenAnswer(invocation -> storedObservations.stream()
                        .sorted(Comparator.comparing(HealthObservation::getRecordedAt).reversed())
                        .toList());
        when(observationRepository.save(any(HealthObservation.class))).thenAnswer(invocation -> {
            HealthObservation observation = invocation.getArgument(0);
            observation.setId("observation-" + (storedObservations.size() + 1));
            storedObservations.add(observation);
            return observation;
        });
        when(observationRepository.countByPatientId("patient-1"))
                .thenAnswer(invocation -> (long) storedObservations.size());

        when(twinRepository.findByPatientId("patient-1"))
                .thenReturn(Optional.of(new DigitalTwin("patient-1")));
        when(twinRepository.save(any(DigitalTwin.class))).thenAnswer(invocation -> invocation.getArgument(0));

        when(alertRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Alert> alerts = invocation.getArgument(0);
            for (Alert alert : alerts) {
                alert.setId("alert-" + (storedAlerts.size() + 1));
                storedAlerts.add(alert);
            }
            return alerts;
        });
        when(alertRepository.countByPatientIdAndStatus("patient-1", AlertStatus.PENDING))
                .thenAnswer(invocation -> storedAlerts.stream()
                        .filter(alert -> alert.getStatus() == AlertStatus.PENDING)
                        .count());
        when(alertRepository.countByPatientIdAndStatusAndSeverity(
                "patient-1", AlertStatus.PENDING, AlertSeverity.CRITICAL))
                .thenAnswer(invocation -> countAlerts(AlertSeverity.CRITICAL));
        when(alertRepository.countByPatientIdAndStatusAndSeverity(
                "patient-1", AlertStatus.PENDING, AlertSeverity.WARNING))
                .thenAnswer(invocation -> countAlerts(AlertSeverity.WARNING));

        DigitalTwinService twinService = new DigitalTwinService(
                twinRepository, patientRepository, alertRepository, observationRepository
        );
        observationService = new ObservationService(
                observationRepository, twinService, new AlertEngineService(alertRepository)
        );
    }

    @Test
    void abnormalVitalsAreStoredAlertedAndReflectedInThePatientTwin() {
        ObservationRequestDto request = new ObservationRequestDto();
        request.setPatientId("forged-patient-id");
        request.setSystolicBp(185);
        request.setDiastolicBp(122);
        request.setHeartRate(130);

        ObservationResponseDto response = observationService.createObservation("patient-1", request);

        assertEquals(1, storedObservations.size());
        assertEquals("patient-1", storedObservations.get(0).getPatientId());
        assertEquals(response.getId(), storedObservations.get(0).getId());
        assertEquals(2, storedAlerts.size());
        assertEquals(1, countAlerts(AlertSeverity.CRITICAL));
        assertEquals(1, countAlerts(AlertSeverity.WARNING));

        org.mockito.ArgumentCaptor<DigitalTwin> twinCaptor =
                org.mockito.ArgumentCaptor.forClass(DigitalTwin.class);
        verify(twinRepository).save(twinCaptor.capture());
        DigitalTwin twin = twinCaptor.getValue();
        assertEquals("patient-1", twin.getPatientId());
        assertEquals(response.getId(), twin.getLatestObservationId());
        assertNotNull(twin.getLatestObservationTime());
        assertEquals(185, twin.getSystolicBp());
        assertEquals(122, twin.getDiastolicBp());
        assertEquals(130, twin.getHeartRate());
        assertEquals(2, twin.getActiveAlertCount());
        assertEquals("CRITICAL", twin.getHealthStatus());
        verify(observationRepository).save(any(HealthObservation.class));
    }

    private long countAlerts(AlertSeverity severity) {
        return storedAlerts.stream()
                .filter(alert -> alert.getStatus() == AlertStatus.PENDING && alert.getSeverity() == severity)
                .count();
    }
}
