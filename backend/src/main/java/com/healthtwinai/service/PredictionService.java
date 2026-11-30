package com.healthtwinai.service;

import com.healthtwinai.client.MlServiceClient;
import com.healthtwinai.dto.DiabetesPredictionRequestDto;
import com.healthtwinai.dto.FeatureContributionDto;
import com.healthtwinai.dto.HeartPredictionRequestDto;
import com.healthtwinai.dto.PredictionResponseDto;
import com.healthtwinai.entity.PredictionRecord;
import com.healthtwinai.repository.PredictionRecordRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PredictionService {

    private final MlServiceClient mlServiceClient;
    private final PredictionRecordRepository predictionRecordRepository;
    private final DigitalTwinService digitalTwinService;

    public PredictionService(MlServiceClient mlServiceClient,
                             PredictionRecordRepository predictionRecordRepository,
                             DigitalTwinService digitalTwinService) {
        this.mlServiceClient = mlServiceClient;
        this.predictionRecordRepository = predictionRecordRepository;
        this.digitalTwinService = digitalTwinService;
    }

    public Map<String, Object> getModelInfo() {
        return mlServiceClient.getModelInfo();
    }

    public PredictionResponseDto predictDiabetes(String patientId, DiabetesPredictionRequestDto request) {
        request.setPatientId(patientId);
        PredictionResponseDto response = mlServiceClient.predictDiabetes(request);

        PredictionRecord record = new PredictionRecord();
        record.setPatientId(patientId);
        record.setDiseaseType("DIABETES");
        record.setPrediction(response.getPrediction());
        record.setRiskScore(response.getRiskScore());
        record.setRiskLevel(response.getRiskLevel());
        record.setModelIdentifier(response.getModelIdentifier());
        record.setModelVersion(response.getModelVersion());
        record.setFeaturesAnalyzed(response.getFeaturesAnalyzed());
        record.setClinicalDisclaimer(response.getClinicalDisclaimer());
        record.setCreatedAt(Instant.now());

        if (response.getFeatureContributions() != null) {
            List<PredictionRecord.FeatureContributionItem> items = response.getFeatureContributions().stream()
                    .map(fc -> new PredictionRecord.FeatureContributionItem(
                            fc.getFeature(), fc.getValue(), fc.getImportance(), fc.getImpact(), fc.getDescription()
                    )).collect(Collectors.toList());
            record.setFeatureContributions(items);
        }

        PredictionRecord saved = predictionRecordRepository.save(record);
        response.setId(saved.getId());
        response.setCreatedAt(record.getCreatedAt());

        // Update digital twin with latest risk score
        digitalTwinService.updateTwinFromPrediction(patientId, "DIABETES", response.getRiskScore(), response.getRiskLevel());

        return response;
    }

    public PredictionResponseDto predictHeartDisease(String patientId, HeartPredictionRequestDto request) {
        request.setPatientId(patientId);
        PredictionResponseDto response = mlServiceClient.predictHeartDisease(request);

        PredictionRecord record = new PredictionRecord();
        record.setPatientId(patientId);
        record.setDiseaseType("HEART_DISEASE");
        record.setPrediction(response.getPrediction());
        record.setRiskScore(response.getRiskScore());
        record.setRiskLevel(response.getRiskLevel());
        record.setModelIdentifier(response.getModelIdentifier());
        record.setModelVersion(response.getModelVersion());
        record.setFeaturesAnalyzed(response.getFeaturesAnalyzed());
        record.setClinicalDisclaimer(response.getClinicalDisclaimer());
        record.setCreatedAt(Instant.now());

        if (response.getFeatureContributions() != null) {
            List<PredictionRecord.FeatureContributionItem> items = response.getFeatureContributions().stream()
                    .map(fc -> new PredictionRecord.FeatureContributionItem(
                            fc.getFeature(), fc.getValue(), fc.getImportance(), fc.getImpact(), fc.getDescription()
                    )).collect(Collectors.toList());
            record.setFeatureContributions(items);
        }

        PredictionRecord saved = predictionRecordRepository.save(record);
        response.setId(saved.getId());
        response.setCreatedAt(record.getCreatedAt());

        // Update digital twin with latest risk score
        digitalTwinService.updateTwinFromPrediction(patientId, "HEART_DISEASE", response.getRiskScore(), response.getRiskLevel());

        return response;
    }

    public List<PredictionResponseDto> getHistory(String patientId) {
        return predictionRecordRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public PredictionResponseDto toDto(PredictionRecord rec) {
        PredictionResponseDto dto = new PredictionResponseDto();
        dto.setId(rec.getId());
        dto.setPredictionId(rec.getId());
        dto.setDiseaseType(rec.getDiseaseType());
        dto.setPatientId(rec.getPatientId());
        dto.setPrediction(rec.getPrediction());
        dto.setRiskScore(rec.getRiskScore());
        dto.setRiskLevel(rec.getRiskLevel());
        dto.setModelIdentifier(rec.getModelIdentifier());
        dto.setModelVersion(rec.getModelVersion());
        dto.setFeaturesAnalyzed(rec.getFeaturesAnalyzed());
        dto.setClinicalDisclaimer(rec.getClinicalDisclaimer());
        dto.setCreatedAt(rec.getCreatedAt());

        if (rec.getFeatureContributions() != null) {
            dto.setFeatureContributions(rec.getFeatureContributions().stream()
                    .map(item -> new FeatureContributionDto(
                            item.getFeature(), item.getValue(), item.getImportance(), item.getImpact(), item.getDescription()
                    )).collect(Collectors.toList()));
        }
        return dto;
    }
}
