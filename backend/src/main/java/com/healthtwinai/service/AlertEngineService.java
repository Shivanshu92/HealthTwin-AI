package com.healthtwinai.service;

import com.healthtwinai.entity.*;
import com.healthtwinai.repository.AlertRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlertEngineService {

    private final AlertRepository alertRepository;

    @Value("${app.alerts.bp.systolic.warning:140}")
    private int bpSystolicWarning = 140;

    @Value("${app.alerts.bp.systolic.critical:180}")
    private int bpSystolicCritical = 180;

    @Value("${app.alerts.bp.systolic.low:90}")
    private int bpSystolicLow = 90;

    @Value("${app.alerts.bp.diastolic.warning:90}")
    private int bpDiastolicWarning = 90;

    @Value("${app.alerts.bp.diastolic.critical:120}")
    private int bpDiastolicCritical = 120;

    @Value("${app.alerts.bp.diastolic.low:60}")
    private int bpDiastolicLow = 60;

    @Value("${app.alerts.bp.delta-spike:25}")
    private int bpDeltaSpike = 25;

    @Value("${app.alerts.hr.high:120}")
    private int hrHigh = 120;

    @Value("${app.alerts.hr.low:50}")
    private int hrLow = 50;

    @Value("${app.alerts.spo2.warning:95.0}")
    private double spo2Warning = 95.0;

    @Value("${app.alerts.spo2.critical:90.0}")
    private double spo2Critical = 90.0;

    @Value("${app.alerts.glucose.high-warning:180.0}")
    private double glucoseHighWarning = 180.0;

    @Value("${app.alerts.glucose.high-critical:250.0}")
    private double glucoseHighCritical = 250.0;

    @Value("${app.alerts.glucose.low-warning:70.0}")
    private double glucoseLowWarning = 70.0;

    @Value("${app.alerts.glucose.delta-spike:60.0}")
    private double glucoseDeltaSpike = 60.0;

    @Value("${app.alerts.temp.warning:38.0}")
    private double tempWarning = 38.0;

    @Value("${app.alerts.temp.critical:39.5}")
    private double tempCritical = 39.5;

    @Value("${app.alerts.temp.low:35.0}")
    private double tempLow = 35.0;

    private static final String EDUCATIONAL_NOTICE = " (Educational alert only; consult a licensed clinician for interpretation.)";

    public AlertEngineService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public List<Alert> evaluateObservation(HealthObservation obs) {
        return evaluateObservation(obs, null);
    }

    public List<Alert> evaluateObservation(HealthObservation obs, HealthObservation previousObs) {
        List<Alert> triggeredAlerts = new ArrayList<>();
        String patientId = obs.getPatientId();
        String obsId = obs.getId();

        // 1. Blood Pressure Checks
        if (obs.getSystolicBp() != null && obs.getDiastolicBp() != null) {
            int sys = obs.getSystolicBp();
            int dia = obs.getDiastolicBp();

            if (sys >= bpSystolicCritical || dia >= bpDiastolicCritical) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.CRITICAL, AlertCategory.BLOOD_PRESSURE,
                        "BLOOD_PRESSURE", sys + "/" + dia + " mmHg",
                        "Systolic >= " + bpSystolicCritical + " or Diastolic >= " + bpDiastolicCritical,
                        "Blood-pressure reading reached the configured critical threshold (" + sys + "/" + dia + " mmHg). Seek urgent medical advice." + EDUCATIONAL_NOTICE
                ));
            } else if (sys >= bpSystolicWarning || dia >= bpDiastolicWarning) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.BLOOD_PRESSURE,
                        "BLOOD_PRESSURE", sys + "/" + dia + " mmHg",
                        "Systolic >= " + bpSystolicWarning + " or Diastolic >= " + bpDiastolicWarning,
                        "Blood-pressure reading exceeded the configured alert threshold (" + sys + "/" + dia + " mmHg)." + EDUCATIONAL_NOTICE
                ));
            } else if (sys < bpSystolicLow || dia < bpDiastolicLow) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.BLOOD_PRESSURE,
                        "BLOOD_PRESSURE", sys + "/" + dia + " mmHg",
                        "Systolic < " + bpSystolicLow + " or Diastolic < " + bpDiastolicLow,
                        "Blood-pressure reading fell below the configured alert threshold (" + sys + "/" + dia + " mmHg)." + EDUCATIONAL_NOTICE
                ));
            }

            // Rapid Systolic BP Shift Check
            if (previousObs != null && previousObs.getSystolicBp() != null) {
                int delta = Math.abs(sys - previousObs.getSystolicBp());
                if (delta >= bpDeltaSpike) {
                    triggeredAlerts.add(new Alert(
                            patientId, obsId, AlertSeverity.INFO, AlertCategory.BLOOD_PRESSURE,
                            "BLOOD_PRESSURE_CHANGE", sys + " vs prev " + previousObs.getSystolicBp() + " mmHg",
                            "Systolic delta >= " + bpDeltaSpike + " mmHg",
                            "Significant blood pressure shift of " + delta + " mmHg compared to prior observation." + EDUCATIONAL_NOTICE
                    ));
                }
            }
        }

        // 2. Heart Rate Checks
        if (obs.getHeartRate() != null) {
            int hr = obs.getHeartRate();
            if (hr > hrHigh) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.HEART_RATE,
                        "HEART_RATE", hr + " bpm",
                        "Heart Rate > " + hrHigh + " bpm",
                        "Pulse reading exceeded the configured high-rate alert threshold (" + hr + " bpm)." + EDUCATIONAL_NOTICE
                ));
            } else if (hr < hrLow) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.HEART_RATE,
                        "HEART_RATE", hr + " bpm",
                        "Heart Rate < " + hrLow + " bpm",
                        "Pulse reading fell below the configured low-rate alert threshold (" + hr + " bpm)." + EDUCATIONAL_NOTICE
                ));
            }
        }

        // 3. Oxygen Saturation (SpO2) Checks
        if (obs.getOxygenSaturation() != null) {
            double spo2 = obs.getOxygenSaturation();
            if (spo2 < spo2Critical) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.CRITICAL, AlertCategory.SPO2,
                        "OXYGEN_SATURATION", spo2 + "%",
                        "SpO2 < " + spo2Critical + "%",
                        "Oxygen saturation reached the configured critical alert threshold (" + spo2 + "%). Seek urgent medical advice." + EDUCATIONAL_NOTICE
                ));
            } else if (spo2 < spo2Warning) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.SPO2,
                        "OXYGEN_SATURATION", spo2 + "%",
                        "SpO2 < " + spo2Warning + "%",
                        "Oxygen saturation fell below the configured alert threshold (" + spo2 + "%)." + EDUCATIONAL_NOTICE
                ));
            }
        }

        // 4. Blood Glucose Checks
        if (obs.getBloodGlucose() != null) {
            double bg = obs.getBloodGlucose();
            if (bg >= glucoseHighCritical) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.CRITICAL, AlertCategory.GLUCOSE,
                        "BLOOD_GLUCOSE", bg + " mg/dL",
                        "Blood Glucose >= " + glucoseHighCritical + " mg/dL",
                        "Blood glucose reached the configured critical alert threshold (" + bg + " mg/dL)." + EDUCATIONAL_NOTICE
                ));
            } else if (bg >= glucoseHighWarning) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.GLUCOSE,
                        "BLOOD_GLUCOSE", bg + " mg/dL",
                        "Blood Glucose >= " + glucoseHighWarning + " mg/dL",
                        "Blood glucose exceeded the configured alert threshold (" + bg + " mg/dL)." + EDUCATIONAL_NOTICE
                ));
            } else if (bg < glucoseLowWarning) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.GLUCOSE,
                        "BLOOD_GLUCOSE", bg + " mg/dL",
                        "Blood Glucose < " + glucoseLowWarning + " mg/dL",
                        "Blood glucose fell below the configured alert threshold (" + bg + " mg/dL)." + EDUCATIONAL_NOTICE
                ));
            }

            if (previousObs != null && previousObs.getBloodGlucose() != null) {
                double delta = Math.abs(bg - previousObs.getBloodGlucose());
                if (delta >= glucoseDeltaSpike) {
                    triggeredAlerts.add(new Alert(
                            patientId, obsId, AlertSeverity.INFO, AlertCategory.GLUCOSE,
                            "GLUCOSE_CHANGE", bg + " vs prev " + previousObs.getBloodGlucose() + " mg/dL",
                            "Glucose delta >= " + glucoseDeltaSpike + " mg/dL",
                            "Significant glucose variation (" + Math.round(delta) + " mg/dL shift) observed." + EDUCATIONAL_NOTICE
                    ));
                }
            }
        }

        // 5. Body Temperature Checks
        if (obs.getBodyTemperature() != null) {
            double temp = obs.getBodyTemperature();
            if (temp >= tempCritical) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.CRITICAL, AlertCategory.TEMPERATURE,
                        "BODY_TEMPERATURE", temp + "°C",
                        "Temperature >= " + tempCritical + "°C",
                        "Temperature reached the configured critical alert threshold (" + temp + "°C). Seek urgent medical advice." + EDUCATIONAL_NOTICE
                ));
            } else if (temp >= tempWarning) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.TEMPERATURE,
                        "BODY_TEMPERATURE", temp + "°C",
                        "Temperature >= " + tempWarning + "°C",
                        "Temperature exceeded the configured alert threshold (" + temp + "°C)." + EDUCATIONAL_NOTICE
                ));
            } else if (temp < tempLow) {
                triggeredAlerts.add(new Alert(
                        patientId, obsId, AlertSeverity.WARNING, AlertCategory.TEMPERATURE,
                        "BODY_TEMPERATURE", temp + "°C",
                        "Temperature < " + tempLow + "°C",
                        "Temperature fell below the configured alert threshold (" + temp + "°C)." + EDUCATIONAL_NOTICE
                ));
            }
        }

        return alertRepository.saveAll(triggeredAlerts);
    }
}
