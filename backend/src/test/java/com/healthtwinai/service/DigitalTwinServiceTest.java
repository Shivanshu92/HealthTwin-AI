package com.healthtwinai.service;

import com.healthtwinai.entity.DigitalTwin;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.entity.AlertSeverity;
import com.healthtwinai.entity.AlertStatus;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DigitalTwinRepository;
import com.healthtwinai.repository.HealthObservationRepository;
import com.healthtwinai.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.List;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class DigitalTwinServiceTest {

    private DigitalTwinRepository digitalTwinRepository;
    private PatientRepository patientRepository;
    private AlertRepository alertRepository;
    private HealthObservationRepository observationRepository;
    private DigitalTwinService digitalTwinService;

    @BeforeEach
    public void setup() {
        digitalTwinRepository = Mockito.mock(DigitalTwinRepository.class);
        patientRepository = Mockito.mock(PatientRepository.class);
        alertRepository = Mockito.mock(AlertRepository.class);
        observationRepository = Mockito.mock(HealthObservationRepository.class);

        when(digitalTwinRepository.save(any(DigitalTwin.class))).thenAnswer(invocation -> invocation.getArgument(0));

        digitalTwinService = new DigitalTwinService(
                digitalTwinRepository, patientRepository, alertRepository, observationRepository
        );
    }

    @Test
    public void testBmiCalculationNormal() {
        DigitalTwin twin = new DigitalTwin("P101");
        twin.setHeight(175.0); // 1.75m
        twin.setWeight(70.0);  // 70kg -> BMI = 70 / (1.75^2) = 22.86 -> 22.9
        twin.updateBmi();

        assertEquals(22.9, twin.getBmi(), 0.1);
        assertEquals("NORMAL", twin.getBmiCategory());
    }

    @Test
    public void testBmiCalculationObese() {
        DigitalTwin twin = new DigitalTwin("P102");
        twin.setHeight(170.0); // 1.70m
        twin.setWeight(98.0);  // 98kg -> BMI = 98 / 2.89 = 33.91 -> 33.9
        twin.updateBmi();

        assertEquals(33.9, twin.getBmi(), 0.1);
        assertEquals("OBESE", twin.getBmiCategory());
    }

    @Test
    public void testUpdateTwinFromObservationUpdatesPhysiologicalState() {
        DigitalTwin existing = new DigitalTwin("P103");
        when(digitalTwinRepository.findByPatientId("P103")).thenReturn(Optional.of(existing));
        when(observationRepository.countByPatientId(any())).thenReturn(5L);
        when(alertRepository.countByPatientIdAndStatus(any(), any())).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity(any(), any(), any())).thenReturn(0L);

        HealthObservation obs = new HealthObservation();
        obs.setId("OBS-1");
        obs.setPatientId("P103");
        obs.setSystolicBp(125);
        obs.setDiastolicBp(82);
        obs.setHeartRate(74);
        obs.setBloodGlucose(105.0);
        obs.setOxygenSaturation(98.0);
        obs.setBodyTemperature(36.7);
        obs.setHeight(180.0);
        obs.setWeight(75.0);

        DigitalTwin updated = digitalTwinService.updateTwinFromObservation("P103", obs);

        assertEquals(125, updated.getSystolicBp());
        assertEquals(82, updated.getDiastolicBp());
        assertEquals(74, updated.getHeartRate());
        assertEquals(105.0, updated.getBloodGlucose());
        assertEquals(98.0, updated.getOxygenSaturation());
        assertEquals(23.1, updated.getBmi(), 0.1);
        assertEquals("NORMAL", updated.getHealthStatus());
        assertEquals(5, updated.getTotalObservationsCount());
    }

    @Test
    public void testLatestSnapshotClearsMissingVitalsAndSymptoms() {
        DigitalTwin existing = new DigitalTwin("P104");
        existing.setSystolicBp(150);
        existing.setDiastolicBp(95);
        existing.setHeartRate(110);
        existing.setCurrentSymptoms(List.of("dizziness"));
        existing.setLatestObservationTime(Instant.parse("2026-11-26T10:00:00Z"));
        when(digitalTwinRepository.findByPatientId("P104")).thenReturn(Optional.of(existing));
        when(observationRepository.countByPatientId("P104")).thenReturn(2L);
        when(alertRepository.countByPatientIdAndStatus("P104", AlertStatus.PENDING)).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P104", AlertStatus.PENDING, AlertSeverity.CRITICAL)).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P104", AlertStatus.PENDING, AlertSeverity.WARNING)).thenReturn(0L);

        HealthObservation latestPartial = new HealthObservation();
        latestPartial.setPatientId("P104");
        latestPartial.setId("OBS-2");
        latestPartial.setRecordedAt(Instant.parse("2026-11-26T11:00:00Z"));
        latestPartial.setHeartRate(72);

        DigitalTwin updated = digitalTwinService.updateTwinFromObservation("P104", latestPartial);

        assertNull(updated.getSystolicBp());
        assertNull(updated.getDiastolicBp());
        assertEquals(72, updated.getHeartRate());
        assertTrue(updated.getCurrentSymptoms().isEmpty());
        assertEquals("OBS-2", updated.getLatestObservationId());
        assertEquals(latestPartial.getRecordedAt(), updated.getLatestObservationTime());
    }

    @Test
    public void testStaleObservationDoesNotReplaceLatestTwinSnapshot() {
        DigitalTwin existing = new DigitalTwin("P105");
        existing.setHeartRate(75);
        existing.setLatestObservationId("OBS-NEW");
        existing.setLatestObservationTime(Instant.parse("2026-11-26T12:00:00Z"));
        when(digitalTwinRepository.findByPatientId("P105")).thenReturn(Optional.of(existing));
        when(observationRepository.countByPatientId("P105")).thenReturn(2L);
        when(alertRepository.countByPatientIdAndStatus("P105", AlertStatus.PENDING)).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P105", AlertStatus.PENDING, AlertSeverity.CRITICAL)).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P105", AlertStatus.PENDING, AlertSeverity.WARNING)).thenReturn(0L);

        HealthObservation oldObservation = new HealthObservation();
        oldObservation.setPatientId("P105");
        oldObservation.setId("OBS-OLD");
        oldObservation.setRecordedAt(Instant.parse("2026-11-26T11:00:00Z"));
        oldObservation.setHeartRate(220);

        DigitalTwin updated = digitalTwinService.updateTwinFromObservation("P105", oldObservation);

        assertEquals(75, updated.getHeartRate());
        assertEquals("OBS-NEW", updated.getLatestObservationId());
        assertEquals(Instant.parse("2026-11-26T12:00:00Z"), updated.getLatestObservationTime());
    }

    @Test
    public void testInformationalAlertsDoNotEscalateTwinHealthStatus() {
        DigitalTwin existing = new DigitalTwin("P106");
        when(digitalTwinRepository.findByPatientId("P106")).thenReturn(Optional.of(existing));
        when(observationRepository.countByPatientId("P106")).thenReturn(1L);
        when(alertRepository.countByPatientIdAndStatus("P106", AlertStatus.PENDING)).thenReturn(3L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P106", AlertStatus.PENDING, AlertSeverity.CRITICAL)).thenReturn(0L);
        when(alertRepository.countByPatientIdAndStatusAndSeverity("P106", AlertStatus.PENDING, AlertSeverity.WARNING)).thenReturn(0L);

        HealthObservation observation = new HealthObservation();
        observation.setPatientId("P106");
        observation.setRecordedAt(Instant.now());
        observation.setHeartRate(75);

        DigitalTwin updated = digitalTwinService.updateTwinFromObservation("P106", observation);

        assertEquals(3, updated.getActiveAlertCount());
        assertEquals("NORMAL", updated.getHealthStatus());
    }

    @Test
    public void testMissingObservationDataUsesNoDataStatus() {
        DigitalTwin existing = new DigitalTwin("P107");
        when(digitalTwinRepository.findByPatientId("P107")).thenReturn(Optional.of(existing));
        when(observationRepository.countByPatientId("P107")).thenReturn(0L);

        DigitalTwin updated = digitalTwinService.updateTwinFromObservation("P107", observation("P107"));

        assertEquals("NO_DATA", updated.getHealthStatus());
    }

    @Test
    public void testObservationCannotUpdateDifferentPatientsTwin() {
        HealthObservation observation = observation("P108");

        assertThrows(BadRequestException.class,
                () -> digitalTwinService.updateTwinFromObservation("P109", observation));
        Mockito.verify(digitalTwinRepository, Mockito.never()).save(any(DigitalTwin.class));
    }

    private HealthObservation observation(String patientId) {
        HealthObservation observation = new HealthObservation();
        observation.setPatientId(patientId);
        observation.setRecordedAt(Instant.now());
        return observation;
    }
}
