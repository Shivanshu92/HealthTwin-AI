package com.healthtwinai.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PredictionResponseDto {

    private String id;
    private String predictionId;
    private String diseaseType;
    private String patientId;
    private Integer prediction;
    private Double riskScore;
    private String riskLevel;
    private String modelIdentifier;
    private String modelVersion;
    private Map<String, Double> featuresAnalyzed = new HashMap<>();
    private List<FeatureContributionDto> featureContributions = new ArrayList<>();
    private String clinicalDisclaimer;
    private Instant createdAt;

    public PredictionResponseDto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPredictionId() { return predictionId; }
    public void setPredictionId(String predictionId) { this.predictionId = predictionId; }

    public String getDiseaseType() { return diseaseType; }
    public void setDiseaseType(String diseaseType) { this.diseaseType = diseaseType; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Integer getPrediction() { return prediction; }
    public void setPrediction(Integer prediction) { this.prediction = prediction; }

    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getModelIdentifier() { return modelIdentifier; }
    public void setModelIdentifier(String modelIdentifier) { this.modelIdentifier = modelIdentifier; }

    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }

    public Map<String, Double> getFeaturesAnalyzed() { return featuresAnalyzed; }
    public void setFeaturesAnalyzed(Map<String, Double> featuresAnalyzed) { this.featuresAnalyzed = featuresAnalyzed; }

    public List<FeatureContributionDto> getFeatureContributions() { return featureContributions; }
    public void setFeatureContributions(List<FeatureContributionDto> featureContributions) { this.featureContributions = featureContributions; }

    public String getClinicalDisclaimer() { return clinicalDisclaimer; }
    public void setClinicalDisclaimer(String clinicalDisclaimer) { this.clinicalDisclaimer = clinicalDisclaimer; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
