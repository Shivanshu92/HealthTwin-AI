package com.healthtwinai.dto;

public class FeatureContributionDto {
    private String feature;
    private Double value;
    private Double importance;
    private String impact; // INCREASES_RISK, DECREASES_RISK, NEUTRAL
    private String description;

    public FeatureContributionDto() {}

    public FeatureContributionDto(String feature, Double value, Double importance, String impact, String description) {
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
