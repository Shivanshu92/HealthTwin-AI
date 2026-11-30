package com.healthtwinai.service;

import com.healthtwinai.dto.ObservationRequestDto;
import com.healthtwinai.dto.ObservationResponseDto;
import com.healthtwinai.entity.HealthObservation;
import com.healthtwinai.entity.ObservationSource;
import com.healthtwinai.exception.BadRequestException;
import com.healthtwinai.repository.HealthObservationRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ObservationService {

    private final HealthObservationRepository observationRepository;
    private final DigitalTwinService digitalTwinService;
    private final AlertEngineService alertEngineService;

    public ObservationService(HealthObservationRepository observationRepository,
                              DigitalTwinService digitalTwinService,
                              AlertEngineService alertEngineService) {
        this.observationRepository = observationRepository;
        this.digitalTwinService = digitalTwinService;
        this.alertEngineService = alertEngineService;
    }

    public synchronized ObservationResponseDto createObservation(String patientId, ObservationRequestDto dto) {
        if (patientId == null || patientId.isBlank()) {
            throw new BadRequestException("patientId is required");
        }
        boolean hasAnyVital = dto.getSystolicBp() != null || dto.getDiastolicBp() != null
                || dto.getHeartRate() != null || dto.getBloodGlucose() != null
                || dto.getOxygenSaturation() != null || dto.getBodyTemperature() != null
                || dto.getWeight() != null || dto.getHeight() != null;

        if (!hasAnyVital) {
            throw new BadRequestException("At least one physiological measurement must be provided");
        }

        if ((dto.getSystolicBp() != null && dto.getDiastolicBp() == null)
                || (dto.getSystolicBp() == null && dto.getDiastolicBp() != null)) {
            throw new BadRequestException("Both systolic and diastolic blood pressure values are required together");
        }

        if (dto.getSystolicBp() != null && dto.getDiastolicBp() != null
                && dto.getSystolicBp() <= dto.getDiastolicBp()) {
            throw new BadRequestException("Systolic blood pressure must be greater than diastolic blood pressure");
        }

        Instant now = Instant.now();
        Instant recordedAt = dto.getRecordedAt() != null ? dto.getRecordedAt() : now;
        if (recordedAt.isAfter(now.plusSeconds(300))) {
            throw new BadRequestException("recordedAt cannot be more than 5 minutes in the future");
        }

        List<HealthObservation> existing = observationRepository.findByPatientIdOrderByRecordedAtDesc(patientId);
        HealthObservation previousObs = null;
        if (existing != null) {
            previousObs = existing.stream()
                    .filter(obs -> obs.getRecordedAt() != null && !obs.getRecordedAt().isAfter(recordedAt))
                    .findFirst()
                    .orElse(null);
        }
        HealthObservation latestObservation = existing == null || existing.isEmpty() ? null : existing.get(0);
        boolean advancesTwin = latestObservation == null
                || latestObservation.getRecordedAt() == null
                || recordedAt.isAfter(latestObservation.getRecordedAt());

        HealthObservation obs = new HealthObservation();
        obs.setPatientId(patientId);
        obs.setRecordedAt(recordedAt);
        obs.setSource(dto.getSource() != null ? dto.getSource() : ObservationSource.MANUAL);

        obs.setSystolicBp(dto.getSystolicBp());
        obs.setDiastolicBp(dto.getDiastolicBp());
        obs.setHeartRate(dto.getHeartRate());
        obs.setBloodGlucose(dto.getBloodGlucose());
        obs.setOxygenSaturation(dto.getOxygenSaturation());
        obs.setBodyTemperature(dto.getBodyTemperature());
        obs.setWeight(dto.getWeight());
        obs.setHeight(dto.getHeight());
        if (dto.getSymptoms() != null) {
            obs.setSymptoms(dto.getSymptoms());
        }
        obs.setNotes(dto.getNotes());
        obs.setCreatedAt(Instant.now());
        obs.setOutOfOrder(!advancesTwin);

        HealthObservation savedObs = observationRepository.save(obs);

        if (advancesTwin) {
            alertEngineService.evaluateObservation(savedObs, previousObs);
        }
        HealthObservation twinSource = advancesTwin ? savedObs : latestObservation;
        if (twinSource != null) {
            digitalTwinService.updateTwinFromObservation(patientId, twinSource);
        }

        return toDto(savedObs);
    }

    public List<ObservationResponseDto> getObservations(String patientId, boolean ascending) {
        List<HealthObservation> list = ascending
                ? observationRepository.findByPatientIdOrderByRecordedAtAsc(patientId)
                : observationRepository.findByPatientIdOrderByRecordedAtDesc(patientId);

        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    public ObservationResponseDto toDto(HealthObservation obs) {
        ObservationResponseDto dto = new ObservationResponseDto();
        dto.setId(obs.getId());
        dto.setPatientId(obs.getPatientId());
        dto.setRecordedAt(obs.getRecordedAt());
        dto.setSource(obs.getSource());
        dto.setSystolicBp(obs.getSystolicBp());
        dto.setDiastolicBp(obs.getDiastolicBp());
        dto.setHeartRate(obs.getHeartRate());
        dto.setBloodGlucose(obs.getBloodGlucose());
        dto.setOxygenSaturation(obs.getOxygenSaturation());
        dto.setBodyTemperature(obs.getBodyTemperature());
        dto.setWeight(obs.getWeight());
        dto.setHeight(obs.getHeight());
        dto.setSymptoms(obs.getSymptoms());
        dto.setNotes(obs.getNotes());
        dto.setCreatedAt(obs.getCreatedAt());
        dto.setOutOfOrder(obs.isOutOfOrder());
        return dto;
    }
}
