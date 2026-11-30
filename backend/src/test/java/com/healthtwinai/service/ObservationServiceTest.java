package com.healthtwinai.service;

import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.dto.ObservationResponseDto;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.entity.ObservationSource;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.repository.HealthObservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.time.Instant;
import java.util.List;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ObservationServiceTest {

    private HealthObservationRepository observationRepository;
    private DigitalTwinService digitalTwinService;
    private AlertEngineService alertEngineService;
    private ObservationService observationService;

    @BeforeEach
    public void setup() {
        observationRepository = Mockito.mock(HealthObservationRepository.class);
        digitalTwinService = Mockito.mock(DigitalTwinService.class);
        alertEngineService = Mockito.mock(AlertEngineService.class);

        observationService = new ObservationService(observationRepository, digitalTwinService, alertEngineService);
    }

    @Test
    public void testEmptyObservationThrowsBadRequest() {
        ObservationRequestDto dto = new ObservationRequestDto();
        dto.setNotes("No measurements entered");

        assertThrows(BadRequestException.class, () -> observationService.createObservation("P100", dto));
        verify(observationRepository, never()).save(any());
    }

    @Test
    public void testInvalidBloodPressureOrderThrowsBadRequest() {
        ObservationRequestDto dto = new ObservationRequestDto();
        dto.setSystolicBp(80);
        dto.setDiastolicBp(120);

        assertThrows(BadRequestException.class, () -> observationService.createObservation("P100", dto));
    }

    @Test
    public void testValidObservationUpdatesTwinAndEvaluatesAlerts() {
        ObservationRequestDto dto = new ObservationRequestDto();
        dto.setSystolicBp(132);
        dto.setDiastolicBp(84);
        dto.setHeartRate(76);
        dto.setSource(ObservationSource.MEASURED);

        when(observationRepository.findByPatientIdOrderByRecordedAtDesc("P100")).thenReturn(Collections.emptyList());
        when(observationRepository.save(any(HealthObservation.class))).thenAnswer(inv -> {
            HealthObservation obs = inv.getArgument(0);
            obs.setId("OBS-99");
            return obs;
        });

        ObservationResponseDto res = observationService.createObservation("P100", dto);

        assertEquals("OBS-99", res.getId());
        assertEquals(ObservationSource.MEASURED, res.getSource());
        assertFalse(res.isOutOfOrder());
        verify(digitalTwinService, times(1)).updateTwinFromObservation(eq("P100"), any(HealthObservation.class));
        verify(alertEngineService, times(1)).evaluateObservation(any(HealthObservation.class), isNull());
    }

    @Test
    public void testStaleObservationIsStoredButDoesNotRaiseFreshAlertsOrReplaceTwin() {
        Instant latestTime = Instant.parse("2026-11-26T12:00:00Z");
        HealthObservation latest = new HealthObservation();
        latest.setId("OBS-LATEST");
        latest.setRecordedAt(latestTime);
        latest.setHeartRate(78);
        when(observationRepository.findByPatientIdOrderByRecordedAtDesc("P100"))
                .thenReturn(List.of(latest));
        when(observationRepository.save(any(HealthObservation.class))).thenAnswer(invocation -> {
            HealthObservation saved = invocation.getArgument(0);
            saved.setId("OBS-OLD");
            return saved;
        });

        ObservationRequestDto request = new ObservationRequestDto();
        request.setRecordedAt(latestTime.minusSeconds(60));
        request.setHeartRate(220);
        ObservationResponseDto response = observationService.createObservation("P100", request);

        assertEquals("OBS-OLD", response.getId());
        assertTrue(response.isOutOfOrder());
        verify(alertEngineService, never()).evaluateObservation(any(HealthObservation.class), any());
        ArgumentCaptor<HealthObservation> observationCaptor = ArgumentCaptor.forClass(HealthObservation.class);
        verify(digitalTwinService).updateTwinFromObservation(eq("P100"), observationCaptor.capture());
        assertEquals("OBS-LATEST", observationCaptor.getValue().getId());
        assertEquals(78, observationCaptor.getValue().getHeartRate());
    }

    @Test
    public void testFutureObservationIsRejectedBeforePersistence() {
        ObservationRequestDto request = new ObservationRequestDto();
        request.setHeartRate(75);
        request.setRecordedAt(Instant.now().plusSeconds(301));

        assertThrows(BadRequestException.class, () -> observationService.createObservation("P100", request));
        verify(observationRepository, never()).save(any());
    }

}
