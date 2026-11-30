package com.healthtwinai.service;

import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.AlertCategory;
import com.healthtwinai.entity.AlertSeverity;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.repository.AlertRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

public class AlertEngineServiceTest {

    private AlertRepository alertRepository;
    private AlertEngineService alertEngineService;

    @BeforeEach
    public void setup() {
        alertRepository = Mockito.mock(AlertRepository.class);
        when(alertRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        alertEngineService = new AlertEngineService(alertRepository);
    }

    @Test
    public void testNormalObservationGeneratesNoAlerts() {
        HealthObservation obs = new HealthObservation();
        obs.setPatientId("P100");
        obs.setSystolicBp(120);
        obs.setDiastolicBp(80);
        obs.setHeartRate(72);
        obs.setBloodGlucose(95.0);
        obs.setOxygenSaturation(98.5);
        obs.setBodyTemperature(36.6);

        List<Alert> alerts = alertEngineService.evaluateObservation(obs);
        assertTrue(alerts.isEmpty(), "Normal vitals should not trigger alerts");
    }

    @Test
    public void testCriticalHypertensiveCrisisAlert() {
        HealthObservation obs = new HealthObservation();
        obs.setPatientId("P100");
        obs.setSystolicBp(185);
        obs.setDiastolicBp(122);

        List<Alert> alerts = alertEngineService.evaluateObservation(obs);
        assertEquals(1, alerts.size());
        Alert alert = alerts.get(0);
        assertEquals(AlertSeverity.CRITICAL, alert.getSeverity());
        assertEquals(AlertCategory.BLOOD_PRESSURE, alert.getCategory());
        assertTrue(alert.getMessage().contains("configured critical threshold"));
        assertFalse(alert.getMessage().contains("Hypertensive Crisis"));
    }

    @Test
    public void testSevereHypoxemiaAlert() {
        HealthObservation obs = new HealthObservation();
        obs.setPatientId("P100");
        obs.setOxygenSaturation(88.0);

        List<Alert> alerts = alertEngineService.evaluateObservation(obs);
        assertEquals(1, alerts.size());
        Alert alert = alerts.get(0);
        assertEquals(AlertSeverity.CRITICAL, alert.getSeverity());
        assertEquals(AlertCategory.SPO2, alert.getCategory());
        assertTrue(alert.getMessage().contains("configured critical alert threshold"));
        assertFalse(alert.getMessage().contains("Hypoxemia"));
    }

    @Test
    public void testMultipleAbnormalitiesGenerateMultipleAlerts() {
        HealthObservation obs = new HealthObservation();
        obs.setPatientId("P100");
        obs.setSystolicBp(145);
        obs.setDiastolicBp(95);   // Warning: Stage 2 Hypertension
        obs.setHeartRate(130);     // Warning: Tachycardia
        obs.setBloodGlucose(260.0);// Critical: Hyperglycemia
        obs.setOxygenSaturation(93.0); // Warning: Hypoxia

        List<Alert> alerts = alertEngineService.evaluateObservation(obs);
        assertEquals(4, alerts.size());
    }

    @Test
    public void testSignificantDeltaSpikeAlert() {
        HealthObservation prev = new HealthObservation();
        prev.setPatientId("P100");
        prev.setSystolicBp(115);
        prev.setDiastolicBp(75);
        prev.setBloodGlucose(100.0);

        HealthObservation curr = new HealthObservation();
        curr.setId("OBS-DELTA");
        curr.setPatientId("P100");
        curr.setSystolicBp(145); // +30 spike (>= 25) AND >= 140 warning
        curr.setDiastolicBp(85);
        curr.setBloodGlucose(170.0); // +70 spike (>= 60)

        List<Alert> alerts = alertEngineService.evaluateObservation(curr, prev);
        assertEquals(3, alerts.size());
        assertTrue(alerts.stream().anyMatch(a -> "BLOOD_PRESSURE_CHANGE".equals(a.getParameterName())));
        assertTrue(alerts.stream().anyMatch(a -> "GLUCOSE_CHANGE".equals(a.getParameterName())));
    }
}
