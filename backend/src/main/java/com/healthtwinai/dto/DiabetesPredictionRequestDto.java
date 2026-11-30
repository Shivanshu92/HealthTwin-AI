package com.healthtwinai.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class DiabetesPredictionRequestDto {

    private String patientId;

    @Min(0) @Max(25)
    private Integer pregnancies = 0;

    @NotNull(message = "Glucose is required")
    @DecimalMin(value = "40.0", message = "Glucose must be at least 40 mg/dL")
    @DecimalMax(value = "400.0", message = "Glucose must be at most 400 mg/dL")
    private Double glucose;

    @NotNull(message = "Blood pressure is required")
    @DecimalMin(value = "30.0", message = "Blood pressure must be at least 30 mm Hg")
    @DecimalMax(value = "220.0", message = "Blood pressure must be at most 220 mm Hg")
    private Double bloodPressure;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double skinThickness = 20.0;

    @DecimalMin("0.0") @DecimalMax("900.0")
    private Double insulin = 80.0;

    @NotNull(message = "BMI is required")
    @DecimalMin(value = "10.0", message = "BMI must be at least 10")
    @DecimalMax(value = "70.0", message = "BMI must be at most 70")
    private Double bmi;

    @DecimalMin("0.05") @DecimalMax("3.0")
    private Double diabetesPedigreeFunction = 0.47;

    @NotNull(message = "Age is required")
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 120, message = "Age must be at most 120")
    private Integer age;

    public DiabetesPredictionRequestDto() {}

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public Integer getPregnancies() { return pregnancies; }
    public void setPregnancies(Integer pregnancies) { this.pregnancies = pregnancies; }

    public Double getGlucose() { return glucose; }
    public void setGlucose(Double glucose) { this.glucose = glucose; }

    public Double getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(Double bloodPressure) { this.bloodPressure = bloodPressure; }

    public Double getSkinThickness() { return skinThickness; }
    public void setSkinThickness(Double skinThickness) { this.skinThickness = skinThickness; }

    public Double getInsulin() { return insulin; }
    public void setInsulin(Double insulin) { this.insulin = insulin; }

    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }

    public Double getDiabetesPedigreeFunction() { return diabetesPedigreeFunction; }
    public void setDiabetesPedigreeFunction(Double diabetesPedigreeFunction) { this.diabetesPedigreeFunction = diabetesPedigreeFunction; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
