package com.healthtwinai.service;

import com.healthtwinai.dto.DigitalTwinDto;
import com.healthtwinai.entity.AlertStatus;
import com.healthtwinai.entity.AlertSeverity;
import com.healthtwinai.entity.DigitalTwin;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.entity.Patient;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.repository.AlertRepository;
import com.healthtwinai.repository.DigitalTwinRepository;
import com.healthtwinai.repository.HealthObservationRepository;
import com.healthtwinai.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class DigitalTwinService {

    private final DigitalTwinRepository digitalTwinRepository;
    private final PatientRepository patientRepository;
    private final AlertRepository alertRepository;
    private final HealthObservationRepository observationRepository;

    public DigitalTwinService(DigitalTwinRepository digitalTwinRepository,
                              PatientRepository patientRepository,
                              AlertRepository alertRepository,
                              HealthObservationRepository observationRepository) {
        this.digitalTwinRepository = digitalTwinRepository;
        this.patientRepository = patientRepository;
        this.alertRepository = alertRepository;
        this.observationRepository = observationRepository;
    }

    public synchronized DigitalTwin getOrCreateTwin(String patientId) {
        return digitalTwinRepository.findByPatientId(patientId)
                .orElseGet(() -> {
                    DigitalTwin twin = new DigitalTwin(patientId);
                    Optional<Patient> pOpt = patientRepository.findById(patientId);
                    if (pOpt.isPresent()) {
                        Patient p = pOpt.get();
                        twin.setAge(p.getAge());
                        twin.setGender(p.getGender());
                        if (p.getMedicalHistory() != null) {
                            twin.setExistingConditions(p.getMedicalHistory());
                        }
                    }
                    return digitalTwinRepository.save(twin);
                });
    }

    public synchronized DigitalTwin updateTwinMetadata(String patientId, DigitalTwinDto updateDto) {
        DigitalTwin twin = getOrCreateTwin(patientId);
        if (updateDto.getAge() != null) twin.setAge(updateDto.getAge());
        if (updateDto.getGender() != null) twin.setGender(updateDto.getGender());
        if (updateDto.getHeight() != null) twin.setHeight(updateDto.getHeight());
        if (updateDto.getWeight() != null) twin.setWeight(updateDto.getWeight());
        if (updateDto.getExistingConditions() != null) twin.setExistingConditions(updateDto.getExistingConditions());
        if (updateDto.getLifestyleInfo() != null) twin.setLifestyleInfo(updateDto.getLifestyleInfo());
        if (updateDto.getLabParameters() != null) twin.setLabParameters(updateDto.getLabParameters());
        twin.updateBmi();
        twin.setLastUpdated(Instant.now());
        return digitalTwinRepository.save(twin);
    }

    public synchronized DigitalTwin updateTwinFromObservation(String patientId, HealthObservation obs) {
        if (obs.getPatientId() == null || !patientId.equals(obs.getPatientId())) {
            throw new BadRequestException("Observation patientId does not match digital twin patientId");
        }
        DigitalTwin twin = getOrCreateTwin(patientId);

        boolean advancesTwin = twin.getLatestObservationTime() == null
                || (obs.getRecordedAt() != null && obs.getRecordedAt().isAfter(twin.getLatestObservationTime()));
        if (advancesTwin) {
            twin.setSystolicBp(obs.getSystolicBp());
            twin.setDiastolicBp(obs.getDiastolicBp());
            twin.setHeartRate(obs.getHeartRate());
            twin.setBloodGlucose(obs.getBloodGlucose());
            twin.setOxygenSaturation(obs.getOxygenSaturation());
            twin.setBodyTemperature(obs.getBodyTemperature());
            if (obs.getWeight() != null) twin.setWeight(obs.getWeight());
            if (obs.getHeight() != null) twin.setHeight(obs.getHeight());
            twin.setCurrentSymptoms(obs.getSymptoms() == null ? java.util.List.of() : obs.getSymptoms());
            twin.updateBmi();
            twin.setLatestObservationId(obs.getId());
            twin.setLatestObservationTime(obs.getRecordedAt());
        }

        long count = observationRepository.countByPatientId(patientId);
        twin.setTotalObservationsCount((int) count);

        long activeAlerts = alertRepository.countByPatientIdAndStatus(patientId, AlertStatus.PENDING);
        twin.setActiveAlertCount((int) activeAlerts);

        long criticalAlerts = alertRepository.countByPatientIdAndStatusAndSeverity(
                patientId, AlertStatus.PENDING, AlertSeverity.CRITICAL);
        long warningAlerts = alertRepository.countByPatientIdAndStatusAndSeverity(
                patientId, AlertStatus.PENDING, AlertSeverity.WARNING);
        if (count == 0) {
            twin.setHealthStatus("NO_DATA");
        } else if (criticalAlerts > 0) {
            twin.setHealthStatus("CRITICAL");
        } else if (warningAlerts > 0) {
            twin.setHealthStatus("ATTENTION_REQUIRED");
        } else {
            twin.setHealthStatus("NORMAL");
        }

        twin.setLastUpdated(Instant.now());
        return digitalTwinRepository.save(twin);
    }

    public synchronized DigitalTwin updateTwinFromPrediction(String patientId, String diseaseType, Double riskScore, String riskLevel) {
        DigitalTwin twin = getOrCreateTwin(patientId);
        if ("DIABETES".equalsIgnoreCase(diseaseType)) {
            twin.setLastDiabetesRiskScore(riskScore);
            twin.setLastDiabetesRiskLevel(riskLevel);
        } else if ("HEART_DISEASE".equalsIgnoreCase(diseaseType)) {
            twin.setLastHeartRiskScore(riskScore);
            twin.setLastHeartRiskLevel(riskLevel);
        }
        twin.setLastUpdated(Instant.now());
        return digitalTwinRepository.save(twin);
    }

    public DigitalTwinDto toDto(DigitalTwin twin) {
        DigitalTwinDto dto = new DigitalTwinDto();
        dto.setId(twin.getId());
        dto.setPatientId(twin.getPatientId());
        dto.setAge(twin.getAge());
        dto.setGender(twin.getGender());
        dto.setHeight(twin.getHeight());
        dto.setWeight(twin.getWeight());
        dto.setBmi(twin.getBmi());
        dto.setBmiCategory(twin.getBmiCategory());
        dto.setSystolicBp(twin.getSystolicBp());
        dto.setDiastolicBp(twin.getDiastolicBp());
        dto.setHeartRate(twin.getHeartRate());
        dto.setBloodGlucose(twin.getBloodGlucose());
        dto.setOxygenSaturation(twin.getOxygenSaturation());
        dto.setBodyTemperature(twin.getBodyTemperature());
        dto.setCurrentSymptoms(twin.getCurrentSymptoms());
        dto.setExistingConditions(twin.getExistingConditions());
        dto.setLifestyleInfo(twin.getLifestyleInfo());
        dto.setLabParameters(twin.getLabParameters());
        dto.setHealthStatus(twin.getHealthStatus());
        dto.setActiveAlertCount(twin.getActiveAlertCount());
        dto.setTotalObservationsCount(twin.getTotalObservationsCount());
        dto.setLatestObservationId(twin.getLatestObservationId());
        dto.setLatestObservationTime(twin.getLatestObservationTime());
        dto.setLastDiabetesRiskScore(twin.getLastDiabetesRiskScore());
        dto.setLastDiabetesRiskLevel(twin.getLastDiabetesRiskLevel());
        dto.setLastHeartRiskScore(twin.getLastHeartRiskScore());
        dto.setLastHeartRiskLevel(twin.getLastHeartRiskLevel());
        dto.setLastUpdated(twin.getLastUpdated());
        return dto;
    }
}
