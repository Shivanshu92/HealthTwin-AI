package com.healthtwinai.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "predictions")
public class PredictionRecord {

    @Id
    private String id;

    @Indexed
    private String patientId;

    private String diseaseType; // DIABETES, HEART_DISEASE
    private Integer prediction; // 0 or 1
    private Double riskScore;
    private String riskLevel; // LOW, MODERATE, HIGH
    private String modelIdentifier;
    private String modelVersion;
    private Map<String, Double> featuresAnalyzed = new HashMap<>();
    private List<FeatureContributionItem> featureContributions = new ArrayList<>();
    private String clinicalDisclaimer;
    private Instant createdAt = Instant.now();

    public static class FeatureContributionItem {
        private String feature;
        private Double value;
        private Double importance;
        private String impact; // INCREASES_RISK, DECREASES_RISK, NEUTRAL
        private String description;

        public FeatureContributionItem() {}

        public FeatureContributionItem(String feature, Double value, Double importance, String impact, String description) {
            this.feature = feature;
            this.value = value;
            this.importance = importance;
            this.impact = impact;
            this.description = description;
        }

        public String getFeature() { return feature; }
        public void setFeature(String feature) { this.feature = feature; }

        public Double getValue() { return value; }
        public void setValue(Double value) { this.value = value; }

        public Double getImportance() { return importance; }
        public void setImportance(Double importance) { this.importance = importance; }

        public String getImpact() { return impact; }
        public void setImpact(String impact) { this.impact = impact; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public PredictionRecord() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDiseaseType() { return diseaseType; }
    public void setDiseaseType(String diseaseType) { this.diseaseType = diseaseType; }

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

    public List<FeatureContributionItem> getFeatureContributions() { return featureContributions; }
    public void setFeatureContributions(List<FeatureContributionItem> featureContributions) { this.featureContributions = featureContributions; }

    public String getClinicalDisclaimer() { return clinicalDisclaimer; }
    public void setClinicalDisclaimer(String clinicalDisclaimer) { this.clinicalDisclaimer = clinicalDisclaimer; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
